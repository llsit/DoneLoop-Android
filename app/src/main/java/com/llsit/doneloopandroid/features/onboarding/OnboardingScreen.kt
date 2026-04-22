package com.llsit.doneloopandroid.features.onboarding

import android.content.Intent
import android.provider.Settings
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.llsit.doneloopandroid.ui.theme.Cream
import org.koin.androidx.compose.koinViewModel

@Composable
fun OnboardingScreen(
    onComplete: () -> Unit,
    viewModel: OnboardingViewModel = koinViewModel()
) {
    val currentPage by viewModel.currentPage.collectAsStateWithLifecycle()
    val hasUsage by viewModel.hasUsagePermission.collectAsStateWithLifecycle()
    val hasAccessibility by viewModel.hasAccessibilityPermission.collectAsStateWithLifecycle()
    val context = LocalContext.current

    // Recheck permissions when screen resumes from settings
    val lifecycleOwner = LocalLifecycleOwner.current
    DisposableEffect(lifecycleOwner) {
        val observer = LifecycleEventObserver { _, event ->
            if (event == Lifecycle.Event.ON_RESUME) viewModel.recheckPermissions()
        }
        lifecycleOwner.lifecycle.addObserver(observer)
        onDispose { lifecycleOwner.lifecycle.removeObserver(observer) }
    }

    val pages = listOf(
        OnboardingPage(
            badge = "Take back control",
            title = "Your screen is stealing your time",
            subtitle = "See exactly where your hours go and set healthy limits — starting today.",
            illustration = { IllustrationWelcome() }
        ),
        OnboardingPage(
            badge = "Track usage",
            title = "See where your time really goes",
            subtitle = "Get a clear breakdown of every app you use — by day, week, and trend over time.",
            illustration = { IllustrationTrack() }
        ),
        OnboardingPage(
            badge = "Set limits",
            title = "You decide how much is enough",
            subtitle = "Set daily limits for any app. When time's up, we block it — gently but firmly.",
            illustration = { IllustrationLimits() }
        )
    )

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Cream)
    ) {
        when {
            currentPage < pages.size -> {
                OnboardingPageContent(
                    page = pages[currentPage],
                    currentIndex = currentPage,
                    totalPages = viewModel.totalPages,
                    onNext = { viewModel.nextPage() },
                    onSkip = {
                        viewModel.completeOnboarding()
                        onComplete()
                    }
                )
            }

            else -> {
                PermissionsPageContent(
                    currentIndex = currentPage,
                    totalPages = viewModel.totalPages,
                    hasUsage = hasUsage,
                    hasAccessibility = hasAccessibility,
                    onGrantUsage = {
                        context.startActivity(
                            Intent(Settings.ACTION_USAGE_ACCESS_SETTINGS).apply {
                                flags = Intent.FLAG_ACTIVITY_NEW_TASK
                            }
                        )
                    },
                    onGrantAccessibility = {
                        context.startActivity(
                            Intent(Settings.ACTION_ACCESSIBILITY_SETTINGS).apply {
                                flags = Intent.FLAG_ACTIVITY_NEW_TASK
                            }
                        )
                    },
                    onContinue = {
                        viewModel.completeOnboarding()
                        onComplete()
                    }
                )
            }
        }
    }
}