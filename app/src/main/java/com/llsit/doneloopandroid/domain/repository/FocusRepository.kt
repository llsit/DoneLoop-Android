package com.llsit.doneloopandroid.domain.repository

import com.llsit.doneloopandroid.data.local.entity.FocusSession
import kotlinx.coroutines.flow.Flow

interface FocusRepository {
    suspend fun startSession(durationMinutes: Int, blockedPackages: List<String>): Int
    suspend fun completeSession(id: Int)
    suspend fun abortSession(id: Int)
    suspend fun getSessionsToday(): List<FocusSession>
    fun observeRecentSessions(): Flow<List<FocusSession>>
    suspend fun getSessionsForPeriod(start: Long, end: Long): List<FocusSession>
}
