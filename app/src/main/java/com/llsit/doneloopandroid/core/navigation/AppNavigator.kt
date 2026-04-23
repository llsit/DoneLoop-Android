package com.llsit.doneloopandroid.core.navigation

import androidx.compose.runtime.Composable
import androidx.compose.runtime.Stable
import androidx.compose.runtime.compositionLocalOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.navigation3.runtime.NavBackStack
import androidx.navigation3.runtime.NavKey
import androidx.navigation3.runtime.rememberNavBackStack

@Stable
class AppNavigator(
    val rootBackStack: NavBackStack<NavKey>,
    val dashboardBackStack: NavBackStack<NavKey>,
    val limitsBackStack: NavBackStack<NavKey>,
    val focusBackStack: NavBackStack<NavKey>,
    val insightsBackStack: NavBackStack<NavKey>,
    val settingsBackStack: NavBackStack<NavKey>,
) {
    // Current active tab
    var currentTab by mutableStateOf(BottomTab.Dashboard)
        private set

    val activeTabBackStack: NavBackStack<NavKey>
        get() = when (currentTab) {
            BottomTab.Dashboard -> dashboardBackStack
            BottomTab.Limits -> limitsBackStack
            BottomTab.Focus -> focusBackStack
            BottomTab.Insights -> insightsBackStack
            BottomTab.Settings -> settingsBackStack
        }

    // ── Tab switching ─────────────────────────────────────────────────────────

    fun switchTab(tab: BottomTab) {
        currentTab = tab
    }

    // ── Navigation actions ────────────────────────────────────────────────────

    fun navigateTo(key: NavKey) = activeTabBackStack.add(key)

    fun goBack() {
        if (activeTabBackStack.size > 1) {
            activeTabBackStack.removeLastOrNull()
        }
    }

    fun popToRoot() {
        val root = activeTabBackStack.firstOrNull() ?: return
        activeTabBackStack.clear()
        activeTabBackStack.add(root)
    }

    // ── Onboarding → Main ─────────────────────────────────────────────────────

    fun completeOnboarding() {
        rootBackStack.clear()
        rootBackStack.add(DashboardKey)  // swaps to main scaffold
    }

    // ── Shortcut helpers ──────────────────────────────────────────────────────

    fun openAppPicker() = limitsBackStack.add(AppPickerKey)
    fun openAppLimitDetail(packageName: String) =
        limitsBackStack.add(AppLimitDetailKey(packageName))

    fun openFocusSession(durationMinutes: Int, sessionId: Int) =
        focusBackStack.add(FocusActiveKey(durationMinutes, sessionId))

    fun openInsightsDetail() = insightsBackStack.add(InsightsDetailKey)
}

// CompositionLocal so any composable can access navigator without prop drilling
val LocalNavigator = compositionLocalOf<AppNavigator> {
    error("No AppNavigator provided")
}

@Composable
fun rememberAppNavigator(startOnboarding: Boolean): AppNavigator {
    val rootBackStack = rememberNavBackStack(if (startOnboarding) OnboardingKey else DashboardKey)
    val dashboardBackStack = rememberNavBackStack(DashboardKey)
    val limitsBackStack = rememberNavBackStack(LimitsKey)
    val focusBackStack = rememberNavBackStack(FocusKey)
    val insightsBackStack = rememberNavBackStack(InsightsKey)
    val settingsBackStack = rememberNavBackStack(SettingsKey)

    return remember(
        rootBackStack,
        dashboardBackStack,
        limitsBackStack,
        focusBackStack,
        insightsBackStack,
        settingsBackStack,
    ) {
        AppNavigator(
            rootBackStack = rootBackStack,
            dashboardBackStack = dashboardBackStack,
            limitsBackStack = limitsBackStack,
            focusBackStack = focusBackStack,
            insightsBackStack = insightsBackStack,
            settingsBackStack = settingsBackStack,
        )
    }
}