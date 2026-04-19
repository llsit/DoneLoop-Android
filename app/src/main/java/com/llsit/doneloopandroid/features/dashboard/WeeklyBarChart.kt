package com.llsit.doneloopandroid.features.dashboard

import android.graphics.Color
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.viewinterop.AndroidView
import com.github.mikephil.charting.charts.BarChart
import com.github.mikephil.charting.components.XAxis
import com.github.mikephil.charting.data.BarData
import com.github.mikephil.charting.data.BarDataSet
import com.github.mikephil.charting.data.BarEntry
import com.github.mikephil.charting.formatter.IndexAxisValueFormatter
import java.util.concurrent.TimeUnit

@Composable
fun WeeklyBarChart(weeklyData: List<DayUsage>) {
    Column(modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp)) {
        Text(
            "This week",
            fontSize = 14.sp,
            fontWeight = FontWeight.Medium,
            modifier = Modifier.padding(bottom = 10.dp)
        )
        AndroidView(
            modifier = Modifier
                .fillMaxWidth()
                .height(120.dp),
            factory = { ctx ->
                BarChart(ctx).apply {
                    description.isEnabled = false
                    legend.isEnabled = false
                    setDrawGridBackground(false)
                    setDrawBarShadow(false)
                    setTouchEnabled(false)
                    axisLeft.isEnabled = false
                    axisRight.isEnabled = false
                    xAxis.apply {
                        position = XAxis.XAxisPosition.BOTTOM
                        setDrawGridLines(false)
                        setDrawAxisLine(false)
                        textSize = 10f
                        textColor = Color.GRAY
                    }
                    animateY(600)
                }
            },
            update = { chart ->
                val entries = weeklyData.mapIndexed { i, day ->
                    BarEntry(i.toFloat(), day.totalMs.toMinutes().toFloat())
                }
                val dataSet = BarDataSet(entries, "").apply {
                    colors = weeklyData.map { day ->
                        if (day.isToday) 0xFF534AB7.toInt() else 0xFFDDDBF5.toInt()
                    }
                    setDrawValues(false)
                }
                chart.data = BarData(dataSet).apply { barWidth = 0.6f }
                chart.xAxis.valueFormatter = IndexAxisValueFormatter(
                    weeklyData.map { it.label }
                )
                chart.invalidate()
            }
        )
    }
}

fun Long.toMinutes() = TimeUnit.MILLISECONDS.toMinutes(this)