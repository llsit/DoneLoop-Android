package com.llsit.doneloopandroid.features.insightsdetail

import android.content.Context
import android.content.Intent
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.llsit.doneloopandroid.features.insights.ObservationCard
import com.llsit.doneloopandroid.features.insights.PeriodSelector
import com.llsit.doneloopandroid.features.limits.SectionLabel
import com.llsit.doneloopandroid.ui.theme.Amber
import com.llsit.doneloopandroid.ui.theme.AmberMid
import com.llsit.doneloopandroid.ui.theme.Cream
import com.llsit.doneloopandroid.ui.theme.CreamCard
import com.llsit.doneloopandroid.ui.theme.TextPrimary
import org.koin.androidx.compose.koinViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun InsightsDetailScreen(
    onBack: () -> Unit,
    viewModel: InsightsDetailViewModel = koinViewModel()
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val context = LocalContext.current

    LaunchedEffect(Unit) {
        viewModel.event.collect { event ->
            when (event) {
                is InsightsDetailEvent.ExportReady -> shareInsightsCsv(context, event.csv)
                is InsightsDetailEvent.Error -> { /* show snackbar */
                }
            }
        }
    }

    Scaffold(
        containerColor = Cream,
        topBar = {
            TopAppBar(
                title = {
                    Text(
                        "Detailed insights",
                        fontSize = 16.sp, fontWeight = FontWeight.Medium, color = TextPrimary
                    )
                },
                navigationIcon = {
                    IconButton(
                        onClick = onBack,
                        modifier = Modifier
                            .padding(start = 8.dp)
                            .size(32.dp)
                            .clip(RoundedCornerShape(8.dp))
                            .background(CreamCard)
                    ) {
                        Icon(
                            Icons.AutoMirrored.Default.ArrowBack,
                            contentDescription = "Back",
                            tint = TextPrimary,
                            modifier = Modifier.size(16.dp)
                        )
                    }
                },
                actions = {
                    TextButton(
                        onClick = { viewModel.export() },
                        enabled = !uiState.isExporting
                    ) {
                        if (uiState.isExporting) {
                            CircularProgressIndicator(
                                color = AmberMid,
                                modifier = Modifier.size(14.dp),
                                strokeWidth = 1.5.dp
                            )
                        } else {
                            Text("Export", fontSize = 12.sp, color = AmberMid)
                        }
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = Cream)
            )
        }
    ) { padding ->

        if (uiState.isLoading) {
            Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                CircularProgressIndicator(color = Amber)
            }
            return@Scaffold
        }

        val detail = uiState.detail ?: return@Scaffold

        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .verticalScroll(rememberScrollState())
                .padding(bottom = 32.dp)
        ) {

            // Period selector
            PeriodSelector(
                selected = uiState.selectedPeriod,
                onSelect = { viewModel.selectPeriod(it) }
            )

            // Summary card
            DetailSummaryCard(detail = detail)

            // Hourly chart
            SectionLabel("Hourly distribution")
            HourlyBarChart(
                data = detail.hourlyDistribution,
                modifier = Modifier.padding(horizontal = 18.dp)
            )

            Spacer(Modifier.height(12.dp))

            // Hourly stats grid
            HourlyStatsGrid(detail = detail)

            // App breakdown
            SectionLabel("App breakdown")
            DetailAppBreakdown(
                apps = detail.appBreakdown,
                totalMs = detail.totalMs
            )

            // Streak card
            StreakCard(streak = detail.currentStreak)

            // Observations
            if (detail.observations.isNotEmpty()) {
                SectionLabel("Observations")
                detail.observations.forEach { obs ->
                    ObservationCard(observation = obs)
                }
            }
        }
    }
}

fun shareInsightsCsv(context: Context, csv: String) {
    val file = java.io.File(context.cacheDir, "brainrot_insights.csv")
    file.writeText(csv)
    val uri = androidx.core.content.FileProvider.getUriForFile(
        context,
        "${context.packageName}.provider",
        file
    )
    val intent = Intent(Intent.ACTION_SEND).apply {
        type = "text/csv"
        putExtra(Intent.EXTRA_STREAM, uri)
        addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
    }
    context.startActivity(Intent.createChooser(intent, "Export insights"))
}