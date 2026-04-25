package com.llsit.doneloopandroid.domain.usecase

import com.llsit.doneloopandroid.domain.repository.AppLimitDetailRepository
import com.llsit.doneloopandroid.features.dashboard.DayUsage

class GetAppWeeklyUsageUseCase(
    private val repository: AppLimitDetailRepository
) {
    suspend operator fun invoke(packageName: String): List<DayUsage> =
        repository.getWeeklyUsage(packageName)
}