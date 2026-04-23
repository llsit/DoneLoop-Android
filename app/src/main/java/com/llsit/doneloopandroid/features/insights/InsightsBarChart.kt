package com.llsit.doneloopandroid.features.insights

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.llsit.doneloopandroid.core.toHoursMinutes
import com.llsit.doneloopandroid.features.dashboard.DayUsage
import com.llsit.doneloopandroid.ui.theme.Amber
import com.llsit.doneloopandroid.ui.theme.CreamCard
import com.llsit.doneloopandroid.ui.theme.ErrorRed
import com.llsit.doneloopandroid.ui.theme.TextSecondary
import com.llsit.doneloopandroid.ui.theme.TextTertiary

@Composable
fun InsightsBarChart(data: List<DayUsage>, goalMs: Long) {
    val maxMs = data.maxOfOrNull { it.totalMs }?.coerceAtLeast(goalMs) ?: goalMs

    Column(modifier = Modifier.padding(horizontal = 14.dp, vertical = 4.dp)) {
        Text(
            "Goal: ${goalMs.toHoursMinutes()}",
            fontSize = 10.sp,
            color = TextTertiary,
            modifier = Modifier.fillMaxWidth(),
            textAlign = TextAlign.End
        )
        Spacer(Modifier.height(4.dp))
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .height(90.dp),
            verticalAlignment = Alignment.Bottom,
            horizontalArrangement = Arrangement.spacedBy(5.dp)
        ) {
            data.forEach { day ->
                val heightFraction = if (maxMs > 0)
                    (day.totalMs.toFloat() / maxMs) else 0f
                val isOver = day.totalMs > goalMs

                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    modifier = Modifier.weight(1f)
                ) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .fillMaxHeight(heightFraction.coerceIn(0.04f, 1f))
                            .clip(RoundedCornerShape(topStart = 4.dp, topEnd = 4.dp))
                            .background(
                                when {
                                    day.isToday -> Amber
                                    isOver -> ErrorRed
                                    else -> CreamCard
                                }
                            )
                    )
                    Spacer(Modifier.height(4.dp))
                    Text(day.label.take(1), fontSize = 9.sp, color = TextSecondary)
                }
            }
        }
        Spacer(Modifier.height(4.dp))
        // Legend
        Row(
            horizontalArrangement = Arrangement.spacedBy(12.dp),
            modifier = Modifier.padding(top = 4.dp)
        ) {
            LegendItem(color = Amber, label = "Today")
            LegendItem(color = ErrorRed, label = "Over goal")
            LegendItem(color = CreamCard, label = "Under goal")
        }
    }
}

@Composable
fun LegendItem(color: Color, label: String) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(4.dp)
    ) {
        Box(
            modifier = Modifier
                .size(8.dp)
                .clip(CircleShape)
                .background(color)
        )
        Text(label, fontSize = 10.sp, color = TextSecondary)
    }
}