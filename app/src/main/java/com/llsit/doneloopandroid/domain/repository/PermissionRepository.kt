package com.llsit.doneloopandroid.domain.repository

import com.llsit.doneloopandroid.domain.model.PermissionStatus
import com.llsit.doneloopandroid.domain.model.PermissionsState

interface PermissionRepository {
    fun checkUsageAccess(): PermissionStatus
    fun checkAccessibilityService(): PermissionStatus
    fun getPermissionsState(): PermissionsState
}