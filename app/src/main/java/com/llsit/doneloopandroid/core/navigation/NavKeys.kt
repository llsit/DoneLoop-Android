package com.llsit.doneloopandroid.core.navigation

import androidx.navigation3.runtime.NavKey
import kotlinx.serialization.Serializable

// ── Onboarding ────────────────────────────────────────────────────────────────
@Serializable
data object OnboardingKey : NavKey

@Serializable
data object PermissionsKey : NavKey

// ── Main (bottom tab) destinations ────────────────────────────────────────────
@Serializable
data object DashboardKey : NavKey

@Serializable
data object LimitsKey : NavKey

@Serializable
data object FocusKey : NavKey

@Serializable
data object InsightsKey : NavKey

@Serializable
data object SettingsKey : NavKey

// ── Stack screens (push on top of tabs) ──────────────────────────────────────
@Serializable
data object AppPickerKey : NavKey         // pick app to limit

@Serializable
data class AppLimitDetailKey(
    val packageName: String               // edit existing limit
) : NavKey

@Serializable
data class FocusActiveKey(
    val durationMinutes: Int,
    val sessionId: Int
) : NavKey

@Serializable
data object InsightsDetailKey : NavKey    // weekly deep dive

@Serializable
data object FocusHistoryKey : NavKey