package com.llsit.doneloopandroid.features.main

import androidx.lifecycle.viewModelScope
import com.llsit.doneloopandroid.core.BaseViewModel
import com.llsit.doneloopandroid.core.UiState
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

class MainViewModel : BaseViewModel<String>() {

    init {
        fetchData()
    }

    fun fetchData() {
        viewModelScope.launch {
            setState(UiState.Loading)
            try {
                // Simulate network call
                delay(2000)
                setState(UiState.Success("Hello from Koin and Compose!"))
            } catch (e: Exception) {
                setState(UiState.Error(e.message ?: "Unknown Error"))
            }
        }
    }
}
