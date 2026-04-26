package com.llsit.doneloopandroid.data.local.entity

import androidx.room.Entity
import androidx.room.PrimaryKey
import com.llsit.doneloopandroid.domain.model.AppLimit

@Entity(tableName = "app_limits")
data class AppLimitEntity(
    @PrimaryKey val packageName: String,
    val dailyLimitMs: Long,
    val isBlockedInFocus: Boolean = true,
    val isEnabled: Boolean = true,
    val createdAt: Long = System.currentTimeMillis(),
    val updatedAt: Long = System.currentTimeMillis()
)

fun AppLimitEntity.toDomain(): AppLimit {
    return AppLimit(
        packageName = packageName,
        dailyLimitMs = dailyLimitMs,
        isEnabled = isEnabled,
        isBlockedInFocus = isBlockedInFocus,
        updatedAt = updatedAt
    )
}

fun AppLimit.toEntity(): AppLimitEntity {
    return AppLimitEntity(
        packageName = packageName,
        dailyLimitMs = dailyLimitMs,
        isEnabled = isEnabled,
        isBlockedInFocus = isBlockedInFocus,
        updatedAt = updatedAt
    )
}