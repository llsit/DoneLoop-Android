package com.llsit.doneloopandroid.domain.model

import com.llsit.doneloopandroid.features.dashboard.DayUsage

data class WeeklyInsights(
    val period: InsightsPeriod,
    val averageDailyMs: Long,
    val totalMs: Long,
    val deltaPercent: Int,
    val bestDay: DayUsage,
    val worstDay: DayUsage,
    val daysUnderGoal: Int,
    val totalDays: Int,
    val avgPickupsPerDay: Int,
    val prevAvgPickupsPerDay: Int,
    val focusSessionCount: Int,
    val totalFocusMs: Long,
    val limitsHitCount: Int,
    val limitsHitAppCount: Int,
    val dailyBreakdown: List<DayUsage>,
)

data class AppBreakdownItem(
    val packageName: String,
    val appName: String,
    val icon: android.graphics.drawable.Drawable?,
    val totalMs: Long,
    val percentOfTotal: Int,
)

data class InsightObservation(
    val type: ObservationType,
    val title: String,
    val body: String,
)

enum class ObservationType {
    WARNING, POSITIVE, NEUTRAL
}

enum class InsightsPeriod { WEEK, MONTH, THIRTY_DAYS }

val InsightsPeriod.label: String
    get() = when (this) {
        InsightsPeriod.WEEK -> "week"
        InsightsPeriod.MONTH -> "month"
        InsightsPeriod.THIRTY_DAYS -> "30 days"
    }