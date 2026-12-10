package com.nuvio.app.features.home.components

import androidx.compose.foundation.background
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.material.icons.rounded.Add
import androidx.compose.runtime.getValue
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.key
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import coil3.compose.AsyncImage
import com.nuvio.app.core.ui.AppleTvStyle
import com.nuvio.app.core.ui.ScreenActivityEffect
import com.nuvio.app.features.home.MetaPreview
import kotlinx.coroutines.delay
import nuvio.composeapp.generated.resources.Res
import nuvio.composeapp.generated.resources.home_view_details
import org.jetbrains.compose.resources.stringResource

private const val APPLE_TV_HERO_AUTO_ADVANCE_MS = 7_000L
private const val APPLE_TV_HERO_HEIGHT_FRACTION = 0.62f
private val AppleTvHeroMinHeight = 460.dp
private val AppleTvHeroMaxHeight = 720.dp

/**
 * iOS only home hero modelled on the Apple TV app (iOS 26): a full-bleed,
 * swipeable carousel. Everything is centered at the bottom: title logo, a
 * genre line with an age badge, a white capsule button with a round glass
 * "more" button next to it, and page dots where the active one is a pill.
 */
@Composable
internal fun AppleTvHomeHero(
    items: List<MetaPreview>,
    viewportHeight: Dp,
    modifier: Modifier = Modifier,
    onItemClick: ((MetaPreview) -> Unit)? = null,
    onItemMoreClick: ((MetaPreview) -> Unit)? = null,
) {
    if (items.isEmpty()) return

    val looping = items.size > 1
    val pagerState = key(items.size) {
        rememberPagerState(
            initialPage = if (looping) {
                Int.MAX_VALUE / 2 - (Int.MAX_VALUE / 2) % items.size
            } else {
                0
            },
            pageCount = { if (looping) Int.MAX_VALUE else 1 },
        )
    }

    ScreenActivityEffect(pagerState.settledPage, items.size) { active ->
        if (!active || !looping) return@ScreenActivityEffect
        delay(APPLE_TV_HERO_AUTO_ADVANCE_MS)
        while (pagerState.isScrollInProgress) delay(100L)
        pagerState.animateScrollToPage(pagerState.currentPage + 1)
    }

    val heroHeight = (viewportHeight * APPLE_TV_HERO_HEIGHT_FRACTION)
        .coerceIn(AppleTvHeroMinHeight, AppleTvHeroMaxHeight)

    Box(
        modifier = modifier
            .fillMaxWidth()
            .height(heroHeight)
            .background(AppleTvStyle.background),
    ) {
        HorizontalPager(
            state = pagerState,
            modifier = Modifier.fillMaxSize(),
            key = { page -> page },
        ) { page ->
            val item = items[page % items.size]
            AppleTvHeroPage(
                item = item,
                onClick = onItemClick?.let { click -> { click(item) } },
                onMoreClick = onItemMoreClick?.let { click -> { click(item) } },
            )
        }

        if (looping) {
            AppleTvPageDots(
                count = items.size,
                selected = pagerState.currentPage % items.size,
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .padding(bottom = 22.dp),
            )
        }
    }
}

@Composable
private fun AppleTvHeroPage(
    item: MetaPreview,
    onClick: (() -> Unit)?,
    onMoreClick: (() -> Unit)?,
) {
    Box(modifier = Modifier.fillMaxSize()) {
        AsyncImage(
            model = item.banner ?: item.landscapePoster ?: item.poster,
            contentDescription = item.name,
            modifier = Modifier.fillMaxSize(),
            contentScale = ContentScale.Crop,
            alignment = Alignment.TopCenter,
        )

        // Light scrim up top for the status bar, heavier at the bottom so the
        // centered content stays readable and the hero melts into the shelves.
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    Brush.verticalGradient(
                        0f to Color.Black.copy(alpha = 0.25f),
                        0.14f to Color.Transparent,
                        0.45f to Color.Transparent,
                        0.75f to Color.Black.copy(alpha = 0.55f),
                        1f to AppleTvStyle.background,
                    ),
                ),
        )

        Column(
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .fillMaxWidth()
                .padding(horizontal = AppleTvStyle.screenHorizontal)
                .padding(bottom = 52.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            if (!item.logo.isNullOrBlank()) {
                AsyncImage(
                    model = item.logo,
                    contentDescription = item.name,
                    modifier = Modifier
                        .fillMaxWidth(0.68f)
                        .heightIn(max = 96.dp),
                    contentScale = ContentScale.Fit,
                    alignment = Alignment.BottomCenter,
                )
            } else {
                Text(
                    text = item.name,
                    style = AppleTvStyle.title1,
                    color = AppleTvStyle.label,
                    textAlign = TextAlign.Center,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis,
                )
            }

            AppleTvHeroMetaLine(item)

            Row(
                modifier = Modifier.padding(top = 6.dp),
                horizontalArrangement = Arrangement.spacedBy(12.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                AppleTvPillButton(
                    text = stringResource(Res.string.home_view_details),
                    onClick = onClick,
                    modifier = Modifier.widthIn(min = 160.dp),
                )
                if (onMoreClick != null) {
                    AppleTvGlassCircleButton(
                        icon = Icons.Rounded.Add,
                        contentDescription = item.name,
                        onClick = onMoreClick,
                    )
                }
            }
        }
    }
}

@Composable
private fun AppleTvHeroMetaLine(item: MetaPreview) {
    val genres = item.genres.take(2)
    val rating = item.ageRating?.takeIf { it.isNotBlank() }
    if (genres.isEmpty() && rating == null) return
    Row(
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        if (genres.isNotEmpty()) {
            Text(
                text = genres.joinToString(" · "),
                style = AppleTvStyle.subheadline.copy(fontWeight = FontWeight.Medium),
                color = AppleTvStyle.label.copy(alpha = 0.85f),
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
        }
        if (rating != null) {
            AppleTvRatingBadge(rating)
        }
    }
}

/** Outlined age rating badge, like the "16" next to the genres. */
@Composable
internal fun AppleTvRatingBadge(text: String) {
    Text(
        text = text,
        modifier = Modifier
            .border(1.dp, AppleTvStyle.label.copy(alpha = 0.85f), RoundedCornerShape(4.dp))
            .padding(horizontal = 4.dp, vertical = 1.dp),
        style = AppleTvStyle.caption2.copy(fontWeight = FontWeight.Bold),
        color = AppleTvStyle.label.copy(alpha = 0.85f),
        maxLines = 1,
    )
}

/** White capsule with a play glyph, the primary hero action. */
@Composable
internal fun AppleTvPillButton(
    text: String,
    onClick: (() -> Unit)?,
    modifier: Modifier = Modifier,
) {
    Row(
        modifier = modifier
            .height(48.dp)
            .clip(CircleShape)
            .background(AppleTvStyle.playButtonBackground)
            .then(
                if (onClick != null) {
                    Modifier.clickable(role = Role.Button, onClick = onClick)
                } else {
                    Modifier
                },
            )
            .padding(horizontal = 26.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(8.dp, Alignment.CenterHorizontally),
    ) {
        Icon(
            imageVector = Icons.Rounded.PlayArrow,
            contentDescription = null,
            tint = AppleTvStyle.playButtonForeground,
            modifier = Modifier.size(24.dp),
        )
        Text(
            text = text,
            style = AppleTvStyle.headline.copy(fontWeight = FontWeight.Bold),
            color = AppleTvStyle.playButtonForeground,
            maxLines = 1,
        )
    }
}

/**
 * Round translucent button. Compose cannot blur what is behind it on iOS
 * without a native view, so this approximates Liquid Glass with a tinted
 * fill and a hairline rim.
 */
@Composable
internal fun AppleTvGlassCircleButton(
    icon: ImageVector,
    contentDescription: String?,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Box(
        modifier = modifier
            .size(48.dp)
            .clip(CircleShape)
            .background(Color.Black.copy(alpha = 0.35f))
            .background(AppleTvStyle.glassFill)
            .border(0.5.dp, Color.White.copy(alpha = 0.22f), CircleShape)
            .clickable(role = Role.Button, onClick = onClick),
        contentAlignment = Alignment.Center,
    ) {
        Icon(
            imageVector = icon,
            contentDescription = contentDescription,
            tint = AppleTvStyle.label,
            modifier = Modifier.size(26.dp),
        )
    }
}

/** Page dots where the selected page is drawn as a wider capsule. */
@Composable
private fun AppleTvPageDots(
    count: Int,
    selected: Int,
    modifier: Modifier = Modifier,
) {
    val visible = count.coerceAtMost(MAX_DOTS)
    Row(
        modifier = modifier,
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        repeat(visible) { index ->
            val isSelected = index == selected % visible
            val width by animateDpAsState(if (isSelected) 24.dp else 7.dp, label = "dotWidth")
            Box(
                modifier = Modifier
                    .width(width)
                    .height(7.dp)
                    .clip(CircleShape)
                    .background(
                        if (isSelected) {
                            AppleTvStyle.label.copy(alpha = 0.9f)
                        } else {
                            AppleTvStyle.label.copy(alpha = 0.35f)
                        },
                    ),
            )
        }
    }
}

private const val MAX_DOTS = 10
