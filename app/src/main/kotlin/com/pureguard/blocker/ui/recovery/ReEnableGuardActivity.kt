package com.pureguard.blocker.ui.recovery

import android.content.Intent
import android.os.Bundle
import android.provider.Settings
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.pureguard.blocker.domain.model.AppTheme
import com.pureguard.blocker.ui.theme.PureGuardTheme

class ReEnableGuardActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            PureGuardTheme(AppTheme.CRIMSON_GUARD) {
                Column(
                    Modifier.fillMaxSize().background(MaterialTheme.colorScheme.background).padding(28.dp),
                    verticalArrangement = Arrangement.Center, horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text("Protection Interrupted", style = MaterialTheme.typography.headlineLarge)
                    Spacer(Modifier.height(12.dp))
                    Text("Re-enable PureGuard Accessibility protection to resume safeguarding.", style = MaterialTheme.typography.bodyMedium)
                    Spacer(Modifier.height(24.dp))
                    Button(onClick = { startActivity(Intent(Settings.ACTION_ACCESSIBILITY_SETTINGS)); finish() }, modifier = Modifier.fillMaxWidth()) {
                        Text("Re-enable Accessibility")
                    }
                }
            }
        }
    }
}
