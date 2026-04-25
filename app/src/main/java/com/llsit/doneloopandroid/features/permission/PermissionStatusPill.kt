package com.llsit.doneloopandroid.features.permission

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.llsit.doneloopandroid.domain.model.PermissionStatus
import com.llsit.doneloopandroid.ui.theme.Amber
import com.llsit.doneloopandroid.ui.theme.AmberXLight
import com.llsit.doneloopandroid.ui.theme.ErrorRed
import com.llsit.doneloopandroid.ui.theme.ErrorRedFill
import com.llsit.doneloopandroid.ui.theme.ErrorRedText
import com.llsit.doneloopandroid.ui.theme.SuccessGreen
import com.llsit.doneloopandroid.ui.theme.SuccessGreenFill
import com.llsit.doneloopandroid.ui.theme.WarnOrangeText

@Composable
fun PermissionStatusPill(status: PermissionStatus) {
    val (bg, textColor, dotColor, label) = when (status) {
        PermissionStatus.GRANTED -> Quadruple(
            SuccessGreenFill, SuccessGreen, SuccessGreen, "Granted"
        )

        PermissionStatus.PENDING -> Quadruple(
            AmberXLight, WarnOrangeText, Amber, "Waiting for permission"
        )

        PermissionStatus.DENIED -> Quadruple(
            ErrorRedFill, ErrorRedText, ErrorRed, "Permission denied"
        )
    }

    Surface(shape = RoundedCornerShape(20.dp), color = bg) {
        Row(
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(7.dp)
                    .clip(CircleShape)
                    .background(dotColor)
            )
            Text(label, fontSize = 11.sp, fontWeight = FontWeight.Medium, color = textColor)
        }
    }
}

// Simple data class to hold 4 values cleanly
data class Quadruple<A, B, C, D>(val first: A, val second: B, val third: C, val fourth: D)