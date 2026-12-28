package com.scold.app.ui.components

import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.animateFloat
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
                .size(28.dp)
                .clip(RoundedCornerShape(9.dp))
                .background(ScoldColors.AccentBrush)
                .border(0.8.dp, Color.White.copy(alpha = 0.28f), RoundedCornerShape(9.dp)),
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
                letterSpacing = 0.6.sp,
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
    containerColor: Color = Color(0x8811131B)
) {
    Surface(
        shape = CircleShape,
        color = containerColor,
        border = BorderStroke(0.8.dp, ScoldColors.GlassEdgeBrush),
        modifier = modifier
            .size(size)
            .clip(CircleShape)
            .clickable(onClick = onClick)
    ) {
        Box(contentAlignment = Alignment.Center) {
            Icon(
                imageVector = icon,
                contentDescription = contentDescription,
                tint = tint,
                modifier = Modifier.size(iconSize)
            )
        }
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
                tint = ScoldColors.TextMuted.copy(alpha = 0.6f),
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

@Composable
fun ShimmerBox(modifier: Modifier = Modifier) {
    val transition = rememberInfiniteTransition(label = "shimmer")
    val shift by transition.animateFloat(
        initialValue = 0f,
        targetValue = 900f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 1200, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "shimmer_shift"
    )
    val brush = Brush.linearGradient(
        colors = listOf(
            Color(0xFF12141D),
            Color(0xFF1D2230),
            Color(0xFF12141D)
        ),
        start = Offset(shift - 300f, 0f),
        end = Offset(shift, 260f)
    )
    Box(modifier = modifier.background(brush))
}

@Composable
fun HomeShimmerPlaceholder() {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp),
        verticalArrangement = Arrangement.spacedBy(22.dp)
    ) {
        repeat(2) {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                ShimmerBox(
                    modifier = Modifier
                        .width(150.dp)
                        .height(20.dp)
                        .clip(RoundedCornerShape(6.dp))
                )
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    repeat(3) {
                        ShimmerBox(
                            modifier = Modifier
                                .weight(1f)
                                .aspectRatio(2f / 3f)
                                .clip(RoundedCornerShape(14.dp))
                        )
                    }
                }
            }
        }
    }
}

/**
 * Full-bleed Nuvio-style swipeable featured hero carousel with multi-stop vignette,
 * editorial metadata row, crisp white primary Play pill, frosted glass Save & Info buttons,
 * and animated expanding pill page indicators.
 */
@Composable
fun HeroCarousel(
    items: List<MediaItem>,
    myListIds: Set<String>,
    onPlayClick: (MediaItem) -> Unit,
    onMyListClick: (MediaItem) -> Unit,
    onInfoClick: (MediaItem) -> Unit,
    modifier: Modifier = Modifier
) {
    if (items.isEmpty()) return
    val pagerState = rememberPagerState(pageCount = { items.size })

    LaunchedEffect(items.size, pagerState.isScrollInProgress) {
        if (items.size > 1 && !pagerState.isScrollInProgress) {
            delay(7000L)
            val next = (pagerState.currentPage + 1) % items.size
            pagerState.animateScrollToPage(next)
        }
    }

    val topVignette = remember {
        Brush.verticalGradient(
            listOf(
                Color(0xD907080B),
                Color(0x5507080B),
                Color.Transparent
            )
        )
    }
    val bottomVignette = remember(ScoldColors.Background) {
        Brush.verticalGradient(
            listOf(
                Color.Transparent,
                Color(0x6607080B),
                Color(0xD807080B),
                ScoldColors.Background
            )
        )
    }

    Box(
        modifier = modifier
            .fillMaxWidth()
            .height(490.dp)
    ) {
        HorizontalPager(
            state = pagerState,
            beyondViewportPageCount = 1,
            key = { items[it].id },
            modifier = Modifier.fillMaxSize()
        ) { page ->
            val item = items[page]
            val inMyList = item.id in myListIds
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
                    modifier = Modifier.fillMaxSize()
                )
                // Soft top vignette for header controls
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(145.dp)
                        .background(topVignette)
                )
                // Seamless cinematic fade into obsidian canvas
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(330.dp)
                        .align(Alignment.BottomCenter)
                        .background(bottomVignette)
                )

                Column(
                    modifier = Modifier
                        .align(Alignment.BottomCenter)
                        .fillMaxWidth()
                        .padding(horizontal = 20.dp)
                        .padding(bottom = if (items.size > 1) 28.dp else 14.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        SmallPill(text = item.providerName, highlight = true)
                        SmallPill(text = item.type)
                        item.year?.let { SmallPill(text = it.toString()) }
                        item.rating?.let { r -> SmallPill(text = "★ $r", isRating = true) }
                        item.quality?.let { q -> SmallPill(text = q) }
                    }

                    Spacer(modifier = Modifier.height(12.dp))

                    Text(
                        text = item.title,
                        style = MaterialTheme.typography.displaySmall.copy(fontSize = 30.sp, lineHeight = 34.sp),
                        textAlign = TextAlign.Center,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis
                    )

                    if (!item.plot.isNullOrBlank()) {
                        Spacer(modifier = Modifier.height(6.dp))
                        Text(
                            text = item.plot,
                            style = MaterialTheme.typography.bodySmall.copy(
                                color = ScoldColors.TextSecondary.copy(alpha = 0.88f),
                                fontSize = 12.5.sp,
                                lineHeight = 17.sp
                            ),
                            textAlign = TextAlign.Center,
                            maxLines = 2,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier.padding(horizontal = 10.dp)
                        )
                    }

                    Spacer(modifier = Modifier.height(18.dp))

                    // Nuvio crisp action bar: Pure White pill CTA + frosted glass actions
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.Center,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Button(
                            onClick = { onPlayClick(item) },
                            modifier = Modifier
                                .height(46.dp)
                                .width(172.dp),
                            shape = CircleShape,
                            colors = ButtonDefaults.buttonColors(
                                containerColor = Color.White,
                                contentColor = Color(0xFF07080B)
                            ),
                            elevation = ButtonDefaults.buttonElevation(defaultElevation = 4.dp)
                        ) {
                            Icon(
                                Icons.Rounded.PlayArrow,
                                contentDescription = null,
                                modifier = Modifier.size(22.dp)
                            )
                            Spacer(Modifier.width(5.dp))
                            Text("Watch Now", fontWeight = FontWeight.Bold, fontSize = 14.sp)
                        }

                        Spacer(Modifier.width(10.dp))

                        Surface(
                            shape = CircleShape,
                            color = Color(0x99161922),
                            border = BorderStroke(0.9.dp, ScoldColors.GlassEdgeBrush),
                            modifier = Modifier
                                .height(46.dp)
                                .clip(CircleShape)
                                .clickable { onMyListClick(item) }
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
                            size = 46.dp,
                            iconSize = 20.dp,
                            containerColor = Color(0x99161922)
                        )
                    }
                }
            }
        }

        if (items.size > 1) {
            Row(
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .padding(bottom = 8.dp),
                horizontalArrangement = Arrangement.spacedBy(6.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                repeat(items.size) { index ->
                    val selected = pagerState.currentPage == index
                    val width by animateDpAsState(
                        targetValue = if (selected) 20.dp else 6.dp,
                        label = "dot_w"
                    )
                    Box(
                        modifier = Modifier
                            .height(5.dp)
                            .width(width)
                            .clip(CircleShape)
                            .background(
                                if (selected) Color.White else Color.White.copy(alpha = 0.28f)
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
    isRating: Boolean = false
) {
    Surface(
        shape = CircleShape,
        color = when {
            highlight -> ScoldColors.CrimsonSoft
            isRating -> Color(0x9928200D)
            else -> Color(0x88161922)
        },
        border = BorderStroke(
            0.7.dp,
            when {
                highlight -> ScoldColors.Crimson.copy(alpha = 0.65f)
                isRating -> ScoldColors.Gold.copy(alpha = 0.45f)
                else -> Color.White.copy(alpha = 0.14f)
            }
        )
    ) {
        Text(
            text = text,
            color = when {
                highlight -> ScoldColors.CrimsonBright
                isRating -> ScoldColors.Gold
                else -> ScoldColors.TextPrimary
            },
            fontSize = 10.sp,
            fontWeight = FontWeight.Bold,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            modifier = Modifier.padding(horizontal = 9.dp, vertical = 3.dp)
        )
    }
}

private val PosterBottomScrim = Brush.verticalGradient(listOf(Color.Transparent, Color(0x6607080B)))
private val ContinueWatchingScrim = Brush.verticalGradient(
    listOf(Color(0x2207080B), Color(0x4407080B), Color(0xCC07080B))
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
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                modifier = Modifier.weight(1f)
            ) {
                Box(
                    modifier = Modifier
                        .width(3.dp)
                        .height(16.dp)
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
            Surface(
                shape = CircleShape,
                color = ScoldColors.SurfaceElevated,
                border = BorderStroke(0.6.dp, ScoldColors.GlassBorder)
            ) {
                Text(
                    text = section.providerName,
                    style = MaterialTheme.typography.labelSmall.copy(fontSize = 9.5.sp),
                    color = ScoldColors.TextSecondary,
                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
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
                        width = 220.dp,
                        aspectRatio = 16f / 9f,
                        showRatingBadge = showRatingBadges,
                        showProviderBadge = showProviderBadges,
                        imageSizePx = 560
                    )
                } else {
                    MediaPosterCard(
                        item = item,
                        onClick = { onItemClick(item) },
                        width = 128.dp,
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
    Column(
        modifier = sizeModifier
            .clip(RoundedCornerShape(14.dp))
            .clickable(onClick = onClick)
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .aspectRatio(aspectRatio)
                .clip(RoundedCornerShape(14.dp))
                .border(0.7.dp, Color.White.copy(alpha = 0.09f), RoundedCornerShape(14.dp))
        ) {
            ScoldImage(
                url = item.posterUrl,
                headers = item.posterHeaders,
                contentDescription = item.title,
                sizePx = imageSizePx,
                modifier = Modifier.fillMaxSize()
            )
            // Subtle bottom rim darkening for polish
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(48.dp)
                    .align(Alignment.BottomCenter)
                    .background(PosterBottomScrim)
            )
            if (showRatingBadge && item.rating != null) {
                Surface(
                    color = Color(0xCC0B0D12),
                    shape = CircleShape,
                    border = BorderStroke(0.6.dp, Color.White.copy(alpha = 0.14f)),
                    modifier = Modifier
                        .align(Alignment.TopEnd)
                        .padding(7.dp)
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(2.dp)
                    ) {
                        Icon(
                            Icons.Rounded.Star,
                            contentDescription = null,
                            tint = ScoldColors.Gold,
                            modifier = Modifier.size(10.dp)
                        )
                        Text(
                            text = item.rating,
                            fontSize = 10.sp,
                            fontWeight = FontWeight.Bold,
                            color = Color.White
                        )
                    }
                }
            }
            if (showProviderBadge) {
                Surface(
                    color = ScoldColors.Crimson.copy(alpha = 0.9f),
                    shape = CircleShape,
                    modifier = Modifier
                        .align(Alignment.TopStart)
                        .padding(7.dp)
                ) {
                    Text(
                        text = item.providerName,
                        fontSize = 8.5.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color(0xFF07080B),
                        maxLines = 1,
                        modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                    )
                }
            }
        }
        Spacer(modifier = Modifier.height(6.dp))
        Text(
            text = item.title,
            style = MaterialTheme.typography.labelMedium,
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
    Column(
        modifier = modifier
            .width(214.dp)
            .clip(RoundedCornerShape(16.dp))
            .background(ScoldColors.Surface)
            .border(0.8.dp, ScoldColors.GlassBorder, RoundedCornerShape(16.dp))
            .clickable(onClick = onResumeClick)
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .aspectRatio(16f / 9f)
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
            // Center play pill
            Box(
                modifier = Modifier
                    .align(Alignment.Center)
                    .size(40.dp)
                    .clip(CircleShape)
                    .background(Color(0xBBFFFFFF))
                    .border(1.dp, Color.White, CircleShape),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    Icons.Rounded.PlayArrow,
                    contentDescription = "Resume",
                    tint = Color(0xFF07080B),
                    modifier = Modifier.size(22.dp)
                )
            }
            // Remaining time badge
            item.remainingLabel?.let { left ->
                Surface(
                    shape = CircleShape,
                    color = Color(0xCC07080B),
                    border = BorderStroke(0.5.dp, Color.White.copy(alpha = 0.16f)),
                    modifier = Modifier
                        .align(Alignment.BottomStart)
                        .padding(start = 8.dp, bottom = 10.dp)
                ) {
                    Text(
                        text = left,
                        fontSize = 9.5.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = Color.White,
                        modifier = Modifier.padding(horizontal = 7.dp, vertical = 2.dp)
                    )
                }
            }
            // Remove button
            GlassCircleButton(
                icon = Icons.Rounded.Close,
                contentDescription = "Remove",
                onClick = onRemoveClick,
                size = 26.dp,
                iconSize = 14.dp,
                containerColor = Color(0xAA07080B),
                modifier = Modifier
                    .align(Alignment.TopEnd)
                    .padding(6.dp)
            )
            // Sleek glowing progress bar
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(3.dp)
                    .align(Alignment.BottomCenter)
                    .background(Color.White.copy(alpha = 0.2f))
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth(item.progress.coerceIn(0.03f, 1f))
                        .height(3.dp)
                        .background(ScoldColors.AccentBrush)
                )
            }
        }
        Column(modifier = Modifier.padding(horizontal = 11.dp, vertical = 9.dp)) {
            Text(
                text = item.title,
                style = MaterialTheme.typography.labelMedium.copy(fontSize = 13.sp),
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
        containerColor = ScoldColors.SurfaceElevated,
        shape = RoundedCornerShape(24.dp),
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
                    shape = RoundedCornerShape(14.dp),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = ScoldColors.Crimson,
                        unfocusedBorderColor = ScoldColors.Border,
                        focusedContainerColor = ScoldColors.Surface,
                        unfocusedContainerColor = ScoldColors.Surface,
                        focusedTextColor = Color.White,
                        unfocusedTextColor = Color.White,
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
                colors = ButtonDefaults.buttonColors(containerColor = Color.White, contentColor = Color(0xFF07080B))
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
