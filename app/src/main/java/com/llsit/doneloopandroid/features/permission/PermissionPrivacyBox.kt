package com.llsit.doneloopandroid.features.permission

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Lock
import androidx.compose.material3.Icon
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.llsit.doneloopandroid.ui.theme.AmberXLight
import com.llsit.doneloopandroid.ui.theme.WarnOrangeText

@Composable
fun PermissionPrivacyBox(modifier: Modifier = Modifier) {
    Surface(
        shape = RoundedCornerShape(10.dp),
        color = AmberXLight,
        modifier = modifier.fillMaxWidth()
    ) {
        Row(
            modifier = Modifier.padding(12.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalAlignment = Alignment.Top
        ) {
            Icon(
                Icons.Outlined.Lock,
                contentDescription = null,
                tint = WarnOrangeText,
                modifier = Modifier
                    .size(16.dp)
                    .padding(top = 1.dp)
            )
            Text(
                text = "No screen content, messages, or personal data is ever read " +
                        "or recorded. These permissions only monitor which app is in the foreground.",
                fontSize = 11.sp,
                color = WarnOrangeText,
                lineHeight = 16.sp
            )
        }
    }
}