package com.llsit.doneloopandroid.data.local.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "app_limits")
data class AppLimit(
    @PrimaryKey val packageName: String,
    val dailyLimitMs: Long,
    val isBlockedInFocus: Boolean = true,
    val isEnabled: Boolean = true,
    val createdAt: Long = System.currentTimeMillis(),
    val updatedAt: Long = System.currentTimeMillis()
)

fun AppLimit.toDomain(): com.llsit.doneloopandroid.domain.model.AppLimit {
    return com.llsit.doneloopandroid.domain.model.AppLimit(
        packageName = packageName,
        dailyLimitMs = dailyLimitMs,
        isEnabled = isEnabled,
        isBlockedInFocus = isBlockedInFocus,
        updatedAt = updatedAt
    )
}

fun com.llsit.doneloopandroid.domain.model.AppLimit.toEntity(): AppLimit {
    return AppLimit(
        packageName = packageName,
        dailyLimitMs = dailyLimitMs,
        isEnabled = isEnabled,
        isBlockedInFocus = isBlockedInFocus,
        updatedAt = updatedAt
    )
}