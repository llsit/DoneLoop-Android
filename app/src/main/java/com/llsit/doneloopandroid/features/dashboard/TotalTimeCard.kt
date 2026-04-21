package com.llsit.doneloopandroid.features.dashboard

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.llsit.doneloopandroid.core.toHoursMinutes

@Composable
fun TotalTimeCard(totalMs: Long, goalMs: Long) {
    val progress = (totalMs.toFloat() / goalMs).coerceIn(0f, 1f)
    val isOverGoal = totalMs > goalMs
    val remainingMs = (goalMs - totalMs).coerceAtLeast(0L)

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .padding(16.dp)
            .clip(RoundedCornerShape(16.dp))
            .background(MaterialTheme.colorScheme.primary)
            .padding(20.dp)
    ) {
        Canvas(modifier = Modifier.matchParentSize()) {
            drawCircle(
                color = Color.White.copy(alpha = 0.1f),
                radius = 80.dp.toPx(),
                center = Offset(size.width + 10.dp.toPx(), -10.dp.toPx())
            )
            drawCircle(
                color = Color.White.copy(alpha = 0.07f),
                radius = 50.dp.toPx(),
                center = Offset(size.width - 20.dp.toPx(), 70.dp.toPx())
            )
        }

        Column {
            Text("Today so far", color = Color.White.copy(0.75f), fontSize = 12.sp)
            Spacer(Modifier.height(4.dp))
            Text(
                text = totalMs.toHoursMinutes(),
                color = Color.White,
                fontSize = 36.sp,
                fontWeight = FontWeight.Medium
            )
            Spacer(Modifier.height(12.dp))
            LinearProgressIndicator(
                progress = { progress },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(4.dp)
                    .clip(RoundedCornerShape(4.dp)),
                color = if (isOverGoal) Color(0xFFE24B4A) else Color.White.copy(0.9f),
                trackColor = Color.White.copy(0.25f)
            )
            Spacer(Modifier.height(6.dp))
            Text(
                text = if (isOverGoal) "Daily goal exceeded"
                else "${remainingMs.toHoursMinutes()} remaining · goal ${goalMs.toHoursMinutes()}",
                color = Color.White.copy(0.7f),
                fontSize = 12.sp
            )
        }
    }
}