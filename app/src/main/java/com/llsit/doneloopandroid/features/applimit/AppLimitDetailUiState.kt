package com.llsit.doneloopandroid.features.applimit

import com.llsit.doneloopandroid.domain.model.AppLimitDetail

data class AppLimitDetailUiState(
    val detail: AppLimitDetail? = null,
    val isLoading: Boolean = true,
    val isSaving: Boolean = false,
    val error: String? = null,
)

sealed interface AppLimitDetailEvent {
    data object Deleted : AppLimitDetailEvent
    data object SaveSuccess : AppLimitDetailEvent
    data class Error(val message: String) : AppLimitDetailEvent
}