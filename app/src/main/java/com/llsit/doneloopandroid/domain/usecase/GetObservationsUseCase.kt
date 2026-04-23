package com.llsit.doneloopandroid.domain.usecase

import com.llsit.doneloopandroid.core.toHoursMinutes
import com.llsit.doneloopandroid.domain.model.AppBreakdownItem
import com.llsit.doneloopandroid.domain.model.InsightObservation
import com.llsit.doneloopandroid.domain.model.ObservationType
import com.llsit.doneloopandroid.domain.model.WeeklyInsights
import com.llsit.doneloopandroid.domain.repository.InsightsRepository

class GetObservationsUseCase(
    private val insightsRepository: InsightsRepository
) {
    suspend operator fun invoke(
        insights: WeeklyInsights,
        hourlyDist: Map<Int, Long>,
        appBreakdown: List<AppBreakdownItem>
    ): List<InsightObservation> {
        val observations = mutableListOf<InsightObservation>()

        // Weekend spike check
        val weekendMs = insights.dailyBreakdown
            .filter { it.label in listOf("Sat", "Sun") }
            .sumOf { it.totalMs }
        val weekdayMs = insights.dailyBreakdown
            .filter { it.label !in listOf("Sat", "Sun") }
            .sumOf { it.totalMs }
        val weekdayAvg = if (weekdayMs > 0) weekdayMs / 5 else 0L
        val weekendAvg = if (weekendMs > 0) weekendMs / 2 else 0L
        if (weekendAvg > weekdayAvg * 1.5f) {
            val ratio = (weekendAvg.toFloat() / weekdayAvg).let {
                "%.1f".format(it)
            }
            observations.add(
                InsightObservation(
                    type = ObservationType.WARNING,
                    title = "Weekend usage spikes",
                    body = "You use ${ratio}× more screen time on weekends. Consider setting stricter weekend limits."
                )
            )
        }

        // Top app trend check (needs prev period — simplified)
        if (insights.deltaPercent < -10) {
            observations.add(
                InsightObservation(
                    type = ObservationType.POSITIVE,
                    title = "Usage trending down",
                    body = "Your total screen time dropped ${-insights.deltaPercent}% vs last period. Great progress."
                )
            )
        } else if (insights.deltaPercent > 10) {
            observations.add(
                InsightObservation(
                    type = ObservationType.WARNING,
                    title = "Usage trending up",
                    body = "Screen time is up ${insights.deltaPercent}% vs last period. Check your limits."
                )
            )
        }

        // Peak hour observation
        val peakHour = hourlyDist.maxByOrNull { it.value }?.key
        if (peakHour != null) {
            val timeLabel = when (peakHour) {
                in 6..11 -> "morning ($peakHour am)"
                in 12..17 -> "afternoon (${peakHour - 12} pm)"
                in 18..21 -> "evening ($peakHour pm)"
                else -> "night ($peakHour pm)"
            }
            val peakPct = ((hourlyDist[peakHour] ?: 0L).toFloat() /
                    insights.totalMs * 100).toInt()
            if (peakPct > 25) {
                observations.add(
                    InsightObservation(
                        type = ObservationType.NEUTRAL,
                        title = "Most active in the $timeLabel",
                        body = "$peakPct% of your daily usage happens then. Try a scheduled focus block."
                    )
                )
            }
        }

        // Focus sessions positive
        if (insights.focusSessionCount >= 3) {
            observations.add(
                InsightObservation(
                    type = ObservationType.POSITIVE,
                    title = "${insights.focusSessionCount} focus sessions this week",
                    body = "You spent ${insights.totalFocusMs.toHoursMinutes()} in focused work. Keep the habit going."
                )
            )
        }

        return observations
    }
}