package com.scold.app.ui.screens

import android.content.Intent
import android.net.Uri
import android.os.Build
import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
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
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.automirrored.rounded.OpenInNew
import androidx.compose.material.icons.rounded.Cake
import androidx.compose.material.icons.rounded.Movie
import androidx.compose.material.icons.rounded.Person
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Public
import androidx.compose.material.icons.rounded.Star
import androidx.compose.material.icons.rounded.SwapVert
import androidx.compose.material.icons.rounded.Tv
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.blur
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.SubcomposeAsyncImage
import coil.request.ImageRequest
import com.scold.app.data.model.CastCredit
import com.scold.app.data.model.CastProfileState
import com.scold.app.data.model.MediaItem
import com.scold.app.ui.components.GlassCircleButton
import com.scold.app.ui.components.LiquidAtmosphereBackdrop
import com.scold.app.ui.components.LiquidGlassPanel
import com.scold.app.ui.components.LiquidGlassPill
import com.scold.app.ui.components.MediaPosterCard
import com.scold.app.ui.components.ScoldImage
import com.scold.app.ui.components.ShimmerBox
import com.scold.app.ui.components.adaptiveGlassSheen
import com.scold.app.ui.components.liquidClickable
import com.scold.app.ui.theme.ScoldColors

@Composable
fun CastProfileOverlay(
    profile: CastProfileState,
    showRatingBadges: Boolean,
    onDismiss: () -> Unit,
    onPlayableItemClick: (MediaItem) -> Unit,
    onCreditClick: (CastCredit) -> Unit
) {
    val context = LocalContext.current
    BackHandler { onDismiss() }

    val listState = rememberLazyListState()
    val scrolledPastHero by remember {
        derivedStateOf { listState.firstVisibleItemIndex > 0 || listState.firstVisibleItemScrollOffset > 260 }
    }
    val topBarBg by animateColorAsState(
        targetValue = if (scrolledPastHero) ScoldColors.Background.copy(alpha = 0.88f) else Color.Transparent,
        label = "cast_topbar_bg"
    )

    val photoUrl = profile.highResImageUrl ?: profile.actor.imageUrl
    var bioExpanded by remember(profile.actor.name) { mutableStateOf(false) }
    var activeFilter by remember(profile.actor.name) { mutableStateOf("All") }
    var sortMode by remember(profile.actor.name) { mutableStateOf("Newest") }

    val movieCount = remember(profile.credits) {
        profile.credits.count { it.type.equals("Movie", ignoreCase = true) }
    }
    val seriesCount = remember(profile.credits) {
        profile.credits.count { !it.type.equals("Movie", ignoreCase = true) }
    }
    val playableCount = remember(profile.credits, profile.playableItems) {
        maxOf(profile.playableItems.size, profile.credits.count { it.matchedItem != null })
    }

    val filteredCredits = remember(profile.credits, activeFilter, sortMode) {
        val base = when (activeFilter) {
            "Movies" -> profile.credits.filter { it.type.equals("Movie", ignoreCase = true) }
            "Series" -> profile.credits.filter { !it.type.equals("Movie", ignoreCase = true) }
            "Available" -> profile.credits.filter { it.matchedItem != null }
            else -> profile.credits
        }
        when (sortMode) {
            "Oldest" -> base.sortedWith(compareBy<CastCredit> { it.year ?: Int.MAX_VALUE }.thenBy { it.title })
            "Title" -> base.sortedBy { it.title.lowercase() }
            else -> base.sortedWith(
                compareByDescending<CastCredit> { it.matchedItem != null }
                    .thenByDescending { it.year ?: 0 }
                    .thenBy { it.title }
            )
        }
    }

    val filterOptions = remember(profile.credits, movieCount, seriesCount) {
        buildList {
            add("All")
            if (movieCount > 0) add("Movies")
            if (seriesCount > 0) add("Series")
            if (profile.credits.any { it.matchedItem != null }) add("Available")
        }
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(ScoldColors.Background)
    ) {
        LiquidAtmosphereBackdrop(subtleOrbs = true)

        // Ambient blurred actor portrait backdrop
        if (!photoUrl.isNullOrBlank()) {
            Box(modifier = Modifier.fillMaxSize()) {
                ScoldImage(
                    url = photoUrl,
                    contentDescription = null,
                    contentScale = ContentScale.Crop,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(440.dp)
                        .alpha(0.36f)
                        .let {
                            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) it.blur(34.dp) else it
                        }
                )
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(
                            Brush.verticalGradient(
                                listOf(
                                    ScoldColors.Background.copy(alpha = 0.25f),
                                    ScoldColors.Background.copy(alpha = 0.80f),
                                    ScoldColors.Background
                                )
                            )
                        )
                )
            }
        }

        LazyColumn(
            state = listState,
            modifier = Modifier
                .fillMaxSize()
                .navigationBarsPadding(),
            contentPadding = PaddingValues(bottom = 52.dp)
        ) {
            // 1. Editorial Hero Portrait Lockup
            item(key = "cast_hero") {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .statusBarsPadding()
                        .padding(top = 60.dp, start = 16.dp, end = 16.dp, bottom = 12.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.Bottom,
                        horizontalArrangement = Arrangement.spacedBy(16.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .width(126.dp)
                                .aspectRatio(3f / 4f)
                                .clip(RoundedCornerShape(24.dp))
                                .border(1.1.dp, ScoldColors.GlassEdgeBrush, RoundedCornerShape(24.dp))
                                .adaptiveGlassSheen(cornerRadius = 24.dp, topAlpha = 0.18f)
                        ) {
                            ActorPortraitImage(
                                url = photoUrl,
                                name = profile.actor.name,
                                modifier = Modifier.fillMaxSize()
                            )
                        }

                        Column(
                            modifier = Modifier
                                .weight(1f)
                                .padding(bottom = 6.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            LiquidGlassPill(
                                selected = true,
                                accentColor = ScoldColors.Crimson
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                                ) {
                                    Icon(
                                        Icons.Rounded.Person,
                                        contentDescription = null,
                                        tint = ScoldColors.CrimsonBright,
                                        modifier = Modifier.size(12.dp)
                                    )
                                    Text(
                                        text = (profile.knownFor ?: profile.actor.role ?: "Actor").take(26),
                                        fontSize = 10.5.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = Color.White,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                }
                            }

                            Text(
                                text = profile.actor.name,
                                style = MaterialTheme.typography.headlineMedium.copy(
                                    fontSize = 26.sp,
                                    fontWeight = FontWeight.ExtraBold,
                                    lineHeight = 30.sp,
                                    color = ScoldColors.TextPrimary
                                ),
                                maxLines = 2,
                                overflow = TextOverflow.Ellipsis
                            )

                            profile.actor.character?.takeIf { it.isNotBlank() }?.let { ch ->
                                Text(
                                    text = "as $ch",
                                    fontSize = 12.5.sp,
                                    fontWeight = FontWeight.Medium,
                                    color = ScoldColors.CrimsonBright,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }

                            Column(verticalArrangement = Arrangement.spacedBy(3.dp)) {
                                profile.birthDate?.let { b ->
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(5.dp)
                                    ) {
                                        Icon(
                                            Icons.Rounded.Cake,
                                            contentDescription = null,
                                            tint = ScoldColors.TextMuted,
                                            modifier = Modifier.size(13.dp)
                                        )
                                        Text(
                                            text = buildString {
                                                append(b)
                                                profile.deathDate?.let { append(" – $it") }
                                            },
                                            fontSize = 11.5.sp,
                                            color = ScoldColors.TextSecondary
                                        )
                                    }
                                }
                                profile.birthPlace?.let { place ->
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(5.dp)
                                    ) {
                                        Icon(
                                            Icons.Rounded.Public,
                                            contentDescription = null,
                                            tint = ScoldColors.TextMuted,
                                            modifier = Modifier.size(13.dp)
                                        )
                                        Text(
                                            text = place,
                                            fontSize = 11.5.sp,
                                            color = ScoldColors.TextSecondary
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }

            // 2. Glass Stats Strip
            item(key = "cast_stats") {
                LiquidGlassPanel(
                    shape = RoundedCornerShape(22.dp),
                    cornerRadiusForSheen = 22.dp,
                    elevated = true,
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 6.dp)
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 14.dp, horizontal = 6.dp),
                        horizontalArrangement = Arrangement.SpaceEvenly,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        CastStatTile(
                            value = if (profile.isLoading && profile.credits.isEmpty()) "…" else profile.credits.size.toString(),
                            label = "Credits"
                        )
                        CastDivider()
                        CastStatTile(
                            value = if (profile.isLoading && profile.credits.isEmpty()) "…" else movieCount.toString(),
                            label = "Movies"
                        )
                        CastDivider()
                        CastStatTile(
                            value = if (profile.isLoading && profile.credits.isEmpty()) "…" else seriesCount.toString(),
                            label = "Series"
                        )
                        CastDivider()
                        CastStatTile(
                            value = if (profile.isLoading && playableCount == 0) "…" else playableCount.toString(),
                            label = "Playable",
                            accent = true
                        )
                    }
                }
            }

            // 3. Biography Panel
            if (!profile.biography.isNullOrBlank()) {
                item(key = "cast_bio") {
                    LiquidGlassPanel(
                        shape = RoundedCornerShape(22.dp),
                        cornerRadiusForSheen = 22.dp,
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp, vertical = 8.dp)
                            .liquidClickable(pressedScale = 0.99f, haptic = false) {
                                bioExpanded = !bioExpanded
                            }
                    ) {
                        Column(
                            modifier = Modifier.padding(16.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = "Biography",
                                    style = MaterialTheme.typography.titleMedium.copy(
                                        fontWeight = FontWeight.Bold,
                                        color = ScoldColors.TextPrimary
                                    )
                                )
                                profile.wikipediaUrl?.let { wikiUrl ->
                                    LiquidGlassPill(
                                        onClick = {
                                            runCatching {
                                                context.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(wikiUrl)))
                                            }
                                        }
                                    ) {
                                        Row(
                                            modifier = Modifier.padding(horizontal = 9.dp, vertical = 4.dp),
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.spacedBy(4.dp)
                                        ) {
                                            Text(
                                                "Wikipedia",
                                                fontSize = 10.sp,
                                                fontWeight = FontWeight.SemiBold,
                                                color = ScoldColors.TextSecondary
                                            )
                                            Icon(
                                                Icons.AutoMirrored.Rounded.OpenInNew,
                                                contentDescription = null,
                                                tint = ScoldColors.TextMuted,
                                                modifier = Modifier.size(11.dp)
                                            )
                                        }
                                    }
                                }
                            }
                            Text(
                                text = profile.biography,
                                style = MaterialTheme.typography.bodyMedium.copy(
                                    lineHeight = 21.sp,
                                    color = ScoldColors.TextSecondary
                                ),
                                maxLines = if (bioExpanded) Int.MAX_VALUE else 4,
                                overflow = TextOverflow.Ellipsis
                            )
                            if (profile.biography.length > 200) {
                                Text(
                                    text = if (bioExpanded) "Show less" else "Read more",
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.SemiBold,
                                    color = ScoldColors.CrimsonBright
                                )
                            }
                        }
                    }
                }
            } else if (profile.isLoading) {
                item(key = "cast_bio_shimmer") {
                    ShimmerBox(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(104.dp)
                            .padding(horizontal = 16.dp, vertical = 8.dp)
                            .clip(RoundedCornerShape(22.dp))
                    )
                }
            }

            // 4. Available to Watch Now (from installed extensions)
            if (profile.playableItems.isNotEmpty()) {
                item(key = "cast_playable_rail") {
                    Column(
                        modifier = Modifier.padding(top = 12.dp, bottom = 6.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 16.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Box(
                                    modifier = Modifier
                                        .width(3.5.dp)
                                        .height(18.dp)
                                        .clip(CircleShape)
                                        .background(ScoldColors.AccentBrush)
                                )
                                Text(
                                    text = "Watch Now on Scold",
                                    style = MaterialTheme.typography.titleMedium.copy(
                                        fontWeight = FontWeight.Bold,
                                        color = ScoldColors.TextPrimary
                                    )
                                )
                            }
                            Text(
                                text = "${profile.playableItems.size} found",
                                fontSize = 11.sp,
                                color = ScoldColors.TextMuted
                            )
                        }
                        LazyRow(
                            contentPadding = PaddingValues(horizontal = 16.dp),
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            items(profile.playableItems, key = { it.id }) { item ->
                                MediaPosterCard(
                                    item = item,
                                    showRatingBadge = showRatingBadges,
                                    onClick = { onPlayableItemClick(item) },
                                    modifier = Modifier.width(116.dp)
                                )
                            }
                        }
                    }
                }
            }

            // 5. Complete Filmography Header + Filters
            item(key = "filmography_header") {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = 16.dp, bottom = 10.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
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
                                    .height(18.dp)
                                    .clip(CircleShape)
                                    .background(ScoldColors.AccentBrush)
                            )
                            Text(
                                text = "Filmography",
                                style = MaterialTheme.typography.titleMedium.copy(
                                    fontWeight = FontWeight.Bold,
                                    color = ScoldColors.TextPrimary
                                )
                            )
                            Text(
                                text = "(${filteredCredits.size})",
                                fontSize = 12.sp,
                                color = ScoldColors.TextMuted
                            )
                        }

                        LiquidGlassPill(
                            onClick = {
                                sortMode = when (sortMode) {
                                    "Newest" -> "Oldest"
                                    "Oldest" -> "Title"
                                    else -> "Newest"
                                }
                            }
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                Icon(
                                    Icons.Rounded.SwapVert,
                                    contentDescription = "Sort",
                                    tint = ScoldColors.TextSecondary,
                                    modifier = Modifier.size(13.dp)
                                )
                                Text(
                                    text = sortMode,
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.SemiBold,
                                    color = ScoldColors.TextPrimary
                                )
                            }
                        }
                    }

                    if (filterOptions.size > 1) {
                        LazyRow(
                            contentPadding = PaddingValues(horizontal = 16.dp),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            items(filterOptions) { opt ->
                                val selected = opt == activeFilter
                                LiquidGlassPill(
                                    selected = selected,
                                    onClick = { activeFilter = opt }
                                ) {
                                    Text(
                                        text = opt,
                                        fontSize = 12.sp,
                                        fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
                                        color = if (selected) Color.White else ScoldColors.TextSecondary,
                                        modifier = Modifier.padding(horizontal = 14.dp, vertical = 7.dp)
                                    )
                                }
                            }
                        }
                    }
                }
            }

            // 6. Filmography Grid (All Movies & TV Series)
            when {
                profile.isLoading && filteredCredits.isEmpty() -> {
                    item(key = "filmography_skeleton") {
                        Column(
                            modifier = Modifier.padding(horizontal = 16.dp),
                            verticalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            repeat(2) {
                                Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                                    repeat(3) {
                                        ShimmerBox(
                                            modifier = Modifier
                                                .weight(1f)
                                                .aspectRatio(2f / 3f)
                                                .clip(RoundedCornerShape(16.dp))
                                        )
                                    }
                                }
                            }
                        }
                    }
                }

                filteredCredits.isEmpty() -> {
                    item(key = "filmography_empty") {
                        LiquidGlassPanel(
                            shape = RoundedCornerShape(22.dp),
                            cornerRadiusForSheen = 22.dp,
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 16.dp, vertical = 12.dp)
                        ) {
                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(24.dp),
                                horizontalAlignment = Alignment.CenterHorizontally,
                                verticalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Icon(
                                    Icons.Rounded.Movie,
                                    contentDescription = null,
                                    tint = ScoldColors.TextMuted,
                                    modifier = Modifier.size(32.dp)
                                )
                                Text(
                                    text = profile.error ?: "No credits matched this filter",
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = ScoldColors.TextSecondary,
                                    textAlign = TextAlign.Center
                                )
                            }
                        }
                    }
                }

                else -> {
                    val rows = filteredCredits.chunked(3)
                    items(rows.size, key = { idx -> "credit_row_$idx" }) { idx ->
                        val rowItems = rows[idx]
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 16.dp, vertical = 6.dp),
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            rowItems.forEach { credit ->
                                CastCreditCard(
                                    credit = credit,
                                    onClick = { onCreditClick(credit) },
                                    modifier = Modifier.weight(1f)
                                )
                            }
                            repeat(3 - rowItems.size) {
                                Spacer(Modifier.weight(1f))
                            }
                        }
                    }
                }
            }
        }

        // Scroll-aware floating Liquid Glass top bar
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

                AnimatedVisibility(
                    visible = scrolledPastHero,
                    enter = fadeIn(),
                    exit = fadeOut(),
                    modifier = Modifier
                        .weight(1f)
                        .padding(horizontal = 12.dp)
                ) {
                    Text(
                        text = profile.actor.name,
                        style = MaterialTheme.typography.titleMedium.copy(
                            fontWeight = FontWeight.Bold,
                            color = ScoldColors.TextPrimary
                        ),
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        textAlign = TextAlign.Center
                    )
                }

                Spacer(Modifier.size(40.dp))
            }
            if (profile.isLoading) {
                NonBlockingShimmerBar()
            }
        }
    }
}

@Composable
private fun CastStatTile(value: String, label: String, accent: Boolean = false) {
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(2.dp)
    ) {
        Text(
            text = value,
            fontSize = 15.sp,
            fontWeight = FontWeight.ExtraBold,
            color = if (accent) ScoldColors.CrimsonBright else ScoldColors.TextPrimary
        )
        Text(
            text = label,
            fontSize = 10.sp,
            fontWeight = FontWeight.Medium,
            color = ScoldColors.TextMuted
        )
    }
}

@Composable
private fun CastDivider() {
    Box(
        modifier = Modifier
            .width(0.8.dp)
            .height(26.dp)
            .background(ScoldColors.GlassBorder)
    )
}

@Composable
private fun CastCreditCard(
    credit: CastCredit,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val isPlayable = credit.matchedItem != null
    val isSeries = !credit.type.equals("Movie", ignoreCase = true)
    Column(
        modifier = modifier
            .clip(RoundedCornerShape(16.dp))
            .liquidClickable(pressedScale = 0.96f, haptic = true, onClick = onClick),
        verticalArrangement = Arrangement.spacedBy(5.dp)
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .aspectRatio(2f / 3f)
                .clip(RoundedCornerShape(16.dp))
                .background(ScoldColors.SurfaceElevated)
                .border(
                    width = if (isPlayable) 1.1.dp else 0.7.dp,
                    brush = if (isPlayable) {
                        Brush.linearGradient(
                            listOf(
                                ScoldColors.CrimsonBright.copy(alpha = 0.85f),
                                Color.White.copy(alpha = 0.25f)
                            )
                        )
                    } else ScoldColors.GlassEdgeBrush,
                    shape = RoundedCornerShape(16.dp)
                )
        ) {
            ScoldImage(
                url = credit.posterUrl ?: credit.matchedItem?.posterUrl,
                contentDescription = credit.title,
                contentScale = ContentScale.Crop,
                sizePx = 320,
                modifier = Modifier.fillMaxSize()
            )
            // Subtle bottom gradient for crisp badges
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(44.dp)
                    .align(Alignment.BottomCenter)
                    .background(
                        Brush.verticalGradient(listOf(Color.Transparent, Color(0xBB05060A)))
                    )
            )
            // Type badge
            Surface(
                shape = RoundedCornerShape(6.dp),
                color = Color(0xCC06080E),
                border = BorderStroke(0.5.dp, Color.White.copy(alpha = 0.18f)),
                modifier = Modifier
                    .align(Alignment.TopStart)
                    .padding(6.dp)
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 5.dp, vertical = 2.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(2.dp)
                ) {
                    Icon(
                        if (isSeries) Icons.Rounded.Tv else Icons.Rounded.Movie,
                        contentDescription = null,
                        tint = if (isSeries) ScoldColors.CrimsonBright else Color.White,
                        modifier = Modifier.size(9.dp)
                    )
                    Text(
                        text = if (isSeries) "TV" else "Film",
                        fontSize = 8.5.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color.White
                    )
                }
            }
            // Playable indicator badge
            if (isPlayable) {
                Box(
                    modifier = Modifier
                        .align(Alignment.TopEnd)
                        .padding(6.dp)
                        .size(22.dp)
                        .clip(CircleShape)
                        .background(ScoldColors.Crimson),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        Icons.Rounded.PlayArrow,
                        contentDescription = "Available to watch",
                        tint = Color.White,
                        modifier = Modifier.size(14.dp)
                    )
                }
            }
            // Year & rating row
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .align(Alignment.BottomStart)
                    .padding(horizontal = 6.dp, vertical = 5.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = credit.year?.toString().orEmpty(),
                    fontSize = 9.5.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = Color.White.copy(alpha = 0.90f)
                )
                credit.rating?.let { r ->
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(2.dp)
                    ) {
                        Icon(
                            Icons.Rounded.Star,
                            contentDescription = null,
                            tint = ScoldColors.Gold,
                            modifier = Modifier.size(9.dp)
                        )
                        Text(
                            text = r,
                            fontSize = 9.5.sp,
                            fontWeight = FontWeight.Bold,
                            color = ScoldColors.Gold
                        )
                    }
                }
            }
        }
        Text(
            text = credit.title,
            fontSize = 11.5.sp,
            fontWeight = FontWeight.SemiBold,
            color = ScoldColors.TextPrimary,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
        credit.character?.takeIf { it.isNotBlank() }?.let { ch ->
            Text(
                text = ch,
                fontSize = 10.sp,
                color = ScoldColors.TextMuted,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

@Composable
fun ActorPortraitImage(
    url: String?,
    name: String,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val initials = remember(name) {
        name.split(" ")
            .filter { it.isNotBlank() }
            .take(2)
            .joinToString("") { it.first().uppercaseChar().toString() }
            .ifBlank { "?" }
    }
    if (url.isNullOrBlank()) {
        InitialsPortraitFallback(initials = initials, modifier = modifier)
        return
    }
    val request = remember(url) {
        ImageRequest.Builder(context)
            .data(url)
            .crossfade(true)
            .allowHardware(true)
            .build()
    }
    SubcomposeAsyncImage(
        model = request,
        contentDescription = name,
        contentScale = ContentScale.Crop,
        modifier = modifier,
        loading = { InitialsPortraitFallback(initials = initials, modifier = Modifier.fillMaxSize()) },
        error = { InitialsPortraitFallback(initials = initials, modifier = Modifier.fillMaxSize()) }
    )
}

@Composable
private fun InitialsPortraitFallback(initials: String, modifier: Modifier = Modifier) {
    Box(
        modifier = modifier.background(
            Brush.linearGradient(
                listOf(
                    ScoldColors.SurfaceBright,
                    ScoldColors.Crimson.copy(alpha = 0.25f)
                )
            )
        ),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = initials,
            fontSize = 20.sp,
            fontWeight = FontWeight.ExtraBold,
            color = Color.White.copy(alpha = 0.88f)
        )
    }
}
