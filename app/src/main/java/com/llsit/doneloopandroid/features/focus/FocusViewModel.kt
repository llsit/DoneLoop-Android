package com.llsit.doneloopandroid.features.focus

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.llsit.doneloopandroid.domain.model.AppUsageStat
import com.llsit.doneloopandroid.domain.repository.AppUsageRepository
import com.llsit.doneloopandroid.domain.repository.FocusRepository
import com.llsit.doneloopandroid.domain.repository.LimitsRepository
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

class FocusViewModel(
    private val focusRepo: FocusRepository,
    private val limitsRepo: LimitsRepository,
    private val usageRepo: AppUsageRepository,
) : ViewModel() {

    private val _uiState = MutableStateFlow(FocusUiState())
    val uiState: StateFlow<FocusUiState> = _uiState.asStateFlow()

    private val _availableApps = MutableStateFlow<List<AppUsageStat>>(emptyList())
    val availableApps: StateFlow<List<AppUsageStat>> = _availableApps.asStateFlow()

    init {
        loadFocusData()
        loadAvailableApps()
    }

    private fun loadAvailableApps() = viewModelScope.launch {
        val apps = withContext(Dispatchers.IO) {
            val usage = usageRepo.getUsageToday()
            usage.ifEmpty { usageRepo.getAllInstalledApps() }
        }
        _availableApps.value = apps
    }

    private fun loadFocusData() = viewModelScope.launch {
        val sessions = focusRepo.getSessionsToday()
        val focusApps = limitsRepo.getFocusBlockList()
            .map { limit ->
                AppUsageStat(
                    packageName = limit.packageName,
                    appName = usageRepo.getAppLabel(limit.packageName),
                    icon = usageRepo.getAppIcon(limit.packageName),
                    totalTimeMs = 0L, lastUsed = 0L
                )
            }

        _uiState.update {
            it.copy(
                blockedApps = focusApps,
                sessionsToday = sessions.size,
                totalFocusedMsToday = sessions
                    .filter { s -> s.isCompleted }
                    .sumOf { s -> s.durationMs }
            )
        }
    }

    fun setDuration(minutes: Int) = _uiState.update { it.copy(selectedMinutes = minutes) }

    fun addBlockedApp(app: AppUsageStat) = _uiState.update {
        it.copy(blockedApps = it.blockedApps + app)
    }

    fun removeBlockedApp(packageName: String) = _uiState.update {
        it.copy(blockedApps = it.blockedApps.filter { a -> a.packageName != packageName })
    }

    fun useLimitBlocklist() = viewModelScope.launch {
        val limitApps = limitsRepo.getFocusBlockList().map { limit ->
            AppUsageStat(
                packageName = limit.packageName,
                appName = usageRepo.getAppLabel(limit.packageName),
                icon = usageRepo.getAppIcon(limit.packageName),
                totalTimeMs = 0L, lastUsed = 0L
            )
        }
        _uiState.update { it.copy(blockedApps = limitApps) }
    }

    suspend fun startSession(): Int {
        val state = _uiState.value
        return focusRepo.startSession(
            durationMinutes = state.selectedMinutes,
            blockedPackages = state.blockedApps.map { it.packageName }
        )
    }
}