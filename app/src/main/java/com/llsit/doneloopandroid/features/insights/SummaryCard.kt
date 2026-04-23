package com.llsit.doneloopandroid.features.insights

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
import com.llsit.doneloopandroid.domain.model.WeeklyInsights
import com.llsit.doneloopandroid.ui.theme.Cream
import com.llsit.doneloopandroid.ui.theme.DarkSurface
import com.llsit.doneloopandroid.ui.theme.ErrorRedFill
import com.llsit.doneloopandroid.ui.theme.ErrorRedText
import com.llsit.doneloopandroid.ui.theme.SuccessGreen
import com.llsit.doneloopandroid.ui.theme.SuccessGreenFill
import com.llsit.doneloopandroid.ui.theme.TextSecondary

@Composable
fun SummaryCard(insights: WeeklyInsights) {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 14.dp)
            .padding(bottom = 16.dp)
            .clip(RoundedCornerShape(16.dp))
            .background(DarkSurface)
            .padding(16.dp)
    ) {
        Column {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.Top
            ) {
                Column {
                    Text("Weekly average", fontSize = 11.sp, color = TextSecondary)
                    Text(
                        insights.averageDailyMs.toHoursMinutes(),
                        fontSize = 32.sp,
                        fontWeight = FontWeight.Medium,
                        color = Cream
                    )
                    Text("per day this period", fontSize = 12.sp, color = TextSecondary)
                }

                // Delta badge
                val isPositiveDelta = insights.deltaPercent <= 0
                Surface(
                    shape = RoundedCornerShape(8.dp),
                    color = if (isPositiveDelta) SuccessGreenFill else ErrorRedFill
                ) {
                    Text(
                        text = if (insights.deltaPercent > 0) "+${insights.deltaPercent}%"
                        else "${insights.deltaPercent}%",
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp),
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Medium,
                        color = if (isPositiveDelta) SuccessGreen else ErrorRedText
                    )
                }
            }

            HorizontalDivider(
                modifier = Modifier.padding(vertical = 12.dp),
                thickness = 0.5.dp,
                color = Color(0xFF3A3830)
            )

            Row(horizontalArrangement = Arrangement.spacedBy(24.dp)) {
                Column {
                    Text("Best day", fontSize = 11.sp, color = TextSecondary)
                    Text(
                        "${insights.bestDay.label} · ${insights.bestDay.totalMs.toHoursMinutes()}",
                        fontSize = 13.sp,
                        fontWeight = FontWeight.Medium,
                        color = Cream
                    )
                }
                Column {
                    Text("Worst day", fontSize = 11.sp, color = TextSecondary)
                    Text(
                        "${insights.worstDay.label} · ${insights.worstDay.totalMs.toHoursMinutes()}",
                        fontSize = 13.sp,
                        fontWeight = FontWeight.Medium,
                        color = Cream
                    )
                }
            }
        }
    }
}