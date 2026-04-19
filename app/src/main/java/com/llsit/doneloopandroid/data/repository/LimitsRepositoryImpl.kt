package com.llsit.doneloopandroid.data.repository

import com.llsit.doneloopandroid.data.local.dao.LimitsDao
import com.llsit.doneloopandroid.data.local.entity.toDomain
import com.llsit.doneloopandroid.data.local.entity.toEntity
import com.llsit.doneloopandroid.domain.model.AppLimit
import com.llsit.doneloopandroid.domain.repository.LimitsRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

class LimitsRepositoryImpl(private val dao: LimitsDao) : LimitsRepository {

    override suspend fun getAllLimits(): List<AppLimit> = 
        dao.getAllLimits().map { it.toDomain() }

    override fun observeAllLimits(): Flow<List<AppLimit>> = 
        dao.observeAllLimits().map { list -> list.map { it.toDomain() } }

    override suspend fun getLimitFor(packageName: String): AppLimit? = 
        dao.getLimitFor(packageName)?.toDomain()

    override suspend fun getFocusBlockList(): List<AppLimit> = 
        dao.getFocusBlockList().map { it.toDomain() }

    override suspend fun setLimit(packageName: String, dailyLimitMs: Long, blockInFocus: Boolean) {
        dao.upsert(
            com.llsit.doneloopandroid.data.local.entity.AppLimit(
                packageName = packageName,
                dailyLimitMs = dailyLimitMs,
                isBlockedInFocus = blockInFocus,
                updatedAt = System.currentTimeMillis()
            )
        )
    }

    override suspend fun toggleLimit(packageName: String, enabled: Boolean) {
        dao.setEnabled(packageName, enabled)
    }

    override suspend fun removeLimit(packageName: String) {
        dao.delete(packageName)
    }

    override suspend fun isLimitExceeded(packageName: String, usedMs: Long): Boolean {
        val limit = dao.getLimitFor(packageName) ?: return false
        return limit.isEnabled && usedMs >= limit.dailyLimitMs
    }

    override suspend fun getRemainingMs(packageName: String, usedMs: Long): Long? {
        val limit = dao.getLimitFor(packageName) ?: return null
        return (limit.dailyLimitMs - usedMs).coerceAtLeast(0L)
    }
}