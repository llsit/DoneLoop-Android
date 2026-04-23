package com.llsit.doneloopandroid.core.service

import android.accessibilityservice.AccessibilityService
import android.accessibilityservice.AccessibilityServiceInfo
import android.app.NotificationChannel
import android.app.NotificationManager
import android.content.Intent
import android.view.accessibility.AccessibilityEvent
import com.llsit.doneloopandroid.domain.model.AppLimit
import com.llsit.doneloopandroid.domain.repository.AppUsageRepository
import com.llsit.doneloopandroid.domain.repository.LimitsRepository
import com.llsit.doneloopandroid.features.block.BlockScreenActivity
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import org.koin.android.ext.android.inject

class BlockerAccessibilityService : AccessibilityService() {

    private val limitsRepo: LimitsRepository by inject()
    private val usageRepo: AppUsageRepository by inject()

    private val serviceScope = CoroutineScope(Dispatchers.IO + SupervisorJob())

    // Cache limits in memory — refreshed every 60s to avoid DB hit on every event
    private var cachedLimits: List<AppLimit> = emptyList()
    private var lastCacheTime = 0L
    private val cacheTtlMs = 60_000L

    // Snooze map — packageName → snooze expiry timestamp
    private val snoozeMap = mutableMapOf<String, Long>()

    // Track last blocked package to avoid re-triggering on same app
    private var lastBlockedPackage: String? = null

    companion object {
        var isRunning = false
            private set

        // Focus mode state — set by FocusViewModel
        var focusModeActive = false
        var focusBlockList: Set<String> = emptySet()
    }

    // ── Lifecycle ─────────────────────────────────────────────────────────────

    override fun onServiceConnected() {
        isRunning = true
        serviceInfo = AccessibilityServiceInfo().apply {
            eventTypes = AccessibilityEvent.TYPE_WINDOW_STATE_CHANGED
            feedbackType = AccessibilityServiceInfo.FEEDBACK_GENERIC
            flags = AccessibilityServiceInfo.FLAG_REPORT_VIEW_IDS
            notificationTimeout = 50
        }
        createNotificationChannel()
        refreshLimitsCache()
    }

    override fun onDestroy() {
        super.onDestroy()
        isRunning = false
        serviceScope.cancel()
    }

    override fun onInterrupt() {}

    // ── Core event handler ────────────────────────────────────────────────────

    override fun onAccessibilityEvent(event: AccessibilityEvent) {
        if (event.eventType != AccessibilityEvent.TYPE_WINDOW_STATE_CHANGED) return

        val packageName = event.packageName?.toString() ?: return

        // Never block our own app
        if (packageName == applicationContext.packageName) return

        // Ignore system UI
        if (isSystemPackage(packageName)) return

        serviceScope.launch {
            refreshLimitsCacheIfStale()
            checkAndBlock(packageName)
        }
    }

    // ── Block logic ───────────────────────────────────────────────────────────

    private suspend fun checkAndBlock(packageName: String) {
        // 1. Check snooze
        val snoozeExpiry = snoozeMap[packageName] ?: 0L
        if (System.currentTimeMillis() < snoozeExpiry) return

        // 2. Check focus mode block
        if (focusModeActive && focusBlockList.contains(packageName)) {
            triggerBlockScreen(
                packageName = packageName,
                reason = BlockReason.FOCUS_MODE
            )
            return
        }

        // 3. Check daily limit
        val limit = cachedLimits.find { it.packageName == packageName } ?: return
        if (!limit.isEnabled) return

        val usedMs = usageRepo.getUsageForApp(packageName)
        if (usedMs >= limit.dailyLimitMs) {
            triggerBlockScreen(
                packageName = packageName,
                reason = BlockReason.LIMIT_REACHED,
                limitMs = limit.dailyLimitMs,
                usedMs = usedMs
            )
        }
    }

    private fun triggerBlockScreen(
        packageName: String,
        reason: BlockReason,
        limitMs: Long = 0L,
        usedMs: Long = 0L
    ) {
        if (lastBlockedPackage == packageName) return
        lastBlockedPackage = packageName

        // Reset after 2s so re-opening same app still triggers
        serviceScope.launch {
            delay(2000)
            lastBlockedPackage = null
        }

        val intent = Intent(this, BlockScreenActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_NEW_TASK or
                    Intent.FLAG_ACTIVITY_CLEAR_TOP or
                    Intent.FLAG_ACTIVITY_SINGLE_TOP
            putExtra(BlockScreenActivity.EXTRA_PACKAGE_NAME, packageName)
            putExtra(BlockScreenActivity.EXTRA_REASON, reason.name)
            putExtra(BlockScreenActivity.EXTRA_LIMIT_MS, limitMs)
            putExtra(BlockScreenActivity.EXTRA_USED_MS, usedMs)
        }
        startActivity(intent)
    }

    // ── Snooze (called from BlockScreenActivity) ──────────────────────────────

    fun snoozeApp(packageName: String, durationMs: Long = 5 * 60 * 1000L) {
        snoozeMap[packageName] = System.currentTimeMillis() + durationMs
    }

    // ── Cache helpers ─────────────────────────────────────────────────────────

    private fun refreshLimitsCache() {
        serviceScope.launch {
            cachedLimits = limitsRepo.getAllLimits()
            lastCacheTime = System.currentTimeMillis()
        }
    }

    private suspend fun refreshLimitsCacheIfStale() {
        val now = System.currentTimeMillis()
        if (now - lastCacheTime > cacheTtlMs) {
            cachedLimits = limitsRepo.getAllLimits()
            lastCacheTime = now
        }
    }

    // ── System package filter ─────────────────────────────────────────────────

    private val systemPackagePrefixes = setOf(
        "com.android.", "android.", "com.google.android.inputmethod",
        "com.samsung.android.app.aodservice", "com.sec.android",
        "com.miui.", "com.huawei.systemmanager"
    )

    private fun isSystemPackage(packageName: String): Boolean {
        return systemPackagePrefixes.any { packageName.startsWith(it) }
    }

    // ── Notification channel (required for foreground on some ROMs) ───────────

    private fun createNotificationChannel() {
        val channel = NotificationChannel(
            "blocker_service",
            "App blocker",
            NotificationManager.IMPORTANCE_MIN
        ).apply {
            description = "Monitors app usage to enforce limits"
            setShowBadge(false)
        }
        val nm = getSystemService(NotificationManager::class.java)
        nm.createNotificationChannel(channel)
    }
}

enum class BlockReason { LIMIT_REACHED, FOCUS_MODE }