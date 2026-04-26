package com.llsit.doneloopandroid.domain.model

import com.llsit.doneloopandroid.features.dashboard.DayUsage

data class AppLimitDetail(
    val packageName: String,
    val appName: String,
    val icon: android.graphics.drawable.Drawable?,
    val todayUsedMs: Long,
    val dailyLimitMs: Long,
    val weeklyAvgMs: Long,
    val limitsHitThisWeek: Int,
    val weeklyBreakdown: List<DayUsage>,
    val isEnabled: Boolean,
    val isBlockedInFocus: Boolean,
    val allowSnooze: Boolean,
    val snoozeDurationMinutes: Int,
) {
    val isOverLimit: Boolean get() = todayUsedMs > dailyLimitMs
    val overageMs: Long get() = (todayUsedMs - dailyLimitMs).coerceAtLeast(0L)
    val progress: Float get() = (todayUsedMs.toFloat() / dailyLimitMs).coerceIn(0f, 1.5f)
    val remainingMs: Long get() = (dailyLimitMs - todayUsedMs).coerceAtLeast(0L)
}

data class UpdateLimitRequest(
    val packageName: String,
    val dailyLimitMs: Long,
    val isEnabled: Boolean,
    val isBlockedInFocus: Boolean,
    val allowSnooze: Boolean,
    val snoozeDurationMinutes: Int,
)