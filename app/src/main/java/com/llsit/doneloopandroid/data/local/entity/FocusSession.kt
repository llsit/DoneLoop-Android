package com.llsit.doneloopandroid.data.local.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "focus_sessions")
data class FocusSession(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val durationMinutes: Int,
    val blockedPackages: String = "",  // comma-separated
    val startedAt: Long = System.currentTimeMillis(),
    val completedAt: Long? = null,
    val wasAborted: Boolean = false
) {
    val durationMs: Long get() = durationMinutes * 60_000L
    val isCompleted: Boolean get() = completedAt != null && !wasAborted
}