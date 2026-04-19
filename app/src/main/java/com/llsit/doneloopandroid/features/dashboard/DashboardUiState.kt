package com.llsit.doneloopandroid.features.dashboard

import android.graphics.drawable.Drawable

data class DashboardUiState(
    val todayTotalMs: Long = 0L,
    val dailyGoalMs: Long = 3 * 60 * 60 * 1000L,
    val deltaVsYesterdayMs: Long = 0L,
    val pickupsToday: Int = 0,
    val topApps: List<AppUsageItem> = emptyList(),
    val weeklyData: List<DayUsage> = emptyList(),
    val currentStreak: Int = 0,
    val isLoading: Boolean = true
)

data class AppUsageItem(
    val packageName: String,
    val appName: String,
    val icon: Drawable?,
    val usedMs: Long,
    val limitMs: Long?
)

data class DayUsage(
    val label: String,
    val totalMs: Long,
    val isToday: Boolean = false
)