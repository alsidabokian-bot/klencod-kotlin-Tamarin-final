package com.tamarin.app.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.unit.LayoutDirection

enum class ThemeMode { SYSTEM, LIGHT, DARK }

/**
 * تفضيل المظهر الحالي.
 * ملاحظة: الحفظ الدائم عبر DataStore سيُضاف في المرحلة السادسة.
 */
object ThemePreference {
    var mode: ThemeMode by mutableStateOf(ThemeMode.SYSTEM)
}

private val DarkColors = darkColorScheme(
    primary = Cyan400,
    onPrimary = Navy900,
    secondary = Cyan600,
    onSecondary = Navy900,
    background = Navy900,
    onBackground = Ice50,
    surface = Navy800,
    onSurface = Ice50,
    surfaceVariant = Navy700,
    onSurfaceVariant = Steel300,
    outline = Steel500
)

private val LightColors = lightColorScheme(
    primary = Blue700,
    onPrimary = Color.White,
    secondary = Cyan600,
    onSecondary = Color.White,
    background = Ice50,
    onBackground = Navy900,
    surface = Color.White,
    onSurface = Navy900,
    surfaceVariant = Ice100,
    onSurfaceVariant = Steel700,
    outline = Steel500
)

@Composable
fun TamarinTheme(content: @Composable () -> Unit) {
    val darkTheme = when (ThemePreference.mode) {
        ThemeMode.SYSTEM -> isSystemInDarkTheme()
        ThemeMode.LIGHT -> false
        ThemeMode.DARK -> true
    }

    MaterialTheme(colorScheme = if (darkTheme) DarkColors else LightColors) {
        CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
            content()
        }
    }
}
