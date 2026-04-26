package com.llsit.doneloopandroid.features.applimit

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
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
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
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.llsit.doneloopandroid.core.toHoursMinutes
import com.llsit.doneloopandroid.features.limits.LimitPickerSheet
import com.llsit.doneloopandroid.features.limits.LimitedAppItem
import com.llsit.doneloopandroid.features.limits.SectionLabel
import com.llsit.doneloopandroid.features.setting.SnoozeDurationSheet
import com.llsit.doneloopandroid.ui.theme.Amber
import com.llsit.doneloopandroid.ui.theme.Cream
import com.llsit.doneloopandroid.ui.theme.CreamBorder
import com.llsit.doneloopandroid.ui.theme.CreamCard
import com.llsit.doneloopandroid.ui.theme.ErrorRedDark
import com.llsit.doneloopandroid.ui.theme.ErrorRedFill
import com.llsit.doneloopandroid.ui.theme.TextPrimary
import org.koin.androidx.compose.koinViewModel
import org.koin.core.parameter.parametersOf

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AppLimitDetailScreen(
    packageName: String,
    onBack: () -> Unit,
    viewModel: AppLimitDetailViewModel = koinViewModel(
        parameters = { parametersOf(packageName) },
    ),
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()

    var showLimitPicker by remember { mutableStateOf(false) }
    var showSnoozePicker by remember { mutableStateOf(false) }
    var showDeleteDialog by remember { mutableStateOf(false) }

    LaunchedEffect(Unit) {
        viewModel.event.collect { event ->
            when (event) {
                is AppLimitDetailEvent.Deleted -> onBack()
                else -> Unit
            }
        }
    }

    Scaffold(
        containerColor = Cream,
        topBar = {
            TopAppBar(
                title = { },
                navigationIcon = {
                    IconButton(
                        onClick = onBack,
                        modifier = Modifier
                            .padding(start = 8.dp)
                            .size(32.dp)
                            .clip(RoundedCornerShape(8.dp))
                            .background(CreamCard),
                    ) {
                        Icon(
                            Icons.AutoMirrored.Default.ArrowBack,
                            contentDescription = "Back",
                            tint = TextPrimary,
                            modifier = Modifier.size(16.dp),
                        )
                    }
                },
                actions = {
                    TextButton(onClick = { showDeleteDialog = true }) {
                        Text("Remove limit", fontSize = 12.sp, color = ErrorRedDark)
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = Cream,
                ),
            )
        },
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
                .padding(bottom = 32.dp),
        ) {

            // ── Hero ──────────────────────────────────────────────────────────
            AppHeroSection(detail = detail)

            // ── Usage ring ────────────────────────────────────────────────────
            UsageRingCard(detail = detail)

            // ── Stats row ─────────────────────────────────────────────────────
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 18.dp, vertical = 4.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                DetailStatCard(
                    modifier = Modifier.weight(1f),
                    label = "Weekly avg",
                    value = detail.weeklyAvgMs.toHoursMinutes() + "/day",
                )
                DetailStatCard(
                    modifier = Modifier.weight(1f),
                    label = "Limits hit",
                    value = "${detail.limitsHitThisWeek} this week",
                    valueColor = if (detail.limitsHitThisWeek > 2) ErrorRedDark else TextPrimary,
                )
            }

            Spacer(Modifier.height(12.dp))

            // ── Weekly mini chart ─────────────────────────────────────────────
            WeeklyMiniChart(
                data = detail.weeklyBreakdown,
                limitMs = detail.dailyLimitMs,
                modifier = Modifier.padding(horizontal = 18.dp),
            )

            HorizontalDivider(
                modifier = Modifier.padding(horizontal = 18.dp, vertical = 16.dp),
                thickness = 0.5.dp,
                color = CreamBorder,
            )

            // ── Daily limit settings ──────────────────────────────────────────
            SectionLabel("Daily limit")
            LimitSettingsGroup(
                detail = detail,
                onEditLimit = { showLimitPicker = true },
                onToggleEnabled = { viewModel.toggleEnabled(it) },
                onToggleFocusBlock = { viewModel.toggleBlockInFocus(it) },
            )

            // ── Snooze settings ───────────────────────────────────────────────
            SectionLabel("Snooze")
            SnoozeSettingsGroup(
                detail = detail,
                onToggleSnooze = { viewModel.toggleAllowSnooze(it) },
                onEditSnoozeDuration = { showSnoozePicker = true },
            )

            Spacer(Modifier.height(8.dp))

            // ── Delete button ─────────────────────────────────────────────────
            Button(
                onClick = { showDeleteDialog = true },
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 14.dp)
                    .height(50.dp),
                shape = RoundedCornerShape(14.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = ErrorRedFill,
                    contentColor = ErrorRedDark,
                ),
            ) {
                Text("Remove limit", fontSize = 13.sp, fontWeight = FontWeight.Medium)
            }
        }
    }

    // ── Sheets & dialogs ──────────────────────────────────────────────────────

    uiState.detail?.let { detail ->
        if (showLimitPicker) {
            LimitPickerSheet(
                item = LimitedAppItem(
                    packageName = detail.packageName,
                    appName = detail.appName,
                    icon = detail.icon,
                    usedMs = detail.todayUsedMs,
                    limitMs = detail.dailyLimitMs,
                    isEnabled = detail.isEnabled,
                    isBlockedInFocus = detail.isBlockedInFocus
                ),
                onSave = { limitMs, blockInFocus ->
                    viewModel.setDailyLimit(limitMs)
                    viewModel.toggleBlockInFocus(blockInFocus)
                    showLimitPicker = false
                },
                onRemove = {
                    showDeleteDialog = true
                    showLimitPicker = false
                },
                onDismiss = { showLimitPicker = false }
            )
        }

        if (showSnoozePicker) {
            SnoozeDurationSheet(
                current = detail.snoozeDurationMinutes,
                onConfirm = {
                    viewModel.setSnoozeDuration(it)
                    showSnoozePicker = false
                },
                onDismiss = { showSnoozePicker = false }
            )
        }

        if (showDeleteDialog) {
            DeleteLimitDialog(
                appName = detail.appName,
                onConfirm = {
                    viewModel.deleteLimit()
                    showDeleteDialog = false
                },
                onDismiss = { showDeleteDialog = false }
            )
        }
    }
}