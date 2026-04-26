package com.llsit.doneloopandroid.core.navigation

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.TrendingDown
import androidx.compose.material.icons.outlined.BarChart
import androidx.compose.material.icons.outlined.Settings
import androidx.compose.material.icons.outlined.Timer
import androidx.compose.material.icons.outlined.TrackChanges
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.navigation3.runtime.NavKey

enum class BottomTab(
    val label: String,
    val icon: ImageVector,
    val rootKey: NavKey,
) {
    Dashboard("Today", Icons.Outlined.BarChart, DashboardKey),
    Limits("Limits", Icons.Outlined.Timer, LimitsKey),
    Focus("Focus", Icons.Outlined.TrackChanges, FocusKey),
    Insights("Insights", Icons.AutoMirrored.Outlined.TrendingDown, InsightsKey),
    Settings("Settings", Icons.Outlined.Settings, SettingsKey),
}