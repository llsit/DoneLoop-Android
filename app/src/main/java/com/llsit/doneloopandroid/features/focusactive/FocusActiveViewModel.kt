package com.llsit.doneloopandroid.features.focusactive

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.llsit.doneloopandroid.core.service.BlockerAccessibilityService
import com.llsit.doneloopandroid.domain.repository.FocusRepository
import com.llsit.doneloopandroid.features.focus.FocusActiveUiState
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

class FocusActiveViewModel(
    private val sessionId: Int,
    private val durationMinutes: Int,
    private val focusRepo: FocusRepository
) : ViewModel() {

    private val totalMs = durationMinutes * 60_000L

    private val _uiState = MutableStateFlow(
        FocusActiveUiState(
            totalDurationMs = totalMs,
            remainingMs = totalMs
        )
    )
    val uiState: StateFlow<FocusActiveUiState> = _uiState.asStateFlow()

    private var timerJob: Job? = null

    init {
        activateFocusMode()
        startTimer()
    }

    private fun activateFocusMode() {
        // Tell BlockerAccessibilityService focus is active
        BlockerAccessibilityService.Companion.focusModeActive = true
    }

    private fun startTimer() {
        timerJob = viewModelScope.launch {
            while (_uiState.value.remainingMs > 0) {
                delay(1000L)
                if (!_uiState.value.isPaused) {
                    _uiState.update {
                        it.copy(remainingMs = (it.remainingMs - 1000L).coerceAtLeast(0L))
                    }
                }
            }
            // Auto-complete when timer hits zero
            completeSession()
        }
    }

    fun togglePause() = _uiState.update { it.copy(isPaused = !it.isPaused) }

    fun endSession() = viewModelScope.launch {
        timerJob?.cancel()
        focusRepo.abortSession(sessionId)
        deactivateFocusMode()
        _uiState.update { it.copy(isFinished = true) }
    }

    private fun completeSession() = viewModelScope.launch {
        focusRepo.completeSession(sessionId)
        deactivateFocusMode()
        _uiState.update { it.copy(isFinished = true) }
    }

    private fun deactivateFocusMode() {
        BlockerAccessibilityService.Companion.focusModeActive = false
        BlockerAccessibilityService.Companion.focusBlockList = emptySet()
    }

    override fun onCleared() {
        super.onCleared()
        deactivateFocusMode()
    }
}