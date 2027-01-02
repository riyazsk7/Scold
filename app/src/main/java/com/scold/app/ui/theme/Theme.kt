package com.scold.app.ui.theme

import android.os.Build
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.Typography
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.dynamicDarkColorScheme
import androidx.compose.material3.dynamicLightColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.compositionLocalOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.text.ExperimentalTextApi
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontVariation
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.scold.app.R

/** Global preference overrides driven by ScoldSettings.streamingPrefs. */
val LocalReducedMotionOverride = compositionLocalOf { false }
val LocalListStaggerEnabled = compositionLocalOf { true }
val LocalHapticsEnabled = compositionLocalOf { true }
val LocalStatusBarBlurEnabled = compositionLocalOf { true }

/** Exact spatial constants from handset-store's Hardware UI grid. */
object ScoldDimens {
    val KeyRadius = 22.dp
    val CardRadius = 20.dp
    val WellRadius = 14.dp
    val BadgeRadius = 12.dp
    val SheetRadius = 28.dp
    val DockHeight = 60.dp
    val TopBarHeight = 48.dp
    val ScreenPad = 20.dp
    val CardGap = 14.dp
}

/** handset-store variable font families (SIL OFL-1.1). */
@OptIn(ExperimentalTextApi::class)
val PlusJakartaFamily = FontFamily(
    Font(R.font.plus_jakarta_var, FontWeight.Normal, variationSettings = FontVariation.Settings(FontVariation.weight(400))),
    Font(R.font.plus_jakarta_var, FontWeight.Medium, variationSettings = FontVariation.Settings(FontVariation.weight(500))),
    Font(R.font.plus_jakarta_var, FontWeight.SemiBold, variationSettings = FontVariation.Settings(FontVariation.weight(600))),
    Font(R.font.plus_jakarta_var, FontWeight.Bold, variationSettings = FontVariation.Settings(FontVariation.weight(700))),
    Font(R.font.plus_jakarta_var, FontWeight.ExtraBold, variationSettings = FontVariation.Settings(FontVariation.weight(800)))
)

@OptIn(ExperimentalTextApi::class)
val SpaceGroteskFamily = FontFamily(
    Font(R.font.space_grotesk_var, FontWeight.Normal, variationSettings = FontVariation.Settings(FontVariation.weight(400))),
    Font(R.font.space_grotesk_var, FontWeight.Medium, variationSettings = FontVariation.Settings(FontVariation.weight(500))),
    Font(R.font.space_grotesk_var, FontWeight.SemiBold, variationSettings = FontVariation.Settings(FontVariation.weight(600))),
    Font(R.font.space_grotesk_var, FontWeight.Bold, variationSettings = FontVariation.Settings(FontVariation.weight(700)))
)

@OptIn(ExperimentalTextApi::class)
val JetBrainsMonoFamily = FontFamily(
    Font(R.font.jetbrains_mono_var, FontWeight.Normal, variationSettings = FontVariation.Settings(FontVariation.weight(400))),
    Font(R.font.jetbrains_mono_var, FontWeight.Medium, variationSettings = FontVariation.Settings(FontVariation.weight(500))),
    Font(R.font.jetbrains_mono_var, FontWeight.SemiBold, variationSettings = FontVariation.Settings(FontVariation.weight(600))),
    Font(R.font.jetbrains_mono_var, FontWeight.Bold, variationSettings = FontVariation.Settings(FontVariation.weight(700)))
)

/** handset-store type tokens for crisp hierarchy and tabular numerals. */
object ScoldType {
    val HeroTotal = TextStyle(
        fontFamily = PlusJakartaFamily,
        fontSize = 34.sp,
        lineHeight = 40.sp,
        fontWeight = FontWeight.Bold,
        letterSpacing = (-0.5).sp
    )
    val ScreenTitle = TextStyle(
        fontFamily = PlusJakartaFamily,
        fontSize = 28.sp,
        lineHeight = 33.sp,
        fontWeight = FontWeight.Bold,
        letterSpacing = (-0.4).sp
    )
    val PageTitle = TextStyle(
        fontFamily = PlusJakartaFamily,
        fontSize = 24.sp,
        lineHeight = 29.sp,
        fontWeight = FontWeight.Bold,
        letterSpacing = (-0.35).sp
    )
    val PostTitle = TextStyle(
        fontFamily = PlusJakartaFamily,
        fontSize = 20.sp,
        lineHeight = 25.sp,
        fontWeight = FontWeight.Bold,
        letterSpacing = (-0.3).sp
    )
    val CardTitle = TextStyle(
        fontFamily = PlusJakartaFamily,
        fontSize = 17.sp,
        lineHeight = 22.sp,
        fontWeight = FontWeight.Bold,
        letterSpacing = (-0.3).sp
    )
    val FactValue = TextStyle(
        fontFamily = SpaceGroteskFamily,
        fontSize = 15.sp,
        lineHeight = 19.sp,
        fontWeight = FontWeight.Bold,
        fontFeatureSettings = "tnum"
    )
    val Body = TextStyle(
        fontFamily = PlusJakartaFamily,
        fontSize = 15.sp,
        lineHeight = 21.sp,
        fontWeight = FontWeight.Normal
    )
    val BodySmall = TextStyle(
        fontFamily = PlusJakartaFamily,
        fontSize = 13.sp,
        lineHeight = 18.sp,
        fontWeight = FontWeight.Normal
    )
    val TileLabel = TextStyle(
        fontFamily = PlusJakartaFamily,
        fontSize = 12.sp,
        lineHeight = 15.sp,
        fontWeight = FontWeight.SemiBold
    )
    val MonoData = TextStyle(
        fontFamily = JetBrainsMonoFamily,
        fontSize = 12.5.sp,
        lineHeight = 17.sp,
        fontWeight = FontWeight.Medium,
        fontFeatureSettings = "tnum"
    )
    val Telemetry = TextStyle(
        fontFamily = JetBrainsMonoFamily,
        fontSize = 11.5.sp,
        lineHeight = 14.sp,
        fontWeight = FontWeight.Medium,
        letterSpacing = 0.3.sp,
        fontFeatureSettings = "tnum"
    )
}

val ScoldShapes = Shapes(
    extraSmall = RoundedCornerShape(10.dp),
    small = RoundedCornerShape(ScoldDimens.WellRadius),
    medium = RoundedCornerShape(ScoldDimens.CardRadius),
    large = RoundedCornerShape(24.dp),
    extraLarge = RoundedCornerShape(ScoldDimens.SheetRadius)
)

/**
 * Nuvio-inspired adaptive design system supporting:
 * - Dark / Light / System theme mode
 * - Dynamic Material You colors (Android 12+)
 * - 4 Background styles (Obsidian, AMOLED, Midnight, Graphite)
 * - 6 Curated accent palettes
 * - Live font scaling & UI density
 */
object ScoldColors {
    var Background by mutableStateOf(Color(0xFF08090C))
        private set
    var Surface by mutableStateOf(Color(0xCC111318))
        private set
    var SurfaceElevated by mutableStateOf(Color(0xDB191C23))
        private set
    var SurfaceBright by mutableStateOf(Color(0xE6242832))
        private set
    var Border by mutableStateOf(Color(0x2EFFFFFF))
        private set

    var GlassFill by mutableStateOf(Color(0xA6101114))
        private set
    var GlassFillElevated by mutableStateOf(Color(0xC216181D))
        private set

    var isLightMode by mutableStateOf(false)
        private set

    var surfaceStyle by mutableStateOf("Liquid Glass")
        private set

    var gradientsEnabled by mutableStateOf(true)
        private set

    var glowEnabled by mutableStateOf(true)
        private set

    var opticalSheenEnabled by mutableStateOf(true)
        private set

    var glowIntensity by mutableStateOf(1.0f)
        private set

    var glowSpread by mutableStateOf(1.0f)
        private set

    var shadowsEnabled by mutableStateOf(true)
        private set

    var isAmoledMode by mutableStateOf(false)
        private set

    var gradientPreset by mutableStateOf("Auto")
        private set

    var gradientStyle by mutableStateOf("Diagonal")
        private set

    var glassColorTone by mutableStateOf("Dark Translucent")
        private set

    var detailsAmbientEnabled by mutableStateOf(true)
        private set

    var detailsPosterBlurEnabled by mutableStateOf(true)
        private set

    var glassRefractionStrength by mutableStateOf(1.0f)
        private set

    val surfaceStyleOptions = listOf("Liquid Glass", "Solid")

    val gradientStyleOptions = listOf(
        "Diagonal",
        "Horizontal",
        "Vertical",
        "Reverse Diagonal",
        "Radial",
        "Sweep",
        "Multi-Stop Silk",
        "Duotone Split",
        "Prism Edge",
        "Aurora Wave"
    )

    var GlassSurface by mutableStateOf(Color(0xBD121316))
        private set
    val GlassSurfaceLight = Color(0x2EFFFFFF)
    var GlassBorder by mutableStateOf(Color(0x2BFFFFFF))
        private set
    var GlassBorderStrong by mutableStateOf(Color(0x4DFFFFFF))
        private set

    // Optical glass tone accents (updated live by glassColorTone)
    var GlassWarmTint by mutableStateOf(Color(0xFF1A1B1F))
        private set
    var GlassAmberRim by mutableStateOf(Color(0xFFC8CED6))
        private set
    var GlassPearlHighlight by mutableStateOf(Color(0xFFFFFFFF))
        private set
    var GlassShadowColor by mutableStateOf(Color(0xFF000000))
        private set

    // Ambient backdrop orb colors (driven by selected movie/background theme)
    var ThemeOrbA by mutableStateOf(Color(0xFF6B7280))
        private set
    var ThemeOrbB by mutableStateOf(Color(0xFF1F242D))
        private set

    var Crimson by mutableStateOf(Color(0xFF4DA3FF))
        private set
    var CrimsonBright by mutableStateOf(Color(0xFF8BC4FF))
        private set
    var CrimsonSoft by mutableStateOf(Color(0x304DA3FF))
        private set
    var AccentEnd by mutableStateOf(Color(0xFF7C6EFF))
        private set
    var GradientMid by mutableStateOf(Color(0xFF6488FF))
        private set

    private var lastAccent: String = ""
    private var lastUseLight: Boolean? = null
    private var lastBgStyle: String = ""
    private var lastDynamicPrimary: Color? = null
    private var lastSurfaceStyle: String = ""
    private var lastGradientsEnabled: Boolean? = null
    private var lastGlowEnabled: Boolean? = null
    private var lastSheenEnabled: Boolean? = null
    private var lastGlowIntensity: Float? = null
    private var lastGlowSpread: Float? = null
    private var lastShadowsEnabled: Boolean? = null
    private var lastGradientPreset: String = ""
    private var lastGradientStyle: String = ""
    private var lastGlassColorTone: String = ""
    private var lastDetailsAmbient: Boolean? = null
    private var lastDetailsPosterBlur: Boolean? = null
    private var lastRefraction: Float? = null

    var AccentBrush: Brush by mutableStateOf(Brush.linearGradient(listOf(Crimson, AccentEnd)))
        private set

    var GlassEdgeBrush: Brush by mutableStateOf(
        Brush.linearGradient(
            listOf(
                Color.White.copy(alpha = 0.38f),
                Color(0xFFC8CED6).copy(alpha = 0.16f),
                Color.White.copy(alpha = 0.06f),
                Color(0xFFC8CED6).copy(alpha = 0.14f),
                Color.White.copy(alpha = 0.24f)
            )
        )
    )
        private set

    var TextPrimary by mutableStateOf(Color(0xFFF6F7F9))
        private set
    var TextSecondary by mutableStateOf(Color(0xFFAAB0BC))
        private set
    var TextMuted by mutableStateOf(Color(0xFF737985))
        private set

    val Success = Color(0xFF30D158)
    val Warning = Color(0xFFFF9F0A)
    val Danger = Color(0xFFFF453A)
    val Verified = Color(0xFF64D2FF)
    val Gold = Color(0xFFFFD60A)

    val OnAccent: Color
        get() {
            val luma = 0.2126f * Crimson.red + 0.7152f * Crimson.green + 0.0722f * Crimson.blue
            return if (luma > 0.50f) Color(0xFF111318) else Color.White
        }

    val accentOptions = listOf(
        "Arctic" to Color(0xFF4DA3FF),
        "Violet" to Color(0xFF8B6CFF),
        "Crimson" to Color(0xFFFF4D67),
        "Emerald" to Color(0xFF2DD4BF),
        "Amber" to Color(0xFFFBBF24),
        "Rose" to Color(0xFFF472B6)
    )

    data class GradientPreset(
        val name: String,
        val start: Color,
        val mid: Color,
        val end: Color
    )

    val gradientPresets = listOf(
        GradientPreset("Auto", Color(0xFF4DA3FF), Color(0xFF6488FF), Color(0xFF7C6EFF)),
        GradientPreset("Sunset Gold", Color(0xFFFF6B6B), Color(0xFFFFA94D), Color(0xFFFFD43B)),
        GradientPreset("Cyber Neon", Color(0xFF00F5D4), Color(0xFF00BBF9), Color(0xFFF15BB5)),
        GradientPreset("Oceanic", Color(0xFF00B4D8), Color(0xFF0077B6), Color(0xFF48CAE4)),
        GradientPreset("Aurora", Color(0xFF2DD4BF), Color(0xFF38BDF8), Color(0xFFA855F7)),
        GradientPreset("Ember", Color(0xFFFF4500), Color(0xFFFF7B29), Color(0xFFFFC145)),
        GradientPreset("Cosmic Violet", Color(0xFF7C3AED), Color(0xFFC026D3), Color(0xFFEC4899)),
        GradientPreset("Sakura", Color(0xFFFF8FAB), Color(0xFFFB6F92), Color(0xFFC77DFF)),
        GradientPreset("Emerald Tide", Color(0xFF059669), Color(0xFF10B981), Color(0xFF34D399)),
        GradientPreset("Crimson Pulse", Color(0xFFE11D48), Color(0xFFFF4D67), Color(0xFFFF85A1)),
        GradientPreset("Solar Flare", Color(0xFFF59E0B), Color(0xFFEF4444), Color(0xFFDB2777)),
        GradientPreset("Arctic Ice", Color(0xFFE0F2FE), Color(0xFF7DD3FC), Color(0xFF38BDF8)),
        GradientPreset("Champagne", Color(0xFFFFF3E0), Color(0xFFE8C39E), Color(0xFFB88B58)),
        GradientPreset("Midnight Rose", Color(0xFF6366F1), Color(0xFFA855F7), Color(0xFFF43F5E)),
        GradientPreset("Netflix Red", Color(0xFFE50914), Color(0xFFB20710), Color(0xFFFF4D4D)),
        GradientPreset("Prime Azure", Color(0xFF00A8E1), Color(0xFF0073A8), Color(0xFF4CD3FF)),
        GradientPreset("Stremio Violet", Color(0xFF7B5BF5), Color(0xFF5A3AD8), Color(0xFFA78BFA)),
        GradientPreset("YouTube Crimson", Color(0xFFFF0000), Color(0xFFCC0000), Color(0xFFFF5E5E)),
        GradientPreset("Synthwave", Color(0xFFFF2A85), Color(0xFF9D4EDD), Color(0xFF3A86FF)),
        GradientPreset("Obsidian Gold", Color(0xFFD4AF37), Color(0xFFF5D76E), Color(0xFF8C6D1F)),
        GradientPreset("Lavender Haze", Color(0xFFC4B5FD), Color(0xFFA78BFA), Color(0xFFF0ABFC)),
        GradientPreset("Mint Breeze", Color(0xFF6EE7B7), Color(0xFF34D399), Color(0xFF2DD4BF)),
        GradientPreset("Coral Reef", Color(0xFFFF7E5F), Color(0xFFFEB47B), Color(0xFFFF5F6D)),
        GradientPreset("Electric Lime", Color(0xFFA3E635), Color(0xFF22C55E), Color(0xFF14B8A6)),
        GradientPreset("Deep Ocean", Color(0xFF0EA5E9), Color(0xFF2563EB), Color(0xFF1E3A8A)),
        GradientPreset("Blood Moon", Color(0xFF991B1B), Color(0xFFDC2626), Color(0xFFF97316)),
        GradientPreset("Nordic Frost", Color(0xFFCBD5E1), Color(0xFF93C5FD), Color(0xFF3B82F6)),
        GradientPreset("Copper Ember", Color(0xFFB45309), Color(0xFFD97706), Color(0xFFFBBF24))
    )

    fun buildGradientBrush(
        colors: List<Color>,
        style: String = gradientStyle
    ): Brush {
        val safe = if (colors.size >= 2) colors else listOf(Crimson, AccentEnd)
        val first = safe.first()
        val mid = safe[safe.size / 2]
        val last = safe.last()
        return when (style) {
            "Horizontal" -> Brush.horizontalGradient(safe)
            "Vertical" -> Brush.verticalGradient(safe)
            "Reverse Diagonal" -> Brush.linearGradient(
                colors = safe,
                start = androidx.compose.ui.geometry.Offset(Float.POSITIVE_INFINITY, 0f),
                end = androidx.compose.ui.geometry.Offset(0f, Float.POSITIVE_INFINITY)
            )
            "Radial" -> Brush.radialGradient(colors = safe)
            "Sweep" -> Brush.sweepGradient(colors = safe + first)
            "Multi-Stop Silk" -> Brush.linearGradient(
                colors = listOf(first, first.copy(alpha = 0.88f), mid, last.copy(alpha = 0.92f), first)
            )
            "Duotone Split" -> Brush.horizontalGradient(
                0.0f to first,
                0.48f to first,
                0.52f to last,
                1.0f to last
            )
            "Prism Edge" -> Brush.linearGradient(
                colors = listOf(last, first, Color.White.copy(alpha = 0.72f), mid, last)
            )
            "Aurora Wave" -> Brush.linearGradient(
                colors = listOf(first, mid, last, mid, first),
                start = androidx.compose.ui.geometry.Offset(0f, 0f),
                end = androidx.compose.ui.geometry.Offset(800f, 320f)
            )
            else -> Brush.linearGradient(colors = safe) // Diagonal
        }
    }

    data class GlassTonePalette(
        val name: String,
        val tint: Color,
        val rim: Color,
        val pearl: Color,
        val shadow: Color,
        val fillDark: Color,
        val fillElevatedDark: Color,
        val borderLight: Color
    )

    val glassToneOptions = listOf(
        GlassTonePalette(
            name = "Dark Translucent",
            tint = Color(0xFF141518),
            rim = Color(0xFFD0D5DD),
            pearl = Color(0xFFFFFFFF),
            shadow = Color(0xFF000000),
            fillDark = Color(0x88101114),
            fillElevatedDark = Color(0xA616181D),
            borderLight = Color(0x28FFFFFF)
        ),
        GlassTonePalette(
            name = "Light Translucent",
            tint = Color(0xFFE8ECF2),
            rim = Color(0xFFFFFFFF),
            pearl = Color(0xFFFFFFFF),
            shadow = Color(0xFF0B0E14),
            fillDark = Color(0x30FFFFFF),
            fillElevatedDark = Color(0x42F4F7FC),
            borderLight = Color(0x4AFFFFFF)
        ),
        GlassTonePalette(
            name = "Crystal Clear",
            tint = Color(0xFF1E2228),
            rim = Color(0xFFE5EEF7),
            pearl = Color(0xFFFFFFFF),
            shadow = Color(0xFF04060A),
            fillDark = Color(0x5212151A),
            fillElevatedDark = Color(0x6E181C22),
            borderLight = Color(0x3AFFFFFF)
        ),
        GlassTonePalette(
            name = "Obsidian Smoke",
            tint = Color(0xFF0D0D10),
            rim = Color(0xFF9EA0A8),
            pearl = Color(0xFFF2F2F5),
            shadow = Color(0xFF000000),
            fillDark = Color(0xAD08080A),
            fillElevatedDark = Color(0xCC111114),
            borderLight = Color(0x26FFFFFF)
        ),
        GlassTonePalette(
            name = "Arctic Blue",
            tint = Color(0xFF152942),
            rim = Color(0xFF7CC4FF),
            pearl = Color(0xFFF0F8FF),
            shadow = Color(0xFF06111F),
            fillDark = Color(0x88101E30),
            fillElevatedDark = Color(0xA8182C45),
            borderLight = Color(0x32CBE6FF)
        ),
        GlassTonePalette(
            name = "Rose Quartz",
            tint = Color(0xFF3B212A),
            rim = Color(0xFFF2A7B8),
            pearl = Color(0xFFFFF1F4),
            shadow = Color(0xFF190A10),
            fillDark = Color(0x8824151B),
            fillElevatedDark = Color(0xA8331E26),
            borderLight = Color(0x32FFD8E2)
        ),
        GlassTonePalette(
            name = "Emerald Mist",
            tint = Color(0xFF143129),
            rim = Color(0xFF66D9B8),
            pearl = Color(0xFFEEFFF9),
            shadow = Color(0xFF05140F),
            fillDark = Color(0x880F221C),
            fillElevatedDark = Color(0xA8163028),
            borderLight = Color(0x32C8FFE9)
        ),
        GlassTonePalette(
            name = "Royal Amethyst",
            tint = Color(0xFF2B1D42),
            rim = Color(0xFFC4A1FF),
            pearl = Color(0xFFF7F0FF),
            shadow = Color(0xFF110A1E),
            fillDark = Color(0x881C142B),
            fillElevatedDark = Color(0xA8281D3D),
            borderLight = Color(0x32E4D2FF)
        ),
        GlassTonePalette(
            name = "Midnight Teal",
            tint = Color(0xFF103038),
            rim = Color(0xFF56CFE1),
            pearl = Color(0xFFEBFCFF),
            shadow = Color(0xFF041418),
            fillDark = Color(0x880D2126),
            fillElevatedDark = Color(0xA8142F36),
            borderLight = Color(0x32C2F4FF)
        ),
        GlassTonePalette(
            name = "Crimson Velvet",
            tint = Color(0xFF3E1820),
            rim = Color(0xFFF2798F),
            pearl = Color(0xFFFFEEF1),
            shadow = Color(0xFF1A070B),
            fillDark = Color(0x88261116),
            fillElevatedDark = Color(0xA836181F),
            borderLight = Color(0x32FFD0D9)
        ),
        GlassTonePalette(
            name = "Titanium",
            tint = Color(0xFF2B2F36),
            rim = Color(0xFFB8C2CE),
            pearl = Color(0xFFF2F5F8),
            shadow = Color(0xFF0D0F12),
            fillDark = Color(0x941D2026),
            fillElevatedDark = Color(0xB5282C33),
            borderLight = Color(0x32E0E8F0)
        )
    )

    data class MovieThemePalette(
        val name: String,
        val tagline: String,
        val background: Color,
        val surface: Color,
        val surfaceElevated: Color,
        val surfaceBright: Color,
        val orbA: Color,
        val orbB: Color,
        val lightBackground: Color,
        val lightSurface: Color
    )

    val movieThemes = listOf(
        MovieThemePalette(
            "Obsidian", "Classic neutral dark",
            Color(0xFF08090C), Color(0xFF111318), Color(0xFF191C23), Color(0xFF242832),
            Color(0xFF6B7B93), Color(0xFF1E2530),
            Color(0xFFEDEFF3), Color(0xFFF7F8FA)
        ),
        MovieThemePalette(
            "AMOLED", "Pure pitch black",
            Color(0xFF000000), Color(0xFF000000), Color(0xFF060608), Color(0xFF101014),
            Color(0xFF22242A), Color(0xFF0E0E12),
            Color(0xFFFFFFFF), Color(0xFFF5F5F7)
        ),
        MovieThemePalette(
            "Midnight", "Deep indigo sky",
            Color(0xFF071226), Color(0xFF0D1D3B), Color(0xFF14284E), Color(0xFF1E3766),
            Color(0xFF4DA3FF), Color(0xFF7C6EFF),
            Color(0xFFE2EBF8), Color(0xFFD9E5F5)
        ),
        MovieThemePalette(
            "Graphite", "Neutral slate matte",
            Color(0xFF16181C), Color(0xFF202328), Color(0xFF2A2E35), Color(0xFF363B44),
            Color(0xFF9AA3B0), Color(0xFF373D47),
            Color(0xFFE6E8EC), Color(0xFFF0F2F5)
        ),
        MovieThemePalette(
            "Interstellar", "Cosmic indigo & gold dust",
            Color(0xFF060712), Color(0xFF0E1124), Color(0xFF161B36), Color(0xFF22294D),
            Color(0xFFF4B860), Color(0xFF3C5BA9),
            Color(0xFFE7ECF6), Color(0xFFF2F5FB)
        ),
        MovieThemePalette(
            "Dune", "Arrakis spice & desert gold",
            Color(0xFF120A06), Color(0xFF21130C), Color(0xFF301C12), Color(0xFF422719),
            Color(0xFFE07A3F), Color(0xFFD4A359),
            Color(0xFFF5ECE3), Color(0xFFFAF4ED)
        ),
        MovieThemePalette(
            "Blade Runner", "Neon-noir teal & amber",
            Color(0xFF060D12), Color(0xFF0D1B24), Color(0xFF132734), Color(0xFF1C3748),
            Color(0xFF00D4C8), Color(0xFFFF6B35),
            Color(0xFFE3F0F2), Color(0xFFF0F8F9)
        ),
        MovieThemePalette(
            "Matrix", "Digital void & phosphor",
            Color(0xFF030A05), Color(0xFF08160C), Color(0xFF0E2414), Color(0xFF15341E),
            Color(0xFF00E676), Color(0xFF0B6E3D),
            Color(0xFFE4F2E8), Color(0xFFF0F8F2)
        ),
        MovieThemePalette(
            "Oppenheimer", "Tungsten fire & ash",
            Color(0xFF0D0806), Color(0xFF1A100C), Color(0xFF281812), Color(0xFF3B241A),
            Color(0xFFFF7B29), Color(0xFFFFD166),
            Color(0xFFF4EAE4), Color(0xFFFAF3EF)
        ),
        MovieThemePalette(
            "Spider-Verse", "Midnight violet & crimson",
            Color(0xFF0C0618), Color(0xFF170C2B), Color(0xFF241240), Color(0xFF341A59),
            Color(0xFFFF2E63), Color(0xFF08D9D6),
            Color(0xFFF0E8FA), Color(0xFFF7F2FD)
        ),
        MovieThemePalette(
            "Batman", "Gotham rain & blood amber",
            Color(0xFF09090B), Color(0xFF141418), Color(0xFF1F1F26), Color(0xFF2D2D36),
            Color(0xFFC0392B), Color(0xFF7F8C8D),
            Color(0xFFE8E9EC), Color(0xFFF2F3F5)
        ),
        MovieThemePalette(
            "Avatar", "Pandora bioluminescence",
            Color(0xFF040E14), Color(0xFF0A1D28), Color(0xFF112C3B), Color(0xFF193E52),
            Color(0xFF26E6D4), Color(0xFF7B61FF),
            Color(0xFFE3F4F5), Color(0xFFEFF9FA)
        ),
        MovieThemePalette(
            "John Wick", "Velvet noir & neon rose",
            Color(0xFF0A050D), Color(0xFF160B1C), Color(0xFF24122E), Color(0xFF351A42),
            Color(0xFFFF3864), Color(0xFF7B2CBF),
            Color(0xFFF3E9F6), Color(0xFFFAF4FC)
        ),
        MovieThemePalette(
            "La La Land", "Twilight sapphire & jazz",
            Color(0xFF090B1A), Color(0xFF131733), Color(0xFF1E234A), Color(0xFF2C3163),
            Color(0xFFFFC857), Color(0xFF9B5DE5),
            Color(0xFFECEAF6), Color(0xFFF4F3FA)
        )
    )

    val backgroundOptions: List<String> = movieThemes.map { it.name }

    fun applyPalette(
        accentName: String,
        useLight: Boolean,
        backgroundStyle: String,
        dynamicPrimary: Color? = null,
        uiSurfaceStyle: String = "Liquid Glass",
        gradientsOn: Boolean = true,
        glowOn: Boolean = true,
        sheenOn: Boolean = true,
        glowLevel: Float = 1.0f,
        glowSpreadLevel: Float = 1.0f,
        shadowsOn: Boolean = true,
        gradPresetName: String = "Auto",
        gradStyleName: String = "Diagonal",
        glassToneName: String = "Dark Translucent",
        detailsAmbientOn: Boolean = true,
        detailsPosterBlurOn: Boolean = true,
        refractionStrength: Float = 1.0f
    ) {
        if (lastAccent == accentName &&
            lastUseLight == useLight &&
            lastBgStyle == backgroundStyle &&
            lastDynamicPrimary == dynamicPrimary &&
            lastSurfaceStyle == uiSurfaceStyle &&
            lastGradientsEnabled == gradientsOn &&
            lastGlowEnabled == glowOn &&
            lastSheenEnabled == sheenOn &&
            lastGlowIntensity == glowLevel &&
            lastGlowSpread == glowSpreadLevel &&
            lastShadowsEnabled == shadowsOn &&
            lastGradientPreset == gradPresetName &&
            lastGradientStyle == gradStyleName &&
            lastGlassColorTone == glassToneName &&
            lastDetailsAmbient == detailsAmbientOn &&
            lastDetailsPosterBlur == detailsPosterBlurOn &&
            lastRefraction == refractionStrength
        ) return
        lastAccent = accentName
        lastUseLight = useLight
        lastBgStyle = backgroundStyle
        lastDynamicPrimary = dynamicPrimary
        lastSurfaceStyle = uiSurfaceStyle
        lastGradientsEnabled = gradientsOn
        lastGlowEnabled = glowOn
        lastSheenEnabled = sheenOn
        lastGlowIntensity = glowLevel
        lastGlowSpread = glowSpreadLevel
        lastShadowsEnabled = shadowsOn
        lastGradientPreset = gradPresetName
        lastGradientStyle = gradStyleName
        lastGlassColorTone = glassToneName
        lastDetailsAmbient = detailsAmbientOn
        lastDetailsPosterBlur = detailsPosterBlurOn
        lastRefraction = refractionStrength

        surfaceStyle = uiSurfaceStyle
        gradientsEnabled = gradientsOn
        glowEnabled = glowOn
        opticalSheenEnabled = sheenOn
        glowIntensity = glowLevel.coerceIn(0f, 2.0f)
        glowSpread = glowSpreadLevel.coerceIn(0.4f, 2.2f)
        shadowsEnabled = shadowsOn
        gradientPreset = gradPresetName
        gradientStyle = gradStyleName
        glassColorTone = glassToneName
        detailsAmbientEnabled = detailsAmbientOn
        detailsPosterBlurEnabled = detailsPosterBlurOn
        glassRefractionStrength = refractionStrength.coerceIn(0.3f, 1.5f)

        val tone = glassToneOptions.firstOrNull { it.name == glassToneName } ?: glassToneOptions.first()
        GlassWarmTint = tone.tint
        GlassAmberRim = tone.rim
        GlassPearlHighlight = tone.pearl
        GlassShadowColor = tone.shadow

        val theme = movieThemes.firstOrNull { it.name == backgroundStyle } ?: movieThemes.first()
        isAmoledMode = !useLight && theme.name == "AMOLED"
        ThemeOrbA = theme.orbA
        ThemeOrbB = theme.orbB

        isLightMode = useLight
        if (useLight) {
            Background = theme.lightBackground
            Surface = theme.lightSurface
            SurfaceElevated = Color(0xFFFFFFFF)
            SurfaceBright = theme.lightBackground.copy(alpha = 0.85f)
            GlassFill = if (tone.name == "Dark Translucent" || tone.name == "Obsidian Smoke") {
                Color(0x2414161A)
            } else {
                Color.White.copy(alpha = 0.76f)
            }
            GlassFillElevated = if (tone.name == "Dark Translucent" || tone.name == "Obsidian Smoke") {
                Color(0x3614161A)
            } else {
                Color.White.copy(alpha = 0.88f)
            }
            GlassSurface = GlassFillElevated
            GlassBorder = Color(0x220E121B)
            GlassBorderStrong = Color(0x3C0E121B)
            Border = Color(0x220E121B)
            TextPrimary = Color(0xFF0E1116)
            TextSecondary = Color(0xFF4A505C)
            TextMuted = Color(0xFF727A88)
        } else {
            Background = theme.background
            Surface = theme.surface
            SurfaceElevated = theme.surfaceElevated
            SurfaceBright = theme.surfaceBright
            Border = if (isAmoledMode) Color(0x26FFFFFF) else tone.borderLight
            if (isAmoledMode && tone.name != "Light Translucent") {
                // Keep AMOLED genuinely OLED pitch-black (#000000) across cards & glass!
                GlassFill = Color(0xCC000000)
                GlassFillElevated = Color(0xE6050507)
                GlassSurface = Color(0xD9000000)
            } else {
                GlassFill = tone.fillDark
                GlassFillElevated = tone.fillElevatedDark
                GlassSurface = tone.fillDark.copy(alpha = 0.78f)
            }
            GlassBorder = Border
            GlassBorderStrong = tone.pearl.copy(alpha = 0.34f)
            TextPrimary = Color(0xFFF6F7F9)
            TextSecondary = Color(0xFFAAB0BC)
            TextMuted = Color(0xFF737985)
        }

        // Accent base colors
        if (dynamicPrimary != null) {
            Crimson = dynamicPrimary
            CrimsonBright = dynamicPrimary
            CrimsonSoft = dynamicPrimary.copy(alpha = 0.24f)
            AccentEnd = dynamicPrimary
            GradientMid = dynamicPrimary
        } else {
            when (accentName) {
                "Crimson" -> {
                    Crimson = Color(0xFFFF4D67)
                    CrimsonBright = Color(0xFFFF8698)
                    CrimsonSoft = Color(0x30FF4D67)
                    AccentEnd = Color(0xFFE11D48)
                    GradientMid = Color(0xFFFF6B81)
                }
                "Blue", "Arctic" -> {
                    Crimson = Color(0xFF4DA3FF)
                    CrimsonBright = Color(0xFF8BC4FF)
                    CrimsonSoft = Color(0x304DA3FF)
                    AccentEnd = Color(0xFF7C6EFF)
                    GradientMid = Color(0xFF6488FF)
                }
                "Emerald" -> {
                    Crimson = Color(0xFF2DD4BF)
                    CrimsonBright = Color(0xFF7EECE0)
                    CrimsonSoft = Color(0x302DD4BF)
                    AccentEnd = Color(0xFF38BDF8)
                    GradientMid = Color(0xFF22D3EE)
                }
                "Violet" -> {
                    Crimson = Color(0xFF8B6CFF)
                    CrimsonBright = Color(0xFFC0B1FF)
                    CrimsonSoft = Color(0x308B6CFF)
                    AccentEnd = Color(0xFFEC4899)
                    GradientMid = Color(0xFFB56CFF)
                }
                "Amber" -> {
                    Crimson = Color(0xFFFBBF24)
                    CrimsonBright = Color(0xFFFDE084)
                    CrimsonSoft = Color(0x30FBBF24)
                    AccentEnd = Color(0xFFF97316)
                    GradientMid = Color(0xFFFB923C)
                }
                "Rose" -> {
                    Crimson = Color(0xFFF472B6)
                    CrimsonBright = Color(0xFFF9B0D6)
                    CrimsonSoft = Color(0x30F472B6)
                    AccentEnd = Color(0xFF8B6CFF)
                    GradientMid = Color(0xFFC084FC)
                }
                else -> {
                    Crimson = Color(0xFF4DA3FF)
                    CrimsonBright = Color(0xFF8BC4FF)
                    CrimsonSoft = Color(0x304DA3FF)
                    AccentEnd = Color(0xFF7C6EFF)
                    GradientMid = Color(0xFF6488FF)
                }
            }
        }

        // Apply chosen Gradient Color Preset when not "Auto"
        val preset = gradientPresets.firstOrNull { it.name == gradPresetName && it.name != "Auto" }
        if (preset != null) {
            Crimson = preset.start
            CrimsonBright = preset.mid
            CrimsonSoft = preset.start.copy(alpha = 0.28f)
            GradientMid = preset.mid
            AccentEnd = preset.end
        }

        AccentBrush = if (gradientsOn) {
            buildGradientBrush(listOf(Crimson, GradientMid, AccentEnd), gradStyleName)
        } else {
            Brush.verticalGradient(listOf(Crimson, Crimson))
        }
        GlassEdgeBrush = if (gradientsOn || glowOn) {
            Brush.linearGradient(
                listOf(
                    tone.pearl.copy(alpha = if (useLight) 0.90f else 0.40f),
                    tone.rim.copy(alpha = if (useLight) 0.26f else (if (glowOn) 0.20f else 0.10f)),
                    Color.White.copy(alpha = if (useLight) 0.12f else 0.06f),
                    tone.rim.copy(alpha = if (useLight) 0.18f else (if (glowOn) 0.16f else 0.08f)),
                    tone.pearl.copy(alpha = if (useLight) 0.66f else 0.24f)
                )
            )
        } else {
            Brush.verticalGradient(listOf(Border, Border))
        }
    }
}

private fun buildTypography(textPrimary: Color, textSecondary: Color, textMuted: Color) = Typography(
    displaySmall = TextStyle(
        fontFamily = PlusJakartaFamily,
        fontSize = 30.sp,
        fontWeight = FontWeight.Bold,
        letterSpacing = (-0.5).sp,
        lineHeight = 35.sp,
        color = textPrimary
    ),
    headlineMedium = TextStyle(
        fontFamily = PlusJakartaFamily,
        fontSize = 24.sp,
        fontWeight = FontWeight.Bold,
        letterSpacing = (-0.35).sp,
        lineHeight = 29.sp,
        color = textPrimary
    ),
    titleLarge = TextStyle(
        fontFamily = PlusJakartaFamily,
        fontSize = 18.sp,
        fontWeight = FontWeight.Bold,
        letterSpacing = (-0.3).sp,
        color = textPrimary
    ),
    titleMedium = TextStyle(
        fontFamily = PlusJakartaFamily,
        fontSize = 15.sp,
        fontWeight = FontWeight.SemiBold,
        color = textPrimary
    ),
    bodyMedium = TextStyle(
        fontFamily = PlusJakartaFamily,
        fontSize = 14.5.sp,
        fontWeight = FontWeight.Normal,
        lineHeight = 20.sp,
        color = textSecondary
    ),
    bodySmall = TextStyle(
        fontFamily = PlusJakartaFamily,
        fontSize = 12.5.sp,
        fontWeight = FontWeight.Normal,
        lineHeight = 17.sp,
        color = textMuted
    ),
    labelMedium = TextStyle(
        fontFamily = PlusJakartaFamily,
        fontSize = 12.sp,
        fontWeight = FontWeight.SemiBold,
        letterSpacing = 0.1.sp,
        color = textPrimary
    ),
    labelSmall = TextStyle(
        fontFamily = JetBrainsMonoFamily,
        fontSize = 10.5.sp,
        fontWeight = FontWeight.Medium,
        letterSpacing = 0.35.sp,
        fontFeatureSettings = "tnum",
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
    glowEnabled: Boolean = true,
    opticalSheenEnabled: Boolean = true,
    glowIntensity: Float = 1.0f,
    glowSpread: Float = 1.0f,
    shadowsEnabled: Boolean = true,
    gradientPreset: String = "Auto",
    gradientStyle: String = "Diagonal",
    glassColorTone: String = "Dark Translucent",
    detailsAmbientEnabled: Boolean = true,
    detailsPosterBlurEnabled: Boolean = true,
    glassRefractionStrength: Float = 1.0f,
    reducedMotionOverride: Boolean = false,
    listStaggerEnabled: Boolean = true,
    hapticsEnabled: Boolean = true,
    statusBarBlurEnabled: Boolean = true,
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
        glowOn = glowEnabled,
        sheenOn = opticalSheenEnabled,
        glowLevel = glowIntensity,
        glowSpreadLevel = glowSpread,
        shadowsOn = shadowsEnabled,
        gradPresetName = gradientPreset,
        gradStyleName = gradientStyle,
        glassToneName = glassColorTone,
        detailsAmbientOn = detailsAmbientEnabled,
        detailsPosterBlurOn = detailsPosterBlurEnabled,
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

    CompositionLocalProvider(
        LocalDensity provides customDensity,
        LocalReducedMotionOverride provides reducedMotionOverride,
        LocalListStaggerEnabled provides listStaggerEnabled,
        LocalHapticsEnabled provides hapticsEnabled,
        LocalStatusBarBlurEnabled provides statusBarBlurEnabled
    ) {
        MaterialTheme(
            colorScheme = scheme,
            typography = typography,
            shapes = ScoldShapes,
            content = content
        )
    }
}
