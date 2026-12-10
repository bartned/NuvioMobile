package com.nuvio.app.features.home.components

import androidx.compose.foundation.background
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
private const val APPLE_TV_HERO_HEIGHT_FRACTION = 0.68f
private val AppleTvHeroMinHeight = 420.dp
private val AppleTvHeroMaxHeight = 640.dp

/**
 * iOS only home hero modelled on the Apple TV app: a full-bleed, swipeable
 * carousel with the title logo, a short metadata line and a white pill button
 * anchored bottom-left, plus page dots bottom-right.
 */
@Composable
internal fun AppleTvHomeHero(
    items: List<MetaPreview>,
    viewportHeight: Dp,
    modifier: Modifier = Modifier,
    onItemClick: ((MetaPreview) -> Unit)? = null,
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
            )
        }

        if (looping) {
            AppleTvPageDots(
                count = items.size,
                selected = pagerState.currentPage % items.size,
                modifier = Modifier
                    .align(Alignment.BottomEnd)
                    .padding(end = AppleTvStyle.screenHorizontal, bottom = 30.dp),
            )
        }
    }
}

@Composable
private fun AppleTvHeroPage(
    item: MetaPreview,
    onClick: (() -> Unit)?,
) {
    Box(modifier = Modifier.fillMaxSize()) {
        AsyncImage(
            model = item.banner ?: item.landscapePoster ?: item.poster,
            contentDescription = item.name,
            modifier = Modifier.fillMaxSize(),
            contentScale = ContentScale.Crop,
            alignment = Alignment.TopCenter,
        )

        // Top scrim keeps the status bar readable, bottom scrim blends into the shelves.
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    Brush.verticalGradient(
                        0f to Color.Black.copy(alpha = 0.35f),
                        0.18f to Color.Transparent,
                        0.50f to Color.Transparent,
                        0.82f to Color.Black.copy(alpha = 0.72f),
                        1f to AppleTvStyle.background,
                    ),
                ),
        )

        Column(
            modifier = Modifier
                .align(Alignment.BottomStart)
                .fillMaxWidth()
                .padding(horizontal = AppleTvStyle.screenHorizontal)
                .padding(bottom = 22.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            if (!item.logo.isNullOrBlank()) {
                AsyncImage(
                    model = item.logo,
                    contentDescription = item.name,
                    modifier = Modifier
                        .fillMaxWidth(0.62f)
                        .heightIn(max = 84.dp),
                    contentScale = ContentScale.Fit,
                    alignment = Alignment.BottomStart,
                )
            } else {
                Text(
                    text = item.name,
                    style = AppleTvStyle.title1,
                    color = AppleTvStyle.label,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis,
                )
            }

            val metaLine = heroMetaLine(item)
            if (metaLine.isNotEmpty()) {
                Text(
                    text = metaLine,
                    style = AppleTvStyle.footnote.copy(fontWeight = FontWeight.Medium),
                    color = AppleTvStyle.secondaryLabel,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            }

            Spacer(modifier = Modifier.height(2.dp))

            AppleTvPillButton(
                text = stringResource(Res.string.home_view_details),
                onClick = onClick,
            )
        }
    }
}

@Composable
internal fun AppleTvPillButton(
    text: String,
    onClick: (() -> Unit)?,
    modifier: Modifier = Modifier,
) {
    Row(
        modifier = modifier
            .clip(RoundedCornerShape(12.dp))
            .background(AppleTvStyle.playButtonBackground)
            .then(
                if (onClick != null) {
                    Modifier.clickable(role = Role.Button, onClick = onClick)
                } else {
                    Modifier
                },
            )
            .padding(horizontal = 22.dp, vertical = 11.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(6.dp),
    ) {
        Icon(
            imageVector = Icons.Rounded.PlayArrow,
            contentDescription = null,
            tint = AppleTvStyle.playButtonForeground,
            modifier = Modifier.size(20.dp),
        )
        Text(
            text = text,
            style = AppleTvStyle.headline,
            color = AppleTvStyle.playButtonForeground,
            maxLines = 1,
        )
    }
}

@Composable
private fun AppleTvPageDots(
    count: Int,
    selected: Int,
    modifier: Modifier = Modifier,
) {
    Row(
        modifier = modifier,
        horizontalArrangement = Arrangement.spacedBy(6.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        repeat(count.coerceAtMost(MAX_DOTS)) { index ->
            Box(
                modifier = Modifier
                    .size(6.dp)
                    .clip(CircleShape)
                    .background(
                        if (index == selected % MAX_DOTS) {
                            AppleTvStyle.label
                        } else {
                            AppleTvStyle.tertiaryLabel
                        },
                    ),
            )
        }
    }
}

private const val MAX_DOTS = 10

private fun heroMetaLine(item: MetaPreview): String =
    buildList {
        item.genres.firstOrNull()?.let(::add)
        item.releaseInfo?.takeIf { it.isNotBlank() }?.let(::add)
        item.ageRating?.takeIf { it.isNotBlank() }?.let(::add)
    }.joinToString(" · ")
