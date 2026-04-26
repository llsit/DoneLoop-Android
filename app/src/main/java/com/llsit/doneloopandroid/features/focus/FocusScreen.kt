package com.llsit.doneloopandroid.features.focus

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Close
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.google.accompanist.drawablepainter.rememberDrawablePainter
import com.llsit.doneloopandroid.core.toHoursMinutes
import com.llsit.doneloopandroid.domain.model.AppUsageStat
import com.llsit.doneloopandroid.ui.theme.AmberMid
import com.llsit.doneloopandroid.ui.theme.Cream
import com.llsit.doneloopandroid.ui.theme.CreamBorder
import com.llsit.doneloopandroid.ui.theme.CreamCard
import com.llsit.doneloopandroid.ui.theme.DarkSurface
import com.llsit.doneloopandroid.ui.theme.TextPrimary
import com.llsit.doneloopandroid.ui.theme.TextSecondary
import kotlinx.coroutines.launch
import org.koin.androidx.compose.koinViewModel

@Composable
fun FocusScreen(
    onStartSession: (durationMinutes: Int, sessionId: Int) -> Unit,
    onOpenHistory: () -> Unit,
    viewModel: FocusViewModel = koinViewModel()
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val coroutineScope = rememberCoroutineScope()

    val presets = listOf(15, 25, 45, 60)
    var showCustomPicker by remember { mutableStateOf(false) }
    var showAppPicker by remember { mutableStateOf(false) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Cream)
            .verticalScroll(rememberScrollState())
            .padding(bottom = 80.dp)
    ) {
        // Header
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 18.dp, vertical = 20.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                "Focus mode",
                fontSize = 22.sp,
                fontWeight = FontWeight.Medium,
                color = TextPrimary
            )
            TextButton(onClick = { onOpenHistory() }) {
                Text("History", fontSize = 12.sp, color = AmberMid)
            }
        }

        // Stats
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 18.dp),
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            StatMini(
                modifier = Modifier.weight(1f),
                label = "Sessions today",
                value = "${uiState.sessionsToday}"
            )
            StatMini(
                modifier = Modifier.weight(1f),
                label = "Time focused",
                value = uiState.totalFocusedMsToday.toHoursMinutes()
            )
        }

        Spacer(Modifier.height(20.dp))
        HorizontalDivider(
            modifier = Modifier.padding(horizontal = 18.dp),
            thickness = 0.5.dp, color = CreamBorder
        )
        Spacer(Modifier.height(20.dp))

        // Duration presets
        LazyRow(
            contentPadding = PaddingValues(horizontal = 18.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            items(presets) { preset ->
                DurationChip(
                    label = if (preset < 60) "$preset min" else "1 hour",
                    isSelected = uiState.selectedMinutes == preset,
                    onClick = { viewModel.setDuration(preset) }
                )
            }
            item {
                DurationChip(
                    label = "Custom",
                    isSelected = uiState.selectedMinutes !in presets,
                    onClick = { showCustomPicker = true }
                )
            }
        }

        Spacer(Modifier.height(24.dp))

        // Timer ring display
        FocusTimerRing(
            totalMinutes = uiState.selectedMinutes,
            progress = 0f,
            modifier = Modifier.align(Alignment.CenterHorizontally)
        )

        Spacer(Modifier.height(24.dp))

        // Blocked apps section
        Column(modifier = Modifier.padding(horizontal = 18.dp)) {
            Text(
                "BLOCK THESE APPS",
                fontSize = 11.sp,
                color = TextSecondary,
                letterSpacing = 0.06.sp
            )
            Spacer(Modifier.height(8.dp))

            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                uiState.blockedApps.forEach { app ->
                    AppBlockChip(
                        app = app,
                        onRemove = { viewModel.removeBlockedApp(app.packageName) }
                    )
                }
                AddAppChip(onClick = { showAppPicker = true })
            }
        }

        Spacer(Modifier.height(24.dp))

        // Start button
        Column(modifier = Modifier.padding(horizontal = 18.dp)) {
            Button(
                onClick = {
                    coroutineScope.launch {
                        val sessionId = viewModel.startSession()
                        onStartSession(uiState.selectedMinutes, sessionId)
                    }
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(52.dp),
                shape = RoundedCornerShape(14.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = DarkSurface,
                    contentColor = Cream
                )
            ) {
                Text("Start session", fontSize = 15.sp, fontWeight = FontWeight.Medium)
            }

            Spacer(Modifier.height(8.dp))

            TextButton(
                onClick = { viewModel.useLimitBlocklist() },
                modifier = Modifier.fillMaxWidth()
            ) {
                Text("Use limit blocklist", fontSize = 12.sp, color = TextSecondary)
            }
        }
    }

    // Custom duration bottom sheet
    if (showCustomPicker) {
        CustomDurationSheet(
            current = uiState.selectedMinutes,
            onConfirm = { viewModel.setDuration(it); showCustomPicker = false },
            onDismiss = { showCustomPicker = false }
        )
    }

    // App picker bottom sheet
    if (showAppPicker) {
        FocusAppPickerSheet(
            onAppSelected = { app ->
                viewModel.addBlockedApp(app)
                showAppPicker = false
            },
            onDismiss = { showAppPicker = false }
        )
    }
}

@Composable
fun AppBlockChip(app: AppUsageStat, onRemove: () -> Unit) {
    Surface(shape = RoundedCornerShape(20.dp), color = CreamCard) {
        Row(
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            app.icon?.let {
                Image(
                    painter = rememberDrawablePainter(it),
                    contentDescription = app.appName,
                    modifier = Modifier
                        .size(18.dp)
                        .clip(RoundedCornerShape(4.dp))
                )
            }
            Text(app.appName, fontSize = 11.sp, color = TextPrimary)
            Icon(
                Icons.Default.Close, contentDescription = "Remove",
                tint = TextSecondary,
                modifier = Modifier
                    .size(14.dp)
                    .clickable { onRemove() }
            )
        }
    }
}

@Composable
fun AddAppChip(onClick: () -> Unit) {
    Surface(
        shape = RoundedCornerShape(20.dp),
        color = Color.Transparent,
        border = BorderStroke(0.5.dp, CreamBorder),
        modifier = Modifier.clickable { onClick() }
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            Icon(
                Icons.Default.Add, contentDescription = null,
                tint = TextSecondary, modifier = Modifier.size(14.dp)
            )
            Text("Add", fontSize = 11.sp, color = TextSecondary)
        }
    }
}

@Composable
fun BlockedAppChip(packageName: String) {
    val context = LocalContext.current
    val appName = remember(packageName) {
        try {
            val info = context.packageManager.getApplicationInfo(packageName, 0)
            context.packageManager.getApplicationLabel(info).toString()
        } catch (_: Exception) {
            packageName
        }
    }
    Surface(shape = RoundedCornerShape(20.dp), color = CreamCard) {
        Text(
            appName,
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
            fontSize = 11.sp,
            color = TextPrimary
        )
    }
}

@Composable
fun StatMini(modifier: Modifier = Modifier, label: String, value: String) {
    Column(
        modifier = modifier
            .clip(RoundedCornerShape(12.dp))
            .background(CreamCard)
            .padding(12.dp)
    ) {
        Text(label, fontSize = 11.sp, color = TextSecondary)
        Spacer(Modifier.height(4.dp))
        Text(value, fontSize = 20.sp, fontWeight = FontWeight.Medium, color = TextPrimary)
    }
}