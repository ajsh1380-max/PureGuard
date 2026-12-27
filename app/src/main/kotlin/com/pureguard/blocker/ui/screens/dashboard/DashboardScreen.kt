package com.pureguard.blocker.ui.screens.dashboard

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.*
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import com.pureguard.blocker.domain.model.AppTheme
import com.pureguard.blocker.ui.components.*
import java.util.concurrent.TimeUnit

data class DashboardUiState(
    val accessibilityEnabled: Boolean = false,
    val deviceAdminEnabled: Boolean = false,
    val batteryUnrestricted: Boolean = false,
    val notificationsGranted: Boolean = false,
    val externalVpnActive: Boolean = false,
    val localVpnEnabled: Boolean = false,
    val strictModeActive: Boolean = false,
    val strictModeRemainingMs: Long = 0L,
    val strictModeProgress: Float = 0f,
    val blockedToday: Int = 0,
    val blockedWeek: Int = 0,
    val currentTheme: AppTheme = AppTheme.MIDNIGHT_OLED
)

@Composable
fun DashboardScreen(
    state: DashboardUiState,
    onSelectTheme: (AppTheme) -> Unit,
    onOpenStrictMode: () -> Unit,
    onOpenOnboarding: () -> Unit,
    onToggleLocalVpn: () -> Unit
) {
    Column(
        modifier = Modifier.fillMaxSize().background(MaterialTheme.colorScheme.background)
            .verticalScroll(rememberScrollState()).padding(20.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.SpaceBetween) {
            Column {
                Text("PureGuard", style = MaterialTheme.typography.headlineLarge)
                Text(
                    if (state.externalVpnActive) "VPN-proof shield active (external VPN detected)" else "100% local on-device protection",
                    style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.secondary
                )
            }
            IconButton(onClick = onOpenOnboarding) { Icon(Icons.Rounded.Settings, contentDescription = "Setup") }
        }

        GlassCard(Modifier.fillMaxWidth()) {
            Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.fillMaxWidth()) {
                ShieldStatusOrb(active = state.accessibilityEnabled)
                Spacer(Modifier.width(12.dp))
                Column(Modifier.weight(1f)) {
                    Text(if (state.accessibilityEnabled) "Protected" else "Action Needed", style = MaterialTheme.typography.headlineSmall)
                    Spacer(Modifier.height(6.dp))
                    Text(
                        when {
                            state.externalVpnActive -> "Local DNS paused; Accessibility enforcing."
                            state.localVpnEnabled -> "Accessibility + Family DNS active."
                            else -> "Accessibility layer active."
                        },
                        style = MaterialTheme.typography.bodyMedium
                    )
                    Spacer(Modifier.height(10.dp))
                    Button(onClick = onToggleLocalVpn, enabled = !state.externalVpnActive) {
                        Text(if (state.localVpnEnabled) "Stop DNS Layer" else "Enable DNS Layer")
                    }
                }
            }
        }

        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            GlassCard(Modifier.weight(1.1f).clickable(onClick = onOpenStrictMode)) {
                Box(Modifier.fillMaxWidth(), contentAlignment = Alignment.Center) {
                    val h = TimeUnit.MILLISECONDS.toHours(state.strictModeRemainingMs)
                    val m = TimeUnit.MILLISECONDS.toMinutes(state.strictModeRemainingMs) % 60
                    CountdownRing(
                        progress = if (state.strictModeActive) state.strictModeProgress else 0f,
                        centerText = if (state.strictModeActive) "${h}h ${m}m" else "Off",
                        subtitle = if (state.strictModeActive) "Strict Lock" else "Tap to lock"
                    )
                }
            }
            Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                GlassCard(Modifier.fillMaxWidth()) {
                    Text("Today", style = MaterialTheme.typography.labelSmall)
                    Text("${state.blockedToday}", style = MaterialTheme.typography.headlineLarge)
                }
                GlassCard(Modifier.fillMaxWidth()) {
                    Text("This Week", style = MaterialTheme.typography.labelSmall)
                    Text("${state.blockedWeek}", style = MaterialTheme.typography.headlineLarge)
                }
            }
        }

        GlassCard(Modifier.fillMaxWidth()) {
            Text("Permission Health", style = MaterialTheme.typography.titleMedium)
            Spacer(Modifier.height(8.dp))
            HealthRow("Accessibility Engine (VPN-Proof)", state.accessibilityEnabled, true)
            HealthRow("Device Admin Uninstall Lock", state.deviceAdminEnabled, false)
            HealthRow("Battery Optimization Disabled", state.batteryUnrestricted, false)
            HealthRow("Recovery Notifications", state.notificationsGranted, false)
        }

        GlassCard(Modifier.fillMaxWidth()) {
            Text("Appearance (6 Themes)", style = MaterialTheme.typography.titleMedium)
            Spacer(Modifier.height(8.dp))
            Row(Modifier.horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                AppTheme.entries.forEach { t ->
                    FilterChip(selected = state.currentTheme == t, onClick = { onSelectTheme(t) }, label = { Text(t.displayName) })
                }
            }
        }

        Button(onClick = onOpenStrictMode, modifier = Modifier.fillMaxWidth()) {
            Icon(Icons.Rounded.Lock, contentDescription = null)
            Spacer(Modifier.width(8.dp))
            Text(if (state.strictModeActive) "View Strict Mode Lock" else "Activate Strict Mode")
        }
    }
}

@Composable
private fun HealthRow(label: String, ok: Boolean, critical: Boolean) {
    val tint = when { ok -> Color(0xFF10B981); critical -> Color(0xFFEF4444); else -> Color(0xFFF59E0B) }
    val icon = when { ok -> Icons.Rounded.CheckCircle; critical -> Icons.Rounded.Error; else -> Icons.Rounded.Warning }
    Row(Modifier.fillMaxWidth().padding(vertical = 6.dp), verticalAlignment = Alignment.CenterVertically) {
        Box(Modifier.size(10.dp).background(tint, CircleShape))
        Spacer(Modifier.width(10.dp))
        Text(label, style = MaterialTheme.typography.bodyMedium, modifier = Modifier.weight(1f))
        Icon(icon, contentDescription = null, tint = tint, modifier = Modifier.size(20.dp))
    }
}
