package com.llsit.doneloopandroid.features.block

import android.graphics.drawable.Drawable
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.google.accompanist.drawablepainter.rememberDrawablePainter
import com.llsit.doneloopandroid.core.service.BlockReason
import com.llsit.doneloopandroid.core.toHoursMinutes
import com.llsit.doneloopandroid.ui.theme.Amber
import com.llsit.doneloopandroid.ui.theme.AmberMid
import com.llsit.doneloopandroid.ui.theme.Cream
import com.llsit.doneloopandroid.ui.theme.CreamBorder
import com.llsit.doneloopandroid.ui.theme.CreamCard
import com.llsit.doneloopandroid.ui.theme.DarkSurface
import com.llsit.doneloopandroid.ui.theme.ErrorRed
import com.llsit.doneloopandroid.ui.theme.ErrorRedDark
import com.llsit.doneloopandroid.ui.theme.TextPrimary
import com.llsit.doneloopandroid.ui.theme.TextSecondary
import com.llsit.doneloopandroid.ui.theme.TextTertiary

@Composable
fun BlockScreen(
    appName: String,
    appIcon: Drawable?,
    reason: BlockReason,
    limitMs: Long,
    usedMs: Long,
    onGoHome: () -> Unit,
    onSnooze: (minutes: Int) -> Unit,
    onOpenSettings: () -> Unit
) {
    val overageMs = (usedMs - limitMs).coerceAtLeast(0L)

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Cream)
            .padding(horizontal = 32.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center,
    ) {
        // App icon
        Box(
            modifier = Modifier
                .size(80.dp)
                .clip(RoundedCornerShape(20.dp))
                .background(CreamCard),
            contentAlignment = Alignment.Center,
        ) {
            appIcon?.let {
                Image(
                    painter = rememberDrawablePainter(it),
                    contentDescription = appName,
                    modifier = Modifier.size(56.dp),
                )
            }
        }

        Spacer(Modifier.height(24.dp))

        // Headline
        Text(
            text = when (reason) {
                BlockReason.LIMIT_REACHED -> "Time's up"
                BlockReason.FOCUS_MODE -> "Focus mode on"
            },
            fontSize = 28.sp,
            fontWeight = FontWeight.Medium,
            color = TextPrimary,
            textAlign = TextAlign.Center,
        )

        Spacer(Modifier.height(8.dp))

        // Subtext
        Text(
            text = when (reason) {
                BlockReason.LIMIT_REACHED ->
                    "You've used $appName for ${usedMs.toHoursMinutes()} today.\nYour limit is ${limitMs.toHoursMinutes()}."

                BlockReason.FOCUS_MODE ->
                    "$appName is blocked\nduring your focus session."
            },
            fontSize = 15.sp,
            color = TextSecondary,
            textAlign = TextAlign.Center,
            lineHeight = 22.sp,
        )

        if ((reason == BlockReason.LIMIT_REACHED) && (overageMs > 0)) {
            Spacer(Modifier.height(8.dp))
            Text(
                text = "${overageMs.toHoursMinutes()} over limit",
                fontSize = 13.sp,
                color = ErrorRedDark,
            )
        }

        Spacer(Modifier.height(40.dp))

        // Progress ring
        if (reason == BlockReason.LIMIT_REACHED) {
            BlockProgressRing(usedMs = usedMs, limitMs = limitMs)
            Spacer(Modifier.height(40.dp))
        }

        // Primary CTA
        Button(
            onClick = onGoHome,
            modifier = Modifier
                .fillMaxWidth()
                .height(52.dp),
            shape = RoundedCornerShape(14.dp),
            colors = ButtonDefaults.buttonColors(
                containerColor = DarkSurface,
                contentColor = Cream,
            ),
        ) {
            Text("Take me back", fontSize = 15.sp, fontWeight = FontWeight.Medium)
        }

        Spacer(Modifier.height(12.dp))

        // Snooze options
        if (reason == BlockReason.LIMIT_REACHED) {
            Row(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                modifier = Modifier.fillMaxWidth(),
            ) {
                listOf(5, 15, 30).forEach { minutes ->
                    OutlinedButton(
                        onClick = { onSnooze(minutes) },
                        modifier = Modifier
                            .weight(1f)
                            .height(44.dp),
                        shape = RoundedCornerShape(12.dp),
                        border = BorderStroke(0.5.dp, CreamBorder),
                        colors = ButtonDefaults.outlinedButtonColors(
                            contentColor = TextSecondary,
                        ),
                    ) {
                        Text("${minutes}m", fontSize = 13.sp)
                    }
                }
            }
            Spacer(Modifier.height(4.dp))
            Text(
                "Snooze for...",
                fontSize = 11.sp,
                color = TextTertiary,
                modifier = Modifier.fillMaxWidth(),
                textAlign = TextAlign.Center,
            )
        }

        Spacer(Modifier.height(20.dp))

        // Edit limit link
        TextButton(onClick = onOpenSettings) {
            Text(
                "Edit limit",
                fontSize = 13.sp,
                color = AmberMid,
            )
        }
    }
}

@Composable
fun BlockProgressRing(usedMs: Long, limitMs: Long) {
    val progress = (usedMs.toFloat() / limitMs).coerceIn(0f, 2f)
    val sweep = (progress * 360f).coerceAtMost(360f)

    Box(contentAlignment = Alignment.Center) {
        Canvas(modifier = Modifier.size(100.dp)) {
            val stroke = 8.dp.toPx()
            val inset = stroke / 2

            // Track
            drawArc(
                color = CreamCard,
                startAngle = -90f,
                sweepAngle = 360f,
                useCenter = false,
                style = Stroke(stroke, cap = StrokeCap.Round),
                topLeft = Offset(inset, inset),
                size = Size(size.width - stroke, size.height - stroke),
            )
            // Fill
            drawArc(
                color = if (progress >= 1f) ErrorRed else Amber,
                startAngle = -90f,
                sweepAngle = sweep,
                useCenter = false,
                style = Stroke(stroke, cap = StrokeCap.Round),
                topLeft = Offset(inset, inset),
                size = Size(size.width - stroke, size.height - stroke),
            )
        }
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Text(
                usedMs.toHoursMinutes(),
                fontSize = 16.sp,
                fontWeight = FontWeight.Medium,
                color = TextPrimary,
            )
            Text("used", fontSize = 11.sp, color = TextSecondary)
        }
    }
}