package com.llsit.doneloopandroid.features.permission

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.BarChart
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.llsit.doneloopandroid.domain.model.PermissionStatus
import com.llsit.doneloopandroid.ui.theme.TextPrimary
import com.llsit.doneloopandroid.ui.theme.TextSecondary

@Composable
fun UsageAccessStep(
    status: PermissionStatus,
    onGrant: () -> Unit
) {
    Column(modifier = Modifier.padding(horizontal = 18.dp)) {

        Text(
            "Usage access",
            fontSize = 22.sp,
            fontWeight = FontWeight.Medium,
            color = TextPrimary
        )
        Spacer(Modifier.height(6.dp))
        Text(
            "Lets Brainrot see how much time you spend in each app — like the built-in Screen Time.",
            fontSize = 14.sp,
            color = TextSecondary,
            lineHeight = 21.sp
        )

        Spacer(Modifier.height(20.dp))

        when (status) {
            PermissionStatus.GRANTED -> {
                PermissionGrantedCard(
                    icon = Icons.Outlined.BarChart,
                    title = "Usage access",
                    label = "Granted"
                )
            }

            else -> {
                PermissionStepCard(
                    icon = Icons.Outlined.BarChart,
                    iconBg = Color(0xFFFFF3E0),
                    title = "Usage access",
                    subtitle = "android.permission.PACKAGE_USAGE_STATS",
                    status = status,
                    steps = listOf(
                        "Tap \"Grant permission\" below",
                        "Find Brainrot in the list",
                        "Toggle \"Permit usage access\" on",
                        "Return to this app"
                    ),
                    buttonLabel = "Grant permission",
                    onGrant = onGrant
                )
            }
        }
    }
}