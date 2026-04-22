package com.llsit.doneloopandroid.core.navigation

import androidx.compose.runtime.Composable
import androidx.navigation3.runtime.entryProvider
import androidx.navigation3.ui.NavDisplay
import com.llsit.doneloopandroid.MainScaffold
import com.llsit.doneloopandroid.features.onboarding.OnboardingScreen

@Composable
fun RootNavDisplay(navigator: AppNavigator) {
    NavDisplay(
        backStack = navigator.rootBackStack,
        onBack = { navigator.rootBackStack.removeLastOrNull() },
        entryProvider = entryProvider {

            // ── Onboarding flow ───────────────────────────────────────────────
            entry<OnboardingKey> {
                OnboardingScreen(
                    onComplete = { navigator.completeOnboarding() }
                )
            }

            entry<PermissionsKey> {
//                PermissionsScreen(
//                    onComplete = { navigator.completeOnboarding() }
//                )
            }

            // ── Main scaffold (tabs) ──────────────────────────────────────────
            entry<DashboardKey> {
                MainScaffold(navigator = navigator)
            }
        }
    )
}