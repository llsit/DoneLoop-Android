package com.llsit.doneloopandroid.features.insights

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.llsit.doneloopandroid.domain.model.InsightsPeriod
import com.llsit.doneloopandroid.domain.model.label
import com.llsit.doneloopandroid.ui.theme.Cream
import com.llsit.doneloopandroid.ui.theme.CreamCard
import com.llsit.doneloopandroid.ui.theme.DarkSurface
import com.llsit.doneloopandroid.ui.theme.TextSecondary

@Composable
fun PeriodSelector(
    selected: InsightsPeriod,
    onSelect: (InsightsPeriod) -> Unit
) {
    LazyRow(
        contentPadding = PaddingValues(horizontal = 18.dp),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        modifier = Modifier.padding(bottom = 16.dp)
    ) {
        items(InsightsPeriod.entries) { period ->
            val isSelected = period == selected
            Surface(
                shape = RoundedCornerShape(20.dp),
                color = if (isSelected) DarkSurface else CreamCard,
                modifier = Modifier.clickable { onSelect(period) }
            ) {
                Text(
                    text = period.label,
                    modifier = Modifier.padding(horizontal = 14.dp, vertical = 6.dp),
                    fontSize = 12.sp,
                    color = if (isSelected) Cream else TextSecondary
                )
            }
        }
    }
}