package com.llsit.doneloopandroid.features.insightsdetail

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.llsit.doneloopandroid.domain.model.InsightsDetail
import com.llsit.doneloopandroid.domain.model.InsightsPeriod
import com.llsit.doneloopandroid.domain.model.WeeklyInsights
import com.llsit.doneloopandroid.domain.usecase.ExportInsightsUseCase
import com.llsit.doneloopandroid.domain.usecase.GetHourlyDistributionUseCase
import com.llsit.doneloopandroid.domain.usecase.GetInsightsDetailUseCase
import com.llsit.doneloopandroid.domain.usecase.GetObservationsUseCase
import com.llsit.doneloopandroid.domain.usecase.GetStreakUseCase
import com.llsit.doneloopandroid.features.dashboard.DayUsage
import kotlinx.coroutines.async
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

class InsightsDetailViewModel(
    private val getInsightsDetailUseCase: GetInsightsDetailUseCase,
    private val getHourlyDistributionUseCase: GetHourlyDistributionUseCase,
    private val getStreakUseCase: GetStreakUseCase,
    private val exportInsightsUseCase: ExportInsightsUseCase,
    private val getObservationsUseCase: GetObservationsUseCase
) : ViewModel() {

    private val _uiState = MutableStateFlow(InsightsDetailUiState())
    val uiState: StateFlow<InsightsDetailUiState> = _uiState.asStateFlow()

    private val _event = MutableSharedFlow<InsightsDetailEvent>()
    val event: SharedFlow<InsightsDetailEvent> = _event.asSharedFlow()

    init {
        loadDetail()
    }

    fun selectPeriod(period: InsightsPeriod) {
        _uiState.update { it.copy(selectedPeriod = period) }
        loadDetail()
    }

    fun export() = viewModelScope.launch {
        _uiState.update { it.copy(isExporting = true) }
        try {
            val csv = exportInsightsUseCase(_uiState.value.selectedPeriod)
            _event.emit(InsightsDetailEvent.ExportReady(csv))
        } catch (e: Exception) {
            _event.emit(InsightsDetailEvent.Error(e.message ?: "Export failed"))
        } finally {
            _uiState.update { it.copy(isExporting = false) }
        }
    }

    private fun loadDetail() = viewModelScope.launch {
        _uiState.update { it.copy(isLoading = true, error = null) }
        try {
            val period = _uiState.value.selectedPeriod

            // Parallel
            val detailDeferred = async { getInsightsDetailUseCase(period) }
            val streakDeferred = async { getStreakUseCase() }
            val hourlyDeferred = async { getHourlyDistributionUseCase(period) }

            val detail = detailDeferred.await()
            val streak = streakDeferred.await()
            val hourly = hourlyDeferred.await()

            // Build observations
            val observations = getObservationsUseCase(
                insights = buildWeeklyInsightsFromDetail(detail),
                hourlyDist = hourly.associate { it.hour to it.totalMs },
                appBreakdown = detail.appBreakdown
            )

            val finalDetail = detail.copy(
                hourlyDistribution = hourly,
                currentStreak = streak,
                observations = observations
            )

            _uiState.update { it.copy(isLoading = false, detail = finalDetail) }
        } catch (e: Exception) {
            _uiState.update { it.copy(isLoading = false, error = e.message) }
        }
    }

    private fun buildWeeklyInsightsFromDetail(detail: InsightsDetail) = WeeklyInsights(
        period = detail.period,
        averageDailyMs = detail.averageDailyMs,
        totalMs = detail.totalMs,
        deltaPercent = detail.deltaPercent,
        bestDay = DayUsage("", 0L),
        worstDay = DayUsage("", 0L),
        daysUnderGoal = detail.daysUnderGoal,
        totalDays = detail.totalDays,
        avgPickupsPerDay = if (detail.totalDays > 0) detail.totalPickups / detail.totalDays else 0,
        prevAvgPickupsPerDay = 0,
        focusSessionCount = detail.focusSessionCount,
        totalFocusMs = 0L,
        limitsHitCount = 0,
        limitsHitAppCount = 0,
        dailyBreakdown = emptyList()
    )
}