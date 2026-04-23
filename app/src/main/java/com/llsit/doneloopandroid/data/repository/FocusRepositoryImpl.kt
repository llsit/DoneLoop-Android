package com.llsit.doneloopandroid.data.repository

import com.llsit.doneloopandroid.core.getStartOfDay
import com.llsit.doneloopandroid.data.local.dao.FocusSessionDao
import com.llsit.doneloopandroid.data.local.entity.FocusSession
import com.llsit.doneloopandroid.domain.repository.FocusRepository
import kotlinx.coroutines.flow.Flow

class FocusRepositoryImpl(private val dao: FocusSessionDao) : FocusRepository {

    override suspend fun startSession(durationMinutes: Int, blockedPackages: List<String>): Int {
        val session = FocusSession(
            durationMinutes = durationMinutes,
            blockedPackages = blockedPackages.joinToString(",")
        )
        return dao.insert(session).toInt()
    }

    override suspend fun completeSession(id: Int) = dao.markCompleted(id)

    override suspend fun abortSession(id: Int) = dao.markAborted(id)

    override suspend fun getSessionsToday(): List<FocusSession> {
        return dao.getSessionsToday(getStartOfDay())
    }

    override fun observeRecentSessions(): Flow<List<FocusSession>> =
        dao.observeRecentSessions()

    override suspend fun getSessionsForPeriod(start: Long, end: Long): List<FocusSession> =
        dao.getSessionsForPeriod(start, end)
}
