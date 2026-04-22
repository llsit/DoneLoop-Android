package com.llsit.doneloopandroid.features.onboarding

data class OnboardingUiState(
    val currentPage: Int = 0,
    val hasUsagePermission: Boolean = false,
    val hasAccessibilityPermission: Boolean = false,
    val totalPages: Int = 4
)
