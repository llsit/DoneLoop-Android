package com.llsit.doneloopandroid.features.onboarding

import android.app.AppOpsManager
import android.content.Context
import androidx.lifecycle.ViewModel
import com.llsit.doneloopandroid.core.service.BlockerAccessibilityService
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update

class OnboardingViewModel(
    private val context: Context
) : ViewModel() {

    private val prefs = context.getSharedPreferences("app_prefs", Context.MODE_PRIVATE)

    private val _currentPage = MutableStateFlow(0)
    val currentPage: StateFlow<Int> = _currentPage.asStateFlow()

    val totalPages = 4  // welcome, track, limits, permissions

    val hasUsagePermission: StateFlow<Boolean> = MutableStateFlow(checkUsagePermission())
    val hasAccessibilityPermission: StateFlow<Boolean> = MutableStateFlow(
        BlockerAccessibilityService.isRunning
    )

    fun nextPage() {
        if (_currentPage.value < totalPages - 1) {
            _currentPage.update { it + 1 }
        }
    }

    fun previousPage() {
        if (_currentPage.value > 0) {
            _currentPage.update { it - 1 }
        }
    }

    fun goToPage(page: Int) {
        _currentPage.value = page.coerceIn(0, totalPages - 1)
    }

    fun completeOnboarding() {
        prefs.edit().putBoolean("onboarding_done", true).apply()
    }

    fun recheckPermissions() {
        (hasUsagePermission as MutableStateFlow).value = checkUsagePermission()
        (hasAccessibilityPermission as MutableStateFlow).value =
            BlockerAccessibilityService.isRunning
    }

    private fun checkUsagePermission(): Boolean {
        val appOps = context.getSystemService(Context.APP_OPS_SERVICE) as AppOpsManager
        val mode = appOps.checkOpNoThrow(
            AppOpsManager.OPSTR_GET_USAGE_STATS,
            android.os.Process.myUid(),
            context.packageName
        )
        return mode == AppOpsManager.MODE_ALLOWED
    }
}