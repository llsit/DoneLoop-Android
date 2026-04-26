package com.llsit.doneloopandroid.features.applimit

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Schedule
import androidx.compose.material.icons.outlined.Snooze
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.unit.dp
import com.llsit.doneloopandroid.domain.model.AppLimitDetail
import com.llsit.doneloopandroid.features.setting.BrainrotSwitch
import com.llsit.doneloopandroid.features.setting.SettingsDivider
import com.llsit.doneloopandroid.features.setting.SettingsRow
import com.llsit.doneloopandroid.features.setting.SettingsValue
import com.llsit.doneloopandroid.ui.theme.AmberXLight
import com.llsit.doneloopandroid.ui.theme.CreamCard

@Composable
fun SnoozeSettingsGroup(
    detail: AppLimitDetail,
    onToggleSnooze: (Boolean) -> Unit,
    onEditSnoozeDuration: () -> Unit,
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 14.dp)
            .padding(bottom = 14.dp)
            .clip(RoundedCornerShape(14.dp))
            .background(CreamCard)
    ) {
        SettingsRow(
            icon     = Icons.Outlined.Snooze,
            iconBg   = AmberXLight,
            title    = "Allow snooze",
            subtitle = "Override block temporarily",
            trailingContent = {
                BrainrotSwitch(
                    checked         = detail.allowSnooze,
                    onCheckedChange = onToggleSnooze,
                )
            },
        )
        SettingsDivider()
        SettingsRow(
            icon     = Icons.Outlined.Schedule,
            iconBg   = AmberXLight,
            title    = "Snooze duration",
            subtitle = "How long override lasts",
            trailingContent = {
                SettingsValue("${detail.snoozeDurationMinutes} min")
            },
            onClick  = onEditSnoozeDuration,
        )
    }
}