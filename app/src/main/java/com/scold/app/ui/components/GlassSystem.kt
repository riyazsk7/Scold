package com.scold.app.ui.components

import android.os.Build
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.CornerBasedShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.compositionLocalOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.composed
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.DpOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.kyant.backdrop.backdrops.LayerBackdrop
import com.kyant.backdrop.backdrops.layerBackdrop
import com.kyant.backdrop.drawBackdrop
import com.kyant.backdrop.effects.blur
import com.kyant.backdrop.effects.lens
import com.kyant.backdrop.effects.vibrancy
import com.kyant.backdrop.highlight.Highlight
import com.kyant.backdrop.highlight.HighlightStyle
import com.kyant.backdrop.shadow.InnerShadow
import com.kyant.backdrop.shadow.Shadow
import com.scold.app.data.model.ScoldSettings
import com.scold.app.ui.theme.ScoldColors
import dev.chrisbanes.haze.HazeDefaults
import dev.chrisbanes.haze.HazeInputScale
import dev.chrisbanes.haze.HazeState
import dev.chrisbanes.haze.HazeStyle
import dev.chrisbanes.haze.HazeTint
import dev.chrisbanes.haze.hazeEffect
import dev.chrisbanes.haze.hazeSource

/**
 * Centralized performance profile for the unified AndroidLiquidGlass + Haze engine.
 */
enum class GlassPerformanceProfile(
    val id: String,
    val label: String,
    val enableBackdropRefraction: Boolean,
    val enableDispersion: Boolean,
    val enableHazeBlur: Boolean,
    val hazeScale: Float,
    val blurRadiusFactor: Float
) {
    HIGH_QUALITY(
        id = "High Quality",
        label = "High Quality",
        enableBackdropRefraction = true,
        enableDispersion = true,
        enableHazeBlur = true,
        hazeScale = 1.0f,
        blurRadiusFactor = 1.15f
    ),
    BALANCED(
        id = "Balanced",
        label = "Balanced",
        enableBackdropRefraction = true,
        enableDispersion = false,
        enableHazeBlur = true,
        hazeScale = 0.65f,
        blurRadiusFactor = 0.92f
    ),
    PERFORMANCE(
        id = "Performance",
        label = "Performance",
        enableBackdropRefraction = false,
        enableDispersion = false,
        enableHazeBlur = true,
        hazeScale = 0.45f,
        blurRadiusFactor = 0.60f
    ),
    BATTERY_SAVER(
        id = "Battery Saver",
        label = "Battery Saver",
        enableBackdropRefraction = false,
        enableDispersion = false,
        enableHazeBlur = false,
        hazeScale = 0.35f,
        blurRadiusFactor = 0f
    );

    companion object {
        val options: List<String> = entries.map { it.id }

        fun resolve(name: String, batterySaver: Boolean): GlassPerformanceProfile {
            if (batterySaver) return BATTERY_SAVER
            return entries.firstOrNull { it.id.equals(name, ignoreCase = true) } ?: BALANCED
        }
    }
}

/**
 * Live unified configuration consumed by every glass surface, pill, dock, sheet, dialog,
 * top bar, and overlay across Scold. Changes update immediately without recreating activities.
 */
@Immutable
data class LiquidGlassConfig(
    val liquidGlassEnabled: Boolean = true,
    val backgroundBlurEnabled: Boolean = true,
    val blurRadiusDp: Float = 20f,
    val transparency: Float = 0.68f,
    val tintStrength: Float = 0.22f,
    val borderIntensity: Float = 1.0f,
    val highlightIntensity: Float = 1.0f,
    val shadowIntensity: Float = 1.0f,
    val cornerRadiusDp: Int = 24,
    val animationDurationMs: Int = 260,
    val animationIntensity: Float = 1.0f,
    val profile: GlassPerformanceProfile = GlassPerformanceProfile.BALANCED,
    val glassThemeMode: String = "Auto",
    val isLightGlass: Boolean = false,
    val refractionStrength: Float = 0.65f,
    val surfaceStyle: String = "Liquid Glass",
    val sdkInt: Int = Build.VERSION.SDK_INT
) {
    /** True when hardware RenderEffect blur is supported and enabled in the active profile. */
    val canHardwareBlur: Boolean
        get() = sdkInt >= Build.VERSION_CODES.S &&
            liquidGlassEnabled &&
            backgroundBlurEnabled &&
            profile.enableHazeBlur &&
            effectiveBlurRadiusDp > 0.5f

    /** True when Kyant0/AndroidLiquidGlass AGSL optical refraction shader is enabled (API 33+). */
    val canBackdropRefract: Boolean
        get() = sdkInt >= Build.VERSION_CODES.TIRAMISU &&
            liquidGlassEnabled &&
            backgroundBlurEnabled &&
            surfaceStyle != "Solid" &&
            profile.enableBackdropRefraction

    /** True when LayerBackdrop needs to record a shared Compose graphics layer at the root. */
    val shouldRecordLayerBackdrop: Boolean
        get() = canBackdropRefract

    val effectiveBlurRadiusDp: Float
        get() = if (!liquidGlassEnabled || !backgroundBlurEnabled || !profile.enableHazeBlur) 0f
        else (blurRadiusDp * profile.blurRadiusFactor).coerceIn(0f, 44f)

    val effectiveChromaticAberration: Boolean
        get() = canBackdropRefract && profile.enableDispersion && refractionStrength >= 0.5f

    val effectiveTintAlpha: Float
        get() = tintStrength.coerceIn(0f, 0.70f)

    val effectiveSurfaceAlpha: Float
        get() = if (!liquidGlassEnabled || surfaceStyle == "Solid") 0.98f
        else transparency.coerceIn(0.15f, 0.95f)

    val effectiveAnimDurationMs: Int
        get() = if (animationIntensity <= 0.01f) 0 else animationDurationMs.coerceIn(80, 600)

    fun resolvePressScale(defaultScale: Float = 0.95f): Float {
        if (animationIntensity <= 0.01f) return 1f
        val delta = (1f - defaultScale) * animationIntensity.coerceIn(0f, 1.5f)
        return (1f - delta).coerceIn(0.84f, 1f)
    }

    companion object {
        val Default = LiquidGlassConfig()

        fun fromSettings(
            settings: ScoldSettings,
            appIsLight: Boolean,
            sdkInt: Int = Build.VERSION.SDK_INT,
            isLowEndDevice: Boolean = false
        ): LiquidGlassConfig {
            val lg = settings.liquidGlassConfig
            val rawProfile = GlassPerformanceProfile.resolve(
                name = lg.renderQuality,
                batterySaver = lg.batterySaver
            )
            // On low-end/low-RAM devices, automatically cap heavy AGSL dispersion/refraction
            // to keep scrolling silky smooth and prevent GPU/RenderThread crashes.
            val profile = when {
                lg.batterySaver -> GlassPerformanceProfile.BATTERY_SAVER
                isLowEndDevice && rawProfile == GlassPerformanceProfile.HIGH_QUALITY -> GlassPerformanceProfile.PERFORMANCE
                isLowEndDevice && rawProfile == GlassPerformanceProfile.BALANCED -> GlassPerformanceProfile.PERFORMANCE
                else -> rawProfile
            }
            val effectiveLight = when (lg.themeMode) {
                "Light" -> true
                "Dark" -> false
                else -> appIsLight
            }
            return LiquidGlassConfig(
                liquidGlassEnabled = lg.enabled && settings.uiSurfaceStyle != "Solid",
                backgroundBlurEnabled = lg.backgroundBlurEnabled,
                blurRadiusDp = lg.blurRadiusDp.coerceIn(0f, if (isLowEndDevice) 18f else 40f),
                transparency = lg.transparency.coerceIn(0.15f, 0.95f),
                tintStrength = lg.tintStrength.coerceIn(0f, 0.70f),
                borderIntensity = lg.borderIntensity.coerceIn(0f, 2.0f),
                highlightIntensity = lg.highlightIntensity.coerceIn(0f, 2.0f),
                shadowIntensity = lg.shadowIntensity.coerceIn(0f, 2.0f),
                cornerRadiusDp = lg.cornerRadiusDp.coerceIn(8, 36),
                animationDurationMs = lg.animationDurationMs.coerceIn(80, 600),
                animationIntensity = lg.animationIntensity.coerceIn(0f, 1.5f),
                profile = profile,
                glassThemeMode = lg.themeMode,
                isLightGlass = effectiveLight,
                refractionStrength = settings.glassRefractionStrength.coerceIn(0.3f, 1.5f),
                surfaceStyle = settings.uiSurfaceStyle,
                sdkInt = sdkInt
            )
        }
    }
}

/** Shared HazeState for real-time background blurring of everything drawn behind overlays/bars. */
val LocalHazeState = compositionLocalOf<HazeState?> { null }

/** Shared Kyant0 LayerBackdrop for optical AGSL refraction on floating focal chrome (dock, dialogs, pills). */
val LocalLayerBackdrop = compositionLocalOf<LayerBackdrop?> { null }

/** Shared live LiquidGlassConfig derived from persistent ScoldSettings. */
val LocalLiquidGlassConfig = compositionLocalOf { LiquidGlassConfig.Default }

/**
 * Provides both Haze (for universal background blur) and optional Kyant0 LayerBackdrop
 * (recorded ONLY when AGSL lens refraction is active) to descendant composables.
 */
@Composable
fun ProvideLiquidGlassEnvironment(
    config: LiquidGlassConfig,
    hazeState: HazeState?,
    layerBackdrop: LayerBackdrop?,
    content: @Composable () -> Unit
) {
    CompositionLocalProvider(
        LocalLiquidGlassConfig provides config,
        LocalHazeState provides hazeState,
        LocalLayerBackdrop provides if (config.shouldRecordLayerBackdrop) layerBackdrop else null,
        content = content
    )
}

/**
 * Marks a background/scrolling container as the live source for both Haze blur and
 * (when High Quality / Balanced on API 33+) Kyant0 LayerBackdrop optical refraction.
 * IMPORTANT: Never attach this to an ancestor of a composable that reads the SAME
 * [hazeState] or [layerBackdrop] (cyclic GraphicsLayer recording causes crashes).
 */
fun Modifier.glassBackdropSource(
    hazeState: HazeState?,
    layerBackdrop: LayerBackdrop?,
    config: LiquidGlassConfig,
    zIndex: Float = 0f
): Modifier {
    var mod = this
    if (hazeState != null && config.liquidGlassEnabled && config.backgroundBlurEnabled && config.profile.enableHazeBlur) {
        mod = mod.hazeSource(state = hazeState, zIndex = zIndex)
    }
    if (layerBackdrop != null && config.shouldRecordLayerBackdrop) {
        mod = mod.layerBackdrop(layerBackdrop)
    }
    return mod
}

/**
 * Builds a [HazeStyle] tuned to the active theme, glass tint, transparency, and blur radius.
 */
@Composable
fun rememberUnifiedHazeStyle(
    elevated: Boolean = false,
    accentTinted: Boolean = false,
    accentColor: Color = ScoldColors.Crimson,
    surfaceAlphaOverride: Float? = null,
    blurRadiusOverride: Dp? = null
): HazeStyle {
    val cfg = LocalLiquidGlassConfig.current
    val isLight = cfg.isLightGlass
    val isAmoled = ScoldColors.isAmoledMode
    val baseBg = if (isLight) Color(0xFFF6F8FC) else if (isAmoled) Color(0xFF000000) else ScoldColors.GlassWarmTint
    val surfaceAlpha = (surfaceAlphaOverride ?: cfg.effectiveSurfaceAlpha).let { a ->
        if (elevated) (a + 0.08f).coerceAtMost(0.95f) else a.coerceAtLeast(0.18f)
    }
    val blurDp = blurRadiusOverride ?: cfg.effectiveBlurRadiusDp.dp
    val tintAlpha = cfg.effectiveTintAlpha
    val tintColor = when {
        accentTinted -> accentColor.copy(alpha = (tintAlpha * 1.15f).coerceIn(0.08f, 0.55f))
        isLight -> Color.White.copy(alpha = (surfaceAlpha * 0.72f + tintAlpha * 0.25f).coerceIn(0.24f, 0.88f))
        isAmoled -> Color.Black.copy(alpha = (surfaceAlpha * 0.82f).coerceIn(0.42f, 0.94f))
        else -> ScoldColors.GlassFillElevated.copy(alpha = (surfaceAlpha * 0.70f + tintAlpha * 0.35f).coerceIn(0.22f, 0.88f))
    }
    val fallbackAlpha = (surfaceAlpha + 0.14f).coerceIn(0.68f, 0.96f)
    return remember(baseBg, tintColor, blurDp, fallbackAlpha, isLight, cfg.profile) {
        HazeStyle(
            backgroundColor = baseBg.copy(alpha = if (isLight) 0.58f else 0.48f),
            tints = listOf(HazeTint(tintColor)),
            blurRadius = blurDp,
            noiseFactor = if (cfg.profile == GlassPerformanceProfile.HIGH_QUALITY) 0.03f else 0f,
            fallbackTint = HazeTint(
                if (isLight) Color.White.copy(alpha = fallbackAlpha)
                else baseBg.copy(alpha = fallbackAlpha)
            )
        )
    }
}

/**
 * Single unified glass surface modifier combining BOTH libraries WITHOUT duplicate blur passes
 * or self-referential GraphicsLayer crashes:
 *
 * - When [preferRefraction] is true and [LocalLayerBackdrop] is active (API 33+, High Quality / Balanced),
 *   renders through **Kyant0/AndroidLiquidGlass** (`drawBackdrop`) with clamped, crash-safe AGSL `lens()`
 *   refraction, `vibrancy()`, `blur()`, `Highlight`, `Shadow`, and `InnerShadow` in a single GPU pass.
 * - Otherwise, renders real-time background blur via **chrisbanes/haze** (`hazeEffect`) tuned by
 *   the active [GlassPerformanceProfile]'s `HazeInputScale`, clipping cleanly to [shape] so only
 *   the background behind the component blurs — never foreground text, icons, or controls.
 */
@OptIn(dev.chrisbanes.haze.ExperimentalHazeApi::class)
fun Modifier.unifiedGlassSurface(
    shape: Shape,
    cornerRadiusForSheen: Dp = 24.dp,
    elevated: Boolean = false,
    accentTinted: Boolean = false,
    accentColor: Color = ScoldColors.Crimson,
    preferRefraction: Boolean = false,
    surfaceAlphaOverride: Float? = null,
    blurRadiusOverride: Dp? = null,
    borderWidth: Dp = 0.9.dp,
    fallbackFillBrush: Brush? = null,
    fallbackBorderBrush: Brush? = null
): Modifier = composed {
    val cfg = LocalLiquidGlassConfig.current
    val hazeState = LocalHazeState.current
    val layerBackdrop = LocalLayerBackdrop.current
    val isLight = cfg.isLightGlass
    val isAmoled = ScoldColors.isAmoledMode

    val targetAlpha = (surfaceAlphaOverride ?: cfg.effectiveSurfaceAlpha).let { a ->
        if (elevated) (a + 0.08f).coerceAtMost(0.96f) else a.coerceAtLeast(0.15f)
    }
    val targetBlurDp = (blurRadiusOverride ?: cfg.effectiveBlurRadiusDp.dp).coerceIn(0.dp, 36.dp)
    // Only allocate animated transition states on focal elevated/refracted chrome (avoids lag in lazy lists)
    val smoothAlpha = if (preferRefraction) {
        val a by animateFloatAsState(
            targetValue = targetAlpha,
            animationSpec = tween(durationMillis = cfg.effectiveAnimDurationMs),
            label = "glass_alpha"
        )
        a
    } else targetAlpha
    val smoothBlurDp = if (preferRefraction) {
        val b by animateDpAsState(
            targetValue = targetBlurDp,
            animationSpec = tween(durationMillis = cfg.effectiveAnimDurationMs),
            label = "glass_blur"
        )
        b
    } else targetBlurDp

    val borderScale = cfg.borderIntensity.coerceIn(0f, 2.0f)
    val highlightScale = cfg.highlightIntensity.coerceIn(0f, 2.0f)
    val shadowScale = cfg.shadowIntensity.coerceIn(0f, 2.0f)
    val effectiveBorderWidth = (borderWidth.value * borderScale).dp

    val useBackdropEngine = preferRefraction &&
        layerBackdrop != null &&
        cfg.canBackdropRefract &&
        shape is CornerBasedShape

    val useHazeEngine = !useBackdropEngine &&
        hazeState != null &&
        cfg.canHardwareBlur &&
        smoothBlurDp > 0.5.dp

    val baseTint = when {
        accentTinted -> accentColor.copy(alpha = (cfg.effectiveTintAlpha * 1.15f + 0.06f).coerceIn(0.08f, 0.58f))
        isLight -> Color.White.copy(alpha = (smoothAlpha * 0.62f + cfg.effectiveTintAlpha * 0.28f).coerceIn(0.20f, 0.90f))
        isAmoled -> Color.Black.copy(alpha = (smoothAlpha * 0.80f).coerceIn(0.45f, 0.94f))
        else -> ScoldColors.GlassFillElevated.copy(alpha = (smoothAlpha * 0.58f + cfg.effectiveTintAlpha * 0.30f).coerceIn(0.16f, 0.90f))
    }

    val borderBrush = fallbackBorderBrush ?: Brush.linearGradient(
        colors = if (isLight) {
            listOf(
                Color.White.copy(alpha = (0.86f * borderScale).coerceAtMost(1f)),
                ScoldColors.GlassAmberRim.copy(alpha = (0.28f * borderScale).coerceAtMost(0.65f)),
                Color(0xFF94A3B8).copy(alpha = (0.26f * borderScale).coerceAtMost(0.60f)),
                Color.White.copy(alpha = (0.64f * borderScale).coerceAtMost(0.95f))
            )
        } else {
            listOf(
                ScoldColors.GlassPearlHighlight.copy(alpha = (0.42f * borderScale).coerceAtMost(0.90f)),
                ScoldColors.GlassAmberRim.copy(alpha = (0.22f * borderScale).coerceAtMost(0.55f)),
                Color.White.copy(alpha = (0.08f * borderScale).coerceAtMost(0.25f)),
                ScoldColors.GlassPearlHighlight.copy(alpha = (0.24f * borderScale).coerceAtMost(0.60f))
            )
        }
    )

    if (useBackdropEngine) {
        val refraction = cfg.refractionStrength.coerceIn(0.3f, 1.5f)
        val hasDispersion = cfg.effectiveChromaticAberration
        this
            .drawBackdrop(
                backdrop = layerBackdrop,
                shape = { shape },
                effects = {
                    if (size.minDimension <= 4f) return@drawBackdrop
                    if (cfg.backgroundBlurEnabled && smoothBlurDp > 0.5.dp) {
                        vibrancy()
                        val blurPx = (smoothBlurDp * 0.80f).toPx().coerceIn(0f, 30f * density)
                        if (blurPx > 0.5f) blur(blurPx)
                    }
                    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU && size.minDimension > 16f && shape is CornerBasedShape) {
                        val maxRefractionH = (size.minDimension * 0.38f).coerceAtLeast(1f)
                        val maxRefractionAmt = (size.minDimension * 0.44f).coerceAtLeast(1f)
                        val refH = (12.dp * refraction).toPx().coerceIn(0f, maxRefractionH)
                        val refAmt = (20.dp * refraction).toPx().coerceIn(0f, maxRefractionAmt)
                        if (refH >= 1f && refAmt >= 1f) {
                            lens(
                                refractionHeight = refH,
                                refractionAmount = refAmt,
                                depthEffect = true,
                                chromaticAberration = hasDispersion
                            )
                        }
                    }
                },
                highlight = if (highlightScale > 0.02f) {
                    {
                        Highlight(
                            width = (0.85f * borderScale.coerceIn(0.4f, 1.6f)).dp,
                            blurRadius = (0.6f * highlightScale.coerceIn(0.3f, 1.6f)).dp,
                            alpha = (0.72f * highlightScale).coerceIn(0f, 1f),
                            style = HighlightStyle.Default(
                                color = ScoldColors.GlassPearlHighlight.copy(alpha = if (isLight) 0.85f else 0.55f),
                                angle = 45f,
                                falloff = 1.0f
                            )
                        )
                    }
                } else null,
                shadow = if (ScoldColors.shadowsEnabled && shadowScale > 0.02f && !isAmoled) {
                    {
                        Shadow(
                            radius = (18f * shadowScale).coerceIn(2f, 32f).dp,
                            offset = DpOffset(0.dp, (4f * shadowScale).coerceIn(0f, 10f).dp),
                            color = Color.Black.copy(alpha = (if (isLight) 0.14f else 0.34f) * shadowScale.coerceAtMost(1.3f))
                        )
                    }
                } else null,
                innerShadow = if (highlightScale > 0.02f) {
                    {
                        InnerShadow(
                            radius = (10f * highlightScale.coerceAtMost(1.3f)).dp,
                            offset = DpOffset(0.dp, 2.dp),
                            color = Color.White.copy(alpha = (if (isLight) 0.24f else 0.12f) * highlightScale.coerceAtMost(1.2f))
                        )
                    }
                } else null,
                onDrawSurface = {
                    drawRect(color = baseTint)
                }
            )
            .let { mod ->
                if (effectiveBorderWidth > 0.05.dp) mod.border(effectiveBorderWidth, borderBrush, shape) else mod
            }
    } else {
        val effectiveShadowElevation = (if (elevated) 14f else 6f) * shadowScale
        val outerShadow = if (ScoldColors.shadowsEnabled && shadowScale > 0.02f && !isAmoled && effectiveShadowElevation >= 1f) {
            this.shadow(
                elevation = effectiveShadowElevation.coerceIn(1f, 28f).dp,
                shape = shape,
                clip = false,
                ambientColor = ScoldColors.GlassShadowColor.copy(alpha = ((if (isLight) 0.22f else 0.56f) * shadowScale).coerceIn(0f, 0.88f)),
                spotColor = Color.Black.copy(alpha = ((if (isLight) 0.20f else 0.72f) * shadowScale).coerceIn(0f, 0.90f))
            )
        } else this

        if (useHazeEngine) {
            val hazeStyle = rememberUnifiedHazeStyle(
                elevated = elevated,
                accentTinted = accentTinted,
                accentColor = accentColor,
                surfaceAlphaOverride = smoothAlpha,
                blurRadiusOverride = smoothBlurDp
            )
            val scale = cfg.profile.hazeScale.coerceIn(0.35f, 1.0f)
            outerShadow
                .clip(shape)
                .hazeEffect(state = hazeState, style = hazeStyle) {
                    blurEnabled = true
                    blurRadius = smoothBlurDp
                    inputScale = if (scale >= 0.98f) HazeInputScale.None else HazeInputScale.Fixed(scale)
                    noiseFactor = if (cfg.profile == GlassPerformanceProfile.HIGH_QUALITY) 0.025f else 0f
                    tints = listOf(HazeTint(baseTint))
                }
                .let { mod ->
                    if (effectiveBorderWidth > 0.05.dp) mod.border(effectiveBorderWidth, borderBrush, shape) else mod
                }
                .let { mod ->
                    if (highlightScale > 0.02f && cfg.liquidGlassEnabled && ScoldColors.opticalSheenEnabled) {
                        mod.liquidInnerSheen(
                            cornerRadius = cornerRadiusForSheen,
                            topAlpha = ((if (elevated) 0.16f else 0.10f) * highlightScale).coerceIn(0f, 0.36f),
                            isLight = isLight
                        )
                    } else mod
                }
        } else {
            val fallbackFill = fallbackFillBrush ?: Brush.verticalGradient(
                listOf(
                    baseTint.copy(alpha = (baseTint.alpha + 0.12f).coerceAtMost(0.98f)),
                    baseTint.copy(alpha = (baseTint.alpha + 0.20f).coerceAtMost(0.98f))
                )
            )
            outerShadow
                .clip(shape)
                .background(fallbackFill, shape)
                .let { mod ->
                    if (effectiveBorderWidth > 0.05.dp) mod.border(effectiveBorderWidth, borderBrush, shape) else mod
                }
                .let { mod ->
                    if (highlightScale > 0.02f && cfg.liquidGlassEnabled && ScoldColors.opticalSheenEnabled && cfg.surfaceStyle != "Solid") {
                        mod.liquidInnerSheen(
                            cornerRadius = cornerRadiusForSheen,
                            topAlpha = ((if (elevated) 0.18f else 0.12f) * highlightScale).coerceIn(0f, 0.38f),
                            isLight = isLight
                        )
                    } else mod
                }
        }
    }
}

/**
 * Reusable unified Liquid Glass card container with configurable radius & real Haze blur.
 */
@Composable
fun LiquidGlassCard(
    modifier: Modifier = Modifier,
    cornerRadius: Dp? = null,
    elevated: Boolean = false,
    accentTinted: Boolean = false,
    accentColor: Color = ScoldColors.Crimson,
    preferRefraction: Boolean = false,
    contentPadding: PaddingValues = PaddingValues(16.dp),
    content: @Composable ColumnScope.() -> Unit
) {
    val cfg = LocalLiquidGlassConfig.current
    val r = cornerRadius ?: cfg.cornerRadiusDp.dp
    val shape = RoundedCornerShape(r)
    Column(
        modifier = modifier
            .unifiedGlassSurface(
                shape = shape,
                cornerRadiusForSheen = r,
                elevated = elevated,
                accentTinted = accentTinted,
                accentColor = accentColor,
                preferRefraction = preferRefraction
            )
            .padding(contentPadding),
        content = content
    )
}

/**
 * Reusable unified Liquid Glass tactile button with smooth press scale + Backdrop refraction/Haze blur.
 */
@Composable
fun LiquidGlassButton(
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    accentTinted: Boolean = false,
    accentColor: Color = ScoldColors.Crimson,
    shape: Shape = CircleShape,
    contentPadding: PaddingValues = PaddingValues(horizontal = 18.dp, vertical = 10.dp),
    content: @Composable RowScope.() -> Unit
) {
    val cfg = LocalLiquidGlassConfig.current
    val interactionSource = remember { MutableInteractionSource() }
    val pressed by interactionSource.collectIsPressedAsState()
    val scale by animateFloatAsState(
        targetValue = if (pressed && enabled) cfg.resolvePressScale(0.94f) else 1f,
        animationSpec = tween(durationMillis = (cfg.effectiveAnimDurationMs / 2).coerceAtLeast(0)),
        label = "lg_btn_scale"
    )
    Row(
        modifier = modifier
            .graphicsLayer {
                scaleX = scale
                scaleY = scale
                alpha = if (enabled) 1f else 0.50f
            }
            .unifiedGlassSurface(
                shape = shape,
                cornerRadiusForSheen = 24.dp,
                elevated = true,
                accentTinted = accentTinted,
                accentColor = accentColor,
                preferRefraction = true
            )
            .liquidClickable(enabled = enabled, pressedScale = 1f, haptic = true, onClick = onClick)
            .padding(contentPadding),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.Center,
        content = content
    )
}

/**
 * Unified Liquid Glass top bar with live Haze background blur over scrolling content.
 */
@Composable
fun LiquidGlassTopBar(
    modifier: Modifier = Modifier,
    cornerRadius: Dp = 22.dp,
    contentPadding: PaddingValues = PaddingValues(horizontal = 12.dp, vertical = 8.dp),
    content: @Composable RowScope.() -> Unit
) {
    val shape = RoundedCornerShape(cornerRadius)
    Row(
        modifier = modifier
            .fillMaxWidth()
            .unifiedGlassSurface(
                shape = shape,
                cornerRadiusForSheen = cornerRadius,
                elevated = true,
                preferRefraction = false
            )
            .padding(contentPadding),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween,
        content = content
    )
}

/**
 * Unified Liquid Glass toggle switch matching the active theme tint and glass styling.
 */
@Composable
fun LiquidGlassSwitch(
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true
) {
    val trackColor by animateColorAsState(
        targetValue = if (checked) ScoldColors.Crimson.copy(alpha = 0.85f) else ScoldColors.GlassFillElevated,
        animationSpec = tween(LocalLiquidGlassConfig.current.effectiveAnimDurationMs),
        label = "lg_switch_track"
    )
    Switch(
        checked = checked,
        onCheckedChange = onCheckedChange,
        enabled = enabled,
        modifier = modifier,
        colors = SwitchDefaults.colors(
            checkedThumbColor = Color.White,
            checkedTrackColor = trackColor,
            checkedBorderColor = Color.White.copy(alpha = 0.35f),
            uncheckedThumbColor = ScoldColors.TextSecondary,
            uncheckedTrackColor = trackColor,
            uncheckedBorderColor = ScoldColors.Border
        )
    )
}

/**
 * Unified Liquid Glass slider styled to harmonize with translucent glass settings panels.
 */
@Composable
fun LiquidGlassSlider(
    value: Float,
    onValueChange: (Float) -> Unit,
    valueRange: ClosedFloatingPointRange<Float>,
    modifier: Modifier = Modifier
) {
    Slider(
        value = value,
        onValueChange = onValueChange,
        valueRange = valueRange,
        modifier = modifier,
        colors = SliderDefaults.colors(
            thumbColor = Color.White,
            activeTrackColor = ScoldColors.CrimsonBright,
            inactiveTrackColor = ScoldColors.Border.copy(alpha = 0.55f)
        )
    )
}

/**
 * Live side-by-side preview of AndroidLiquidGlass (optical refraction) + Haze (real-time blur)
 * for the Settings screen so every slider, profile, and toggle updates instantaneously.
 */
@Composable
fun LiquidGlassLivePreview(
    modifier: Modifier = Modifier
) {
    val cfg = LocalLiquidGlassConfig.current
    val previewHaze = remember { HazeState() }
    val previewBackdrop = com.kyant.backdrop.backdrops.rememberLayerBackdrop()
    val corner = cfg.cornerRadiusDp.dp
    Box(
        modifier = modifier
            .fillMaxWidth()
            .height(112.dp)
            .clip(RoundedCornerShape(corner.coerceAtMost(28.dp)))
    ) {
        // Vibrant colorful backdrop so refraction lens + Haze blur are immediately visible
        Box(
            modifier = Modifier
                .matchParentSize()
                .glassBackdropSource(
                    hazeState = previewHaze,
                    layerBackdrop = previewBackdrop,
                    config = cfg,
                    zIndex = 0f
                )
                .background(
                    Brush.linearGradient(
                        listOf(
                            ScoldColors.Crimson,
                            ScoldColors.AccentEnd,
                            Color(0xFF0EA5E9),
                            Color(0xFF10B981)
                        )
                    )
                )
        ) {
            Box(
                modifier = Modifier
                    .size(64.dp)
                    .align(Alignment.TopStart)
                    .padding(10.dp)
                    .clip(CircleShape)
                    .background(Color(0xFFFDE047).copy(alpha = 0.9f))
            )
            Box(
                modifier = Modifier
                    .size(72.dp)
                    .align(Alignment.BottomEnd)
                    .padding(8.dp)
                    .clip(CircleShape)
                    .background(Color(0xFFF43F5E).copy(alpha = 0.85f))
            )
            Box(
                modifier = Modifier
                    .width(90.dp)
                    .height(22.dp)
                    .align(Alignment.Center)
                    .clip(CircleShape)
                    .background(Color.White.copy(alpha = 0.72f))
            )
        }
        ProvideLiquidGlassEnvironment(
            config = cfg,
            hazeState = previewHaze,
            layerBackdrop = previewBackdrop
        ) {
            Row(
                modifier = Modifier
                    .matchParentSize()
                    .padding(12.dp),
                horizontalArrangement = Arrangement.spacedBy(10.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .height(68.dp)
                        .unifiedGlassSurface(
                            shape = RoundedCornerShape((corner * 0.8f).coerceIn(8.dp, 28.dp)),
                            cornerRadiusForSheen = (corner * 0.8f).coerceIn(8.dp, 28.dp),
                            elevated = true,
                            preferRefraction = true
                        ),
                    contentAlignment = Alignment.Center
                ) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Text(
                            text = if (cfg.canBackdropRefract) "Liquid Glass" else "Glass Layer",
                            color = if (cfg.isLightGlass) Color(0xFF0E1116) else Color.White,
                            fontSize = 11.5.sp
                        )
                        Text(
                            text = if (cfg.canBackdropRefract) "AGSL Lens + Blur" else cfg.profile.label,
                            color = if (cfg.isLightGlass) Color(0xFF334155) else Color.White.copy(alpha = 0.78f),
                            fontSize = 9.5.sp
                        )
                    }
                }
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .height(68.dp)
                        .unifiedGlassSurface(
                            shape = RoundedCornerShape((corner * 0.8f).coerceIn(8.dp, 28.dp)),
                            cornerRadiusForSheen = (corner * 0.8f).coerceIn(8.dp, 28.dp),
                            elevated = false,
                            preferRefraction = false
                        ),
                    contentAlignment = Alignment.Center
                ) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Text(
                            text = "Haze Blur",
                            color = if (cfg.isLightGlass) Color(0xFF0E1116) else Color.White,
                            fontSize = 11.5.sp
                        )
                        Text(
                            text = if (cfg.canHardwareBlur) "${cfg.effectiveBlurRadiusDp.toInt()}dp · ${(cfg.profile.hazeScale * 100).toInt()}%" else "Disabled",
                            color = if (cfg.isLightGlass) Color(0xFF334155) else Color.White.copy(alpha = 0.78f),
                            fontSize = 9.5.sp
                        )
                    }
                }
            }
        }
    }
}
