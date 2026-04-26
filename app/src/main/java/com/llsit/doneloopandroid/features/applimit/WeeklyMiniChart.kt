package com.llsit.doneloopandroid.features.applimit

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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.llsit.doneloopandroid.features.dashboard.DayUsage
import com.llsit.doneloopandroid.ui.theme.Amber
import com.llsit.doneloopandroid.ui.theme.AmberMid
import com.llsit.doneloopandroid.ui.theme.CreamBorder
import com.llsit.doneloopandroid.ui.theme.ErrorRed
import com.llsit.doneloopandroid.ui.theme.TextSecondary

@Composable
fun WeeklyMiniChart(
    data: List<DayUsage>,
    limitMs: Long,
    modifier: Modifier = Modifier,
) {
    val maxMs = data.maxOfOrNull { it.totalMs }
        ?.coerceAtLeast(limitMs) ?: limitMs

    Column(modifier = modifier.fillMaxWidth()) {
        Text(
            "THIS WEEK",
            fontSize = 11.sp,
            color = TextSecondary,
            letterSpacing = 0.06.sp,
            modifier = Modifier.padding(bottom = 8.dp)
        )
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .height(56.dp),
            verticalAlignment = Alignment.Bottom,
            horizontalArrangement = Arrangement.spacedBy(4.dp),
        ) {
            data.forEach { day ->
                val fraction = if (maxMs > 0)
                    (day.totalMs.toFloat() / maxMs) else 0f
                val isOver = day.totalMs > limitMs

                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    modifier = Modifier.weight(1f),
                ) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .fillMaxHeight(fraction.coerceIn(0.05f, 1f))
                            .clip(RoundedCornerShape(topStart = 3.dp, topEnd = 3.dp))
                            .background(
                                when {
                                    day.isToday -> Amber
                                    isOver -> ErrorRed
                                    else -> CreamBorder
                                },
                            ),
                    )
                    Spacer(Modifier.height(3.dp))
                    Text(
                        day.label.take(1),
                        fontSize = 9.sp,
                        color = if (day.isToday) AmberMid else TextSecondary,
                    )
                }
            }
        }
    }
}