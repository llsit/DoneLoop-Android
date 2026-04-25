package com.llsit.doneloopandroid.data.repository

import com.llsit.doneloopandroid.domain.model.AppLimitDetail
import com.llsit.doneloopandroid.domain.model.UpdateLimitRequest
import com.llsit.doneloopandroid.domain.repository.AppLimitDetailRepository
import com.llsit.doneloopandroid.domain.repository.AppUsageRepository
import com.llsit.doneloopandroid.domain.repository.LimitsRepository
import com.llsit.doneloopandroid.domain.repository.SettingsRepository
import com.llsit.doneloopandroid.features.dashboard.DayUsage
import java.util.Calendar

class AppLimitDetailRepositoryImpl(
    private val limitsRepo: LimitsRepository,
    private val usageRepo: AppUsageRepository,
    private val settingsRepo: SettingsRepository,
) : AppLimitDetailRepository {

    override suspend fun getAppLimitDetail(packageName: String): AppLimitDetail? {
        val limit = limitsRepo.getLimitFor(packageName) ?: return null
        val todayUsage = usageRepo.getUsageForApp(packageName)
        val weeklyBreakdown = getWeeklyUsage(packageName)
        val weeklyAvg = if (weeklyBreakdown.isNotEmpty())
            weeklyBreakdown.sumOf { it.totalMs } / weeklyBreakdown.size
        else 0L
        val limitsHit = weeklyBreakdown.count { it.totalMs >= limit.dailyLimitMs }
        val snoozeMinutes = settingsRepo.getSettings().snoozeDurationMinutes

        return AppLimitDetail(
            packageName = packageName,
            appName = usageRepo.getAppLabel(packageName),
            icon = usageRepo.getAppIcon(packageName),
            todayUsedMs = todayUsage,
            dailyLimitMs = limit.dailyLimitMs,
            weeklyAvgMs = weeklyAvg,
            limitsHitThisWeek = limitsHit,
            weeklyBreakdown = weeklyBreakdown,
            isEnabled = limit.isEnabled,
            isBlockedInFocus = limit.isBlockedInFocus,
            allowSnooze = true,
            snoozeDurationMinutes = snoozeMinutes
        )
    }

    override suspend fun updateLimit(request: UpdateLimitRequest) {
        limitsRepo.setLimit(
            packageName = request.packageName,
            dailyLimitMs = request.dailyLimitMs,
            blockInFocus = request.isBlockedInFocus
        )
        limitsRepo.toggleLimit(request.packageName, request.isEnabled)
    }

    override suspend fun deleteLimit(packageName: String) =
        limitsRepo.removeLimit(packageName)

    override suspend fun getWeeklyUsage(packageName: String): List<DayUsage> {
        val dayLabels = listOf("Mon", "Tue", "Wed", "Thu", "Fri", "Sat", "Sun")
        return (6 downTo 0).map { daysAgo ->
            val start = getStartOfDay(-daysAgo)
            val end = start + (24 * 60 * 60 * 1000L) - 1
            val total = usageRepo.getUsageForRange(start, end)
                .find { it.packageName == packageName }
                ?.totalTimeMs ?: 0L
            val cal = Calendar.getInstance().apply { timeInMillis = start }
            val dow = cal[Calendar.DAY_OF_WEEK]
            val label = if (daysAgo == 0) "Today"
            else dayLabels[(dow + 5) % 7]
            DayUsage(label = label, totalMs = total, isToday = daysAgo == 0)
        }
    }

    private fun getStartOfDay(offsetDays: Int = 0): Long =
        Calendar.getInstance().apply {
            set(Calendar.HOUR_OF_DAY, 0); set(Calendar.MINUTE, 0)
            set(Calendar.SECOND, 0); set(Calendar.MILLISECOND, 0)
            add(Calendar.DAY_OF_YEAR, offsetDays)
        }.timeInMillis
}