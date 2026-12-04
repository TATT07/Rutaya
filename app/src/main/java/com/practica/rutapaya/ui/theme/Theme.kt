package com.practica.rutapaya.ui.theme

import android.app.Activity
import android.os.Build
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.dynamicDarkColorScheme
import androidx.compose.material3.dynamicLightColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.SideEffect
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.unit.Density
import androidx.core.view.WindowCompat

private val DarkColorScheme = darkColorScheme(
    primary = Color(0xFF00E5FF),
    onPrimary = Color(0xFF002B33),
    primaryContainer = Color(0xFF003844),
    onPrimaryContainer = Color(0xFF80F3FF),
    secondary = Color(0xFFFF4081),
    onSecondary = Color(0xFFFFFFFF),
    secondaryContainer = Color(0xFF5C0028),
    onSecondaryContainer = Color(0xFFFFD8E4),
    tertiary = Color(0xFF10B981),
    onTertiary = Color(0xFF003824),
    tertiaryContainer = Color(0xFF005236),
    onTertiaryContainer = Color(0xFF6FFBBE),
    background = Color(0xFF0A0E17),
    surface = Color(0xFF121824),
    onBackground = Color(0xFFF1F5F9),
    onSurface = Color(0xFFF1F5F9),
    surfaceVariant = Color(0xFF1E293B),
    onSurfaceVariant = Color(0xFF94A3B8),
    outline = Color(0xFF334155),
    outlineVariant = Color(0xFF1E293B)
)

private val LightColorScheme = lightColorScheme(
    primary = Color(0xFF0284C7),
    onPrimary = Color(0xFFFFFFFF),
    primaryContainer = Color(0xFFE0F2FE),
    onPrimaryContainer = Color(0xFF0369A1),
    secondary = Color(0xFFF43F5E),
    onSecondary = Color(0xFFFFFFFF),
    secondaryContainer = Color(0xFFFFE4E6),
    onSecondaryContainer = Color(0xFF9F1239),
    tertiary = Color(0xFF059669),
    onTertiary = Color(0xFFFFFFFF),
    tertiaryContainer = Color(0xFFD1FAE5),
    onTertiaryContainer = Color(0xFF065F46),
    background = Color(0xFFF1F5F9),
    surface = Color(0xFFFFFFFF),
    onBackground = Color(0xFF0F172A),
    onSurface = Color(0xFF0F172A),
    surfaceVariant = Color(0xFFF1F5F9),
    onSurfaceVariant = Color(0xFF64748B),
    outline = Color(0xFFCBD5E1),
    outlineVariant = Color(0xFFE2E8F0)
)

private val HighContrastColorScheme = darkColorScheme(
    primary = Color(0xFFFFEA00), // Amarillo puro de alto contraste
    onPrimary = Color(0xFF000000), // Negro puro
    primaryContainer = Color(0xFFFFD600),
    onPrimaryContainer = Color(0xFF000000),
    secondary = Color(0xFF00E5FF), // Cyan brillante
    onSecondary = Color(0xFF000000),
    secondaryContainer = Color(0xFF00B0FF),
    onSecondaryContainer = Color(0xFF000000),
    tertiary = Color(0xFFFFFFFF),
    onTertiary = Color(0xFF000000),
    background = Color(0xFF000000), // Fondo negro absoluto para baja visión
    surface = Color(0xFF000000),
    onBackground = Color(0xFFFFFFFF),
    onSurface = Color(0xFFFFFFFF),
    surfaceVariant = Color(0xFF121212),
    onSurfaceVariant = Color(0xFFFFEA00),
    outline = Color(0xFFFFEA00),
    outlineVariant = Color(0xFFFFFFFF)
)

private val ColorblindColorScheme = lightColorScheme(
    primary = Color(0xFF1D4ED8), // Azul Cobalto accesible (deuteranopía / protanopía)
    onPrimary = Color(0xFFFFFFFF),
    primaryContainer = Color(0xFFDBEAFE),
    onPrimaryContainer = Color(0xFF1E40AF),
    secondary = Color(0xFFD97706), // Ámbar / Dorado intenso
    onSecondary = Color(0xFFFFFFFF),
    secondaryContainer = Color(0xFFFEF3C7),
    onSecondaryContainer = Color(0xFF92400E),
    tertiary = Color(0xFF0284C7),
    onTertiary = Color(0xFFFFFFFF),
    background = Color(0xFFF1F5F9),
    surface = Color(0xFFFFFFFF),
    onBackground = Color(0xFF0F172A),
    onSurface = Color(0xFF0F172A),
    surfaceVariant = Color(0xFFE2E8F0),
    onSurfaceVariant = Color(0xFF334155),
    outline = Color(0xFF1D4ED8),
    outlineVariant = Color(0xFF93C5FD)
)

@Composable
fun RutaPayaTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    accessibilityMode: com.practica.rutapaya.ui.accessibility.ColorAccessibilityMode = com.practica.rutapaya.ui.accessibility.ColorAccessibilityMode.STANDARD,
    fontScaleMultiplier: Float = 1.0f,
    dynamicColor: Boolean = false,
    content: @Composable () -> Unit
) {
    val colorScheme = when (accessibilityMode) {
        com.practica.rutapaya.ui.accessibility.ColorAccessibilityMode.HIGH_CONTRAST -> HighContrastColorScheme
        com.practica.rutapaya.ui.accessibility.ColorAccessibilityMode.COLORBLIND_SAFE -> ColorblindColorScheme
        com.practica.rutapaya.ui.accessibility.ColorAccessibilityMode.STANDARD -> if (darkTheme) DarkColorScheme else LightColorScheme
    }

    val view = LocalView.current
    if (!view.isInEditMode) {
        SideEffect {
            val window = (view.context as Activity).window
            window.statusBarColor = android.graphics.Color.TRANSPARENT
            window.navigationBarColor = android.graphics.Color.TRANSPARENT
            val insetsController = WindowCompat.getInsetsController(window, view)
            val isLightBar = accessibilityMode != com.practica.rutapaya.ui.accessibility.ColorAccessibilityMode.HIGH_CONTRAST && !darkTheme
            insetsController.isAppearanceLightStatusBars = isLightBar
            insetsController.isAppearanceLightNavigationBars = isLightBar
        }
    }

    val currentDensity = LocalDensity.current
    CompositionLocalProvider(
        LocalDensity provides Density(
            density = currentDensity.density,
            fontScale = currentDensity.fontScale * fontScaleMultiplier
        )
    ) {
        MaterialTheme(
            colorScheme = colorScheme,
            content = content
        )
    }
}
