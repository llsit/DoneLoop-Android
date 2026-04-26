package com.llsit.doneloopandroid.data.local.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import com.llsit.doneloopandroid.data.local.entity.AppLimitEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface LimitsDao {

    @Query("SELECT * FROM app_limits WHERE isEnabled = 1")
    fun observeAllLimits(): Flow<List<AppLimitEntity>>

    @Query("SELECT * FROM app_limits WHERE isEnabled = 1")
    suspend fun getAllLimits(): List<AppLimitEntity>

    @Query("SELECT * FROM app_limits WHERE packageName = :packageName LIMIT 1")
    suspend fun getLimitFor(packageName: String): AppLimitEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsert(limit: AppLimitEntity)

    @Query("UPDATE app_limits SET isEnabled = :enabled, updatedAt = :now WHERE packageName = :packageName")
    suspend fun setEnabled(
        packageName: String,
        enabled: Boolean,
        now: Long = System.currentTimeMillis()
    )

    @Query("DELETE FROM app_limits WHERE packageName = :packageName")
    suspend fun delete(packageName: String)

    @Query("SELECT * FROM app_limits WHERE isBlockedInFocus = 1 AND isEnabled = 1")
    suspend fun getFocusBlockList(): List<AppLimitEntity>
}