package com.pureguard.blocker.ui.screens.strictmode

import androidx.compose.foundation.background
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.unit.dp
import com.pureguard.blocker.ui.components.GlassCard

@Composable
fun StrictModeScreen(
    isLocked: Boolean,
    remainingLabel: String,
    tamperFlagged: Boolean,
    onActivate: (Long, Boolean, Boolean, Boolean, Boolean, String?, Int) -> Unit,
    onAttemptUnlock: (String) -> Unit,
    onBack: () -> Unit
) {
    var hours by remember { mutableIntStateOf(24) }
    var blockAllSettings by remember { mutableStateOf(false) }
    var blockIncognito by remember { mutableStateOf(true) }
    var safeSearch by remember { mutableStateOf(true) }
    var blockUbs by remember { mutableStateOf(true) }
    var passphrase by remember { mutableStateOf("") }
    var unlockInput by remember { mutableStateOf("") }

    Column(
        Modifier.fillMaxSize().background(MaterialTheme.colorScheme.background)
            .verticalScroll(rememberScrollState()).padding(20.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        Text("Strict Mode Lock", style = MaterialTheme.typography.headlineLarge)
        if (isLocked) {
            GlassCard(Modifier.fillMaxWidth()) {
                Text("Locked — $remainingLabel left", style = MaterialTheme.typography.headlineSmall)
                if (tamperFlagged) Text("Clock rollback detected. Lock remains engaged.", color = MaterialTheme.colorScheme.error)
                Spacer(Modifier.height(10.dp))
                OutlinedTextField(unlockInput, { unlockInput = it }, label = { Text("Accountability passphrase") }, visualTransformation = PasswordVisualTransformation(), modifier = Modifier.fillMaxWidth())
                Spacer(Modifier.height(8.dp))
                Button(onClick = { onAttemptUnlock(unlockInput) }, modifier = Modifier.fillMaxWidth()) { Text("Request Early Unlock") }
            }
        } else {
            GlassCard(Modifier.fillMaxWidth()) {
                Text("Duration", style = MaterialTheme.typography.titleMedium)
                Spacer(Modifier.height(8.dp))
                Row(Modifier.horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    listOf(6 to "6h", 24 to "1d", 72 to "3d", 168 to "7d", 720 to "30d").forEach { (h, lbl) ->
                        FilterChip(selected = hours == h, onClick = { hours = h }, label = { Text(lbl) })
                    }
                }
            }
            GlassCard(Modifier.fillMaxWidth()) {
                ToggleRow("Block Ultra Battery Saver", blockUbs) { blockUbs = it }
                ToggleRow("Block Incognito Tabs", blockIncognito) { blockIncognito = it }
                ToggleRow("Enforce SafeSearch", safeSearch) { safeSearch = it }
                ToggleRow("Restrict Settings (keep Wi-Fi/BT)", blockAllSettings) { blockAllSettings = it }
            }
            GlassCard(Modifier.fillMaxWidth()) {
                OutlinedTextField(passphrase, { passphrase = it }, label = { Text("Optional passphrase") }, visualTransformation = PasswordVisualTransformation(), modifier = Modifier.fillMaxWidth())
            }
            Button(onClick = { onActivate(hours * 3_600_000L, blockAllSettings, blockIncognito, safeSearch, blockUbs, passphrase.ifBlank { null }, 15) }, modifier = Modifier.fillMaxWidth()) {
                Text("Lock Now")
            }
        }
        OutlinedButton(onClick = onBack, modifier = Modifier.fillMaxWidth()) { Text("Back to Dashboard") }
    }
}

@Composable
private fun ToggleRow(label: String, checked: Boolean, onChange: (Boolean) -> Unit) {
    Row(Modifier.fillMaxWidth().padding(vertical = 4.dp), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.SpaceBetween) {
        Text(label, style = MaterialTheme.typography.bodyMedium)
        Switch(checked = checked, onCheckedChange = onChange)
    }
}
