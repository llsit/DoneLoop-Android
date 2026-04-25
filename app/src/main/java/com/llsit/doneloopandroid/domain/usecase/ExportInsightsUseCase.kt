package com.llsit.doneloopandroid.domain.usecase

import com.llsit.doneloopandroid.domain.model.InsightsPeriod
import com.llsit.doneloopandroid.domain.repository.InsightsDetailRepository

class ExportInsightsUseCase(
    private val repository: InsightsDetailRepository
) {
    suspend operator fun invoke(period: InsightsPeriod): String =
        repository.exportInsightsCsv(period)
}