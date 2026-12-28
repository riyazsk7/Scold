package com.scold.app.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Typography
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp

/**
 * Nuvio-inspired dark obsidian cinematic design system.
 * Keeps `Crimson` / `CrimsonBright` / `CrimsonSoft` property names for backward compatibility
 * while driving live accent switching across 6 curated palettes.
 */
object ScoldColors {
    val Background = Color(0xFF07080B)
    val Surface = Color(0xFF0F1117)
    val SurfaceElevated = Color(0xFF161922)
    val SurfaceBright = Color(0xFF202431)
    val GlassSurface = Color(0xCC11131A)
    val GlassSurfaceLight = Color(0x22FFFFFF)
    val GlassBorder = Color(0x22FFFFFF)
    val GlassBorderStrong = Color(0x38FFFFFF)
    val Border = Color(0xFF222634)

    var Crimson by mutableStateOf(Color(0xFF38BDF8))
        private set
    var CrimsonBright by mutableStateOf(Color(0xFF7DD3FC))
        private set
    var CrimsonSoft by mutableStateOf(Color(0x2E38BDF8))
        private set
    var AccentEnd by mutableStateOf(Color(0xFF6366F1))
        private set

    val AccentBrush: Brush
        get() = Brush.linearGradient(listOf(Crimson, AccentEnd))

    val GlassEdgeBrush: Brush
        get() = Brush.verticalGradient(
            listOf(
                Color.White.copy(alpha = 0.22f),
                Color.White.copy(alpha = 0.06f)
            )
        )

    val TextPrimary = Color(0xFFF5F7FA)
    val TextSecondary = Color(0xFFA6AEBE)
    val TextMuted = Color(0xFF6E7687)
    val Success = Color(0xFF34D399)
    val Warning = Color(0xFFFBBF24)
    val Danger = Color(0xFFFB7185)
    val Verified = Color(0xFF38BDF8)
    val Gold = Color(0xFFFCD34D)

    val accentOptions = listOf(
        "Arctic" to Color(0xFF38BDF8),
        "Crimson" to Color(0xFFFF3B4E),
        "Emerald" to Color(0xFF10B981),
        "Violet" to Color(0xFF8B5CF6),
        "Amber" to Color(0xFFF59E0B),
        "Rose" to Color(0xFFF472B6)
    )

    fun applyAccent(name: String) {
        when (name) {
            "Crimson" -> {
                Crimson = Color(0xFFFF3B4E)
                CrimsonBright = Color(0xFFFF6B79)
                CrimsonSoft = Color(0x2EFF3B4E)
                AccentEnd = Color(0xFFE11D48)
            }
            "Blue", "Arctic" -> {
                Crimson = Color(0xFF38BDF8)
                CrimsonBright = Color(0xFF7DD3FC)
                CrimsonSoft = Color(0x2E38BDF8)
                AccentEnd = Color(0xFF6366F1)
            }
            "Emerald" -> {
                Crimson = Color(0xFF10B981)
                CrimsonBright = Color(0xFF6EE7B7)
                CrimsonSoft = Color(0x2E10B981)
                AccentEnd = Color(0xFF06B6D4)
            }
            "Violet" -> {
                Crimson = Color(0xFF8B5CF6)
                CrimsonBright = Color(0xFFC4B5FD)
                CrimsonSoft = Color(0x2E8B5CF6)
                AccentEnd = Color(0xFFEC4899)
            }
            "Amber" -> {
                Crimson = Color(0xFFF59E0B)
                CrimsonBright = Color(0xFFFCD34D)
                CrimsonSoft = Color(0x2EF59E0B)
                AccentEnd = Color(0xFFF97316)
            }
            "Rose" -> {
                Crimson = Color(0xFFF472B6)
                CrimsonBright = Color(0xFFF9A8D4)
                CrimsonSoft = Color(0x2EF472B6)
                AccentEnd = Color(0xFF8B5CF6)
            }
            else -> {
                Crimson = Color(0xFF38BDF8)
                CrimsonBright = Color(0xFF7DD3FC)
                CrimsonSoft = Color(0x2E38BDF8)
                AccentEnd = Color(0xFF6366F1)
            }
        }
    }
}

private val ScoldTypography = Typography(
    displaySmall = TextStyle(
        fontSize = 28.sp,
        fontWeight = FontWeight.ExtraBold,
        letterSpacing = (-0.7).sp,
        lineHeight = 32.sp,
        color = ScoldColors.TextPrimary
    ),
    headlineMedium = TextStyle(
        fontSize = 23.sp,
        fontWeight = FontWeight.Bold,
        letterSpacing = (-0.4).sp,
        lineHeight = 28.sp,
        color = ScoldColors.TextPrimary
    ),
    titleLarge = TextStyle(
        fontSize = 18.sp,
        fontWeight = FontWeight.Bold,
        letterSpacing = (-0.25).sp,
        color = ScoldColors.TextPrimary
    ),
    titleMedium = TextStyle(
        fontSize = 15.sp,
        fontWeight = FontWeight.SemiBold,
        letterSpacing = (-0.1).sp,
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
        letterSpacing = 0.1.sp,
        color = ScoldColors.TextPrimary
    ),
    labelSmall = TextStyle(
        fontSize = 10.sp,
        fontWeight = FontWeight.Bold,
        letterSpacing = 0.5.sp,
        color = ScoldColors.TextSecondary
    )
)

@Composable
fun ScoldTheme(accentName: String = "Arctic", content: @Composable () -> Unit) {
    ScoldColors.applyAccent(accentName)
    val scheme = darkColorScheme(
        primary = ScoldColors.Crimson,
        onPrimary = Color(0xFF07080B),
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
    MaterialTheme(
        colorScheme = scheme,
        typography = ScoldTypography,
        content = content
    )
}
