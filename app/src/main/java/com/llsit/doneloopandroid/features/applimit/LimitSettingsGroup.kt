package com.llsit.doneloopandroid.features.applimit

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Lock
import androidx.compose.material.icons.outlined.Timer
import androidx.compose.material.icons.outlined.ToggleOn
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import com.llsit.doneloopandroid.core.toHoursMinutes
import com.llsit.doneloopandroid.domain.model.AppLimitDetail
import com.llsit.doneloopandroid.features.setting.BrainrotSwitch
import com.llsit.doneloopandroid.features.setting.SettingsDivider
import com.llsit.doneloopandroid.features.setting.SettingsRow
import com.llsit.doneloopandroid.features.setting.SettingsValue
import com.llsit.doneloopandroid.ui.theme.CreamCard

@Composable
fun LimitSettingsGroup(
    detail: AppLimitDetail,
    onEditLimit: () -> Unit,
    onToggleEnabled: (Boolean) -> Unit,
    onToggleFocusBlock: (Boolean) -> Unit,
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 14.dp)
            .padding(bottom = 14.dp)
            .clip(RoundedCornerShape(14.dp))
            .background(CreamCard)
    ) {
        // Time limit row
        SettingsRow(
            icon = Icons.Outlined.Timer,
            iconBg = Color(0xFFFFF3E0),
            title = "Time limit",
            subtitle = "Block after this much usage",
            trailingContent = {
                SettingsValue(detail.dailyLimitMs.toHoursMinutes())
            },
            onClick = onEditLimit,
        )
        SettingsDivider()

        // Block in focus
        SettingsRow(
            icon = Icons.Outlined.Lock,
            iconBg = CreamCard,
            title = "Block in focus mode",
            subtitle = "Always blocked during sessions",
            trailingContent = {
                BrainrotSwitch(
                    checked = detail.isBlockedInFocus,
                    onCheckedChange = onToggleFocusBlock,
                )
            },
        )
        SettingsDivider()

        // Limit enabled
        SettingsRow(
            icon = Icons.Outlined.ToggleOn,
            iconBg = CreamCard,
            title = "Limit enabled",
            subtitle = "Pause without deleting",
            trailingContent = {
                BrainrotSwitch(
                    checked = detail.isEnabled,
                    onCheckedChange = onToggleEnabled,
                )
            },
        )
    }
}