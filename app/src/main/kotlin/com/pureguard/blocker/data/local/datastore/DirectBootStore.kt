package com.pureguard.blocker.data.local.datastore

import android.content.Context
import android.content.SharedPreferences
import android.os.Build
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import javax.inject.Inject
import javax.inject.Singleton

data class StrictModeSnapshot(
    val isActive: Boolean = false,
    val startUtcMs: Long = 0L,
    val targetEndUtcMs: Long = 0L,
    val remainingMsAtCheckpoint: Long = 0L,
    val checkpointElapsedRealtimeMs: Long = 0L,
    val checkpointBootCount: Int = -1,
    val lastVerifiedUtcMs: Long = 0L,
    val clockTamperDetected: Boolean = false,
    val blockAllSettings: Boolean = false,
    val blockIncognito: Boolean = true,
    val enforceSafeSearch: Boolean = true,
    val blockUltraBatterySaver: Boolean = true,
    val passphraseHashHex: String? = null,
    val passphraseSaltHex: String? = null,
    val coolingOffMinutes: Int = 0,
    val pendingUnlockRequestUtcMs: Long = 0L
)

@Singleton
class DirectBootStore @Inject constructor(@ApplicationContext context: Context) {
    private val deviceContext: Context =
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.N) context.createDeviceProtectedStorageContext() else context
    private val prefs: SharedPreferences = deviceContext.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
    private val _snapshotFlow = MutableStateFlow(readSnapshot())
    val snapshotFlow: StateFlow<StrictModeSnapshot> = _snapshotFlow.asStateFlow()

    var protectionEnabled: Boolean
        get() = prefs.getBoolean("protection_enabled", true)
        set(value) { prefs.edit().putBoolean("protection_enabled", value).commit() }

    var localVpnFilterEnabled: Boolean
        get() = prefs.getBoolean("local_vpn_enabled", false)
        set(value) { prefs.edit().putBoolean("local_vpn_enabled", value).commit() }

    var accessibilityExpectedRunning: Boolean
        get() = prefs.getBoolean("a11y_expected", false)
        set(value) { prefs.edit().putBoolean("a11y_expected", value).commit() }

    var isDeviceUnlockedBootHandled: Boolean
        get() = prefs.getBoolean("last_unlock_boot_handled", false)
        set(value) { prefs.edit().putBoolean("last_unlock_boot_handled", value).apply() }

    fun readSnapshot(): StrictModeSnapshot = StrictModeSnapshot(
        isActive = prefs.getBoolean("sm_active", false),
        startUtcMs = prefs.getLong("sm_start_utc", 0L),
        targetEndUtcMs = prefs.getLong("sm_target_end_utc", 0L),
        remainingMsAtCheckpoint = prefs.getLong("sm_remaining_checkpoint", 0L),
        checkpointElapsedRealtimeMs = prefs.getLong("sm_elapsed_checkpoint", 0L),
        checkpointBootCount = prefs.getInt("sm_boot_count", -1),
        lastVerifiedUtcMs = prefs.getLong("sm_last_verified_utc", 0L),
        clockTamperDetected = prefs.getBoolean("sm_tamper_flag", false),
        blockAllSettings = prefs.getBoolean("sm_block_all_settings", false),
        blockIncognito = prefs.getBoolean("sm_block_incognito", true),
        enforceSafeSearch = prefs.getBoolean("sm_safe_search", true),
        blockUltraBatterySaver = prefs.getBoolean("sm_block_ubs", true),
        passphraseHashHex = prefs.getString("sm_passphrase_hash", null),
        passphraseSaltHex = prefs.getString("sm_passphrase_salt", null),
        coolingOffMinutes = prefs.getInt("sm_cooling_off_min", 0),
        pendingUnlockRequestUtcMs = prefs.getLong("sm_pending_unlock_utc", 0L)
    )

    fun saveSnapshot(s: StrictModeSnapshot) {
        prefs.edit()
            .putBoolean("sm_active", s.isActive)
            .putLong("sm_start_utc", s.startUtcMs)
            .putLong("sm_target_end_utc", s.targetEndUtcMs)
            .putLong("sm_remaining_checkpoint", s.remainingMsAtCheckpoint)
            .putLong("sm_elapsed_checkpoint", s.checkpointElapsedRealtimeMs)
            .putInt("sm_boot_count", s.checkpointBootCount)
            .putLong("sm_last_verified_utc", s.lastVerifiedUtcMs)
            .putBoolean("sm_tamper_flag", s.clockTamperDetected)
            .putBoolean("sm_block_all_settings", s.blockAllSettings)
            .putBoolean("sm_block_incognito", s.blockIncognito)
            .putBoolean("sm_safe_search", s.enforceSafeSearch)
            .putBoolean("sm_block_ubs", s.blockUltraBatterySaver)
            .putString("sm_passphrase_hash", s.passphraseHashHex)
            .putString("sm_passphrase_salt", s.passphraseSaltHex)
            .putInt("sm_cooling_off_min", s.coolingOffMinutes)
            .putLong("sm_pending_unlock_utc", s.pendingUnlockRequestUtcMs)
            .commit()
        _snapshotFlow.value = s
    }

    companion object { private const val PREFS_NAME = "pureguard_direct_boot_state" }
}
