package com.llsit.doneloopandroid.features.limits

import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

@Composable
fun LimitChip(text: String, isOver: Boolean) {
    val bg = if (isOver) Color(0xFFFCEBEB) else Color(0xFFEEEDFE)
    val textColor = if (isOver) Color(0xFF791F1F) else Color(0xFF3C3489)
    Surface(
        shape = RoundedCornerShape(6.dp),
        color = bg
    ) {
        Text(
            text = text,
            modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp),
            fontSize = 11.sp,
            color = textColor
        )
    }
}