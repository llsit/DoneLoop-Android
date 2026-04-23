package com.llsit.doneloopandroid.data.repository

import android.app.AppOpsManager
import android.app.usage.UsageEvents
import android.app.usage.UsageStatsManager
import android.content.Context
import android.content.pm.ApplicationInfo
import android.content.pm.PackageManager
import android.graphics.drawable.Drawable
import android.os.Build
import android.os.Process
import com.llsit.doneloopandroid.core.getStartOfDay
import com.llsit.doneloopandroid.domain.model.AppUsageStat
import com.llsit.doneloopandroid.domain.repository.AppUsageRepository
import com.llsit.doneloopandroid.features.dashboard.DayUsage
import java.util.Calendar

class AppUsageRepositoryImpl(private val context: Context) : AppUsageRepository {

    private val usageStatsManager =
        context.getSystemService(Context.USAGE_STATS_SERVICE) as UsageStatsManager

    private val packageManager = context.packageManager

    override fun hasUsagePermission(): Boolean {
        val appOps = context.getSystemService(Context.APP_OPS_SERVICE) as AppOpsManager
        val mode = appOps.checkOpNoThrow(
            AppOpsManager.OPSTR_GET_USAGE_STATS,
            Process.myUid(),
            context.packageName,
        )
        return mode == AppOpsManager.MODE_ALLOWED
    }

    override fun getUsageToday(): List<AppUsageStat> {
        val end = System.currentTimeMillis()
        val start = getStartOfDay()
        return queryUsage(start, end)
    }

    override fun getUsageYesterday(): List<AppUsageStat> {
        val endOfYesterday = getStartOfDay() - 1
        val startOfYesterday = getStartOfDayOffset(offsetDays = -1)
        return queryUsage(startOfYesterday, endOfYesterday)
    }

    override fun getUsageForApp(packageName: String): Long {
        return getUsageToday()
            .find { it.packageName == packageName }
            ?.totalTimeMs ?: 0L
    }

    override fun getWeeklyTotals(): List<DayUsage> {
        val dayLabels = listOf("Mon", "Tue", "Wed", "Thu", "Fri", "Sat", "Sun")

        return (6 downTo 0).map { daysAgo ->
            val dayStart = getStartOfDayOffset(offsetDays = -daysAgo)
            val dayEnd = dayStart + (24 * 60 * 60 * 1000L) - 1

            val total = queryUsage(dayStart, dayEnd).sumOf { it.totalTimeMs }

            val cal = Calendar.getInstance().apply { timeInMillis = dayStart }
            val dow = cal[Calendar.DAY_OF_WEEK] // Sun=1
            val label = dayLabels[(dow + 5) % 7]   // convert to Mon=0 index

            DayUsage(
                label = label,
                totalMs = total,
                isToday = daysAgo == 0
            )
        }
    }

    override fun getPickupsToday(): Int {
        val end = System.currentTimeMillis()
        val start = getStartOfDay()

        val events = usageStatsManager.queryEvents(start, end)
        val event = UsageEvents.Event()
        var count = 0

        while (events.hasNextEvent()) {
            events.getNextEvent(event)
            if (event.eventType == UsageEvents.Event.ACTIVITY_RESUMED) {
                count++
            }
        }
        return count
    }

    private fun queryUsage(start: Long, end: Long): List<AppUsageStat> {
        val stats = usageStatsManager.queryUsageStats(
            UsageStatsManager.INTERVAL_DAILY,
            start,
            end,
        ) ?: return emptyList()

        return stats
            .filter { it.totalTimeInForeground > 1000 }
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
            val info = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                packageManager.getApplicationInfo(packageName, PackageManager.ApplicationInfoFlags.of(0))
            } else {
                @Suppress("DEPRECATION")
                packageManager.getApplicationInfo(packageName, 0)
            }
            val isSystem = (info.flags and ApplicationInfo.FLAG_SYSTEM) != 0
            val isOwn = packageName == context.packageName
            !isSystem && !isOwn
        } catch (_: PackageManager.NameNotFoundException) {
            false
        }
    }

    override fun getAppLabel(packageName: String): String {
        return try {
            val info = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                packageManager.getApplicationInfo(packageName, PackageManager.ApplicationInfoFlags.of(0))
            } else {
                @Suppress("DEPRECATION")
                packageManager.getApplicationInfo(packageName, 0)
            }
            packageManager.getApplicationLabel(info).toString()
        } catch (_: PackageManager.NameNotFoundException) {
            packageName.substringAfterLast(".")
        }
    }

    override fun getAppIcon(packageName: String): Drawable? {
        return try {
            packageManager.getApplicationIcon(packageName)
        } catch (_: PackageManager.NameNotFoundException) {
            null
        }
    }

    override fun getAllInstalledApps(): List<AppUsageStat> {
        val apps = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            packageManager.getInstalledApplications(PackageManager.ApplicationInfoFlags.of(PackageManager.GET_META_DATA.toLong()))
        } else {
            @Suppress("DEPRECATION")
            packageManager.getInstalledApplications(PackageManager.GET_META_DATA)
        }
        return apps
            .filter { (it.flags and ApplicationInfo.FLAG_SYSTEM) == 0 }
            .filter { it.packageName != context.packageName }
            .map { info ->
                AppUsageStat(
                    packageName = info.packageName,
                    appName = packageManager.getApplicationLabel(info).toString(),
                    icon = packageManager.getApplicationIcon(info.packageName),
                    totalTimeMs = 0L,
                    lastUsed = 0L
                )
            }
            .sortedBy { it.appName }
    }

    private fun getStartOfDayOffset(offsetDays: Int = 0): Long {
        return Calendar.getInstance().apply {
            set(Calendar.HOUR_OF_DAY, 0)
            set(Calendar.MINUTE, 0)
            set(Calendar.SECOND, 0)
            set(Calendar.MILLISECOND, 0)
            add(Calendar.DAY_OF_YEAR, offsetDays)
        }.timeInMillis
    }

    override fun getUsageForRange(start: Long, end: Long): List<AppUsageStat> {
        val stats = usageStatsManager.queryUsageStats(
            UsageStatsManager.INTERVAL_DAILY, start, end
        ) ?: return emptyList()

        return stats
            .filter { it.totalTimeInForeground > 1000 }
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

    override fun getPickupsForPeriod(start: Long, end: Long): Int {
        val events = usageStatsManager.queryEvents(start, end)
        val event = UsageEvents.Event()
        var count = 0
        while (events.hasNextEvent()) {
            events.getNextEvent(event)
            if (event.eventType == UsageEvents.Event.ACTIVITY_RESUMED) count++
        }
        return count
    }

    override fun getHourlyUsage(start: Long, end: Long): Map<Int, Long> {
        val events = usageStatsManager.queryEvents(start, end)
        val event = UsageEvents.Event()
        val hourMap = mutableMapOf<Int, Long>()
        var lastFgTime = 0L
        var lastFgPackage = ""

        while (events.hasNextEvent()) {
            events.getNextEvent(event)
            when (event.eventType) {
                UsageEvents.Event.ACTIVITY_RESUMED -> {
                    lastFgTime = event.timeStamp
                    lastFgPackage = event.packageName
                }

                UsageEvents.Event.ACTIVITY_PAUSED -> {
                    if (lastFgPackage == event.packageName && (lastFgTime > 0)) {
                        val duration = event.timeStamp - lastFgTime
                        val hour = Calendar.getInstance()
                            .apply { timeInMillis = lastFgTime }[Calendar.HOUR_OF_DAY]
                        hourMap[hour] = (hourMap[hour] ?: 0L) + duration
                        lastFgTime = 0L
                    }
                }
            }
        }
        return hourMap
    }
}