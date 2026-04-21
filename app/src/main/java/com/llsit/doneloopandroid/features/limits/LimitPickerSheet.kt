package com.llsit.doneloopandroid.features.limits

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.llsit.doneloopandroid.core.toHoursMinutes

@Composable
fun LimitPickerSheet(
    item: LimitedAppItem,
    onSave: (limitMs: Long, blockInFocus: Boolean) -> Unit,
    onRemove: () -> Unit,
    onDismiss: () -> Unit
) {
    var sliderMinutes by remember {
        mutableFloatStateOf(
            (item.limitMs / 60_000f).coerceIn(
                5f,
                240f
            )
        )
    }
    var blockInFocus by remember { mutableStateOf(item.isBlockedInFocus) }

    val presets = listOf(15, 30, 60, 90, 120)

    Column(
        modifier = Modifier
            .padding(horizontal = 20.dp)
            .padding(bottom = 32.dp)
    ) {
        Text(
            "Set limit for ${item.appName}",
            fontSize = 16.sp,
            fontWeight = FontWeight.Medium
        )
        Text(
            "Daily usage allowance",
            fontSize = 13.sp,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.padding(top = 4.dp, bottom = 20.dp)
        )

        // Big time display
        Text(
            text = (sliderMinutes.toLong() * 60_000).toHoursMinutes(),
            fontSize = 40.sp,
            fontWeight = FontWeight.Medium,
            color = MaterialTheme.colorScheme.primary,
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 8.dp),
            textAlign = TextAlign.Center
        )

        // Slider
        Slider(
            value = sliderMinutes,
            onValueChange = { sliderMinutes = it },
            valueRange = 5f..240f,
            steps = 46,  // 5-min increments
            colors = SliderDefaults.colors(
                thumbColor = MaterialTheme.colorScheme.primary,
                activeTrackColor = MaterialTheme.colorScheme.primary,
                inactiveTrackColor = Color(0xFFEEEDFE)
            )
        )

        // Presets
        Row(
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            modifier = Modifier.padding(vertical = 12.dp)
        ) {
            presets.forEach { preset ->
                val selected = sliderMinutes.toInt() == preset
                FilterChip(
                    selected = selected,
                    onClick = { sliderMinutes = preset.toFloat() },
                    label = {
                        Text(
                            if (preset < 60) "${preset}m" else "${preset / 60}h",
                            fontSize = 12.sp
                        )
                    },
                    colors = FilterChipDefaults.filterChipColors(
                        selectedContainerColor = Color(0xFFEEEDFE),
                        selectedLabelColor = Color(0xFF3C3489)
                    )
                )
            }
        }

        // Block in focus toggle
        HorizontalDivider(thickness = 0.5.dp)
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 14.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column {
                Text("Block in focus mode", fontSize = 13.sp, fontWeight = FontWeight.Medium)
                Text(
                    "Always blocked during focus sessions",
                    fontSize = 11.sp,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            Switch(
                checked = blockInFocus,
                onCheckedChange = { blockInFocus = it },
                colors = SwitchDefaults.colors(
                    checkedTrackColor = MaterialTheme.colorScheme.primary,
                    checkedThumbColor = Color.White
                )
            )
        }
        HorizontalDivider(thickness = 0.5.dp)
        Spacer(Modifier.height(16.dp))

        // Save
        Button(
            onClick = { onSave(sliderMinutes.toLong() * 60_000L, blockInFocus) },
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(8.dp),
            colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.primary)
        ) {
            Text("Save limit", fontSize = 14.sp)
        }

        // Remove
        TextButton(
            onClick = onRemove,
            modifier = Modifier.fillMaxWidth()
        ) {
            Text("Remove limit", color = Color(0xFFA32D2D), fontSize = 13.sp)
        }
    }
}