package com.llsit.doneloopandroid.features.focusactive

import androidx.compose.animation.core.EaseInOut
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.llsit.doneloopandroid.features.focus.BlockedAppChip
import com.llsit.doneloopandroid.features.focus.FocusTimerRing
import com.llsit.doneloopandroid.ui.theme.Amber
import com.llsit.doneloopandroid.ui.theme.Cream
import com.llsit.doneloopandroid.ui.theme.CreamCard
import com.llsit.doneloopandroid.ui.theme.ErrorRedFill
import com.llsit.doneloopandroid.ui.theme.ErrorRedText
import com.llsit.doneloopandroid.ui.theme.TextPrimary
import com.llsit.doneloopandroid.ui.theme.TextSecondary
import org.koin.androidx.compose.koinViewModel
import org.koin.core.parameter.parametersOf

@Composable
fun FocusActiveScreen(
    durationMinutes: Int,
    sessionId: Int,
    onFinish: () -> Unit
) {
    val viewModel = koinViewModel<FocusActiveViewModel>(
        parameters = { parametersOf(sessionId, durationMinutes) }
    )
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()

    // Auto-navigate when session ends
    LaunchedEffect(uiState.isFinished) {
        if (uiState.isFinished) onFinish()
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Cream)
            .padding(horizontal = 20.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Spacer(Modifier.height(24.dp))

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text("In focus", fontSize = 22.sp, fontWeight = FontWeight.Medium, color = TextPrimary)
            Text("$durationMinutes min session", fontSize = 12.sp, color = TextSecondary)
        }

        Spacer(Modifier.height(16.dp))

        // Animated timer ring
        FocusTimerRing(
            totalMinutes = durationMinutes,
            progress = uiState.progress,
            remainingMs = uiState.remainingMs,
            isActive = true,
            modifier = Modifier.size(220.dp)
        )

        Spacer(Modifier.height(16.dp))

        // Status pill
        Surface(
            shape = RoundedCornerShape(20.dp),
            color = CreamCard
        ) {
            Row(
                modifier = Modifier.padding(horizontal = 16.dp, vertical = 6.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                PulsingDot()
                Text(
                    text = if (uiState.isPaused) "Paused" else "Session active",
                    fontSize = 13.sp,
                    fontWeight = FontWeight.Medium,
                    color = TextPrimary
                )
            }
        }

        Spacer(Modifier.height(24.dp))

        // Blocked apps
        Column(
            modifier = Modifier.fillMaxWidth(),
            horizontalAlignment = Alignment.Start
        ) {
            Text(
                "CURRENTLY BLOCKING",
                fontSize = 11.sp,
                color = TextSecondary,
                letterSpacing = 0.06.sp
            )
            Spacer(Modifier.height(8.dp))
            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                uiState.blockedApps.forEach { pkg ->
                    BlockedAppChip(packageName = pkg)
                }
            }
        }

        Spacer(Modifier.weight(1f))

        // Pause / End buttons
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Button(
                onClick = { viewModel.togglePause() },
                modifier = Modifier
                    .weight(1f)
                    .height(50.dp),
                shape = RoundedCornerShape(14.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = CreamCard,
                    contentColor = TextPrimary
                )
            ) {
                Text(if (uiState.isPaused) "Resume" else "Pause", fontSize = 14.sp)
            }

            Button(
                onClick = { viewModel.endSession() },
                modifier = Modifier
                    .weight(1f)
                    .height(50.dp),
                shape = RoundedCornerShape(14.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = ErrorRedFill,
                    contentColor = ErrorRedText
                )
            ) {
                Text("End session", fontSize = 14.sp)
            }
        }

        Spacer(Modifier.height(32.dp))
    }
}

@Composable
fun PulsingDot() {
    val infiniteTransition = rememberInfiniteTransition(label = "pulse")
    val alpha by infiniteTransition.animateFloat(
        initialValue = 1f, targetValue = 0.3f,
        animationSpec = infiniteRepeatable(
            animation = tween(800, easing = EaseInOut),
            repeatMode = RepeatMode.Reverse
        ),
        label = "dot_alpha"
    )
    Box(
        modifier = Modifier
            .size(8.dp)
            .clip(CircleShape)
            .background(Amber.copy(alpha = alpha))
    )
}