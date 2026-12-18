package com.vicefit.app.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

val GtaPhoneBg = Color(0xFF0C0E14)
val GtaCardBg = Color(0xFF161A24)
val GtaCardElevated = Color(0xFF1E2433)
val GtaCardBorder = Color(0xFF2B3347)

val GtaStrengthPink = Color(0xFFFF3B8D)
val GtaCardioGreen = Color(0xFF27F29C)
val GtaFocusPurple = Color(0xFFA855F7)
val GtaNutritionGold = Color(0xFFFFB020)

val GtaTextPrimary = Color(0xFFF5F7FA)
val GtaTextSecondary = Color(0xFF98A2B8)
val GtaMeterTrack = Color(0xFF262D3D)

private val GtaDarkScheme = darkColorScheme(
    primary = GtaStrengthPink,
    onPrimary = Color.White,
    secondary = GtaCardioGreen,
    onSecondary = GtaPhoneBg,
    tertiary = GtaFocusPurple,
    background = GtaPhoneBg,
    onBackground = GtaTextPrimary,
    surface = GtaCardBg,
    onSurface = GtaTextPrimary,
    surfaceVariant = GtaCardElevated,
    onSurfaceVariant = GtaTextSecondary
)

@Composable
fun ViceFitTheme(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = GtaDarkScheme,
        content = content
    )
}
