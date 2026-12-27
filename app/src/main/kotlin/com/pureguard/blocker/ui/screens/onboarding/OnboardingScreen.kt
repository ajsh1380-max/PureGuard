package com.pureguard.blocker.ui.screens.onboarding

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.pureguard.blocker.core.oem.OemHelper
import com.pureguard.blocker.ui.components.GlassCard

@Composable
fun OnboardingScreen(
    onGrantAccessibility: () -> Unit,
    onGrantDeviceAdmin: () -> Unit,
    onIgnoreBatteryOptimization: () -> Unit,
    onRequestNotifications: () -> Unit,
    onOpenOemAutoStart: () -> Unit,
    onOpenAppInfoRestricted: () -> Unit,
    onFinish: () -> Unit
) {
    val vendor = OemHelper.detectVendor()
    Column(
        Modifier.fillMaxSize().background(MaterialTheme.colorScheme.background)
            .verticalScroll(rememberScrollState()).padding(20.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        Text("Setup PureGuard", style = MaterialTheme.typography.headlineLarge)
        GlassCard(Modifier.fillMaxWidth()) {
            Text("1. Accessibility Protection Engine", style = MaterialTheme.typography.titleMedium)
            Text("On Android 13+, open App Info → ⋮ → Allow Restricted Settings first if grayed out.", style = MaterialTheme.typography.bodyMedium)
            Spacer(Modifier.height(8.dp))
            Button(onClick = onGrantAccessibility, modifier = Modifier.fillMaxWidth()) { Text("Open Accessibility Settings") }
            Spacer(Modifier.height(6.dp))
            OutlinedButton(onClick = onOpenAppInfoRestricted, modifier = Modifier.fillMaxWidth()) { Text("Open App Info") }
        }
        GlassCard(Modifier.fillMaxWidth()) {
            Text("2. Uninstall Prevention (Device Admin)", style = MaterialTheme.typography.titleMedium)
            Spacer(Modifier.height(8.dp))
            Button(onClick = onGrantDeviceAdmin, modifier = Modifier.fillMaxWidth()) { Text("Enable Uninstall Lock") }
        }
        GlassCard(Modifier.fillMaxWidth()) {
            Text("3. Battery & ${vendor.label}", style = MaterialTheme.typography.titleMedium)
            vendor.steps.forEach { Text("• $it", style = MaterialTheme.typography.bodyMedium) }
            Spacer(Modifier.height(8.dp))
            Button(onClick = onIgnoreBatteryOptimization, modifier = Modifier.fillMaxWidth()) { Text("Disable Battery Optimization") }
            Spacer(Modifier.height(6.dp))
            OutlinedButton(onClick = onOpenOemAutoStart, modifier = Modifier.fillMaxWidth()) { Text("Open ${vendor.label} AutoStart") }
        }
        GlassCard(Modifier.fillMaxWidth()) {
            Text("4. Recovery Alerts (Android 13+)", style = MaterialTheme.typography.titleMedium)
            Spacer(Modifier.height(8.dp))
            Button(onClick = onRequestNotifications, modifier = Modifier.fillMaxWidth()) { Text("Allow Notifications") }
        }
        Button(onClick = onFinish, modifier = Modifier.fillMaxWidth()) { Text("Go to Dashboard") }
    }
}
