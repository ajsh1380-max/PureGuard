package com.pureguard.blocker.service.watchdog

import android.app.Notification
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.os.Build
import androidx.core.app.NotificationCompat
import com.pureguard.blocker.R
import com.pureguard.blocker.ui.MainActivity
import com.pureguard.blocker.ui.recovery.ReEnableGuardActivity

object RecoveryNotificationManager {
    const val WATCHDOG_CHANNEL_ID = "pureguard_watchdog"
    const val RECOVERY_CHANNEL_ID = "pureguard_recovery_alerts"
    const val WATCHDOG_NOTIFICATION_ID = 1001
    const val RECOVERY_NOTIFICATION_ID = 1002

    fun ensureChannels(context: Context) {
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.O) return
        val nm = context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
        nm.createNotificationChannel(NotificationChannel(WATCHDOG_CHANNEL_ID, "Protection Status", NotificationManager.IMPORTANCE_LOW))
        nm.createNotificationChannel(NotificationChannel(RECOVERY_CHANNEL_ID, "Recovery Alerts", NotificationManager.IMPORTANCE_HIGH))
    }

    fun buildWatchdogNotification(context: Context, status: String): Notification {
        ensureChannels(context)
        val pi = PendingIntent.getActivity(context, 0, Intent(context, MainActivity::class.java), PendingIntent.FLAG_IMMUTABLE or PendingIntent.FLAG_UPDATE_CURRENT)
        return NotificationCompat.Builder(context, WATCHDOG_CHANNEL_ID)
            .setSmallIcon(android.R.drawable.ic_lock_idle_lock)
            .setContentTitle(context.getString(R.string.app_name))
            .setContentText(status).setContentIntent(pi).setOngoing(true).setSilent(true).build()
    }

    fun showRecoveryAlert(context: Context) {
        ensureChannels(context)
        val i = Intent(context, ReEnableGuardActivity::class.java).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP)
        val pi = PendingIntent.getActivity(context, 1, i, PendingIntent.FLAG_IMMUTABLE or PendingIntent.FLAG_UPDATE_CURRENT)
        val n = NotificationCompat.Builder(context, RECOVERY_CHANNEL_ID)
            .setSmallIcon(android.R.drawable.ic_dialog_alert)
            .setContentTitle("Protection Interrupted")
            .setContentText("Tap to immediately re-enable PureGuard Accessibility protection.")
            .setPriority(NotificationCompat.PRIORITY_MAX).setOngoing(true).setContentIntent(pi).setFullScreenIntent(pi, true).build()
        (context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager).notify(RECOVERY_NOTIFICATION_ID, n)
    }

    fun clearRecoveryAlert(context: Context) {
        (context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager).cancel(RECOVERY_NOTIFICATION_ID)
    }
}
