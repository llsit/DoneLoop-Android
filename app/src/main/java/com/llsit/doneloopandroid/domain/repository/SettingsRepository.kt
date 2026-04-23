package com.llsit.doneloopandroid.domain.repository

import com.llsit.doneloopandroid.features.setting.SettingsUiState

interface SettingsRepository {
    fun getSettings(): SettingsUiState
    fun setDailyGoal(ms: Long)
    fun setResetHour(hour: Int)
    fun setNotif80Pct(enabled: Boolean)
    fun setNotifSummary(enabled: Boolean)
    fun setNotifStreak(enabled: Boolean)
    fun setStrictMode(enabled: Boolean)
    fun setSnoozeDuration(minutes: Int)
    fun clearAllData()
}
