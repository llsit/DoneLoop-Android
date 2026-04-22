package com.llsit.doneloopandroid.features.block

import android.content.Intent
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import com.llsit.doneloopandroid.core.service.BlockReason
import com.llsit.doneloopandroid.core.service.BlockerAccessibilityService
import com.llsit.doneloopandroid.core.service.SnoozeBroadcastReceiver
import com.llsit.doneloopandroid.ui.theme.DoneLoopAndroidTheme

class BlockScreenActivity : ComponentActivity() {

    companion object {
        const val EXTRA_PACKAGE_NAME = "package_name"
        const val EXTRA_REASON = "reason"
        const val EXTRA_LIMIT_MS = "limit_ms"
        const val EXTRA_USED_MS = "used_ms"
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        val packageName = intent.getStringExtra(EXTRA_PACKAGE_NAME) ?: ""
        val reason = BlockReason.valueOf(
            intent.getStringExtra(EXTRA_REASON) ?: BlockReason.LIMIT_REACHED.name
        )
        val limitMs = intent.getLongExtra(EXTRA_LIMIT_MS, 0L)
        val usedMs = intent.getLongExtra(EXTRA_USED_MS, 0L)
        val appName = getAppLabel(packageName)
        val appIcon = getAppIcon(packageName)

        setContent {
            DoneLoopAndroidTheme {
                BlockScreen(
                    appName = appName,
                    appIcon = appIcon,
                    reason = reason,
                    limitMs = limitMs,
                    usedMs = usedMs,
                    onGoHome = { goHome() },
                    onSnooze = { snoozeMinutes ->
                        snoozeAndClose(packageName, snoozeMinutes)
                    },
                    onOpenSettings = {
                        navigateToLimitsSettings(packageName)
                    }
                )
            }
        }
    }

    private fun goHome() {
        startActivity(
            Intent(Intent.ACTION_MAIN).apply {
                addCategory(Intent.CATEGORY_HOME)
                flags = Intent.FLAG_ACTIVITY_NEW_TASK
            }
        )
        finish()
    }

    private fun snoozeAndClose(packageName: String, minutes: Int) {
        // Tell the service to snooze this app
        BlockerAccessibilityService::class.java.let {
            // Access running service instance via companion
        }
        // Use a broadcast instead — cleaner
        sendBroadcast(
            Intent(SnoozeBroadcastReceiver.ACTION_SNOOZE).apply {
                putExtra(SnoozeBroadcastReceiver.EXTRA_PACKAGE, packageName)
                putExtra(SnoozeBroadcastReceiver.EXTRA_MINUTES, minutes)
                setPackage(packageName)
            }
        )
        goHome()
    }

    private fun navigateToLimitsSettings(packageName: String) {
        // Deep link into your Limits screen for this specific app
        finish()
    }

    private fun getAppLabel(packageName: String): String {
        return try {
            val info = packageManager.getApplicationInfo(packageName, 0)
            packageManager.getApplicationLabel(info).toString()
        } catch (e: Exception) {
            packageName
        }
    }

    private fun getAppIcon(packageName: String): android.graphics.drawable.Drawable? {
        return try {
            packageManager.getApplicationIcon(packageName)
        } catch (e: Exception) {
            null
        }
    }
}