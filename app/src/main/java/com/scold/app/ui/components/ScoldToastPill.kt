package com.scold.app.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Notifications
import androidx.compose.material3.Icon
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.scold.app.ui.theme.ScoldColors

object ToastPillRegistry {
    val styles = listOf(
        "Classic Glass",
        "Dynamic Island",
        "Minimal Flat",
        "Glow Border",
        "Pill Outline",
        "Neon Edge",
        "Floating Card",
        "Capsule Accent",
        "Compact Dot",
        "Aurora Blur"
    )
}

/**
 * Shared popup toast pill used everywhere in Scold AND in the Settings live preview.
 */
@Composable
fun ScoldToastPill(
    message: String,
    style: String,
    modifier: Modifier = Modifier
) {
    val accent = ScoldColors.CrimsonBright
    val accentEnd = ScoldColors.AccentEnd
    val textPrimary = ScoldColors.TextPrimary
    val bgElevated = ScoldColors.SurfaceElevated

    when (style) {
        "Dynamic Island" -> {
            Box(
                modifier = modifier.unifiedGlassSurface(
                    shape = CircleShape,
                    cornerRadiusForSheen = 28.dp,
                    elevated = true,
                    preferRefraction = true,
                    surfaceAlphaOverride = 0.88f,
                    borderWidth = 0.9.dp,
                    fallbackFillBrush = Brush.verticalGradient(listOf(Color(0xF008090C), Color(0xF5050608))),
                    fallbackBorderBrush = Brush.verticalGradient(listOf(Color.White.copy(alpha = 0.24f), Color.White.copy(alpha = 0.08f)))
                )
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 18.dp, vertical = 11.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .size(20.dp)
                            .clip(CircleShape)
                            .background(accent.copy(alpha = 0.22f)),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.CheckCircle,
                            contentDescription = null,
                            tint = accent,
                            modifier = Modifier.size(13.dp)
                        )
                    }
                    Text(
                        text = message,
                        color = Color.White,
                        fontSize = 12.5.sp,
                        fontWeight = FontWeight.SemiBold,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }
        }
        "Minimal Flat" -> {
            Box(
                modifier = modifier
                    .unifiedGlassSurface(
                        shape = RoundedCornerShape(12.dp),
                        cornerRadiusForSheen = 12.dp,
                        elevated = false,
                        preferRefraction = false,
                        surfaceAlphaOverride = 0.82f,
                        fallbackFillBrush = Brush.verticalGradient(listOf(bgElevated, bgElevated))
                    )
                    .padding(horizontal = 16.dp, vertical = 10.dp)
            ) {
                Text(
                    text = message,
                    color = textPrimary,
                    fontSize = 12.5.sp,
                    fontWeight = FontWeight.Medium,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }
        "Glow Border" -> {
            Box(
                modifier = modifier
                    .adaptiveShadow(elevation = 14.dp, shape = CircleShape, ambientAlpha = 0.55f)
                    .clip(CircleShape)
                    .background(Color(0xEE101218), CircleShape)
                    .border(
                        1.4.dp,
                        Brush.horizontalGradient(listOf(accent, accentEnd, accent)),
                        CircleShape
                    )
                    .padding(horizontal = 18.dp, vertical = 11.dp)
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(9.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .size(7.dp)
                            .clip(CircleShape)
                            .background(Brush.horizontalGradient(listOf(accent, accentEnd)))
                    )
                    Text(
                        text = message,
                        color = Color.White,
                        fontSize = 12.5.sp,
                        fontWeight = FontWeight.SemiBold,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }
        }
        "Pill Outline" -> {
            Box(
                modifier = modifier
                    .clip(CircleShape)
                    .background(Color.Black.copy(alpha = 0.48f), CircleShape)
                    .border(1.2.dp, Color.White.copy(alpha = 0.65f), CircleShape)
                    .padding(horizontal = 18.dp, vertical = 10.dp)
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Icon(
                        Icons.Rounded.Notifications,
                        contentDescription = null,
                        tint = Color.White,
                        modifier = Modifier.size(14.dp)
                    )
                    Text(
                        text = message,
                        color = Color.White,
                        fontSize = 12.5.sp,
                        fontWeight = FontWeight.SemiBold,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }
        }
        "Neon Edge" -> {
            Box(
                modifier = modifier
                    .clip(RoundedCornerShape(14.dp))
                    .background(Color(0xF00B0D12), RoundedCornerShape(14.dp))
                    .border(1.3.dp, Color(0xFF22D3EE).copy(alpha = 0.85f), RoundedCornerShape(14.dp))
                    .padding(horizontal = 16.dp, vertical = 10.dp)
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(9.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .width(3.dp)
                            .height(16.dp)
                            .clip(CircleShape)
                            .background(Color(0xFF22D3EE))
                    )
                    Text(
                        text = message,
                        color = Color.White,
                        fontSize = 12.5.sp,
                        fontWeight = FontWeight.SemiBold,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }
        }
        "Floating Card" -> {
            Surface(
                shape = RoundedCornerShape(20.dp),
                color = bgElevated.copy(alpha = 0.96f),
                border = BorderStroke(0.9.dp, ScoldColors.Border),
                shadowElevation = 12.dp,
                modifier = modifier
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 16.dp, vertical = 12.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .size(28.dp)
                            .clip(RoundedCornerShape(9.dp))
                            .background(ScoldColors.AccentBrush),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            Icons.Rounded.AutoAwesome,
                            contentDescription = null,
                            tint = Color.White,
                            modifier = Modifier.size(15.dp)
                        )
                    }
                    Text(
                        text = message,
                        color = textPrimary,
                        fontSize = 12.5.sp,
                        fontWeight = FontWeight.SemiBold,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }
        }
        "Capsule Accent" -> {
            Box(
                modifier = modifier
                    .clip(CircleShape)
                    .background(
                        Brush.horizontalGradient(listOf(accent, accentEnd)),
                        CircleShape
                    )
                    .padding(horizontal = 18.dp, vertical = 10.dp)
            ) {
                Text(
                    text = message,
                    color = Color.White,
                    fontSize = 12.5.sp,
                    fontWeight = FontWeight.Bold,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }
        "Compact Dot" -> {
            Box(
                modifier = modifier
                    .clip(CircleShape)
                    .background(Color(0xE614161B), CircleShape)
                    .border(0.7.dp, Color.White.copy(alpha = 0.14f), CircleShape)
                    .padding(horizontal = 13.dp, vertical = 7.dp)
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(7.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .size(6.dp)
                            .clip(CircleShape)
                            .background(accent)
                    )
                    Text(
                        text = message,
                        color = Color.White,
                        fontSize = 11.5.sp,
                        fontWeight = FontWeight.Medium,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }
        }
        "Aurora Blur" -> {
            Box(
                modifier = modifier
                    .clip(CircleShape)
                    .background(
                        Brush.linearGradient(
                            listOf(
                                accent.copy(alpha = 0.34f),
                                Color(0xEE111521),
                                Color(0xFF38BDF8).copy(alpha = 0.28f)
                            )
                        ),
                        CircleShape
                    )
                    .border(1.dp, Color.White.copy(alpha = 0.30f), CircleShape)
                    .padding(horizontal = 18.dp, vertical = 11.dp)
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(9.dp)
                ) {
                    Icon(
                        Icons.Rounded.AutoAwesome,
                        contentDescription = null,
                        tint = Color.White,
                        modifier = Modifier.size(14.dp)
                    )
                    Text(
                        text = message,
                        color = Color.White,
                        fontSize = 12.5.sp,
                        fontWeight = FontWeight.SemiBold,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }
        }
        else -> { // Classic Glass
            Box(
                modifier = modifier
                    .clip(CircleShape)
                    .background(bgElevated.copy(alpha = 0.96f), CircleShape)
                    .border(0.9.dp, ScoldColors.GlassPearlHighlight.copy(alpha = 0.28f), CircleShape)
                    .padding(horizontal = 18.dp, vertical = 12.dp)
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .size(7.dp)
                            .clip(CircleShape)
                            .background(ScoldColors.AccentBrush)
                    )
                    Text(
                        text = message,
                        color = textPrimary,
                        fontSize = 13.sp,
                        fontWeight = FontWeight.Medium,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }
        }
    }
}
