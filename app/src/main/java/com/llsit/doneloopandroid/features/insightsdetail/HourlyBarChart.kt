package com.llsit.doneloopandroid.features.insightsdetail

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.llsit.doneloopandroid.domain.model.HourlyUsage
import com.llsit.doneloopandroid.ui.theme.Amber
import com.llsit.doneloopandroid.ui.theme.CreamCard
import com.llsit.doneloopandroid.ui.theme.CreamDeep
import com.llsit.doneloopandroid.ui.theme.TextSecondary

@Composable
fun HourlyBarChart(
    data: List<HourlyUsage>,
    modifier: Modifier = Modifier
) {
    val maxMs = data.maxOfOrNull { it.totalMs }?.coerceAtLeast(1L) ?: 1L

    Column(modifier = modifier.fillMaxWidth()) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .height(72.dp),
            verticalAlignment = Alignment.Bottom,
            horizontalArrangement = Arrangement.spacedBy(2.dp)
        ) {
            data.forEach { hourUsage ->
                val fraction = hourUsage.totalMs.toFloat() / maxMs

                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    modifier = Modifier.weight(1f)
                ) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .fillMaxHeight(fraction.coerceIn(0.04f, 1f))
                            .clip(RoundedCornerShape(topStart = 2.dp, topEnd = 2.dp))
                            .background(
                                when {
                                    hourUsage.isPeak -> Amber
                                    hourUsage.isNight -> CreamDeep
                                    else -> CreamCard
                                }
                            )
                    )
                    Spacer(Modifier.height(2.dp))
                    Text(
                        text = when (hourUsage.hour) {
                            0 -> "12a"
                            6 -> "6a"
                            9 -> "9a"
                            12 -> "12p"
                            15 -> "3p"
                            18 -> "6p"
                            21 -> "9p"
                            23 -> "11p"
                            else -> ""
                        },
                        fontSize = 8.sp,
                        color = TextSecondary
                    )
                }
            }
        }

        Spacer(Modifier.height(6.dp))

        // Legend
        Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            HourlyLegendItem(color = Amber, label = "Peak hours")
            HourlyLegendItem(color = CreamDeep, label = "Night")
            HourlyLegendItem(color = CreamCard, label = "Regular")
        }
    }
}

@Composable
fun HourlyLegendItem(color: Color, label: String) {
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