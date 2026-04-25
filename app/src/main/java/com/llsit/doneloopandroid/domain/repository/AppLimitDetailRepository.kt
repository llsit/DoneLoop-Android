package com.llsit.doneloopandroid.domain.repository

import com.llsit.doneloopandroid.domain.model.AppLimitDetail
import com.llsit.doneloopandroid.domain.model.UpdateLimitRequest
import com.llsit.doneloopandroid.features.dashboard.DayUsage

interface AppLimitDetailRepository {
    suspend fun getAppLimitDetail(packageName: String): AppLimitDetail?
    suspend fun updateLimit(request: UpdateLimitRequest)
    suspend fun deleteLimit(packageName: String)
    suspend fun getWeeklyUsage(packageName: String): List<DayUsage>
}