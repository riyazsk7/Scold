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
    var Background by mutableStateOf(Color(0xFF05070C))
        private set
    var Surface by mutableStateOf(Color(0xCC0D111B))
        private set
    var SurfaceElevated by mutableStateOf(Color(0xD9151B28))
        private set
    var SurfaceBright by mutableStateOf(Color(0xE620283B))
        private set
    var Border by mutableStateOf(Color(0x28FFFFFF))
        private set

    var GlassFill by mutableStateOf(Color(0xA6141B29))
        private set
    var GlassFillElevated by mutableStateOf(Color(0xCC1B2334))
        private set

    var isLightMode by mutableStateOf(false)
        private set

    var surfaceStyle by mutableStateOf("Liquid Glass")
        private set

    val surfaceStyleOptions = listOf("Liquid Glass", "Frosted Glass", "Solid")

    val GlassSurface = Color(0xBD101521)
    val GlassSurfaceLight = Color(0x28FFFFFF)
    val GlassBorder = Color(0x26FFFFFF)
    val GlassBorderStrong = Color(0x42FFFFFF)

    var Crimson by mutableStateOf(Color(0xFF4DA3FF))
        private set
    var CrimsonBright by mutableStateOf(Color(0xFF8BC4FF))
        private set
    var CrimsonSoft by mutableStateOf(Color(0x304DA3FF))
        private set
    var AccentEnd by mutableStateOf(Color(0xFF7C6EFF))
        private set

    private var lastAccent: String = ""
    private var lastUseLight: Boolean? = null
    private var lastBgStyle: String = ""
    private var lastDynamicPrimary: Color? = null
    private var lastSurfaceStyle: String = ""

    var AccentBrush: Brush by mutableStateOf(Brush.linearGradient(listOf(Crimson, AccentEnd)))
        private set

    var GlassEdgeBrush: Brush by mutableStateOf(
        Brush.linearGradient(
            listOf(
                Color.White.copy(alpha = 0.30f),
                Color.White.copy(alpha = 0.08f),
                Color(0xFF7C6EFF).copy(alpha = 0.16f)
            )
        )
    )
        private set

    var TextPrimary by mutableStateOf(Color(0xFFF6F8FC))
        private set
    var TextSecondary by mutableStateOf(Color(0xFFA8B3C6))
        private set
    var TextMuted by mutableStateOf(Color(0xFF6F7B90))
        private set

    val Success = Color(0xFF34D399)
    val Warning = Color(0xFFFBBF24)
    val Danger = Color(0xFFFF6B81)
    val Verified = Color(0xFF4DA3FF)
    val Gold = Color(0xFFFCD34D)

    val accentOptions = listOf(
        "Arctic" to Color(0xFF4DA3FF),
        "Violet" to Color(0xFF8B6CFF),
        "Crimson" to Color(0xFFFF4D67),
        "Emerald" to Color(0xFF2DD4BF),
        "Amber" to Color(0xFFFBBF24),
        "Rose" to Color(0xFFF472B6)
    )

    val backgroundOptions = listOf("Obsidian", "AMOLED", "Midnight", "Graphite")

    fun applyPalette(
        accentName: String,
        useLight: Boolean,
        backgroundStyle: String,
        dynamicPrimary: Color? = null,
        uiSurfaceStyle: String = "Liquid Glass"
    ) {
        if (lastAccent == accentName &&
            lastUseLight == useLight &&
            lastBgStyle == backgroundStyle &&
            lastDynamicPrimary == dynamicPrimary &&
            lastSurfaceStyle == uiSurfaceStyle
        ) return
        lastAccent = accentName
        lastUseLight = useLight
        lastBgStyle = backgroundStyle
        lastDynamicPrimary = dynamicPrimary
        lastSurfaceStyle = uiSurfaceStyle
        surfaceStyle = uiSurfaceStyle

        isLightMode = useLight
        if (useLight) {
            Background = Color(0xFFEEF2F9)
            Surface = Color(0xD9FFFFFF)
            SurfaceElevated = Color(0xEBF5F8FE)
            SurfaceBright = Color(0xFFE4EAF5)
            Border = Color(0x1F0E121B)
            GlassFill = Color(0xC2FFFFFF)
            GlassFillElevated = Color(0xE0FFFFFF)
            TextPrimary = Color(0xFF0A0E17)
            TextSecondary = Color(0xFF4A556A)
            TextMuted = Color(0xFF727E94)
        } else {
            when (backgroundStyle) {
                "AMOLED" -> {
                    Background = Color(0xFF000000)
                    Surface = Color(0xCC090B10)
                    SurfaceElevated = Color(0xD9121620)
                    SurfaceBright = Color(0xE61C2230)
                    Border = Color(0x26FFFFFF)
                    GlassFill = Color(0x9E0F131D)
                    GlassFillElevated = Color(0xC7161C2A)
                }
                "Midnight" -> {
                    Background = Color(0xFF040812)
                    Surface = Color(0xCC0A1324)
                    SurfaceElevated = Color(0xD9111E38)
                    SurfaceBright = Color(0xE61A2B4C)
                    Border = Color(0x2B9AC2FF)
                    GlassFill = Color(0xA6101C34)
                    GlassFillElevated = Color(0xCC162644)
                }
                "Graphite" -> {
                    Background = Color(0xFF0E1015)
                    Surface = Color(0xCC171A22)
                    SurfaceElevated = Color(0xD9202530)
                    SurfaceBright = Color(0xE62A303E)
                    Border = Color(0x29FFFFFF)
                    GlassFill = Color(0xAD1E222D)
                    GlassFillElevated = Color(0xD1252B38)
                }
                else -> {
                    Background = Color(0xFF05070C)
                    Surface = Color(0xCC0D111B)
                    SurfaceElevated = Color(0xD9151B28)
                    SurfaceBright = Color(0xE620283B)
                    Border = Color(0x28FFFFFF)
                    GlassFill = Color(0xA6141B29)
                    GlassFillElevated = Color(0xCC1B2334)
                }
            }
            TextPrimary = Color(0xFFF6F8FC)
            TextSecondary = Color(0xFFA8B3C6)
            TextMuted = Color(0xFF6F7B90)
        }

        if (dynamicPrimary != null) {
            Crimson = dynamicPrimary
            CrimsonBright = dynamicPrimary
            CrimsonSoft = dynamicPrimary.copy(alpha = 0.24f)
            AccentEnd = dynamicPrimary
            AccentBrush = Brush.linearGradient(listOf(Crimson, AccentEnd))
            GlassEdgeBrush = Brush.linearGradient(
                listOf(
                    Color.White.copy(alpha = if (useLight) 0.85f else 0.30f),
                    Color.White.copy(alpha = if (useLight) 0.16f else 0.08f),
                    dynamicPrimary.copy(alpha = 0.22f)
                )
            )
            return
        }

        when (accentName) {
            "Crimson" -> {
                Crimson = Color(0xFFFF4D67)
                CrimsonBright = Color(0xFFFF8698)
                CrimsonSoft = Color(0x30FF4D67)
                AccentEnd = Color(0xFFE11D48)
            }
            "Blue", "Arctic" -> {
                Crimson = Color(0xFF4DA3FF)
                CrimsonBright = Color(0xFF8BC4FF)
                CrimsonSoft = Color(0x304DA3FF)
                AccentEnd = Color(0xFF7C6EFF)
            }
            "Emerald" -> {
                Crimson = Color(0xFF2DD4BF)
                CrimsonBright = Color(0xFF7EECE0)
                CrimsonSoft = Color(0x302DD4BF)
                AccentEnd = Color(0xFF38BDF8)
            }
            "Violet" -> {
                Crimson = Color(0xFF8B6CFF)
                CrimsonBright = Color(0xFFC0B1FF)
                CrimsonSoft = Color(0x308B6CFF)
                AccentEnd = Color(0xFFEC4899)
            }
            "Amber" -> {
                Crimson = Color(0xFFFBBF24)
                CrimsonBright = Color(0xFFFDE084)
                CrimsonSoft = Color(0x30FBBF24)
                AccentEnd = Color(0xFFF97316)
            }
            "Rose" -> {
                Crimson = Color(0xFFF472B6)
                CrimsonBright = Color(0xFFF9B0D6)
                CrimsonSoft = Color(0x30F472B6)
                AccentEnd = Color(0xFF8B6CFF)
            }
            else -> {
                Crimson = Color(0xFF4DA3FF)
                CrimsonBright = Color(0xFF8BC4FF)
                CrimsonSoft = Color(0x304DA3FF)
                AccentEnd = Color(0xFF7C6EFF)
            }
        }
        AccentBrush = Brush.linearGradient(listOf(Crimson, AccentEnd))
        GlassEdgeBrush = Brush.linearGradient(
            listOf(
                Color.White.copy(alpha = if (useLight) 0.85f else 0.30f),
                Color.White.copy(alpha = if (useLight) 0.14f else 0.08f),
                AccentEnd.copy(alpha = if (useLight) 0.18f else 0.18f)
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
    uiSurfaceStyle: String = "Liquid Glass",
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
        dynamicPrimary = dynamicScheme?.primary,
        uiSurfaceStyle = uiSurfaceStyle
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
