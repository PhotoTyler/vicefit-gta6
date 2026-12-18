package com.vicefit.app.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

// Exact GTA 6 Fitness App Matte Charcoal / Slate Palette from screenshot
val GtaAppBg = Color(0xFF141619)
val GtaRowCardBg = Color(0xFF1D2025)
val GtaSubCardBg = Color(0xFF181B20)
val GtaCardBorder = Color(0xFF2D3139)
val GtaRingTrack = Color(0xFF323640)

// Exact GTA 6 Attribute Accents:
// Strength = Soft Pink/Coral Heart, Cardio = Mint/Teal Bolt, Focus = Lavender/Purple Ring, Healthy = Mint Green
val GtaStrengthPink = Color(0xFFE86A92)
val GtaCardioMint = Color(0xFF56D4A0)
val GtaFocusLavender = Color(0xFF8B7AE8)
val GtaHealthyGreen = Color(0xFF63D99B)
val GtaGoldAccent = Color(0xFFE5B55C)

val GtaTextPrimary = Color(0xFFF0F2F5)
val GtaTextSecondary = Color(0xFF8E95A2)

private val GtaDarkScheme = darkColorScheme(
    primary = GtaStrengthPink,
    onPrimary = Color.White,
    secondary = GtaCardioMint,
    onSecondary = GtaAppBg,
    tertiary = GtaFocusLavender,
    background = GtaAppBg,
    onBackground = GtaTextPrimary,
    surface = GtaRowCardBg,
    onSurface = GtaTextPrimary,
    surfaceVariant = GtaSubCardBg,
    onSurfaceVariant = GtaTextSecondary
)

@Composable
fun ViceFitTheme(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = GtaDarkScheme,
        content = content
    )
}
