package com.llsit.doneloopandroid.features.onboarding

import androidx.compose.runtime.Composable

data class OnboardingPage(
    val badge: String,
    val title: String,
    val subtitle: String,
    val illustration: @Composable () -> Unit
)