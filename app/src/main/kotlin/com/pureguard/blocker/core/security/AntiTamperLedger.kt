package com.pureguard.blocker.core.security

import com.pureguard.blocker.core.clock.MonotonicClockProvider
import com.pureguard.blocker.core.clock.NtpSyncClient
import com.pureguard.blocker.data.local.datastore.DirectBootStore
import com.pureguard.blocker.data.local.datastore.StrictModeSnapshot
import javax.inject.Inject
import javax.inject.Singleton

data class StrictModeEvaluation(
    val isLocked: Boolean,
    val remainingMs: Long,
    val tamperDetected: Boolean,
    val coolingOffActive: Boolean,
    val coolingOffRemainingMs: Long
)

@Singleton
class AntiTamperLedger @Inject constructor(
    private val store: DirectBootStore,
    private val clock: MonotonicClockProvider,
    private val ntp: NtpSyncClient,
    private val hasher: PassphraseHasher
) {
    private val lock = Any()

    fun activateStrictMode(
        durationMs: Long,
        blockAllSettings: Boolean,
        blockIncognito: Boolean,
        enforceSafeSearch: Boolean,
        blockUltraBatterySaver: Boolean,
        passphrase: String?,
        coolingOffMinutes: Int
    ): StrictModeSnapshot = synchronized(lock) {
        val nowUtc = clock.systemUtcMs()
        val salt = if (!passphrase.isNullOrBlank()) hasher.generateSaltHex() else null
        val hash = if (salt != null && !passphrase.isNullOrBlank()) hasher.hash(passphrase, salt) else null
        val snapshot = StrictModeSnapshot(
            isActive = true,
            startUtcMs = nowUtc,
            targetEndUtcMs = nowUtc + durationMs,
            remainingMsAtCheckpoint = durationMs,
            checkpointElapsedRealtimeMs = clock.elapsedRealtimeMs(),
            checkpointBootCount = clock.bootCount(),
            lastVerifiedUtcMs = nowUtc,
            blockAllSettings = blockAllSettings,
            blockIncognito = blockIncognito,
            enforceSafeSearch = enforceSafeSearch,
            blockUltraBatterySaver = blockUltraBatterySaver,
            passphraseHashHex = hash,
            passphraseSaltHex = salt,
            coolingOffMinutes = coolingOffMinutes.coerceAtLeast(0)
        )
        store.saveSnapshot(snapshot)
        snapshot
    }

    fun evaluateAndCheckpoint(verifiedNtpUtcMs: Long? = null): StrictModeEvaluation = synchronized(lock) {
        val current = store.readSnapshot()
        if (!current.isActive) return StrictModeEvaluation(false, 0L, false, false, 0L)

        val nowElapsed = clock.elapsedRealtimeMs()
        val nowBoot = clock.bootCount()
        val nowSystemUtc = clock.systemUtcMs()
        var tamper = current.clockTamperDetected
        val sameBoot = current.checkpointBootCount >= 0 &&
            nowBoot == current.checkpointBootCount &&
            nowElapsed >= current.checkpointElapsedRealtimeMs

        val newRemainingMs: Long
        val newVerifiedUtc: Long
        if (sameBoot) {
            val delta = (nowElapsed - current.checkpointElapsedRealtimeMs).coerceAtLeast(0L)
            newRemainingMs = (current.remainingMsAtCheckpoint - delta).coerceAtLeast(0L)
            if (nowSystemUtc + DRIFT_MS < current.lastVerifiedUtcMs) tamper = true
            newVerifiedUtc = verifiedNtpUtcMs ?: maxOf(current.lastVerifiedUtcMs + delta, current.lastVerifiedUtcMs)
        } else if (verifiedNtpUtcMs != null) {
            val delta = (verifiedNtpUtcMs - current.lastVerifiedUtcMs).coerceAtLeast(0L)
            newRemainingMs = (current.remainingMsAtCheckpoint - delta).coerceAtLeast(0L)
            newVerifiedUtc = verifiedNtpUtcMs
            if (nowSystemUtc + DRIFT_MS < verifiedNtpUtcMs) tamper = true
        } else {
            val uptime = nowElapsed.coerceAtLeast(0L)
            val wallDelta = nowSystemUtc - current.lastVerifiedUtcMs
            val trustedDelta = when {
                wallDelta < -DRIFT_MS -> { tamper = true; uptime }
                wallDelta > MAX_OFFLINE_JUMP_MS -> { tamper = true; uptime }
                else -> maxOf(uptime, wallDelta.coerceAtLeast(0L))
            }
            newRemainingMs = (current.remainingMsAtCheckpoint - trustedDelta).coerceAtLeast(0L)
            newVerifiedUtc = maxOf(current.lastVerifiedUtcMs + trustedDelta, current.lastVerifiedUtcMs)
        }

        val coolingMs = current.coolingOffMinutes * 60_000L
        val coolingActive = current.pendingUnlockRequestUtcMs > 0L && coolingMs > 0L
        val coolingRemaining = if (coolingActive) {
            (coolingMs - (newVerifiedUtc - current.pendingUnlockRequestUtcMs).coerceAtLeast(0L)).coerceAtLeast(0L)
        } else 0L

        val unlocked = newRemainingMs <= 0L
        val updated = current.copy(
            isActive = !unlocked,
            remainingMsAtCheckpoint = newRemainingMs,
            checkpointElapsedRealtimeMs = nowElapsed,
            checkpointBootCount = nowBoot,
            lastVerifiedUtcMs = newVerifiedUtc,
            clockTamperDetected = if (unlocked) false else tamper
        )
        store.saveSnapshot(updated)
        StrictModeEvaluation(!unlocked, newRemainingMs, updated.clockTamperDetected, coolingActive && coolingRemaining > 0L, coolingRemaining)
    }

    suspend fun syncWithNtpAndEvaluate(): StrictModeEvaluation =
        evaluateAndCheckpoint(verifiedNtpUtcMs = ntp.fetchVerifiedUtcMs())

    fun tryEmergencyUnlockWithPassphrase(candidate: String): Boolean = synchronized(lock) {
        val current = store.readSnapshot()
        if (!current.isActive) return true
        if (!hasher.verify(candidate, current.passphraseSaltHex, current.passphraseHashHex)) return false
        val eval = evaluateAndCheckpoint()
        if (current.coolingOffMinutes > 0) {
            if (current.pendingUnlockRequestUtcMs == 0L) {
                store.saveSnapshot(current.copy(pendingUnlockRequestUtcMs = clock.systemUtcMs()))
                return false
            }
            if (eval.coolingOffRemainingMs > 0L) return false
        }
        store.saveSnapshot(current.copy(isActive = false, remainingMsAtCheckpoint = 0L, clockTamperDetected = false))
        true
    }

    companion object {
        private const val DRIFT_MS = 120_000L
        private const val MAX_OFFLINE_JUMP_MS = 12 * 60 * 60_000L
    }
}
