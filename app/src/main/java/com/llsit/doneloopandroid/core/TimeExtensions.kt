package com.llsit.doneloopandroid.core

import java.util.concurrent.TimeUnit
import kotlin.math.abs

fun Long.toHoursMinutes(): String {
    val h = TimeUnit.MILLISECONDS.toHours(this)
    val m = TimeUnit.MILLISECONDS.toMinutes(this) % 60
    return if (h > 0) "${h}h ${m}m" else "${m}m"
}

fun Long.toDeltaString(): String {
    val abs = abs(this)
    return if (this <= 0) "-${abs.toHoursMinutes()}" else "+${abs.toHoursMinutes()}"
}

fun Long.toPercent(): String {
    // compare vs yesterday baseline — pass yesterdayMs in for real use
    return "—"
}

fun getStartOfDay(offsetDays: Int = 0): Long {
    return java.util.Calendar.getInstance().apply {
        set(java.util.Calendar.HOUR_OF_DAY, 0)
        set(java.util.Calendar.MINUTE, 0)
        set(java.util.Calendar.SECOND, 0)
        set(java.util.Calendar.MILLISECOND, 0)
        add(java.util.Calendar.DAY_OF_YEAR, offsetDays)
    }.timeInMillis
}