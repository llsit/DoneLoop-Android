package com.llsit.doneloopandroid.domain.usecase

import com.llsit.doneloopandroid.domain.model.HourlyUsage
import com.llsit.doneloopandroid.domain.model.InsightsPeriod
import com.llsit.doneloopandroid.domain.repository.InsightsRepository

class GetHourlyDistributionUseCase(
    private val insightsRepository: InsightsRepository
) {
    suspend operator fun invoke(period: InsightsPeriod): List<HourlyUsage> {
        val raw = insightsRepository.getHourlyDistribution(period)
        val maxMs = raw.values.maxOrNull() ?: 1L
        val peakHour = raw.maxByOrNull { it.value }?.key ?: 21

        return (0..23).map { hour ->
            val ms = raw[hour] ?: 0L
            HourlyUsage(
                hour = hour,
                totalMs = ms,
                isPeak = ms >= maxMs * 0.75f,
                isNight = hour in 0..5,
            )
        }
    }
}