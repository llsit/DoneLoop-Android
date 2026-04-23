package com.llsit.doneloopandroid.domain.usecase

import com.llsit.doneloopandroid.domain.model.AppBreakdownItem
import com.llsit.doneloopandroid.domain.model.InsightsPeriod
import com.llsit.doneloopandroid.domain.repository.InsightsRepository

class GetAppBreakdownUseCase(
    private val insightsRepository: InsightsRepository
) {
    suspend operator fun invoke(period: InsightsPeriod): List<AppBreakdownItem> =
        insightsRepository.getAppBreakdown(period)
}