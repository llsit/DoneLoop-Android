package com.llsit.doneloopandroid.features.permission

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.BarChart
import androidx.compose.material.icons.outlined.Lock
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.llsit.doneloopandroid.domain.model.PermissionStatus
import com.llsit.doneloopandroid.ui.theme.CreamCard
import com.llsit.doneloopandroid.ui.theme.TextPrimary
import com.llsit.doneloopandroid.ui.theme.TextSecondary

@Composable
fun AccessibilityStep(
    usageStatus: PermissionStatus,
    accessibilityStatus: PermissionStatus,
    onGrant: () -> Unit
) {
    Column(modifier = Modifier.padding(horizontal = 18.dp)) {

        Text(
            "App blocking",
            fontSize = 22.sp,
            fontWeight = FontWeight.Medium,
            color = TextPrimary
        )
        Spacer(Modifier.height(6.dp))
        Text(
            "Lets Brainrot detect when a blocked app opens and show the block screen.",
            fontSize = 14.sp,
            color = TextSecondary,
            lineHeight = 21.sp
        )

        Spacer(Modifier.height(20.dp))

        // Show usage granted above as context
        PermissionGrantedCard(
            icon = Icons.Outlined.BarChart,
            title = "Usage access",
            label = "Granted"
        )

        Spacer(Modifier.height(10.dp))

        when (accessibilityStatus) {
            PermissionStatus.GRANTED -> {
                PermissionGrantedCard(
                    icon = Icons.Outlined.Lock,
                    title = "Accessibility service",
                    label = "Granted"
                )
            }

            else -> {
                PermissionStepCard(
                    icon = Icons.Outlined.Lock,
                    iconBg = CreamCard,
                    title = "Accessibility service",
                    subtitle = "Brainrot BlockerService",
                    status = accessibilityStatus,
                    steps = listOf(
                        "Tap \"Open settings\" below",
                        "Tap Installed apps or Downloaded apps",
                        "Find and tap Brainrot",
                        "Toggle the service on and confirm"
                    ),
                    buttonLabel = "Open accessibility settings",
                    onGrant = onGrant
                )
            }
        }
    }
}