package com.llsit.doneloopandroid.domain.usecase

import com.llsit.doneloopandroid.domain.model.InsightsDetail
import com.llsit.doneloopandroid.domain.model.InsightsPeriod
import com.llsit.doneloopandroid.domain.repository.InsightsDetailRepository
import com.llsit.doneloopandroid.domain.repository.SettingsRepository

class GetInsightsDetailUseCase(
    private val repository: InsightsDetailRepository,
    private val settingsRepository: SettingsRepository
) {
    suspend operator fun invoke(period: InsightsPeriod): InsightsDetail {
        val goalMs = settingsRepository.getSettings().dailyGoalMs
        return repository.getInsightsDetail(period, goalMs)
    }
}