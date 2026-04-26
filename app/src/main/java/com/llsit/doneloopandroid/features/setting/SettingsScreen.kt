package com.llsit.doneloopandroid.features.setting

import android.content.Intent
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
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
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.outlined.DeleteOutline
import androidx.compose.material.icons.outlined.Description
import androidx.compose.material.icons.outlined.LocalFireDepartment
import androidx.compose.material.icons.outlined.Lock
import androidx.compose.material.icons.outlined.NotificationsNone
import androidx.compose.material.icons.outlined.PhoneAndroid
import androidx.compose.material.icons.outlined.Policy
import androidx.compose.material.icons.outlined.Schedule
import androidx.compose.material.icons.outlined.Snooze
import androidx.compose.material.icons.outlined.StarOutline
import androidx.compose.material.icons.outlined.TrackChanges
import androidx.compose.material.icons.outlined.WbSunny
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.net.toUri
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.llsit.doneloopandroid.core.toHoursMinutes
import com.llsit.doneloopandroid.ui.theme.Amber
import com.llsit.doneloopandroid.ui.theme.AmberDark
import com.llsit.doneloopandroid.ui.theme.AmberXLight
import com.llsit.doneloopandroid.ui.theme.Cream
import com.llsit.doneloopandroid.ui.theme.CreamBorder
import com.llsit.doneloopandroid.ui.theme.CreamCard
import com.llsit.doneloopandroid.ui.theme.DarkSurface
import com.llsit.doneloopandroid.ui.theme.ErrorRedDark
import com.llsit.doneloopandroid.ui.theme.ErrorRedFill
import com.llsit.doneloopandroid.ui.theme.SuccessGreenFill
import com.llsit.doneloopandroid.ui.theme.TextPrimary
import com.llsit.doneloopandroid.ui.theme.TextSecondary
import com.llsit.doneloopandroid.ui.theme.TextTertiary
import org.koin.androidx.compose.koinViewModel

@Composable
fun SettingsScreen(
    viewModel: SettingsViewModel = koinViewModel(),
    onShowPaywall: () -> Unit
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val context = LocalContext.current
    val coroutineScope = rememberCoroutineScope()

    var showGoalPicker by remember { mutableStateOf(false) }
    var showResetDialog by remember { mutableStateOf(false) }
    var showSnoozePicker by remember { mutableStateOf(false) }
    var showPaywall by remember { mutableStateOf(false) }

    // Handle one-shot events
    LaunchedEffect(Unit) {
        viewModel.event.collect { event ->
            when (event) {
                is SettingsEvent.ShowPaywall -> onShowPaywall()
                is SettingsEvent.DataReset -> { /* show toast */
                }
            }
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Cream)
            .verticalScroll(rememberScrollState())
            .padding(bottom = 80.dp)
    ) {
        Text(
            "Settings",
            fontSize = 22.sp,
            fontWeight = FontWeight.Medium,
            color = TextPrimary,
            modifier = Modifier.padding(horizontal = 18.dp, vertical = 20.dp)
        )

        // ── Profile / Pro card ────────────────────────────────────────────────
        ProfileCard(
            isPro = uiState.isPro,
            onUpgrade = { viewModel.openPaywall() }
        )

        // ── Daily goal ────────────────────────────────────────────────────────
        SettingsSectionLabel("Daily goal")
        SettingsGroup {
            SettingsRow(
                icon = Icons.Outlined.TrackChanges,
                iconBg = Color(0xFFFFF3E0),
                title = "Daily screen time goal",
                subtitle = "When exceeded, you get a warning",
                trailingContent = {
                    SettingsValue(uiState.dailyGoalMs.toHoursMinutes())
                },
                onClick = { showGoalPicker = true }
            )
            SettingsDivider()
            SettingsRow(
                icon = Icons.Outlined.Schedule,
                iconBg = CreamCard,
                title = "Limits reset time",
                subtitle = "Daily limits reset at this time",
                trailingContent = {
                    SettingsValue(
                        if (uiState.resetHour == 0) "Midnight" else "%02d:00".format(
                            uiState.resetHour
                        )
                    )
                },
                onClick = { showResetDialog = true }
            )
        }

        // ── Notifications ─────────────────────────────────────────────────────
        SettingsSectionLabel("Notifications")
        SettingsGroup {
            SettingsRow(
                icon = Icons.Outlined.NotificationsNone,
                iconBg = AmberXLight,
                title = "80% warning",
                subtitle = "Alert when nearing your limit",
                trailingContent = {
                    BrainrotSwitch(
                        checked = uiState.show80PercentWarning,
                        onCheckedChange = { viewModel.toggle80PctWarning(it) }
                    )
                }
            )
            SettingsDivider()
            SettingsRow(
                icon = Icons.Outlined.WbSunny,
                iconBg = AmberXLight,
                title = "Daily summary",
                subtitle = "Evening recap of your usage",
                trailingContent = {
                    BrainrotSwitch(
                        checked = uiState.showDailySummary,
                        onCheckedChange = { viewModel.toggleDailySummary(it) }
                    )
                }
            )
            SettingsDivider()
            SettingsRow(
                icon = Icons.Outlined.LocalFireDepartment,
                iconBg = AmberXLight,
                title = "Streak reminders",
                subtitle = "Stay on track with your goals",
                trailingContent = {
                    BrainrotSwitch(
                        checked = uiState.showStreakReminders,
                        onCheckedChange = { viewModel.toggleStreakReminders(it) }
                    )
                }
            )
        }

        // ── Blocking ──────────────────────────────────────────────────────────
        SettingsSectionLabel("Blocking")
        SettingsGroup {
            SettingsRow(
                icon = Icons.Outlined.Lock,
                iconBg = CreamCard,
                title = "Strict mode",
                subtitle = "Disable snooze override",
                trailingContent = {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        if (!uiState.isPro) ProBadge()
                        BrainrotSwitch(
                            checked = uiState.strictMode,
                            onCheckedChange = { viewModel.toggleStrictMode(it) }
                        )
                    }
                }
            )
            SettingsDivider()
            SettingsRow(
                icon = Icons.Outlined.Snooze,
                iconBg = CreamCard,
                title = "Snooze duration",
                subtitle = "How long a snooze lasts",
                trailingContent = {
                    SettingsValue("${uiState.snoozeDurationMinutes} min")
                },
                onClick = { showSnoozePicker = true }
            )
        }

        // ── App ───────────────────────────────────────────────────────────────
        SettingsSectionLabel("App")
        SettingsGroup {
            SettingsRow(
                icon = Icons.Outlined.StarOutline,
                iconBg = SuccessGreenFill,
                title = "Rate Brainrot",
                onClick = {
                    context.startActivity(
                        Intent(
                            Intent.ACTION_VIEW,
                            "market://details?id=${context.packageName}".toUri()
                        )
                    )
                }
            )
            SettingsDivider()
            SettingsRow(
                icon = Icons.Outlined.Policy,
                iconBg = Color(0xFFE3F2FD),
                title = "Privacy policy",
                onClick = {
                    context.startActivity(
                        Intent(
                            Intent.ACTION_VIEW,
                            "https://yourapp.com/privacy".toUri()
                        )
                    )
                }
            )
            SettingsDivider()
            SettingsRow(
                icon = Icons.Outlined.Description,
                iconBg = Color(0xFFE3F2FD),
                title = "Terms of service",
                onClick = {
                    context.startActivity(
                        Intent(
                            Intent.ACTION_VIEW,
                            "https://yourapp.com/terms".toUri()
                        )
                    )
                }
            )
            SettingsDivider()
            SettingsRow(
                icon = Icons.Outlined.PhoneAndroid,
                iconBg = CreamCard,
                title = "App version",
                trailingContent = { SettingsValue(uiState.appVersion) }
            )
        }

        // ── Danger zone ───────────────────────────────────────────────────────
        SettingsGroup {
            SettingsRow(
                icon = Icons.Outlined.DeleteOutline,
                iconBg = ErrorRedFill,
                title = "Reset all data",
                titleColor = ErrorRedDark,
                onClick = { showResetDialog = true }
            )
        }

        Spacer(Modifier.height(8.dp))
    }

    // ── Sheets & Dialogs ──────────────────────────────────────────────────────

    if (showGoalPicker) {
        GoalPickerSheet(
            currentMs = uiState.dailyGoalMs,
            onConfirm = { viewModel.setDailyGoal(it); showGoalPicker = false },
            onDismiss = { showGoalPicker = false }
        )
    }

    if (showSnoozePicker) {
        SnoozeDurationSheet(
            current = uiState.snoozeDurationMinutes,
            onConfirm = { viewModel.setSnoozeDuration(it); showSnoozePicker = false },
            onDismiss = { showSnoozePicker = false }
        )
    }

    if (showResetDialog) {
        ResetConfirmDialog(
            onConfirm = { viewModel.resetAllData(); showResetDialog = false },
            onDismiss = { showResetDialog = false }
        )
    }
}

@Composable
fun SettingsSectionLabel(text: String) {
    Text(
        text = text.uppercase(),
        fontSize = 11.sp,
        color = TextSecondary,
        letterSpacing = 0.05.sp,
        modifier = Modifier.padding(horizontal = 18.dp, vertical = 8.dp)
    )
}

@Composable
fun SettingsGroup(content: @Composable ColumnScope.() -> Unit) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 14.dp)
            .padding(bottom = 16.dp)
            .clip(RoundedCornerShape(16.dp))
            .background(CreamCard),
        content = content
    )
}

@Composable
fun SettingsRow(
    icon: ImageVector,
    iconBg: Color,
    title: String,
    subtitle: String? = null,
    titleColor: Color = TextPrimary,
    trailingContent: (@Composable () -> Unit)? = null,
    onClick: (() -> Unit)? = null
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .then(if (onClick != null) Modifier.clickable { onClick() } else Modifier)
            .padding(horizontal = 16.dp, vertical = 12.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Box(
            modifier = Modifier
                .size(34.dp)
                .clip(RoundedCornerShape(9.dp))
                .background(iconBg),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                icon, contentDescription = null,
                tint = if (iconBg == ErrorRedFill) ErrorRedDark else DarkSurface,
                modifier = Modifier.size(18.dp)
            )
        }

        Column(modifier = Modifier.weight(1f)) {
            Text(title, fontSize = 13.sp, fontWeight = FontWeight.Medium, color = titleColor)
            subtitle?.let {
                Text(
                    it, fontSize = 11.sp, color = TextSecondary,
                    modifier = Modifier.padding(top = 1.dp)
                )
            }
        }

        if (trailingContent != null) {
            trailingContent()
        } else if (onClick != null) {
            Icon(
                Icons.AutoMirrored.Default.KeyboardArrowRight,
                contentDescription = null,
                tint = TextTertiary,
                modifier = Modifier.size(18.dp)
            )
        }
    }
}

@Composable
fun SettingsDivider() {
    HorizontalDivider(
        modifier = Modifier.padding(horizontal = 16.dp),
        thickness = 0.5.dp,
        color = CreamBorder
    )
}

@Composable
fun SettingsValue(text: String) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(4.dp)
    ) {
        Text(text, fontSize = 12.sp, color = TextSecondary)
        Icon(
            Icons.AutoMirrored.Default.KeyboardArrowRight,
            contentDescription = null, tint = TextTertiary,
            modifier = Modifier.size(16.dp)
        )
    }
}

@Composable
fun BrainrotSwitch(checked: Boolean, onCheckedChange: (Boolean) -> Unit) {
    Switch(
        checked = checked,
        onCheckedChange = onCheckedChange,
        colors = SwitchDefaults.colors(
            checkedTrackColor = Amber,
            checkedThumbColor = Color.White,
            uncheckedTrackColor = CreamBorder,
            uncheckedThumbColor = Color.White
        ),
        modifier = Modifier.scale(0.8f)
    )
}

@Composable
fun ProBadge() {
    Surface(shape = RoundedCornerShape(6.dp), color = Amber) {
        Text(
            "Pro",
            modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp),
            fontSize = 10.sp,
            fontWeight = FontWeight.Medium,
            color = AmberDark
        )
    }
}
