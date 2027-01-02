package com.scold.app.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.gestures.detectHorizontalDragGestures
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.displayCutoutPadding
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.OpenInNew
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Bolt
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.ClosedCaption
import androidx.compose.material.icons.rounded.Cloud
import androidx.compose.material.icons.rounded.GraphicEq
import androidx.compose.material.icons.rounded.Hd
import androidx.compose.material.icons.rounded.HighQuality
import androidx.compose.material.icons.rounded.LiveTv
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.Sd
import androidx.compose.material.icons.rounded.Speed
import androidx.compose.material.icons.rounded.Storage
import androidx.compose.material.icons.rounded.SwapVert
import androidx.compose.material.icons.rounded.Tune
import androidx.compose.material.icons.rounded.VideoLibrary
import androidx.compose.material.icons.rounded.Widgets
import androidx.compose.material.icons.rounded.AspectRatio
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.media3.ui.AspectRatioFrameLayout
import com.scold.app.ScoldApp
import com.scold.app.data.model.EpisodeItem
import com.scold.app.data.model.PlayerLaunchRequest
import com.scold.app.data.model.StreamSource
import com.scold.app.ui.components.LiquidGlassPanel
import com.scold.app.ui.components.PlayerActionRegistry
import com.scold.app.ui.components.adaptiveGlassSheen
import com.scold.app.ui.components.liquidClickable
import com.scold.app.ui.theme.ScoldColors
import kotlinx.coroutines.async
import kotlinx.coroutines.awaitAll
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.launch

internal enum class PlayerMenuTab(val label: String, val icon: ImageVector) {
    Quality("Quality", Icons.Rounded.Hd),
    Sources("Sources", Icons.Rounded.Cloud),
    Episodes("Episodes", Icons.Rounded.VideoLibrary),
    Subtitles("Subtitles", Icons.Rounded.ClosedCaption),
    Audio("Audio", Icons.Rounded.GraphicEq),
    More("More", Icons.Rounded.Tune)
}

internal data class AudioTrackOption(
    val id: String,
    val label: String,
    val subtitle: String,
    val selected: Boolean,
    val group: androidx.media3.common.Tracks.Group,
    val trackIndex: Int
)

internal fun contrastInk(bg: Color): Color =
    if (bg.luminance() > 0.56f) Color(0xFF0A0C12) else Color.White

private fun extractHostGroup(stream: StreamSource): String {
    val raw = stream.source.ifBlank { stream.name }.trim()
    val cleaned = raw
        .substringBefore("[")
        .substringBefore("(")
        .substringBefore(" - ")
        .substringBefore("•")
        .substringBefore("|")
        .trim()
    return when {
        cleaned.contains("hubcloud", ignoreCase = true) -> "HubCloud"
        cleaned.contains("pixeldrain", ignoreCase = true) -> "Pixeldrain"
        cleaned.contains("fsl", ignoreCase = true) -> "FSL"
        cleaned.contains("gdflix", ignoreCase = true) -> "GDFlix"
        cleaned.contains("gdtot", ignoreCase = true) -> "GDTot"
        cleaned.contains("vidsrc", ignoreCase = true) -> "VidSrc"
        cleaned.contains("filepress", ignoreCase = true) -> "FilePress"
        cleaned.contains("streamtape", ignoreCase = true) -> "Streamtape"
        cleaned.contains("gofile", ignoreCase = true) -> "GoFile"
        cleaned.contains("buzzheavier", ignoreCase = true) -> "BuzzHeavier"
        cleaned.contains("10gbps", ignoreCase = true) -> "10Gbps"
        cleaned.length in 2..16 -> cleaned
        else -> cleaned.split(" ").firstOrNull().orEmpty().ifBlank { "Server" }
    }
}

private fun extractTechTags(stream: StreamSource): List<String> {
    val text = "${stream.name} ${stream.source}".uppercase()
    return buildList {
        when {
            text.contains("DOLBY VISION") || Regex("""\bDV\b""").containsMatchIn(text) -> add("DV")
            text.contains("HDR10+") -> add("HDR10+")
            text.contains("HDR") -> add("HDR")
        }
        if (text.contains("10BIT") || text.contains("10-BIT")) add("10-bit")
        when {
            text.contains("HEVC") || text.contains("X265") || text.contains("H265") || text.contains("H.265") -> add("HEVC")
            text.contains("X264") || text.contains("H264") || text.contains("H.264") -> add("H.264")
            text.contains("AV1") -> add("AV1")
        }
        when {
            text.contains("WEB-DL") || text.contains("WEBDL") -> add("WEB-DL")
            text.contains("BLURAY") || text.contains("BLU-RAY") -> add("BluRay")
            text.contains("WEBRIP") -> add("WEBRip")
        }
        when {
            text.contains("ATMOS") -> add("Atmos")
            text.contains("EAC3") || text.contains("DDP") -> add("DDP")
            text.contains("AAC") -> add("AAC")
        }
        if (text.contains("DUAL")) add("Dual Audio")
    }.take(4)
}

private fun qualityTierTitle(qualityLabel: String): String = when (qualityLabel) {
    "4K" -> "4K Ultra HD"
    "1440p" -> "2K Quad HD"
    "1080p" -> "1080p Full HD"
    "720p" -> "720p HD"
    "480p", "360p" -> "Standard Definition"
    else -> "Auto / Adaptive"
}

private fun qualityTierOrder(qualityLabel: String): Int = when (qualityLabel) {
    "4K" -> 5
    "1440p" -> 4
    "1080p" -> 3
    "720p" -> 2
    "480p" -> 1
    "360p" -> 0
    else -> -1
}

private fun qualityIcon(qualityLabel: String): ImageVector = when (qualityLabel) {
    "4K" -> Icons.Rounded.HighQuality
    "1440p", "1080p" -> Icons.Rounded.Hd
    "720p", "480p", "360p" -> Icons.Rounded.Sd
    else -> Icons.Rounded.AutoAwesome
}

private fun cleanServerTitle(stream: StreamSource): String {
    val raw = stream.name.ifBlank { stream.source }.trim()
    return raw.replace(Regex("""\s+"""), " ")
}

private fun cleanSubHost(stream: StreamSource): String {
    val s = stream.source.trim()
    val hostMatch = Regex("""\[([^\]]+)]""").find(s)?.groupValues?.get(1)
    return hostMatch?.takeIf { it.isNotBlank() } ?: extractHostGroup(stream)
}

/**
 * Ultra-modern floating Player Sidebar that honors ALL Scold Appearance settings:
 * - Surface Style (Liquid Glass 5-layer optics / Frosted Glass / Solid)
 * - Theme Mode (Dark / Light)
 * - Background Style (Obsidian / AMOLED / Midnight / Graphite)
 * - Accent Theme (Arctic / Crimson / Emerald / Violet / Amber / Rose)
 * - Gradients & Glow On/Off & Glass Refraction Strength
 *
 * Sources tab adds smart Categories (All / Quality / Format / Host), grouped section headers,
 * Quality icon+label badges, real async HTTP HEAD Size icon+label badges, and codec micro tags.
 */
@OptIn(ExperimentalLayoutApi::class)
@Composable
internal fun PlayerSidebarOverlay(
    activeTab: PlayerMenuTab?,
    request: PlayerLaunchRequest,
    activeStream: StreamSource?,
    activeStreamIndex: Int,
    hasSelectionActive: Boolean = true,
    manualSourceLocked: Boolean = false,
    bufferingSkippedCount: Int = 0,
    failedUrls: Set<String> = emptySet(),
    bufferingUrls: Set<String> = emptySet(),
    autoQualityMode: Boolean,
    selectedSubtitleUrl: String?,
    textTracks: List<AudioTrackOption> = emptyList(),
    audioTracks: List<AudioTrackOption>,
    playbackSpeed: Float,
    resizeMode: Int,
    onSelectTab: (PlayerMenuTab) -> Unit,
    onClose: () -> Unit,
    onSelectAutoQuality: () -> Unit,
    onSelectQualityGroup: (Int, StreamSource) -> Unit,
    onSelectSource: (Int, StreamSource) -> Unit,
    onSelectEpisode: (EpisodeItem) -> Unit,
    onSelectSubtitle: (String?) -> Unit,
    onSelectTextTrack: (AudioTrackOption?) -> Unit = {},
    onSelectAudioTrack: (AudioTrackOption) -> Unit,
    onChangeSpeed: (Float) -> Unit,
    onChangeResizeMode: (Int) -> Unit,
    onOpenExternal: (StreamSource) -> Unit,
    onRetryStream: () -> Unit,
    onReloadSources: () -> Unit = {},
    showStreamRawNames: Boolean = false
) {
    val isLight = ScoldColors.isLightMode
    val surfaceStyle = ScoldColors.surfaceStyle
    val gradOn = ScoldColors.gradientsEnabled
    val accent = ScoldColors.Crimson
    val accentBright = ScoldColors.CrimsonBright
    val accentEnd = ScoldColors.AccentEnd
    val textPrimary = ScoldColors.TextPrimary
    val textSecondary = ScoldColors.TextSecondary
    val textMuted = ScoldColors.TextMuted
    val activeInk = contrastInk(accent)

    // Probe real file sizes asynchronously when the Sources tab is opened
    val probedSizes = remember(request.episodeData, request.preloadedStreams) {
        mutableStateMapOf<String, String>()
    }
    var probingSizes by remember(request.episodeData, request.preloadedStreams) { mutableStateOf(false) }

    // Hoisted Sources sort/filter/scroll state so Sort sits right next to Close and always jumps to top
    var selectedCategory by remember(request.episodeData, request.preloadedStreams) {
        mutableStateOf("All")
    }
    var sourceSortField by remember(request.episodeData) { mutableStateOf("Default") } // Default, Quality, Size
    var sourceSortDesc by remember(request.episodeData) { mutableStateOf(true) }
    var showSortMenu by remember { mutableStateOf(false) }
    val sourcesListState = rememberLazyListState()
    val sidebarScope = rememberCoroutineScope()

    LaunchedEffect(sourceSortField, sourceSortDesc, selectedCategory, activeTab) {
        if (activeTab == PlayerMenuTab.Sources) {
            sourcesListState.scrollToItem(0)
        }
    }

    LaunchedEffect(activeTab, request.preloadedStreams) {
        if (activeTab == PlayerMenuTab.Sources) {
            val needProbe = request.preloadedStreams.filter {
                it.sizeLabel.isNullOrBlank() && !it.isM3u8 && !it.isDash &&
                    !probedSizes.containsKey(it.url) && it.url.startsWith("http", ignoreCase = true)
            }
            if (needProbe.isNotEmpty()) {
                probingSizes = true
                coroutineScope {
                    needProbe.take(12).map { s ->
                        async {
                            val res = runCatching {
                                ScoldApp.instance.mediaRepository.probeStreamSize(s, ScoldApp.instance.httpClient)
                            }.getOrNull()
                            if (res != null) {
                                probedSizes[s.url] = res.first
                            }
                        }
                    }.awaitAll()
                }
                probingSizes = false
            }
        }
    }

    val scrimColor = if (isLight) Color(0x66101218) else Color(0x9E06070A)

    AnimatedVisibility(
        visible = activeTab != null,
        enter = fadeIn(tween(180)),
        exit = fadeOut(tween(140)),
        modifier = Modifier.fillMaxSize()
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(scrimColor)
                .clickable(
                    interactionSource = remember { MutableInteractionSource() },
                    indication = null,
                    onClick = onClose
                )
        ) {
            val tab = activeTab ?: PlayerMenuTab.Quality
            val isSourcesLoading = request.isLoadingStreams ||
                request.sourceLoadState == com.scold.app.data.model.SourceLoadState.LOADING
            val dedupedStreams = remember(request.preloadedStreams) {
                com.scold.app.data.provider.StreamUrlHelper.dedupeStreams(request.preloadedStreams)
            }
            val countLabel = when (tab) {
                PlayerMenuTab.Quality -> {
                    val tiers = dedupedStreams.map { it.qualityLabel }.distinct().size
                    if (isSourcesLoading && tiers == 0) "Loading…" else "$tiers tier${if (tiers == 1) "" else "s"}"
                }
                PlayerMenuTab.Sources -> {
                    if (isSourcesLoading) "${dedupedStreams.size} found…"
                    else "${dedupedStreams.size} source${if (dedupedStreams.size == 1) "" else "s"}"
                }
                PlayerMenuTab.Episodes -> "${request.allEpisodes.size} ep${if (request.allEpisodes.size == 1) "" else "s"}"
                PlayerMenuTab.Subtitles -> "${request.preloadedSubtitles.size} track${if (request.preloadedSubtitles.size == 1) "" else "s"}"
                PlayerMenuTab.Audio -> "${audioTracks.size.coerceAtLeast(1)} track${if (audioTracks.size <= 1) "" else "s"}"
                PlayerMenuTab.More -> "Controls"
            }

            val visibleTabs = remember(request.allEpisodes.isNotEmpty()) {
                if (request.allEpisodes.isNotEmpty()) PlayerMenuTab.entries
                else PlayerMenuTab.entries.filterNot { it == PlayerMenuTab.Episodes }
            }
            val effectiveTab = if (tab !in visibleTabs) PlayerMenuTab.Quality else tab
            LaunchedEffect(tab, visibleTabs) {
                if (tab !in visibleTabs) onSelectTab(PlayerMenuTab.Quality)
            }

            Column(
                modifier = Modifier
                    .align(Alignment.CenterEnd)
                    .displayCutoutPadding()
                    .fillMaxHeight()
                    .fillMaxWidth(0.54f)
                    .widthIn(min = 340.dp, max = 500.dp)
                    .padding(end = 14.dp, top = 12.dp, bottom = 12.dp)
                    .animateEnterExit(
                        enter = slideInHorizontally(spring(dampingRatio = 0.84f, stiffness = 340f)) { it / 2 } +
                            scaleIn(initialScale = 0.96f, animationSpec = tween(200)),
                        exit = slideOutHorizontally(tween(160)) { it / 2 } +
                            scaleOut(targetScale = 0.97f, animationSpec = tween(140))
                    )
                    .clickable(
                        interactionSource = remember { MutableInteractionSource() },
                        indication = null
                    ) {},
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                // 1. Floating Icon-Only Theme-Adaptive Glass Tab Bar with iOS Finger-Slide Capsule
                val selectedIdx = visibleTabs.indexOf(effectiveTab).coerceAtLeast(0)
                var isDraggingTab by remember { mutableStateOf(false) }
                var dragTabPos by remember { mutableFloatStateOf(selectedIdx.toFloat()) }
                val haptics = LocalHapticFeedback.current
                val animTabPos by androidx.compose.animation.core.animateFloatAsState(
                    targetValue = if (isDraggingTab) dragTabPos else selectedIdx.toFloat(),
                    animationSpec = if (isDraggingTab) {
                        androidx.compose.animation.core.spring(dampingRatio = 0.95f, stiffness = 1200f)
                    } else {
                        com.scold.app.ui.components.LiquidMotion.SpringDockStretch
                    },
                    label = "sidebar_ios_slide_pos"
                )
                val slideStretch = kotlin.math.abs(animTabPos - (if (isDraggingTab) dragTabPos else selectedIdx.toFloat())).coerceIn(0f, 1f)
                val pillScaleX = 1f + slideStretch * 0.22f + (if (isDraggingTab) 0.08f else 0f)
                val pillScaleY = 1f - slideStretch * 0.08f
                val activeBrush = if (gradOn) {
                    Brush.linearGradient(listOf(accent, accentEnd))
                } else {
                    Brush.verticalGradient(listOf(accent, accent))
                }

                val panelAlphaOverride = when (surfaceStyle) {
                    "Solid" -> 0.98f
                    "Soft Glass" -> if (isLight) 0.86f else 0.74f
                    "Smoky Glass" -> if (isLight) 0.90f else 0.86f
                    "Frosted Glass" -> if (isLight) 0.90f else 0.84f
                    else -> if (isLight) 0.88f else if (ScoldColors.isAmoledMode) 0.92f else 0.80f
                }

                LiquidGlassPanel(
                    shape = RoundedCornerShape(22.dp),
                    cornerRadiusForSheen = 22.dp,
                    elevated = true,
                    surfaceAlphaOverride = panelAlphaOverride,
                    borderWidth = 1.dp,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    BoxWithConstraints(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(46.dp)
                            .padding(5.dp)
                            .pointerInput(visibleTabs) {
                                if (visibleTabs.isEmpty()) return@pointerInput
                                val slotPx = (size.width / visibleTabs.size.toFloat()).coerceAtLeast(1f)
                                detectHorizontalDragGestures(
                                    onDragStart = { off ->
                                        isDraggingTab = true
                                        dragTabPos = ((off.x / slotPx) - 0.5f).coerceIn(0f, (visibleTabs.size - 1).toFloat())
                                    },
                                    onDragEnd = {
                                        val target = kotlin.math.round(dragTabPos).toInt().coerceIn(0, visibleTabs.lastIndex)
                                        isDraggingTab = false
                                        onSelectTab(visibleTabs[target])
                                    },
                                    onDragCancel = { isDraggingTab = false },
                                    onHorizontalDrag = { change, _ ->
                                        change.consume()
                                        val nextPos = ((change.position.x / slotPx) - 0.5f).coerceIn(0f, (visibleTabs.size - 1).toFloat())
                                        val prevNearest = kotlin.math.round(dragTabPos).toInt().coerceIn(0, visibleTabs.lastIndex)
                                        val nearest = kotlin.math.round(nextPos).toInt().coerceIn(0, visibleTabs.lastIndex)
                                        dragTabPos = nextPos
                                        if (nearest != prevNearest) {
                                            runCatching { haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove) }
                                            onSelectTab(visibleTabs[nearest])
                                        }
                                    }
                                )
                            }
                    ) {
                        val slotW = if (visibleTabs.isNotEmpty()) maxWidth / visibleTabs.size else maxWidth
                        Box(
                            modifier = Modifier
                                .offset(x = slotW * animTabPos)
                                .width(slotW)
                                .fillMaxHeight()
                                .graphicsLayer {
                                    scaleX = pillScaleX
                                    scaleY = pillScaleY
                                }
                                .clip(RoundedCornerShape(16.dp))
                                .background(activeBrush, RoundedCornerShape(16.dp))
                                .border(
                                    0.75.dp,
                                    Color.White.copy(alpha = if (gradOn) 0.44f else 0.18f),
                                    RoundedCornerShape(16.dp)
                                )
                        )
                        Row(modifier = Modifier.fillMaxSize(), verticalAlignment = Alignment.CenterVertically) {
                            visibleTabs.forEachIndexed { idx, item ->
                                val visualSelected = if (isDraggingTab) {
                                    kotlin.math.round(dragTabPos).toInt().coerceIn(0, visibleTabs.lastIndex) == idx
                                } else {
                                    item == tab
                                }
                                val tabTint by animateColorAsState(
                                    targetValue = if (visualSelected) activeInk else textSecondary,
                                    animationSpec = tween(150),
                                    label = "sidebar_tab_tint_$idx"
                                )
                                Box(
                                    modifier = Modifier
                                        .weight(1f)
                                        .fillMaxHeight()
                                        .clip(RoundedCornerShape(16.dp))
                                        .liquidClickable(pressedScale = 0.90f, haptic = true) { onSelectTab(item) },
                                    contentAlignment = Alignment.Center
                                ) {
                                    Icon(
                                        imageVector = item.icon,
                                        contentDescription = item.label,
                                        tint = tabTint,
                                        modifier = Modifier.size(20.dp)
                                    )
                                }
                            }
                        }
                    }
                }

                // 2. Main Theme-Adaptive Floating Content Card
                LiquidGlassPanel(
                    shape = RoundedCornerShape(26.dp),
                    cornerRadiusForSheen = 26.dp,
                    elevated = true,
                    surfaceAlphaOverride = panelAlphaOverride,
                    borderWidth = 1.dp,
                    modifier = Modifier
                        .fillMaxWidth()
                        .weight(1f)
                ) {
                    Column(modifier = Modifier.fillMaxSize()) {
                        // Sleek Panel Header Row (Sort options pinned beside Close icon on Sources tab)
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(start = 16.dp, end = 12.dp, top = 12.dp, bottom = 10.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                                modifier = Modifier.weight(1f, fill = false)
                            ) {
                                Box(
                                    modifier = Modifier
                                        .width(3.5.dp)
                                        .height(17.dp)
                                        .clip(CircleShape)
                                        .background(
                                            if (gradOn) ScoldColors.AccentBrush
                                            else Brush.verticalGradient(listOf(accent, accent))
                                        )
                                )
                                Text(
                                    text = tab.label,
                                    fontSize = 15.5.sp,
                                    fontWeight = FontWeight.ExtraBold,
                                    color = textPrimary,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                                Surface(
                                    shape = CircleShape,
                                    color = if (surfaceStyle == "Solid") ScoldColors.SurfaceBright
                                    else accent.copy(alpha = if (isLight) 0.14f else 0.20f),
                                    border = BorderStroke(
                                        0.6.dp,
                                        if (surfaceStyle == "Solid") ScoldColors.Border
                                        else accent.copy(alpha = 0.36f)
                                    )
                                ) {
                                    Text(
                                        text = countLabel,
                                        fontSize = 10.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = if (surfaceStyle == "Solid") textSecondary else accentBright,
                                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.5.dp),
                                        maxLines = 1
                                    )
                                }
                            }

                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                if (tab == PlayerMenuTab.Sources) {
                                    val activeSortLabel = when (sourceSortField) {
                                        "Quality" -> if (sourceSortDesc) "Quality ↓" else "Quality ↑"
                                        "Size" -> if (sourceSortDesc) "Size ↓" else "Size ↑"
                                        else -> "Sort"
                                    }
                                    Box {
                                        Row(
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.spacedBy(4.dp),
                                            modifier = Modifier
                                                .height(30.dp)
                                                .clip(CircleShape)
                                                .background(
                                                    if (sourceSortField != "Default") accent.copy(alpha = 0.24f)
                                                    else if (isLight) Color.Black.copy(alpha = 0.06f)
                                                    else Color.White.copy(alpha = 0.10f),
                                                    CircleShape
                                                )
                                                .border(
                                                    0.65.dp,
                                                    if (sourceSortField != "Default") accent.copy(alpha = 0.65f) else ScoldColors.Border,
                                                    CircleShape
                                                )
                                                .liquidClickable(pressedScale = 0.92f, haptic = true) {
                                                    showSortMenu = true
                                                }
                                                .padding(horizontal = 10.dp)
                                        ) {
                                            Icon(
                                                Icons.Rounded.SwapVert,
                                                contentDescription = "Sort sources",
                                                tint = if (sourceSortField != "Default") accentBright else textPrimary,
                                                modifier = Modifier.size(14.dp)
                                            )
                                            Text(
                                                text = activeSortLabel,
                                                fontSize = 10.5.sp,
                                                fontWeight = FontWeight.Bold,
                                                color = if (sourceSortField != "Default") accentBright else textPrimary,
                                                maxLines = 1
                                            )
                                        }
                                        DropdownMenu(
                                            expanded = showSortMenu,
                                            onDismissRequest = { showSortMenu = false },
                                            containerColor = ScoldColors.SurfaceElevated
                                        ) {
                                            val sortOptions = listOf(
                                                Triple("Default", true, "Default Order"),
                                                Triple("Quality", true, "Quality (High → Low)"),
                                                Triple("Quality", false, "Quality (Low → High)"),
                                                Triple("Size", true, "Size (Large → Small)"),
                                                Triple("Size", false, "Size (Small → Large)")
                                            )
                                            sortOptions.forEach { (field, desc, optLabel) ->
                                                val isSel = sourceSortField == field && (field == "Default" || sourceSortDesc == desc)
                                                DropdownMenuItem(
                                                    text = {
                                                        Text(
                                                            optLabel,
                                                            color = if (isSel) accentBright else textPrimary,
                                                            fontWeight = if (isSel) FontWeight.Bold else FontWeight.Medium,
                                                            fontSize = 12.5.sp
                                                        )
                                                    },
                                                    trailingIcon = if (isSel) {
                                                        {
                                                            Icon(
                                                                Icons.Rounded.Check,
                                                                contentDescription = null,
                                                                tint = accentBright,
                                                                modifier = Modifier.size(16.dp)
                                                            )
                                                        }
                                                    } else null,
                                                    onClick = {
                                                        sourceSortField = field
                                                        sourceSortDesc = desc
                                                        showSortMenu = false
                                                        sidebarScope.launch {
                                                            sourcesListState.scrollToItem(0)
                                                        }
                                                    }
                                                )
                                            }
                                        }
                                    }
                                }

                                Box(
                                    modifier = Modifier
                                        .size(30.dp)
                                        .clip(CircleShape)
                                        .background(
                                            if (isLight) Color.Black.copy(alpha = 0.06f)
                                            else Color.White.copy(alpha = 0.10f)
                                        )
                                        .border(0.6.dp, ScoldColors.Border, CircleShape)
                                        .liquidClickable(pressedScale = 0.90f, haptic = true, onClick = onClose),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Icon(
                                        Icons.Rounded.Close,
                                        contentDescription = "Close sidebar",
                                        tint = textPrimary,
                                        modifier = Modifier.size(16.dp)
                                    )
                                }
                            }
                        }

                        HorizontalDivider(color = ScoldColors.Border.copy(alpha = 0.65f), thickness = 0.7.dp)

                        // Tab Body
                        when (effectiveTab) {
                            PlayerMenuTab.Quality -> {
                                val grouped = remember(request.preloadedStreams) {
                                    request.preloadedStreams
                                        .withIndex()
                                        .groupBy { it.value.qualityLabel }
                                        .entries
                                        .sortedByDescending { it.value.maxOf { s -> s.value.quality } }
                                }
                                val autoSubtitle = remember(
                                    activeStream?.qualityLabel,
                                    isSourcesLoading,
                                    bufferingSkippedCount,
                                    manualSourceLocked
                                ) {
                                    when {
                                        manualSourceLocked -> "Manual source locked · Tap to switch back to Auto"
                                        isSourcesLoading -> "Waiting for full scan to pick fastest non-buffering source…"
                                        bufferingSkippedCount > 0 ->
                                            "Smart anti-buffer · Now ${activeStream?.qualityLabel ?: "Auto"} · $bufferingSkippedCount slow skipped"
                                        else ->
                                            "Smart anti-buffer · Best smooth source (${activeStream?.qualityLabel ?: "Auto"})"
                                    }
                                }
                                LazyColumn(
                                    contentPadding = PaddingValues(10.dp),
                                    verticalArrangement = Arrangement.spacedBy(7.dp),
                                    modifier = Modifier.fillMaxSize()
                                ) {
                                    item(key = "q_auto") {
                                        SidebarOptionCard(
                                            title = "Auto (Recommended)",
                                            subtitle = autoSubtitle,
                                            leadingIcon = Icons.Rounded.AutoAwesome,
                                            selected = autoQualityMode && !manualSourceLocked,
                                            onClick = onSelectAutoQuality
                                        )
                                    }
                                    itemsIndexed(grouped) { _, entry ->
                                        val qLabel = entry.key
                                        val streamsAtQ = entry.value
                                        val firstIdx = streamsAtQ.first().index
                                        val serverCount = streamsAtQ.size
                                        val serverNames = streamsAtQ
                                            .map { extractHostGroup(it.value) }
                                            .distinct()
                                            .joinToString(" · ")
                                        val isSelected = !autoQualityMode && !manualSourceLocked && hasSelectionActive && activeStream?.qualityLabel == qLabel
                                        SidebarOptionCard(
                                            title = qualityTierTitle(qLabel),
                                            subtitle = "$serverCount server${if (serverCount == 1) "" else "s"} · $serverNames",
                                            leadingIcon = qualityIcon(qLabel),
                                            badgeText = qLabel,
                                            selected = isSelected,
                                            onClick = { onSelectQualityGroup(firstIdx, streamsAtQ.first().value) }
                                        )
                                    }
                                }
                            }

                            PlayerMenuTab.Sources -> {
                                fun parseSizeToBytes(stream: StreamSource): Long {
                                    if (stream.sizeBytes > 0L) return stream.sizeBytes
                                    val label = stream.sizeLabel?.takeIf { it.isNotBlank() } ?: probedSizes[stream.url] ?: return -1L
                                    val m = Regex("""(\d+(?:\.\d+)?)\s*(GB|MB|KB|B)""", RegexOption.IGNORE_CASE).find(label) ?: return -1L
                                    val num = m.groupValues[1].toDoubleOrNull() ?: return -1L
                                    return when (m.groupValues[2].uppercase()) {
                                        "GB" -> (num * 1024 * 1024 * 1024).toLong()
                                        "MB" -> (num * 1024 * 1024).toLong()
                                        "KB" -> (num * 1024).toLong()
                                        else -> num.toLong()
                                    }
                                }

                                val dedupedWithIndex = remember(request.preloadedStreams) {
                                    val seenUrls = HashSet<String>()
                                    val seenKeys = HashSet<String>()
                                    val out = mutableListOf<IndexedValue<StreamSource>>()
                                    // Always include the currently active stream index if present
                                    val primaryOrder = buildList {
                                        if (activeStreamIndex in request.preloadedStreams.indices) {
                                            add(IndexedValue(activeStreamIndex, request.preloadedStreams[activeStreamIndex]))
                                        }
                                        request.preloadedStreams.withIndex().forEach { iv ->
                                            if (iv.index != activeStreamIndex) add(iv)
                                        }
                                    }
                                    primaryOrder.forEach { iv ->
                                        val s = iv.value
                                        val urlKey = s.url.trim().substringBefore("?").trimEnd('/').lowercase()
                                        val exactKey = s.url.trim()
                                        if (exactKey !in seenUrls && urlKey !in seenKeys) {
                                            seenUrls.add(exactKey)
                                            seenKeys.add(urlKey)
                                            out.add(iv)
                                        }
                                    }
                                    out.sortedBy { it.index }
                                }
                                val resolvedSelectedIndex = remember(request.preloadedStreams, activeStream?.url, activeStreamIndex, dedupedWithIndex) {
                                    val targetUrl = activeStream?.url?.trim().orEmpty()
                                    if (targetUrl.isNotEmpty()) {
                                        dedupedWithIndex.firstOrNull { it.value.url.trim() == targetUrl }?.index
                                            ?: dedupedWithIndex.firstOrNull { it.index == activeStreamIndex }?.index
                                            ?: -1
                                    } else {
                                        dedupedWithIndex.firstOrNull { it.index == activeStreamIndex }?.index ?: -1
                                    }
                                }
                                val categories = remember(dedupedWithIndex) {
                                    val streams = dedupedWithIndex.map { it.value }
                                    val qTiers = streams.map { it.qualityLabel }.distinct()
                                        .sortedByDescending { qualityTierOrder(it) }
                                    val hosts = streams.map { extractHostGroup(it) }.distinct()
                                    val hasDirect = streams.any { !it.isM3u8 && !it.isDash }
                                    val hasHls = streams.any { it.isM3u8 }
                                    val hasDash = streams.any { it.isDash }
                                    buildList {
                                        add("All")
                                        qTiers.forEach { add(it) }
                                        if (hasDirect && (hasHls || hasDash)) add("Direct")
                                        if (hasHls) add("HLS")
                                        if (hasDash) add("DASH")
                                        if (hosts.size > 1) {
                                            hosts.forEach { if (it !in this) add(it) }
                                        }
                                    }
                                }
                                val filteredWithIndex = remember(dedupedWithIndex, selectedCategory, sourceSortField, sourceSortDesc, probedSizes.size, failedUrls, bufferingUrls) {
                                    val filtered = dedupedWithIndex.filter { (_, s) ->
                                        when (selectedCategory) {
                                            "All" -> true
                                            "Direct" -> !s.isM3u8 && !s.isDash
                                            "HLS" -> s.isM3u8
                                            "DASH" -> s.isDash
                                            "4K", "1440p", "1080p", "720p", "480p", "360p", "Auto" -> s.qualityLabel == selectedCategory
                                            else -> extractHostGroup(s).equals(selectedCategory, ignoreCase = true)
                                        }
                                    }
                                    fun bestSourceScore(s: StreamSource): Long {
                                        val isFailed = s.url in failedUrls
                                        val isBufferingSlow = s.url in bufferingUrls
                                        val healthBonus = when {
                                            isFailed -> -1_000_000_000L
                                            isBufferingSlow -> -500_000_000L
                                            else -> 0L
                                        }
                                        val qScore = qualityTierOrder(s.qualityLabel).coerceAtLeast(0) * 10_000_000L
                                        val formatBonus = when {
                                            !s.isM3u8 && !s.isDash -> 3_000_000L
                                            s.isM3u8 -> 2_000_000L
                                            else -> 1_000_000L
                                        }
                                        val sizeBonus = (parseSizeToBytes(s) / (1024L * 1024L)).coerceIn(0L, 50_000L)
                                        return healthBonus + qScore + formatBonus + sizeBonus
                                    }
                                    when (sourceSortField) {
                                        "Quality" -> if (sourceSortDesc) {
                                            filtered.sortedWith(compareByDescending<IndexedValue<StreamSource>> { qualityTierOrder(it.value.qualityLabel) }.thenByDescending { parseSizeToBytes(it.value) })
                                        } else {
                                            filtered.sortedWith(compareBy<IndexedValue<StreamSource>> { qualityTierOrder(it.value.qualityLabel).let { q -> if (q <= 0) Int.MAX_VALUE else q } }.thenBy { parseSizeToBytes(it.value).let { b -> if (b < 0) Long.MAX_VALUE else b } })
                                        }
                                        "Size" -> if (sourceSortDesc) {
                                            filtered.sortedWith(compareByDescending<IndexedValue<StreamSource>> { parseSizeToBytes(it.value) }.thenByDescending { qualityTierOrder(it.value.qualityLabel) })
                                        } else {
                                            filtered.sortedWith(compareBy<IndexedValue<StreamSource>> { parseSizeToBytes(it.value).let { b -> if (b <= 0L) Long.MAX_VALUE else b } }.thenByDescending { qualityTierOrder(it.value.qualityLabel) })
                                        }
                                        else -> filtered.sortedByDescending { bestSourceScore(it.value) }
                                    }
                                }

                                Column(modifier = Modifier.fillMaxSize()) {
                                    // Live source discovery indicator while providers are still resolving
                                    if (isSourcesLoading) {
                                        Row(
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .padding(horizontal = 12.dp, vertical = 7.dp)
                                                .clip(RoundedCornerShape(12.dp))
                                                .background(accent.copy(alpha = if (isLight) 0.12f else 0.18f), RoundedCornerShape(12.dp))
                                                .border(0.7.dp, accent.copy(alpha = 0.35f), RoundedCornerShape(12.dp))
                                                .padding(horizontal = 12.dp, vertical = 8.dp),
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                                        ) {
                                            androidx.compose.material3.CircularProgressIndicator(
                                                modifier = Modifier.size(15.dp),
                                                strokeWidth = 2.dp,
                                                color = accentBright
                                            )
                                            Text(
                                                text = if (dedupedWithIndex.isEmpty()) "Scanning all available sources…"
                                                else "Scanning… (${dedupedWithIndex.size} found) · selection starts when complete",
                                                fontSize = 11.sp,
                                                fontWeight = FontWeight.SemiBold,
                                                color = textPrimary,
                                                maxLines = 2,
                                                overflow = TextOverflow.Ellipsis
                                            )
                                        }
                                    } else if (request.isOfflineLocal && request.episodeData.isNotBlank() && dedupedWithIndex.none { !it.value.url.startsWith("file://") }) {
                                        Row(
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .padding(horizontal = 12.dp, vertical = 7.dp)
                                                .clip(RoundedCornerShape(12.dp))
                                                .background(accent.copy(alpha = if (isLight) 0.12f else 0.18f), RoundedCornerShape(12.dp))
                                                .border(0.7.dp, accent.copy(alpha = 0.40f), RoundedCornerShape(12.dp))
                                                .liquidClickable(pressedScale = 0.97f, haptic = true) { onReloadSources() }
                                                .padding(horizontal = 12.dp, vertical = 9.dp),
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                                        ) {
                                            Icon(
                                                Icons.Rounded.Cloud,
                                                contentDescription = null,
                                                tint = accentBright,
                                                modifier = Modifier.size(16.dp)
                                            )
                                            Column(modifier = Modifier.weight(1f)) {
                                                Text(
                                                    text = "Load Online Sources",
                                                    fontSize = 12.sp,
                                                    fontWeight = FontWeight.Bold,
                                                    color = textPrimary
                                                )
                                                Text(
                                                    text = "Stream higher quality or switch servers online",
                                                    fontSize = 10.sp,
                                                    color = textSecondary,
                                                    maxLines = 1,
                                                    overflow = TextOverflow.Ellipsis
                                                )
                                            }
                                            Icon(
                                                Icons.Rounded.Refresh,
                                                contentDescription = null,
                                                tint = accentBright,
                                                modifier = Modifier.size(15.dp)
                                            )
                                        }
                                    }

                                    // Source Category Filter Chips
                                    if (categories.size > 1) {
                                        LazyRow(
                                            contentPadding = PaddingValues(horizontal = 12.dp, vertical = 7.dp),
                                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                                        ) {
                                            items(categories) { cat ->
                                                val sel = cat == selectedCategory
                                                val count = if (cat == "All") dedupedWithIndex.size else {
                                                    dedupedWithIndex.count { (_, s) ->
                                                        when (cat) {
                                                            "Direct" -> !s.isM3u8 && !s.isDash
                                                            "HLS" -> s.isM3u8
                                                            "DASH" -> s.isDash
                                                            "4K", "1440p", "1080p", "720p", "480p", "360p", "Auto" -> s.qualityLabel == cat
                                                            else -> extractHostGroup(s).equals(cat, ignoreCase = true)
                                                        }
                                                    }
                                                }
                                                val chipBrush = if (sel) {
                                                    if (gradOn) Brush.linearGradient(listOf(accent, accentEnd))
                                                    else Brush.verticalGradient(listOf(accent, accent))
                                                } else {
                                                    Brush.verticalGradient(
                                                        listOf(
                                                            if (isLight) Color.Black.copy(alpha = 0.05f) else Color.White.copy(alpha = 0.08f),
                                                            if (isLight) Color.Black.copy(alpha = 0.05f) else Color.White.copy(alpha = 0.08f)
                                                        )
                                                    )
                                                }
                                                Box(
                                                    modifier = Modifier
                                                        .clip(CircleShape)
                                                        .background(chipBrush, CircleShape)
                                                        .border(
                                                            0.7.dp,
                                                            if (sel) Color.White.copy(alpha = if (gradOn) 0.36f else 0.14f)
                                                            else ScoldColors.Border,
                                                            CircleShape
                                                        )
                                                        .liquidClickable(pressedScale = 0.94f, haptic = true) {
                                                            selectedCategory = cat
                                                            sidebarScope.launch { sourcesListState.scrollToItem(0) }
                                                        }
                                                        .padding(horizontal = 11.dp, vertical = 5.5.dp)
                                                ) {
                                                    Row(
                                                        verticalAlignment = Alignment.CenterVertically,
                                                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                                                    ) {
                                                        Text(
                                                            text = cat,
                                                            fontSize = 11.sp,
                                                            fontWeight = if (sel) FontWeight.ExtraBold else FontWeight.SemiBold,
                                                            color = if (sel) activeInk else textPrimary
                                                        )
                                                        Text(
                                                            text = count.toString(),
                                                            fontSize = 9.5.sp,
                                                            fontWeight = FontWeight.Bold,
                                                            color = if (sel) activeInk.copy(alpha = 0.78f) else textMuted
                                                        )
                                                    }
                                                }
                                            }
                                        }
                                        HorizontalDivider(color = ScoldColors.Border.copy(alpha = 0.45f), thickness = 0.6.dp)
                                    }

                                    // Grouped / Filtered Source Cards with Quality & Size icon labels
                                    val showGroupedHeaders = selectedCategory == "All" &&
                                        sourceSortField == "Default" &&
                                        filteredWithIndex.map { it.value.qualityLabel }.distinct().size > 1

                                    if (filteredWithIndex.isEmpty()) {
                                        val emptyMessage = when {
                                            isSourcesLoading -> "Fetching sources from providers…"
                                            request.sourceLoadState == com.scold.app.data.model.SourceLoadState.ERROR ->
                                                request.streamLoadError ?: "Failed to load sources."
                                            dedupedWithIndex.isEmpty() ->
                                                request.streamLoadError ?: "No playable sources found for this episode."
                                            else -> "No sources match \"$selectedCategory\"."
                                        }
                                        SidebarEmptyState(emptyMessage)
                                    } else {
                                        LazyColumn(
                                            state = sourcesListState,
                                            contentPadding = PaddingValues(horizontal = 10.dp, vertical = 9.dp),
                                            verticalArrangement = Arrangement.spacedBy(8.dp),
                                            modifier = Modifier.fillMaxSize()
                                        ) {
                                            if (showGroupedHeaders) {
                                                val grouped = filteredWithIndex
                                                    .groupBy { it.value.qualityLabel }
                                                    .entries
                                                    .sortedByDescending { qualityTierOrder(it.key) }
                                                grouped.forEach { (tier, list) ->
                                                    item(key = "hdr_$tier") {
                                                        Row(
                                                            modifier = Modifier
                                                                .fillMaxWidth()
                                                                .padding(start = 6.dp, end = 6.dp, top = 4.dp, bottom = 1.dp),
                                                            verticalAlignment = Alignment.CenterVertically,
                                                            horizontalArrangement = Arrangement.SpaceBetween
                                                        ) {
                                                            Row(
                                                                verticalAlignment = Alignment.CenterVertically,
                                                                horizontalArrangement = Arrangement.spacedBy(5.dp)
                                                            ) {
                                                                Icon(
                                                                    qualityIcon(tier),
                                                                    contentDescription = null,
                                                                    tint = if (tier == "4K") ScoldColors.Gold else accentBright,
                                                                    modifier = Modifier.size(14.dp)
                                                                )
                                                                Text(
                                                                    text = qualityTierTitle(tier).uppercase(),
                                                                    fontSize = 10.sp,
                                                                    fontWeight = FontWeight.ExtraBold,
                                                                    letterSpacing = 0.8.sp,
                                                                    color = textSecondary
                                                                )
                                                            }
                                                            Text(
                                                                text = "${list.size}",
                                                                fontSize = 10.sp,
                                                                fontWeight = FontWeight.Bold,
                                                                color = textMuted
                                                            )
                                                        }
                                                    }
                                                    items(list, key = { "${tier}_${it.value.url}" }) { indexed ->
                                                        val stream = indexed.value
                                                        val resolvedSize = stream.sizeLabel?.takeIf { it.isNotBlank() }
                                                            ?: probedSizes[stream.url]
                                                            ?: when {
                                                                stream.isM3u8 -> "HLS"
                                                                stream.isDash -> "DASH"
                                                                probingSizes -> "…"
                                                                else -> "Direct"
                                                            }
                                                        ModernSourceCard(
                                                            stream = stream,
                                                            resolvedSize = resolvedSize,
                                                            selected = hasSelectionActive && (manualSourceLocked || !isSourcesLoading) && indexed.index == resolvedSelectedIndex,
                                                            showRawName = showStreamRawNames,
                                                            onClick = { onSelectSource(indexed.index, stream) }
                                                        )
                                                    }
                                                }
                                            } else {
                                                items(filteredWithIndex, key = { it.value.url }) { indexed ->
                                                    val stream = indexed.value
                                                    val resolvedSize = stream.sizeLabel?.takeIf { it.isNotBlank() }
                                                        ?: probedSizes[stream.url]
                                                        ?: when {
                                                            stream.isM3u8 -> "HLS"
                                                            stream.isDash -> "DASH"
                                                            probingSizes -> "…"
                                                            else -> "Direct"
                                                        }
                                                    ModernSourceCard(
                                                        stream = stream,
                                                        resolvedSize = resolvedSize,
                                                        selected = hasSelectionActive && (manualSourceLocked || !isSourcesLoading) && indexed.index == resolvedSelectedIndex,
                                                        showRawName = showStreamRawNames,
                                                        onClick = { onSelectSource(indexed.index, stream) }
                                                    )
                                                }
                                            }
                                        }
                                    }
                                }
                            }

                            PlayerMenuTab.Episodes -> {
                                if (request.allEpisodes.isEmpty()) {
                                    SidebarEmptyState("No additional episodes for this title.")
                                } else {
                                    LazyColumn(
                                        contentPadding = PaddingValues(10.dp),
                                        verticalArrangement = Arrangement.spacedBy(7.dp),
                                        modifier = Modifier.fillMaxSize()
                                    ) {
                                        itemsIndexed(request.allEpisodes) { _, ep ->
                                            val selected = ep.season == request.season &&
                                                ep.episode == request.episode &&
                                                ep.data == request.episodeData
                                            SidebarOptionCard(
                                                title = "S${ep.season} E${ep.episode} · ${ep.name}",
                                                subtitle = ep.description?.take(72) ?: "Tap to play episode",
                                                badgeText = "E${ep.episode}",
                                                selected = selected,
                                                onClick = { onSelectEpisode(ep) }
                                            )
                                        }
                                    }
                                }
                            }

                            PlayerMenuTab.Subtitles -> {
                                val anySelected = selectedSubtitleUrl != null || textTracks.any { it.selected }
                                LazyColumn(
                                    contentPadding = PaddingValues(10.dp),
                                    verticalArrangement = Arrangement.spacedBy(7.dp),
                                    modifier = Modifier.fillMaxSize()
                                ) {
                                    item(key = "sub_off") {
                                        SidebarOptionCard(
                                            title = "Off",
                                            subtitle = "Disable subtitles",
                                            selected = !anySelected,
                                            onClick = {
                                                onSelectTextTrack(null)
                                                onSelectSubtitle(null)
                                            }
                                        )
                                    }
                                    if (textTracks.isNotEmpty()) {
                                        item(key = "emb_hdr") {
                                            Text(
                                                "EMBEDDED TRACKS",
                                                color = accentBright,
                                                fontSize = 10.sp,
                                                fontWeight = FontWeight.ExtraBold,
                                                letterSpacing = 0.8.sp,
                                                modifier = Modifier.padding(horizontal = 4.dp, vertical = 2.dp)
                                            )
                                        }
                                        itemsIndexed(textTracks, key = { idx, t -> "emb_${idx}_${t.id}" }) { _, track ->
                                            SidebarOptionCard(
                                                title = track.label,
                                                subtitle = track.subtitle,
                                                badgeText = "CC",
                                                selected = track.selected,
                                                onClick = { onSelectTextTrack(track) }
                                            )
                                        }
                                    }
                                    if (request.preloadedSubtitles.isNotEmpty()) {
                                        item(key = "ext_hdr") {
                                            Text(
                                                "EXTERNAL SUBTITLES",
                                                color = accentBright,
                                                fontSize = 10.sp,
                                                fontWeight = FontWeight.ExtraBold,
                                                letterSpacing = 0.8.sp,
                                                modifier = Modifier.padding(horizontal = 4.dp, vertical = 2.dp)
                                            )
                                        }
                                        itemsIndexed(request.preloadedSubtitles, key = { idx, sub -> "ext_${idx}_${sub.url}" }) { _, sub ->
                                            SidebarOptionCard(
                                                title = sub.lang,
                                                subtitle = sub.url.substringAfterLast("/").substringBefore("?").take(42),
                                                badgeText = "EXT",
                                                selected = selectedSubtitleUrl == sub.url,
                                                onClick = { onSelectSubtitle(sub.url) }
                                            )
                                        }
                                    }
                                }
                            }

                            PlayerMenuTab.Audio -> {
                                if (audioTracks.isEmpty()) {
                                    SidebarEmptyState("Default audio track is active for this stream.")
                                } else {
                                    LazyColumn(
                                        contentPadding = PaddingValues(10.dp),
                                        verticalArrangement = Arrangement.spacedBy(7.dp),
                                        modifier = Modifier.fillMaxSize()
                                    ) {
                                        itemsIndexed(audioTracks) { _, track ->
                                            SidebarOptionCard(
                                                title = track.label,
                                                subtitle = track.subtitle,
                                                selected = track.selected,
                                                onClick = { onSelectAudioTrack(track) }
                                            )
                                        }
                                    }
                                }
                            }

                            PlayerMenuTab.More -> {
                                LazyColumn(
                                    contentPadding = PaddingValues(14.dp),
                                    verticalArrangement = Arrangement.spacedBy(14.dp),
                                    modifier = Modifier.fillMaxSize()
                                ) {
                                    item(key = "speed_group") {
                                        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                            Row(
                                                verticalAlignment = Alignment.CenterVertically,
                                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                                            ) {
                                                Icon(Icons.Rounded.Speed, contentDescription = null, tint = accentBright, modifier = Modifier.size(16.dp))
                                                Text("Playback Speed", color = textPrimary, fontWeight = FontWeight.Bold, fontSize = 13.sp)
                                            }
                                            Row(
                                                modifier = Modifier.fillMaxWidth(),
                                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                                            ) {
                                                listOf(0.5f, 0.75f, 1.0f, 1.25f, 1.5f, 2.0f).forEach { sp ->
                                                    val sel = sp == playbackSpeed
                                                    val chipBg = if (sel) {
                                                        if (gradOn) Brush.linearGradient(listOf(accent, accentEnd))
                                                        else Brush.verticalGradient(listOf(accent, accent))
                                                    } else {
                                                        Brush.verticalGradient(
                                                            listOf(
                                                                if (isLight) Color.Black.copy(alpha = 0.06f) else Color.White.copy(alpha = 0.08f),
                                                                if (isLight) Color.Black.copy(alpha = 0.06f) else Color.White.copy(alpha = 0.08f)
                                                            )
                                                        )
                                                    }
                                                    Box(
                                                        modifier = Modifier
                                                            .weight(1f)
                                                            .clip(CircleShape)
                                                            .background(chipBg, CircleShape)
                                                            .border(0.7.dp, if (sel) Color.White.copy(alpha = 0.30f) else ScoldColors.Border, CircleShape)
                                                            .liquidClickable(pressedScale = 0.92f, haptic = true) { onChangeSpeed(sp) }
                                                            .padding(vertical = 8.dp),
                                                        contentAlignment = Alignment.Center
                                                    ) {
                                                        Text(
                                                            text = "${sp}x",
                                                            fontSize = 11.sp,
                                                            fontWeight = FontWeight.Bold,
                                                            color = if (sel) activeInk else textPrimary,
                                                            maxLines = 1,
                                                            softWrap = false
                                                        )
                                                    }
                                                }
                                            }
                                        }
                                    }

                                    item(key = "aspect_group") {
                                        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                            Row(
                                                verticalAlignment = Alignment.CenterVertically,
                                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                                            ) {
                                                Icon(Icons.Rounded.AspectRatio, contentDescription = null, tint = accentBright, modifier = Modifier.size(16.dp))
                                                Text("Aspect Ratio", color = textPrimary, fontWeight = FontWeight.Bold, fontSize = 13.sp)
                                            }
                                            Row(
                                                modifier = Modifier.fillMaxWidth(),
                                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                                            ) {
                                                listOf(
                                                    "Fit" to AspectRatioFrameLayout.RESIZE_MODE_FIT,
                                                    "Zoom" to AspectRatioFrameLayout.RESIZE_MODE_ZOOM,
                                                    "Fill" to AspectRatioFrameLayout.RESIZE_MODE_FILL
                                                ).forEach { (label, mode) ->
                                                    val sel = resizeMode == mode
                                                    val chipBg = if (sel) {
                                                        if (gradOn) Brush.linearGradient(listOf(accent, accentEnd))
                                                        else Brush.verticalGradient(listOf(accent, accent))
                                                    } else {
                                                        Brush.verticalGradient(
                                                            listOf(
                                                                if (isLight) Color.Black.copy(alpha = 0.06f) else Color.White.copy(alpha = 0.08f),
                                                                if (isLight) Color.Black.copy(alpha = 0.06f) else Color.White.copy(alpha = 0.08f)
                                                            )
                                                        )
                                                    }
                                                    Box(
                                                        modifier = Modifier
                                                            .weight(1f)
                                                            .clip(CircleShape)
                                                            .background(chipBg, CircleShape)
                                                            .border(0.7.dp, if (sel) Color.White.copy(alpha = 0.30f) else ScoldColors.Border, CircleShape)
                                                            .liquidClickable(pressedScale = 0.92f, haptic = true) { onChangeResizeMode(mode) }
                                                            .padding(vertical = 9.dp),
                                                        contentAlignment = Alignment.Center
                                                    ) {
                                                        Text(
                                                            text = label,
                                                            fontSize = 12.sp,
                                                            fontWeight = FontWeight.Bold,
                                                            color = if (sel) activeInk else textPrimary
                                                        )
                                                    }
                                                }
                                            }
                                        }
                                    }

                                    item(key = "more_actions") {
                                        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                            HorizontalDivider(color = ScoldColors.Border.copy(alpha = 0.55f), thickness = 0.7.dp)
                                            Spacer(Modifier.height(2.dp))
                                            Row(
                                                modifier = Modifier.fillMaxWidth(),
                                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                                            ) {
                                                activeStream?.let { s ->
                                                    SidebarActionTile(
                                                        icon = Icons.AutoMirrored.Rounded.OpenInNew,
                                                        label = "External Player",
                                                        onClick = { onOpenExternal(s) },
                                                        modifier = Modifier.weight(1f)
                                                    )
                                                }
                                                SidebarActionTile(
                                                    icon = Icons.Rounded.Refresh,
                                                    label = "Retry Stream",
                                                    onClick = onRetryStream,
                                                    modifier = Modifier.weight(1f)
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

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun ModernSourceCard(
    stream: StreamSource,
    resolvedSize: String,
    selected: Boolean,
    showRawName: Boolean = false,
    onClick: () -> Unit
) {
    val isLight = ScoldColors.isLightMode
    val gradOn = ScoldColors.gradientsEnabled
    val accent = ScoldColors.Crimson
    val accentBright = ScoldColors.CrimsonBright
    val textPrimary = ScoldColors.TextPrimary
    val textSecondary = ScoldColors.TextSecondary
    val textMuted = ScoldColors.TextMuted
    val is4K = stream.quality >= 2160
    val isFhd = stream.quality in 1080..2159

    val qTint = when {
        is4K -> ScoldColors.Gold
        isFhd -> accentBright
        else -> textSecondary
    }
    val cardFill = when {
        selected -> if (gradOn) {
            Brush.linearGradient(
                listOf(
                    accent.copy(alpha = if (isLight) 0.16f else 0.24f),
                    ScoldColors.AccentEnd.copy(alpha = if (isLight) 0.08f else 0.12f)
                )
            )
        } else {
            val c = accent.copy(alpha = if (isLight) 0.14f else 0.20f)
            Brush.verticalGradient(listOf(c, c))
        }
        else -> {
            val c = if (isLight) Color.Black.copy(alpha = 0.035f) else Color.White.copy(alpha = 0.045f)
            Brush.verticalGradient(listOf(c, c))
        }
    }
    val cardBorder = if (selected) {
        if (gradOn) Brush.linearGradient(listOf(accentBright.copy(alpha = 0.85f), ScoldColors.AccentEnd.copy(alpha = 0.55f)))
        else Brush.verticalGradient(listOf(accent, accent))
    } else {
        Brush.verticalGradient(listOf(ScoldColors.Border.copy(alpha = 0.72f), ScoldColors.Border.copy(alpha = 0.72f)))
    }
    val techTags = remember(stream.name, stream.source) { extractTechTags(stream) }
    val formatLabel = when {
        stream.isM3u8 -> "HLS"
        stream.isDash -> "DASH"
        else -> "Direct"
    }

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(18.dp))
            .background(cardFill, RoundedCornerShape(18.dp))
            .border(if (selected) 1.1.dp else 0.7.dp, cardBorder, RoundedCornerShape(18.dp))
            .let { m -> if (selected) m.adaptiveGlassSheen(cornerRadius = 18.dp, topAlpha = 0.16f, isLight = isLight) else m }
            .liquidClickable(pressedScale = 0.985f, haptic = true, onClick = onClick)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 12.dp, vertical = 11.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(11.dp)
        ) {
            // Glowing selection indicator
            SidebarRadioBadge(selected = selected)

            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Text(
                    text = if (showRawName) stream.name.ifBlank { stream.source } else cleanServerTitle(stream),
                    color = textPrimary,
                    style = com.scold.app.ui.theme.ScoldType.TileLabel.copy(
                        fontSize = 13.sp,
                        fontWeight = if (selected) FontWeight.Bold else FontWeight.SemiBold
                    ),
                    maxLines = if (showRawName) 2 else 1,
                    overflow = TextOverflow.Ellipsis
                )

                // Dedicated Quality + Size + Format icon labels
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    verticalArrangement = Arrangement.spacedBy(5.dp)
                ) {
                    // QUALITY Icon + Label
                    MetaIconChip(
                        icon = qualityIcon(stream.qualityLabel),
                        label = stream.qualityLabel,
                        tint = qTint,
                        bgColor = qTint.copy(alpha = if (is4K || isFhd) 0.16f else 0.10f),
                        borderColor = qTint.copy(alpha = if (is4K || isFhd) 0.42f else 0.22f)
                    )

                    // SIZE Icon + Label
                    MetaIconChip(
                        icon = Icons.Rounded.Storage,
                        label = resolvedSize,
                        tint = if (resolvedSize.contains("GB") || resolvedSize.contains("MB")) textPrimary else textSecondary,
                        bgColor = if (isLight) Color.Black.copy(alpha = 0.06f) else Color.White.copy(alpha = 0.08f),
                        borderColor = ScoldColors.Border
                    )

                    // FORMAT Icon + Label
                    MetaIconChip(
                        icon = if (stream.isM3u8 || stream.isDash) Icons.Rounded.LiveTv else Icons.Rounded.Bolt,
                        label = formatLabel,
                        tint = textSecondary,
                        bgColor = if (isLight) Color.Black.copy(alpha = 0.05f) else Color.White.copy(alpha = 0.06f),
                        borderColor = ScoldColors.Border.copy(alpha = 0.7f)
                    )
                }

                // Subtle host & codec micro line
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(5.dp)
                ) {
                    Text(
                        text = cleanSubHost(stream),
                        fontSize = 10.5.sp,
                        fontWeight = FontWeight.Medium,
                        color = textMuted,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.weight(1f, fill = false)
                    )
                    techTags.forEach { tag ->
                        Text(
                            text = "· $tag",
                            fontSize = 10.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = textSecondary.copy(alpha = 0.85f),
                            maxLines = 1
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun MetaIconChip(
    icon: ImageVector,
    label: String,
    tint: Color,
    bgColor: Color,
    borderColor: Color
) {
    Row(
        modifier = Modifier
            .clip(RoundedCornerShape(8.dp))
            .background(bgColor, RoundedCornerShape(8.dp))
            .border(0.65.dp, borderColor, RoundedCornerShape(8.dp))
            .padding(horizontal = 7.dp, vertical = 3.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(3.5.dp)
    ) {
        Icon(
            imageVector = icon,
            contentDescription = null,
            tint = tint,
            modifier = Modifier.size(12.dp)
        )
        Text(
            text = label,
            fontSize = 10.sp,
            fontWeight = FontWeight.ExtraBold,
            color = tint,
            maxLines = 1
        )
    }
}

@Composable
private fun SidebarOptionCard(
    title: String,
    subtitle: String,
    selected: Boolean,
    leadingIcon: ImageVector? = null,
    badgeText: String? = null,
    onClick: () -> Unit
) {
    val isLight = ScoldColors.isLightMode
    val gradOn = ScoldColors.gradientsEnabled
    val accent = ScoldColors.Crimson
    val accentBright = ScoldColors.CrimsonBright

    val cardFill = if (selected) {
        if (gradOn) {
            Brush.linearGradient(
                listOf(
                    accent.copy(alpha = if (isLight) 0.16f else 0.24f),
                    ScoldColors.AccentEnd.copy(alpha = if (isLight) 0.08f else 0.12f)
                )
            )
        } else {
            val c = accent.copy(alpha = if (isLight) 0.14f else 0.20f)
            Brush.verticalGradient(listOf(c, c))
        }
    } else {
        val c = if (isLight) Color.Black.copy(alpha = 0.035f) else Color.White.copy(alpha = 0.045f)
        Brush.verticalGradient(listOf(c, c))
    }
    val cardBorder = if (selected) {
        Brush.linearGradient(listOf(accentBright.copy(alpha = 0.85f), ScoldColors.AccentEnd.copy(alpha = 0.50f)))
    } else {
        Brush.verticalGradient(listOf(ScoldColors.Border.copy(alpha = 0.65f), ScoldColors.Border.copy(alpha = 0.65f)))
    }

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(16.dp))
            .background(cardFill, RoundedCornerShape(16.dp))
            .border(if (selected) 1.dp else 0.7.dp, cardBorder, RoundedCornerShape(16.dp))
            .let { m -> if (selected) m.adaptiveGlassSheen(cornerRadius = 16.dp, topAlpha = 0.15f, isLight = isLight) else m }
            .liquidClickable(pressedScale = 0.985f, haptic = true, onClick = onClick)
            .padding(horizontal = 13.dp, vertical = 12.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        SidebarRadioBadge(selected = selected)

        leadingIcon?.let {
            Icon(
                imageVector = it,
                contentDescription = null,
                tint = if (selected) accentBright else ScoldColors.TextSecondary,
                modifier = Modifier.size(18.dp)
            )
        }

        Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
            Text(
                text = title,
                color = ScoldColors.TextPrimary,
                fontSize = 13.5.sp,
                fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            Text(
                text = subtitle,
                color = ScoldColors.TextSecondary,
                fontSize = 11.sp,
                lineHeight = 14.sp,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis
            )
        }

        badgeText?.let { b ->
            Surface(
                shape = RoundedCornerShape(7.dp),
                color = if (selected) accent.copy(alpha = 0.24f) else if (isLight) Color.Black.copy(alpha = 0.06f) else Color.White.copy(alpha = 0.09f),
                border = BorderStroke(0.6.dp, if (selected) accentBright.copy(alpha = 0.55f) else ScoldColors.Border)
            ) {
                Text(
                    text = b,
                    fontSize = 9.5.sp,
                    fontWeight = FontWeight.ExtraBold,
                    color = if (selected) accentBright else ScoldColors.TextPrimary,
                    modifier = Modifier.padding(horizontal = 7.dp, vertical = 3.dp)
                )
            }
        }
    }
}

@Composable
private fun SidebarRadioBadge(selected: Boolean) {
    val accent = ScoldColors.Crimson
    val ink = contrastInk(accent)
    if (selected) {
        Box(
            modifier = Modifier
                .size(22.dp)
                .clip(CircleShape)
                .background(
                    if (ScoldColors.gradientsEnabled) ScoldColors.AccentBrush
                    else Brush.verticalGradient(listOf(accent, accent))
                )
                .border(0.8.dp, Color.White.copy(alpha = 0.42f), CircleShape),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = Icons.Rounded.Check,
                contentDescription = null,
                tint = ink,
                modifier = Modifier.size(13.5.dp)
            )
        }
    } else {
        Box(
            modifier = Modifier
                .size(22.dp)
                .clip(CircleShape)
                .border(1.4.dp, ScoldColors.TextMuted.copy(alpha = 0.55f), CircleShape)
        )
    }
}

@Composable
private fun SidebarActionTile(
    icon: ImageVector,
    label: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val isLight = ScoldColors.isLightMode
    Row(
        modifier = modifier
            .clip(RoundedCornerShape(14.dp))
            .background(
                if (isLight) Color.Black.copy(alpha = 0.06f) else Color.White.copy(alpha = 0.08f),
                RoundedCornerShape(14.dp)
            )
            .border(0.7.dp, ScoldColors.Border, RoundedCornerShape(14.dp))
            .liquidClickable(pressedScale = 0.95f, haptic = true, onClick = onClick)
            .padding(vertical = 11.dp, horizontal = 10.dp),
        horizontalArrangement = Arrangement.Center,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(icon, contentDescription = null, tint = ScoldColors.CrimsonBright, modifier = Modifier.size(15.dp))
        Spacer(Modifier.width(6.dp))
        Text(
            text = label,
            color = ScoldColors.TextPrimary,
            fontSize = 11.5.sp,
            fontWeight = FontWeight.SemiBold,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
    }
}

@Composable
private fun SidebarEmptyState(message: String) {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .padding(28.dp),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = message,
            color = ScoldColors.TextSecondary,
            fontSize = 12.5.sp,
            textAlign = TextAlign.Center
        )
    }
}
