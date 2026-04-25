package com.llsit.doneloopandroid.data.repository

import com.llsit.doneloopandroid.domain.model.AppBreakdownItem
import com.llsit.doneloopandroid.domain.model.HourlyUsage
import com.llsit.doneloopandroid.domain.model.InsightsDetail
import com.llsit.doneloopandroid.domain.model.InsightsPeriod
import com.llsit.doneloopandroid.domain.model.WeeklyInsights
import com.llsit.doneloopandroid.domain.repository.AppUsageRepository
import com.llsit.doneloopandroid.domain.repository.FocusRepository
import com.llsit.doneloopandroid.domain.repository.InsightsDetailRepository
import com.llsit.doneloopandroid.domain.repository.InsightsRepository
import com.llsit.doneloopandroid.domain.repository.LimitsRepository
import com.llsit.doneloopandroid.features.dashboard.DayUsage
import java.util.Calendar

class InsightsDetailRepositoryImpl(
    private val usageRepo: AppUsageRepository,
    private val focusRepo: FocusRepository,
    private val limitsRepo: LimitsRepository,
    private val insightsRepo: InsightsRepository
) : InsightsDetailRepository {

    override suspend fun getInsightsDetail(
        period: InsightsPeriod,
        goalMs: Long
    ): InsightsDetail {
        val days = getDaysForPeriod(period)
        val start = days.first().first
        val end = days.last().second
        val prevDays = getPrevDays(period)

        // Parallel data fetch
        val allStats = usageRepo.getUsageForRange(start, end)
        val hourlyRaw = usageRepo.getHourlyUsage(start, end)
        val focusSessions = focusRepo.getSessionsForPeriod(start, end)
        val totalPickups = usageRepo.getPickupsForPeriod(start, end)

        val currTotal = allStats.sumOf { it.totalTimeMs }
        val prevTotal = prevDays.sumOf { (s, e, _) ->
            usageRepo.getUsageForRange(s, e).sumOf { it.totalTimeMs }
        }
        val deltaPercent = if (prevTotal > 0)
            (((currTotal - prevTotal).toFloat() / prevTotal) * 100).toInt()
        else 0

        val dailyTotals = days.map { (s, e, _) ->
            usageRepo.getUsageForRange(s, e).sumOf { it.totalTimeMs }
        }

        // Hourly distribution
        val maxHourMs = hourlyRaw.values.maxOrNull() ?: 1L
        val peakHour = hourlyRaw.maxByOrNull { it.value }?.key ?: 21
        val quietestHour = hourlyRaw.minByOrNull { it.value }?.key ?: 4
        val hourlyList = (0..23).map { h ->
            val ms = hourlyRaw[h] ?: 0L
            HourlyUsage(h, ms, isPeak = ms >= maxHourMs * 0.75f, isNight = h in 0..5)
        }

        // Time-of-day percentages
        val morningMs = (6..11).sumOf { hourlyRaw[it] ?: 0L }
        val afternoonMs = (12..17).sumOf { hourlyRaw[it] ?: 0L }
        val eveningMs = (18..23).sumOf { hourlyRaw[it] ?: 0L }
        val nightMs = (0..5).sumOf { hourlyRaw[it] ?: 0L }
        val safeTotal = (morningMs + afternoonMs + eveningMs + nightMs).coerceAtLeast(1L)

        // App breakdown with limit hit count
        val limits = limitsRepo.getAllLimits()
        val appBreakdown = allStats.take(8).map { stat ->
            val pct = ((stat.totalTimeMs.toFloat() / currTotal.coerceAtLeast(1L)) * 100).toInt()
            AppBreakdownItem(
                packageName = stat.packageName,
                appName = stat.appName,
                icon = stat.icon,
                totalMs = stat.totalTimeMs,
                percentOfTotal = pct
            )
        }

        // Observations
        val weeklyInsights = WeeklyInsights(
            period = period,
            averageDailyMs = if (days.isNotEmpty()) currTotal / days.size else 0L,
            totalMs = currTotal,
            deltaPercent = deltaPercent,
            bestDay = DayUsage("", dailyTotals.minOrNull() ?: 0L),
            worstDay = DayUsage("", dailyTotals.maxOrNull() ?: 0L),
            daysUnderGoal = dailyTotals.count { it <= goalMs },
            totalDays = days.size,
            avgPickupsPerDay = if (days.isNotEmpty()) totalPickups / days.size else 0,
            prevAvgPickupsPerDay = 0,
            focusSessionCount = focusSessions.size,
            totalFocusMs = focusSessions.sumOf { it.durationMs },
            limitsHitCount = 0,
            limitsHitAppCount = 0,
            dailyBreakdown = emptyList()
        )

        return InsightsDetail(
            period = period,
            totalMs = currTotal,
            averageDailyMs = if (days.isNotEmpty()) currTotal / days.size else 0L,
            deltaPercent = deltaPercent,
            daysUnderGoal = dailyTotals.count { it <= goalMs },
            totalDays = days.size,
            totalPickups = totalPickups,
            focusSessionCount = focusSessions.size,
            hourlyDistribution = hourlyList,
            peakHour = peakHour,
            quietestHour = quietestHour,
            morningPercent = ((morningMs.toFloat() / safeTotal) * 100).toInt(),
            afternoonPercent = ((afternoonMs.toFloat() / safeTotal) * 100).toInt(),
            eveningPercent = ((eveningMs.toFloat() / safeTotal) * 100).toInt(),
            nightPercent = ((nightMs.toFloat() / safeTotal) * 100).toInt(),
            appBreakdown = appBreakdown,
            currentStreak = getCurrentStreak(goalMs),
            observations = emptyList()  // populated via GetObservationsUseCase
        )
    }

    override suspend fun getCurrentStreak(goalMs: Long): Int {
        var streak = 0
        var daysAgo = 1  // start from yesterday
        while (true) {
            val start = getStartOfDay(-daysAgo)
            val end = start + 24 * 60 * 60 * 1000L - 1
            val total = usageRepo.getUsageForRange(start, end).sumOf { it.totalTimeMs }
            if (total <= goalMs) {
                streak++; daysAgo++
            } else break
            if (daysAgo > 365) break  // safety cap
        }
        return streak
    }

    override suspend fun exportInsightsCsv(period: InsightsPeriod): String {
        val days = getDaysForPeriod(period)
        val sb = StringBuilder("Date,Total Usage (min),Goal Met\n")
        val goalMs = 3 * 60 * 60 * 1000L  // pulled from settings in real use
        days.forEach { (start, end, label) ->
            val total = usageRepo.getUsageForRange(start, end)
                .sumOf { it.totalTimeMs }
            val mins = total / 60_000
            sb.appendLine("$label,$mins,${total <= goalMs}")
        }
        return sb.toString()
    }

    // ── Helpers (same as InsightsRepositoryImpl) ──────────────────────────────

    private fun getDaysForPeriod(period: InsightsPeriod): List<Triple<Long, Long, String>> {
        val dayLabels = listOf("Mon", "Tue", "Wed", "Thu", "Fri", "Sat", "Sun")
        val count = when (period) {
            InsightsPeriod.WEEK -> 7
            InsightsPeriod.MONTH -> 28
            InsightsPeriod.THIRTY_DAYS -> 30
        }
        return (count - 1 downTo 0).map { daysAgo ->
            val start = getStartOfDay(-daysAgo)
            val end = start + 24 * 60 * 60 * 1000L - 1
            val cal = Calendar.getInstance().apply { timeInMillis = start }
            val dow = cal.get(Calendar.DAY_OF_WEEK)
            val label = if (daysAgo == 0) "Today" else dayLabels[(dow + 5) % 7]
            Triple(start, end, label)
        }
    }

    private fun getPrevDays(period: InsightsPeriod): List<Triple<Long, Long, String>> {
        val count = when (period) {
            InsightsPeriod.WEEK -> 7
            InsightsPeriod.MONTH -> 28
            InsightsPeriod.THIRTY_DAYS -> 30
        }
        return getDaysForPeriod(period).map { (s, e, l) ->
            val offset = count * 24 * 60 * 60 * 1000L
            Triple(s - offset, e - offset, l)
        }
    }

    private fun getStartOfDay(offsetDays: Int = 0): Long =
        Calendar.getInstance().apply {
            set(Calendar.HOUR_OF_DAY, 0); set(Calendar.MINUTE, 0)
            set(Calendar.SECOND, 0); set(Calendar.MILLISECOND, 0)
            add(Calendar.DAY_OF_YEAR, offsetDays)
        }.timeInMillis
}