package com.llsit.doneloopandroid.features.insights

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.llsit.doneloopandroid.domain.model.InsightsPeriod
import com.llsit.doneloopandroid.domain.repository.InsightsRepository
import com.llsit.doneloopandroid.domain.usecase.GetAppBreakdownUseCase
import com.llsit.doneloopandroid.domain.usecase.GetObservationsUseCase
import com.llsit.doneloopandroid.domain.usecase.GetWeeklyInsightsUseCase
import kotlinx.coroutines.async
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

class InsightsViewModel(
    private val getWeeklyInsightsUseCase: GetWeeklyInsightsUseCase,
    private val getAppBreakdownUseCase: GetAppBreakdownUseCase,
    private val getObservationsUseCase: GetObservationsUseCase,
    private val insightsRepository: InsightsRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow(InsightsUiState())
    val uiState: StateFlow<InsightsUiState> = _uiState.asStateFlow()

    init {
        loadInsights()
    }

    fun selectPeriod(period: InsightsPeriod) {
        _uiState.update { it.copy(selectedPeriod = period) }
        loadInsights()
    }

    private fun loadInsights() = viewModelScope.launch {
        _uiState.update { it.copy(isLoading = true, error = null) }

        try {
            val period = _uiState.value.selectedPeriod

            val insightsDeferred = async { getWeeklyInsightsUseCase(period) }
            val breakdownDeferred = async { getAppBreakdownUseCase(period) }
            val hourlyDeferred = async { insightsRepository.getHourlyDistribution(period) }

            val insights = insightsDeferred.await()
            val breakdown = breakdownDeferred.await()
            val hourly = hourlyDeferred.await()

            val observations = getObservationsUseCase(insights, hourly, breakdown)

            _uiState.update {
                it.copy(
                    isLoading = false,
                    insights = insights,
                    appBreakdown = breakdown,
                    observations = observations
                )
            }
        } catch (e: Exception) {
            _uiState.update { it.copy(isLoading = false, error = e.message) }
        }
    }
}