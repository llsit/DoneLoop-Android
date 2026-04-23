package com.llsit.doneloopandroid.features.insights

import com.llsit.doneloopandroid.domain.model.AppBreakdownItem
import com.llsit.doneloopandroid.domain.model.InsightObservation
import com.llsit.doneloopandroid.domain.model.InsightsPeriod
import com.llsit.doneloopandroid.domain.model.WeeklyInsights

data class InsightsUiState(
    val selectedPeriod: InsightsPeriod = InsightsPeriod.WEEK,
    val insights: WeeklyInsights? = null,
    val appBreakdown: List<AppBreakdownItem> = emptyList(),
    val observations: List<InsightObservation> = emptyList(),
    val isLoading: Boolean = true,
    val error: String? = null
)