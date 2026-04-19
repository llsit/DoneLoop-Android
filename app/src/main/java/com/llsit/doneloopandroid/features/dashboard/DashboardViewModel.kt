package com.llsit.doneloopandroid.features.dashboard

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.llsit.doneloopandroid.domain.repository.AppUsageRepository
import com.llsit.doneloopandroid.domain.repository.LimitsRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

class DashboardViewModel(
    private val usageRepo: AppUsageRepository,
    private val limitsRepo: LimitsRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow(DashboardUiState())
    val uiState: StateFlow<DashboardUiState> = _uiState.asStateFlow()

    init {
        loadDashboard()
    }

    fun loadDashboard() = viewModelScope.launch {
        _uiState.update { it.copy(isLoading = true) }

        val todayStats = usageRepo.getUsageToday()
        val yesterdayStats = usageRepo.getUsageYesterday()
        val limits = limitsRepo.getAllLimits()
        val weeklyData = usageRepo.getWeeklyTotals()

        val todayTotal = todayStats.sumOf { it.totalTimeMs }
        val yesterdayTotal = yesterdayStats.sumOf { it.totalTimeMs }

        _uiState.update {
            it.copy(
                isLoading = false,
                todayTotalMs = todayTotal,
                deltaVsYesterdayMs = todayTotal - yesterdayTotal,
                pickupsToday = usageRepo.getPickupsToday(),
                topApps = todayStats.take(5).map { stat ->
                    AppUsageItem(
                        packageName = stat.packageName,
                        appName = stat.appName,
                        icon = stat.icon,
                        usedMs = stat.totalTimeMs,
                        limitMs = limits.find { l ->
                            l.packageName == stat.packageName
                        }?.dailyLimitMs
                    )
                },
                weeklyData = weeklyData,
                currentStreak = calculateStreak(weeklyData, it.dailyGoalMs)
            )
        }
    }

    private fun calculateStreak(data: List<DayUsage>, goalMs: Long): Int {
        return data.reversed().drop(1) // exclude today
            .takeWhile { it.totalMs <= goalMs }
            .count()
    }
}