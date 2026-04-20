package com.llsit.doneloopandroid.features.limits

import android.graphics.drawable.Drawable

import com.llsit.doneloopandroid.domain.model.AppUsageStat

data class LimitsUiState(
    val activeLimits: List<LimitedAppItem> = emptyList(),
    val pausedLimits: List<LimitedAppItem> = emptyList(),
    val availableApps: List<AppUsageStat> = emptyList(),
    val totalLimitsSet: Int = 0,
    val limitsHitToday: Int = 0,
    val isLoading: Boolean = true
)

data class LimitedAppItem(
    val packageName: String,
    val appName: String,
    val icon: Drawable?,
    val usedMs: Long,
    val limitMs: Long,
    val isEnabled: Boolean,
    val isBlockedInFocus: Boolean
) {
    val progress: Float get() = (usedMs.toFloat() / limitMs).coerceIn(0f, 1f)
    val isOverLimit: Boolean get() = usedMs >= limitMs
    val remainingMs: Long get() = (limitMs - usedMs).coerceAtLeast(0L)
}