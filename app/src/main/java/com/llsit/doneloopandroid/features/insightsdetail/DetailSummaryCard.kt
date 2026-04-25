package com.llsit.doneloopandroid.features.insightsdetail

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.llsit.doneloopandroid.core.toHoursMinutes
import com.llsit.doneloopandroid.domain.model.InsightsDetail
import com.llsit.doneloopandroid.ui.theme.Cream
import com.llsit.doneloopandroid.ui.theme.DarkSurface
import com.llsit.doneloopandroid.ui.theme.ErrorRedFill
import com.llsit.doneloopandroid.ui.theme.ErrorRedText
import com.llsit.doneloopandroid.ui.theme.SuccessGreen
import com.llsit.doneloopandroid.ui.theme.SuccessGreenFill
import com.llsit.doneloopandroid.ui.theme.TextSecondary

@Composable
fun DetailSummaryCard(detail: InsightsDetail) {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 14.dp)
            .padding(bottom = 14.dp)
            .clip(RoundedCornerShape(16.dp))
            .background(DarkSurface)
            .padding(14.dp)
    ) {
        Column {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.Top
            ) {
                Column {
                    Text("Total screen time", fontSize = 11.sp, color = TextSecondary)
                    Text(
                        detail.totalMs.toHoursMinutes(),
                        fontSize = 28.sp,
                        fontWeight = FontWeight.Medium,
                        color = Cream
                    )
                    Text(
                        "${detail.averageDailyMs.toHoursMinutes()} avg/day",
                        fontSize = 11.sp,
                        color = TextSecondary,
                        modifier = Modifier.padding(top = 3.dp)
                    )
                }
                val isImprovement = detail.deltaPercent <= 0
                Surface(
                    shape = RoundedCornerShape(8.dp),
                    color = if (isImprovement) SuccessGreenFill else ErrorRedFill
                ) {
                    Text(
                        text = if (detail.deltaPercent > 0) "+${detail.deltaPercent}%"
                        else "${detail.deltaPercent}%",
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp),
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Medium,
                        color = if (isImprovement) SuccessGreen else ErrorRedText
                    )
                }
            }

            HorizontalDivider(
                modifier = Modifier.padding(vertical = 12.dp),
                thickness = 0.5.dp,
                color = Color(0xFF3A3830)
            )

            Row(horizontalArrangement = Arrangement.spacedBy(16.dp)) {
                SummaryMiniStat(
                    value = "${detail.daysUnderGoal}/${detail.totalDays}",
                    label = "Under goal"
                )
                SummaryMiniStat(
                    value = "${detail.totalPickups}",
                    label = "Total pickups"
                )
                SummaryMiniStat(
                    value = "${detail.focusSessionCount}",
                    label = "Focus sessions"
                )
            }
        }
    }
}

@Composable
fun SummaryMiniStat(value: String, label: String) {
    Column {
        Text(value, fontSize = 13.sp, fontWeight = FontWeight.Medium, color = Cream)
        Text(
            label,
            fontSize = 10.sp,
            color = TextSecondary,
            modifier = Modifier.padding(top = 2.dp)
        )
    }
}