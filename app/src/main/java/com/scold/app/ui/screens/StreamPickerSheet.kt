package com.scold.app.ui.screens

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.ArrowDownward
import androidx.compose.material.icons.rounded.ArrowUpward
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Bolt
import androidx.compose.material.icons.rounded.Download
import androidx.compose.material.icons.rounded.Hd
import androidx.compose.material.icons.rounded.HighQuality
import androidx.compose.material.icons.rounded.LiveTv
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Sd
import androidx.compose.material.icons.rounded.Storage
import androidx.compose.material.icons.rounded.Subtitles
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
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
import com.scold.app.ScoldApp
import com.scold.app.data.model.StreamSource
import com.scold.app.data.model.SubtitleItem
import com.scold.app.data.store.SelectedSourceTempStore
import com.scold.app.ui.components.LiquidGlassPanel
import com.scold.app.ui.components.adaptiveGlassSheen
import com.scold.app.ui.components.liquidClickable
import com.scold.app.ui.theme.ScoldColors
import kotlinx.coroutines.async
import kotlinx.coroutines.awaitAll
import kotlinx.coroutines.coroutineScope
import java.util.Locale

private enum class StreamSortField(val label: String) {
    Quality("Quality"),
    Size("Size")
}

private fun streamInk(bg: Color): Color =
    if (bg.luminance() > 0.56f) Color(0xFF0A0C12) else Color.White

private fun streamQualityOrder(qualityLabel: String): Int = when (qualityLabel) {
    "4K" -> 5
    "1440p" -> 4
    "1080p" -> 3
    "720p" -> 2
    "480p" -> 1
    "360p" -> 0
    else -> -1
}

private fun streamQualityTitle(qualityLabel: String): String = when (qualityLabel) {
    "4K" -> "4K Ultra HD"
    "1440p" -> "2K Quad HD"
    "1080p" -> "1080p Full HD"
    "720p" -> "720p HD"
    "480p", "360p" -> "Standard Definition"
    else -> "Auto / Adaptive"
}

private fun streamQualityIcon(qualityLabel: String): ImageVector = when (qualityLabel) {
    "4K" -> Icons.Rounded.HighQuality
    "1440p", "1080p" -> Icons.Rounded.Hd
    "720p", "480p", "360p" -> Icons.Rounded.Sd
    else -> Icons.Rounded.AutoAwesome
}

private fun streamHostLabel(stream: StreamSource): String =
    SelectedSourceTempStore.extractHostGroup("${stream.source} ${stream.name}")
        .ifBlank { "Server" }

private fun streamSubHost(stream: StreamSource): String {
    val s = stream.source.trim()
    val hostMatch = Regex("""\[([^\]]+)]""").find(s)?.groupValues?.get(1)
    return hostMatch?.takeIf { it.isNotBlank() } ?: streamHostLabel(stream)
}

private fun streamTechTags(stream: StreamSource): List<String> {
    val text = "${stream.name} ${stream.source}".uppercase(Locale.US)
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

private fun parseStreamSizeBytes(label: String?): Long {
    if (label.isNullOrBlank()) return 0L
    val match = Regex("""(?i)(\d+(?:\.\d{1,2})?)\s*(TB|GB|GIB|MB|MIB|KB|KIB)""").find(label)
        ?: return 0L
    val num = match.groupValues[1].toDoubleOrNull() ?: return 0L
    val mult = when (match.groupValues[2].lowercase(Locale.US)) {
        "tb" -> 1024.0 * 1024.0 * 1024.0 * 1024.0
        "gb", "gib" -> 1024.0 * 1024.0 * 1024.0
        "mb", "mib" -> 1024.0 * 1024.0
        "kb", "kib" -> 1024.0
        else -> 1.0
    }
    return (num * mult).toLong()
}

private fun resolvedStreamBytes(
    stream: StreamSource,
    probedBytes: Map<String, Long>
): Long = when {
    stream.sizeBytes > 0L -> stream.sizeBytes
    probedBytes.containsKey(stream.url) -> probedBytes[stream.url] ?: 0L
    else -> parseStreamSizeBytes(stream.sizeLabel)
}

private fun isDirectStream(stream: StreamSource): Boolean = !stream.isM3u8 && !stream.isDash

/**
 * Clean, theme-adaptive bottom sheet for both "Select Source" and "Choose Stream to Download".
 * Matches PlayerSidebar aesthetics with Quality & Size icon labels, live HTTP HEAD size probing,
 * Quality & Size sorting (ascending/descending), and a dedicated Direct section.
 */
@OptIn(ExperimentalLayoutApi::class)
@Composable
internal fun StreamPickerBottomSheet(
    title: String,
    subtitle: String,
    providerName: String,
    downloadMode: Boolean,
    isLoading: Boolean,
    error: String?,
    streams: List<StreamSource>,
    subtitles: List<SubtitleItem>,
    onDismiss: () -> Unit,
    onPrimaryClick: (StreamSource) -> Unit,
    onDownloadClick: (StreamSource) -> Unit
) {
    val isLight = ScoldColors.isLightMode
    val gradOn = ScoldColors.gradientsEnabled
    val accent = ScoldColors.Crimson
    val accentBright = ScoldColors.CrimsonBright
    val accentEnd = ScoldColors.AccentEnd
    val textPrimary = ScoldColors.TextPrimary
    val textSecondary = ScoldColors.TextSecondary
    val textMuted = ScoldColors.TextMuted
    val activeInk = streamInk(accent)

    val probedLabels = remember(streams) { mutableStateMapOf<String, String>() }
    val probedBytes = remember(streams) { mutableStateMapOf<String, Long>() }
    var probingSizes by remember(streams) { mutableStateOf(false) }

    LaunchedEffect(streams) {
        val needProbe = streams.filter {
            it.sizeLabel.isNullOrBlank() && isDirectStream(it) &&
                !probedLabels.containsKey(it.url) && it.url.startsWith("http", ignoreCase = true)
        }
        if (needProbe.isNotEmpty()) {
            probingSizes = true
            coroutineScope {
                needProbe.take(16).map { s ->
                    async {
                        val res = runCatching {
                            ScoldApp.instance.mediaRepository.probeStreamSize(s, ScoldApp.instance.httpClient)
                        }.getOrNull()
                        if (res != null) {
                            probedLabels[s.url] = res.first
                            probedBytes[s.url] = res.second
                        }
                    }
                }.awaitAll()
            }
            probingSizes = false
        }
    }

    val persistedPickerSettings = remember { com.scold.app.ScoldApp.instance.store.loadSettings() }
    var selectedCategory by remember { mutableStateOf(persistedPickerSettings.lastStreamPickerCategory.ifBlank { "All" }) }
    var sortField by remember {
        mutableStateOf(
            if (persistedPickerSettings.lastStreamPickerSort.equals("Size", ignoreCase = true)) StreamSortField.Size
            else StreamSortField.Quality
        )
    }
    var sortDescending by remember { mutableStateOf(persistedPickerSettings.lastStreamPickerSortDesc) }
    LaunchedEffect(selectedCategory, sortField, sortDescending) {
        val store = com.scold.app.ScoldApp.instance.store
        val cur = store.loadSettings()
        val sortStr = if (sortField == StreamSortField.Size) "Size" else "Quality"
        if (cur.lastStreamPickerCategory != selectedCategory ||
            cur.lastStreamPickerSort != sortStr ||
            cur.lastStreamPickerSortDesc != sortDescending
        ) {
            store.saveSettings(
                cur.copy(
                    lastStreamPickerCategory = selectedCategory,
                    lastStreamPickerSort = sortStr,
                    lastStreamPickerSortDesc = sortDescending
                )
            )
        }
    }

    val directCount = remember(streams) { streams.count { isDirectStream(it) } }
    val hlsCount = remember(streams) { streams.count { it.isM3u8 } }
    val dashCount = remember(streams) { streams.count { it.isDash } }

    val categories = remember(streams) {
        val qTiers = streams.map { it.qualityLabel }.distinct()
            .sortedByDescending { streamQualityOrder(it) }
        val hosts = streams.map { streamHostLabel(it) }.distinct()
        buildList {
            add("All")
            if (directCount > 0) add("Direct")
            qTiers.forEach { if (it !in this) add(it) }
            if (hlsCount > 0) add("HLS")
            if (dashCount > 0) add("DASH")
            if (hosts.size > 1) {
                hosts.forEach { if (it !in this) add(it) }
            }
        }
    }

    fun matchesCategory(s: StreamSource, cat: String): Boolean = when (cat) {
        "All" -> true
        "Direct" -> isDirectStream(s)
        "HLS" -> s.isM3u8
        "DASH" -> s.isDash
        "4K", "1440p", "1080p", "720p", "480p", "360p", "Auto" -> s.qualityLabel == cat
        else -> streamHostLabel(s).equals(cat, ignoreCase = true)
    }

    val bytesSnapshot = probedBytes.toMap()
    val filteredAndSorted = remember(streams, selectedCategory, sortField, sortDescending, bytesSnapshot) {
        val filtered = streams.filter { matchesCategory(it, selectedCategory) }
        when (sortField) {
            StreamSortField.Quality -> {
                if (sortDescending) {
                    filtered.sortedWith(
                        compareByDescending<StreamSource> { streamQualityOrder(it.qualityLabel) }
                            .thenByDescending { it.quality }
                            .thenByDescending { isDirectStream(it) }
                            .thenByDescending { resolvedStreamBytes(it, bytesSnapshot) }
                    )
                } else {
                    filtered.sortedWith(
                        compareBy<StreamSource> { streamQualityOrder(it.qualityLabel).let { q -> if (q < 0) Int.MAX_VALUE else q } }
                            .thenBy { it.quality.let { q -> if (q <= 0) Int.MAX_VALUE else q } }
                            .thenByDescending { isDirectStream(it) }
                            .thenBy {
                                val b = resolvedStreamBytes(it, bytesSnapshot)
                                if (b > 0L) b else Long.MAX_VALUE
                            }
                    )
                }
            }
            StreamSortField.Size -> {
                if (sortDescending) {
                    filtered.sortedWith(
                        compareByDescending<StreamSource> { resolvedStreamBytes(it, bytesSnapshot) > 0L }
                            .thenByDescending { resolvedStreamBytes(it, bytesSnapshot) }
                            .thenByDescending { streamQualityOrder(it.qualityLabel) }
                    )
                } else {
                    filtered.sortedWith(
                        compareByDescending<StreamSource> { resolvedStreamBytes(it, bytesSnapshot) > 0L }
                            .thenBy {
                                val b = resolvedStreamBytes(it, bytesSnapshot)
                                if (b > 0L) b else Long.MAX_VALUE
                            }
                            .thenByDescending { streamQualityOrder(it.qualityLabel) }
                    )
                }
            }
        }
    }

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true),
        containerColor = Color.Transparent,
        scrimColor = if (isLight) Color(0x660E121B) else Color(0xB3000000),
        shape = RoundedCornerShape(topStart = 28.dp, topEnd = 28.dp),
        dragHandle = null
    ) {
        val sheetShape = RoundedCornerShape(topStart = 28.dp, topEnd = 28.dp)
        LiquidGlassPanel(
            shape = sheetShape,
            cornerRadiusForSheen = 28.dp,
            elevated = true,
            borderWidth = 0.95.dp,
            modifier = Modifier.fillMaxWidth()
        ) {
            // Soft ambient theme glow behind sheet header when Glow is active
            if (ScoldColors.glowEnabled && ScoldColors.glowIntensity > 0.02f && ScoldColors.surfaceStyle != "Solid" && !ScoldColors.isAmoledMode) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(140.dp)
                        .background(
                            Brush.radialGradient(
                                colors = listOf(
                                    ScoldColors.ThemeOrbA.copy(alpha = (0.14f * ScoldColors.glowIntensity).coerceAtMost(0.28f)),
                                    ScoldColors.Crimson.copy(alpha = (0.08f * ScoldColors.glowIntensity).coerceAtMost(0.18f)),
                                    Color.Transparent
                                )
                            )
                        )
                )
            }
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .navigationBarsPadding()
                    .padding(bottom = 14.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                // Sleek glass drag handle inside the themed panel
                Box(
                    modifier = Modifier
                        .align(Alignment.CenterHorizontally)
                        .padding(top = 12.dp, bottom = 2.dp)
                        .width(38.dp)
                        .height(4.dp)
                        .clip(CircleShape)
                        .background(
                            if (isLight) Color.Black.copy(alpha = 0.16f)
                            else ScoldColors.GlassPearlHighlight.copy(alpha = 0.28f)
                        )
                )
                // 1. Sleek Header Row
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 18.dp, vertical = 2.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    modifier = Modifier.weight(1f),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .width(3.5.dp)
                            .height(26.dp)
                            .clip(CircleShape)
                            .background(
                                if (gradOn) ScoldColors.AccentBrush
                                else Brush.verticalGradient(listOf(accent, accent))
                            )
                    )
                    Column(verticalArrangement = Arrangement.spacedBy(1.dp)) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Text(
                                text = title,
                                fontSize = 18.sp,
                                fontWeight = FontWeight.ExtraBold,
                                color = textPrimary,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                                modifier = Modifier.weight(1f, fill = false)
                            )
                            if (!isLoading && streams.isNotEmpty()) {
                                Surface(
                                    shape = CircleShape,
                                    color = if (isLight) Color.Black.copy(alpha = 0.06f) else Color.White.copy(alpha = 0.08f),
                                    border = BorderStroke(0.6.dp, ScoldColors.Border)
                                ) {
                                    Text(
                                        text = "${filteredAndSorted.size}",
                                        fontSize = 10.5.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = textSecondary,
                                        modifier = Modifier.padding(horizontal = 7.dp, vertical = 2.dp)
                                    )
                                }
                            }
                        }
                        if (subtitle.isNotBlank()) {
                            Text(
                                text = subtitle,
                                fontSize = 12.sp,
                                color = textSecondary,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }
                }

                if (subtitles.isNotEmpty()) {
                    Row(
                        modifier = Modifier
                            .clip(CircleShape)
                            .background(
                                if (isLight) Color.Black.copy(alpha = 0.06f)
                                else Color.White.copy(alpha = 0.08f),
                                CircleShape
                            )
                            .border(0.65.dp, ScoldColors.Border, CircleShape)
                            .padding(horizontal = 9.dp, vertical = 4.5.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Icon(
                            Icons.Rounded.Subtitles,
                            contentDescription = null,
                            tint = accentBright,
                            modifier = Modifier.size(13.dp)
                        )
                        Text(
                            "${subtitles.size} CC",
                            fontSize = 10.sp,
                            fontWeight = FontWeight.Bold,
                            color = textPrimary
                        )
                    }
                }
            }

            // 2. Category Chips (with Direct section) + Quality/Size Sort Bar
            if (!isLoading && streams.isNotEmpty()) {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    // Category filter row
                    if (categories.size > 1) {
                        LazyRow(
                            contentPadding = PaddingValues(horizontal = 18.dp),
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            items(categories) { cat ->
                                val sel = cat == selectedCategory
                                val count = if (cat == "All") streams.size else streams.count { matchesCategory(it, cat) }
                                val chipBrush = if (sel) {
                                    if (gradOn) Brush.linearGradient(listOf(accent, accentEnd))
                                    else Brush.verticalGradient(listOf(accent, accent))
                                } else {
                                    val c = if (isLight) Color.Black.copy(alpha = 0.05f)
                                    else if (ScoldColors.glassColorTone == "Light Translucent") Color.White.copy(alpha = 0.22f)
                                    else if (ScoldColors.isAmoledMode) Color(0xFF0A0A0D)
                                    else ScoldColors.GlassFill.copy(alpha = 0.58f)
                                    Brush.verticalGradient(listOf(c, c))
                                }
                                Box(
                                    modifier = Modifier
                                        .clip(CircleShape)
                                        .background(chipBrush, CircleShape)
                                        .border(
                                            0.75.dp,
                                            if (sel) Color.White.copy(alpha = if (gradOn) 0.40f else 0.16f)
                                            else ScoldColors.Border,
                                            CircleShape
                                        )
                                        .adaptiveGlassSheen(cornerRadius = 16.dp, topAlpha = if (sel) 0.22f else 0.14f, isLight = isLight)
                                        .liquidClickable(pressedScale = 0.94f, haptic = true) {
                                            selectedCategory = cat
                                        }
                                        .padding(horizontal = 11.dp, vertical = 6.dp)
                                ) {
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                                    ) {
                                        if (cat == "Direct") {
                                            Icon(
                                                imageVector = Icons.Rounded.Bolt,
                                                contentDescription = null,
                                                tint = if (sel) activeInk else accentBright,
                                                modifier = Modifier.size(12.5.dp)
                                            )
                                        }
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
                    }

                    // Clean Sort Controls Row (Quality & Size sorting)
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 18.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text(
                            text = "SORT BY",
                            fontSize = 10.sp,
                            fontWeight = FontWeight.ExtraBold,
                            letterSpacing = 0.8.sp,
                            color = textMuted
                        )
                        Row(horizontalArrangement = Arrangement.spacedBy(7.dp)) {
                            SortOptionPill(
                                icon = Icons.Rounded.HighQuality,
                                label = "Quality",
                                selected = sortField == StreamSortField.Quality,
                                descending = sortDescending,
                                onClick = {
                                    if (sortField == StreamSortField.Quality) {
                                        sortDescending = !sortDescending
                                    } else {
                                        sortField = StreamSortField.Quality
                                        sortDescending = true
                                    }
                                }
                            )
                            SortOptionPill(
                                icon = Icons.Rounded.Storage,
                                label = "Size",
                                selected = sortField == StreamSortField.Size,
                                descending = sortDescending,
                                onClick = {
                                    if (sortField == StreamSortField.Size) {
                                        sortDescending = !sortDescending
                                    } else {
                                        sortField = StreamSortField.Size
                                        sortDescending = true
                                    }
                                }
                            )
                        }
                    }
                }

                HorizontalDivider(
                    color = ScoldColors.Border.copy(alpha = 0.55f),
                    thickness = 0.65.dp
                )
            }

            // 3. Body Content
            when {
                isLoading && streams.isEmpty() -> {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 42.dp, horizontal = 24.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            CircularProgressIndicator(
                                color = accent,
                                strokeWidth = 2.5.dp,
                                modifier = Modifier.size(30.dp)
                            )
                            Text(
                                text = "Finding playable streams from $providerName…",
                                fontSize = 13.sp,
                                color = textSecondary,
                                textAlign = TextAlign.Center
                            )
                        }
                    }
                }

                error != null && streams.isEmpty() -> {
                    LiquidGlassPanel(
                        shape = RoundedCornerShape(16.dp),
                        accentTinted = true,
                        accentColor = ScoldColors.Warning,
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 18.dp, vertical = 10.dp)
                    ) {
                        Text(
                            text = error,
                            color = ScoldColors.Warning,
                            style = MaterialTheme.typography.bodyMedium,
                            modifier = Modifier.padding(16.dp)
                        )
                    }
                }

                filteredAndSorted.isEmpty() -> {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 32.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = "No sources match \"$selectedCategory\".",
                            color = textSecondary,
                            fontSize = 13.sp
                        )
                    }
                }

                else -> {
                    val hasBothDirectAndAdaptive = selectedCategory == "All" &&
                        filteredAndSorted.any { isDirectStream(it) } &&
                        filteredAndSorted.any { !isDirectStream(it) }
                    val showQualityGroups = selectedCategory == "All" &&
                        !hasBothDirectAndAdaptive &&
                        sortField == StreamSortField.Quality &&
                        filteredAndSorted.map { it.qualityLabel }.distinct().size > 1

                    LazyColumn(
                        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 6.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .heightIn(min = 120.dp, max = 460.dp)
                    ) {
                        if (isLoading) {
                            item(key = "live_scanning_banner") {
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .clip(RoundedCornerShape(12.dp))
                                        .background(accent.copy(alpha = 0.10f))
                                        .border(0.6.dp, accent.copy(alpha = 0.28f), RoundedCornerShape(12.dp))
                                        .padding(horizontal = 12.dp, vertical = 8.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(9.dp)
                                ) {
                                    CircularProgressIndicator(
                                        color = accentBright,
                                        strokeWidth = 2.dp,
                                        modifier = Modifier.size(14.dp)
                                    )
                                    Text(
                                        text = "${streams.size} found • scanning more sources…",
                                        fontSize = 11.5.sp,
                                        fontWeight = FontWeight.SemiBold,
                                        color = textPrimary
                                    )
                                }
                            }
                        }
                        when {
                            hasBothDirectAndAdaptive -> {
                                val directList = filteredAndSorted.filter { isDirectStream(it) }
                                val adaptiveList = filteredAndSorted.filter { !isDirectStream(it) }
                                if (directList.isNotEmpty()) {
                                    item(key = "sec_direct") {
                                        StreamSectionHeader(
                                            icon = Icons.Rounded.Bolt,
                                            label = "Direct",
                                            count = directList.size,
                                            tint = accentBright
                                        )
                                    }
                                    itemsIndexed(directList, key = { i, it -> "d_${i}_${it.url}" }) { _, stream ->
                                        CleanStreamSourceRow(
                                            stream = stream,
                                            resolvedSize = resolveDisplaySize(stream, probedLabels, probingSizes),
                                            downloadMode = downloadMode,
                                            onPrimaryClick = { onPrimaryClick(stream) },
                                            onDownloadClick = { onDownloadClick(stream) }
                                        )
                                    }
                                }
                                if (adaptiveList.isNotEmpty()) {
                                    item(key = "sec_adaptive") {
                                        StreamSectionHeader(
                                            icon = Icons.Rounded.LiveTv,
                                            label = "Adaptive (HLS / DASH)",
                                            count = adaptiveList.size,
                                            tint = textSecondary,
                                            modifier = Modifier.padding(top = 6.dp)
                                        )
                                    }
                                    itemsIndexed(adaptiveList, key = { i, it -> "a_${i}_${it.url}" }) { _, stream ->
                                        CleanStreamSourceRow(
                                            stream = stream,
                                            resolvedSize = resolveDisplaySize(stream, probedLabels, probingSizes),
                                            downloadMode = downloadMode,
                                            onPrimaryClick = { onPrimaryClick(stream) },
                                            onDownloadClick = { onDownloadClick(stream) }
                                        )
                                    }
                                }
                            }

                            showQualityGroups -> {
                                val grouped = filteredAndSorted
                                    .groupBy { it.qualityLabel }
                                    .entries
                                    .let { entries ->
                                        if (sortDescending) entries.sortedByDescending { streamQualityOrder(it.key) }
                                        else entries.sortedBy { streamQualityOrder(it.key).let { q -> if (q < 0) Int.MAX_VALUE else q } }
                                    }
                                grouped.forEach { (tier, list) ->
                                    item(key = "tier_$tier") {
                                        StreamSectionHeader(
                                            icon = streamQualityIcon(tier),
                                            label = streamQualityTitle(tier),
                                            count = list.size,
                                            tint = if (tier == "4K") ScoldColors.Gold else accentBright,
                                            modifier = Modifier.padding(top = 4.dp)
                                        )
                                    }
                                    itemsIndexed(list, key = { i, it -> "${tier}_${i}_${it.url}" }) { _, stream ->
                                        CleanStreamSourceRow(
                                            stream = stream,
                                            resolvedSize = resolveDisplaySize(stream, probedLabels, probingSizes),
                                            downloadMode = downloadMode,
                                            onPrimaryClick = { onPrimaryClick(stream) },
                                            onDownloadClick = { onDownloadClick(stream) }
                                        )
                                    }
                                }
                            }

                            else -> {
                                itemsIndexed(filteredAndSorted, key = { i, it -> "all_${i}_${it.url}" }) { _, stream ->
                                    CleanStreamSourceRow(
                                        stream = stream,
                                        resolvedSize = resolveDisplaySize(stream, probedLabels, probingSizes),
                                        downloadMode = downloadMode,
                                        onPrimaryClick = { onPrimaryClick(stream) },
                                        onDownloadClick = { onDownloadClick(stream) }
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

private fun resolveDisplaySize(
    stream: StreamSource,
    probedLabels: Map<String, String>,
    probingSizes: Boolean
): String = stream.sizeLabel?.takeIf { it.isNotBlank() }
    ?: probedLabels[stream.url]
    ?: when {
        stream.isM3u8 -> "HLS"
        stream.isDash -> "DASH"
        probingSizes -> "…"
        else -> "Direct"
    }

@Composable
private fun SortOptionPill(
    icon: ImageVector,
    label: String,
    selected: Boolean,
    descending: Boolean,
    onClick: () -> Unit
) {
    val isLight = ScoldColors.isLightMode
    val accent = ScoldColors.Crimson
    val accentBright = ScoldColors.CrimsonBright
    val bgColor by animateColorAsState(
        targetValue = if (selected) accent.copy(alpha = if (isLight) 0.16f else 0.24f)
        else if (isLight) Color.Black.copy(alpha = 0.045f)
        else if (ScoldColors.glassColorTone == "Light Translucent") Color.White.copy(alpha = 0.20f)
        else if (ScoldColors.isAmoledMode) Color(0xFF0A0A0D)
        else ScoldColors.GlassFill.copy(alpha = 0.56f),
        animationSpec = tween(150),
        label = "sort_pill_bg"
    )
    val borderColor by animateColorAsState(
        targetValue = if (selected) accentBright.copy(alpha = 0.58f) else ScoldColors.Border.copy(alpha = 0.85f),
        animationSpec = tween(150),
        label = "sort_pill_border"
    )
    val tint by animateColorAsState(
        targetValue = if (selected) accentBright else ScoldColors.TextSecondary,
        animationSpec = tween(150),
        label = "sort_pill_tint"
    )

    Row(
        modifier = Modifier
            .clip(CircleShape)
            .background(bgColor, CircleShape)
            .border(0.75.dp, borderColor, CircleShape)
            .adaptiveGlassSheen(cornerRadius = 16.dp, topAlpha = if (selected) 0.20f else 0.12f, isLight = isLight)
            .liquidClickable(pressedScale = 0.94f, haptic = true, onClick = onClick)
            .padding(horizontal = 10.dp, vertical = 5.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(4.dp)
    ) {
        Icon(
            imageVector = icon,
            contentDescription = null,
            tint = tint,
            modifier = Modifier.size(13.dp)
        )
        Text(
            text = label,
            fontSize = 11.sp,
            fontWeight = if (selected) FontWeight.ExtraBold else FontWeight.SemiBold,
            color = tint
        )
        if (selected) {
            Icon(
                imageVector = if (descending) Icons.Rounded.ArrowDownward else Icons.Rounded.ArrowUpward,
                contentDescription = if (descending) "Descending" else "Ascending",
                tint = tint,
                modifier = Modifier.size(12.dp)
            )
        }
    }
}

@Composable
private fun StreamSectionHeader(
    icon: ImageVector,
    label: String,
    count: Int,
    tint: Color,
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier
            .fillMaxWidth()
            .padding(start = 6.dp, end = 6.dp, bottom = 1.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(5.dp)
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = tint,
                modifier = Modifier.size(14.dp)
            )
            Text(
                text = label.uppercase(Locale.US),
                fontSize = 10.sp,
                fontWeight = FontWeight.ExtraBold,
                letterSpacing = 0.8.sp,
                color = ScoldColors.TextSecondary
            )
        }
        Text(
            text = count.toString(),
            fontSize = 10.sp,
            fontWeight = FontWeight.Bold,
            color = ScoldColors.TextMuted
        )
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun CleanStreamSourceRow(
    stream: StreamSource,
    resolvedSize: String,
    downloadMode: Boolean,
    onPrimaryClick: () -> Unit,
    onDownloadClick: () -> Unit
) {
    val isLight = ScoldColors.isLightMode
    val textPrimary = ScoldColors.TextPrimary
    val textSecondary = ScoldColors.TextSecondary
    val textMuted = ScoldColors.TextMuted
    val accentBright = ScoldColors.CrimsonBright
    val is4K = stream.quality >= 2160
    val isFhd = stream.quality in 1080..2159

    val qTint = when {
        is4K -> ScoldColors.Gold
        isFhd -> accentBright
        else -> textSecondary
    }
    val hasMeasuredSize = resolvedSize.contains("GB") || resolvedSize.contains("MB") || resolvedSize.contains("TB")
    val formatLabel = when {
        stream.isM3u8 -> "HLS"
        stream.isDash -> "DASH"
        else -> "Direct"
    }
    val techTags = remember(stream.name, stream.source) { streamTechTags(stream) }
    val cardShape = RoundedCornerShape(16.dp)

    LiquidGlassPanel(
        shape = cardShape,
        cornerRadiusForSheen = 16.dp,
        elevated = false,
        borderWidth = 0.75.dp,
        modifier = Modifier
            .fillMaxWidth()
            .liquidClickable(pressedScale = 0.985f, haptic = true, onClick = onPrimaryClick)
    ) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 13.dp, vertical = 11.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(11.dp)
    ) {
        Column(
            modifier = Modifier.weight(1f),
            verticalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            Text(
                text = stream.name.ifBlank { stream.source }.replace(Regex("""\s+"""), " ").trim(),
                color = textPrimary,
                fontSize = 13.5.sp,
                fontWeight = FontWeight.SemiBold,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )

            // Dedicated Quality + Size + Format icon labels
            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(6.dp),
                verticalArrangement = Arrangement.spacedBy(5.dp)
            ) {
                StreamMetaBadge(
                    icon = streamQualityIcon(stream.qualityLabel),
                    label = stream.qualityLabel,
                    tint = qTint,
                    bgColor = qTint.copy(alpha = if (is4K || isFhd) 0.14f else 0.09f),
                    borderColor = qTint.copy(alpha = if (is4K || isFhd) 0.36f else 0.22f)
                )

                StreamMetaBadge(
                    icon = Icons.Rounded.Storage,
                    label = resolvedSize,
                    tint = if (hasMeasuredSize) textPrimary else textSecondary,
                    bgColor = if (isLight) Color.Black.copy(alpha = 0.055f) else Color.White.copy(alpha = 0.07f),
                    borderColor = ScoldColors.Border.copy(alpha = 0.85f)
                )

                StreamMetaBadge(
                    icon = if (isDirectStream(stream)) Icons.Rounded.Bolt else Icons.Rounded.LiveTv,
                    label = formatLabel,
                    tint = textSecondary,
                    bgColor = if (isLight) Color.Black.copy(alpha = 0.045f) else Color.White.copy(alpha = 0.055f),
                    borderColor = ScoldColors.Border.copy(alpha = 0.65f)
                )
            }

            // Host & codec micro line
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(5.dp)
            ) {
                Text(
                    text = streamSubHost(stream),
                    fontSize = 10.5.sp,
                    fontWeight = FontWeight.Medium,
                    color = textMuted,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                techTags.forEach { tag ->
                    Text(
                        text = "· $tag",
                        fontSize = 10.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = textSecondary.copy(alpha = 0.84f),
                        maxLines = 1
                    )
                }
            }
        }

        if (downloadMode) {
            Box(
                modifier = Modifier
                    .size(38.dp)
                    .clip(CircleShape)
                    .background(ScoldColors.Crimson.copy(alpha = if (isLight) 0.14f else 0.18f), CircleShape)
                    .border(0.7.dp, accentBright.copy(alpha = 0.42f), CircleShape),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Rounded.Download,
                    contentDescription = "Download",
                    tint = accentBright,
                    modifier = Modifier.size(19.dp)
                )
            }
        } else {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(7.dp)
            ) {
                Box(
                    modifier = Modifier
                        .size(34.dp)
                        .clip(CircleShape)
                        .background(
                            if (isLight) Color.Black.copy(alpha = 0.055f) else Color.White.copy(alpha = 0.08f),
                            CircleShape
                        )
                        .border(0.65.dp, ScoldColors.Border, CircleShape)
                        .liquidClickable(pressedScale = 0.90f, haptic = true, onClick = onDownloadClick),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Download,
                        contentDescription = "Download",
                        tint = textSecondary,
                        modifier = Modifier.size(16.5.dp)
                    )
                }
                Box(
                    modifier = Modifier
                        .size(34.dp)
                        .clip(CircleShape)
                        .background(ScoldColors.Crimson.copy(alpha = if (isLight) 0.14f else 0.20f), CircleShape)
                        .border(0.7.dp, accentBright.copy(alpha = 0.40f), CircleShape),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Rounded.PlayArrow,
                        contentDescription = "Play",
                        tint = accentBright,
                        modifier = Modifier.size(19.dp)
                    )
                }
            }
        }
    }
    }
}

@Composable
private fun StreamMetaBadge(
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
