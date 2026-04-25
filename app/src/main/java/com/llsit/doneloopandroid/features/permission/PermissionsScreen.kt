package com.llsit.doneloopandroid.features.permission

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.llsit.doneloopandroid.domain.model.PermissionType
import com.llsit.doneloopandroid.ui.theme.Cream
import com.llsit.doneloopandroid.ui.theme.CreamBorder
import com.llsit.doneloopandroid.ui.theme.CreamCard
import com.llsit.doneloopandroid.ui.theme.DarkSurface
import com.llsit.doneloopandroid.ui.theme.TextPrimary
import com.llsit.doneloopandroid.ui.theme.TextSecondary
import com.llsit.doneloopandroid.ui.theme.TextTertiary
import kotlinx.coroutines.delay
import org.koin.androidx.compose.koinViewModel

@Composable
fun PermissionsScreen(
    onComplete: () -> Unit,
    onBack: () -> Unit,
    viewModel: PermissionsViewModel = koinViewModel()
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val context = LocalContext.current
    val permState = uiState.permissionsState

    // Recheck every time screen resumes from settings
    val lifecycleOwner = LocalLifecycleOwner.current
    DisposableEffect(lifecycleOwner) {
        val observer = LifecycleEventObserver { _, event ->
            if (event == Lifecycle.Event.ON_RESUME) {
                viewModel.checkPermissions()
            }
        }
        lifecycleOwner.lifecycle.addObserver(observer)
        onDispose { lifecycleOwner.lifecycle.removeObserver(observer) }
    }

    // Auto-advance when all permissions granted
    LaunchedEffect(permState.allGranted) {
        if (permState.allGranted) {
            delay(600L) // brief pause so user sees the final granted state
            onComplete()
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Cream)
            .verticalScroll(rememberScrollState())
    ) {
        // Back button
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 18.dp, vertical = 14.dp)
        ) {
            IconButton(
                onClick = onBack,
                modifier = Modifier
                    .size(32.dp)
                    .clip(RoundedCornerShape(8.dp))
                    .background(CreamCard)
            ) {
                Icon(
                    Icons.AutoMirrored.Default.ArrowBack,
                    contentDescription = "Back",
                    tint = TextPrimary,
                    modifier = Modifier.size(16.dp)
                )
            }
        }

        // Progress bar
        PermissionsProgressBar(
            completed = permState.completedCount,
            total = permState.totalCount,
            modifier = Modifier.padding(horizontal = 18.dp, vertical = 4.dp)
        )

        Spacer(Modifier.height(20.dp))

        // Step content switches based on current step
        when (permState.currentStep) {
            PermissionType.USAGE_ACCESS -> {
                UsageAccessStep(
                    status = permState.usageAccess,
                    onGrant = {
                        context.startActivity(viewModel.getUsageAccessIntent())
                    }
                )
            }

            PermissionType.ACCESSIBILITY_SERVICE -> {
                AccessibilityStep(
                    usageStatus = permState.usageAccess,
                    accessibilityStatus = permState.accessibilityService,
                    onGrant = {
                        context.startActivity(viewModel.getAccessibilityIntent())
                    }
                )
            }

            null -> {
                // All granted — show completion state
                AllGrantedState()
            }
        }

        Spacer(Modifier.height(24.dp))

        // Privacy box
        PermissionPrivacyBox(
            modifier = Modifier.padding(horizontal = 18.dp)
        )

        Spacer(Modifier.height(20.dp))

        // Continue / Skip
        Column(modifier = Modifier.padding(horizontal = 18.dp)) {
            Button(
                onClick = onComplete,
                enabled = permState.allGranted,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(52.dp),
                shape = RoundedCornerShape(14.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = DarkSurface,
                    contentColor = Cream,
                    disabledContainerColor = CreamBorder,
                    disabledContentColor = TextTertiary
                )
            ) {
                Text(
                    text = if (permState.allGranted) "Continue" else "Grant permissions to continue",
                    fontSize = 15.sp,
                    fontWeight = FontWeight.Medium
                )
            }

            Spacer(Modifier.height(8.dp))

            TextButton(
                onClick = onComplete,
                modifier = Modifier.fillMaxWidth()
            ) {
                Text("Skip for now", fontSize = 13.sp, color = TextSecondary)
            }
        }

        Spacer(Modifier.height(32.dp))
    }
}