package com.llsit.doneloopandroid.features.applimit

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.google.accompanist.drawablepainter.rememberDrawablePainter
import com.llsit.doneloopandroid.domain.model.AppLimitDetail
import com.llsit.doneloopandroid.ui.theme.CreamCard
import com.llsit.doneloopandroid.ui.theme.TextPrimary
import com.llsit.doneloopandroid.ui.theme.TextSecondary

@Composable
fun AppHeroSection(detail: AppLimitDetail) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 8.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Box(
            modifier = Modifier
                .size(64.dp)
                .clip(RoundedCornerShape(16.dp))
                .background(CreamCard),
            contentAlignment = Alignment.Center
        ) {
            detail.icon?.let {
                Image(
                    painter = rememberDrawablePainter(it),
                    contentDescription = detail.appName,
                    modifier = Modifier.size(48.dp)
                )
            }
        }
        Spacer(Modifier.height(10.dp))
        Text(
            detail.appName,
            fontSize = 20.sp,
            fontWeight = FontWeight.Medium,
            color = TextPrimary,
        )
        Text(
            detail.packageName,
            fontSize = 11.sp,
            color = TextSecondary,
            modifier = Modifier.padding(top = 3.dp),
        )
    }
}