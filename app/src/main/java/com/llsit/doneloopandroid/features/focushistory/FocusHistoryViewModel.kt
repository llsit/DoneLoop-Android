package com.llsit.doneloopandroid.features.focushistory

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.llsit.doneloopandroid.domain.repository.FocusRepository
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.stateIn

class FocusHistoryViewModel(
    focusRepo: FocusRepository
) : ViewModel() {
    val sessions = focusRepo.observeRecentSessions()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())
}