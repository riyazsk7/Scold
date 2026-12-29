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
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Info
import androidx.compose.material.icons.rounded.Movie
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Star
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
    Box(
        modifier = modifier
            .size(size)
            .adaptiveShadow(elevation = 10.dp, shape = CircleShape, ambientAlpha = 0.65f, spotAlpha = 0.80f)
            .clip(CircleShape)
            .background(
                Brush.verticalGradient(
                    listOf(
                        containerColor.copy(alpha = (containerColor.alpha + 0.14f).coerceAtMost(0.95f)),
                        containerColor.copy(alpha = (containerColor.alpha * 0.88f).coerceAtLeast(0.18f)),
                        ScoldColors.GlassWarmTint.copy(alpha = (containerColor.alpha * 0.72f).coerceAtLeast(0.16f))
                    )
                ),
                CircleShape
            )
            .border(
                0.85.dp,
                Brush.linearGradient(
                    listOf(
                        pearl.copy(alpha = 0.44f),
                        amber.copy(alpha = 0.22f),
                        Color.White.copy(alpha = 0.10f),
                        pearl.copy(alpha = 0.22f)
                    )
                ),
                CircleShape
            )
            .adaptiveGlassSheen(cornerRadius = size / 2, topAlpha = 0.24f)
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

@Composable
fun ScoldImage(
    url: String?,
    contentDescription: String?,
    modifier: Modifier = Modifier,
    headers: Map<String, String> = emptyMap(),
    contentScale: ContentScale = ContentScale.Crop,
    sizePx: Int? = null
) {
    val context = LocalContext.current
    if (url.isNullOrBlank()) {
        Box(
            modifier = modifier.background(ScoldColors.SurfaceElevated),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = Icons.Rounded.Movie,
                contentDescription = null,
                tint = ScoldColors.TextMuted.copy(alpha = 0.55f),
                modifier = Modifier.size(28.dp)
            )
        }
    } else {
        val request = remember(url, headers, sizePx) {
            ImageRequest.Builder(context)
                .data(url)
                .crossfade(false)
                .precision(coil.size.Precision.INEXACT)
                .allowHardware(true)
                .apply {
                    if (sizePx != null && sizePx > 0) {
                        size(sizePx)
                    }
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
    remotePlugins: List<com.scold.app.data.model.RemotePlugin> = emptyList()
): String? {
    if (providerName.isBlank() || providerName.equals("All", ignoreCase = true)) return null
    val norm = providerName.lowercase().replace(Regex("[^a-z0-9]"), "")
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
    if (url.isNullOrBlank()) {
        Box(modifier = modifier, contentAlignment = alignment) {
            fallback()
        }
        return
    }
    val request = remember(url, headers) {
        ImageRequest.Builder(context)
            .data(url)
            .crossfade(true)
            .allowHardware(true)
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
                Color(0xCC0A0705),
                Color(0x4D0A0705),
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
                        item.quality?.let { q -> SmallPill(text = q, forceDarkGlass = true) }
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
                                        listOf(ScoldColors.GlassPearlHighlight, Color(0xFFF3E7D8))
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
                                    tint = Color(0xFF140E0A),
                                    modifier = Modifier.size(22.dp)
                                )
                                Text(
                                    "Watch Now",
                                    color = Color(0xFF140E0A),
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
                                            if (inMyList) ScoldColors.Crimson.copy(alpha = 0.34f) else Color(0x52FFF8EE),
                                            if (inMyList) ScoldColors.AccentEnd.copy(alpha = 0.24f) else Color(0x52241C16)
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
                            containerColor = Color(0x66221A15)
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
        isRating -> Color(0x992E220E)
        forceDarkGlass -> Color(0x70221A15)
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

private val PosterBottomScrim = Brush.verticalGradient(listOf(Color.Transparent, Color(0x730A0705)))
private val ContinueWatchingScrim = Brush.verticalGradient(
    listOf(Color(0x1A0A0705), Color(0x400A0705), Color(0xCC0A0705))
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
    imageSizePx: Int = 420
) {
    val sizeModifier = if (width != null) modifier.width(width) else modifier.fillMaxWidth()
    val cardShape = RoundedCornerShape(18.dp)
    Column(
        modifier = sizeModifier.liquidClickable(pressedScale = 0.94f, haptic = false, onClick = onClick)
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
                                listOf(Color(0xE0FFF8EE), Color(0xA6E6D4C0))
                            ),
                            CircleShape
                        )
                        .border(1.dp, ScoldColors.GlassPearlHighlight, CircleShape),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        Icons.Rounded.PlayArrow,
                        contentDescription = "Resume",
                        tint = Color(0xFF140E0A),
                        modifier = Modifier.size(23.dp)
                    )
                }
                item.remainingLabel?.let { left ->
                    Surface(
                        shape = CircleShape,
                        color = Color(0xB81A1410),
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
    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = if (ScoldColors.isLightMode) Color(0xF5FFFCFA) else Color(0xEB1E1814),
        shape = RoundedCornerShape(28.dp),
        title = {
            Text("Add CloudStream Repository", style = MaterialTheme.typography.titleLarge)
        },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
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
            }
        },
        confirmButton = {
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
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Cancel", color = ScoldColors.TextSecondary)
            }
        }
    )
}
