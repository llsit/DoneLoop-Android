package com.llsit.doneloopandroid.domain.repository

import com.llsit.doneloopandroid.domain.model.AppBreakdownItem
import com.llsit.doneloopandroid.domain.model.InsightsPeriod
import com.llsit.doneloopandroid.domain.model.WeeklyInsights

interface InsightsRepository {
    suspend fun getWeeklyInsights(
        period: InsightsPeriod,
        goalMs: Long
    ): WeeklyInsights

    suspend fun getAppBreakdown(
        period: InsightsPeriod
    ): List<AppBreakdownItem>

    suspend fun getHourlyDistribution(
        period: InsightsPeriod
    ): Map<Int, Long>  // hour → totalMs
}