package com.llsit.doneloopandroid.features.insights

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
import com.llsit.doneloopandroid.domain.model.WeeklyInsights
import com.llsit.doneloopandroid.ui.theme.CreamCard
import com.llsit.doneloopandroid.ui.theme.ErrorRedDark
import com.llsit.doneloopandroid.ui.theme.SuccessGreen
import com.llsit.doneloopandroid.ui.theme.TextPrimary
import com.llsit.doneloopandroid.ui.theme.TextSecondary

@Composable
fun InsightsStatsGrid(insights: WeeklyInsights) {
    val pickupDelta = insights.avgPickupsPerDay - insights.prevAvgPickupsPerDay

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 14.dp)
            .padding(bottom = 16.dp),
        horizontalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        Column(
            modifier = Modifier.weight(1f),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            InsightStatCard(
                label = "Days under goal",
                value = "${insights.daysUnderGoal} / ${insights.totalDays}",
                sub = if (insights.daysUnderGoal >= insights.totalDays * 0.7f)
                    "Good week" else "Needs work",
                subColor = if (insights.daysUnderGoal >= insights.totalDays * 0.7f)
                    SuccessGreen else ErrorRedDark
            )
            InsightStatCard(
                label = "Focus sessions",
                value = "${insights.focusSessionCount}",
                sub = insights.totalFocusMs.toHoursMinutes() + " total"
            )
        }
        Column(
            modifier = Modifier.weight(1f),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            InsightStatCard(
                label = "Avg pickups/day",
                value = "${insights.avgPickupsPerDay}",
                sub = if (pickupDelta > 0) "Up from ${insights.prevAvgPickupsPerDay}"
                else if (pickupDelta < 0) "Down from ${insights.prevAvgPickupsPerDay}"
                else "Same as before",
                subColor = if (pickupDelta > 0) ErrorRedDark else SuccessGreen
            )
            InsightStatCard(
                label = "Limits hit",
                value = "${insights.limitsHitCount}",
                sub = "${insights.limitsHitAppCount} apps",
                subColor = if (insights.limitsHitCount > 3) ErrorRedDark else TextSecondary
            )
        }
    }
}

@Composable
fun InsightStatCard(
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
            .padding(12.dp)
    ) {
        Text(label, fontSize = 11.sp, color = TextSecondary)
        Spacer(Modifier.height(4.dp))
        Text(value, fontSize = 20.sp, fontWeight = FontWeight.Medium, color = TextPrimary)
        Text(sub, fontSize = 11.sp, color = subColor, modifier = Modifier.padding(top = 2.dp))
    }
}