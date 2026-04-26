package com.llsit.doneloopandroid.domain.model

enum class PermissionType {
    USAGE_ACCESS,
    ACCESSIBILITY_SERVICE
}

enum class PermissionStatus {
    GRANTED,
    PENDING,
    DENIED
}

data class AppPermission(
    val type: PermissionType,
    val status: PermissionStatus,
)

data class PermissionsState(
    val usageAccess: PermissionStatus,
    val accessibilityService: PermissionStatus,
) {
    val allGranted: Boolean
        get() = usageAccess == PermissionStatus.GRANTED &&
                accessibilityService == PermissionStatus.GRANTED

    val currentStep: PermissionType?
        get() = when {
            usageAccess != PermissionStatus.GRANTED -> PermissionType.USAGE_ACCESS
            accessibilityService != PermissionStatus.GRANTED -> PermissionType.ACCESSIBILITY_SERVICE
            else -> null
        }

    val completedCount: Int
        get() = listOf(usageAccess, accessibilityService)
            .count { it == PermissionStatus.GRANTED }

    val totalCount: Int get() = 2
}