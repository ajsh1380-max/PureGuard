package com.pureguard.blocker.ui

import android.Manifest
import android.accessibilityservice.AccessibilityServiceInfo
import android.app.admin.DevicePolicyManager
import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.net.Uri
import android.net.VpnService
import android.os.Build
import android.os.Bundle
import android.os.PowerManager
import android.provider.Settings
import android.view.accessibility.AccessibilityManager
import androidx.activity.ComponentActivity
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.material3.Surface
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.core.content.ContextCompat
import com.pureguard.blocker.core.oem.OemHelper
import com.pureguard.blocker.core.security.AntiTamperLedger
import com.pureguard.blocker.data.local.datastore.AppPreferences
import com.pureguard.blocker.data.local.datastore.DirectBootStore
import com.pureguard.blocker.data.local.db.dao.BlockEventDao
import com.pureguard.blocker.data.local.seed.DefaultBlocklistSeeder
import com.pureguard.blocker.domain.model.AppTheme
import com.pureguard.blocker.receiver.StrictModeDeviceAdminReceiver
import com.pureguard.blocker.service.accessibility.AdultBlockAccessibilityService
import com.pureguard.blocker.service.vpn.ExternalVpnMonitor
import com.pureguard.blocker.service.vpn.LocalDnsVpnService
import com.pureguard.blocker.service.watchdog.ProtectionWatchdogService
import com.pureguard.blocker.ui.screens.dashboard.DashboardScreen
import com.pureguard.blocker.ui.screens.dashboard.DashboardUiState
import com.pureguard.blocker.ui.screens.onboarding.OnboardingScreen
import com.pureguard.blocker.ui.screens.strictmode.StrictModeScreen
import com.pureguard.blocker.ui.theme.PureGuardTheme
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import java.util.concurrent.TimeUnit
import javax.inject.Inject

private enum class ScreenRoute { DASHBOARD, ONBOARDING, STRICT_MODE }

@AndroidEntryPoint
class MainActivity : ComponentActivity() {
    @Inject lateinit var appPreferences: AppPreferences
    @Inject lateinit var directBootStore: DirectBootStore
    @Inject lateinit var antiTamperLedger: AntiTamperLedger
    @Inject lateinit var externalVpnMonitor: ExternalVpnMonitor
    @Inject lateinit var blockEventDao: BlockEventDao
    @Inject lateinit var seeder: DefaultBlocklistSeeder

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        externalVpnMonitor.startMonitoring()

        setContent {
            val scope = rememberCoroutineScope()
            val theme by appPreferences.selectedTheme.collectAsState(initial = AppTheme.MIDNIGHT_OLED)
            val onboardingDone by appPreferences.onboardingCompleted.collectAsState(initial = false)
            val extVpn by externalVpnMonitor.externalVpnActive.collectAsState()
            val snap by directBootStore.snapshotFlow.collectAsState()

            val dayAgo = remember { System.currentTimeMillis() - TimeUnit.DAYS.toMillis(1) }
            val weekAgo = remember { System.currentTimeMillis() - TimeUnit.DAYS.toMillis(7) }
            val todayCount by blockEventDao.observeCountSince(dayAgo).collectAsState(initial = 0)
            val weekCount by blockEventDao.observeCountSince(weekAgo).collectAsState(initial = 0)

            var route by remember(onboardingDone) { mutableStateOf(if (onboardingDone) ScreenRoute.DASHBOARD else ScreenRoute.ONBOARDING) }
            var remainingMs by remember { mutableLongStateOf(0L) }
            var tamper by remember { mutableStateOf(false) }

            val notifLauncher = rememberLauncherForActivityResult(ActivityResultContracts.RequestPermission()) {}
            val vpnLauncher = rememberLauncherForActivityResult(ActivityResultContracts.StartActivityForResult()) {
                if (it.resultCode == RESULT_OK) ContextCompat.startForegroundService(this, Intent(this, LocalDnsVpnService::class.java))
            }

            LaunchedEffect(Unit) {
                seeder.seedAndHydrateMatcher()
                ProtectionWatchdogService.ensureRunning(this@MainActivity)
                while (true) {
                    val eval = antiTamperLedger.evaluateAndCheckpoint()
                    remainingMs = eval.remainingMs
                    tamper = eval.tamperDetected
                    delay(5_000L)
                }
            }

            val totalMs = (snap.targetEndUtcMs - snap.startUtcMs).coerceAtLeast(1L)
            val state = DashboardUiState(
                accessibilityEnabled = isA11yActive(),
                deviceAdminEnabled = isAdminActive(),
                batteryUnrestricted = isIgnoringBattery(),
                notificationsGranted = isNotifGranted(),
                externalVpnActive = extVpn,
                localVpnEnabled = directBootStore.localVpnFilterEnabled,
                strictModeActive = snap.isActive,
                strictModeRemainingMs = remainingMs,
                strictModeProgress = (remainingMs.toFloat() / totalMs.toFloat()).coerceIn(0f, 1f),
                blockedToday = todayCount,
                blockedWeek = weekCount,
                currentTheme = theme
            )

            PureGuardTheme(theme) {
                Surface(modifier = Modifier.safeDrawingPadding()) {
                    when (route) {
                        ScreenRoute.ONBOARDING -> OnboardingScreen(
                            onGrantAccessibility = { startActivity(Intent(Settings.ACTION_ACCESSIBILITY_SETTINGS)) },
                            onGrantDeviceAdmin = {
                                val intent = Intent(DevicePolicyManager.ACTION_ADD_DEVICE_ADMIN).apply {
                                    putExtra(DevicePolicyManager.EXTRA_DEVICE_ADMIN, ComponentName(this@MainActivity, StrictModeDeviceAdminReceiver::class.java))
                                    putExtra(DevicePolicyManager.EXTRA_ADD_EXPLANATION, "Prevents uninstall while Strict Mode is locked.")
                                }
                                startActivity(intent)
                            },
                            onIgnoreBatteryOptimization = {
                                runCatching { startActivity(Intent(Settings.ACTION_REQUEST_IGNORE_BATTERY_OPTIMIZATIONS, Uri.parse("package:$packageName"))) }
                            },
                            onRequestNotifications = {
                                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) notifLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
                            },
                            onOpenOemAutoStart = { OemHelper.openAutoStartOrBatterySettings(this) },
                            onOpenAppInfoRestricted = { OemHelper.openAppInfo(this) },
                            onFinish = { scope.launch { appPreferences.setOnboardingCompleted(true) }; route = ScreenRoute.DASHBOARD }
                        )
                        ScreenRoute.STRICT_MODE -> StrictModeScreen(
                            isLocked = snap.isActive,
                            remainingLabel = "${TimeUnit.MILLISECONDS.toHours(remainingMs)}h ${TimeUnit.MILLISECONDS.toMinutes(remainingMs) % 60}m",
                            tamperFlagged = tamper,
                            onActivate = { dur, blockAll, incog, safe, ubs, pass, cool ->
                                antiTamperLedger.activateStrictMode(dur, blockAll, incog, safe, ubs, pass, cool)
                                ProtectionWatchdogService.ensureRunning(this)
                                route = ScreenRoute.DASHBOARD
                            },
                            onAttemptUnlock = { if (antiTamperLedger.tryEmergencyUnlockWithPassphrase(it)) route = ScreenRoute.DASHBOARD },
                            onBack = { route = ScreenRoute.DASHBOARD }
                        )
                        ScreenRoute.DASHBOARD -> DashboardScreen(
                            state = state,
                            onSelectTheme = { scope.launch { appPreferences.setTheme(it) } },
                            onOpenStrictMode = { route = ScreenRoute.STRICT_MODE },
                            onOpenOnboarding = { route = ScreenRoute.ONBOARDING },
                            onToggleLocalVpn = {
                                if (directBootStore.localVpnFilterEnabled) {
                                    startService(Intent(this, LocalDnsVpnService::class.java).setAction(LocalDnsVpnService.ACTION_STOP))
                                } else {
                                    val prep = VpnService.prepare(this)
                                    if (prep != null) vpnLauncher.launch(prep)
                                    else ContextCompat.startForegroundService(this, Intent(this, LocalDnsVpnService::class.java))
                                }
                            }
                        )
                    }
                }
            }
        }
    }

    override fun onDestroy() { externalVpnMonitor.stopMonitoring(); super.onDestroy() }
    private fun isA11yActive(): Boolean {
        val am = getSystemService(Context.ACCESSIBILITY_SERVICE) as AccessibilityManager
        val t = AdultBlockAccessibilityService::class.java.name
        return am.getEnabledAccessibilityServiceList(AccessibilityServiceInfo.FEEDBACK_ALL_MASK).any { it.resolveInfo.serviceInfo.packageName == packageName && it.resolveInfo.serviceInfo.name == t }
    }
    private fun isAdminActive(): Boolean = (getSystemService(Context.DEVICE_POLICY_SERVICE) as DevicePolicyManager).isAdminActive(ComponentName(this, StrictModeDeviceAdminReceiver::class.java))
    private fun isIgnoringBattery(): Boolean = (getSystemService(Context.POWER_SERVICE) as PowerManager).isIgnoringBatteryOptimizations(packageName)
    private fun isNotifGranted(): Boolean = Build.VERSION.SDK_INT < Build.VERSION_CODES.TIRAMISU || ContextCompat.checkSelfPermission(this, Manifest.permission.POST_NOTIFICATIONS) == PackageManager.PERMISSION_GRANTED
}
