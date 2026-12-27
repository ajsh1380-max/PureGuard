package com.pureguard.blocker.receiver

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import com.pureguard.blocker.core.security.AntiTamperLedger
import com.pureguard.blocker.data.local.datastore.DirectBootStore
import com.pureguard.blocker.service.watchdog.ProtectionWatchdogService
import dagger.hilt.android.AndroidEntryPoint
import javax.inject.Inject

@AndroidEntryPoint
class BootReceiver : BroadcastReceiver() {
    @Inject lateinit var directBootStore: DirectBootStore
    @Inject lateinit var antiTamperLedger: AntiTamperLedger

    override fun onReceive(context: Context, intent: Intent?) {
        val action = intent?.action ?: return
        if (action !in ACTIONS) return
        val pending = goAsync()
        try {
            val snap = directBootStore.readSnapshot()
            if (snap.isActive) antiTamperLedger.evaluateAndCheckpoint()
            if (snap.isActive || directBootStore.protectionEnabled) ProtectionWatchdogService.ensureRunning(context)
        } finally { pending.finish() }
    }

    companion object {
        private val ACTIONS = setOf(
            Intent.ACTION_LOCKED_BOOT_COMPLETED, Intent.ACTION_BOOT_COMPLETED,
            "android.intent.action.QUICKBOOT_POWERON", "com.htc.intent.action.QUICKBOOT_POWERON",
            Intent.ACTION_MY_PACKAGE_REPLACED
        )
    }
}
