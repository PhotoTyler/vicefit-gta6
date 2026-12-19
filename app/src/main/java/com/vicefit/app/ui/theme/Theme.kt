package com.vicefit.app.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Typography
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp

// Authentic GTA 6 Smartphone Fitness App Dark Slate / Obsidian Palette
val GtaAppBg = Color(0xFF0E1014)
val GtaHeaderBg = Color(0xFF12151B)
val GtaRowCardBg = Color(0xFF191D24)
val GtaCardElevated = Color(0xFF212630)
val GtaSubCardBg = Color(0xFF13161C)
val GtaCardBorder = Color(0xFF292E39)
val GtaCardBorderBright = Color(0xFF3B4352)
val GtaRingTrack = Color(0xFF2D323E)

// Authentic GTA 6 Fitness Attribute Accents
val GtaStrengthPink = Color(0xFFE86A92)
val GtaStrengthGlow = Color(0xFFFF4D88)
val GtaCardioMint = Color(0xFF56D4A0)
val GtaCardioGlow = Color(0xFF2AE89A)
val GtaFocusLavender = Color(0xFF9382F5)
val GtaHealthyGreen = Color(0xFF63D99B)
val GtaTiredRed = Color(0xFFFF5A6E)
val GtaGoldAccent = Color(0xFFEBC066)
val GtaCyanAccent = Color(0xFF56C8E8)

val GtaTextPrimary = Color(0xFFF3F5F8)
val GtaTextSecondary = Color(0xFF8E96A5)
val GtaTextMuted = Color(0xFF5E6574)

private val GtaDarkScheme = darkColorScheme(
    primary = GtaStrengthPink,
    onPrimary = Color.White,
    secondary = GtaCardioMint,
    onSecondary = GtaAppBg,
    tertiary = GtaFocusLavender,
    onTertiary = Color.White,
    background = GtaAppBg,
    onBackground = GtaTextPrimary,
    surface = GtaRowCardBg,
    onSurface = GtaTextPrimary,
    surfaceVariant = GtaSubCardBg,
    onSurfaceVariant = GtaTextSecondary,
    outline = GtaCardBorder,
    error = GtaTiredRed
)

private val GtaTypography = Typography(
    headlineMedium = TextStyle(
        fontWeight = FontWeight.Bold,
        fontSize = 22.sp,
        letterSpacing = (-0.3).sp,
        color = GtaTextPrimary
    ),
    titleLarge = TextStyle(
        fontWeight = FontWeight.Bold,
        fontSize = 18.sp,
        letterSpacing = (-0.2).sp,
        color = GtaTextPrimary
    ),
    titleMedium = TextStyle(
        fontWeight = FontWeight.SemiBold,
        fontSize = 16.sp,
        letterSpacing = (-0.1).sp,
        color = GtaTextPrimary
    ),
    bodyMedium = TextStyle(
        fontWeight = FontWeight.Normal,
        fontSize = 13.sp,
        lineHeight = 18.sp,
        color = GtaTextSecondary
    ),
    labelMedium = TextStyle(
        fontWeight = FontWeight.Bold,
        fontSize = 11.sp,
        letterSpacing = 0.6.sp,
        color = GtaTextSecondary
    )
)

@Composable
fun ViceFitTheme(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = GtaDarkScheme,
        typography = GtaTypography,
        content = content
    )
}
