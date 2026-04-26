package com.llsit.doneloopandroid.core.service

import android.content.Context
import androidx.work.CoroutineWorker
import androidx.work.WorkerParameters
import com.llsit.doneloopandroid.core.util.NotificationHelper
import com.llsit.doneloopandroid.domain.repository.AppUsageRepository
import com.llsit.doneloopandroid.domain.repository.LimitsRepository
import org.koin.core.component.KoinComponent
import org.koin.core.component.inject

class LimitCheckWorker(
    context: Context,
    params: WorkerParameters
) : CoroutineWorker(context, params), KoinComponent {

    private val usageRepo: AppUsageRepository by inject()
    private val limitsRepo: LimitsRepository by inject()
    private val notificationHelper: NotificationHelper by inject()

    override suspend fun doWork(): Result {
        val limits = limitsRepo.getAllLimits()

        limits.forEach { limit ->
            if (!limit.isEnabled) return@forEach

            val used = usageRepo.getUsageForApp(limit.packageName)
            val remaining = limitsRepo.getRemainingMs(limit.packageName, used) ?: return@forEach

            when {
                // Limit hit
                remaining == 0L -> {
                    notificationHelper.sendLimitReachedNotification(limit.packageName)
                }
                // 80% warning
                (used.toFloat() / limit.dailyLimitMs) >= 0.8f -> {
                    notificationHelper.sendWarningNotification(limit.packageName, remaining)
                }
            }
        }
        return Result.success()
    }
}
