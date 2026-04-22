package com.llsit.doneloopandroid.features.onboarding

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.outlined.BarChart
import androidx.compose.material.icons.outlined.Lock
import androidx.compose.material.icons.outlined.Security
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.llsit.doneloopandroid.ui.theme.Amber
import com.llsit.doneloopandroid.ui.theme.AmberDark
import com.llsit.doneloopandroid.ui.theme.AmberXLight
import com.llsit.doneloopandroid.ui.theme.Cream
import com.llsit.doneloopandroid.ui.theme.CreamBorder
import com.llsit.doneloopandroid.ui.theme.CreamCard
import com.llsit.doneloopandroid.ui.theme.DarkSurface
import com.llsit.doneloopandroid.ui.theme.TextPrimary
import com.llsit.doneloopandroid.ui.theme.TextSecondary
import com.llsit.doneloopandroid.ui.theme.WarnOrangeText

@Composable
fun PermissionsPageContent(
    currentIndex: Int,
    totalPages: Int,
    hasUsage: Boolean,
    hasAccessibility: Boolean,
    onGrantUsage: () -> Unit,
    onGrantAccessibility: () -> Unit,
    onContinue: () -> Unit
) {
    val bothGranted = hasUsage && hasAccessibility

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 24.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Spacer(Modifier.height(60.dp))

        Text(
            "Two quick permissions",
            fontSize = 24.sp,
            fontWeight = FontWeight.Medium,
            color = TextPrimary,
            textAlign = TextAlign.Center
        )

        Spacer(Modifier.height(6.dp))

        Text(
            "Required to track and block apps",
            fontSize = 13.sp,
            color = TextSecondary
        )

        Spacer(Modifier.height(28.dp))

        // Usage permission card
        PermissionCard(
            icon = {
                Box(
                    modifier = Modifier
                        .size(40.dp)
                        .clip(RoundedCornerShape(10.dp))
                        .background(Color(0xFFFFF3E0)),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        Icons.Outlined.BarChart, contentDescription = null,
                        tint = Amber, modifier = Modifier.size(22.dp)
                    )
                }
            },
            title = "Usage access",
            subtitle = "See how long each app is used",
            isGranted = hasUsage,
            onClick = if (!hasUsage) onGrantUsage else null
        )

        Spacer(Modifier.height(10.dp))

        // Accessibility permission card
        PermissionCard(
            icon = {
                Box(
                    modifier = Modifier
                        .size(40.dp)
                        .clip(RoundedCornerShape(10.dp))
                        .background(CreamCard),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        Icons.Outlined.Security, contentDescription = null,
                        tint = DarkSurface, modifier = Modifier.size(22.dp)
                    )
                }
            },
            title = "Accessibility service",
            subtitle = "Block apps when limits are hit",
            isGranted = hasAccessibility,
            onClick = if (!hasAccessibility) onGrantAccessibility else null
        )

        Spacer(Modifier.height(14.dp))

        // Privacy notice
        Surface(
            shape = RoundedCornerShape(10.dp),
            color = AmberXLight
        ) {
            Row(
                modifier = Modifier.padding(12.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Icon(
                    Icons.Outlined.Lock, contentDescription = null,
                    tint = WarnOrangeText,
                    modifier = Modifier
                        .size(16.dp)
                        .padding(top = 1.dp)
                )
                Text(
                    text = "No screen content is ever read or recorded. " +
                            "These permissions only monitor which app is in the foreground.",
                    fontSize = 11.sp,
                    color = WarnOrangeText,
                    lineHeight = 16.sp
                )
            }
        }

        Spacer(Modifier.weight(1f))

        PageDots(current = currentIndex, total = totalPages)

        Spacer(Modifier.height(16.dp))

        Button(
            onClick = onContinue,
            modifier = Modifier
                .fillMaxWidth()
                .height(52.dp),
            shape = RoundedCornerShape(14.dp),
            colors = ButtonDefaults.buttonColors(
                containerColor = if (bothGranted) DarkSurface else Amber,
                contentColor = if (bothGranted) Cream else AmberDark
            )
        ) {
            Text(
                text = if (bothGranted) "All set — let's go!" else "Continue anyway",
                fontSize = 15.sp,
                fontWeight = FontWeight.Medium
            )
        }

        Spacer(Modifier.height(8.dp))

        if (!bothGranted) {
            TextButton(
                onClick = onContinue,
                modifier = Modifier.fillMaxWidth()
            ) {
                Text("Skip for now", fontSize = 13.sp, color = TextSecondary)
            }
        }

        Spacer(Modifier.height(24.dp))
    }
}

@Composable
fun PermissionCard(
    icon: @Composable () -> Unit,
    title: String,
    subtitle: String,
    isGranted: Boolean,
    onClick: (() -> Unit)?
) {
    Surface(
        shape = RoundedCornerShape(14.dp),
        color = CreamCard,
        modifier = Modifier
            .fillMaxWidth()
            .then(if (onClick != null) Modifier.clickable { onClick() } else Modifier)
    ) {
        Row(
            modifier = Modifier.padding(14.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            icon()

            Column(modifier = Modifier.weight(1f)) {
                Text(title, fontSize = 13.sp, fontWeight = FontWeight.Medium, color = TextPrimary)
                Text(
                    subtitle,
                    fontSize = 11.sp,
                    color = TextSecondary,
                    modifier = Modifier.padding(top = 2.dp)
                )
            }

            // Check circle
            Box(
                modifier = Modifier
                    .size(24.dp)
                    .clip(CircleShape)
                    .background(if (isGranted) Amber else Color.Transparent)
                    .border(1.5.dp, if (isGranted) Amber else CreamBorder, CircleShape),
                contentAlignment = Alignment.Center
            ) {
                if (isGranted) {
                    Icon(
                        Icons.Default.Check,
                        contentDescription = "Granted",
                        tint = AmberDark,
                        modifier = Modifier.size(14.dp)
                    )
                }
            }
        }
    }
}