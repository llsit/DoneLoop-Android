package com.llsit.doneloopandroid.core.navigation

import androidx.compose.foundation.background
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.navigation3.runtime.entryProvider
import androidx.navigation3.ui.NavDisplay
import com.llsit.doneloopandroid.MainScaffold
import com.llsit.doneloopandroid.features.onboarding.OnboardingScreen
import com.llsit.doneloopandroid.features.permission.PermissionsScreen

@Composable
fun RootNavDisplay(navigator: AppNavigator) {
    NavDisplay(
        backStack = navigator.rootBackStack,
        onBack = { navigator.rootBackStack.removeLastOrNull() },
        entryProvider = entryProvider {

            // ── Onboarding flow ───────────────────────────────────────────────
            entry<OnboardingKey> {
                OnboardingScreen(
                    onComplete = { navigator.rootBackStack.add(PermissionsKey) },
                )
            }

            entry<PermissionsKey> {
                PermissionsScreen(
                    onComplete = { navigator.completeOnboarding() },
                    onBack = { navigator.rootBackStack.removeLastOrNull() },
                )
            }

            // ── Main scaffold (tabs) ──────────────────────────────────────────
            entry<DashboardKey> {
                MainScaffold(navigator = navigator)
            }
        },
    )
}