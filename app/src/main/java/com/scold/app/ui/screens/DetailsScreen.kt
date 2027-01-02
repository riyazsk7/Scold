package com.scold.app.ui.screens

import android.content.Intent
import android.os.Build
import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.awaitEachGesture
import androidx.compose.foundation.gestures.awaitFirstDown
import androidx.compose.foundation.gestures.detectHorizontalDragGestures
import androidx.compose.ui.input.pointer.PointerEventPass
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.CalendarMonth
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.CloudOff
import androidx.compose.material.icons.rounded.Download
import androidx.compose.material.icons.rounded.Layers
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Schedule
import androidx.compose.material.icons.rounded.Share
import androidx.compose.material.icons.rounded.Star
import androidx.compose.material.icons.rounded.SwapVert
import androidx.compose.material.icons.rounded.Tune
import androidx.compose.material.icons.rounded.Tv
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.runtime.snapshotFlow
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.blur
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.BlendMode
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.CompositingStrategy
import androidx.compose.ui.graphics.Shadow
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.scold.app.data.model.CastMember
import com.scold.app.data.model.EpisodeItem
import com.scold.app.data.model.MediaDetails
import com.scold.app.data.model.MediaItem
import com.scold.app.ui.components.liquidPress
import com.scold.app.data.model.StreamSource
import com.scold.app.ui.components.GlassCircleButton
import com.scold.app.ui.components.LiquidAtmosphereBackdrop
import com.scold.app.ui.components.LiquidGlassPanel
import com.scold.app.ui.components.LiquidGlassPill
import com.scold.app.ui.components.glassBackdropSource
import com.scold.app.ui.components.LiquidMotion
import com.scold.app.ui.components.MediaPosterCard
import com.scold.app.ui.components.ScoldImage
import com.scold.app.ui.components.ScoldLogoImage
import com.scold.app.ui.components.adaptiveGlassSheen
import com.scold.app.ui.components.adaptiveShadow
import com.scold.app.ui.components.liquidBlur
import com.scold.app.ui.components.liquidClickable
import com.scold.app.ui.components.liquidCombinedClickable
import com.scold.app.ui.components.rememberReducedMotion
import com.scold.app.ui.state.ScoldUiState
import com.scold.app.ui.theme.ScoldColors

@Composable
internal fun NonBlockingShimmerBar(modifier: Modifier = Modifier) {
    val transition = rememberInfiniteTransition(label = "top_sync_shimmer")
    val shift by transition.animateFloat(
        initialValue = -0.35f,
        targetValue = 1.15f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 1200, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "sync_shift"
    )
    Box(
        modifier = modifier
            .fillMaxWidth()
            .height(2.5.dp)
            .background(Color.White.copy(alpha = 0.06f))
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .fillMaxHeight()
                .background(
                    Brush.horizontalGradient(
                        0f to Color.Transparent,
                        (shift - 0.18f).coerceIn(0f, 1f) to Color.Transparent,
                        shift.coerceIn(0f, 1f) to ScoldColors.CrimsonBright,
                        (shift + 0.18f).coerceIn(0f, 1f) to Color.Transparent,
                        1f to Color.Transparent
                    )
                )
        )
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun DetailsOverlay(
    state: ScoldUiState,
    onDismiss: () -> Unit,
    onToggleMyList: (MediaItem) -> Unit,
    onPlayClicked: (MediaDetails, String, EpisodeItem?, Boolean, Boolean) -> Unit,
    onPlayLongClicked: (MediaDetails, String, EpisodeItem?) -> Unit = { details, data, ep ->
        onPlayClicked(details, data, ep, false, false)
    },
    onTriggerPrimaryAction: (MediaItem, Boolean, Boolean) -> Unit,
    onTriggerPrimaryLongAction: (MediaItem) -> Unit = { item ->
        onTriggerPrimaryAction(item, false, false)
    },
    onStreamSelected: (MediaDetails, StreamSource, EpisodeItem?) -> Unit,
    onStreamDownload: (MediaDetails, StreamSource, EpisodeItem?) -> Unit,
    onDismissStreamPicker: () -> Unit,
    onRecommendationClick: (MediaItem) -> Unit,
    onCastClick: (CastMember) -> Unit,
    onScanEpisodeStreams: suspend (MediaDetails, EpisodeItem) -> Result<List<StreamSource>> = { _, _ -> Result.success(emptyList()) },
    onBatchDownload: (MediaDetails, List<EpisodeItem>, String, String) -> Unit = { _, _, _, _ -> },
    onGenreClick: (String) -> Unit = {},
    onSwitchProviderSearch: (String, String) -> Unit = { _, _ -> },
    onSwitchSourceDirect: (String, String, Int?, String, (Boolean) -> Unit) -> Unit = { _, _, _, _, _ -> },
    onLoadMoreRelated: () -> Unit = {},
    onRefresh: () -> Unit = {},
    onChooseStreamDirect: (MediaItem) -> Unit = { onTriggerPrimaryAction(it, false, true) }
) {
    val context = LocalContext.current
    var showBatchDownloadSheet by remember { mutableStateOf(false) }
    var showSwitchSourcePopup by remember { mutableStateOf(false) }
    var quickActionRelatedItem by remember { mutableStateOf<MediaItem?>(null) }
    BackHandler {
        when {
            quickActionRelatedItem != null -> quickActionRelatedItem = null
            showBatchDownloadSheet -> showBatchDownloadSheet = false
            showSwitchSourcePopup -> showSwitchSourcePopup = false
            else -> onDismiss()
        }
    }

    val preview = state.selectedPreviewItem
    val listState = rememberLazyListState()
    val scrolledPastHero by remember {
        derivedStateOf { listState.firstVisibleItemIndex > 0 || listState.firstVisibleItemScrollOffset > 300 }
    }
    val topBarBg by animateColorAsState(
        targetValue = if (scrolledPastHero) ScoldColors.Background.copy(alpha = 0.88f) else Color.Transparent,
        label = "details_topbar_bg"
    )

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(ScoldColors.Background)
    ) {
        LiquidAtmosphereBackdrop(subtleOrbs = true)

        when {
            state.detailsError != null && state.selectedDetails == null -> {
                Box(
                    Modifier
                        .fillMaxSize()
                        .padding(28.dp),
                    contentAlignment = Alignment.Center
                ) {
                    LiquidGlassPanel(
                        shape = RoundedCornerShape(26.dp),
                        cornerRadiusForSheen = 26.dp,
                        elevated = true
                    ) {
                        Column(
                            modifier = Modifier.padding(24.dp),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            Icon(
                                Icons.Rounded.CloudOff,
                                contentDescription = null,
                                tint = ScoldColors.Warning,
                                modifier = Modifier.size(36.dp)
                            )
                            Text("Unable to load title", style = MaterialTheme.typography.titleLarge)
                            Text(
                                state.detailsError,
                                style = MaterialTheme.typography.bodyMedium,
                                color = ScoldColors.TextSecondary,
                                textAlign = TextAlign.Center
                            )
                            Button(
                                onClick = onDismiss,
                                shape = CircleShape,
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = ScoldColors.TextPrimary,
                                    contentColor = ScoldColors.Background
                                )
                            ) { Text("Go Back", fontWeight = FontWeight.Bold) }
                        }
                    }
                }
            }

            state.selectedDetails != null || preview != null -> {
                val details = state.selectedDetails ?: MediaDetails(
                    title = preview?.title.orEmpty(),
                    url = preview?.url.orEmpty(),
                    providerName = preview?.providerName.orEmpty(),
                    type = preview?.type ?: "Movie",
                    posterUrl = preview?.posterUrl,
                    backgroundUrl = preview?.backgroundUrl ?: preview?.posterUrl,
                    posterHeaders = preview?.posterHeaders.orEmpty(),
                    year = preview?.year,
                    rating = preview?.rating,
                    plot = preview?.plot,
                    logoUrl = preview?.id?.let { state.heroLogoUrls[it] },
                    tags = preview?.tags.orEmpty()
                )
                val mediaId = "${details.providerName}::${details.url}"
                val mediaItem = preview ?: MediaItem(
                    title = details.title,
                    url = details.url,
                    providerName = details.providerName,
                    posterUrl = details.posterUrl,
                    backgroundUrl = details.backgroundUrl,
                    posterHeaders = details.posterHeaders,
                    type = details.type,
                    year = details.year,
                    rating = details.rating,
                    plot = details.plot,
                    tags = details.tags
                )
                val inMyList = state.myList.any { it.id == mediaId }
                val cwItem = state.continueWatching.firstOrNull { it.id == mediaId }
                val playableEpisodes = remember(details.episodes) {
                    details.episodes.filter { com.scold.app.data.provider.StreamUrlHelper.isPlayableEpisode(it) }
                }
                val hasEpisodes = playableEpisodes.isNotEmpty()
                val castMembers = remember(details.castMembers, details.cast) {
                    if (details.castMembers.isNotEmpty()) details.castMembers
                    else details.cast.map { CastMember(name = it, role = "Cast") }
                }
                val hasCast = castMembers.isNotEmpty()
                val seasons = remember(playableEpisodes) {
                    playableEpisodes.map { it.season }.distinct().sorted()
                }
                var selectedSeason by remember(seasons) {
                    mutableIntStateOf(cwItem?.season?.takeIf { it in seasons } ?: seasons.firstOrNull() ?: 1)
                }
                var reverseEpisodes by remember(details.url, state.settings.streamingPrefs.reverseEpisodesDefault) {
                    mutableStateOf(state.settings.streamingPrefs.reverseEpisodesDefault)
                }
                var plotExpanded by remember(details.url) { mutableStateOf(false) }

                val relatedPool = remember(state.relatedItems, details.recommendations) {
                    if (state.relatedItems.isNotEmpty()) state.relatedItems else details.recommendations
                }
                val hasRelatedTab = relatedPool.isNotEmpty() || state.isLoadingRelated || state.hasMoreRelated
                val tabs = remember(hasEpisodes, hasRelatedTab) {
                    buildList {
                        add("Overview")
                        if (hasEpisodes) add("Episodes")
                        if (hasRelatedTab) add("Related")
                    }
                }
                var userSelectedTab by remember(details.url) { mutableStateOf(false) }
                val preferEpisodesFirst = hasEpisodes && state.settings.streamingPrefs.openDetailsOnEpisodes
                var activeTabIndex by remember(details.url, preferEpisodesFirst) {
                    mutableIntStateOf(if (preferEpisodesFirst) 1 else 0)
                }
                LaunchedEffect(listState, activeTabIndex, tabs, state.hasMoreRelated, state.isLoadingMoreRelated, state.isLoadingRelated) {
                    snapshotFlow {
                        val info = listState.layoutInfo
                        val lastVisible = info.visibleItemsInfo.lastOrNull()?.index ?: 0
                        lastVisible to info.totalItemsCount
                    }
                        .collect { (last, total) ->
                            if (tabs.getOrNull(activeTabIndex) == "Related" &&
                                total > 0 && last >= (total - 3).coerceAtLeast(0) &&
                                state.hasMoreRelated && !state.isLoadingMoreRelated && !state.isLoadingRelated
                            ) {
                                onLoadMoreRelated()
                            }
                        }
                }
                LaunchedEffect(hasEpisodes, tabs.size, preferEpisodesFirst) {
                    if (!userSelectedTab && preferEpisodesFirst) {
                        val epIdx = tabs.indexOf("Episodes")
                        if (epIdx >= 0) activeTabIndex = epIdx
                    } else if (activeTabIndex >= tabs.size) {
                        activeTabIndex = 0
                    }
                }

                val visibleEpisodes = remember(playableEpisodes, selectedSeason, reverseEpisodes) {
                    val base = playableEpisodes.filter { it.season == selectedSeason }
                    if (reverseEpisodes) base.reversed() else base
                }

                val resumeEp = remember(playableEpisodes, cwItem) {
                    if (cwItem?.episodeData != null) {
                        playableEpisodes.firstOrNull { it.data == cwItem.episodeData }
                    } else null
                }
                val primaryEp = if (details.movieDataUrl == null) {
                    resumeEp ?: playableEpisodes.firstOrNull()
                } else null
                val primaryData = primaryEp?.data ?: details.movieDataUrl ?: playableEpisodes.firstOrNull()?.data

                val heroBackdrop = details.backgroundUrl ?: details.posterUrl

                val glowAmt = ScoldColors.glowIntensity.coerceIn(0f, 2.0f)
                val showDetailsAmbient = ScoldColors.glowEnabled && glowAmt > 0.02f && ScoldColors.surfaceStyle != "Solid"

                val glassCfg = com.scold.app.ui.components.LocalLiquidGlassConfig.current
                val detailsBgHazeState = remember { dev.chrisbanes.haze.HazeState() }
                val detailsBgBackdrop = com.kyant.backdrop.backdrops.rememberLayerBackdrop()

                // Tier 0: Pure ambient movie artwork backdrop ONLY (ZERO glass children inside -> strictly acyclic).
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .glassBackdropSource(
                            hazeState = detailsBgHazeState,
                            layerBackdrop = detailsBgBackdrop,
                            config = glassCfg,
                            zIndex = 0f
                        )
                ) {
                    if (showDetailsAmbient) {
                        val backdropAlpha = (0.38f * glowAmt.coerceAtMost(1.5f)).coerceAtMost(0.58f)
                        ScoldImage(
                            url = heroBackdrop,
                            headers = details.posterHeaders,
                            contentDescription = null,
                            contentScale = ContentScale.Crop,
                            sizePx = 96,
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(620.dp)
                                .alpha(backdropAlpha)
                                .graphicsLayer { compositingStrategy = CompositingStrategy.Offscreen }
                                .drawWithContent {
                                    drawContent()
                                    drawRect(
                                        brush = Brush.verticalGradient(
                                            0.00f to Color.White,
                                            0.36f to Color.White.copy(alpha = 0.72f),
                                            0.64f to Color.White.copy(alpha = 0.24f),
                                            0.84f to Color.Transparent,
                                            1.00f to Color.Transparent
                                        ),
                                        blendMode = BlendMode.DstIn
                                    )
                                    drawRect(
                                        brush = Brush.horizontalGradient(
                                            0.00f to Color.White.copy(alpha = 0.65f),
                                            0.12f to Color.White,
                                            0.88f to Color.White,
                                            1.00f to Color.White.copy(alpha = 0.65f)
                                        ),
                                        blendMode = BlendMode.DstIn
                                    )
                                }
                        )
                        Canvas(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(640.dp)
                        ) {
                            val w = size.width
                            val h = size.height
                            val auraScale = glowAmt * (if (ScoldColors.isAmoledMode) 0.40f else 1.0f)
                            val spread = ScoldColors.glowSpread.coerceIn(0.4f, 2.2f)
                            val rA = w * 0.90f * spread
                            val rB = w * 0.78f * spread
                            drawCircle(
                                brush = Brush.radialGradient(
                                    0.0f to ScoldColors.ThemeOrbA.copy(alpha = (0.26f * auraScale).coerceAtMost(0.45f)),
                                    0.48f to ScoldColors.ThemeOrbB.copy(alpha = (0.14f * auraScale).coerceAtMost(0.30f)),
                                    1.0f to Color.Transparent,
                                    center = Offset(w * 0.35f, h * 0.28f),
                                    radius = rA
                                ),
                                radius = rA,
                                center = Offset(w * 0.35f, h * 0.28f)
                            )
                            drawCircle(
                                brush = Brush.radialGradient(
                                    0.0f to ScoldColors.Crimson.copy(alpha = (0.20f * auraScale).coerceAtMost(0.36f)),
                                    0.55f to ScoldColors.Crimson.copy(alpha = (0.06f * auraScale).coerceAtMost(0.14f)),
                                    1.0f to Color.Transparent,
                                    center = Offset(w * 0.73f, h * 0.50f),
                                    radius = rB
                                ),
                                radius = rB,
                                center = Offset(w * 0.73f, h * 0.50f)
                            )
                        }
                    }
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .background(
                                Brush.verticalGradient(
                                    0f to ScoldColors.Background.copy(alpha = if (showDetailsAmbient) 0.24f else 0.85f),
                                    0.38f to ScoldColors.Background.copy(alpha = if (showDetailsAmbient) 0.68f else 0.96f),
                                    0.72f to ScoldColors.Background.copy(alpha = 0.96f),
                                    1f to ScoldColors.Background
                                )
                            )
                    )
                }

                // Inside LazyColumn, items read Tier 0 (detailsBgHazeState/detailsBgBackdrop) directly.
                com.scold.app.ui.components.ScoldPullToRefresh(
                    isRefreshing = state.isLoadingDetails,
                    onRefresh = onRefresh,
                    iconStyle = state.settings.reloadIconStyle,
                    topOffset = 82.dp,
                    modifier = Modifier.fillMaxSize()
                ) {
                com.scold.app.ui.components.ProvideLiquidGlassEnvironment(
                    config = glassCfg,
                    hazeState = detailsBgHazeState,
                    layerBackdrop = detailsBgBackdrop
                ) {
                LazyColumn(
                    state = listState,
                    modifier = Modifier.fillMaxSize(),
                    contentPadding = PaddingValues(bottom = 72.dp)
                ) {
                    // 1. Edge-to-Edge Immersive Hero with Zero Visible Bottom Edge
                    item(key = "details_hero") {
                        Box(modifier = Modifier.fillMaxWidth()) {
                            // Crisp upper hero poster fading cleanly to 0% alpha BEFORE bottom edge
                            ScoldImage(
                                url = heroBackdrop,
                                headers = details.posterHeaders,
                                contentDescription = details.title,
                                contentScale = ContentScale.Crop,
                                sizePx = 800,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(356.dp)
                                    .graphicsLayer {
                                        compositingStrategy = CompositingStrategy.Offscreen
                                    }
                                    .drawWithContent {
                                        drawContent()
                                        drawRect(
                                            brush = Brush.verticalGradient(
                                                0.00f to Color.White,
                                                0.38f to Color.White,
                                                0.62f to Color.White.copy(alpha = 0.44f),
                                                0.82f to Color.Transparent,
                                                1.00f to Color.Transparent
                                            ),
                                            blendMode = BlendMode.DstIn
                                        )
                                        drawRect(
                                            brush = Brush.horizontalGradient(
                                                0.00f to Color.White.copy(alpha = 0.72f),
                                                0.10f to Color.White,
                                                0.90f to Color.White,
                                                1.00f to Color.White.copy(alpha = 0.72f)
                                            ),
                                            blendMode = BlendMode.DstIn
                                        )
                                    }
                            )
                            // Always-smooth vertical fade scrim (guarantees zero hard seam without extra Offscreen pass)
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(372.dp)
                                    .background(
                                        Brush.verticalGradient(
                                            0.00f to ScoldColors.Background.copy(alpha = 0.50f),
                                            0.26f to ScoldColors.Background.copy(alpha = 0.08f),
                                            0.52f to ScoldColors.Background.copy(alpha = 0.30f),
                                            0.74f to ScoldColors.Background.copy(alpha = 0.78f),
                                            0.90f to ScoldColors.Background.copy(alpha = 0.97f),
                                            1.00f to ScoldColors.Background
                                        )
                                    )
                            )

                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(top = 152.dp, start = 16.dp, end = 16.dp, bottom = 0.dp),
                                verticalAlignment = Alignment.Bottom,
                                horizontalArrangement = Arrangement.spacedBy(16.dp)
                            ) {
                                // Floating 5-layer Glass Poster (duplicate rating badge removed per Image 2)
                                Box(
                                    modifier = Modifier
                                        .width(124.dp)
                                        .aspectRatio(2f / 3f)
                                        .adaptiveShadow(elevation = 18.dp, shape = RoundedCornerShape(20.dp), ambientAlpha = 0.72f, spotAlpha = 0.88f)
                                        .clip(RoundedCornerShape(20.dp))
                                        .border(1.1.dp, ScoldColors.GlassEdgeBrush, RoundedCornerShape(20.dp))
                                        .adaptiveGlassSheen(cornerRadius = 20.dp, topAlpha = 0.22f)
                                ) {
                                    ScoldImage(
                                        url = details.posterUrl ?: details.backgroundUrl,
                                        headers = details.posterHeaders,
                                        contentDescription = details.title,
                                        modifier = Modifier.fillMaxSize()
                                    )
                                }

                                Column(
                                    modifier = Modifier
                                        .weight(1f)
                                        .padding(bottom = 6.dp),
                                    verticalArrangement = Arrangement.spacedBy(9.dp)
                                ) {
                                    // Clean glass provider & format chips adapting to every Appearance theme
                                    FlowRow(
                                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                                        verticalArrangement = Arrangement.spacedBy(4.dp)
                                    ) {
                                        val provInk = when {
                                            ScoldColors.surfaceStyle == "Solid" -> contrastInk(ScoldColors.Crimson)
                                            ScoldColors.isLightMode -> Color(0xFF0E1116)
                                            else -> Color.White
                                        }
                                        LiquidGlassPill(
                                            selected = true,
                                            accentColor = ScoldColors.Crimson,
                                            onClick = { showSwitchSourcePopup = true }
                                        ) {
                                            Row(
                                                verticalAlignment = Alignment.CenterVertically,
                                                horizontalArrangement = Arrangement.spacedBy(3.dp),
                                                modifier = Modifier.padding(horizontal = 9.dp, vertical = 3.5.dp)
                                            ) {
                                                Text(
                                                    text = details.providerName.ifBlank { "Source" },
                                                    fontSize = 10.sp,
                                                    fontWeight = FontWeight.Bold,
                                                    color = provInk
                                                )
                                                Icon(
                                                    imageVector = Icons.Rounded.SwapVert,
                                                    contentDescription = "Switch Source",
                                                    tint = provInk.copy(alpha = 0.88f),
                                                    modifier = Modifier.size(11.dp)
                                                )
                                            }
                                        }
                                        LiquidGlassPill {
                                            Text(
                                                text = details.type,
                                                fontSize = 10.sp,
                                                fontWeight = FontWeight.SemiBold,
                                                color = ScoldColors.TextPrimary,
                                                modifier = Modifier.padding(horizontal = 9.dp, vertical = 3.5.dp)
                                            )
                                        }
                                        details.contentRating?.let { cr ->
                                            LiquidGlassPill {
                                                Text(
                                                    text = cr,
                                                    fontSize = 9.5.sp,
                                                    fontWeight = FontWeight.Bold,
                                                    color = ScoldColors.TextPrimary,
                                                    modifier = Modifier.padding(horizontal = 7.dp, vertical = 3.5.dp)
                                                )
                                            }
                                        }
                                    }

                                    // Show only PNG title logo (no text title fallback on hero)
                                    ScoldLogoImage(
                                        url = details.logoUrl,
                                        title = details.title,
                                        headers = details.posterHeaders,
                                        alignment = Alignment.CenterStart,
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .heightIn(min = 38.dp, max = 68.dp),
                                        fallback = {}
                                    )
                                }
                            }
                        }
                    }

                    // 2. Elevated 5-Layer Liquid Glass Quick-Stats Strip
                    item(key = "quick_stats") {
                        val statItems = buildList {
                            details.rating?.let { add(Triple(Icons.Rounded.Star, "$it / 10", "Rating")) }
                            details.year?.let { add(Triple(Icons.Rounded.CalendarMonth, it.toString(), "Year")) }
                            if (details.durationMinutes != null) {
                                val mins = details.durationMinutes
                                add(
                                    Triple(
                                        Icons.Rounded.Schedule,
                                        if (mins >= 60) "${mins / 60}h ${mins % 60}m" else "${mins}m",
                                        "Runtime"
                                    )
                                )
                            } else if (hasEpisodes) {
                                add(
                                    Triple(
                                        Icons.Rounded.Tv,
                                        "${playableEpisodes.size} eps",
                                        "${seasons.size} season${if (seasons.size == 1) "" else "s"}"
                                    )
                                )
                            }
                            if (details.isComingSoon) {
                                add(Triple(Icons.Rounded.Schedule, "Soon", "Status"))
                            }
                        }
                        val layoutPreset = state.settings.streamingPrefs.detailsLayoutStyle
                        if (statItems.size >= 2 && layoutPreset != "Classic") {
                            val scoldFacts = statItems.take(4).map { (_, value, label) ->
                                com.scold.app.ui.components.ScoldFact(
                                    label = label,
                                    value = value,
                                    icon = if (label == "Rating") com.scold.app.ui.theme.ScoldIconKind.STAR else null
                                )
                            }
                            com.scold.app.ui.components.ScoldFactStrip(
                                facts = scoldFacts,
                                modifier = Modifier.padding(
                                    start = 16.dp,
                                    end = 16.dp,
                                    top = if (layoutPreset == "Key-Art Stage") 14.dp else 8.dp,
                                    bottom = if (layoutPreset == "Key-Art Stage") 14.dp else 10.dp
                                )
                            )
                        }
                    }

                    // 3. Always-Active Action Dock (ZERO dead "Loading..." button!)
                    item(key = "actions") {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 16.dp, vertical = 6.dp),
                            verticalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(10.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                // Luminous Instant Play / Resume Pill
                                Box(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(52.dp)
                                        .liquidPress(enabled = true, shape = CircleShape)
                                        .adaptiveShadow(elevation = 12.dp, shape = CircleShape, ambientAlpha = 0.65f, spotAlpha = 0.80f)
                                        .clip(CircleShape)
                                        .background(
                                            Brush.linearGradient(
                                                listOf(Color.White, Color(0xFFEAEFF7))
                                            )
                                        )
                                        .border(0.9.dp, Color.White.copy(alpha = 0.85f), CircleShape)
                                        .liquidCombinedClickable(
                                            pressedScale = 0.96f,
                                            haptic = true,
                                            onLongClick = {
                                                if (!primaryData.isNullOrBlank()) {
                                                    onPlayLongClicked(details, primaryData, primaryEp)
                                                } else {
                                                    onTriggerPrimaryLongAction(mediaItem)
                                                }
                                            },
                                            onClick = {
                                                if (!primaryData.isNullOrBlank()) {
                                                    onPlayClicked(details, primaryData, primaryEp, false, false)
                                                } else {
                                                    onTriggerPrimaryAction(mediaItem, false, false)
                                                }
                                            }
                                        ),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                                    ) {
                                        com.scold.app.ui.theme.ScoldIcon(
                                            kind = com.scold.app.ui.theme.ScoldIconKind.PLAY_FILLED,
                                            tint = Color(0xFF0E1116),
                                            size = 18.dp
                                        )
                                        Text(
                                            text = when {
                                                cwItem != null && primaryEp != null -> "Resume S${primaryEp.season} E${primaryEp.episode}"
                                                cwItem != null -> "Resume"
                                                primaryEp != null -> "Play S${primaryEp.season} E${primaryEp.episode}"
                                                else -> "Watch Now"
                                            },
                                            style = com.scold.app.ui.theme.ScoldType.CardTitle.copy(fontSize = 15.5.sp),
                                            color = Color(0xFF0E1116)
                                        )
                                    }
                                }
                            }

                            // Handset-store 4-column quick action tile grid
                            com.scold.app.ui.components.ScoldActionTileGrid(
                                actions = listOf(
                                    com.scold.app.ui.components.ScoldTileAction(
                                        label = "Sources",
                                        icon = com.scold.app.ui.theme.ScoldIconKind.SOURCES,
                                        onClick = {
                                            if (!primaryData.isNullOrBlank()) {
                                                onPlayClicked(details, primaryData, primaryEp, false, true)
                                            } else {
                                                onTriggerPrimaryAction(mediaItem, false, true)
                                            }
                                        }
                                    ),
                                    com.scold.app.ui.components.ScoldTileAction(
                                        label = if (inMyList) "Saved" else "Save",
                                        icon = if (inMyList) com.scold.app.ui.theme.ScoldIconKind.BOOKMARK_FILLED else com.scold.app.ui.theme.ScoldIconKind.BOOKMARK,
                                        active = inMyList,
                                        onClick = { onToggleMyList(mediaItem) }
                                    ),
                                    com.scold.app.ui.components.ScoldTileAction(
                                        label = "Download",
                                        icon = com.scold.app.ui.theme.ScoldIconKind.DOWNLOAD,
                                        onClick = {
                                            if (playableEpisodes.size > 1) {
                                                showBatchDownloadSheet = true
                                            } else if (!primaryData.isNullOrBlank()) {
                                                onPlayClicked(details, primaryData, primaryEp, true, false)
                                            } else {
                                                onTriggerPrimaryAction(mediaItem, true, false)
                                            }
                                        }
                                    ),
                                    com.scold.app.ui.components.ScoldTileAction(
                                        label = "Switch",
                                        icon = com.scold.app.ui.theme.ScoldIconKind.REFRESH,
                                        onClick = {
                                            onSwitchProviderSearch(details.title, "All")
                                        }
                                    )
                                ),
                                perRow = 4
                            )

                            if (cwItem != null && cwItem.durationMs > 0L) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                                ) {
                                    Box(
                                        modifier = Modifier
                                            .weight(1f)
                                            .height(4.dp)
                                            .clip(CircleShape)
                                            .background(Color.White.copy(alpha = 0.14f))
                                    ) {
                                        Box(
                                            modifier = Modifier
                                                .fillMaxWidth(cwItem.progress.coerceIn(0.03f, 1f))
                                                .height(4.dp)
                                                .background(ScoldColors.AccentBrush)
                                        )
                                    }
                                    cwItem.remainingLabel?.let { left ->
                                        Text(
                                            text = left,
                                            fontSize = 11.sp,
                                            color = ScoldColors.TextSecondary,
                                            fontWeight = FontWeight.Medium
                                        )
                                    }
                                }
                            }
                        }
                    }

                    // 4. iOS-Style Movable & Scrubbable Liquid Glass Segmented Tab Bar (Overview | Episodes | Related)
                    if (tabs.size > 1) {
                        item(key = "segmented_tabs") {
                            val reducedMotion = rememberReducedMotion()
                            val haptics = LocalHapticFeedback.current
                            val safeIndex = activeTabIndex.coerceIn(0, (tabs.size - 1).coerceAtLeast(0))
                            var isDragging by remember { mutableStateOf(false) }
                            var dragFraction by remember { mutableFloatStateOf(safeIndex.toFloat()) }
                            var lastHapticSlot by remember { mutableIntStateOf(safeIndex) }

                            val targetPos = if (isDragging) dragFraction else safeIndex.toFloat()
                            val animatedTabPos by animateFloatAsState(
                                targetValue = targetPos,
                                animationSpec = if (isDragging || reducedMotion) {
                                    spring(dampingRatio = 0.95f, stiffness = 1400f)
                                } else {
                                    LiquidMotion.SpringDockStretch
                                },
                                label = "details_tab_slide_pos"
                            )
                            val travel = kotlin.math.abs(animatedTabPos - targetPos).coerceIn(0f, 1.0f)
                            val dragStretch = if (isDragging && !reducedMotion) 0.14f else 0f
                            val stretchX by animateFloatAsState(
                                targetValue = if (!reducedMotion) 1f + maxOf(travel * 0.18f, dragStretch) else 1f,
                                animationSpec = spring(dampingRatio = 0.60f, stiffness = 420f),
                                label = "details_tab_sx"
                            )
                            val stretchY by animateFloatAsState(
                                targetValue = if (!reducedMotion) 1f - maxOf(travel * 0.08f, dragStretch * 0.4f) else 1f,
                                animationSpec = spring(dampingRatio = 0.62f, stiffness = 420f),
                                label = "details_tab_sy"
                            )
                            val isLight = ScoldColors.isLightMode
                            val pillFill = if (ScoldColors.gradientsEnabled) {
                                Brush.verticalGradient(
                                    listOf(
                                        Color.White.copy(alpha = if (isLight) 0.98f else 0.95f),
                                        ScoldColors.GlassPearlHighlight.copy(alpha = if (isLight) 0.90f else 0.84f)
                                    )
                                )
                            } else {
                                Brush.verticalGradient(listOf(Color.White, Color.White))
                            }

                            val currentTabs by rememberUpdatedState(tabs)
                            val currentSafeIndex by rememberUpdatedState(safeIndex)
                            LiquidGlassPanel(
                                shape = CircleShape,
                                cornerRadiusForSheen = 28.dp,
                                elevated = true,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 16.dp, vertical = 14.dp)
                            ) {
                                BoxWithConstraints(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(4.dp)
                                        .pointerInput(Unit) {
                                            awaitEachGesture {
                                                val down = awaitFirstDown(requireUnconsumed = false, pass = PointerEventPass.Initial)
                                                val startX = down.position.x
                                                val startY = down.position.y
                                                var draggingHoriz = false
                                                var lastSlot = currentSafeIndex
                                                val touchSlop = viewConfiguration.touchSlop
                                                while (true) {
                                                    val event = awaitPointerEvent(PointerEventPass.Initial)
                                                    val change = event.changes.firstOrNull { it.id == down.id } ?: break
                                                    if (!change.pressed) {
                                                        if (draggingHoriz) {
                                                            val maxIdx = (currentTabs.size - 1).coerceAtLeast(0)
                                                            val target = kotlin.math.round(dragFraction).toInt().coerceIn(0, maxIdx)
                                                            isDragging = false
                                                            userSelectedTab = true
                                                            activeTabIndex = target
                                                            change.consume()
                                                        }
                                                        break
                                                    }
                                                    val dx = change.position.x - startX
                                                    val dy = change.position.y - startY
                                                    if (!draggingHoriz && kotlin.math.abs(dx) > touchSlop && kotlin.math.abs(dx) > kotlin.math.abs(dy) * 1.1f) {
                                                        draggingHoriz = true
                                                        isDragging = true
                                                        val count = currentTabs.size.coerceAtLeast(1)
                                                        val slotPx = (size.width / count.toFloat()).coerceAtLeast(1f)
                                                        val startFrac = ((change.position.x / slotPx) - 0.5f).coerceIn(0f, (count - 1).toFloat())
                                                        dragFraction = startFrac
                                                        lastSlot = kotlin.math.round(startFrac).toInt().coerceIn(0, count - 1)
                                                        lastHapticSlot = lastSlot
                                                    }
                                                    if (draggingHoriz) {
                                                        change.consume()
                                                        val count = currentTabs.size.coerceAtLeast(1)
                                                        val slotPx = (size.width / count.toFloat()).coerceAtLeast(1f)
                                                        val frac = ((change.position.x / slotPx) - 0.5f).coerceIn(0f, (count - 1).toFloat())
                                                        dragFraction = frac
                                                        val nearest = kotlin.math.round(frac).toInt().coerceIn(0, count - 1)
                                                        if (nearest != lastSlot) {
                                                            lastSlot = nearest
                                                            lastHapticSlot = nearest
                                                            runCatching { haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove) }
                                                            userSelectedTab = true
                                                            activeTabIndex = nearest
                                                        }
                                                    }
                                                }
                                            }
                                        }
                                ) {
                                    val slotWidth = maxWidth / tabs.size
                                    val pillOffset = slotWidth * animatedTabPos

                                    // Smoothly sliding iOS active pill indicator (tap OR finger drag!)
                                    Box(
                                        modifier = Modifier
                                            .offset(x = pillOffset)
                                            .width(slotWidth)
                                            .height(36.dp)
                                            .graphicsLayer {
                                                scaleX = stretchX
                                                scaleY = stretchY
                                            }
                                            .shadow(
                                                elevation = if (ScoldColors.glowEnabled && ScoldColors.glowIntensity > 0.05f) (8f * ScoldColors.glowIntensity.coerceIn(0.3f, 1.5f)).dp else 2.dp,
                                                shape = CircleShape,
                                                clip = false,
                                                ambientColor = Color.White.copy(alpha = 0.25f),
                                                spotColor = Color.Black.copy(alpha = 0.45f)
                                            )
                                            .clip(CircleShape)
                                            .background(pillFill, CircleShape)
                                            .border(
                                                0.8.dp,
                                                Color.White.copy(alpha = 0.85f),
                                                CircleShape
                                            )
                                    )

                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        tabs.forEachIndexed { idx, label ->
                                            val visualSelected = kotlin.math.round(animatedTabPos).toInt().coerceIn(0, tabs.lastIndex) == idx
                                            val textColor by animateColorAsState(
                                                targetValue = if (visualSelected) Color(0xFF0E1116) else ScoldColors.TextSecondary,
                                                animationSpec = tween(150),
                                                label = "tab_pill_text"
                                            )
                                            val labelScale by animateFloatAsState(
                                                targetValue = if (visualSelected && !reducedMotion) 1.04f else 1f,
                                                animationSpec = LiquidMotion.SpringSnappy,
                                                label = "tab_label_scale"
                                            )
                                            Box(
                                                modifier = Modifier
                                                    .weight(1f)
                                                    .height(36.dp)
                                                    .clip(CircleShape)
                                                    .clickable(
                                                        interactionSource = remember { MutableInteractionSource() },
                                                        indication = null
                                                    ) {
                                                        if (activeTabIndex != idx) {
                                                            runCatching { haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove) }
                                                        }
                                                        userSelectedTab = true
                                                        activeTabIndex = idx
                                                    },
                                                contentAlignment = Alignment.Center
                                            ) {
                                                Text(
                                                    text = label,
                                                    fontSize = 12.sp,
                                                    fontWeight = if (visualSelected) FontWeight.ExtraBold else FontWeight.SemiBold,
                                                    color = textColor,
                                                    textAlign = TextAlign.Center,
                                                    maxLines = 1,
                                                    modifier = Modifier.graphicsLayer {
                                                        scaleX = labelScale
                                                        scaleY = labelScale
                                                    }
                                                )
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    } else {
                        item(key = "tabs_spacer") {
                            Spacer(Modifier.height(10.dp))
                        }
                    }

                    when (tabs.getOrNull(activeTabIndex)) {
                        "Overview" -> {
                            // Synopsis in 5-layer Liquid Glass Panel
                            if (!details.plot.isNullOrBlank()) {
                                item(key = "plot") {
                                    LiquidGlassPanel(
                                        shape = RoundedCornerShape(22.dp),
                                        cornerRadiusForSheen = 22.dp,
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .padding(horizontal = 16.dp, vertical = 6.dp)
                                            .liquidClickable(pressedScale = 0.99f, haptic = false) {
                                                plotExpanded = !plotExpanded
                                            }
                                    ) {
                                        Column(
                                            modifier = Modifier.padding(16.dp),
                                            verticalArrangement = Arrangement.spacedBy(7.dp)
                                        ) {
                                            Text(
                                                text = "Synopsis",
                                                style = MaterialTheme.typography.titleMedium.copy(
                                                    fontWeight = FontWeight.Bold,
                                                    color = ScoldColors.TextPrimary
                                                )
                                            )
                                            Text(
                                                text = details.plot,
                                                style = MaterialTheme.typography.bodyMedium.copy(
                                                    lineHeight = 22.sp,
                                                    color = ScoldColors.TextSecondary
                                                ),
                                                maxLines = if (plotExpanded) Int.MAX_VALUE else 4,
                                                overflow = TextOverflow.Ellipsis
                                            )
                                            if (details.plot.length > 170) {
                                                Text(
                                                    text = if (plotExpanded) "Show less" else "Read more",
                                                    fontSize = 12.sp,
                                                    fontWeight = FontWeight.SemiBold,
                                                    color = ScoldColors.CrimsonBright
                                                )
                                            }
                                        }
                                    }
                                }
                            }

                            // Genres
                            if (details.tags.isNotEmpty()) {
                                item(key = "tags") {
                                    Column(modifier = Modifier.padding(horizontal = 16.dp, vertical = 12.dp)) {
                                        Text(
                                            text = "Genres",
                                            style = MaterialTheme.typography.titleMedium.copy(
                                                fontWeight = FontWeight.Bold,
                                                color = ScoldColors.TextPrimary
                                            )
                                        )
                                        Spacer(Modifier.height(8.dp))
                                        FlowRow(
                                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                                            verticalArrangement = Arrangement.spacedBy(8.dp)
                                        ) {
                                            details.tags.take(12).forEach { tag ->
                                                LiquidGlassPill(
                                                    modifier = Modifier.clickable { onGenreClick(tag) }
                                                ) {
                                                    Text(
                                                        text = tag,
                                                        fontSize = 11.5.sp,
                                                        fontWeight = FontWeight.Medium,
                                                        color = ScoldColors.TextPrimary,
                                                        modifier = Modifier.padding(horizontal = 13.dp, vertical = 6.dp)
                                                    )
                                                }
                                            }
                                        }
                                    }
                                }
                            }

                            // Cast Photo Rail (tap any actor -> Cast Profile!)
                            if (hasCast) {
                                item(key = "cast_rail") {
                                    Column(modifier = Modifier.padding(top = 8.dp, bottom = 12.dp)) {
                                        Row(
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .padding(horizontal = 16.dp),
                                            horizontalArrangement = Arrangement.SpaceBetween,
                                            verticalAlignment = Alignment.CenterVertically
                                        ) {
                                            Row(
                                                verticalAlignment = Alignment.CenterVertically,
                                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                                            ) {
                                                Box(
                                                    modifier = Modifier
                                                        .width(3.5.dp)
                                                        .height(17.dp)
                                                        .clip(CircleShape)
                                                        .background(ScoldColors.AccentBrush)
                                                )
                                                Text(
                                                    text = "Cast & Crew",
                                                    style = MaterialTheme.typography.titleMedium.copy(
                                                        fontWeight = FontWeight.Bold,
                                                        color = ScoldColors.TextPrimary
                                                    )
                                                )
                                            }
                                        }
                                        Spacer(Modifier.height(12.dp))
                                        LazyRow(
                                            contentPadding = PaddingValues(horizontal = 16.dp),
                                            horizontalArrangement = Arrangement.spacedBy(12.dp)
                                        ) {
                                            itemsIndexed(castMembers.take(18), key = { idx, it -> "${idx}_${it.name}" }) { _, member ->
                                                CastPortraitCard(
                                                    member = member,
                                                    onClick = { onCastClick(member) },
                                                    modifier = Modifier.width(96.dp)
                                                )
                                            }
                                        }
                                    }
                                }
                            }

                            // Upgraded Source Information Card
                            item(key = "source_info") {
                                val foundCount = state.foundStreams.size
                                val activeKey = state.mediaSources[mediaId]?.takeIf { it.isNotBlank() }
                                LiquidGlassPanel(
                                    shape = RoundedCornerShape(22.dp),
                                    cornerRadiusForSheen = 22.dp,
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(horizontal = 16.dp, vertical = 8.dp)
                                ) {
                                    Column(
                                        modifier = Modifier.padding(16.dp),
                                        verticalArrangement = Arrangement.spacedBy(12.dp)
                                    ) {
                                        Row(
                                            modifier = Modifier.fillMaxWidth(),
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.SpaceBetween
                                        ) {
                                            Row(
                                                verticalAlignment = Alignment.CenterVertically,
                                                horizontalArrangement = Arrangement.spacedBy(10.dp),
                                                modifier = Modifier.weight(1f)
                                            ) {
                                                val providerIconUrl = state.installedPlugins
                                                    .firstOrNull { it.name.equals(details.providerName, ignoreCase = true) || it.internalName.equals(details.providerName, ignoreCase = true) }
                                                    ?.iconUrl
                                                com.scold.app.ui.components.ProviderPngIcon(
                                                    iconUrl = providerIconUrl,
                                                    contentDescription = details.providerName,
                                                    modifier = Modifier
                                                        .size(34.dp)
                                                        .clip(RoundedCornerShape(10.dp))
                                                ) {
                                                    Box(
                                                        modifier = Modifier
                                                            .size(34.dp)
                                                            .clip(RoundedCornerShape(10.dp))
                                                            .background(ScoldColors.Crimson.copy(alpha = 0.18f)),
                                                        contentAlignment = Alignment.Center
                                                    ) {
                                                        Icon(
                                                            Icons.Rounded.Layers,
                                                            contentDescription = null,
                                                            tint = ScoldColors.CrimsonBright,
                                                            modifier = Modifier.size(18.dp)
                                                        )
                                                    }
                                                }
                                                Column(verticalArrangement = Arrangement.spacedBy(1.dp)) {
                                                    Text(
                                                        text = "Source Information",
                                                        style = MaterialTheme.typography.titleMedium.copy(
                                                            fontSize = 14.5.sp,
                                                            fontWeight = FontWeight.Bold,
                                                            color = ScoldColors.TextPrimary
                                                        )
                                                    )
                                                    Text(
                                                        text = details.providerName.ifBlank { "Unknown Extension" },
                                                        fontSize = 12.sp,
                                                        fontWeight = FontWeight.SemiBold,
                                                        color = ScoldColors.CrimsonBright,
                                                        maxLines = 1,
                                                        overflow = TextOverflow.Ellipsis
                                                    )
                                                }
                                            }
                                            if (foundCount > 0) {
                                                Surface(
                                                    shape = CircleShape,
                                                    color = ScoldColors.Crimson.copy(alpha = 0.16f),
                                                    border = BorderStroke(0.7.dp, ScoldColors.Crimson.copy(alpha = 0.45f))
                                                ) {
                                                    Text(
                                                        text = "$foundCount Stream${if (foundCount == 1) "" else "s"}",
                                                        fontSize = 10.5.sp,
                                                        fontWeight = FontWeight.Bold,
                                                        color = ScoldColors.CrimsonBright,
                                                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                                                    )
                                                }
                                            }
                                        }

                                        // Metadata Pills Row
                                        FlowRow(
                                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                                            verticalArrangement = Arrangement.spacedBy(8.dp)
                                        ) {
                                            Surface(
                                                shape = RoundedCornerShape(10.dp),
                                                color = Color.White.copy(alpha = 0.06f),
                                                border = BorderStroke(0.6.dp, ScoldColors.Border)
                                            ) {
                                                Text(
                                                    text = "Type: ${details.type}",
                                                    fontSize = 11.sp,
                                                    fontWeight = FontWeight.Medium,
                                                    color = ScoldColors.TextSecondary,
                                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp)
                                                )
                                            }
                                            if (hasEpisodes) {
                                                Surface(
                                                    shape = RoundedCornerShape(10.dp),
                                                    color = Color.White.copy(alpha = 0.06f),
                                                    border = BorderStroke(0.6.dp, ScoldColors.Border)
                                                ) {
                                                    Text(
                                                        text = "${seasons.size} Season${if (seasons.size == 1) "" else "s"} • ${playableEpisodes.size} Ep${if (playableEpisodes.size == 1) "" else "s"}",
                                                        fontSize = 11.sp,
                                                        fontWeight = FontWeight.Medium,
                                                        color = ScoldColors.TextSecondary,
                                                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp)
                                                    )
                                                }
                                            }
                                            details.imdbId?.takeIf { it.isNotBlank() }?.let { id ->
                                                Surface(
                                                    shape = RoundedCornerShape(10.dp),
                                                    color = Color.White.copy(alpha = 0.06f),
                                                    border = BorderStroke(0.6.dp, ScoldColors.Border)
                                                ) {
                                                    Text(
                                                        text = "IMDb: $id",
                                                        fontSize = 11.sp,
                                                        fontWeight = FontWeight.Medium,
                                                        color = ScoldColors.TextSecondary,
                                                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp)
                                                    )
                                                }
                                            }
                                            activeKey?.let { key ->
                                                Surface(
                                                    shape = RoundedCornerShape(10.dp),
                                                    color = Color.White.copy(alpha = 0.06f),
                                                    border = BorderStroke(0.6.dp, ScoldColors.Border)
                                                ) {
                                                    Text(
                                                        text = "Server: $key",
                                                        fontSize = 11.sp,
                                                        fontWeight = FontWeight.Medium,
                                                        color = ScoldColors.TextPrimary,
                                                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp)
                                                    )
                                                }
                                            }
                                        }

                                        if (!primaryData.isNullOrBlank()) {
                                            Surface(
                                                shape = RoundedCornerShape(14.dp),
                                                color = Color.White.copy(alpha = 0.10f),
                                                border = BorderStroke(0.8.dp, ScoldColors.GlassPearlHighlight.copy(alpha = 0.32f)),
                                                modifier = Modifier
                                                    .fillMaxWidth()
                                                    .clip(RoundedCornerShape(14.dp))
                                                    .clickable {
                                                        onPlayClicked(details, primaryData, primaryEp, false, true)
                                                    }
                                            ) {
                                                Row(
                                                    modifier = Modifier
                                                        .fillMaxWidth()
                                                        .padding(horizontal = 14.dp, vertical = 11.dp),
                                                    verticalAlignment = Alignment.CenterVertically,
                                                    horizontalArrangement = Arrangement.Center
                                                ) {
                                                    Icon(
                                                        Icons.Rounded.Tune,
                                                        contentDescription = null,
                                                        tint = ScoldColors.TextPrimary,
                                                        modifier = Modifier.size(16.dp)
                                                    )
                                                    Spacer(Modifier.width(8.dp))
                                                    Text(
                                                        text = "Select Source & Server",
                                                        fontSize = 12.5.sp,
                                                        fontWeight = FontWeight.Bold,
                                                        color = ScoldColors.TextPrimary
                                                    )
                                                }
                                            }
                                        }
                                    }
                                }
                            }
                        }

                        "Episodes" -> {
                            item(key = "season_controls") {
                                Column(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(bottom = 8.dp),
                                    verticalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    if (seasons.size > 1) {
                                        LazyRow(
                                            contentPadding = PaddingValues(horizontal = 16.dp),
                                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                                        ) {
                                            items(seasons) { season ->
                                                val selected = season == selectedSeason
                                                LiquidGlassPill(
                                                    selected = selected,
                                                    onClick = { selectedSeason = season }
                                                ) {
                                                    Text(
                                                        text = "Season $season",
                                                        fontSize = 12.sp,
                                                        fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
                                                        color = if (selected) Color.White else ScoldColors.TextSecondary,
                                                        modifier = Modifier.padding(horizontal = 14.dp, vertical = 7.dp)
                                                    )
                                                }
                                            }
                                        }
                                    }
                                    Row(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .padding(horizontal = 16.dp),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Text(
                                            text = "${visibleEpisodes.size} Episodes",
                                            style = MaterialTheme.typography.labelMedium,
                                            color = ScoldColors.TextSecondary
                                        )
                                        LiquidGlassPill(onClick = { reverseEpisodes = !reverseEpisodes }) {
                                            Row(
                                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
                                                verticalAlignment = Alignment.CenterVertically,
                                                horizontalArrangement = Arrangement.spacedBy(4.dp)
                                            ) {
                                                Icon(
                                                    Icons.Rounded.SwapVert,
                                                    contentDescription = "Sort",
                                                    tint = ScoldColors.TextSecondary,
                                                    modifier = Modifier.size(14.dp)
                                                )
                                                Text(
                                                    text = if (reverseEpisodes) "Newest" else "Oldest",
                                                    fontSize = 11.sp,
                                                    color = ScoldColors.TextPrimary
                                                )
                                            }
                                        }
                                    }
                                }
                            }

                            if (state.settings.streamingPrefs.episodeLayoutStyle == "Horizontal") {
                                item(key = "episodes_horizontal_row") {
                                    LazyRow(
                                        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 6.dp),
                                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                                    ) {
                                        itemsIndexed(
                                            visibleEpisodes,
                                            key = { idx, it -> "h_${idx}_${it.season}_${it.episode}_${it.data}" }
                                        ) { _, ep ->
                                            val epKey = com.scold.app.data.model.episodeProgressKey(
                                                mediaId = mediaId,
                                                episodeData = ep.data,
                                                season = ep.season,
                                                episode = ep.episode
                                            )
                                            val epProgress = state.episodeProgress[epKey]?.progress
                                                ?: if (cwItem != null &&
                                                    cwItem.season == ep.season &&
                                                    cwItem.episode == ep.episode &&
                                                    cwItem.episodeData == ep.data
                                                ) cwItem.progress else 0f
                                            EpisodeCard(
                                                episode = ep,
                                                fallbackPoster = details.backgroundUrl ?: details.posterUrl,
                                                headers = details.posterHeaders,
                                                progress = epProgress,
                                                hideSpoiler = state.settings.streamingPrefs.hideSpoilers && epProgress < 0.85f,
                                                onPlay = { onPlayClicked(details, ep.data, ep, false, false) },
                                                onDownload = { onPlayClicked(details, ep.data, ep, true, false) },
                                                modifier = Modifier.width(292.dp)
                                            )
                                        }
                                    }
                                }
                            } else {
                                itemsIndexed(
                                    visibleEpisodes,
                                    key = { idx, it -> "${idx}_${it.season}_${it.episode}_${it.data}" }
                                ) { _, ep ->
                                    val epKey = com.scold.app.data.model.episodeProgressKey(
                                        mediaId = mediaId,
                                        episodeData = ep.data,
                                        season = ep.season,
                                        episode = ep.episode
                                    )
                                    val epProgress = state.episodeProgress[epKey]?.progress
                                        ?: if (cwItem != null &&
                                            cwItem.season == ep.season &&
                                            cwItem.episode == ep.episode &&
                                            cwItem.episodeData == ep.data
                                        ) cwItem.progress else 0f
                                    EpisodeCard(
                                        episode = ep,
                                        fallbackPoster = details.backgroundUrl ?: details.posterUrl,
                                        headers = details.posterHeaders,
                                        progress = epProgress,
                                        hideSpoiler = state.settings.streamingPrefs.hideSpoilers && epProgress < 0.85f,
                                        onPlay = { onPlayClicked(details, ep.data, ep, false, false) },
                                        onDownload = { onPlayClicked(details, ep.data, ep, true, false) }
                                    )
                                }
                            }
                        }

                        "Related" -> {
                            if (relatedPool.isEmpty() && state.isLoadingRelated) {
                                item(key = "related_loading") {
                                    Box(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .padding(vertical = 40.dp),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        CircularProgressIndicator(
                                            color = ScoldColors.CrimsonBright,
                                            strokeWidth = 2.4.dp,
                                            modifier = Modifier.size(26.dp)
                                        )
                                    }
                                }
                            } else {
                                val relatedRows = relatedPool.chunked(3)
                                itemsIndexed(
                                    items = relatedRows,
                                    key = { rIdx, row -> "rel_row_${rIdx}_${row.firstOrNull()?.id.orEmpty()}" }
                                ) { _, rowItems ->
                                    Row(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .padding(horizontal = 16.dp, vertical = 6.dp),
                                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                                    ) {
                                        rowItems.forEach { rec ->
                                            MediaPosterCard(
                                                item = rec,
                                                showRatingBadge = state.settings.showRatingBadges,
                                                onClick = { onRecommendationClick(rec) },
                                                onLongClick = { quickActionRelatedItem = rec },
                                                modifier = Modifier.weight(1f)
                                            )
                                        }
                                        repeat(3 - rowItems.size) {
                                            Spacer(Modifier.weight(1f))
                                        }
                                    }
                                }
                                if (state.isLoadingMoreRelated) {
                                    item(key = "related_more_spinner") {
                                        Box(
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .padding(vertical = 20.dp),
                                            contentAlignment = Alignment.Center
                                        ) {
                                            CircularProgressIndicator(
                                                color = ScoldColors.CrimsonBright,
                                                strokeWidth = 2.2.dp,
                                                modifier = Modifier.size(22.dp)
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
                }

                // Related poster Hold Quick-Actions Popup
                quickActionRelatedItem?.let { recItem ->
                    val cwMatch = state.continueWatching.firstOrNull {
                        it.id == recItem.id || (it.url == recItem.url && it.providerName.equals(recItem.providerName, ignoreCase = true))
                    }
                    com.scold.app.ui.components.PosterQuickActionsModal(
                        item = recItem,
                        inMyList = state.myList.any { it.id == recItem.id },
                        keepWatchingItem = cwMatch,
                        onDismiss = { quickActionRelatedItem = null },
                        onResume = null,
                        onChooseStream = {
                            onChooseStreamDirect(recItem)
                        },
                        onToggleMyList = { onToggleMyList(recItem) },
                        onOpenDetails = { onRecommendationClick(recItem) }
                    )
                }

                // Slide-up Batch Episode Download Sheet (triggered ONLY by marked header Download icon)
                if (showBatchDownloadSheet && playableEpisodes.isNotEmpty()) {
                    BatchEpisodeDownloadSheet(
                        details = details.copy(episodes = playableEpisodes),
                        existingDownloads = state.downloads,
                        onScanEpisodeStreams = onScanEpisodeStreams,
                        onConfirmBatchDownload = { eps, quality, source ->
                            onBatchDownload(details, eps, quality, source)
                        },
                        onDismiss = { showBatchDownloadSheet = false }
                    )
                }

                // Switch Source Popup Tab (triggered by clicking the active source badge e.g. 4K HDHUB)
                if (showSwitchSourcePopup) {
                    com.scold.app.ui.components.LiquidModalBackdrop(
                        onDismiss = { showSwitchSourcePopup = false }
                    ) {
                        LiquidGlassPanel(
                            elevated = true,
                            shape = RoundedCornerShape(26.dp),
                            cornerRadiusForSheen = 26.dp,
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 20.dp)
                                .clickable(
                                    interactionSource = remember { MutableInteractionSource() },
                                    indication = null
                                ) {}
                        ) {
                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(18.dp),
                                verticalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Column {
                                        Text(
                                            text = "Switch Source",
                                            fontSize = 18.sp,
                                            fontWeight = FontWeight.Bold,
                                            color = ScoldColors.TextPrimary
                                        )
                                        Text(
                                            text = "Current: ${details.providerName.ifBlank { "Unknown" }}",
                                            fontSize = 11.5.sp,
                                            color = ScoldColors.TextSecondary
                                        )
                                    }
                                    GlassCircleButton(
                                        icon = Icons.Rounded.SwapVert,
                                        contentDescription = "Choose Stream",
                                        onClick = {
                                            showSwitchSourcePopup = false
                                            if (!primaryData.isNullOrBlank()) {
                                                onPlayClicked(details, primaryData, primaryEp, false, true)
                                            } else {
                                                onTriggerPrimaryAction(mediaItem, false, true)
                                            }
                                        },
                                        size = 34.dp,
                                        iconSize = 17.dp,
                                        tint = ScoldColors.CrimsonBright,
                                        containerColor = ScoldColors.GlassFillElevated
                                    )
                                }

                                Button(
                                    onClick = {
                                        showSwitchSourcePopup = false
                                        if (!primaryData.isNullOrBlank()) {
                                            onPlayClicked(details, primaryData, primaryEp, false, true)
                                        } else {
                                            onTriggerPrimaryAction(mediaItem, false, true)
                                        }
                                    },
                                    shape = CircleShape,
                                    colors = ButtonDefaults.buttonColors(
                                        containerColor = ScoldColors.TextPrimary,
                                        contentColor = ScoldColors.Background
                                    ),
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Icon(Icons.Rounded.Tune, contentDescription = null, modifier = Modifier.size(17.dp))
                                    Spacer(Modifier.width(7.dp))
                                    Text("Choose Stream / Server (Quality & Size)", fontWeight = FontWeight.Bold, fontSize = 12.5.sp)
                                }

                                if (state.activeProviders.isNotEmpty()) {
                                    Text(
                                        text = "FIND THIS TITLE ON ANOTHER SOURCE",
                                        fontSize = 10.sp,
                                        fontWeight = FontWeight.ExtraBold,
                                        letterSpacing = 0.8.sp,
                                        color = ScoldColors.TextMuted,
                                        modifier = Modifier.padding(top = 4.dp)
                                    )
                                    Column(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .height(220.dp)
                                            .verticalScroll(rememberScrollState()),
                                        verticalArrangement = Arrangement.spacedBy(7.dp)
                                    ) {
                                        state.activeProviders.forEach { provider ->
                                            val isCur = provider.equals(details.providerName, ignoreCase = true)
                                            val isSwitchingThis = state.isSwitchingSource && provider.equals(state.switchingTargetProvider, ignoreCase = true)
                                            Surface(
                                                shape = RoundedCornerShape(14.dp),
                                                color = if (isCur) ScoldColors.Crimson.copy(alpha = 0.22f) else ScoldColors.GlassFill,
                                                border = BorderStroke(
                                                    0.8.dp,
                                                    if (isCur || isSwitchingThis) ScoldColors.CrimsonBright.copy(alpha = 0.55f) else ScoldColors.Border
                                                ),
                                                modifier = Modifier
                                                    .fillMaxWidth()
                                                    .clip(RoundedCornerShape(14.dp))
                                                    .clickable(enabled = !state.isSwitchingSource) {
                                                        if (isCur) {
                                                            showSwitchSourcePopup = false
                                                            if (!primaryData.isNullOrBlank()) {
                                                                onPlayClicked(details, primaryData, primaryEp, false, true)
                                                            } else {
                                                                onTriggerPrimaryAction(mediaItem, false, true)
                                                            }
                                                        } else {
                                                            onSwitchSourceDirect(
                                                                details.title,
                                                                provider,
                                                                details.year,
                                                                details.type
                                                            ) { found ->
                                                                if (found) showSwitchSourcePopup = false
                                                            }
                                                        }
                                                    }
                                            ) {
                                                Row(
                                                    modifier = Modifier
                                                        .fillMaxWidth()
                                                        .padding(horizontal = 14.dp, vertical = 11.dp),
                                                    horizontalArrangement = Arrangement.SpaceBetween,
                                                    verticalAlignment = Alignment.CenterVertically
                                                ) {
                                                    Text(
                                                        text = provider,
                                                        fontSize = 13.sp,
                                                        fontWeight = if (isCur || isSwitchingThis) FontWeight.Bold else FontWeight.Medium,
                                                        color = ScoldColors.TextPrimary
                                                    )
                                                    when {
                                                        isSwitchingThis -> {
                                                            CircularProgressIndicator(
                                                                color = ScoldColors.CrimsonBright,
                                                                strokeWidth = 2.dp,
                                                                modifier = Modifier.size(16.dp)
                                                            )
                                                        }
                                                        isCur -> {
                                                            Text(
                                                                text = "Active",
                                                                fontSize = 10.5.sp,
                                                                fontWeight = FontWeight.Bold,
                                                                color = ScoldColors.CrimsonBright
                                                            )
                                                        }
                                                        else -> {
                                                            Text(
                                                                text = "Switch ›",
                                                                fontSize = 11.sp,
                                                                fontWeight = FontWeight.SemiBold,
                                                                color = ScoldColors.TextSecondary
                                                            )
                                                        }
                                                    }
                                                }
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
        }

        // Scroll-aware floating glass top bar + subtle non-blocking sync line
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .background(topBarBg)
                .statusBarsPadding()
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 14.dp, vertical = 10.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                GlassCircleButton(
                    icon = Icons.AutoMirrored.Rounded.ArrowBack,
                    contentDescription = "Back",
                    onClick = onDismiss,
                    size = 40.dp,
                    iconSize = 20.dp
                )

                val barTitle = state.selectedDetails?.title ?: preview?.title.orEmpty()
                AnimatedVisibility(
                    visible = scrolledPastHero && barTitle.isNotBlank(),
                    enter = fadeIn(),
                    exit = fadeOut(),
                    modifier = Modifier
                        .weight(1f)
                        .padding(horizontal = 12.dp)
                ) {
                    Text(
                        text = barTitle,
                        style = MaterialTheme.typography.titleMedium.copy(
                            fontWeight = FontWeight.Bold,
                            color = ScoldColors.TextPrimary
                        ),
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        textAlign = TextAlign.Center
                    )
                }

                val shareDetails = state.selectedDetails
                if (shareDetails != null) {
                    GlassCircleButton(
                        icon = Icons.Rounded.Share,
                        contentDescription = "Share",
                        onClick = {
                            val send = Intent(Intent.ACTION_SEND).apply {
                                type = "text/plain"
                                putExtra(
                                    Intent.EXTRA_TEXT,
                                    "${shareDetails.title}${shareDetails.year?.let { " ($it)" }.orEmpty()} — ${shareDetails.url}"
                                )
                            }
                            runCatching { context.startActivity(Intent.createChooser(send, "Share title")) }
                        },
                        size = 40.dp,
                        iconSize = 18.dp
                    )
                } else {
                    Spacer(Modifier.size(40.dp))
                }
            }
            if (state.isLoadingDetails) {
                NonBlockingShimmerBar()
            }
        }
    }
}

@Composable
private fun CastPortraitCard(
    member: CastMember,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .clip(RoundedCornerShape(16.dp))
            .liquidClickable(pressedScale = 0.95f, haptic = true, onClick = onClick),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(5.dp)
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .aspectRatio(3f / 4f)
                .clip(RoundedCornerShape(16.dp))
                .border(0.9.dp, ScoldColors.GlassEdgeBrush, RoundedCornerShape(16.dp))
                .adaptiveGlassSheen(cornerRadius = 16.dp, topAlpha = 0.14f)
        ) {
            ActorPortraitImage(
                url = member.imageUrl,
                name = member.name,
                modifier = Modifier.fillMaxSize()
            )
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(28.dp)
                    .align(Alignment.BottomCenter)
                    .background(
                        Brush.verticalGradient(listOf(Color.Transparent, Color(0x8805060A)))
                    )
            )
        }
        Text(
            text = member.name,
            fontSize = 11.5.sp,
            fontWeight = FontWeight.SemiBold,
            color = ScoldColors.TextPrimary,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            textAlign = TextAlign.Center
        )
        member.character?.takeIf { it.isNotBlank() }?.let { ch ->
            Text(
                text = ch,
                fontSize = 10.sp,
                color = ScoldColors.TextMuted,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                textAlign = TextAlign.Center
            )
        }
    }
}

@Composable
private fun EpisodeCard(
    episode: EpisodeItem,
    fallbackPoster: String?,
    headers: Map<String, String> = emptyMap(),
    progress: Float,
    hideSpoiler: Boolean = false,
    onPlay: () -> Unit,
    onDownload: () -> Unit,
    modifier: Modifier = Modifier
) {
    val cardShape = RoundedCornerShape(com.scold.app.ui.theme.ScoldDimens.CardRadius)
    val isLight = ScoldColors.isLightMode
    val cardFill = when {
        ScoldColors.surfaceStyle == "Solid" -> ScoldColors.SurfaceElevated
        ScoldColors.isAmoledMode -> Color(0xD80A0B0F)
        isLight -> Color.White.copy(alpha = 0.80f)
        else -> ScoldColors.GlassFillElevated.copy(alpha = 0.56f)
    }
    Box(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = if (modifier === Modifier) 16.dp else 0.dp, vertical = 5.dp)
            .liquidPress(enabled = true, shape = cardShape)
            .clip(cardShape)
            .background(cardFill, cardShape)
            .border(0.75.dp, ScoldColors.Border.copy(alpha = if (isLight) 0.55f else 0.65f), cardShape)
            .liquidClickable(pressedScale = 0.985f, haptic = true, onClick = onPlay)
    ) {
        Row(
            modifier = Modifier.padding(10.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Box(
                modifier = Modifier
                    .width(124.dp)
                    .aspectRatio(16f / 9f)
                    .clip(RoundedCornerShape(12.dp))
                    .border(0.6.dp, Color.White.copy(alpha = 0.16f), RoundedCornerShape(12.dp))
            ) {
                if (hideSpoiler) {
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .background(ScoldColors.SurfaceElevated),
                        contentAlignment = Alignment.Center
                    ) {
                        com.scold.app.ui.theme.ScoldIcon(
                            kind = com.scold.app.ui.theme.ScoldIconKind.EYE_OFF,
                            tint = ScoldColors.TextMuted,
                            size = 20.dp
                        )
                    }
                } else {
                    ScoldImage(
                        url = episode.posterUrl ?: fallbackPoster,
                        headers = headers,
                        contentDescription = episode.name,
                        modifier = Modifier.fillMaxSize()
                    )
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .background(Color(0x40000000)),
                        contentAlignment = Alignment.Center
                    ) {
                        Box(
                            modifier = Modifier
                                .size(32.dp)
                                .clip(CircleShape)
                                .background(Color(0xDDFFFFFF)),
                            contentAlignment = Alignment.Center
                        ) {
                            com.scold.app.ui.theme.ScoldIcon(
                                kind = com.scold.app.ui.theme.ScoldIconKind.PLAY_FILLED,
                                tint = Color(0xFF07080B),
                                size = 14.dp
                            )
                        }
                    }
                }
                Surface(
                    shape = RoundedCornerShape(6.dp),
                    color = Color(0xCC07080B),
                    modifier = Modifier
                        .align(Alignment.TopStart)
                        .padding(5.dp)
                ) {
                    Text(
                        "E${episode.episode}",
                        style = com.scold.app.ui.theme.ScoldType.Telemetry.copy(fontSize = 10.sp, fontWeight = FontWeight.Bold),
                        color = Color.White,
                        modifier = Modifier.padding(horizontal = 5.dp, vertical = 2.dp)
                    )
                }
                if (progress > 0f) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(3.dp)
                            .align(Alignment.BottomCenter)
                            .background(Color.White.copy(alpha = 0.25f))
                    ) {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth(progress.coerceIn(0.04f, 1f))
                                .height(3.dp)
                                .background(ScoldColors.AccentBrush)
                        )
                    }
                }
            }

            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(3.dp)
            ) {
                Text(
                    text = if (hideSpoiler) "Episode ${episode.episode}" else episode.name,
                    style = com.scold.app.ui.theme.ScoldType.CardTitle.copy(fontSize = 14.sp),
                    color = ScoldColors.TextPrimary,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )
                Row(
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    episode.rating?.let { r ->
                        Text("★ $r", style = com.scold.app.ui.theme.ScoldType.Telemetry.copy(fontSize = 10.5.sp, fontWeight = FontWeight.Bold), color = ScoldColors.Gold)
                    }
                    episode.dubStatus?.let { d ->
                        Text(d, style = com.scold.app.ui.theme.ScoldType.TileLabel.copy(fontSize = 10.5.sp), color = ScoldColors.CrimsonBright)
                    }
                }
                if (!hideSpoiler && !episode.description.isNullOrBlank()) {
                    Text(
                        text = episode.description,
                        style = com.scold.app.ui.theme.ScoldType.BodySmall.copy(fontSize = 11.5.sp),
                        color = ScoldColors.TextSecondary,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis
                    )
                } else if (hideSpoiler) {
                    Text(
                        text = "Spoiler hidden",
                        style = com.scold.app.ui.theme.ScoldType.BodySmall.copy(fontSize = 11.sp),
                        color = ScoldColors.TextMuted
                    )
                }
            }

            IconButton(onClick = onDownload, modifier = Modifier.size(34.dp)) {
                com.scold.app.ui.theme.ScoldIcon(
                    kind = com.scold.app.ui.theme.ScoldIconKind.DOWNLOAD,
                    tint = ScoldColors.TextSecondary,
                    size = 18.dp
                )
            }
        }
    }
}
