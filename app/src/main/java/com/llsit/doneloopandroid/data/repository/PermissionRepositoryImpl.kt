package com.llsit.doneloopandroid.data.repository

import android.app.AppOpsManager
import android.content.ComponentName
import android.content.Context
import android.provider.Settings
import com.llsit.doneloopandroid.core.service.BlockerAccessibilityService
import com.llsit.doneloopandroid.domain.model.PermissionStatus
import com.llsit.doneloopandroid.domain.model.PermissionsState
import com.llsit.doneloopandroid.domain.repository.PermissionRepository

class PermissionRepositoryImpl(
    private val context: Context
) : PermissionRepository {

    override fun checkUsageAccess(): PermissionStatus {
        val appOps = context.getSystemService(Context.APP_OPS_SERVICE) as AppOpsManager
        val mode = appOps.checkOpNoThrow(
            AppOpsManager.OPSTR_GET_USAGE_STATS,
            android.os.Process.myUid(),
            context.packageName
        )
        return if (mode == AppOpsManager.MODE_ALLOWED)
            PermissionStatus.GRANTED
        else
            PermissionStatus.PENDING
    }

    override fun checkAccessibilityService(): PermissionStatus {
        return if (BlockerAccessibilityService.isRunning)
            PermissionStatus.GRANTED
        else
            checkAccessibilityViaSettings()
    }

    override fun getPermissionsState(): PermissionsState =
        PermissionsState(
            usageAccess = checkUsageAccess(),
            accessibilityService = checkAccessibilityService()
        )

    // ── Helpers ───────────────────────────────────────────────────────────────

    private fun checkAccessibilityViaSettings(): PermissionStatus {
        val enabledServices = Settings.Secure.getString(
            context.contentResolver,
            Settings.Secure.ENABLED_ACCESSIBILITY_SERVICES
        ) ?: return PermissionStatus.PENDING

        val componentName = ComponentName(
            context,
            BlockerAccessibilityService::class.java
        ).flattenToString()

        return if (enabledServices.contains(componentName, ignoreCase = true))
            PermissionStatus.GRANTED
        else
            PermissionStatus.PENDING
    }
}