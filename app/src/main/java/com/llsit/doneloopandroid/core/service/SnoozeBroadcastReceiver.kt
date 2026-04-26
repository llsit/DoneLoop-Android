package com.llsit.doneloopandroid.core.service

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import androidx.core.content.edit

class SnoozeBroadcastReceiver : BroadcastReceiver() {

    companion object {
        const val ACTION_SNOOZE = "com.llsit.doneloopandroid.ACTION_SNOOZE"
        const val EXTRA_PACKAGE = "package_name"
        const val EXTRA_MINUTES = "snooze_minutes"
    }

    override fun onReceive(context: Context, intent: Intent) {
        if (intent.action != ACTION_SNOOZE) return

        val packageName = intent.getStringExtra(EXTRA_PACKAGE) ?: return
        val minutes = intent.getIntExtra(EXTRA_MINUTES, 5)
        val durationMs = minutes * 60 * 1000L

        // Write snooze expiry to SharedPreferences
        // The service reads this on next event
        context.getSharedPreferences("snooze_prefs", Context.MODE_PRIVATE).edit {
            putLong(packageName, System.currentTimeMillis() + durationMs)
        }
    }
}