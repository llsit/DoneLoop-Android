package com.llsit.doneloopandroid.data.local.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import com.llsit.doneloopandroid.data.local.entity.AppLimit
import kotlinx.coroutines.flow.Flow

@Dao
interface LimitsDao {

    @Query("SELECT * FROM app_limits WHERE isEnabled = 1")
    fun observeAllLimits(): Flow<List<AppLimit>>

    @Query("SELECT * FROM app_limits WHERE isEnabled = 1")
    suspend fun getAllLimits(): List<AppLimit>

    @Query("SELECT * FROM app_limits WHERE packageName = :packageName LIMIT 1")
    suspend fun getLimitFor(packageName: String): AppLimit?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsert(limit: AppLimit)

    @Query("UPDATE app_limits SET isEnabled = :enabled, updatedAt = :now WHERE packageName = :packageName")
    suspend fun setEnabled(
        packageName: String,
        enabled: Boolean,
        now: Long = System.currentTimeMillis()
    )

    @Query("DELETE FROM app_limits WHERE packageName = :packageName")
    suspend fun delete(packageName: String)

    @Query("SELECT * FROM app_limits WHERE isBlockedInFocus = 1 AND isEnabled = 1")
    suspend fun getFocusBlockList(): List<AppLimit>
}