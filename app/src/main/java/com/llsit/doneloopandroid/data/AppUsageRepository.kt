package com.llsit.doneloopandroid.data

import android.app.AppOpsManager
import android.app.usage.UsageEvents
import android.app.usage.UsageStatsManager
import android.content.Context
import android.content.pm.ApplicationInfo
import android.content.pm.PackageManager
import android.graphics.drawable.Drawable
import android.os.Process
import com.llsit.doneloopandroid.features.dashboard.DayUsage
import java.util.Calendar
import kotlin.collections.sumOf

class AppUsageRepository(private val context: Context) {

    private val usageStatsManager =
        context.getSystemService(Context.USAGE_STATS_SERVICE) as UsageStatsManager

    private val packageManager = context.packageManager

    // ─── Permission check ─────────────────────────────────────────────────────

    fun hasUsagePermission(): Boolean {
        val appOps = context.getSystemService(Context.APP_OPS_SERVICE) as AppOpsManager
        val mode = appOps.checkOpNoThrow(
            AppOpsManager.OPSTR_GET_USAGE_STATS,
            Process.myUid(),
            context.packageName
        )
        return mode == AppOpsManager.MODE_ALLOWED
    }

    // ─── Today ────────────────────────────────────────────────────────────────

    fun getUsageToday(): List<AppUsageStat> {
        val end = System.currentTimeMillis()
        val start = getStartOfDay()
        return queryUsage(start, end)
    }

    // ─── Yesterday ────────────────────────────────────────────────────────────

    fun getUsageYesterday(): List<AppUsageStat> {
        val endOfYesterday = getStartOfDay() - 1
        val startOfYesterday = getStartOfDay(offsetDays = -1)
        return queryUsage(startOfYesterday, endOfYesterday)
    }

    // ─── Single app (for limit checking) ──────────────────────────────────────

    fun getUsageForApp(packageName: String): Long {
        return getUsageToday()
            .find { it.packageName == packageName }
            ?.totalTimeMs ?: 0L
    }

    // ─── Weekly totals (for bar chart) ────────────────────────────────────────

    fun getWeeklyTotals(): List<DayUsage> {
        val calendar = Calendar.getInstance()
        val dayLabels = listOf("Mon", "Tue", "Wed", "Thu", "Fri", "Sat", "Sun")
        val todayDow = calendar.get(Calendar.DAY_OF_WEEK) // Sun=1 … Sat=7

        return (6 downTo 0).map { daysAgo ->
            val dayStart = getStartOfDay(offsetDays = -daysAgo)
            val dayEnd = dayStart + 24 * 60 * 60 * 1000L - 1

            val total = queryUsage(dayStart, dayEnd).sumOf { it.totalTimeMs }

            val cal = Calendar.getInstance().apply { timeInMillis = dayStart }
            val dow = cal.get(Calendar.DAY_OF_WEEK) // Sun=1
            val label = dayLabels[(dow + 5) % 7]   // convert to Mon=0 index

            DayUsage(
                label = label,
                totalMs = total,
                isToday = daysAgo == 0
            )
        }
    }

    // ─── Pickups (launch count proxy) ─────────────────────────────────────────

    fun getPickupsToday(): Int {
        val end = System.currentTimeMillis()
        val start = getStartOfDay()

        val events = usageStatsManager.queryEvents(start, end)
        val event = UsageEvents.Event()
        var count = 0

        while (events.hasNextEvent()) {
            events.getNextEvent(event)
            if (event.eventType == UsageEvents.Event.MOVE_TO_FOREGROUND) {
                count++
            }
        }
        return count
    }

    // ─── Internal helpers ─────────────────────────────────────────────────────

    private fun queryUsage(start: Long, end: Long): List<AppUsageStat> {
        val stats = usageStatsManager.queryUsageStats(
            UsageStatsManager.INTERVAL_DAILY, start, end
        ) ?: return emptyList()

        return stats
            .filter { it.totalTimeInForeground > 1000 } // filter noise < 1s
            .filter { isUserApp(it.packageName) }
            .map { stat ->
                AppUsageStat(
                    packageName = stat.packageName,
                    appName = getAppLabel(stat.packageName),
                    icon = getAppIcon(stat.packageName),
                    totalTimeMs = stat.totalTimeInForeground,
                    lastUsed = stat.lastTimeUsed
                )
            }
            .sortedByDescending { it.totalTimeMs }
    }

    private fun isUserApp(packageName: String): Boolean {
        return try {
            val info = packageManager.getApplicationInfo(packageName, 0)
            val isSystem = (info.flags and ApplicationInfo.FLAG_SYSTEM) != 0
            val isOwn = packageName == context.packageName
            !isSystem && !isOwn
        } catch (e: PackageManager.NameNotFoundException) {
            false
        }
    }

    private fun getAppLabel(packageName: String): String {
        return try {
            val info = packageManager.getApplicationInfo(packageName, 0)
            packageManager.getApplicationLabel(info).toString()
        } catch (e: PackageManager.NameNotFoundException) {
            packageName.substringAfterLast(".")
        }
    }

    private fun getAppIcon(packageName: String): Drawable? {
        return try {
            packageManager.getApplicationIcon(packageName)
        } catch (e: PackageManager.NameNotFoundException) {
            null
        }
    }

    private fun getStartOfDay(offsetDays: Int = 0): Long {
        return Calendar.getInstance().apply {
            set(Calendar.HOUR_OF_DAY, 0)
            set(Calendar.MINUTE, 0)
            set(Calendar.SECOND, 0)
            set(Calendar.MILLISECOND, 0)
            add(Calendar.DAY_OF_YEAR, offsetDays)
        }.timeInMillis
    }
}