package com.llsit.doneloopandroid.features.insightsdetail

import com.llsit.doneloopandroid.domain.model.InsightsDetail
import com.llsit.doneloopandroid.domain.model.InsightsPeriod

data class InsightsDetailUiState(
    val selectedPeriod: InsightsPeriod = InsightsPeriod.WEEK,
    val detail: InsightsDetail? = null,
    val isLoading: Boolean = true,
    val isExporting: Boolean = false,
    val error: String? = null
)

sealed interface InsightsDetailEvent {
    data class ExportReady(val csv: String) : InsightsDetailEvent
    data class Error(val message: String) : InsightsDetailEvent
}