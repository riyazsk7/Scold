package com.scold.app.ui.theme

import android.os.Build
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Typography
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.dynamicDarkColorScheme
import androidx.compose.material3.dynamicLightColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.sp

/**
 * Nuvio-inspired adaptive design system supporting:
 * - Dark / Light / System theme mode
 * - Dynamic Material You colors (Android 12+)
 * - 4 Background styles (Obsidian, AMOLED, Midnight, Graphite)
 * - 6 Curated accent palettes
 * - Live font scaling & UI density
 */
object ScoldColors {
    var Background by mutableStateOf(Color(0xFF07080B))
        private set
    var Surface by mutableStateOf(Color(0xFF0F1117))
        private set
    var SurfaceElevated by mutableStateOf(Color(0xFF161922))
        private set
    var SurfaceBright by mutableStateOf(Color(0xFF202431))
        private set
    var Border by mutableStateOf(Color(0xFF222634))
        private set

    var isLightMode by mutableStateOf(false)
        private set

    val GlassSurface = Color(0xCC11131A)
    val GlassSurfaceLight = Color(0x22FFFFFF)
    val GlassBorder = Color(0x22FFFFFF)
    val GlassBorderStrong = Color(0x38FFFFFF)

    var Crimson by mutableStateOf(Color(0xFF38BDF8))
        private set
    var CrimsonBright by mutableStateOf(Color(0xFF7DD3FC))
        private set
    var CrimsonSoft by mutableStateOf(Color(0x2E38BDF8))
        private set
    var AccentEnd by mutableStateOf(Color(0xFF6366F1))
        private set

    private var lastAccent: String = ""
    private var lastUseLight: Boolean? = null
    private var lastBgStyle: String = ""
    private var lastDynamicPrimary: Color? = null

    var AccentBrush: Brush by mutableStateOf(Brush.linearGradient(listOf(Crimson, AccentEnd)))
        private set

    var GlassEdgeBrush: Brush by mutableStateOf(
        Brush.verticalGradient(
            listOf(Color.White.copy(alpha = 0.22f), Color.White.copy(alpha = 0.06f))
        )
    )
        private set

    var TextPrimary by mutableStateOf(Color(0xFFF5F7FA))
        private set
    var TextSecondary by mutableStateOf(Color(0xFFA6AEBE))
        private set
    var TextMuted by mutableStateOf(Color(0xFF6E7687))
        private set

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

    val backgroundOptions = listOf("Obsidian", "AMOLED", "Midnight", "Graphite")

    fun applyPalette(
        accentName: String,
        useLight: Boolean,
        backgroundStyle: String,
        dynamicPrimary: Color? = null
    ) {
        if (lastAccent == accentName &&
            lastUseLight == useLight &&
            lastBgStyle == backgroundStyle &&
            lastDynamicPrimary == dynamicPrimary
        ) return
        lastAccent = accentName
        lastUseLight = useLight
        lastBgStyle = backgroundStyle
        lastDynamicPrimary = dynamicPrimary

        isLightMode = useLight
        if (useLight) {
            Background = Color(0xFFF4F6FA)
            Surface = Color(0xFFFFFFFF)
            SurfaceElevated = Color(0xFFECEFF5)
            SurfaceBright = Color(0xFFE0E5EE)
            Border = Color(0xFFD1D7E2)
            TextPrimary = Color(0xFF0E121B)
            TextSecondary = Color(0xFF475063)
            TextMuted = Color(0xFF727C91)
        } else {
            when (backgroundStyle) {
                "AMOLED" -> {
                    Background = Color(0xFF000000)
                    Surface = Color(0xFF0A0A0D)
                    SurfaceElevated = Color(0xFF131318)
                    SurfaceBright = Color(0xFF1C1C24)
                    Border = Color(0xFF20202A)
                }
                "Midnight" -> {
                    Background = Color(0xFF050A14)
                    Surface = Color(0xFF0B1324)
                    SurfaceElevated = Color(0xFF121E36)
                    SurfaceBright = Color(0xFF1A2947)
                    Border = Color(0xFF1F3052)
                }
                "Graphite" -> {
                    Background = Color(0xFF111216)
                    Surface = Color(0xFF181A20)
                    SurfaceElevated = Color(0xFF21242C)
                    SurfaceBright = Color(0xFF2B2F39)
                    Border = Color(0xFF313643)
                }
                else -> {
                    Background = Color(0xFF07080B)
                    Surface = Color(0xFF0F1117)
                    SurfaceElevated = Color(0xFF161922)
                    SurfaceBright = Color(0xFF202431)
                    Border = Color(0xFF222634)
                }
            }
            TextPrimary = Color(0xFFF5F7FA)
            TextSecondary = Color(0xFFA6AEBE)
            TextMuted = Color(0xFF6E7687)
        }

        if (dynamicPrimary != null) {
            Crimson = dynamicPrimary
            CrimsonBright = dynamicPrimary
            CrimsonSoft = dynamicPrimary.copy(alpha = 0.22f)
            AccentEnd = dynamicPrimary
            AccentBrush = Brush.linearGradient(listOf(Crimson, AccentEnd))
            GlassEdgeBrush = Brush.verticalGradient(
                listOf(
                    Color.White.copy(alpha = if (useLight) 0.45f else 0.22f),
                    Color.White.copy(alpha = if (useLight) 0.12f else 0.06f)
                )
            )
            return
        }

        when (accentName) {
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
        AccentBrush = Brush.linearGradient(listOf(Crimson, AccentEnd))
        GlassEdgeBrush = Brush.verticalGradient(
            listOf(
                Color.White.copy(alpha = if (useLight) 0.45f else 0.22f),
                Color.White.copy(alpha = if (useLight) 0.12f else 0.06f)
            )
        )
    }
}

private fun buildTypography(textPrimary: Color, textSecondary: Color, textMuted: Color) = Typography(
    displaySmall = TextStyle(
        fontSize = 28.sp,
        fontWeight = FontWeight.ExtraBold,
        letterSpacing = (-0.7).sp,
        lineHeight = 32.sp,
        color = textPrimary
    ),
    headlineMedium = TextStyle(
        fontSize = 23.sp,
        fontWeight = FontWeight.Bold,
        letterSpacing = (-0.4).sp,
        lineHeight = 28.sp,
        color = textPrimary
    ),
    titleLarge = TextStyle(
        fontSize = 18.sp,
        fontWeight = FontWeight.Bold,
        letterSpacing = (-0.25).sp,
        color = textPrimary
    ),
    titleMedium = TextStyle(
        fontSize = 15.sp,
        fontWeight = FontWeight.SemiBold,
        color = textPrimary
    ),
    bodyMedium = TextStyle(
        fontSize = 14.sp,
        fontWeight = FontWeight.Normal,
        lineHeight = 20.sp,
        color = textSecondary
    ),
    bodySmall = TextStyle(
        fontSize = 12.sp,
        fontWeight = FontWeight.Normal,
        lineHeight = 16.sp,
        color = textMuted
    ),
    labelMedium = TextStyle(
        fontSize = 12.sp,
        fontWeight = FontWeight.SemiBold,
        letterSpacing = 0.1.sp,
        color = textPrimary
    ),
    labelSmall = TextStyle(
        fontSize = 10.sp,
        fontWeight = FontWeight.Bold,
        letterSpacing = 0.5.sp,
        color = textSecondary
    )
)

@Composable
fun ScoldTheme(
    accentName: String = "Arctic",
    themeMode: String = "Dark",
    dynamicColors: Boolean = false,
    backgroundStyle: String = "Obsidian",
    fontScaleMultiplier: Float = 1.0f,
    uiDensity: String = "Comfortable",
    content: @Composable () -> Unit
) {
    val context = LocalContext.current
    val systemDark = isSystemInDarkTheme()
    val useDark = when (themeMode) {
        "Light" -> false
        "System" -> systemDark
        else -> true
    }

    val dynamicScheme = if (dynamicColors && Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
        if (useDark) dynamicDarkColorScheme(context) else dynamicLightColorScheme(context)
    } else null

    ScoldColors.applyPalette(
        accentName = accentName,
        useLight = !useDark,
        backgroundStyle = backgroundStyle,
        dynamicPrimary = dynamicScheme?.primary
    )

    val scheme = dynamicScheme?.copy(
        background = ScoldColors.Background,
        surface = ScoldColors.Surface,
        surfaceVariant = ScoldColors.SurfaceElevated,
        onBackground = ScoldColors.TextPrimary,
        onSurface = ScoldColors.TextPrimary,
        onSurfaceVariant = ScoldColors.TextSecondary,
        outline = ScoldColors.Border
    ) ?: if (useDark) {
        darkColorScheme(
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
    } else {
        lightColorScheme(
            primary = ScoldColors.Crimson,
            onPrimary = Color.White,
            primaryContainer = ScoldColors.CrimsonSoft,
            onPrimaryContainer = ScoldColors.TextPrimary,
            secondary = ScoldColors.TextSecondary,
            onSecondary = Color.White,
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
    }

    val baseDensity = LocalDensity.current
    val densityFactor = when (uiDensity) {
        "Compact" -> 0.92f
        "Spacious" -> 1.08f
        else -> 1.0f
    }
    val customDensity = androidx.compose.runtime.remember(baseDensity.density, baseDensity.fontScale, densityFactor, fontScaleMultiplier) {
        Density(
            density = baseDensity.density * densityFactor,
            fontScale = (baseDensity.fontScale * fontScaleMultiplier.coerceIn(0.85f, 1.3f))
        )
    }
    val typography = androidx.compose.runtime.remember(ScoldColors.TextPrimary, ScoldColors.TextSecondary, ScoldColors.TextMuted) {
        buildTypography(ScoldColors.TextPrimary, ScoldColors.TextSecondary, ScoldColors.TextMuted)
    }

    CompositionLocalProvider(LocalDensity provides customDensity) {
        MaterialTheme(
            colorScheme = scheme,
            typography = typography,
            content = content
        )
    }
}
