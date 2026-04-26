package com.llsit.doneloopandroid.domain.repository

import com.llsit.doneloopandroid.domain.model.InsightsDetail
import com.llsit.doneloopandroid.domain.model.InsightsPeriod

interface InsightsDetailRepository {
    suspend fun getInsightsDetail(
        period: InsightsPeriod,
        goalMs: Long,
    ): InsightsDetail

    suspend fun getCurrentStreak(goalMs: Long): Int

    suspend fun exportInsightsCsv(period: InsightsPeriod): String
}