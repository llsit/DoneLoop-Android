package com.llsit.doneloopandroid.features.applimit

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.llsit.doneloopandroid.domain.model.UpdateLimitRequest
import com.llsit.doneloopandroid.domain.usecase.DeleteAppLimitUseCase
import com.llsit.doneloopandroid.domain.usecase.GetAppLimitDetailUseCase
import com.llsit.doneloopandroid.domain.usecase.UpdateAppLimitUseCase
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

class AppLimitDetailViewModel(
    private val packageName: String,
    private val getAppLimitDetailUseCase: GetAppLimitDetailUseCase,
    private val updateAppLimitUseCase: UpdateAppLimitUseCase,
    private val deleteAppLimitUseCase: DeleteAppLimitUseCase,
) : ViewModel() {

    private val _uiState = MutableStateFlow(AppLimitDetailUiState())
    val uiState: StateFlow<AppLimitDetailUiState> = _uiState.asStateFlow()

    private val _event = MutableSharedFlow<AppLimitDetailEvent>()
    val event: SharedFlow<AppLimitDetailEvent> = _event.asSharedFlow()

    init { loadDetail() }

    private fun loadDetail() = viewModelScope.launch {
        _uiState.update { it.copy(isLoading = true) }
        val detail = getAppLimitDetailUseCase(packageName)
        _uiState.update { it.copy(detail = detail, isLoading = false) }
    }

    fun setDailyLimit(limitMs: Long) {
        _uiState.update {
            it.copy(detail = it.detail?.copy(dailyLimitMs = limitMs))
        }
        saveCurrentState()
    }

    fun toggleEnabled(enabled: Boolean) {
        _uiState.update {
            it.copy(detail = it.detail?.copy(isEnabled = enabled))
        }
        saveCurrentState()
    }

    fun toggleBlockInFocus(block: Boolean) {
        _uiState.update {
            it.copy(detail = it.detail?.copy(isBlockedInFocus = block))
        }
        saveCurrentState()
    }

    fun toggleAllowSnooze(allow: Boolean) {
        _uiState.update {
            it.copy(detail = it.detail?.copy(allowSnooze = allow))
        }
        saveCurrentState()
    }

    fun setSnoozeDuration(minutes: Int) {
        _uiState.update {
            it.copy(detail = it.detail?.copy(snoozeDurationMinutes = minutes))
        }
        saveCurrentState()
    }

    fun deleteLimit() = viewModelScope.launch {
        _uiState.update { it.copy(isSaving = true) }
        try {
            deleteAppLimitUseCase(packageName)
            _event.emit(AppLimitDetailEvent.Deleted)
        } catch (e: Exception) {
            _uiState.update { it.copy(isSaving = false) }
            _event.emit(AppLimitDetailEvent.Error(e.message ?: "Failed to delete"))
        }
    }

    private fun saveCurrentState() = viewModelScope.launch {
        val detail = _uiState.value.detail ?: return@launch
        _uiState.update { it.copy(isSaving = true) }
        try {
            updateAppLimitUseCase(
                UpdateLimitRequest(
                    packageName = detail.packageName,
                    dailyLimitMs = detail.dailyLimitMs,
                    isEnabled = detail.isEnabled,
                    isBlockedInFocus = detail.isBlockedInFocus,
                    allowSnooze = detail.allowSnooze,
                    snoozeDurationMinutes = detail.snoozeDurationMinutes
                )
            )
            _uiState.update { it.copy(isSaving = false) }
        } catch (e: Exception) {
            _uiState.update { it.copy(isSaving = false) }
            _event.emit(AppLimitDetailEvent.Error(e.message ?: "Failed to save"))
        }
    }
}