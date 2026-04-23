package com.llsit.doneloopandroid.domain.repository

import android.graphics.drawable.Drawable
import com.llsit.doneloopandroid.domain.model.AppUsageStat
import com.llsit.doneloopandroid.features.dashboard.DayUsage

interface AppUsageRepository {
    fun hasUsagePermission(): Boolean
    fun getUsageToday(): List<AppUsageStat>
    fun getUsageYesterday(): List<AppUsageStat>
    fun getUsageForApp(packageName: String): Long
    fun getWeeklyTotals(): List<DayUsage>
    fun getPickupsToday(): Int
    fun getAppLabel(packageName: String): String
    fun getAppIcon(packageName: String): Drawable?
    fun getAllInstalledApps(): List<AppUsageStat>
    fun getUsageForRange(start: Long, end: Long): List<AppUsageStat>
    fun getPickupsForPeriod(start: Long, end: Long): Int
    fun getHourlyUsage(start: Long, end: Long): Map<Int, Long>
}