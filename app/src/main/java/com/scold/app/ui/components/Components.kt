package com.scold.app.ui.components

import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.BookmarkAdd
import androidx.compose.material.icons.outlined.BookmarkRemove
import androidx.compose.material.icons.outlined.Info
import androidx.compose.material.icons.outlined.RemoveCircleOutline
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.ChevronRight
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.BookmarkAdd
import androidx.compose.material.icons.rounded.BookmarkRemove
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.Info
import androidx.compose.material.icons.rounded.Movie
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Star
import androidx.compose.material.icons.rounded.Tune
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import coil.compose.AsyncImage
import coil.request.ImageRequest
import com.scold.app.data.model.ContinueWatchingItem
import com.scold.app.data.model.HomeSection
import com.scold.app.data.model.MediaItem
import com.scold.app.ui.theme.ScoldColors
import kotlinx.coroutines.delay

@Composable
fun ScoldBrandMark(
    modifier: Modifier = Modifier,
    textColor: Color = ScoldColors.TextPrimary
) {
    Row(
        modifier = modifier,
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        Box(
            modifier = Modifier
                .size(29.dp)
                .adaptiveShadow(elevation = 8.dp, shape = RoundedCornerShape(10.dp), ambientAlpha = 0.65f)
                .clip(RoundedCornerShape(10.dp))
                .background(ScoldColors.AccentBrush)
                .border(
                    0.9.dp,
                    Brush.linearGradient(
                        listOf(Color.White.copy(alpha = 0.62f), Color.White.copy(alpha = 0.14f))
                    ),
                    RoundedCornerShape(10.dp)
                )
                .liquidInnerSheen(cornerRadius = 10.dp, topAlpha = 0.28f),
            contentAlignment = Alignment.Center
        ) {
            Text(
                text = "S",
                color = Color.White,
                fontWeight = FontWeight.Black,
                fontSize = 16.sp
            )
        }
        Text(
            text = "scold",
            style = MaterialTheme.typography.titleLarge.copy(
                fontWeight = FontWeight.ExtraBold,
                letterSpacing = (-0.2).sp,
                fontSize = 20.sp
            ),
            color = textColor
        )
    }
}

@Composable
fun GlassCircleButton(
    icon: ImageVector,
    contentDescription: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    size: Dp = 40.dp,
    iconSize: Dp = 20.dp,
    tint: Color = Color.White,
    containerColor: Color = Color(0x8816181E)
) {
    val pearl = ScoldColors.GlassPearlHighlight
    val amber = ScoldColors.GlassAmberRim
    val fallbackFill = Brush.verticalGradient(
        listOf(
            containerColor.copy(alpha = (containerColor.alpha + 0.14f).coerceAtMost(0.95f)),
            containerColor.copy(alpha = (containerColor.alpha * 0.88f).coerceAtLeast(0.18f)),
            ScoldColors.GlassWarmTint.copy(alpha = (containerColor.alpha * 0.72f).coerceAtLeast(0.16f))
        )
    )
    val fallbackBorder = Brush.linearGradient(
        listOf(
            pearl.copy(alpha = 0.44f),
            amber.copy(alpha = 0.22f),
            Color.White.copy(alpha = 0.10f),
            pearl.copy(alpha = 0.22f)
        )
    )
    Box(
        modifier = modifier
            .size(size)
            .unifiedGlassSurface(
                shape = CircleShape,
                cornerRadiusForSheen = size / 2,
                elevated = true,
                preferRefraction = false,
                surfaceAlphaOverride = containerColor.alpha.coerceIn(0.28f, 0.90f),
                borderWidth = 0.85.dp,
                fallbackFillBrush = fallbackFill,
                fallbackBorderBrush = fallbackBorder
            )
            .liquidClickable(pressedScale = 0.90f, haptic = true, onClick = onClick),
        contentAlignment = Alignment.Center
    ) {
        Icon(
            imageVector = icon,
            contentDescription = contentDescription,
            tint = tint,
            modifier = Modifier.size(iconSize)
        )
    }
}

/**
 * Selects appropriate high-clarity thumbnail dimensions for known CDNs (TMDB, MetaHub)
 * based on target [sizePx] instead of downloading multi-megabyte `/original/` assets for small posters.
 */
fun upgradeArtworkUrl(raw: String?, sizePx: Int? = null): String? {
    val url = raw?.trim().orEmpty()
    if (url.isBlank()) return null
    val target = sizePx?.takeIf { it > 0 } ?: 440
    return when {
        url.contains("image.tmdb.org/t/p/") -> {
            val tmdbSize = when {
                target <= 220 -> "w185"
                target <= 420 -> "w342"
                target <= 640 -> "w500"
                target <= 1000 -> "w780"
                else -> "w1280"
            }
            url.replace(Regex("/t/p/(w92|w154|w185|w300|w342|w500|w780|w1280|original)/"), "/t/p/$tmdbSize/")
        }
        url.contains("images.metahub.space/poster/") -> {
            val mhSize = if (target <= 300) "small" else if (target <= 700) "medium" else "large"
            url.replace(Regex("/poster/(small|medium|large)/"), "/poster/$mhSize/")
        }
        url.contains("images.metahub.space/background/") -> {
            val mhSize = if (target <= 640) "medium" else "large"
            url.replace(Regex("/background/(small|medium|large)/"), "/background/$mhSize/")
        }
        url.startsWith("//") -> "https:$url"
        else -> url
    }
}

@Composable
fun ScoldImage(
    url: String?,
    contentDescription: String?,
    modifier: Modifier = Modifier,
    headers: Map<String, String> = emptyMap(),
    contentScale: ContentScale = ContentScale.Crop,
    alignment: Alignment = Alignment.Center,
    sizePx: Int? = null
) {
    val context = LocalContext.current
    val decodeCap = sizePx?.takeIf { it > 0 } ?: 440
    val resolvedUrl = remember(url, decodeCap) { upgradeArtworkUrl(url, decodeCap) }
    var loadFailed by remember(resolvedUrl) { mutableStateOf(false) }

    if (resolvedUrl.isNullOrBlank() || loadFailed) {
        Box(
            modifier = modifier.background(ScoldColors.SurfaceElevated),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = Icons.Rounded.Movie,
                contentDescription = null,
                tint = ScoldColors.TextMuted.copy(alpha = 0.50f),
                modifier = Modifier.size(26.dp)
            )
        }
    } else {
        val cacheKey = remember(resolvedUrl, decodeCap) { "$resolvedUrl#$decodeCap" }
        val request = remember(resolvedUrl, headers, decodeCap, cacheKey) {
            ImageRequest.Builder(context)
                .data(resolvedUrl)
                .memoryCacheKey(cacheKey)
                .diskCacheKey(resolvedUrl)
                .memoryCachePolicy(coil.request.CachePolicy.ENABLED)
                .diskCachePolicy(coil.request.CachePolicy.ENABLED)
                .networkCachePolicy(coil.request.CachePolicy.ENABLED)
                .crossfade(false)
                .precision(coil.size.Precision.INEXACT)
                .allowHardware(true)
                .allowRgb565(true)
                .size(decodeCap)
                .apply {
                    if (headers.isNotEmpty()) {
                        headers.forEach { (k, v) ->
                            if (k.isNotBlank() && v.isNotBlank()) addHeader(k, v)
                        }
                    }
                }
                .build()
        }
        AsyncImage(
            model = request,
            contentDescription = contentDescription,
            contentScale = contentScale,
            alignment = alignment,
            onError = { loadFailed = true },
            modifier = modifier.background(ScoldColors.SurfaceElevated)
        )
    }
}

/**
 * Resolves the best available icon URL (typically PNG) for a CloudStream provider name,
 * checking installed plugin registeredProviders/names first and falling back to remote plugins.
 */
fun resolveProviderIconUrl(
    providerName: String,
    installedPlugins: List<com.scold.app.data.model.InstalledPlugin>,
    remotePlugins: List<com.scold.app.data.model.RemotePlugin> = emptyList(),
    stremioAddons: List<com.scold.app.data.model.StremioAddon> = emptyList()
): String? {
    if (providerName.isBlank() || providerName.equals("All", ignoreCase = true)) return null
    val norm = providerName.lowercase().replace(Regex("[^a-z0-9]"), "")
    val stremioMatch = stremioAddons.firstOrNull { addon ->
        addon.name.equals(providerName, ignoreCase = true) ||
            addon.id.equals(providerName, ignoreCase = true)
    } ?: stremioAddons.firstOrNull { addon ->
        val aNorm = addon.name.lowercase().replace(Regex("[^a-z0-9]"), "")
        aNorm.isNotEmpty() && (aNorm == norm || aNorm.contains(norm) || norm.contains(aNorm))
    }
    stremioMatch?.logoUrl?.trim()?.takeIf { it.isNotBlank() }?.let { return it }

    val installedMatch = installedPlugins.firstOrNull { plugin ->
        plugin.registeredProviders.any { it.equals(providerName, ignoreCase = true) }
    } ?: installedPlugins.firstOrNull { plugin ->
        plugin.name.equals(providerName, ignoreCase = true) ||
            plugin.internalName.equals(providerName, ignoreCase = true)
    } ?: installedPlugins.firstOrNull { plugin ->
        val pNorm = plugin.name.lowercase().replace(Regex("[^a-z0-9]"), "")
        val iNorm = plugin.internalName.lowercase().replace(Regex("[^a-z0-9]"), "")
        (pNorm.isNotEmpty() && (pNorm == norm || pNorm.contains(norm) || norm.contains(pNorm))) ||
            (iNorm.isNotEmpty() && (iNorm == norm || iNorm.contains(norm) || norm.contains(iNorm)))
    }
    val installedIcon = installedMatch?.iconUrl?.trim()?.takeIf { it.isNotBlank() }
    if (installedIcon != null) return installedIcon

    val remoteMatch = remotePlugins.firstOrNull { rp ->
        rp.name.equals(providerName, ignoreCase = true) ||
            rp.internalName.equals(providerName, ignoreCase = true)
    } ?: remotePlugins.firstOrNull { rp ->
        val pNorm = rp.name.lowercase().replace(Regex("[^a-z0-9]"), "")
        pNorm.isNotEmpty() && (pNorm == norm || pNorm.contains(norm) || norm.contains(pNorm))
    }
    return remoteMatch?.iconUrl?.trim()?.takeIf { it.isNotBlank() }
}

/**
 * Loads a provider's icon PNG cleanly on a transparent background with Fit scaling so logos
 * never clip awkwardly or display opaque square boxes inside pills.
 */
@Composable
fun ProviderPngIcon(
    iconUrl: String?,
    contentDescription: String?,
    modifier: Modifier = Modifier,
    fallback: @Composable () -> Unit
) {
    val context = LocalContext.current
    if (iconUrl.isNullOrBlank()) {
        Box(modifier = modifier, contentAlignment = Alignment.Center) { fallback() }
    } else {
        val request = remember(iconUrl) {
            ImageRequest.Builder(context)
                .data(iconUrl)
                .crossfade(true)
                .size(160)
                .build()
        }
        coil.compose.SubcomposeAsyncImage(
            model = request,
            contentDescription = contentDescription,
            contentScale = ContentScale.Fit,
            modifier = modifier,
            loading = { Box(contentAlignment = Alignment.Center) { fallback() } },
            error = { Box(contentAlignment = Alignment.Center) { fallback() } }
        )
    }
}

/**
 * Transparent PNG title logo loader with NO background fill and automatic fallback
 * to crisp styled typography if the URL is missing, blank, or fails to decode.
 */
@Composable
fun ScoldLogoImage(
    url: String?,
    title: String,
    modifier: Modifier = Modifier,
    headers: Map<String, String> = emptyMap(),
    alignment: Alignment = Alignment.CenterStart,
    fallback: @Composable () -> Unit
) {
    val context = LocalContext.current
    val normalizedPrimary = remember(url) {
        val trimmed = url?.trim().orEmpty()
        when {
            trimmed.isBlank() -> null
            trimmed.startsWith("//") -> "https:$trimmed"
            trimmed.startsWith("http://images.metahub.space", ignoreCase = true) ->
                "https://" + trimmed.removePrefix("http://")
            else -> trimmed
        }
    }
    var triedFallback by remember(normalizedPrimary) { mutableStateOf(false) }
    val activeUrl = remember(normalizedPrimary, triedFallback) {
        when {
            normalizedPrimary == null -> null
            !triedFallback -> normalizedPrimary
            normalizedPrimary.contains("/logo/medium/") ->
                normalizedPrimary.replace("/logo/medium/", "/logo/large/")
            normalizedPrimary.contains("/logo/large/") ->
                normalizedPrimary.replace("/logo/large/", "/logo/medium/")
            else -> null
        }
    }
    if (activeUrl.isNullOrBlank()) {
        Box(modifier = modifier, contentAlignment = alignment) {
            fallback()
        }
        return
    }
    val request = remember(activeUrl, headers) {
        ImageRequest.Builder(context)
            .data(activeUrl)
            .memoryCacheKey(activeUrl)
            .diskCacheKey(activeUrl)
            .memoryCachePolicy(coil.request.CachePolicy.ENABLED)
            .diskCachePolicy(coil.request.CachePolicy.ENABLED)
            .crossfade(false)
            .allowHardware(false)
            .addHeader("Accept", "image/png,image/webp,image/*;q=0.8")
            .apply {
                if (headers.isNotEmpty()) {
                    headers.forEach { (k, v) ->
                        if (k.isNotBlank() && v.isNotBlank()) addHeader(k, v)
                    }
                }
            }
            .build()
    }
    coil.compose.SubcomposeAsyncImage(
        model = request,
        contentDescription = title,
        contentScale = ContentScale.Fit,
        alignment = alignment,
        modifier = modifier,
        onError = {
            if (!triedFallback &&
                normalizedPrimary != null &&
                (normalizedPrimary.contains("/logo/medium/") || normalizedPrimary.contains("/logo/large/"))
            ) {
                triedFallback = true
            }
        },
        loading = {
            Box(contentAlignment = alignment) {
                fallback()
            }
        },
        error = {
            Box(contentAlignment = alignment) {
                fallback()
            }
        }
    )
}

@Composable
fun ShimmerBox(modifier: Modifier = Modifier) {
    val isLight = ScoldColors.isLightMode
    val reducedMotion = rememberReducedMotion()
    val shift = if (!reducedMotion) {
        val transition = rememberInfiniteTransition(label = "shimmer")
        val anim by transition.animateFloat(
            initialValue = 0f,
            targetValue = 950f,
            animationSpec = infiniteRepeatable(
                animation = tween(durationMillis = 1250, easing = LinearEasing),
                repeatMode = RepeatMode.Restart
            ),
            label = "shimmer_shift"
        )
        anim
    } else 450f

    val base = if (isLight) Color(0xFFE7DFD6) else Color(0x99201914)
    val peak = if (isLight) Color(0xFFF8F4EF) else Color(0xCC352920)
    val brush = Brush.linearGradient(
        colors = listOf(base, peak, base),
        start = Offset(shift - 320f, 0f),
        end = Offset(shift, 260f)
    )
    Box(
        modifier = modifier
            .background(brush)
            .border(0.6.dp, Color.White.copy(alpha = if (isLight) 0.55f else 0.08f))
    )
}

@Composable
fun HomeShimmerPlaceholder() {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp),
        verticalArrangement = Arrangement.spacedBy(24.dp)
    ) {
        repeat(2) {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                ShimmerBox(
                    modifier = Modifier
                        .width(156.dp)
                        .height(20.dp)
                        .clip(RoundedCornerShape(8.dp))
                )
                Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    repeat(3) {
                        ShimmerBox(
                            modifier = Modifier
                                .weight(1f)
                                .aspectRatio(2f / 3f)
                                .clip(RoundedCornerShape(18.dp))
                        )
                    }
                }
            }
        }
    }
}

/**
 * Full-bleed iOS 26 Liquid Glass featured hero carousel with subtle scroll parallax,
 * active-slide artwork zoom, multi-stop cinematic fade, luminous Watch Now pill,
 * frosted glass Save & Info buttons, and animated liquid pill indicators.
 */
@Composable
fun HeroCarousel(
    items: List<MediaItem>,
    myListIds: Set<String>,
    onPlayClick: (MediaItem) -> Unit,
    onMyListClick: (MediaItem) -> Unit,
    onInfoClick: (MediaItem) -> Unit,
    scrollParallaxPx: Float = 0f,
    modifier: Modifier = Modifier
) {
    if (items.isEmpty()) return
    val pagerState = rememberPagerState(pageCount = { items.size })
    val reducedMotion = rememberReducedMotion()

    LaunchedEffect(items.size, pagerState.isScrollInProgress, reducedMotion) {
        if (items.size > 1 && !pagerState.isScrollInProgress && !reducedMotion) {
            delay(7500L)
            val next = (pagerState.currentPage + 1) % items.size
            pagerState.animateScrollToPage(next)
        }
    }

    val topVignette = remember {
        Brush.verticalGradient(
            listOf(
                Color(0xCC000000),
                Color(0x4D000000),
                Color.Transparent
            )
        )
    }
    val bottomVignette = remember(ScoldColors.Background) {
        Brush.verticalGradient(
            listOf(
                Color.Transparent,
                ScoldColors.Background.copy(alpha = 0.34f),
                ScoldColors.Background.copy(alpha = 0.82f),
                ScoldColors.Background
            )
        )
    }

    Box(
        modifier = modifier
            .fillMaxWidth()
            .height(500.dp)
            .clip(RoundedCornerShape(bottomStart = 28.dp, bottomEnd = 28.dp))
    ) {
        HorizontalPager(
            state = pagerState,
            beyondViewportPageCount = 1,
            key = { items[it].id },
            modifier = Modifier.fillMaxSize()
        ) { page ->
            val item = items[page]
            val inMyList = item.id in myListIds
            val isActive = pagerState.currentPage == page
            val zoom by animateFloatAsState(
                targetValue = if (isActive && !reducedMotion) 1.035f else 1f,
                animationSpec = tween(durationMillis = 1600),
                label = "hero_zoom"
            )

            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .clickable { onInfoClick(item) }
            ) {
                ScoldImage(
                    url = item.backgroundUrl ?: item.posterUrl,
                    headers = item.posterHeaders,
                    contentDescription = item.title,
                    sizePx = 1080,
                    modifier = Modifier
                        .fillMaxSize()
                        .graphicsLayer {
                            translationY = scrollParallaxPx * 0.35f
                            scaleX = zoom
                            scaleY = zoom
                        }
                )
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(155.dp)
                        .background(topVignette)
                )
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(350.dp)
                        .align(Alignment.BottomCenter)
                        .background(bottomVignette)
                )

                Column(
                    modifier = Modifier
                        .align(Alignment.BottomCenter)
                        .fillMaxWidth()
                        .padding(horizontal = 20.dp)
                        .padding(bottom = if (items.size > 1) 34.dp else 18.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        SmallPill(text = item.providerName, highlight = true, forceDarkGlass = true)
                        SmallPill(text = item.type, forceDarkGlass = true)
                        item.year?.let { SmallPill(text = it.toString(), forceDarkGlass = true) }
                        item.rating?.let { r -> SmallPill(text = "★ $r", isRating = true, forceDarkGlass = true) }
                        item.quality?.let { q ->
                            val cleanQ = if (q.equals("FourK", true) || q.equals("2160p", true)) "4K" else q
                            SmallPill(text = cleanQ, forceDarkGlass = true)
                        }
                    }

                    Spacer(modifier = Modifier.height(12.dp))

                    Text(
                        text = item.title,
                        style = MaterialTheme.typography.displaySmall.copy(
                            fontSize = 31.sp,
                            lineHeight = 35.sp,
                            letterSpacing = (-0.8).sp,
                            color = Color.White
                        ),
                        textAlign = TextAlign.Center,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis
                    )

                    if (!item.plot.isNullOrBlank()) {
                        Spacer(modifier = Modifier.height(7.dp))
                        Text(
                            text = item.plot,
                            style = MaterialTheme.typography.bodySmall.copy(
                                color = Color.White.copy(alpha = 0.78f),
                                fontSize = 12.5.sp,
                                lineHeight = 17.sp
                            ),
                            textAlign = TextAlign.Center,
                            maxLines = 2,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier.padding(horizontal = 8.dp)
                        )
                    }

                    Spacer(modifier = Modifier.height(20.dp))

                    // iOS 26 Liquid Glass Hero Action Bar
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.Center,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Box(
                            modifier = Modifier
                                .height(48.dp)
                                .width(174.dp)
                                .clip(CircleShape)
                                .background(
                                    Brush.linearGradient(
                                        listOf(ScoldColors.GlassPearlHighlight, Color(0xFFE4E7EE))
                                    ),
                                    CircleShape
                                )
                                .border(
                                    1.dp,
                                    Brush.verticalGradient(
                                        listOf(Color.White, ScoldColors.GlassAmberRim.copy(alpha = 0.55f))
                                    ),
                                    CircleShape
                                )
                                .liquidClickable(pressedScale = 0.94f, haptic = true) { onPlayClick(item) },
                            contentAlignment = Alignment.Center
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(5.dp)
                            ) {
                                Icon(
                                    Icons.Rounded.PlayArrow,
                                    contentDescription = null,
                                    tint = Color(0xFF0E1116),
                                    modifier = Modifier.size(22.dp)
                                )
                                Text(
                                    "Watch Now",
                                    color = Color(0xFF0E1116),
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 14.sp
                                )
                            }
                        }

                        Spacer(Modifier.width(10.dp))

                        Box(
                            modifier = Modifier
                                .height(48.dp)
                                .clip(CircleShape)
                                .background(
                                    Brush.verticalGradient(
                                        listOf(
                                            if (inMyList) ScoldColors.Crimson.copy(alpha = 0.34f) else Color(0x38FFFFFF),
                                            if (inMyList) ScoldColors.AccentEnd.copy(alpha = 0.24f) else Color(0x52181A20)
                                        )
                                    ),
                                    CircleShape
                                )
                                .border(
                                    0.9.dp,
                                    Brush.linearGradient(
                                        listOf(
                                            ScoldColors.GlassPearlHighlight.copy(alpha = 0.48f),
                                            if (inMyList) ScoldColors.Crimson.copy(alpha = 0.65f) else ScoldColors.GlassAmberRim.copy(alpha = 0.26f)
                                        )
                                    ),
                                    CircleShape
                                )
                                .liquidInnerSheen(cornerRadius = 24.dp, topAlpha = 0.22f)
                                .liquidClickable(pressedScale = 0.94f, haptic = true) { onMyListClick(item) },
                            contentAlignment = Alignment.Center
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 16.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(5.dp)
                            ) {
                                Icon(
                                    if (inMyList) Icons.Rounded.Check else Icons.Rounded.Add,
                                    contentDescription = null,
                                    tint = if (inMyList) ScoldColors.CrimsonBright else Color.White,
                                    modifier = Modifier.size(18.dp)
                                )
                                Text(
                                    if (inMyList) "Saved" else "List",
                                    color = Color.White,
                                    fontWeight = FontWeight.SemiBold,
                                    fontSize = 13.sp
                                )
                            }
                        }

                        Spacer(Modifier.width(10.dp))

                        GlassCircleButton(
                            icon = Icons.Rounded.Info,
                            contentDescription = "Details",
                            onClick = { onInfoClick(item) },
                            size = 48.dp,
                            iconSize = 20.dp,
                            containerColor = Color(0x6616181D)
                        )
                    }
                }
            }
        }

        if (items.size > 1) {
            Row(
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .padding(bottom = 12.dp),
                horizontalArrangement = Arrangement.spacedBy(6.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                repeat(items.size) { index ->
                    val selected = pagerState.currentPage == index
                    val width by animateDpAsState(
                        targetValue = if (selected) 24.dp else 6.dp,
                        label = "dot_w"
                    )
                    Box(
                        modifier = Modifier
                            .height(5.dp)
                            .width(width)
                            .clip(CircleShape)
                            .background(
                                if (selected) ScoldColors.AccentBrush
                                else Brush.horizontalGradient(
                                    listOf(Color.White.copy(alpha = 0.34f), Color.White.copy(alpha = 0.24f))
                                )
                            )
                    )
                }
            }
        }
    }
}

@Composable
fun SmallPill(
    text: String,
    highlight: Boolean = false,
    isRating: Boolean = false,
    forceDarkGlass: Boolean = false
) {
    val bg = when {
        highlight -> ScoldColors.Crimson.copy(alpha = 0.28f)
        isRating -> Color(0x991C1F26)
        forceDarkGlass -> Color(0x7016181D)
        else -> ScoldColors.GlassFill
    }
    val borderColor = when {
        highlight -> ScoldColors.Crimson.copy(alpha = 0.68f)
        isRating -> ScoldColors.Gold.copy(alpha = 0.50f)
        forceDarkGlass -> ScoldColors.GlassPearlHighlight.copy(alpha = 0.26f)
        else -> ScoldColors.GlassBorder
    }
    val txtColor = when {
        highlight -> ScoldColors.CrimsonBright
        isRating -> ScoldColors.Gold
        forceDarkGlass -> Color.White
        else -> ScoldColors.TextPrimary
    }
    Surface(
        shape = CircleShape,
        color = bg,
        border = BorderStroke(0.7.dp, borderColor)
    ) {
        Text(
            text = text,
            color = txtColor,
            fontSize = 10.sp,
            fontWeight = FontWeight.Bold,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            modifier = Modifier.padding(horizontal = 9.dp, vertical = 3.5.dp)
        )
    }
}

private val PosterBottomScrim = Brush.verticalGradient(listOf(Color.Transparent, Color(0x73000000)))
private val ContinueWatchingScrim = Brush.verticalGradient(
    listOf(Color(0x1A000000), Color(0x40000000), Color(0xCC000000))
)

@Composable
fun SectionRow(
    section: HomeSection,
    showRatingBadges: Boolean = true,
    showProviderBadges: Boolean = false,
    onItemClick: (MediaItem) -> Unit
) {
    Column(modifier = Modifier.fillMaxWidth()) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 8.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(9.dp),
                modifier = Modifier.weight(1f)
            ) {
                Box(
                    modifier = Modifier
                        .width(3.5.dp)
                        .height(17.dp)
                        .clip(CircleShape)
                        .background(ScoldColors.AccentBrush)
                )
                Text(
                    text = section.title,
                    style = MaterialTheme.typography.titleLarge,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
            LiquidGlassPill {
                Text(
                    text = section.providerName,
                    style = MaterialTheme.typography.labelSmall.copy(fontSize = 9.5.sp),
                    color = ScoldColors.TextSecondary,
                    modifier = Modifier.padding(horizontal = 9.dp, vertical = 3.5.dp)
                )
            }
        }
        LazyRow(
            contentPadding = PaddingValues(horizontal = 16.dp),
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            items(
                items = section.items,
                key = { it.id },
                contentType = { if (section.isHorizontal) "poster_h" else "poster_v" }
            ) { item ->
                if (section.isHorizontal) {
                    MediaPosterCard(
                        item = item,
                        onClick = { onItemClick(item) },
                        width = 228.dp,
                        aspectRatio = 16f / 9f,
                        showRatingBadge = showRatingBadges,
                        showProviderBadge = showProviderBadges,
                        imageSizePx = 560
                    )
                } else {
                    MediaPosterCard(
                        item = item,
                        onClick = { onItemClick(item) },
                        width = 132.dp,
                        aspectRatio = 2f / 3f,
                        showRatingBadge = showRatingBadges,
                        showProviderBadge = showProviderBadges,
                        imageSizePx = 400
                    )
                }
            }
        }
    }
}

@Composable
fun MediaPosterCard(
    item: MediaItem,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    width: Dp? = null,
    aspectRatio: Float = 2f / 3f,
    showProviderBadge: Boolean = false,
    showRatingBadge: Boolean = true,
    imageSizePx: Int = 420,
    onLongClick: (() -> Unit)? = null
) {
    val sizeModifier = if (width != null) modifier.width(width) else modifier.fillMaxWidth()
    val cardShape = RoundedCornerShape(18.dp)
    Column(
        modifier = sizeModifier.liquidCombinedClickable(
            pressedScale = 0.94f,
            haptic = onLongClick != null,
            onLongClick = onLongClick,
            onClick = onClick
        )
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .aspectRatio(aspectRatio)
                .adaptiveShadow(elevation = 14.dp, shape = cardShape, ambientAlpha = 0.68f, spotAlpha = 0.85f)
                .clip(cardShape)
                .border(
                    0.85.dp,
                    Brush.linearGradient(
                        listOf(
                            Color.White.copy(alpha = if (ScoldColors.isLightMode) 0.7f else 0.22f),
                            Color.White.copy(alpha = 0.05f),
                            ScoldColors.AccentEnd.copy(alpha = 0.14f)
                        )
                    ),
                    cardShape
                )
        ) {
            ScoldImage(
                url = item.posterUrl,
                headers = item.posterHeaders,
                contentDescription = item.title,
                sizePx = imageSizePx,
                modifier = Modifier.fillMaxSize()
            )
            // Top subtle specular reflection band
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(44.dp)
                    .align(Alignment.TopCenter)
                    .background(
                        Brush.verticalGradient(
                            listOf(Color.White.copy(alpha = 0.10f), Color.Transparent)
                        )
                    )
            )
            // Soft bottom rim fade
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(50.dp)
                    .align(Alignment.BottomCenter)
                    .background(PosterBottomScrim)
            )
            if (showRatingBadge && item.rating != null) {
                Surface(
                    color = Color(0xB8201914),
                    shape = CircleShape,
                    border = BorderStroke(0.65.dp, ScoldColors.GlassPearlHighlight.copy(alpha = 0.24f)),
                    modifier = Modifier
                        .align(Alignment.TopEnd)
                        .padding(7.dp)
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 6.5.dp, vertical = 2.5.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(2.5.dp)
                    ) {
                        Icon(
                            Icons.Rounded.Star,
                            contentDescription = null,
                            tint = ScoldColors.Gold,
                            modifier = Modifier.size(10.dp)
                        )
                        Text(
                            text = item.rating,
                            fontSize = 9.5.sp,
                            fontWeight = FontWeight.Bold,
                            color = Color.White
                        )
                    }
                }
            }
            if (showProviderBadge) {
                Surface(
                    color = Color(0xCC1E1713),
                    shape = CircleShape,
                    border = BorderStroke(0.6.dp, ScoldColors.Crimson.copy(alpha = 0.65f)),
                    modifier = Modifier
                        .align(Alignment.TopStart)
                        .padding(7.dp)
                ) {
                    Text(
                        text = item.providerName,
                        fontSize = 8.5.sp,
                        fontWeight = FontWeight.Bold,
                        color = ScoldColors.CrimsonBright,
                        maxLines = 1,
                        modifier = Modifier.padding(horizontal = 6.5.dp, vertical = 2.5.dp)
                    )
                }
            }
        }
        Spacer(modifier = Modifier.height(7.dp))
        Text(
            text = item.title,
            style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.SemiBold),
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            modifier = Modifier.padding(horizontal = 2.dp)
        )
        val subText = remember(item.year, item.quality) {
            buildString {
                item.year?.let { append(it) }
                if (item.quality != null) {
                    if (isNotEmpty()) append(" • ")
                    append(item.quality)
                }
            }
        }
        if (subText.isNotEmpty()) {
            Text(
                text = subText,
                style = MaterialTheme.typography.bodySmall.copy(fontSize = 10.5.sp),
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier.padding(horizontal = 2.dp)
            )
        }
    }
}

@Composable
fun ContinueWatchingCard(
    item: ContinueWatchingItem,
    onResumeClick: () -> Unit,
    onRemoveClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val cardShape = RoundedCornerShape(20.dp)
    LiquidGlassPanel(
        shape = cardShape,
        cornerRadiusForSheen = 20.dp,
        modifier = modifier
            .width(224.dp)
            .liquidClickable(pressedScale = 0.95f, haptic = true, onClick = onResumeClick)
    ) {
        Column {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .aspectRatio(16f / 9f)
                    .clip(RoundedCornerShape(topStart = 20.dp, topEnd = 20.dp))
            ) {
                ScoldImage(
                    url = item.backgroundUrl ?: item.posterUrl,
                    contentDescription = item.title,
                    sizePx = 560,
                    modifier = Modifier.fillMaxSize()
                )
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(ContinueWatchingScrim)
                )
                // Translucent Liquid Glass Play Lens
                Box(
                    modifier = Modifier
                        .align(Alignment.Center)
                        .size(44.dp)
                        .clip(CircleShape)
                        .background(
                            Brush.verticalGradient(
                                listOf(Color(0xE0FFFFFF), Color(0xA6D0D5DD))
                            ),
                            CircleShape
                        )
                        .border(1.dp, ScoldColors.GlassPearlHighlight, CircleShape),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        Icons.Rounded.PlayArrow,
                        contentDescription = "Resume",
                        tint = Color(0xFF0E1116),
                        modifier = Modifier.size(23.dp)
                    )
                }
                item.remainingLabel?.let { left ->
                    Surface(
                        shape = CircleShape,
                        color = Color(0xB814161A),
                        border = BorderStroke(0.6.dp, ScoldColors.GlassPearlHighlight.copy(alpha = 0.22f)),
                        modifier = Modifier
                            .align(Alignment.BottomStart)
                            .padding(start = 9.dp, bottom = 11.dp)
                    ) {
                        Text(
                            text = left,
                            fontSize = 9.5.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = Color.White,
                            modifier = Modifier.padding(horizontal = 7.5.dp, vertical = 2.5.dp)
                        )
                    }
                }
                GlassCircleButton(
                    icon = Icons.Rounded.Close,
                    contentDescription = "Remove",
                    onClick = onRemoveClick,
                    size = 26.dp,
                    iconSize = 14.dp,
                    containerColor = Color(0xAA1D1612),
                    modifier = Modifier
                        .align(Alignment.TopEnd)
                        .padding(7.dp)
                )
                // Glowing electric Liquid Glass progress bar
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(3.5.dp)
                        .align(Alignment.BottomCenter)
                        .background(Color.White.copy(alpha = 0.20f))
                ) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth(item.progress.coerceIn(0.03f, 1f))
                            .height(3.5.dp)
                            .background(ScoldColors.AccentBrush)
                    )
                }
            }
            Column(modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp)) {
                Text(
                    text = item.title,
                    style = MaterialTheme.typography.labelMedium.copy(fontSize = 13.sp, fontWeight = FontWeight.SemiBold),
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = item.episodeLabel ?: item.providerName,
                    style = MaterialTheme.typography.bodySmall.copy(fontSize = 11.sp),
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }
    }
}

@Composable
fun StatusDot(status: Int) {
    val (color, label) = when (status) {
        1 -> ScoldColors.Success to "OK"
        2 -> ScoldColors.Warning to "Slow"
        3 -> ScoldColors.Verified to "Beta"
        else -> ScoldColors.Danger to "Down"
    }
    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(4.dp)
    ) {
        Box(
            modifier = Modifier
                .size(6.dp)
                .clip(CircleShape)
                .background(color)
        )
        Text(text = label, fontSize = 10.sp, fontWeight = FontWeight.SemiBold, color = color)
    }
}

@Composable
fun AddRepoDialog(
    onDismiss: () -> Unit,
    onAdd: (String) -> Unit
) {
    var urlText by remember { mutableStateOf("") }
    LiquidModalBackdrop(onDismiss = onDismiss) {
        LiquidGlassPanel(
            shape = RoundedCornerShape(28.dp),
            cornerRadiusForSheen = 28.dp,
            elevated = true,
            preferRefraction = true,
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp)
                .clickable(enabled = false) {}
        ) {
            Column(
                modifier = Modifier.padding(22.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Text("Add CloudStream Repository", style = MaterialTheme.typography.titleLarge)
                Text(
                    "Paste any repo.json, plugins.json, GitHub repo URL, cloudstreamrepo:// link, or shortcode (official, mega, phisher, csx, cnc, dogior, luna).",
                    style = MaterialTheme.typography.bodyMedium
                )
                OutlinedTextField(
                    value = urlText,
                    onValueChange = { urlText = it },
                    placeholder = { Text("phisher or https://.../repo.json", fontSize = 12.sp, color = ScoldColors.TextMuted) },
                    singleLine = true,
                    shape = RoundedCornerShape(16.dp),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = ScoldColors.Crimson,
                        unfocusedBorderColor = ScoldColors.Border,
                        focusedContainerColor = ScoldColors.GlassFill,
                        unfocusedContainerColor = ScoldColors.GlassFill,
                        focusedTextColor = ScoldColors.TextPrimary,
                        unfocusedTextColor = ScoldColors.TextPrimary,
                        cursorColor = ScoldColors.Crimson
                    ),
                    modifier = Modifier.fillMaxWidth()
                )
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.End,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    TextButton(onClick = onDismiss) {
                        Text("Cancel", color = ScoldColors.TextSecondary)
                    }
                    Spacer(Modifier.width(8.dp))
                    Button(
                        onClick = {
                            if (urlText.isNotBlank()) {
                                onAdd(urlText.trim())
                                onDismiss()
                            }
                        },
                        shape = CircleShape,
                        colors = ButtonDefaults.buttonColors(
                            containerColor = ScoldColors.TextPrimary,
                            contentColor = ScoldColors.Background
                        )
                    ) {
                        Text("Add Repo", fontWeight = FontWeight.Bold)
                    }
                }
            }
        }
    }
}

@Composable
fun AddStremioAddonDialog(
    onDismiss: () -> Unit,
    onAdd: (String) -> Unit
) {
    var urlText by remember { mutableStateOf("") }
    LiquidModalBackdrop(onDismiss = onDismiss) {
        LiquidGlassPanel(
            shape = RoundedCornerShape(28.dp),
            cornerRadiusForSheen = 28.dp,
            elevated = true,
            preferRefraction = true,
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp)
                .clickable(enabled = false) {}
        ) {
            Column(
                modifier = Modifier.padding(22.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Text("Install Stremio Add-on", style = MaterialTheme.typography.titleLarge)
                Text(
                    "Paste any Stremio add-on installation URL (https://.../manifest.json, stremio://..., or a configure link).",
                    style = MaterialTheme.typography.bodyMedium
                )
                OutlinedTextField(
                    value = urlText,
                    onValueChange = { urlText = it },
                    placeholder = {
                        Text(
                            "https://v3-cinemeta.strem.io/manifest.json",
                            fontSize = 12.sp,
                            color = ScoldColors.TextMuted
                        )
                    },
                    singleLine = true,
                    shape = RoundedCornerShape(16.dp),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = ScoldColors.Crimson,
                        unfocusedBorderColor = ScoldColors.Border,
                        focusedContainerColor = ScoldColors.GlassFill,
                        unfocusedContainerColor = ScoldColors.GlassFill,
                        focusedTextColor = ScoldColors.TextPrimary,
                        unfocusedTextColor = ScoldColors.TextPrimary,
                        cursorColor = ScoldColors.Crimson
                    ),
                    modifier = Modifier.fillMaxWidth()
                )
                Text(
                    "Note: Catalog, metadata, subtitle, and HTTP/Debrid stream add-ons work natively inside Scold. Raw P2P infoHash-only torrents are not streamed directly.",
                    fontSize = 11.sp,
                    color = ScoldColors.TextMuted,
                    lineHeight = 15.sp
                )
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.End,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    TextButton(onClick = onDismiss) {
                        Text("Cancel", color = ScoldColors.TextSecondary)
                    }
                    Spacer(Modifier.width(8.dp))
                    Button(
                        onClick = {
                            if (urlText.isNotBlank()) {
                                onAdd(urlText.trim())
                                onDismiss()
                            }
                        },
                        shape = CircleShape,
                        colors = ButtonDefaults.buttonColors(
                            containerColor = ScoldColors.TextPrimary,
                            contentColor = ScoldColors.Background
                        )
                    ) {
                        Text("Install Add-on", fontWeight = FontWeight.Bold)
                    }
                }
            }
        }
    }
}

/**
 * Clean, modern popup modal matching the exact Image 4 design with a smooth
 * fade + scale modal transition (no expanding/flying poster morph).
 */
@Composable
fun KeepWatchingOptionsModal(
    item: ContinueWatchingItem,
    onDismiss: () -> Unit,
    onResume: () -> Unit,
    onOpenDetails: () -> Unit,
    onRemove: () -> Unit
) {
    val episodeFullLine = remember(item.season, item.episode, item.episodeLabel, item.type) {
        when {
            item.season != null && item.episode != null -> "Season ${item.season}  •  Episode ${item.episode}"
            !item.episodeLabel.isNullOrBlank() -> item.episodeLabel
            else -> item.type
        }
    }
    val episodeShortLine = remember(item.season, item.episode, item.episodeLabel) {
        when {
            item.episode != null -> "Episode ${item.episode}"
            !item.episodeLabel.isNullOrBlank() -> item.episodeLabel
            else -> "Continue"
        }
    }
    SmoothPosterModalHost(
        onDismiss = onDismiss
    ) { animateDismiss ->
        Column(
            modifier = Modifier.padding(horizontal = 14.dp, vertical = 14.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            // Header: Poster thumbnail + Title/Meta/Glowing Progress Bar + X button
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Box(
                    modifier = Modifier
                        .width(46.dp)
                        .height(66.dp)
                        .clip(RoundedCornerShape(10.dp))
                        .border(0.8.dp, ScoldColors.Border, RoundedCornerShape(10.dp))
                ) {
                    ScoldImage(
                        url = item.posterUrl ?: item.backgroundUrl,
                        contentDescription = item.title,
                        sizePx = 240,
                        modifier = Modifier.fillMaxSize()
                    )
                }
                Column(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Column(
                            modifier = Modifier.weight(1f),
                            verticalArrangement = Arrangement.spacedBy(3.dp)
                        ) {
                            Text(
                                text = item.title,
                                color = ScoldColors.TextPrimary,
                                fontSize = 15.5.sp,
                                fontWeight = FontWeight.Bold,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            Text(
                                text = listOfNotNull(episodeFullLine, item.remainingLabel).joinToString("  •  "),
                                fontSize = 12.sp,
                                color = ScoldColors.TextSecondary,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                        Spacer(Modifier.width(8.dp))
                        Box(
                            modifier = Modifier
                                .size(34.dp)
                                .clip(CircleShape)
                                .background(
                                    if (ScoldColors.isLightMode) Color.Black.copy(alpha = 0.06f)
                                    else Color.White.copy(alpha = 0.10f)
                                )
                                .border(0.8.dp, ScoldColors.Border, CircleShape)
                                .liquidClickable(pressedScale = 0.9f, haptic = true) { animateDismiss {} },
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Close,
                                contentDescription = "Close",
                                tint = ScoldColors.TextSecondary,
                                modifier = Modifier.size(17.dp)
                            )
                        }
                    }
                    if (item.durationMs > 0L) {
                        ModalThemedProgressBar(progress = item.progress)
                    }
                }
            }

            Spacer(Modifier.height(2.dp))

            Column(verticalArrangement = Arrangement.spacedBy(7.dp)) {
                QuickActionOptionRow(
                    icon = Icons.Rounded.PlayArrow,
                    title = "Resume Watching",
                    subtitle = listOfNotNull(episodeShortLine, item.remainingLabel).joinToString("  •  "),
                    style = QuickActionCardStyle.PrimaryAccent,
                    onClick = { animateDismiss(onResume) }
                )
                QuickActionOptionRow(
                    icon = Icons.Outlined.Info,
                    title = "Page Details",
                    subtitle = "View full info, episodes & sources",
                    style = QuickActionCardStyle.NeutralGlass,
                    showChevron = true,
                    onClick = { animateDismiss(onOpenDetails) }
                )
                QuickActionOptionRow(
                    icon = Icons.Outlined.RemoveCircleOutline,
                    title = "Remove from Keep Watching",
                    subtitle = "Hide this title from your continue row",
                    style = QuickActionCardStyle.Destructive,
                    onClick = { animateDismiss(onRemove) }
                )
            }
        }
    }
}

/**
 * Sleek theme-adaptive popup triggered when holding (long-pressing) any poster.
 * Honors all Scold Appearance themes, accents, gradients, and surface styles.
 */
@Composable
fun PosterQuickActionsModal(
    item: MediaItem,
    inMyList: Boolean,
    keepWatchingItem: ContinueWatchingItem? = null,
    onDismiss: () -> Unit,
    onResume: (() -> Unit)? = null,
    onChooseStream: () -> Unit,
    onToggleMyList: () -> Unit,
    onOpenDetails: () -> Unit
) {
    SmoothPosterModalHost(
        onDismiss = onDismiss
    ) { animateDismiss ->
        Column(
            modifier = Modifier.padding(horizontal = 14.dp, vertical = 14.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Box(
                    modifier = Modifier
                        .width(46.dp)
                        .height(66.dp)
                        .clip(RoundedCornerShape(10.dp))
                        .border(0.8.dp, ScoldColors.Border, RoundedCornerShape(10.dp))
                ) {
                    ScoldImage(
                        url = item.posterUrl ?: item.backgroundUrl,
                        headers = item.posterHeaders,
                        contentDescription = item.title,
                        sizePx = 220,
                        modifier = Modifier.fillMaxSize()
                    )
                }
                Column(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Column(
                            modifier = Modifier.weight(1f),
                            verticalArrangement = Arrangement.spacedBy(3.dp)
                        ) {
                            Text(
                                text = item.title,
                                color = ScoldColors.TextPrimary,
                                fontSize = 15.5.sp,
                                fontWeight = FontWeight.Bold,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            val meta = listOfNotNull(
                                item.type.takeIf { it.isNotBlank() },
                                item.year?.toString(),
                                item.rating?.let { "★ $it" }
                            ).joinToString("  •  ")
                            if (meta.isNotBlank()) {
                                Text(
                                    text = meta,
                                    fontSize = 12.sp,
                                    color = ScoldColors.TextSecondary,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                        }
                        Spacer(Modifier.width(8.dp))
                        Box(
                            modifier = Modifier
                                .size(34.dp)
                                .clip(CircleShape)
                                .background(
                                    if (ScoldColors.isLightMode) Color.Black.copy(alpha = 0.06f)
                                    else Color.White.copy(alpha = 0.10f)
                                )
                                .border(0.8.dp, ScoldColors.Border, CircleShape)
                                .liquidClickable(pressedScale = 0.9f, haptic = true) { animateDismiss {} },
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Close,
                                contentDescription = "Close",
                                tint = ScoldColors.TextSecondary,
                                modifier = Modifier.size(17.dp)
                            )
                        }
                    }
                    if (keepWatchingItem != null && keepWatchingItem.durationMs > 0L) {
                        ModalThemedProgressBar(progress = keepWatchingItem.progress)
                    }
                }
            }

            Column(verticalArrangement = Arrangement.spacedBy(7.dp)) {
                val hasResume = keepWatchingItem != null && onResume != null
                if (hasResume && keepWatchingItem != null) {
                    val resumeSub = listOfNotNull(
                        keepWatchingItem.episodeLabel ?: keepWatchingItem.let {
                            if (it.season != null && it.episode != null) "Episode ${it.episode}" else null
                        },
                        keepWatchingItem.remainingLabel
                    ).joinToString("  •  ").ifBlank { "Continue where you left off" }
                    QuickActionOptionRow(
                        icon = Icons.Rounded.PlayArrow,
                        title = "Resume Watching",
                        subtitle = resumeSub,
                        style = QuickActionCardStyle.PrimaryAccent,
                        onClick = { animateDismiss { onResume?.invoke() } }
                    )
                }
                QuickActionOptionRow(
                    icon = Icons.Rounded.Tune,
                    title = "Choose Stream",
                    subtitle = "Pick server & quality manually",
                    style = if (hasResume) QuickActionCardStyle.NeutralGlass else QuickActionCardStyle.PrimaryAccent,
                    showChevron = hasResume,
                    onClick = { animateDismiss(onChooseStream) }
                )
                QuickActionOptionRow(
                    icon = if (inMyList) Icons.Outlined.BookmarkRemove else Icons.Outlined.BookmarkAdd,
                    title = if (inMyList) "Remove from My List" else "Add to My List",
                    subtitle = if (inMyList) "Saved in your Watchlist" else "Save for later in Library",
                    style = if (inMyList) QuickActionCardStyle.Destructive else QuickActionCardStyle.NeutralGlass,
                    showChevron = !inMyList,
                    onClick = { animateDismiss(onToggleMyList) }
                )
                QuickActionOptionRow(
                    icon = Icons.Outlined.Info,
                    title = "Page Details",
                    subtitle = "View full info, episodes & sources",
                    style = QuickActionCardStyle.NeutralGlass,
                    showChevron = true,
                    onClick = { animateDismiss(onOpenDetails) }
                )
            }
        }
    }
}

/**
 * Clean, lightweight theme-adaptive popup modal host with smooth fade + gentle scale animation.
 */
@Composable
private fun SmoothPosterModalHost(
    onDismiss: () -> Unit,
    content: @Composable (animateDismiss: (() -> Unit) -> Unit) -> Unit
) {
    val progress = remember { androidx.compose.animation.core.Animatable(0f) }
    var closing by remember { mutableStateOf(false) }
    var pendingAfterClose by remember { mutableStateOf<(() -> Unit)?>(null) }

    LaunchedEffect(Unit) {
        progress.animateTo(
            targetValue = 1f,
            animationSpec = tween(durationMillis = 190, easing = androidx.compose.animation.core.FastOutSlowInEasing)
        )
    }
    LaunchedEffect(closing) {
        if (closing) {
            progress.animateTo(
                targetValue = 0f,
                animationSpec = tween(durationMillis = 140, easing = androidx.compose.animation.core.FastOutSlowInEasing)
            )
            val after = pendingAfterClose
            pendingAfterClose = null
            onDismiss()
            after?.invoke()
        }
    }

    val triggerDismiss: (() -> Unit) -> Unit = { action ->
        if (!closing) {
            pendingAfterClose = action
            closing = true
        }
    }

    val p = progress.value.coerceIn(0f, 1f)
    val cardShape = RoundedCornerShape(22.dp)
    val isLight = ScoldColors.isLightMode
    val isAmoled = ScoldColors.isAmoledMode
    val scrimColor = if (isLight) Color(0xFF0A0D14).copy(alpha = 0.42f * p) else Color.Black.copy(alpha = 0.62f * p)
    val modalAlphaOverride = when (ScoldColors.surfaceStyle) {
        "Solid" -> 0.99f
        "Soft Glass" -> if (isLight) 0.88f else 0.72f
        "Smoky Glass" -> if (isLight) 0.92f else 0.86f
        "Frosted Glass" -> 0.90f
        else -> if (isLight) 0.88f else if (isAmoled) 0.94f else 0.84f
    }

    Dialog(
        onDismissRequest = { triggerDismiss {} },
        properties = DialogProperties(
            usePlatformDefaultWidth = false,
            decorFitsSystemWindows = false,
            dismissOnBackPress = true,
            dismissOnClickOutside = true
        )
    ) {
        CompositionLocalProvider(
            LocalHazeState provides null,
            LocalLayerBackdrop provides null
        ) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(scrimColor)
                    .clickable(
                        interactionSource = remember { androidx.compose.foundation.interaction.MutableInteractionSource() },
                        indication = null
                    ) { triggerDismiss {} },
                contentAlignment = Alignment.Center
            ) {
                Box(
                    modifier = Modifier
                        .padding(horizontal = 24.dp)
                        .fillMaxWidth()
                        .widthIn(max = 324.dp)
                        .graphicsLayer {
                            val s = 0.94f + 0.06f * p
                            scaleX = s
                            scaleY = s
                            alpha = p
                        }
                        .unifiedGlassSurface(
                            shape = cardShape,
                            cornerRadiusForSheen = 22.dp,
                            elevated = true,
                            preferRefraction = false,
                            surfaceAlphaOverride = modalAlphaOverride,
                            borderWidth = 1.dp
                        )
                        .clickable(
                            interactionSource = remember { androidx.compose.foundation.interaction.MutableInteractionSource() },
                            indication = null
                        ) {}
                ) {
                    content(triggerDismiss)
                }
            }
        }
    }
}

private enum class QuickActionCardStyle {
    PrimaryAccent,
    NeutralGlass,
    Destructive
}

@Composable
private fun ModalThemedProgressBar(progress: Float) {
    val clamped = progress.coerceIn(0.04f, 1f)
    val trackColor = if (ScoldColors.isLightMode) Color.Black.copy(alpha = 0.12f) else Color.White.copy(alpha = 0.14f)
    val fillBrush = if (ScoldColors.gradientsEnabled) {
        Brush.horizontalGradient(listOf(ScoldColors.Crimson, ScoldColors.AccentEnd))
    } else {
        Brush.horizontalGradient(listOf(ScoldColors.Crimson, ScoldColors.Crimson))
    }
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .height(14.dp),
        contentAlignment = Alignment.CenterStart
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(4.dp)
                .clip(CircleShape)
                .background(trackColor)
        )
        androidx.compose.foundation.layout.BoxWithConstraints(modifier = Modifier.fillMaxWidth()) {
            val fillWidth = maxWidth * clamped
            Box(
                modifier = Modifier
                    .width(fillWidth)
                    .height(4.dp)
                    .align(Alignment.CenterStart)
                    .clip(CircleShape)
                    .background(fillBrush)
            )
            Box(
                modifier = Modifier
                    .padding(start = (fillWidth - 5.dp).coerceAtLeast(0.dp))
                    .size(10.dp)
                    .align(Alignment.CenterStart)
                    .clip(CircleShape)
                    .background(ScoldColors.CrimsonBright)
                    .border(1.dp, ScoldColors.OnAccent.copy(alpha = 0.72f), CircleShape)
            )
        }
    }
}

@Composable
private fun QuickActionOptionRow(
    icon: ImageVector,
    title: String,
    subtitle: String,
    style: QuickActionCardStyle,
    showChevron: Boolean = false,
    onClick: () -> Unit
) {
    val shape = RoundedCornerShape(14.dp)
    val isLight = ScoldColors.isLightMode
    val isSolid = ScoldColors.surfaceStyle == "Solid"
    val gradOn = ScoldColors.gradientsEnabled
    val accent = ScoldColors.Crimson
    val accentEnd = ScoldColors.AccentEnd
    val onAccent = ScoldColors.OnAccent
    val danger = Color(0xFFE55353)

    val bgBrush = when (style) {
        QuickActionCardStyle.PrimaryAccent -> if (gradOn && !isSolid) {
            Brush.linearGradient(listOf(accent, accentEnd))
        } else {
            Brush.verticalGradient(listOf(accent, accent))
        }
        QuickActionCardStyle.NeutralGlass -> if (isSolid) {
            Brush.verticalGradient(listOf(ScoldColors.SurfaceElevated, ScoldColors.SurfaceElevated))
        } else if (isLight) {
            Brush.verticalGradient(listOf(Color.Black.copy(alpha = 0.045f), Color.Black.copy(alpha = 0.065f)))
        } else {
            Brush.verticalGradient(listOf(Color.White.copy(alpha = 0.085f), Color.White.copy(alpha = 0.045f)))
        }
        QuickActionCardStyle.Destructive -> Brush.verticalGradient(
            listOf(
                danger.copy(alpha = if (isLight) 0.14f else 0.24f),
                danger.copy(alpha = if (isLight) 0.10f else 0.16f)
            )
        )
    }
    val borderBrush = when (style) {
        QuickActionCardStyle.PrimaryAccent -> Brush.verticalGradient(
            listOf(Color.White.copy(alpha = 0.36f), Color.White.copy(alpha = 0.12f))
        )
        QuickActionCardStyle.NeutralGlass -> Brush.verticalGradient(
            listOf(ScoldColors.Border.copy(alpha = 0.85f), ScoldColors.Border.copy(alpha = 0.45f))
        )
        QuickActionCardStyle.Destructive -> Brush.verticalGradient(
            listOf(danger.copy(alpha = 0.58f), danger.copy(alpha = 0.36f))
        )
    }
    val badgeBg = when (style) {
        QuickActionCardStyle.PrimaryAccent -> onAccent.copy(alpha = 0.18f)
        QuickActionCardStyle.NeutralGlass -> if (isLight) Color.Black.copy(alpha = 0.06f) else Color.White.copy(alpha = 0.09f)
        QuickActionCardStyle.Destructive -> danger.copy(alpha = 0.20f)
    }
    val badgeBorder = when (style) {
        QuickActionCardStyle.PrimaryAccent -> onAccent.copy(alpha = 0.28f)
        QuickActionCardStyle.NeutralGlass -> ScoldColors.Border.copy(alpha = 0.65f)
        QuickActionCardStyle.Destructive -> danger.copy(alpha = 0.48f)
    }
    val titleColor = when (style) {
        QuickActionCardStyle.PrimaryAccent -> onAccent
        QuickActionCardStyle.NeutralGlass -> ScoldColors.TextPrimary
        QuickActionCardStyle.Destructive -> if (isLight) Color(0xFFB42318) else Color(0xFFFFB4B4)
    }
    val iconTint = when (style) {
        QuickActionCardStyle.PrimaryAccent -> onAccent
        QuickActionCardStyle.NeutralGlass -> ScoldColors.TextPrimary
        QuickActionCardStyle.Destructive -> if (isLight) Color(0xFFD92D20) else Color(0xFFFF6B6B)
    }
    val subtitleColor = when (style) {
        QuickActionCardStyle.PrimaryAccent -> onAccent.copy(alpha = 0.84f)
        QuickActionCardStyle.NeutralGlass -> ScoldColors.TextSecondary
        QuickActionCardStyle.Destructive -> if (isLight) Color(0xFF912018).copy(alpha = 0.82f) else Color(0xFFE0B4B4)
    }

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .let { m ->
                if (style == QuickActionCardStyle.PrimaryAccent && ScoldColors.shadowsEnabled) {
                    m.adaptiveShadow(
                        elevation = 12.dp,
                        shape = shape,
                        ambientAlpha = 0.36f,
                        spotAlpha = 0.46f
                    )
                } else m
            }
            .clip(shape)
            .background(bgBrush, shape)
            .border(0.9.dp, borderBrush, shape)
            .liquidClickable(pressedScale = 0.97f, haptic = true, onClick = onClick)
            .padding(horizontal = 11.dp, vertical = 9.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        Box(
            modifier = Modifier
                .size(34.dp)
                .clip(CircleShape)
                .background(badgeBg)
                .border(0.8.dp, badgeBorder, CircleShape),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = icon,
                contentDescription = title,
                tint = iconTint,
                modifier = Modifier.size(if (style == QuickActionCardStyle.PrimaryAccent) 19.dp else 17.dp)
            )
        }
        Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(1.dp)) {
            Text(
                text = title,
                fontSize = 13.5.sp,
                fontWeight = FontWeight.Bold,
                color = titleColor,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            Text(
                text = subtitle,
                fontSize = 10.5.sp,
                color = subtitleColor,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
        if (showChevron) {
            Icon(
                imageVector = Icons.Rounded.ChevronRight,
                contentDescription = null,
                tint = ScoldColors.TextSecondary,
                modifier = Modifier.size(20.dp)
            )
        }
    }
}
