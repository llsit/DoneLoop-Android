package com.llsit.doneloopandroid.features.applimit

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.size
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.llsit.doneloopandroid.core.toHoursMinutes
import com.llsit.doneloopandroid.domain.model.AppLimitDetail
import com.llsit.doneloopandroid.ui.theme.Amber
import com.llsit.doneloopandroid.ui.theme.CreamCard
import com.llsit.doneloopandroid.ui.theme.ErrorRed
import com.llsit.doneloopandroid.ui.theme.ErrorRedDark
import com.llsit.doneloopandroid.ui.theme.TextPrimary
import com.llsit.doneloopandroid.ui.theme.TextSecondary

@Composable
fun UsageRingCard(detail: AppLimitDetail) {
    Column(
        modifier = Modifier.fillMaxWidth(),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Box(
            modifier = Modifier.size(120.dp),
            contentAlignment = Alignment.Center
        ) {
            val animatedProgress by animateFloatAsState(
                targetValue = detail.progress,
                animationSpec = tween(800),
                label = "usage_ring"
            )

            Canvas(modifier = Modifier.fillMaxSize()) {
                val stroke = 9.dp.toPx()
                val inset = stroke / 2
                val arcSize = Size(size.width - stroke, size.height - stroke)
                val topLeft = Offset(inset, inset)

                // Track
                drawArc(
                    color = CreamCard,
                    startAngle = -90f, sweepAngle = 360f,
                    useCenter = false,
                    style = Stroke(stroke, cap = StrokeCap.Round),
                    topLeft = topLeft, size = arcSize
                )
                // Fill
                drawArc(
                    color = if (detail.isOverLimit) ErrorRed else Amber,
                    startAngle = -90f,
                    sweepAngle = (animatedProgress * 360f).coerceAtMost(360f),
                    useCenter = false,
                    style = Stroke(stroke, cap = StrokeCap.Round),
                    topLeft = topLeft,
                    size = arcSize,
                )
            }

            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Text(
                    detail.todayUsedMs.toHoursMinutes(),
                    fontSize = 18.sp,
                    fontWeight = FontWeight.Medium,
                    color = TextPrimary
                )
                Text("used today", fontSize = 10.sp, color = TextSecondary)
            }
        }

        Spacer(Modifier.height(8.dp))

        Text(
            text = if (detail.isOverLimit)
                "${detail.overageMs.toHoursMinutes()} over your ${detail.dailyLimitMs.toHoursMinutes()} limit"
            else
                "${detail.remainingMs.toHoursMinutes()} left of ${detail.dailyLimitMs.toHoursMinutes()} limit",
            fontSize = 12.sp,
            color = if (detail.isOverLimit) ErrorRedDark else TextSecondary
        )
        Spacer(Modifier.height(12.dp))
    }
}