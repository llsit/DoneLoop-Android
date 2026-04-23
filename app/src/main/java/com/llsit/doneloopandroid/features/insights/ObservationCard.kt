package com.llsit.doneloopandroid.features.insights

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.TrendingDown
import androidx.compose.material.icons.outlined.Schedule
import androidx.compose.material.icons.outlined.Warning
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.llsit.doneloopandroid.domain.model.InsightObservation
import com.llsit.doneloopandroid.domain.model.ObservationType
import com.llsit.doneloopandroid.ui.theme.AmberXLight
import com.llsit.doneloopandroid.ui.theme.CreamCard
import com.llsit.doneloopandroid.ui.theme.SuccessGreen
import com.llsit.doneloopandroid.ui.theme.SuccessGreenFill
import com.llsit.doneloopandroid.ui.theme.TextPrimary
import com.llsit.doneloopandroid.ui.theme.TextSecondary
import com.llsit.doneloopandroid.ui.theme.WarnOrangeText

@Composable
fun ObservationCard(observation: InsightObservation) {
    val (iconBg, icon) = when (observation.type) {
        ObservationType.WARNING -> Pair(AmberXLight, Icons.Outlined.Warning)
        ObservationType.POSITIVE -> Pair(SuccessGreenFill,  Icons.AutoMirrored.Outlined.TrendingDown)
        ObservationType.NEUTRAL -> Pair(CreamCard, Icons.Outlined.Schedule)
    }
    val iconTint = when (observation.type) {
        ObservationType.WARNING -> WarnOrangeText
        ObservationType.POSITIVE -> SuccessGreen
        ObservationType.NEUTRAL -> TextSecondary
    }

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 14.dp)
            .padding(bottom = 10.dp)
            .clip(RoundedCornerShape(16.dp))
            .background(CreamCard)
            .padding(14.dp),
        horizontalArrangement = Arrangement.spacedBy(12.dp),
        verticalAlignment = Alignment.Top
    ) {
        Box(
            modifier = Modifier
                .size(36.dp)
                .clip(RoundedCornerShape(10.dp))
                .background(iconBg),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                icon, contentDescription = null,
                tint = iconTint, modifier = Modifier.size(18.dp)
            )
        }
        Column {
            Text(
                observation.title,
                fontSize = 13.sp,
                fontWeight = FontWeight.Medium,
                color = TextPrimary
            )
            Text(
                observation.body,
                fontSize = 11.sp,
                color = TextSecondary,
                lineHeight = 16.sp,
                modifier = Modifier.padding(top = 3.dp)
            )
        }
    }
}