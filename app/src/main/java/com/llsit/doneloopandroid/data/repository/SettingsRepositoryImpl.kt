package com.llsit.doneloopandroid.data.repository

import android.content.Context
import android.content.SharedPreferences
import androidx.core.content.edit
import com.llsit.doneloopandroid.domain.repository.SettingsRepository
import com.llsit.doneloopandroid.features.setting.SettingsUiState

class SettingsRepositoryImpl(
    private val prefs: SharedPreferences,
    private val context: Context
) : SettingsRepository {

    override fun getSettings(): SettingsUiState = SettingsUiState(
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

    override fun setDailyGoal(ms: Long) = prefs.edit { putLong("daily_goal_ms", ms) }
    override fun setResetHour(hour: Int) = prefs.edit { putInt("reset_hour", hour) }
    override fun setNotif80Pct(enabled: Boolean) = prefs.edit { putBoolean("notif_80pct", enabled) }
    override fun setNotifSummary(enabled: Boolean) =
        prefs.edit { putBoolean("notif_summary", enabled) }

    override fun setNotifStreak(enabled: Boolean) = prefs.edit { putBoolean("notif_streak", enabled) }
    override fun setStrictMode(enabled: Boolean) = prefs.edit { putBoolean("strict_mode", enabled) }
    override fun setSnoozeDuration(minutes: Int) = prefs.edit { putInt("snooze_minutes", minutes) }

    override fun clearAllData() {
        prefs.edit { clear() }
        // Also clear Room DB
    }

    private fun getAppVersion(): String = try {
        context.packageManager
            .getPackageInfo(context.packageName, 0)
            .versionName ?: "1.0.0"
    } catch (_: Exception) {
        "1.0.0"
    }
}
