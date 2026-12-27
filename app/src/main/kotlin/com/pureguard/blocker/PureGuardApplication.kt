package com.pureguard.blocker

import android.app.Application
import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import android.os.UserManager
import androidx.core.content.ContextCompat
import androidx.hilt.work.HiltWorkerFactory
import androidx.work.Configuration
import com.pureguard.blocker.data.local.datastore.DirectBootStore
import com.pureguard.blocker.receiver.UserUnlockedReceiver
import com.pureguard.blocker.service.watchdog.ProtectionWatchdogService
import com.pureguard.blocker.service.watchdog.RecoveryNotificationManager
import dagger.hilt.android.HiltAndroidApp
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltAndroidApp
class PureGuardApplication : Application(), Configuration.Provider {

    @Inject lateinit var workerFactory: HiltWorkerFactory
    @Inject lateinit var directBootStore: DirectBootStore

    private val appScope = CoroutineScope(SupervisorJob() + Dispatchers.IO)
    private var unlockReceiver: UserUnlockedReceiver? = null

    override val workManagerConfiguration: Configuration
        get() = Configuration.Builder().setWorkerFactory(workerFactory).build()

    override fun onCreate() {
        super.onCreate()
        RecoveryNotificationManager.ensureChannels(this)
        val userManager = getSystemService(Context.USER_SERVICE) as UserManager
        if (userManager.isUserUnlocked) {
            onUserUnlockedInit()
        } else {
            if (directBootStore.readSnapshot().isActive) {
                ProtectionWatchdogService.ensureRunning(this)
            }
            registerUnlockReceiver()
        }
    }

    private fun registerUnlockReceiver() {
        val receiver = UserUnlockedReceiver {
            onUserUnlockedInit()
            runCatching { unregisterReceiver(unlockReceiver) }
            unlockReceiver = null
        }
        unlockReceiver = receiver
        ContextCompat.registerReceiver(
            this, receiver, IntentFilter(Intent.ACTION_USER_UNLOCKED), ContextCompat.RECEIVER_NOT_EXPORTED
        )
    }

    private fun onUserUnlockedInit() {
        appScope.launch {
            directBootStore.isDeviceUnlockedBootHandled = true
            if (directBootStore.readSnapshot().isActive || directBootStore.protectionEnabled) {
                ProtectionWatchdogService.ensureRunning(this@PureGuardApplication)
            }
        }
    }
}
