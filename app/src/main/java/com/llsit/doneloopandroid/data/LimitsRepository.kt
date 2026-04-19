package com.llsit.doneloopandroid.data

import com.llsit.doneloopandroid.data.local.AppDatabase
import com.llsit.doneloopandroid.data.local.entity.AppLimit
import kotlinx.coroutines.flow.Flow

class LimitsRepository(db: AppDatabase) {

    private val dao = db.limitsDao()

    // ─── Read ─────────────────────────────────────────────────────────────────

    suspend fun getAllLimits(): List<AppLimit> = dao.getAllLimits()

    fun observeAllLimits(): Flow<List<AppLimit>> = dao.observeAllLimits()

    suspend fun getLimitFor(packageName: String): AppLimit? = dao.getLimitFor(packageName)

    suspend fun getFocusBlockList(): List<AppLimit> = dao.getFocusBlockList()

    // ─── Write ────────────────────────────────────────────────────────────────

    suspend fun setLimit(packageName: String, dailyLimitMs: Long, blockInFocus: Boolean = true) {
        dao.upsert(
            AppLimit(
                packageName = packageName,
                dailyLimitMs = dailyLimitMs,
                isBlockedInFocus = blockInFocus,
                updatedAt = System.currentTimeMillis()
            )
        )
    }

    suspend fun toggleLimit(packageName: String, enabled: Boolean) {
        dao.setEnabled(packageName, enabled)
    }

    suspend fun removeLimit(packageName: String) {
        dao.delete(packageName)
    }

    // ─── Limit status helpers (used by blocker service) ───────────────────────

    suspend fun isLimitExceeded(packageName: String, usedMs: Long): Boolean {
        val limit = dao.getLimitFor(packageName) ?: return false
        return limit.isEnabled && usedMs >= limit.dailyLimitMs
    }

    suspend fun getRemainingMs(packageName: String, usedMs: Long): Long? {
        val limit = dao.getLimitFor(packageName) ?: return null
        return (limit.dailyLimitMs - usedMs).coerceAtLeast(0L)
    }
}