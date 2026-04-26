package com.llsit.doneloopandroid.domain.usecase

import android.content.Intent
import android.provider.Settings
import com.llsit.doneloopandroid.domain.repository.PermissionRepository

class RequestAccessibilityPermissionUseCase(
    private val repository: PermissionRepository,
) {
    fun getIntent(): Intent = Intent(Settings.ACTION_ACCESSIBILITY_SETTINGS).apply {
        flags = Intent.FLAG_ACTIVITY_NEW_TASK
    }
}