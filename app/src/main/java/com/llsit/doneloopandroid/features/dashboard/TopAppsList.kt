package com.llsit.doneloopandroid.features.dashboard

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.google.accompanist.drawablepainter.rememberDrawablePainter
import com.llsit.doneloopandroid.core.toHoursMinutes

@Composable
fun TopAppsList(apps: List<AppUsageItem>, onSeeAll: () -> Unit) {
    Column {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 4.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text("Top apps", fontSize = 14.sp, fontWeight = FontWeight.Medium)
            Text(
                "See all",
                fontSize = 12.sp,
                color = MaterialTheme.colorScheme.primary,
                modifier = Modifier.clickable { onSeeAll() }
            )
        }

        apps.forEachIndexed { index, app ->
            AppUsageRow(app = app)
            if (index < apps.lastIndex) {
                HorizontalDivider(
                    modifier = Modifier.padding(horizontal = 16.dp),
                    thickness = 0.5.dp,
                    color = MaterialTheme.colorScheme.outlineVariant
                )
            }
        }
    }
}

@Composable
fun AppUsageRow(app: AppUsageItem) {
    val progress = app.limitMs?.let {
        (app.usedMs.toFloat() / it).coerceIn(0f, 1f)
    } ?: (app.usedMs.toFloat() / (2 * 60 * 60 * 1000)).coerceIn(0f, 1f)

    val isOverLimit = app.limitMs != null && app.usedMs >= app.limitMs

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 10.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        // App icon
        Box(
            modifier = Modifier
                .size(36.dp)
                .clip(RoundedCornerShape(10.dp))
                .background(MaterialTheme.colorScheme.surfaceVariant),
            contentAlignment = Alignment.Center
        ) {
            app.icon?.let {
                Image(
                    painter = rememberDrawablePainter(it),
                    contentDescription = app.appName,
                    modifier = Modifier.size(28.dp)
                )
            }
        }

        // Name + bar
        Column(modifier = Modifier.weight(1f)) {
            Row(
                horizontalArrangement = Arrangement.SpaceBetween,
                modifier = Modifier.fillMaxWidth()
            ) {
                Text(app.appName, fontSize = 13.sp, fontWeight = FontWeight.Medium)
                if (isOverLimit) {
                    LimitBadge(text = "Limit hit", isOver = true)
                } else if (app.limitMs != null) {
                    val remaining = app.limitMs - app.usedMs
                    LimitBadge(text = "${remaining.toHoursMinutes()} left", isOver = false)
                }
            }
            Spacer(Modifier.height(6.dp))
            LinearProgressIndicator(
                progress = { progress },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(4.dp)
                    .clip(RoundedCornerShape(4.dp)),
                color = if (isOverLimit) Color(0xFFE24B4A) else MaterialTheme.colorScheme.primary,
                trackColor = MaterialTheme.colorScheme.surfaceVariant
            )
        }

        // Time
        Column(horizontalAlignment = Alignment.End) {
            Text(
                app.usedMs.toHoursMinutes(),
                fontSize = 12.sp,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            app.limitMs?.let {
                Text(
                    "/ ${it.toHoursMinutes()}",
                    fontSize = 10.sp,
                    color = MaterialTheme.colorScheme.outline
                )
            }
        }
    }
}

@Composable
fun LimitBadge(text: String, isOver: Boolean) {
    val bg = if (isOver) Color(0xFFFCEBEB) else MaterialTheme.colorScheme.primary
    val textColor = if (isOver) Color(0xFF791F1F) else Color(0xFF3C3489)
    Surface(shape = RoundedCornerShape(6.dp), color = bg) {
        Text(
            text = text,
            modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp),
            fontSize = 10.sp,
            color = textColor
        )
    }
}