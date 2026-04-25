package com.llsit.doneloopandroid.features.insightsdetail

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.llsit.doneloopandroid.core.toHoursMinutes
import com.llsit.doneloopandroid.domain.model.InsightsDetail
import com.llsit.doneloopandroid.ui.theme.CreamCard
import com.llsit.doneloopandroid.ui.theme.ErrorRedDark
import com.llsit.doneloopandroid.ui.theme.TextPrimary
import com.llsit.doneloopandroid.ui.theme.TextSecondary

@Composable
fun HourlyStatsGrid(detail: InsightsDetail) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 14.dp)
            .padding(bottom = 14.dp),
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        Column(
            modifier = Modifier.weight(1f),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            HourlyStatCard(
                label = "Peak hour",
                value = formatHour(detail.peakHour),
                sub = "Avg ${
                    detail.hourlyDistribution.getOrNull(detail.peakHour)
                        ?.totalMs?.toHoursMinutes() ?: "—"
                }/night"
            )
            HourlyStatCard(
                label = "Morning use",
                value = "${detail.morningPercent}%",
                sub = "6am–12pm",
                subColor = TextSecondary
            )
        }
        Column(
            modifier = Modifier.weight(1f),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            HourlyStatCard(
                label = "Quietest",
                value = formatHour(detail.quietestHour),
                sub = "Almost no usage"
            )
            HourlyStatCard(
                label = "Evening use",
                value = "${detail.eveningPercent}%",
                sub = "6pm–midnight",
                subColor = if (detail.eveningPercent > 40) ErrorRedDark else TextSecondary
            )
        }
    }
}

@Composable
fun HourlyStatCard(
    label: String,
    value: String,
    sub: String,
    subColor: Color = TextSecondary
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(12.dp))
            .background(CreamCard)
            .padding(10.dp)
    ) {
        Text(label, fontSize = 10.sp, color = TextSecondary)
        Spacer(Modifier.height(3.dp))
        Text(value, fontSize = 16.sp, fontWeight = FontWeight.Medium, color = TextPrimary)
        Text(sub, fontSize = 10.sp, color = subColor, modifier = Modifier.padding(top = 2.dp))
    }
}

fun formatHour(hour: Int): String {
    return when {
        hour == 0 -> "12 am"
        hour < 12 -> "$hour am"
        hour == 12 -> "12 pm"
        else -> "${hour - 12} pm"
    }
}