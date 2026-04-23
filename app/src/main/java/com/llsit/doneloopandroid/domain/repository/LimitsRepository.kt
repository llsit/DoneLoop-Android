package com.llsit.doneloopandroid.domain.repository

import com.llsit.doneloopandroid.domain.model.AppLimit
import com.llsit.doneloopandroid.domain.model.LimitsHitResult
import kotlinx.coroutines.flow.Flow

interface LimitsRepository {
    suspend fun getAllLimits(): List<AppLimit>
    fun observeAllLimits(): Flow<List<AppLimit>>
    suspend fun getLimitFor(packageName: String): AppLimit?
    suspend fun getFocusBlockList(): List<AppLimit>
    suspend fun setLimit(packageName: String, dailyLimitMs: Long, blockInFocus: Boolean = true)
    suspend fun toggleLimit(packageName: String, enabled: Boolean)
    suspend fun removeLimit(packageName: String)
    suspend fun isLimitExceeded(packageName: String, usedMs: Long): Boolean
    suspend fun getRemainingMs(packageName: String, usedMs: Long): Long?
    suspend fun getLimitsHitCount(start: Long, end: Long): LimitsHitResult
}