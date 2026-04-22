package com.llsit.doneloopandroid.features.dashboard

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import org.koin.androidx.compose.koinViewModel

@Composable
fun DashboardScreen(
    viewModel: DashboardViewModel = koinViewModel(),
    onSeeAllApps: () -> Unit,
    onStartFocus: () -> Unit
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .background(MaterialTheme.colorScheme.background)
    ) {
        GreetingHeader(streak = uiState.currentStreak)
        TotalTimeCard(
            totalMs = uiState.todayTotalMs,
            goalMs = uiState.dailyGoalMs
        )
        StatsRow(
            deltaMs = uiState.deltaVsYesterdayMs,
            pickups = uiState.pickupsToday
        )
        WeeklyBarChart(weeklyData = uiState.weeklyData)
        TopAppsList(
            apps = uiState.topApps,
            onSeeAll = { onSeeAllApps() }
        )
        FocusModeCard(onStart = { onStartFocus() })
    }
}