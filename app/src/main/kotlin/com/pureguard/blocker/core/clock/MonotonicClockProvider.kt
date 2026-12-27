package com.pureguard.blocker.core.clock

import android.content.Context
import android.os.SystemClock
import android.provider.Settings
import dagger.hilt.android.qualifiers.ApplicationContext
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class MonotonicClockProvider @Inject constructor(@ApplicationContext private val context: Context) {
    fun elapsedRealtimeMs(): Long = SystemClock.elapsedRealtime()
    fun systemUtcMs(): Long = System.currentTimeMillis()
    fun bootCount(): Int = try {
        Settings.Global.getInt(context.contentResolver, Settings.Global.BOOT_COUNT, -1)
    } catch (_: SecurityException) { -1 }
}
