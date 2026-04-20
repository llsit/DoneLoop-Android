package com.llsit.doneloopandroid.features.limits

import android.content.Context
import android.content.pm.ApplicationInfo
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.llsit.doneloopandroid.domain.model.AppUsageStat
import com.llsit.doneloopandroid.domain.repository.AppUsageRepository
import com.llsit.doneloopandroid.domain.repository.LimitsRepository
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

class LimitsViewModel(
    private val limitsRepo: LimitsRepository,
    private val usageRepo: AppUsageRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow(LimitsUiState())
    val uiState: StateFlow<LimitsUiState> = _uiState.asStateFlow()

    // Bottom sheet state
    private val _sheetTarget = MutableStateFlow<LimitedAppItem?>(null)
    val sheetTarget: StateFlow<LimitedAppItem?> = _sheetTarget.asStateFlow()

    init {
        observeLimits()
    }

    fun loadAvailableApps(context: Context) = viewModelScope.launch(Dispatchers.IO) {
        val todayUsage = usageRepo.getUsageToday()
        val apps = todayUsage.ifEmpty {
            // Fallback: list all installed apps even with 0 usage
            val pm = context.packageManager
            pm.getInstalledApplications(0)
                .filter { (it.flags and ApplicationInfo.FLAG_SYSTEM) == 0 }
                .map { info ->
                    AppUsageStat(
                        packageName = info.packageName,
                        appName = pm.getApplicationLabel(info).toString(),
                        icon = pm.getApplicationIcon(info.packageName),
                        totalTimeMs = 0L,
                        lastUsed = 0L
                    )
                }
                .sortedBy { it.appName }
        }

        _uiState.update { it.copy(availableApps = apps) }
    }

    private fun observeLimits() = viewModelScope.launch {
        limitsRepo.observeAllLimits().collectLatest { limits ->
            val todayUsage = usageRepo.getUsageToday()

            val items = limits.map { limit ->
                val used = todayUsage.find { it.packageName == limit.packageName }
                LimitedAppItem(
                    packageName = limit.packageName,
                    appName = usageRepo.getAppLabel(limit.packageName),
                    icon = usageRepo.getAppIcon(limit.packageName),
                    usedMs = used?.totalTimeMs ?: 0L,
                    limitMs = limit.dailyLimitMs,
                    isEnabled = limit.isEnabled,
                    isBlockedInFocus = limit.isBlockedInFocus
                )
            }

            _uiState.update {
                it.copy(
                    isLoading = false,
                    activeLimits = items.filter { a -> a.isEnabled },
                    pausedLimits = items.filter { a -> !a.isEnabled },
                    totalLimitsSet = items.size,
                    limitsHitToday = items.count { a -> a.isOverLimit && a.isEnabled }
                )
            }
        }
    }

    fun setLimit(packageName: String, limitMs: Long, blockInFocus: Boolean) =
        viewModelScope.launch {
            limitsRepo.setLimit(packageName, limitMs, blockInFocus)
            _sheetTarget.value = null
        }

    fun toggleLimit(packageName: String, enabled: Boolean) =
        viewModelScope.launch {
            limitsRepo.toggleLimit(packageName, enabled)
        }

    fun removeLimit(packageName: String) =
        viewModelScope.launch {
            limitsRepo.removeLimit(packageName)
        }

    fun openSheet(item: LimitedAppItem) { _sheetTarget.value = item }
    fun closeSheet() { _sheetTarget.value = null }
}