package com.pureguard.blocker.service.accessibility

import android.accessibilityservice.AccessibilityService
import android.content.Intent
import android.net.Uri
import android.os.SystemClock
import android.provider.Browser
import android.view.accessibility.AccessibilityEvent
import com.pureguard.blocker.R
import com.pureguard.blocker.core.security.AntiTamperLedger
import com.pureguard.blocker.core.text.DomainMatcher
import com.pureguard.blocker.core.text.MatchResult
import com.pureguard.blocker.data.local.datastore.DirectBootStore
import com.pureguard.blocker.data.local.db.dao.BlockEventDao
import com.pureguard.blocker.data.local.db.entity.BlockEventEntity
import com.pureguard.blocker.service.watchdog.ProtectionWatchdogService
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import kotlinx.coroutines.launch
import java.util.concurrent.TimeUnit
import javax.inject.Inject

@AndroidEntryPoint
class AdultBlockAccessibilityService : AccessibilityService() {

    @Inject lateinit var directBootStore: DirectBootStore
    @Inject lateinit var domainMatcher: DomainMatcher
    @Inject lateinit var antiTamperLedger: AntiTamperLedger
    @Inject lateinit var blockEventDao: BlockEventDao

    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.IO)
    private lateinit var overlay: BlockOverlayController
    private var lastScanMs = 0L
    private var lastActionMs = 0L
    private var lastUrl = ""

    override fun onServiceConnected() {
        super.onServiceConnected()
        directBootStore.accessibilityExpectedRunning = true
        overlay = BlockOverlayController(this) {}
        ProtectionWatchdogService.ensureRunning(this)
    }

    override fun onAccessibilityEvent(event: AccessibilityEvent?) {
        event ?: return
        val pkg = event.packageName?.toString() ?: return
        if (pkg == packageName) return
        val snap = directBootStore.readSnapshot()
        if (!directBootStore.protectionEnabled && !snap.isActive) return
        val root = rootInActiveWindow ?: return

        if (snap.isActive) {
            val eval = antiTamperLedger.evaluateAndCheckpoint()
            if (eval.isLocked) {
                if (snap.blockUltraBatterySaver && UltraBatterySaverGuard.shouldIntercept(pkg, root)) {
                    logEvent("strict_mode", "ultra_battery", pkg)
                    interceptHome("Ultra Battery Saver Blocked", "Locked during Strict Mode (${fmt(eval.remainingMs)} left).")
                    return
                }
                SettingsBypassGuard.evaluate(pkg, event.className?.toString().orEmpty(), root, getString(R.string.app_name), snap.blockAllSettings)?.let {
                    logEvent("strict_mode", "settings", it.name)
                    interceptHome("Strict Mode Active", "Protected setting blocked (${fmt(eval.remainingMs)} left).")
                    return
                }
            }
        }

        val now = SystemClock.elapsedRealtime()
        if (event.eventType == AccessibilityEvent.TYPE_WINDOW_CONTENT_CHANGED && now - lastScanMs < 350L) return
        lastScanMs = now

        if (BrowserUrlExtractor.isKnownBrowser(pkg)) {
            if (snap.blockIncognito && BrowserUrlExtractor.isIncognitoWindow(root, pkg)) {
                logEvent("accessibility", "incognito", pkg)
                block(pkg, "Private Browsing Blocked", "Incognito tabs are disabled by PureGuard.")
                return
            }
            val url = BrowserUrlExtractor.extractUrl(root, pkg)
            if (!url.isNullOrEmpty() && url != lastUrl) {
                lastUrl = url
                when (domainMatcher.matchUrl(url)) {
                    is MatchResult.Allow -> if (snap.enforceSafeSearch) {
                        SafeSearchEnforcer.enforceIfNeeded(url)?.let { redirect(pkg, it); return }
                    }
                    else -> {
                        lastUrl = ""
                        logEvent("accessibility", "domain", pkg)
                        block(pkg, "Content Blocked", "PureGuard blocked this page locally to keep you focused.")
                        return
                    }
                }
            }
        }

        val text = event.text.joinToString(" ").trim()
        if (text.length in 4..240 && domainMatcher.matchText(text) !is MatchResult.Allow) {
            logEvent("accessibility", "keyword", pkg)
            block(null, "Content Blocked", "Explicit content detected locally.")
        }
    }

    private fun block(pkg: String?, title: String, message: String) {
        val now = SystemClock.elapsedRealtime()
        if (now - lastActionMs < 900L) return
        lastActionMs = now
        scope.launch(Dispatchers.Main) {
            if (pkg != null) redirect(pkg, "about:blank") else performGlobalAction(GLOBAL_ACTION_BACK)
            overlay.show(title, message, 3500L)
        }
    }

    private fun interceptHome(title: String, message: String) {
        val now = SystemClock.elapsedRealtime()
        if (now - lastActionMs < 900L) return
        lastActionMs = now
        scope.launch(Dispatchers.Main) {
            performGlobalAction(GLOBAL_ACTION_HOME)
            overlay.show(title, message, 3200L)
        }
    }

    private fun redirect(pkg: String, url: String) {
        val intent = Intent(Intent.ACTION_VIEW, Uri.parse(url)).apply {
            setPackage(pkg); putExtra(Browser.EXTRA_APPLICATION_ID, pkg)
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_SINGLE_TOP)
        }
        runCatching { startActivity(intent) }.onFailure { performGlobalAction(GLOBAL_ACTION_BACK) }
    }

    private fun logEvent(source: String, reason: String, target: String) {
        scope.launch { runCatching { blockEventDao.insertEvent(BlockEventEntity(source = source, reason = reason, targetLabel = target)) } }
    }

    private fun fmt(ms: Long): String = "${TimeUnit.MILLISECONDS.toHours(ms)}h ${TimeUnit.MILLISECONDS.toMinutes(ms) % 60}m"
    override fun onInterrupt() { overlay.dismiss() }
    override fun onDestroy() { overlay.dismiss(); scope.cancel(); super.onDestroy() }
}
