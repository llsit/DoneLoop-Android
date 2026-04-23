package com.llsit.doneloopandroid.data.repository

import com.llsit.doneloopandroid.data.local.AppDatabase
import com.llsit.doneloopandroid.data.local.entity.FocusSession
import kotlinx.coroutines.flow.Flow
import java.util.Calendar

class FocusRepository(private val db: AppDatabase) {

    private val dao = db.focusSessionDao()

    suspend fun startSession(durationMinutes: Int, blockedPackages: List<String>): Int {
        val session = FocusSession(
            durationMinutes = durationMinutes,
            blockedPackages = blockedPackages.joinToString(",")
        )
        return dao.insert(session).toInt()
    }

    suspend fun completeSession(id: Int) = dao.markCompleted(id)

    suspend fun abortSession(id: Int) = dao.markAborted(id)

    suspend fun getSessionsToday(): List<FocusSession> {
        val startOfDay = Calendar.getInstance().apply {
            set(Calendar.HOUR_OF_DAY, 0); set(Calendar.MINUTE, 0)
            set(Calendar.SECOND, 0); set(Calendar.MILLISECOND, 0)
        }.timeInMillis
        return dao.getSessionsToday(startOfDay)
    }

    fun observeRecentSessions(): Flow<List<FocusSession>> =
        dao.observeRecentSessions()
}