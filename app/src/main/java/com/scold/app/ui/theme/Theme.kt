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
    var Background by mutableStateOf(Color(0xFF0A0807))
        private set
    var Surface by mutableStateOf(Color(0xCC161210))
        private set
    var SurfaceElevated by mutableStateOf(Color(0xDB211B17))
        private set
    var SurfaceBright by mutableStateOf(Color(0xE62E251F))
        private set
    var Border by mutableStateOf(Color(0x2EFFF9F0))
        private set

    var GlassFill by mutableStateOf(Color(0xA61D1714))
        private set
    var GlassFillElevated by mutableStateOf(Color(0xC228201B))
        private set

    var isLightMode by mutableStateOf(false)
        private set

    var surfaceStyle by mutableStateOf("Liquid Glass")
        private set

    var gradientsEnabled by mutableStateOf(true)
        private set

    var glassRefractionStrength by mutableStateOf(1.0f)
        private set

    val surfaceStyleOptions = listOf("Liquid Glass", "Frosted Glass", "Solid")

    val GlassSurface = Color(0xBD181310)
    val GlassSurfaceLight = Color(0x2EFFF8EE)
    val GlassBorder = Color(0x2BFFF9F0)
    val GlassBorderStrong = Color(0x4DFFF9F0)

    // Warm optical glass reflection accents (smoky brown / champagne / amber)
    val GlassWarmTint = Color(0xFF3A2A1E)
    val GlassAmberRim = Color(0xFFD9A773)
    val GlassPearlHighlight = Color(0xFFFFF8EE)
    val GlassShadowColor = Color(0xFF140D08)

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
    private var lastGradientsEnabled: Boolean? = null
    private var lastRefraction: Float? = null

    var AccentBrush: Brush by mutableStateOf(Brush.linearGradient(listOf(Crimson, AccentEnd)))
        private set

    var GlassEdgeBrush: Brush by mutableStateOf(
        Brush.linearGradient(
            listOf(
                Color(0xFFFFF8EE).copy(alpha = 0.38f),
                Color(0xFFD9A773).copy(alpha = 0.16f),
                Color.White.copy(alpha = 0.06f),
                Color(0xFFD9A773).copy(alpha = 0.14f),
                Color(0xFFFFF8EE).copy(alpha = 0.24f)
            )
        )
    )
        private set

    var TextPrimary by mutableStateOf(Color(0xFFFAF6F1))
        private set
    var TextSecondary by mutableStateOf(Color(0xFFC2B7AC))
        private set
    var TextMuted by mutableStateOf(Color(0xFF8A7E73))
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
        uiSurfaceStyle: String = "Liquid Glass",
        gradientsOn: Boolean = true,
        refractionStrength: Float = 1.0f
    ) {
        if (lastAccent == accentName &&
            lastUseLight == useLight &&
            lastBgStyle == backgroundStyle &&
            lastDynamicPrimary == dynamicPrimary &&
            lastSurfaceStyle == uiSurfaceStyle &&
            lastGradientsEnabled == gradientsOn &&
            lastRefraction == refractionStrength
        ) return
        lastAccent = accentName
        lastUseLight = useLight
        lastBgStyle = backgroundStyle
        lastDynamicPrimary = dynamicPrimary
        lastSurfaceStyle = uiSurfaceStyle
        lastGradientsEnabled = gradientsOn
        lastRefraction = refractionStrength
        surfaceStyle = uiSurfaceStyle
        gradientsEnabled = gradientsOn
        glassRefractionStrength = refractionStrength.coerceIn(0.3f, 1.5f)

        isLightMode = useLight
        if (useLight) {
            when (backgroundStyle) {
                "AMOLED" -> {
                    Background = Color(0xFFFAF8F5)
                    Surface = Color(0xFFF3EFEA)
                    SurfaceElevated = Color(0xFFFFFDFB)
                    SurfaceBright = Color(0xFFEBE5DD)
                    GlassFill = Color(0xE6FFFDF9)
                    GlassFillElevated = Color(0xF5FFFEFC)
                }
                "Midnight" -> {
                    Background = Color(0xFFE2EBF8)
                    Surface = Color(0xFFD9E5F5)
                    SurfaceElevated = Color(0xFFEDF3FC)
                    SurfaceBright = Color(0xFFD0DEF2)
                    GlassFill = Color(0xD4EDF3FC)
                    GlassFillElevated = Color(0xEBF4F8FE)
                }
                "Graphite" -> {
                    Background = Color(0xFFE8E4DF)
                    Surface = Color(0xFFF0ECE7)
                    SurfaceElevated = Color(0xFFF9F6F2)
                    SurfaceBright = Color(0xFFDCD6CE)
                    GlassFill = Color(0xDBF5F1EC)
                    GlassFillElevated = Color(0xEFFBF9F6)
                }
                else -> {
                    Background = Color(0xFFF0EBE4)
                    Surface = Color(0xFFF7F3EE)
                    SurfaceElevated = Color(0xFFFFFCFA)
                    SurfaceBright = Color(0xFFE6DED4)
                    GlassFill = Color(0xD4FFFBF6)
                    GlassFillElevated = Color(0xEBFFFDFA)
                }
            }
            Border = Color(0x241B140E)
            TextPrimary = Color(0xFF17120E)
            TextSecondary = Color(0xFF564A40)
            TextMuted = Color(0xFF817366)
        } else {
            when (backgroundStyle) {
                "AMOLED" -> {
                    Background = Color(0xFF000000)
                    Surface = Color(0xFF0C0908)
                    SurfaceElevated = Color(0xFF15110E)
                    SurfaceBright = Color(0xFF211B16)
                    Border = Color(0x2BFFF9F0)
                    GlassFill = Color(0xB8110D0B)
                    GlassFillElevated = Color(0xD11B1512)
                }
                "Midnight" -> {
                    Background = Color(0xFF071226)
                    Surface = Color(0xFF0D1D3B)
                    SurfaceElevated = Color(0xFF14284E)
                    SurfaceBright = Color(0xFF1E3766)
                    Border = Color(0x309AC2FF)
                    GlassFill = Color(0xBD0F2040)
                    GlassFillElevated = Color(0xDA162B54)
                }
                "Graphite" -> {
                    Background = Color(0xFF1A1715)
                    Surface = Color(0xFF24201C)
                    SurfaceElevated = Color(0xFF2F2A25)
                    SurfaceBright = Color(0xFF3C352E)
                    Border = Color(0x30FFF9F0)
                    GlassFill = Color(0xBD26201C)
                    GlassFillElevated = Color(0xD6322A24)
                }
                else -> { // Obsidian — warm smoky charcoal / espresso glass
                    Background = Color(0xFF0A0807)
                    Surface = Color(0xFF161210)
                    SurfaceElevated = Color(0xFF211B17)
                    SurfaceBright = Color(0xFF2E251F)
                    Border = Color(0x2EFFF9F0)
                    GlassFill = Color(0xA61D1714)
                    GlassFillElevated = Color(0xC228201B)
                }
            }
            TextPrimary = Color(0xFFFAF6F1)
            TextSecondary = Color(0xFFC2B7AC)
            TextMuted = Color(0xFF8A7E73)
        }

        if (dynamicPrimary != null) {
            Crimson = dynamicPrimary
            CrimsonBright = dynamicPrimary
            CrimsonSoft = dynamicPrimary.copy(alpha = 0.24f)
            AccentEnd = dynamicPrimary
            AccentBrush = Brush.linearGradient(listOf(Crimson, AccentEnd))
            GlassEdgeBrush = if (gradientsOn) {
                Brush.linearGradient(
                    listOf(
                        GlassPearlHighlight.copy(alpha = if (useLight) 0.88f else 0.36f),
                        GlassAmberRim.copy(alpha = if (useLight) 0.26f else 0.16f),
                        Color.White.copy(alpha = if (useLight) 0.14f else 0.06f),
                        dynamicPrimary.copy(alpha = 0.20f)
                    )
                )
            } else {
                Brush.verticalGradient(listOf(Border, Border))
            }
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
        AccentBrush = if (gradientsOn) {
            Brush.linearGradient(listOf(Crimson, AccentEnd))
        } else {
            Brush.verticalGradient(listOf(Crimson, Crimson))
        }
        GlassEdgeBrush = if (gradientsOn) {
            Brush.linearGradient(
                listOf(
                    GlassPearlHighlight.copy(alpha = if (useLight) 0.90f else 0.38f),
                    GlassAmberRim.copy(alpha = if (useLight) 0.24f else 0.16f),
                    Color.White.copy(alpha = if (useLight) 0.12f else 0.06f),
                    GlassAmberRim.copy(alpha = if (useLight) 0.18f else 0.14f),
                    GlassPearlHighlight.copy(alpha = if (useLight) 0.65f else 0.24f)
                )
            )
        } else {
            Brush.verticalGradient(listOf(Border, Border))
        }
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
    gradientsEnabled: Boolean = true,
    glassRefractionStrength: Float = 1.0f,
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
        uiSurfaceStyle = uiSurfaceStyle,
        gradientsOn = gradientsEnabled,
        refractionStrength = glassRefractionStrength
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
