package com.llsit.doneloopandroid.domain.usecase

import com.llsit.doneloopandroid.domain.repository.InsightsDetailRepository
import com.llsit.doneloopandroid.domain.repository.SettingsRepository

class GetStreakUseCase(
    private val repository: InsightsDetailRepository,
    private val settingsRepository: SettingsRepository
) {
    suspend operator fun invoke(): Int {
        val goalMs = settingsRepository.getSettings().dailyGoalMs
        return repository.getCurrentStreak(goalMs)
    }
}