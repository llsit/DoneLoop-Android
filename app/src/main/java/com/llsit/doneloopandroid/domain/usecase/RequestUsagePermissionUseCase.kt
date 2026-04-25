package com.llsit.doneloopandroid.domain.usecase

import com.llsit.doneloopandroid.domain.repository.PermissionRepository

class RequestUsagePermissionUseCase(
    private val repository: PermissionRepository
) {
    fun getIntent(): android.content.Intent =
        android.content.Intent(
            android.provider.Settings.ACTION_USAGE_ACCESS_SETTINGS
        ).apply {
            flags = android.content.Intent.FLAG_ACTIVITY_NEW_TASK
        }
}