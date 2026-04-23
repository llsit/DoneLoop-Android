package com.llsit.doneloopandroid.features.setting

data class SettingsUiState(
    val dailyGoalMs: Long = 3 * 60 * 60 * 1000L,
    val resetHour: Int = 0,              // 0 = midnight
    val show80PercentWarning: Boolean = true,
    val showDailySummary: Boolean = true,
    val showStreakReminders: Boolean = false,
    val strictMode: Boolean = false,     // Pro only
    val snoozeDurationMinutes: Int = 5,
    val isPro: Boolean = false,
    val appVersion: String = "1.0.0"
)