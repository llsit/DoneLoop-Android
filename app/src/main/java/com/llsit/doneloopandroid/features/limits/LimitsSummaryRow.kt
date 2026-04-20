package com.llsit.doneloopandroid.features.limits

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.llsit.doneloopandroid.features.dashboard.StatCard

@Composable
fun LimitsSummaryRow(totalSet: Int, hitToday: Int) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 12.dp),
        horizontalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        StatCard(
            modifier = Modifier.weight(1f),
            label = "Limits set",
            value = "$totalSet apps",
            changeLabel = "",
            isPositive = true
        )
        StatCard(
            modifier = Modifier.weight(1f),
            label = "Limits hit today",
            value = "$hitToday app${if (hitToday != 1) "s" else ""}",
            changeLabel = "",
            isPositive = hitToday == 0
        )
    }
}