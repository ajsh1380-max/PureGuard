package com.pureguard.blocker.ui.theme

import android.os.Build
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Typography
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.dynamicDarkColorScheme
import androidx.compose.material3.dynamicLightColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp
import com.pureguard.blocker.domain.model.AppTheme

private val Midnight = darkColorScheme(primary = Color(0xFF6366F1), secondary = Color(0xFF10B981), background = Color(0xFF000000), surface = Color(0xFF0B0F1A), surfaceVariant = Color(0xFF141B2D))
private val Ocean = darkColorScheme(primary = Color(0xFF06B6D4), secondary = Color(0xFF14B8A6), background = Color(0xFF04141C), surface = Color(0xFF08202B), surfaceVariant = Color(0xFF0E2F3E))
private val WarmLight = lightColorScheme(primary = Color(0xFF3F51B5), secondary = Color(0xFF0D9488), background = Color(0xFFFAF8F5), surface = Color(0xFFFFFFFF), surfaceVariant = Color(0xFFF2ECE4))
private val Crimson = darkColorScheme(primary = Color(0xFFF43F5E), secondary = Color(0xFFF59E0B), background = Color(0xFF110D10), surface = Color(0xFF1C1519), surfaceVariant = Color(0xFF2A1E24))
private val Forest = darkColorScheme(primary = Color(0xFF84CC16), secondary = Color(0xFF4ADE80), background = Color(0xFF0B130E), surface = Color(0xFF122017), surfaceVariant = Color(0xFF1B3023))

private val PureGuardTypography = Typography(
    headlineLarge = TextStyle(fontSize = 30.sp, fontWeight = FontWeight.Bold),
    headlineSmall = TextStyle(fontSize = 22.sp, fontWeight = FontWeight.SemiBold),
    titleMedium = TextStyle(fontSize = 16.sp, fontWeight = FontWeight.SemiBold),
    bodyMedium = TextStyle(fontSize = 14.sp, lineHeight = 20.sp),
    labelSmall = TextStyle(fontSize = 11.sp, fontWeight = FontWeight.Medium)
)

@Composable
fun PureGuardTheme(appTheme: AppTheme, content: @Composable () -> Unit) {
    val ctx = LocalContext.current
    val dark = isSystemInDarkTheme()
    val scheme = when (appTheme) {
        AppTheme.DYNAMIC -> if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) { if (dark) dynamicDarkColorScheme(ctx) else dynamicLightColorScheme(ctx) } else { if (dark) Midnight else WarmLight }
        AppTheme.MIDNIGHT_OLED -> Midnight
        AppTheme.OCEAN_CALM -> Ocean
        AppTheme.WARM_LIGHT -> WarmLight
        AppTheme.CRIMSON_GUARD -> Crimson
        AppTheme.FOREST_FOCUS -> Forest
    }
    MaterialTheme(colorScheme = scheme, typography = PureGuardTypography, content = content)
}
