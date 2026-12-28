package com.scold.app.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Typography
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp

object ScoldColors {
    val Background = Color(0xFF0A0A0D)
    val Surface = Color(0xFF14141A)
    val SurfaceElevated = Color(0xFF1D1D26)
    val SurfaceBright = Color(0xFF272733)
    val Border = Color(0xFF2B2B38)
    val Crimson = Color(0xFFE50914)
    val CrimsonBright = Color(0xFFFF2D3A)
    val CrimsonSoft = Color(0x33E50914)
    val TextPrimary = Color(0xFFF5F5F7)
    val TextSecondary = Color(0xFFA1A1B0)
    val TextMuted = Color(0xFF6B6B7B)
    val Success = Color(0xFF22C55E)
    val Warning = Color(0xFFF59E0B)
    val Danger = Color(0xFFEF4444)
    val Verified = Color(0xFF38BDF8)
}

private val ScoldColorScheme = darkColorScheme(
    primary = ScoldColors.Crimson,
    onPrimary = Color.White,
    primaryContainer = ScoldColors.CrimsonSoft,
    onPrimaryContainer = Color.White,
    secondary = ScoldColors.TextSecondary,
    onSecondary = Color.Black,
    background = ScoldColors.Background,
    onBackground = ScoldColors.TextPrimary,
    surface = ScoldColors.Surface,
    onSurface = ScoldColors.TextPrimary,
    surfaceVariant = ScoldColors.SurfaceElevated,
    onSurfaceVariant = ScoldColors.TextSecondary,
    outline = ScoldColors.Border,
    error = ScoldColors.Danger,
    onError = Color.White
)

private val ScoldTypography = Typography(
    displaySmall = TextStyle(
        fontSize = 30.sp,
        fontWeight = FontWeight.Black,
        letterSpacing = (-0.8).sp,
        lineHeight = 34.sp,
        color = ScoldColors.TextPrimary
    ),
    headlineMedium = TextStyle(
        fontSize = 22.sp,
        fontWeight = FontWeight.Bold,
        letterSpacing = (-0.4).sp,
        lineHeight = 28.sp,
        color = ScoldColors.TextPrimary
    ),
    titleLarge = TextStyle(
        fontSize = 18.sp,
        fontWeight = FontWeight.Bold,
        letterSpacing = (-0.2).sp,
        color = ScoldColors.TextPrimary
    ),
    titleMedium = TextStyle(
        fontSize = 15.sp,
        fontWeight = FontWeight.SemiBold,
        color = ScoldColors.TextPrimary
    ),
    bodyMedium = TextStyle(
        fontSize = 14.sp,
        fontWeight = FontWeight.Normal,
        lineHeight = 20.sp,
        color = ScoldColors.TextSecondary
    ),
    bodySmall = TextStyle(
        fontSize = 12.sp,
        fontWeight = FontWeight.Normal,
        lineHeight = 16.sp,
        color = ScoldColors.TextMuted
    ),
    labelMedium = TextStyle(
        fontSize = 12.sp,
        fontWeight = FontWeight.SemiBold,
        letterSpacing = 0.2.sp,
        color = ScoldColors.TextPrimary
    ),
    labelSmall = TextStyle(
        fontSize = 10.sp,
        fontWeight = FontWeight.Bold,
        letterSpacing = 0.4.sp,
        color = ScoldColors.TextSecondary
    )
)

@Composable
fun ScoldTheme(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = ScoldColorScheme,
        typography = ScoldTypography,
        content = content
    )
}
