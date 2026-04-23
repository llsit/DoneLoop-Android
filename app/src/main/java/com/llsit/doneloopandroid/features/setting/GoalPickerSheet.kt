package com.llsit.doneloopandroid.features.setting

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.llsit.doneloopandroid.ui.theme.Cream
import com.llsit.doneloopandroid.ui.theme.CreamBorder
import com.llsit.doneloopandroid.ui.theme.DarkSurface
import com.llsit.doneloopandroid.ui.theme.TextPrimary

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun GoalPickerSheet(
    currentMs: Long,
    onConfirm: (Long) -> Unit,
    onDismiss: () -> Unit
) {
    var hours by remember { mutableFloatStateOf((currentMs / 3_600_000f).coerceIn(1f, 12f)) }

    ModalBottomSheet(onDismissRequest = onDismiss, containerColor = Cream) {
        Column(modifier = Modifier
            .padding(horizontal = 24.dp)
            .padding(bottom = 32.dp)) {
            Text(
                "Daily screen time goal",
                fontSize = 16.sp, fontWeight = FontWeight.Medium, color = TextPrimary
            )
            Spacer(Modifier.height(24.dp))

            Text(
                "${hours.toInt()}h ${((hours % 1) * 60).toInt()}m",
                fontSize = 40.sp,
                fontWeight = FontWeight.Medium,
                color = TextPrimary,
                modifier = Modifier.fillMaxWidth(),
                textAlign = TextAlign.Center
            )
            Spacer(Modifier.height(8.dp))
            Slider(
                value = hours,
                onValueChange = { hours = it },
                valueRange = 1f..12f,
                steps = 10,
                colors = SliderDefaults.colors(
                    thumbColor = DarkSurface,
                    activeTrackColor = DarkSurface,
                    inactiveTrackColor = CreamBorder
                )
            )
            Spacer(Modifier.height(16.dp))
            Button(
                onClick = { onConfirm((hours * 3_600_000).toLong()) },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(52.dp),
                shape = RoundedCornerShape(14.dp),
                colors = ButtonDefaults.buttonColors(containerColor = DarkSurface)
            ) {
                Text("Save goal", fontSize = 15.sp, color = Cream)
            }
        }
    }
}
