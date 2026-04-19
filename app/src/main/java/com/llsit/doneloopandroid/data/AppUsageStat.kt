package com.llsit.doneloopandroid.data

import android.graphics.drawable.Drawable

data class AppUsageStat(
    val packageName: String,
    val appName: String,
    val icon: Drawable?,
    val totalTimeMs: Long,
    val lastUsed: Long
)