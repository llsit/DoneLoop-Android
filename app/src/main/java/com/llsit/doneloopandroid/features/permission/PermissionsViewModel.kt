package com.llsit.doneloopandroid.features.permission

import androidx.lifecycle.ViewModel
import com.llsit.doneloopandroid.domain.usecase.CheckPermissionsUseCase
import com.llsit.doneloopandroid.domain.usecase.RequestAccessibilityPermissionUseCase
import com.llsit.doneloopandroid.domain.usecase.RequestUsagePermissionUseCase
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update

class PermissionsViewModel(
    private val checkPermissionsUseCase: CheckPermissionsUseCase,
    private val requestUsagePermissionUseCase: RequestUsagePermissionUseCase,
    private val requestAccessibilityPermissionUseCase: RequestAccessibilityPermissionUseCase
) : ViewModel() {

    private val _uiState = MutableStateFlow(PermissionsUiState())
    val uiState: StateFlow<PermissionsUiState> = _uiState.asStateFlow()

    init {
        checkPermissions()
    }

    // Called on every onResume — catches grants made in system settings
    fun checkPermissions() {
        _uiState.update {
            it.copy(
                permissionsState = checkPermissionsUseCase(),
                isCheckingPermissions = false
            )
        }
    }

    fun getUsageAccessIntent(): android.content.Intent =
        requestUsagePermissionUseCase.getIntent()

    fun getAccessibilityIntent(): android.content.Intent =
        requestAccessibilityPermissionUseCase.getIntent()
}