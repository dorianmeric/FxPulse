package com.fxpulse.converter.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.unit.Density

// Brand palette matching the FxPulse navy & emerald geometric logo.
val NavyPrimary = Color(0xFF0F2544)
val NavyContainer = Color(0xFFE3ECF8)
val EmeraldSecondary = Color(0xFF059669)
val EmeraldContainer = Color(0xFFD1FAE5)
val SurfaceLight = Color(0xFFF8FAFC)
val SurfaceDark = Color(0xFF0B1120)
val CardDark = Color(0xFF151E32)

private val LightColorScheme = lightColorScheme(
    primary = NavyPrimary,
    onPrimary = Color.White,
    primaryContainer = NavyContainer,
    onPrimaryContainer = NavyPrimary,
    secondary = EmeraldSecondary,
    onSecondary = Color.White,
    secondaryContainer = EmeraldContainer,
    onSecondaryContainer = Color(0xFF064E3B),
    background = SurfaceLight,
    surface = Color.White
)

private val DarkColorScheme = darkColorScheme(
    primary = Color(0xFF60A5FA),
    onPrimary = Color(0xFF0F172A),
    primaryContainer = Color(0xFF1E3A5F),
    onPrimaryContainer = Color(0xFFDBEAFE),
    secondary = Color(0xFF34D399),
    onSecondary = Color(0xFF022C22),
    secondaryContainer = Color(0xFF065F46),
    onSecondaryContainer = Color(0xFFD1FAE5),
    background = SurfaceDark,
    surface = CardDark
)

/**
 * Top-level Material 3 theme wrapper for FxPulse.
 *
 * @param darkTheme uses the dark scheme when true, the light scheme otherwise.
 * @param fontScale multiplies every `sp` size in the app, which scales all text at once.
 */
@Composable
fun FxPulseTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    fontScale: Float = 1f,
    content: @Composable () -> Unit
) {
    val colorScheme = if (darkTheme) DarkColorScheme else LightColorScheme
    val deviceDensity = LocalDensity.current

    CompositionLocalProvider(
        LocalDensity provides Density(
            density = deviceDensity.density,
            fontScale = deviceDensity.fontScale * fontScale
        )
    ) {
        MaterialTheme(
            colorScheme = colorScheme,
            content = content
        )
    }
}
