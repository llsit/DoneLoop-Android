package com.llsit.doneloopandroid.data.repository

import com.llsit.doneloopandroid.domain.model.AppBreakdownItem
import com.llsit.doneloopandroid.domain.model.InsightsPeriod
import com.llsit.doneloopandroid.domain.model.WeeklyInsights
import com.llsit.doneloopandroid.domain.repository.AppUsageRepository
import com.llsit.doneloopandroid.domain.repository.FocusRepository
import com.llsit.doneloopandroid.domain.repository.InsightsRepository
import com.llsit.doneloopandroid.domain.repository.LimitsRepository
import com.llsit.doneloopandroid.features.dashboard.DayUsage
import java.util.Calendar

class InsightsRepositoryImpl(
    private val usageRepo: AppUsageRepository,
    private val focusRepo: FocusRepository,
    private val limitsRepo: LimitsRepository
) : InsightsRepository {

    override suspend fun getWeeklyInsights(
        period: InsightsPeriod,
        goalMs: Long
    ): WeeklyInsights {
        val days = getDaysForPeriod(period)
        val prevDays = getPrevDaysForPeriod(period)

        val dailyBreakdown = days.map { (start, end, label) ->
            val total = queryDayTotal(start, end)
            DayUsage(label = label, totalMs = total, isToday = label == "Today")
        }

        val prevTotal = prevDays.sumOf { (start, end, _) -> queryDayTotal(start, end) }
        val currTotal = dailyBreakdown.sumOf { it.totalMs }

        val deltaPercent = if (prevTotal > 0)
            (((currTotal - prevTotal).toFloat() / prevTotal) * 100).toInt()
        else 0

        val focusSessions = focusRepo.getSessionsForPeriod(
            days.first().first, days.last().second
        )

        val limitsHit = limitsRepo.getLimitsHitCount(
            days.first().first, days.last().second
        )

        return WeeklyInsights(
            period = period,
            averageDailyMs = if (days.isNotEmpty()) currTotal / days.size else 0L,
            totalMs = currTotal,
            deltaPercent = deltaPercent,
            bestDay = dailyBreakdown.minByOrNull { it.totalMs }
                ?: DayUsage("—", 0L),
            worstDay = dailyBreakdown.maxByOrNull { it.totalMs }
                ?: DayUsage("—", 0L),
            daysUnderGoal = dailyBreakdown.count { it.totalMs <= goalMs },
            totalDays = days.size,
            avgPickupsPerDay = usageRepo.getPickupsForPeriod(
                days.first().first, days.last().second
            ) / days.size.coerceAtLeast(1),
            prevAvgPickupsPerDay = 0,
            focusSessionCount = focusSessions.size,
            totalFocusMs = focusSessions.sumOf { it.durationMs },
            limitsHitCount = limitsHit.total,
            limitsHitAppCount = limitsHit.appCount,
            dailyBreakdown = dailyBreakdown
        )
    }

    override suspend fun getAppBreakdown(
        period: InsightsPeriod
    ): List<AppBreakdownItem> {
        val days = getDaysForPeriod(period)
        val start = days.first().first
        val end = days.last().second

        val stats = usageRepo.getUsageForRange(start, end)
        val total = stats.sumOf { it.totalTimeMs }.coerceAtLeast(1L)

        return stats.take(8).map { stat ->
            AppBreakdownItem(
                packageName = stat.packageName,
                appName = stat.appName,
                icon = stat.icon,
                totalMs = stat.totalTimeMs,
                percentOfTotal = ((stat.totalTimeMs.toFloat() / total) * 100).toInt()
            )
        }
    }

    override suspend fun getHourlyDistribution(
        period: InsightsPeriod
    ): Map<Int, Long> {
        val days = getDaysForPeriod(period)
        return usageRepo.getHourlyUsage(days.first().first, days.last().second)
    }

    // ── Helpers ───────────────────────────────────────────────────────────────

    private suspend fun queryDayTotal(start: Long, end: Long): Long =
        usageRepo.getUsageForRange(start, end).sumOf { it.totalTimeMs }

    private fun getDaysForPeriod(
        period: InsightsPeriod
    ): List<Triple<Long, Long, String>> {
        val dayLabels = listOf("Mon","Tue","Wed","Thu","Fri","Sat","Sun")
        val count = when (period) {
            InsightsPeriod.WEEK        -> 7
            InsightsPeriod.MONTH       -> 28
            InsightsPeriod.THIRTY_DAYS -> 30
        }
        return (count - 1 downTo 0).map { daysAgo ->
            val start = getStartOfDay(-daysAgo)
            val end = start + 24 * 60 * 60 * 1000L - 1
            val cal = Calendar.getInstance().apply { timeInMillis = start }
            val dow = cal.get(Calendar.DAY_OF_WEEK)
            val label = if (daysAgo == 0) "Today"
            else dayLabels[(dow + 5) % 7]
            Triple(start, end, label)
        }
    }

    private fun getPrevDaysForPeriod(
        period: InsightsPeriod
    ): List<Triple<Long, Long, String>> {
        val count = when (period) {
            InsightsPeriod.WEEK        -> 7
            InsightsPeriod.MONTH       -> 28
            InsightsPeriod.THIRTY_DAYS -> 30
        }
        return getDaysForPeriod(period).map { (start, end, label) ->
            Triple(
                start - count * 24 * 60 * 60 * 1000L,
                end   - count * 24 * 60 * 60 * 1000L,
                label
            )
        }
    }

    private fun getStartOfDay(offsetDays: Int = 0): Long =
        Calendar.getInstance().apply {
            set(Calendar.HOUR_OF_DAY, 0)
            set(Calendar.MINUTE, 0)
            set(Calendar.SECOND, 0)
            set(Calendar.MILLISECOND, 0)
            add(Calendar.DAY_OF_YEAR, offsetDays)
        }.timeInMillis
}