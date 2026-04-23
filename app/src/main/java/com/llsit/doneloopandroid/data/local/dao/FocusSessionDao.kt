package com.llsit.doneloopandroid.data.local.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.Query
import com.llsit.doneloopandroid.data.local.entity.FocusSession
import kotlinx.coroutines.flow.Flow

@Dao
interface FocusSessionDao {
    @Insert
    suspend fun insert(session: FocusSession): Long

    @Query("UPDATE focus_sessions SET completedAt = :ts WHERE id = :id")
    suspend fun markCompleted(id: Int, ts: Long = System.currentTimeMillis())

    @Query("UPDATE focus_sessions SET wasAborted = 1, completedAt = :ts WHERE id = :id")
    suspend fun markAborted(id: Int, ts: Long = System.currentTimeMillis())

    @Query(
        """
        SELECT * FROM focus_sessions
        WHERE startedAt >= :startOfDay
        ORDER BY startedAt DESC
    """
    )
    suspend fun getSessionsToday(startOfDay: Long): List<FocusSession>

    @Query("SELECT * FROM focus_sessions ORDER BY startedAt DESC LIMIT 20")
    fun observeRecentSessions(): Flow<List<FocusSession>>

    @Query("SELECT * FROM focus_sessions WHERE startedAt >= :start AND startedAt <= :end")
    suspend fun getSessionsForPeriod(start: Long, end: Long): List<FocusSession>
}