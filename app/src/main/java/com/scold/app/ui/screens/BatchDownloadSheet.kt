package com.scold.app.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.awaitEachGesture
import androidx.compose.foundation.gestures.awaitFirstDown
import androidx.compose.foundation.horizontalScroll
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
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Download
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.Remove
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.input.pointer.PointerEventPass
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.scold.app.data.model.DownloadItem
import com.scold.app.data.model.DownloadStatus
import com.scold.app.data.model.EpisodeItem
import com.scold.app.data.model.MediaDetails
import com.scold.app.data.model.StreamSource
import com.scold.app.ui.components.GlassCircleButton
import com.scold.app.ui.components.LiquidGlassPanel
import com.scold.app.ui.components.LiquidMotion
import com.scold.app.ui.components.ScoldImage
import com.scold.app.ui.components.liquidClickable
import com.scold.app.ui.components.rememberReducedMotion
import com.scold.app.ui.theme.ScoldColors
import kotlinx.coroutines.launch

/**
 * Extract a clean host/source label for grouping in the Batch Episode Download picker.
 */
private fun cleanBatchSourceLabel(stream: StreamSource): String {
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
        cleaned.length in 2..20 -> cleaned
        else -> cleaned.split(" ").firstOrNull().orEmpty().ifBlank { "Server" }
    }
}

/**
 * Slide-up Batch Episode Download Sheet triggered ONLY from the marked Download icon in DetailsScreen.
 * Allows picking a SINGLE quality and SINGLE source applied uniformly across all selected episodes,
 * plus choosing how many episodes / which exact episodes to download.
 */
@OptIn(ExperimentalLayoutApi::class)
@Composable
fun BatchEpisodeDownloadSheet(
    details: MediaDetails,
    existingDownloads: List<DownloadItem>,
    onScanEpisodeStreams: suspend (MediaDetails, EpisodeItem) -> Result<List<StreamSource>>,
    onConfirmBatchDownload: (List<EpisodeItem>, String, String) -> Unit,
    onDismiss: () -> Unit
) {
    BackHandler(onBack = onDismiss)
    val scope = rememberCoroutineScope()

    val seasons = remember(details.episodes) {
        details.episodes.map { it.season }.distinct().sorted()
    }
    var selectedSeason by remember(seasons) { mutableIntStateOf(seasons.firstOrNull() ?: 1) }
    val seasonEpisodes = remember(details.episodes, selectedSeason) {
        if (seasons.size > 1) details.episodes.filter { it.season == selectedSeason }
        else details.episodes
    }

    val selectedEpisodeKeys = remember { mutableStateListOf<String>() }
    val alreadyDownloadedKeys = remember(existingDownloads, details.url) {
        existingDownloads.filter {
            it.mediaId == "${details.providerName}::${details.url}" && it.status == DownloadStatus.COMPLETED
        }.map { "${it.season ?: 0}_${it.episode ?: 0}" }.toSet()
    }

    // Default to selecting all un-downloaded episodes in the initial season (up to 10 initially)
    LaunchedEffect(seasonEpisodes) {
        if (selectedEpisodeKeys.isEmpty() && seasonEpisodes.isNotEmpty()) {
            val initial = seasonEpisodes.filterNot { "${it.season}_${it.episode}" in alreadyDownloadedKeys }
                .ifEmpty { seasonEpisodes }
                .take(10)
            selectedEpisodeKeys.addAll(initial.map { it.data })
        }
    }

    val initialSettings = remember { com.scold.app.ScoldApp.instance.store.loadSettings() }
    var selectedQuality by remember { mutableStateOf(initialSettings.lastDownloadQuality.ifBlank { "Auto" }) }
    var selectedSource by remember { mutableStateOf(initialSettings.lastDownloadSource.ifBlank { "Auto" }) }
    var isScanning by remember { mutableStateOf(false) }
    var discoveredStreams by remember { mutableStateOf<List<StreamSource>>(emptyList()) }
    var discoveredQualities by remember { mutableStateOf<List<String>>(emptyList()) }
    var discoveredSources by remember { mutableStateOf<List<String>>(emptyList()) }
    var probedSizes by remember { mutableStateOf<Map<String, Long>>(emptyMap()) }
    var scanNote by remember { mutableStateOf<String?>(null) }

    val runScan: () -> Unit = {
        val sampleEp = seasonEpisodes.firstOrNull { it.data in selectedEpisodeKeys }
            ?: seasonEpisodes.firstOrNull()
        if (sampleEp != null) {
            scope.launch {
                isScanning = true
                scanNote = null
                val res = onScanEpisodeStreams(details, sampleEp)
                isScanning = false
                res.onSuccess { rawStreams ->
                    val streams = com.scold.app.data.provider.StreamUrlHelper.dedupeStreams(rawStreams)
                    discoveredStreams = streams
                    val qs = streams.map { it.qualityLabel }
                        .filter { it.isNotBlank() && !it.equals("Auto", true) }
                        .distinct()
                    val srcs = streams.map { cleanBatchSourceLabel(it) }
                        .filter { it.isNotBlank() }
                        .distinct()
                    discoveredQualities = qs
                    discoveredSources = srcs
                    // Keep previously selected quality/source if available in this source; otherwise fall back to Auto
                    if (selectedQuality != "Auto" && qs.none { it.equals(selectedQuality, true) }) {
                        selectedQuality = "Auto"
                    }
                    if (selectedSource != "Auto" && srcs.none { it.equals(selectedSource, true) }) {
                        selectedSource = "Auto"
                    }
                    scanNote = if (streams.isNotEmpty()) {
                        "Detected ${streams.size} stream${if (streams.size == 1) "" else "s"} from S${sampleEp.season} E${sampleEp.episode}"
                    } else "No streams found on S${sampleEp.season} E${sampleEp.episode} — will try best available per episode"
                    // Probe real HTTP Content-Length sizes for accurate total size estimate
                    val toProbe = streams.filter {
                        it.sizeBytes <= 0L && !it.isM3u8 && !it.isDash && it.url.startsWith("http", true)
                    }.take(12)
                    if (toProbe.isNotEmpty()) {
                        val sizeMap = probedSizes.toMutableMap()
                        val app = com.scold.app.ScoldApp.instance
                        toProbe.forEach { s ->
                            val probed = runCatching {
                                app.mediaRepository.probeStreamSize(s, app.httpClient)
                            }.getOrNull()
                            if (probed != null && probed.second > 0L) {
                                sizeMap[s.url] = probed.second
                            }
                        }
                        probedSizes = sizeMap
                    }
                }.onFailure {
                    scanNote = "Scan failed — retry to inspect available qualities & sizes"
                }
            }
        }
    }

    LaunchedEffect(Unit) {
        runScan()
    }

    val qualityOptions = remember(discoveredQualities) {
        (listOf("Auto") + discoveredQualities).distinct()
    }
    val sourceOptions = remember(discoveredSources) {
        (listOf("Auto") + discoveredSources).distinct()
    }

    val selectedCount = details.episodes.count { it.data in selectedEpisodeKeys }
    val matchingSampleSizeBytes = remember(discoveredStreams, probedSizes, selectedQuality, selectedSource) {
        val candidates = discoveredStreams.filter { s ->
            val qOk = selectedQuality == "Auto" || s.qualityLabel.equals(selectedQuality, true)
            val sOk = selectedSource == "Auto" || cleanBatchSourceLabel(s).equals(selectedSource, true)
            qOk && sOk
        }.ifEmpty { discoveredStreams }
        candidates.map { s ->
            when {
                s.sizeBytes > 0L -> s.sizeBytes
                probedSizes.containsKey(s.url) -> probedSizes[s.url] ?: 0L
                else -> 0L
            }
        }.filter { it > 0L }.average().takeIf { !it.isNaN() && it > 0.0 }?.toLong() ?: 0L
    }
    val estimatedTotalLabel = remember(matchingSampleSizeBytes, selectedCount) {
        if (matchingSampleSizeBytes <= 0L || selectedCount <= 0) null
        else {
            val total = matchingSampleSizeBytes * selectedCount
            val gb = total.toDouble() / (1024.0 * 1024.0 * 1024.0)
            if (gb >= 1.0) String.format(java.util.Locale.US, "~%.2f GB", gb)
            else String.format(java.util.Locale.US, "~%.0f MB", total.toDouble() / (1024.0 * 1024.0))
        }
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.Black.copy(alpha = 0.62f))
            .clickable(
                interactionSource = remember { MutableInteractionSource() },
                indication = null,
                onClick = onDismiss
            ),
        contentAlignment = Alignment.BottomCenter
    ) {
        LiquidGlassPanel(
            elevated = true,
            shape = RoundedCornerShape(topStart = 28.dp, topEnd = 28.dp),
            cornerRadiusForSheen = 28.dp,
            modifier = Modifier
                .fillMaxWidth()
                .fillMaxHeight(0.86f)
                .clickable(
                    interactionSource = remember { MutableInteractionSource() },
                    indication = null
                ) {}
        ) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .navigationBarsPadding()
            ) {
                // Drag handle
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = 10.dp, bottom = 6.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Box(
                        modifier = Modifier
                            .width(42.dp)
                            .height(4.dp)
                            .clip(CircleShape)
                            .background(Color.White.copy(alpha = 0.28f))
                    )
                }

                // Sheet Header
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 18.dp, vertical = 6.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "Batch Episode Download",
                            style = MaterialTheme.typography.titleLarge.copy(
                                fontWeight = FontWeight.Black,
                                color = ScoldColors.TextPrimary
                            )
                        )
                        Text(
                            text = "${details.title} · ${details.episodes.size} total episode${if (details.episodes.size == 1) "" else "s"}",
                            fontSize = 12.sp,
                            color = ScoldColors.TextSecondary,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        GlassCircleButton(
                            icon = Icons.Rounded.Refresh,
                            contentDescription = "Rescan sources",
                            onClick = { if (!isScanning) runScan() },
                            size = 36.dp,
                            iconSize = 18.dp,
                            containerColor = ScoldColors.GlassFillElevated
                        )
                        GlassCircleButton(
                            icon = Icons.Rounded.Close,
                            contentDescription = "Close",
                            onClick = onDismiss,
                            size = 36.dp,
                            iconSize = 18.dp,
                            containerColor = ScoldColors.GlassFillElevated
                        )
                    }
                }

                HorizontalDivider(color = ScoldColors.Border.copy(alpha = 0.65f))

                // Scrollable Body
                LazyColumn(
                    modifier = Modifier.weight(1f),
                    contentPadding = PaddingValues(horizontal = 18.dp, vertical = 14.dp),
                    verticalArrangement = Arrangement.spacedBy(14.dp)
                ) {
                    // 1. Quality Selector (applies to ALL selected episodes)
                    item(key = "batch_quality") {
                        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            Text(
                                "QUALITY FOR ALL EPISODES",
                                fontSize = 10.5.sp,
                                fontWeight = FontWeight.Bold,
                                color = ScoldColors.TextSecondary,
                                letterSpacing = 0.9.sp
                            )
                            FlowRow(
                                horizontalArrangement = Arrangement.spacedBy(7.dp),
                                verticalArrangement = Arrangement.spacedBy(7.dp)
                            ) {
                                qualityOptions.forEach { q ->
                                    val selected = q.equals(selectedQuality, ignoreCase = true)
                                    BatchChoiceChip(
                                        label = q,
                                        selected = selected,
                                        onClick = { selectedQuality = q }
                                    )
                                }
                            }
                        }
                    }

                    // 2. Source Selector (applies to ALL selected episodes)
                    item(key = "batch_source") {
                        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    "SOURCE FOR ALL EPISODES",
                                    fontSize = 10.5.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = ScoldColors.TextSecondary,
                                    letterSpacing = 0.9.sp
                                )
                                if (isScanning) {
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                                    ) {
                                        CircularProgressIndicator(
                                            color = ScoldColors.CrimsonBright,
                                            strokeWidth = 1.8.dp,
                                            modifier = Modifier.size(12.dp)
                                        )
                                        Text("Scanning…", fontSize = 10.5.sp, color = ScoldColors.CrimsonBright)
                                    }
                                }
                            }
                            FlowRow(
                                horizontalArrangement = Arrangement.spacedBy(7.dp),
                                verticalArrangement = Arrangement.spacedBy(7.dp)
                            ) {
                                sourceOptions.forEach { src ->
                                    val selected = src.equals(selectedSource, ignoreCase = true)
                                    BatchChoiceChip(
                                        label = src,
                                        selected = selected,
                                        onClick = { selectedSource = src }
                                    )
                                }
                            }
                            if (!scanNote.isNullOrBlank()) {
                                Text(scanNote!!, fontSize = 11.sp, color = ScoldColors.TextMuted)
                            }
                        }
                    }

                    // 3. Episode Count Stepper & Quick Range Selection
                    item(key = "batch_count") {
                        Surface(
                            shape = RoundedCornerShape(18.dp),
                            color = ScoldColors.GlassFill,
                            border = BorderStroke(0.8.dp, ScoldColors.Border)
                        ) {
                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(12.dp),
                                verticalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Column {
                                        Text(
                                            "How Many Episodes",
                                            color = ScoldColors.TextPrimary,
                                            fontSize = 13.5.sp,
                                            fontWeight = FontWeight.Bold
                                        )
                                        Text(
                                            "$selectedCount selected of ${details.episodes.size}",
                                            color = ScoldColors.TextSecondary,
                                            fontSize = 11.sp
                                        )
                                    }
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                                    ) {
                                        IconButton(
                                            onClick = {
                                                val target = (selectedCount - 1).coerceAtLeast(0)
                                                selectedEpisodeKeys.clear()
                                                selectedEpisodeKeys.addAll(seasonEpisodes.take(target).map { it.data })
                                            },
                                            modifier = Modifier
                                                .size(34.dp)
                                                .clip(CircleShape)
                                                .background(ScoldColors.SurfaceElevated)
                                        ) {
                                            Icon(Icons.Rounded.Remove, "Fewer", tint = ScoldColors.TextPrimary, modifier = Modifier.size(18.dp))
                                        }
                                        Text(
                                            text = "$selectedCount",
                                            color = ScoldColors.TextPrimary,
                                            fontSize = 15.sp,
                                            fontWeight = FontWeight.Black,
                                            modifier = Modifier.padding(horizontal = 6.dp)
                                        )
                                        IconButton(
                                            onClick = {
                                                val target = (selectedCount + 1).coerceAtMost(seasonEpisodes.size)
                                                selectedEpisodeKeys.clear()
                                                selectedEpisodeKeys.addAll(seasonEpisodes.take(target).map { it.data })
                                            },
                                            modifier = Modifier
                                                .size(34.dp)
                                                .clip(CircleShape)
                                                .background(ScoldColors.SurfaceElevated)
                                        ) {
                                            Icon(Icons.Rounded.Add, "More", tint = ScoldColors.TextPrimary, modifier = Modifier.size(18.dp))
                                        }
                                    }
                                }

                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .horizontalScroll(rememberScrollState()),
                                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                                ) {
                                    BatchChoiceChip("All", selectedCount == seasonEpisodes.size && seasonEpisodes.isNotEmpty()) {
                                        selectedEpisodeKeys.clear()
                                        selectedEpisodeKeys.addAll(seasonEpisodes.map { it.data })
                                    }
                                    listOf(3, 5, 10, 20).filter { it < seasonEpisodes.size }.forEach { n ->
                                        BatchChoiceChip("First $n", selectedCount == n) {
                                            selectedEpisodeKeys.clear()
                                            selectedEpisodeKeys.addAll(seasonEpisodes.take(n).map { it.data })
                                        }
                                    }
                                    BatchChoiceChip("Clear", selectedCount == 0) {
                                        selectedEpisodeKeys.clear()
                                    }
                                }
                            }
                        }
                    }

                    // Optional Season Selector (finger-draggable sliding capsule bar!)
                    if (seasons.size > 1) {
                        item(key = "batch_seasons") {
                            BatchSlidingSeasonTabs(
                                seasons = seasons,
                                selectedSeason = selectedSeason,
                                onSelectSeason = { selectedSeason = it }
                            )
                        }
                    }

                    // 4. Individual Episode Checkboxes
                    items(seasonEpisodes, key = { it.data }) { ep ->
                        val checked = ep.data in selectedEpisodeKeys
                        val downloaded = "${ep.season}_${ep.episode}" in alreadyDownloadedKeys
                        Surface(
                            shape = RoundedCornerShape(16.dp),
                            color = if (checked) ScoldColors.Crimson.copy(alpha = 0.14f) else ScoldColors.GlassFill,
                            border = BorderStroke(
                                if (checked) 1.dp else 0.7.dp,
                                if (checked) ScoldColors.CrimsonBright.copy(alpha = 0.65f) else ScoldColors.Border
                            ),
                            modifier = Modifier
                                .fillMaxWidth()
                                .liquidClickable(pressedScale = 0.98f, haptic = true) {
                                    if (checked) selectedEpisodeKeys.remove(ep.data)
                                    else selectedEpisodeKeys.add(ep.data)
                                }
                        ) {
                            Row(
                                modifier = Modifier.padding(10.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(24.dp)
                                        .clip(CircleShape)
                                        .background(if (checked) ScoldColors.Crimson else Color.White.copy(alpha = 0.10f))
                                        .border(1.dp, if (checked) Color.White.copy(alpha = 0.4f) else ScoldColors.Border, CircleShape),
                                    contentAlignment = Alignment.Center
                                ) {
                                    if (checked) {
                                        Icon(Icons.Rounded.Check, null, tint = contrastInk(ScoldColors.Crimson), modifier = Modifier.size(14.dp))
                                    }
                                }
                                ScoldImage(
                                    url = ep.posterUrl ?: details.backgroundUrl ?: details.posterUrl,
                                    headers = details.posterHeaders,
                                    contentDescription = ep.name,
                                    sizePx = 220,
                                    modifier = Modifier
                                        .width(72.dp)
                                        .height(44.dp)
                                        .clip(RoundedCornerShape(8.dp))
                                )
                                Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                                    Text(
                                        text = "S${ep.season} E${ep.episode} · ${ep.name}",
                                        color = ScoldColors.TextPrimary,
                                        fontSize = 12.5.sp,
                                        fontWeight = FontWeight.Bold,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                    if (downloaded) {
                                        Text("Already downloaded", fontSize = 10.sp, color = ScoldColors.Success, fontWeight = FontWeight.SemiBold)
                                    } else if (!ep.description.isNullOrBlank()) {
                                        Text(ep.description, fontSize = 10.sp, color = ScoldColors.TextMuted, maxLines = 1, overflow = TextOverflow.Ellipsis)
                                    }
                                }
                            }
                        }
                    }
                }

                // Bottom Sticky Confirm Button
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(
                            Brush.verticalGradient(
                                listOf(Color.Transparent, ScoldColors.Background.copy(alpha = 0.96f))
                            )
                        )
                        .padding(horizontal = 18.dp, vertical = 14.dp)
                ) {
                    Button(
                        onClick = {
                            val chosenEps = details.episodes.filter { it.data in selectedEpisodeKeys }
                            if (chosenEps.isNotEmpty()) {
                                val store = com.scold.app.ScoldApp.instance.store
                                val cur = store.loadSettings()
                                store.saveSettings(
                                    cur.copy(
                                        lastDownloadQuality = selectedQuality,
                                        lastDownloadSource = selectedSource
                                    )
                                )
                                onConfirmBatchDownload(chosenEps, selectedQuality, selectedSource)
                                onDismiss()
                            }
                        },
                        enabled = selectedCount > 0,
                        shape = CircleShape,
                        colors = ButtonDefaults.buttonColors(
                            containerColor = ScoldColors.TextPrimary,
                            contentColor = ScoldColors.Background,
                            disabledContainerColor = ScoldColors.SurfaceElevated,
                            disabledContentColor = ScoldColors.TextMuted
                        ),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(50.dp)
                    ) {
                        Icon(Icons.Rounded.Download, null, modifier = Modifier.size(19.dp))
                        Spacer(Modifier.width(8.dp))
                        Text(
                            text = if (selectedCount > 0) {
                                val sizePart = estimatedTotalLabel?.let { " · $it" }.orEmpty()
                                "Download $selectedCount Ep${if (selectedCount == 1) "" else "s"} ($selectedQuality · $selectedSource$sizePart)"
                            } else "Select at least 1 episode",
                            fontWeight = FontWeight.ExtraBold,
                            fontSize = 13.sp,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun BatchSlidingSeasonTabs(
    seasons: List<Int>,
    selectedSeason: Int,
    onSelectSeason: (Int) -> Unit
) {
    if (seasons.size > 4) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(7.dp)
        ) {
            seasons.forEach { sNum ->
                BatchChoiceChip(
                    label = "Season $sNum",
                    selected = selectedSeason == sNum,
                    onClick = { onSelectSeason(sNum) }
                )
            }
        }
        return
    }
    val reducedMotion = rememberReducedMotion()
    val haptics = LocalHapticFeedback.current
    val safeIndex = seasons.indexOf(selectedSeason).coerceIn(0, seasons.lastIndex)
    var isDragging by remember { mutableStateOf(false) }
    var dragFraction by remember { mutableFloatStateOf(safeIndex.toFloat()) }
    val currentSeasons by rememberUpdatedState(seasons)
    val currentOnSelect by rememberUpdatedState(onSelectSeason)

    val targetPos = if (isDragging) dragFraction else safeIndex.toFloat()
    val animatedPos by animateFloatAsState(
        targetValue = targetPos,
        animationSpec = if (isDragging || reducedMotion) {
            spring(dampingRatio = 0.95f, stiffness = 1400f)
        } else {
            LiquidMotion.SpringDockStretch
        },
        label = "batch_season_slide_pos"
    )
    val travel = kotlin.math.abs(animatedPos - targetPos).coerceIn(0f, 1f)
    val scaleX by animateFloatAsState(
        targetValue = if (!reducedMotion) 1f + maxOf(travel * 0.16f, if (isDragging) 0.10f else 0f) else 1f,
        animationSpec = spring(dampingRatio = 0.62f, stiffness = 420f),
        label = "batch_season_sx"
    )
    val scaleY by animateFloatAsState(
        targetValue = if (!reducedMotion) 1f - maxOf(travel * 0.06f, if (isDragging) 0.04f else 0f) else 1f,
        animationSpec = spring(dampingRatio = 0.62f, stiffness = 420f),
        label = "batch_season_sy"
    )
    val activeBg = if (ScoldColors.gradientsEnabled) ScoldColors.AccentBrush
    else Brush.verticalGradient(listOf(ScoldColors.Crimson, ScoldColors.Crimson))
    val activeText = contrastInk(ScoldColors.Crimson)

    LiquidGlassPanel(
        shape = CircleShape,
        cornerRadiusForSheen = 26.dp,
        elevated = false,
        modifier = Modifier.fillMaxWidth()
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
                        var lastSlot = safeIndex
                        val touchSlop = viewConfiguration.touchSlop
                        while (true) {
                            val event = awaitPointerEvent(PointerEventPass.Initial)
                            val change = event.changes.firstOrNull { it.id == down.id } ?: break
                            if (!change.pressed) {
                                if (draggingHoriz) {
                                    val target = kotlin.math.round(dragFraction).toInt().coerceIn(0, currentSeasons.lastIndex)
                                    isDragging = false
                                    currentOnSelect(currentSeasons[target])
                                    change.consume()
                                }
                                break
                            }
                            val dx = change.position.x - startX
                            val dy = change.position.y - startY
                            if (!draggingHoriz && kotlin.math.abs(dx) > touchSlop && kotlin.math.abs(dx) > kotlin.math.abs(dy) * 1.1f) {
                                draggingHoriz = true
                                isDragging = true
                                lastSlot = kotlin.math.round(dragFraction).toInt().coerceIn(0, currentSeasons.lastIndex)
                            }
                            if (draggingHoriz) {
                                change.consume()
                                val count = currentSeasons.size.coerceAtLeast(1)
                                val slotPx = (size.width / count.toFloat()).coerceAtLeast(1f)
                                val frac = ((change.position.x / slotPx) - 0.5f).coerceIn(0f, (count - 1).toFloat())
                                dragFraction = frac
                                val nearest = kotlin.math.round(frac).toInt().coerceIn(0, count - 1)
                                if (nearest != lastSlot) {
                                    lastSlot = nearest
                                    runCatching { haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove) }
                                    currentOnSelect(currentSeasons[nearest])
                                }
                            }
                        }
                    }
                }
        ) {
            val slotW = maxWidth / seasons.size
            Box(
                modifier = Modifier
                    .offset(x = slotW * animatedPos)
                    .width(slotW)
                    .height(34.dp)
                    .graphicsLayer {
                        this.scaleX = scaleX
                        this.scaleY = scaleY
                    }
                    .clip(CircleShape)
                    .background(activeBg, CircleShape)
                    .border(0.8.dp, Color.White.copy(alpha = 0.48f), CircleShape)
            )
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                seasons.forEachIndexed { idx, sNum ->
                    val visualSel = kotlin.math.round(animatedPos).toInt().coerceIn(0, seasons.lastIndex) == idx
                    val ink by animateColorAsState(
                        targetValue = if (visualSel) activeText else ScoldColors.TextSecondary,
                        animationSpec = tween(140),
                        label = "batch_season_ink_$idx"
                    )
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .height(34.dp)
                            .clip(CircleShape)
                            .clickable(
                                interactionSource = remember { MutableInteractionSource() },
                                indication = null
                            ) {
                                if (selectedSeason != sNum) {
                                    runCatching { haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove) }
                                }
                                onSelectSeason(sNum)
                            },
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = "Season $sNum",
                            fontSize = 11.5.sp,
                            fontWeight = if (visualSel) FontWeight.ExtraBold else FontWeight.SemiBold,
                            color = ink,
                            textAlign = TextAlign.Center,
                            maxLines = 1
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun BatchChoiceChip(
    label: String,
    selected: Boolean,
    onClick: () -> Unit
) {
    val bg = if (selected) {
        if (ScoldColors.gradientsEnabled) ScoldColors.AccentBrush
        else Brush.verticalGradient(listOf(ScoldColors.Crimson, ScoldColors.Crimson))
    } else {
        Brush.verticalGradient(listOf(ScoldColors.SurfaceElevated, ScoldColors.SurfaceElevated))
    }
    Box(
        modifier = Modifier
            .clip(CircleShape)
            .background(bg, CircleShape)
            .border(
                width = if (selected) 1.2.dp else 0.75.dp,
                color = if (selected) Color.White.copy(alpha = 0.55f) else ScoldColors.Border,
                shape = CircleShape
            )
            .liquidClickable(pressedScale = 0.94f, haptic = true, onClick = onClick)
            .padding(horizontal = 13.dp, vertical = 7.dp)
    ) {
        Text(
            text = label,
            fontSize = 11.5.sp,
            fontWeight = FontWeight.Bold,
            color = if (selected) contrastInk(ScoldColors.Crimson) else ScoldColors.TextPrimary,
            maxLines = 1
        )
    }
}
