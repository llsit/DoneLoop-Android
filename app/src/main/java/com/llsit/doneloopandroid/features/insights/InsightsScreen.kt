package com.llsit.doneloopandroid.features.insights

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.llsit.doneloopandroid.domain.model.label
import com.llsit.doneloopandroid.features.limits.SectionLabel
import com.llsit.doneloopandroid.ui.theme.Amber
import com.llsit.doneloopandroid.ui.theme.Cream
import com.llsit.doneloopandroid.ui.theme.TextPrimary
import com.llsit.doneloopandroid.ui.theme.TextSecondary
import org.koin.androidx.compose.koinViewModel

@Composable
fun InsightsScreen(
    viewModel: InsightsViewModel = koinViewModel(),
    onSeeDetail: () -> Unit
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Cream)
            .verticalScroll(rememberScrollState())
            .padding(bottom = 80.dp)
    ) {
        Text(
            "Insights",
            fontSize = 22.sp,
            fontWeight = FontWeight.Medium,
            color = TextPrimary,
            modifier = Modifier.padding(horizontal = 18.dp, vertical = 20.dp)
        )

        // Period selector
        PeriodSelector(
            selected = uiState.selectedPeriod,
            onSelect = { viewModel.selectPeriod(it) }
        )

        if (uiState.isLoading) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(300.dp),
                contentAlignment = Alignment.Center
            ) {
                CircularProgressIndicator(color = Amber)
            }
            return@Column
        }

        uiState.error?.let {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(32.dp),
                contentAlignment = Alignment.Center
            ) {
                Text("Could not load insights", color = TextSecondary)
            }
            return@Column
        }

        uiState.insights?.let { insights ->

            // Summary card
            SummaryCard(insights = insights)

            // Bar chart
            InsightsBarChart(
                data = insights.dailyBreakdown,
                goalMs = insights.averageDailyMs
            )

            Spacer(Modifier.height(4.dp))

            // Stats grid
            InsightsStatsGrid(insights = insights)

            // App breakdown
            if (uiState.appBreakdown.isNotEmpty()) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(end = 4.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    SectionLabel("Top apps this ${uiState.selectedPeriod.label}")
                    TextButton(onClick = onSeeDetail) {
                        Text(
                            "See all",
                            color = Amber,
                            fontSize = 13.sp,
                            fontWeight = FontWeight.Medium
                        )
                    }
                }
                AppBreakdownList(apps = uiState.appBreakdown)
            }

            // Observations
            if (uiState.observations.isNotEmpty()) {
                SectionLabel("Observations")
                uiState.observations.forEach { obs ->
                    ObservationCard(observation = obs)
                }
            }
        }
    }
}

