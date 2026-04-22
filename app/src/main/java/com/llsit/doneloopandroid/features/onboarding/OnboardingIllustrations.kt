package com.llsit.doneloopandroid.features.onboarding

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.unit.dp
import com.llsit.doneloopandroid.ui.theme.Amber
import com.llsit.doneloopandroid.ui.theme.Cream
import com.llsit.doneloopandroid.ui.theme.CreamBorder
import com.llsit.doneloopandroid.ui.theme.CreamCard
import com.llsit.doneloopandroid.ui.theme.CreamDeep
import com.llsit.doneloopandroid.ui.theme.DarkSurface
import com.llsit.doneloopandroid.ui.theme.TextSecondary

@Composable
fun IllustrationWelcome() {
    Box(
        modifier = Modifier
            .size(160.dp)
            .clip(RoundedCornerShape(24.dp))
            .background(CreamCard),
        contentAlignment = Alignment.Center
    ) {
        Canvas(modifier = Modifier.size(90.dp)) {
            // Phone body
            drawRoundRect(
                color = CreamBorder,
                size = Size(50.dp.toPx(), 60.dp.toPx()),
                topLeft = Offset(20.dp.toPx(), 15.dp.toPx()),
                cornerRadius = CornerRadius(8.dp.toPx())
            )
            // Header bar
            drawRoundRect(
                color = Amber,
                size = Size(38.dp.toPx(), 8.dp.toPx()),
                topLeft = Offset(26.dp.toPx(), 22.dp.toPx()),
                cornerRadius = CornerRadius(3.dp.toPx())
            )
            // Lines
            listOf(34f, 42f, 50f).forEachIndexed { i, y ->
                drawRoundRect(
                    color = CreamDeep,
                    size = Size(
                        if (i == 2) 22.dp.toPx() else if (i == 0) 28.dp.toPx() else 38.dp.toPx(),
                        4.dp.toPx()
                    ),
                    topLeft = Offset(26.dp.toPx(), y.dp.toPx()),
                    cornerRadius = CornerRadius(2.dp.toPx())
                )
            }
            // Plus button circle
            drawCircle(
                color = DarkSurface, radius = 14.dp.toPx(),
                center = Offset(62.dp.toPx(), 62.dp.toPx())
            )
            // Plus sign
            drawRoundRect(
                color = Amber,
                size = Size(10.dp.toPx(), 2.5.dp.toPx()),
                topLeft = Offset(57.dp.toPx(), 61.dp.toPx()),
                cornerRadius = CornerRadius(1.2.dp.toPx())
            )
            drawRoundRect(
                color = Amber,
                size = Size(2.5.dp.toPx(), 10.dp.toPx()),
                topLeft = Offset(61.dp.toPx(), 57.dp.toPx()),
                cornerRadius = CornerRadius(1.2.dp.toPx())
            )
        }
    }
}

@Composable
fun IllustrationTrack() {
    Box(
        modifier = Modifier
            .size(160.dp)
            .clip(RoundedCornerShape(24.dp))
            .background(CreamCard),
        contentAlignment = Alignment.Center
    ) {
        Canvas(modifier = Modifier.size(90.dp)) {
            val cx = 45.dp.toPx();
            val cy = 42.dp.toPx();
            val r = 26.dp.toPx()
            val stroke = 5.dp.toPx()
            // Ring track
            drawCircle(
                color = CreamBorder, radius = r, center = Offset(cx, cy),
                style = Stroke(stroke)
            )
            // Ring fill
            drawArc(
                color = Amber, startAngle = -90f, sweepAngle = 230f,
                useCenter = false,
                style = Stroke(stroke, cap = StrokeCap.Round),
                topLeft = Offset(cx - r, cy - r), size = Size(r * 2, r * 2)
            )
            // Inner circle
            drawCircle(color = Cream, radius = 16.dp.toPx(), center = Offset(cx, cy))
            // Bars below
            val barData = listOf(Pair(18f, 10f), Pair(36f, 16f), Pair(54f, 13f))
            barData.forEach { (x, h) ->
                drawRoundRect(
                    color = if (x == 18f) Amber else CreamBorder,
                    size = Size(14.dp.toPx(), h.dp.toPx()),
                    topLeft = Offset(x.dp.toPx(), (82 - h).dp.toPx()),
                    cornerRadius = CornerRadius(3.dp.toPx())
                )
            }
        }
    }
}

@Composable
fun IllustrationLimits() {
    Box(
        modifier = Modifier
            .size(160.dp)
            .clip(RoundedCornerShape(24.dp))
            .background(CreamCard),
        contentAlignment = Alignment.Center
    ) {
        Canvas(modifier = Modifier.size(90.dp)) {
            // Card
            drawRoundRect(
                color = CreamCard,
                size = Size(60.dp.toPx(), 36.dp.toPx()),
                topLeft = Offset(15.dp.toPx(), 28.dp.toPx()),
                cornerRadius = androidx.compose.ui.geometry.CornerRadius(8.dp.toPx())
            )
            // Card header
            drawRoundRect(
                color = CreamBorder,
                size = Size(60.dp.toPx(), 14.dp.toPx()),
                topLeft = Offset(15.dp.toPx(), 28.dp.toPx()),
                cornerRadius = androidx.compose.ui.geometry.CornerRadius(8.dp.toPx())
            )
            // App name line
            drawRoundRect(
                color = TextSecondary,
                size = Size(20.dp.toPx(), 4.dp.toPx()),
                topLeft = Offset(22.dp.toPx(), 32.dp.toPx()),
                cornerRadius = androidx.compose.ui.geometry.CornerRadius(2.dp.toPx())
            )
            // Progress bar (amber)
            drawRoundRect(
                color = CreamBorder,
                size = Size(30.dp.toPx(), 3.dp.toPx()),
                topLeft = Offset(22.dp.toPx(), 46.dp.toPx()),
                cornerRadius = androidx.compose.ui.geometry.CornerRadius(1.5.dp.toPx())
            )
            drawRoundRect(
                color = Amber,
                size = Size(20.dp.toPx(), 3.dp.toPx()),
                topLeft = Offset(22.dp.toPx(), 46.dp.toPx()),
                cornerRadius = androidx.compose.ui.geometry.CornerRadius(1.5.dp.toPx())
            )
            // Toggle
            drawRoundRect(
                color = DarkSurface,
                size = Size(10.dp.toPx(), 14.dp.toPx()),
                topLeft = Offset(58.dp.toPx(), 44.dp.toPx()),
                cornerRadius = androidx.compose.ui.geometry.CornerRadius(5.dp.toPx())
            )
            drawCircle(
                color = Amber, radius = 2.5.dp.toPx(),
                center = Offset(63.dp.toPx(), 54.dp.toPx())
            )
        }
    }
}