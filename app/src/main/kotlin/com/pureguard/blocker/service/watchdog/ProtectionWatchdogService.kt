package com.pureguard.blocker.service.watchdog

import android.accessibilityservice.AccessibilityServiceInfo
import android.app.Service
import android.content.Context
import android.content.Intent
import android.content.pm.ServiceInfo
import android.os.Build
import android.os.IBinder
import android.os.UserManager
import android.view.accessibility.AccessibilityManager
import androidx.core.app.ServiceCompat
import androidx.core.content.ContextCompat
import com.pureguard.blocker.core.security.AntiTamperLedger
import com.pureguard.blocker.data.local.datastore.DirectBootStore
import com.pureguard.blocker.service.accessibility.AdultBlockAccessibilityService
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import kotlinx.coroutines.delay
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch
import javax.inject.Inject

@AndroidEntryPoint
class ProtectionWatchdogService : Service() {
    @Inject lateinit var directBootStore: DirectBootStore
    @Inject lateinit var antiTamperLedger: AntiTamperLedger
    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.Default)

    override fun onCreate() {
        super.onCreate()
        startFg("Protection guard active")
        scope.launch {
            while (isActive) {
                evaluateHealth()
                if (directBootStore.readSnapshot().isActive) {
                    if (isUnlocked()) antiTamperLedger.syncWithNtpAndEvaluate() else antiTamperLedger.evaluateAndCheckpoint()
                }
                delay(20_000L)
            }
        }
    }

    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        startFg(if (isUnlocked()) "Protection active" else "Direct Boot lock guard active")
        evaluateHealth()
        return START_STICKY
    }

    private fun startFg(status: String) {
        val type = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.UPSIDE_DOWN_CAKE) ServiceInfo.FOREGROUND_SERVICE_TYPE_SPECIAL_USE else 0
        ServiceCompat.startForeground(this, RecoveryNotificationManager.WATCHDOG_NOTIFICATION_ID, RecoveryNotificationManager.buildWatchdogNotification(this, status), type)
    }

    private fun evaluateHealth() {
        val needs = directBootStore.readSnapshot().isActive || directBootStore.accessibilityExpectedRunning
        if (!needs) { RecoveryNotificationManager.clearRecoveryAlert(this); return }
        if (isA11yActive()) RecoveryNotificationManager.clearRecoveryAlert(this)
        else if (isUnlocked()) RecoveryNotificationManager.showRecoveryAlert(this)
    }

    private fun isA11yActive(): Boolean {
        val am = getSystemService(Context.ACCESSIBILITY_SERVICE) as AccessibilityManager
        val target = AdultBlockAccessibilityService::class.java.name
        return am.getEnabledAccessibilityServiceList(AccessibilityServiceInfo.FEEDBACK_ALL_MASK)
            .any { it.resolveInfo.serviceInfo.packageName == packageName && it.resolveInfo.serviceInfo.name == target }
    }

    private fun isUnlocked(): Boolean = (getSystemService(Context.USER_SERVICE) as UserManager).isUserUnlocked
    override fun onBind(intent: Intent?): IBinder? = null
    override fun onDestroy() { scope.cancel(); super.onDestroy() }

    companion object {
        fun ensureRunning(context: Context) {
            runCatching { ContextCompat.startForegroundService(context, Intent(context, ProtectionWatchdogService::class.java)) }
        }
    }
}
