package com.llsit.doneloopandroid.domain.model

data class AppLimit(
    val packageName: String,
    val dailyLimitMs: Long,
    val isEnabled: Boolean = true,
    val isBlockedInFocus: Boolean = true,
    val updatedAt: Long = System.currentTimeMillis(),
)