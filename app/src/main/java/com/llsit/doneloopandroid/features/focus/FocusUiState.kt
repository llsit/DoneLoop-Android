package com.llsit.doneloopandroid.features.focus

import com.llsit.doneloopandroid.domain.model.AppUsageStat

data class FocusUiState(
    val selectedMinutes: Int = 25,
    val blockedApps: List<AppUsageStat> = emptyList(),
    val sessionsToday: Int = 0,
    val totalFocusedMsToday: Long = 0L,
    val isLoading: Boolean = false
)

data class FocusActiveUiState(
    val totalDurationMs: Long = 0L,
    val remainingMs: Long = 0L,
    val isPaused: Boolean = false,
    val isFinished: Boolean = false,
    val blockedApps: List<String> = emptyList()  // packageNames
) {
    val progress: Float
        get() = if (totalDurationMs == 0L) 0f
        else 1f - (remainingMs.toFloat() / totalDurationMs)
    val elapsedMs: Long get() = totalDurationMs - remainingMs
}