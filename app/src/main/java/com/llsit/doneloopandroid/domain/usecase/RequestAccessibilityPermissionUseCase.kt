package com.llsit.doneloopandroid.domain.usecase

import com.llsit.doneloopandroid.domain.repository.PermissionRepository

class RequestAccessibilityPermissionUseCase(
    private val repository: PermissionRepository
) {
    fun getIntent(): android.content.Intent =
        android.content.Intent(
            android.provider.Settings.ACTION_ACCESSIBILITY_SETTINGS
        ).apply {
            flags = android.content.Intent.FLAG_ACTIVITY_NEW_TASK
        }
}