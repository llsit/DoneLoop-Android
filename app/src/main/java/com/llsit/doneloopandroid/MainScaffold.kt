package com.llsit.doneloopandroid

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.navigation3.runtime.entryProvider
import androidx.navigation3.ui.NavDisplay
import com.llsit.doneloopandroid.core.navigation.AppLimitDetailKey
import com.llsit.doneloopandroid.core.navigation.AppNavigator
import com.llsit.doneloopandroid.core.navigation.AppPickerKey
import com.llsit.doneloopandroid.core.navigation.BottomTab
import com.llsit.doneloopandroid.core.navigation.DashboardKey
import com.llsit.doneloopandroid.core.navigation.DoneLoopBottomBar
import com.llsit.doneloopandroid.core.navigation.FocusActiveKey
import com.llsit.doneloopandroid.core.navigation.FocusHistoryKey
import com.llsit.doneloopandroid.core.navigation.FocusKey
import com.llsit.doneloopandroid.core.navigation.InsightsDetailKey
import com.llsit.doneloopandroid.core.navigation.InsightsKey
import com.llsit.doneloopandroid.core.navigation.LimitsKey
import com.llsit.doneloopandroid.core.navigation.SettingsKey
import com.llsit.doneloopandroid.features.applimit.AppLimitDetailScreen
import com.llsit.doneloopandroid.features.dashboard.DashboardScreen
import com.llsit.doneloopandroid.features.focus.FocusScreen
import com.llsit.doneloopandroid.features.focusactive.FocusActiveScreen
import com.llsit.doneloopandroid.features.focushistory.FocusHistoryScreen
import com.llsit.doneloopandroid.features.insights.InsightsScreen
import com.llsit.doneloopandroid.features.insightsdetail.InsightsDetailScreen
import com.llsit.doneloopandroid.features.limits.AppPickerScreen
import com.llsit.doneloopandroid.features.limits.LimitsScreen
import com.llsit.doneloopandroid.features.setting.SettingsScreen
import com.llsit.doneloopandroid.ui.theme.Cream

@Composable
fun MainScaffold(navigator: AppNavigator) {
    Scaffold(
        containerColor = Cream,
        bottomBar = {
            DoneLoopBottomBar(
                currentTab = navigator.currentTab,
                onTabSelected = { navigator.switchTab(it) }
            )
        }
    ) { padding ->
        Box(modifier = Modifier.padding(bottom = padding.calculateBottomPadding())) {
            BottomTab.entries.forEach { tab ->
                val isActive = navigator.currentTab == tab
                AnimatedVisibility(
                    visible = isActive,
                    enter = fadeIn(),
                    exit = fadeOut()
                ) {
                    TabNavDisplay(tab = tab, navigator = navigator)
                }
            }
        }
    }
}

@Composable
fun TabNavDisplay(tab: BottomTab, navigator: AppNavigator) {
    val backStack = when (tab) {
        BottomTab.Dashboard -> navigator.dashboardBackStack
        BottomTab.Limits -> navigator.limitsBackStack
        BottomTab.Focus -> navigator.focusBackStack
        BottomTab.Insights -> navigator.insightsBackStack
        BottomTab.Settings -> navigator.settingsBackStack
    }

    NavDisplay(
        backStack = backStack,
        onBack = { if (backStack.size > 1) backStack.removeLastOrNull() },
        entryProvider = entryProvider {

            // ── Dashboard tab ─────────────────────────────────────────────────
            entry<DashboardKey> {
                DashboardScreen(
                    onSeeAllApps = { navigator.switchTab(BottomTab.Limits) },
                    onStartFocus = { navigator.switchTab(BottomTab.Focus) }
                )
            }

            // ── Limits tab ────────────────────────────────────────────────────
            entry<LimitsKey> {
                LimitsScreen(
                    onPickApp = { navigator.openAppPicker() }
                )
            }

            entry<AppPickerKey> {
                AppPickerScreen(
                    onAppSelected = { packageName ->
                        backStack.removeLastOrNull()
                        navigator.openAppLimitDetail(packageName)
                    },
                    onBack = { navigator.goBack() }
                )
            }

            entry<AppLimitDetailKey> { key ->
                AppLimitDetailScreen(
                    packageName = key.packageName,
                    onBack = { navigator.goBack() }
                )
            }

            // ── Focus tab ─────────────────────────────────────────────────────
            entry<FocusKey> {
                FocusScreen(
                    onStartSession = { minutes, sessionId ->
                        navigator.openFocusSession(minutes, sessionId)
                    },
                    onOpenHistory = { navigator.navigateTo(FocusHistoryKey) }
                )
            }

            entry<FocusActiveKey> { key ->
                FocusActiveScreen(
                    durationMinutes = key.durationMinutes,
                    sessionId = key.sessionId,
                    onFinish = { navigator.goBack() }
                )
            }

            entry<FocusHistoryKey> {
                FocusHistoryScreen(onBack = { navigator.goBack() })
            }

            // ── Insights tab ──────────────────────────────────────────────────
            entry<InsightsKey> {
                InsightsScreen(
                    onSeeDetail = { navigator.openInsightsDetail() }
                )
            }

            entry<InsightsDetailKey> {
                InsightsDetailScreen(
                    onBack = { navigator.goBack() }
                )
            }

            // ── Settings tab ──────────────────────────────────────────────────
            entry<SettingsKey> {
                SettingsScreen(
                    onShowPaywall = {}
                )
            }
        }
    )
}