package com.llsit.doneloopandroid.features.onboarding

import android.app.AppOpsManager
import android.content.SharedPreferences
import android.os.Process
import androidx.core.content.edit
import androidx.lifecycle.ViewModel
import com.llsit.doneloopandroid.core.service.BlockerAccessibilityService
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update

class OnboardingViewModel(
    private val prefs: SharedPreferences,
    private val appOps: AppOpsManager,
    private val packageName: String
) : ViewModel() {

    private val _uiState = MutableStateFlow(
        OnboardingUiState(
            hasUsagePermission = checkUsagePermission(),
            hasAccessibilityPermission = BlockerAccessibilityService.isRunning
        )
    )
    val uiState: StateFlow<OnboardingUiState> = _uiState.asStateFlow()

    fun nextPage() {
        _uiState.update { state ->
            if (state.currentPage < state.totalPages - 1) {
                state.copy(currentPage = state.currentPage + 1)
            } else state
        }
    }

    fun previousPage() {
        _uiState.update { state ->
            if (state.currentPage > 0) {
                state.copy(currentPage = state.currentPage - 1)
            } else state
        }
    }

    fun goToPage(page: Int) {
        _uiState.update { state ->
            state.copy(currentPage = page.coerceIn(0, state.totalPages - 1))
        }
    }

    fun completeOnboarding() {
        prefs.edit { putBoolean("onboarding_done", true) }
    }

    fun recheckPermissions() {
        _uiState.update { state ->
            state.copy(
                hasUsagePermission = checkUsagePermission(),
                hasAccessibilityPermission = BlockerAccessibilityService.isRunning
            )
        }
    }

    private fun checkUsagePermission(): Boolean {
        val mode = appOps.checkOpNoThrow(
            AppOpsManager.OPSTR_GET_USAGE_STATS,
            Process.myUid(),
            packageName
        )
        return mode == AppOpsManager.MODE_ALLOWED
    }
}
