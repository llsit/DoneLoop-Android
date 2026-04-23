package com.llsit.doneloopandroid.features.setting

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.llsit.doneloopandroid.domain.repository.SettingsRepository
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

class SettingsViewModel(
    private val repo: SettingsRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow(repo.getSettings())
    val uiState: StateFlow<SettingsUiState> = _uiState.asStateFlow()

    private val _event = MutableSharedFlow<SettingsEvent>()
    val event: SharedFlow<SettingsEvent> = _event.asSharedFlow()

    fun setDailyGoal(ms: Long) {
        repo.setDailyGoal(ms)
        _uiState.update { it.copy(dailyGoalMs = ms) }
    }

    fun setResetHour(hour: Int) {
        repo.setResetHour(hour)
        _uiState.update { it.copy(resetHour = hour) }
    }

    fun toggle80PctWarning(enabled: Boolean) {
        repo.setNotif80Pct(enabled)
        _uiState.update { it.copy(show80PercentWarning = enabled) }
    }

    fun toggleDailySummary(enabled: Boolean) {
        repo.setNotifSummary(enabled)
        _uiState.update { it.copy(showDailySummary = enabled) }
    }

    fun toggleStreakReminders(enabled: Boolean) {
        repo.setNotifStreak(enabled)
        _uiState.update { it.copy(showStreakReminders = enabled) }
    }

    fun toggleStrictMode(enabled: Boolean) {
        if (!_uiState.value.isPro) {
            viewModelScope.launch { _event.emit(SettingsEvent.ShowPaywall) }
            return
        }
        repo.setStrictMode(enabled)
        _uiState.update { it.copy(strictMode = enabled) }
    }

    fun setSnoozeDuration(minutes: Int) {
        repo.setSnoozeDuration(minutes)
        _uiState.update { it.copy(snoozeDurationMinutes = minutes) }
    }

    fun resetAllData() = viewModelScope.launch {
        repo.clearAllData()
        _uiState.value = repo.getSettings()
        _event.emit(SettingsEvent.DataReset)
    }

    fun openPaywall() = viewModelScope.launch {
        _event.emit(SettingsEvent.ShowPaywall)
    }
}

sealed interface SettingsEvent {
    data object ShowPaywall : SettingsEvent
    data object DataReset : SettingsEvent
}