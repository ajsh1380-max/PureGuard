package com.pureguard.blocker.receiver

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import com.pureguard.blocker.service.watchdog.ProtectionWatchdogService

class UserUnlockedReceiver(private val onUnlocked: () -> Unit) : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent?) {
        if (intent?.action == Intent.ACTION_USER_UNLOCKED) {
            onUnlocked()
            ProtectionWatchdogService.ensureRunning(context)
        }
    }
}
