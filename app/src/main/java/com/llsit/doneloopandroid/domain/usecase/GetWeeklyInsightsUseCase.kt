package com.llsit.doneloopandroid.domain.usecase

import com.llsit.doneloopandroid.domain.model.InsightsPeriod
import com.llsit.doneloopandroid.domain.model.WeeklyInsights
import com.llsit.doneloopandroid.domain.repository.InsightsRepository
import com.llsit.doneloopandroid.domain.repository.SettingsRepository

class GetWeeklyInsightsUseCase(
    private val insightsRepository: InsightsRepository,
    private val settingsRepository: SettingsRepository
) {
    suspend operator fun invoke(period: InsightsPeriod): WeeklyInsights {
        val goalMs = settingsRepository.getSettings().dailyGoalMs
        return insightsRepository.getWeeklyInsights(period, goalMs)
    }
}