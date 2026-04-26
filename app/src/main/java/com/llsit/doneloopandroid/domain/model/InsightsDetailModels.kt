package com.llsit.doneloopandroid.domain.model

data class InsightsDetail(
    val period: InsightsPeriod,
    val totalMs: Long,
    val averageDailyMs: Long,
    val deltaPercent: Int,
    val daysUnderGoal: Int,
    val totalDays: Int,
    val totalPickups: Int,
    val focusSessionCount: Int,
    val hourlyDistribution: List<HourlyUsage>,
    val peakHour: Int,
    val quietestHour: Int,
    val morningPercent: Int,     // 6am–12pm
    val afternoonPercent: Int,   // 12pm–6pm
    val eveningPercent: Int,     // 6pm–midnight
    val nightPercent: Int,       // midnight–6am
    val appBreakdown: List<AppBreakdownItem>,
    val currentStreak: Int,
    val observations: List<InsightObservation>,
)

data class HourlyUsage(
    val hour: Int,               // 0–23
    val totalMs: Long,
    val isPeak: Boolean = false,
    val isNight: Boolean = false, // 0–5
)