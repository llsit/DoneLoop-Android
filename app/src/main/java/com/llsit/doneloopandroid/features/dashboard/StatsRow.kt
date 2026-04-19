package com.llsit.doneloopandroid.features.dashboard

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.llsit.doneloopandroid.core.toDeltaString
import com.llsit.doneloopandroid.core.toPercent

@Composable
fun StatsRow(deltaMs: Long, pickups: Int) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp),
        horizontalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        StatCard(
            modifier = Modifier.weight(1f),
            label = "vs yesterday",
            value = deltaMs.toDeltaString(),
            changeLabel = if (deltaMs <= 0) "Down ${(-deltaMs).toPercent()}" else "Up ${deltaMs.toPercent()}",
            isPositive = deltaMs <= 0
        )
        StatCard(
            modifier = Modifier.weight(1f),
            label = "pickups today",
            value = "$pickups",
            changeLabel = "times opened",
            isPositive = true
        )
    }
}

@Composable
fun StatCard(
    modifier: Modifier = Modifier,
    label: String,
    value: String,
    changeLabel: String,
    isPositive: Boolean
) {
    Column(
        modifier = modifier
            .clip(RoundedCornerShape(12.dp))
            .background(MaterialTheme.colorScheme.surfaceVariant)
            .padding(12.dp)
    ) {
        Text(label, fontSize = 11.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
        Spacer(Modifier.height(4.dp))
        Text(value, fontSize = 20.sp, fontWeight = FontWeight.Medium)
        Spacer(Modifier.height(2.dp))
        Text(
            changeLabel,
            fontSize = 11.sp,
            color = if (isPositive) Color(0xFF0F6E56) else Color(0xFFA32D2D)
        )
    }
}