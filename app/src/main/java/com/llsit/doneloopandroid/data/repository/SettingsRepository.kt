package com.llsit.doneloopandroid.data.repository

import android.content.Context
import com.llsit.doneloopandroid.features.setting.SettingsUiState

class SettingsRepository(private val context: Context) {

    private val prefs = context.getSharedPreferences("settings", Context.MODE_PRIVATE)

    fun getSettings(): SettingsUiState = SettingsUiState(
        dailyGoalMs = prefs.getLong("daily_goal_ms", 3 * 60 * 60 * 1000L),
        resetHour = prefs.getInt("reset_hour", 0),
        show80PercentWarning = prefs.getBoolean("notif_80pct", true),
        showDailySummary = prefs.getBoolean("notif_summary", true),
        showStreakReminders = prefs.getBoolean("notif_streak", false),
        strictMode = prefs.getBoolean("strict_mode", false),
        snoozeDurationMinutes = prefs.getInt("snooze_minutes", 5),
        isPro = prefs.getBoolean("is_pro", false),
        appVersion = getAppVersion()
    )

    fun setDailyGoal(ms: Long) = prefs.edit().putLong("daily_goal_ms", ms).apply()
    fun setResetHour(hour: Int) = prefs.edit().putInt("reset_hour", hour).apply()
    fun setNotif80Pct(enabled: Boolean) = prefs.edit().putBoolean("notif_80pct", enabled).apply()
    fun setNotifSummary(enabled: Boolean) =
        prefs.edit().putBoolean("notif_summary", enabled).apply()

    fun setNotifStreak(enabled: Boolean) = prefs.edit().putBoolean("notif_streak", enabled).apply()
    fun setStrictMode(enabled: Boolean) = prefs.edit().putBoolean("strict_mode", enabled).apply()
    fun setSnoozeDuration(minutes: Int) = prefs.edit().putInt("snooze_minutes", minutes).apply()

    fun clearAllData() {
        prefs.edit().clear().apply()
        // Also clear Room DB
    }

    private fun getAppVersion(): String = try {
        context.packageManager
            .getPackageInfo(context.packageName, 0)
            .versionName ?: "1.0.0"
    } catch (e: Exception) {
        "1.0.0"
    }
}