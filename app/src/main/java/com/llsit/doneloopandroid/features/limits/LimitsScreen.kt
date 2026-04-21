package com.llsit.doneloopandroid.features.limits

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.llsit.doneloopandroid.ui.theme.TextPrimary
import org.koin.androidx.compose.koinViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun LimitsScreen(
    onPickApp: () -> Unit,
    viewModel: LimitsViewModel = koinViewModel()
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val sheetTarget by viewModel.sheetTarget.collectAsStateWithLifecycle()
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Text("App limits", fontWeight = FontWeight.Medium)
                },
                actions = {
                    IconButton(onClick = onPickApp) {
                        Icon(
                            Icons.Default.Add, contentDescription = "Add limit",
                            tint = MaterialTheme.colorScheme.primary
                        )
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.background
                )
            )
        }
    ) { padding ->

        if (uiState.isLoading) {
            Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                CircularProgressIndicator(color = MaterialTheme.colorScheme.primary)
            }
            return@Scaffold
        }

        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .verticalScroll(rememberScrollState())
        ) {
            LimitsSummaryRow(
                totalSet = uiState.totalLimitsSet,
                hitToday = uiState.limitsHitToday
            )

            if (uiState.activeLimits.isNotEmpty()) {
                SectionLabel("Active limits")
                uiState.activeLimits.forEachIndexed { i, item ->
                    LimitAppRow(
                        item = item,
                        onToggle = { viewModel.toggleLimit(item.packageName, it) },
                        onEdit = { viewModel.openSheet(item) }
                    )
                    if (i < uiState.activeLimits.lastIndex) {
                        HorizontalDivider(
                            modifier = Modifier.padding(horizontal = 16.dp),
                            thickness = 0.5.dp,
                            color = MaterialTheme.colorScheme.outlineVariant
                        )
                    }
                }
            }

            if (uiState.pausedLimits.isNotEmpty()) {
                Spacer(Modifier.height(16.dp))
                SectionLabel("Paused")
                uiState.pausedLimits.forEachIndexed { i, item ->
                    LimitAppRow(
                        item = item,
                        onToggle = { viewModel.toggleLimit(item.packageName, it) },
                        onEdit = { viewModel.openSheet(item) },
                        dimmed = true
                    )
                    if (i < uiState.pausedLimits.lastIndex) {
                        HorizontalDivider(
                            modifier = Modifier.padding(horizontal = 16.dp),
                            thickness = 0.5.dp
                        )
                    }
                }
            }

            if (uiState.activeLimits.isEmpty() && uiState.pausedLimits.isEmpty()) {
//                EmptyLimitsState(onAdd = onPickApp)
            }

            Spacer(Modifier.height(80.dp))
        }
    }

    sheetTarget?.let { target ->
        ModalBottomSheet(
            onDismissRequest = { viewModel.closeSheet() },
            sheetState = sheetState
        ) {
            LimitPickerSheet(
                item = target,
                onSave = { limitMs, blockInFocus ->
                    viewModel.setLimit(target.packageName, limitMs, blockInFocus)
                },
                onRemove = {
                    viewModel.removeLimit(target.packageName)
                    viewModel.closeSheet()
                },
                onDismiss = { viewModel.closeSheet() }
            )
        }
    }
}

@Composable
fun SectionLabel(text: String) {
    Text(
        text = text,
        fontSize = 13.sp,
        fontWeight = FontWeight.Medium,
        color = TextPrimary,
        modifier = Modifier.padding(horizontal = 18.dp, vertical = 8.dp)
    )
}