package com.nuvio.app.features.home.components

import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.MoreHoriz
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.blur
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import coil3.compose.AsyncImage
import com.nuvio.app.core.ui.AppleTvStyle

private val AppleTvCwCardWidth = 280.dp
private const val APPLE_TV_CW_ASPECT = 1.42f
private val AppleTvCwCorner = 16.dp

/**
 * Apple TV "Up Next" card: large artwork with the title logo on top, and a
 * bottom row inside the card with a play glyph, a short progress bar, the
 * episode or time-left text and a "more" button.
 *
 * Purely presentational. The caller resolves artwork and texts so the
 * existing continue watching rules (thumbnails, blur, badges) still apply.
 */
@OptIn(ExperimentalFoundationApi::class)
@Composable
internal fun AppleTvContinueWatchingCard(
    title: String,
    artworkModel: Any?,
    logoUrl: String?,
    blurArtwork: Boolean,
    progressFraction: Float,
    detailText: String,
    badgeText: String?,
    onClick: (() -> Unit)?,
    onLongClick: (() -> Unit)?,
    modifier: Modifier = Modifier,
) {
    val shape = RoundedCornerShape(AppleTvCwCorner)
    Box(
        modifier = modifier
            .width(AppleTvCwCardWidth)
            .aspectRatio(APPLE_TV_CW_ASPECT)
            .clip(shape)
            .background(AppleTvStyle.secondaryBackground)
            .border(0.5.dp, Color.White.copy(alpha = 0.10f), shape)
            .combinedClickable(
                enabled = onClick != null || onLongClick != null,
                role = Role.Button,
                onClick = { onClick?.invoke() },
                onLongClick = onLongClick,
            ),
    ) {
        AsyncImage(
            model = artworkModel,
            contentDescription = title,
            modifier = Modifier
                .fillMaxSize()
                .then(if (blurArtwork) Modifier.blur(18.dp) else Modifier),
            contentScale = ContentScale.Crop,
        )

        // Soft fade so the logo and the bottom row stay legible on bright art.
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    Brush.verticalGradient(
                        0f to Color.Transparent,
                        0.45f to Color.Transparent,
                        1f to Color.Black.copy(alpha = 0.78f),
                    ),
                ),
        )

        if (!logoUrl.isNullOrBlank()) {
            AsyncImage(
                model = logoUrl,
                contentDescription = null,
                modifier = Modifier
                    .align(Alignment.Center)
                    .fillMaxWidth(0.62f)
                    .heightIn(max = 64.dp),
                contentScale = ContentScale.Fit,
            )
        } else {
            Text(
                text = title,
                modifier = Modifier
                    .align(Alignment.Center)
                    .padding(horizontal = 16.dp),
                style = AppleTvStyle.title3.copy(fontWeight = FontWeight.Bold),
                color = AppleTvStyle.label,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis,
            )
        }

        if (!badgeText.isNullOrBlank()) {
            Text(
                text = badgeText,
                modifier = Modifier
                    .align(Alignment.TopStart)
                    .padding(10.dp)
                    .clip(CircleShape)
                    .background(Color.Black.copy(alpha = 0.45f))
                    .border(0.5.dp, Color.White.copy(alpha = 0.2f), CircleShape)
                    .padding(horizontal = 10.dp, vertical = 4.dp),
                style = AppleTvStyle.footnote.copy(fontWeight = FontWeight.SemiBold),
                color = AppleTvStyle.label,
                maxLines = 1,
            )
        }

        Row(
            modifier = Modifier
                .align(Alignment.BottomStart)
                .fillMaxWidth()
                .padding(start = 12.dp, end = 4.dp, bottom = 6.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            Icon(
                imageVector = Icons.Rounded.PlayArrow,
                contentDescription = null,
                tint = AppleTvStyle.label,
                modifier = Modifier.size(18.dp),
            )
            if (progressFraction > 0f) {
                AppleTvMiniProgress(progressFraction)
            }
            Text(
                text = detailText,
                modifier = Modifier.weight(1f),
                style = AppleTvStyle.subheadline.copy(fontWeight = FontWeight.Medium),
                color = AppleTvStyle.label.copy(alpha = 0.85f),
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
            if (onLongClick != null) {
                Box(
                    modifier = Modifier
                        .size(36.dp)
                        .clip(CircleShape)
                        .clickable(role = Role.Button, onClick = onLongClick),
                    contentAlignment = Alignment.Center,
                ) {
                    Icon(
                        imageVector = Icons.Rounded.MoreHoriz,
                        contentDescription = null,
                        tint = AppleTvStyle.label.copy(alpha = 0.85f),
                        modifier = Modifier.size(22.dp),
                    )
                }
            }
        }
    }
}

@Composable
private fun AppleTvMiniProgress(fraction: Float) {
    Box(
        modifier = Modifier
            .width(28.dp)
            .height(4.dp)
            .clip(CircleShape)
            .background(Color.White.copy(alpha = 0.3f)),
    ) {
        Box(
            modifier = Modifier
                .fillMaxHeight()
                .fillMaxWidth(fraction.coerceIn(0.05f, 1f))
                .clip(CircleShape)
                .background(AppleTvStyle.label),
        )
    }
}
