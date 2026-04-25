package com.llsit.doneloopandroid.features.permission

import com.llsit.doneloopandroid.domain.model.PermissionStatus
import com.llsit.doneloopandroid.domain.model.PermissionsState

data class PermissionsUiState(
    val permissionsState: PermissionsState = PermissionsState(
        usageAccess          = PermissionStatus.PENDING,
        accessibilityService = PermissionStatus.PENDING
    ),
    val isCheckingPermissions: Boolean = false
)