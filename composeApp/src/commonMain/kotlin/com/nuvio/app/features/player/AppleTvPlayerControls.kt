package com.nuvio.app.features.player

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsDraggedAsState
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.WindowInsetsSides
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.only
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeContent
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.OpenInNew
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Forward10
import androidx.compose.material.icons.rounded.Groups
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.LockOpen
import androidx.compose.material.icons.rounded.Replay10
import androidx.compose.material.icons.rounded.Speed
import androidx.compose.material.icons.rounded.SwapHoriz
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.painter.Painter
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import com.nuvio.app.core.i18n.localizedEpisodeTitle
import com.nuvio.app.core.ui.AppIconResource
import com.nuvio.app.core.ui.AppleTvStyle
import com.nuvio.app.core.ui.NuvioLoadingIndicator
import com.nuvio.app.core.ui.appIconPainter
import nuvio.composeapp.generated.resources.*
import org.jetbrains.compose.resources.stringResource

private val GlassFill = Color(0xFF2A2A2C).copy(alpha = 0.72f)
private val GlassRim = Color.White.copy(alpha = 0.14f)
private val ControlTint = Color.White

/**
 * iOS only playback controls modelled on the Apple TV app player:
 * round glass buttons, a large centered play/pause flanked by 10 second
 * skips, a thin white timeline with elapsed and remaining time, and text
 * pills along the bottom.
 *
 * AirPlay, Picture in Picture and the volume slider from the Apple player are
 * left out on purpose: Nuvio plays through MPV, so there is no AVPlayer to
 * hand those features to.
 */
@Composable
internal fun AppleTvPlayerControls(
    title: String,
    seasonNumber: Int?,
    episodeNumber: Int?,
    episodeTitle: String?,
    playbackSnapshot: PlayerPlaybackSnapshot,
    displayedPositionMs: Long,
    isLocked: Boolean,
    hideDetails: Boolean,
    showPlaybackControls: Boolean,
    parentalWarnings: List<ParentalWarning>,
    showParentalGuide: Boolean,
    onParentalGuideAnimationComplete: () -> Unit,
    chapters: List<PlayerChapter>,
    horizontalSafePadding: Dp,
    onInteraction: () -> Unit,
    onBack: () -> Unit,
    onLockToggle: () -> Unit,
    onPartyClick: (() -> Unit)?,
    partyActive: Boolean,
    onSwitchEngineClick: (() -> Unit)?,
    onTogglePlayback: () -> Unit,
    onSeekBack: () -> Unit,
    onSeekForward: () -> Unit,
    onScrubChange: (Long) -> Unit,
    onScrubFinished: (Long) -> Unit,
    onResizeModeClick: () -> Unit,
    onSpeedClick: () -> Unit,
    onSubtitleClick: () -> Unit,
    onAudioClick: () -> Unit,
    onStreamInfoClick: () -> Unit,
    onSourcesClick: (() -> Unit)?,
    onEpisodesClick: (() -> Unit)?,
    onChaptersClick: (() -> Unit)?,
    onNextEpisodeClick: (() -> Unit)?,
    onVideoSettingsClick: (() -> Unit)?,
    onOpenInExternalPlayer: (() -> Unit)?,
    onSubmitIntroClick: (() -> Unit)?,
    modifier: Modifier = Modifier,
) {
    val interact: (() -> Unit) -> () -> Unit = { action -> { onInteraction(); action() } }

    Box(modifier = modifier.fillMaxSize()) {
        // Even dim over the video, like the Apple player, instead of strong edge gradients.
        if (showPlaybackControls) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(
                        Brush.verticalGradient(
                            0f to Color.Black.copy(alpha = 0.55f),
                            0.3f to Color.Black.copy(alpha = 0.35f),
                            0.7f to Color.Black.copy(alpha = 0.35f),
                            1f to Color.Black.copy(alpha = 0.65f),
                        ),
                    ),
            )
        }

        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = horizontalSafePadding)
                .windowInsetsPadding(WindowInsets.safeContent.only(WindowInsetsSides.Vertical))
                .padding(horizontal = 24.dp, vertical = 12.dp),
        ) {
            ParentalGuideOverlay(
                warnings = parentalWarnings,
                isVisible = showParentalGuide,
                onAnimationComplete = onParentalGuideAnimationComplete,
                contentPadding = PaddingValues(top = 64.dp),
                modifier = Modifier.align(Alignment.TopStart),
            )

            if (!showPlaybackControls) return@Box

            // Top left: close, then a capsule with secondary actions.
            Row(
                modifier = Modifier.align(Alignment.TopStart),
                horizontalArrangement = Arrangement.spacedBy(10.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                GlassCircle(
                    size = 44.dp,
                    onClick = onBack,
                ) {
                    GlassIcon(Icons.Rounded.Close, stringResource(Res.string.compose_player_close), 22.dp)
                }
                GlassCapsule {
                    CapsuleIconButton(
                        icon = if (isLocked) Icons.Rounded.LockOpen else Icons.Rounded.Lock,
                        description = stringResource(
                            if (isLocked) Res.string.compose_player_unlock_controls else Res.string.compose_player_lock_controls,
                        ),
                        onClick = interact(onLockToggle),
                    )
                    CapsuleIconButton(
                        painter = appIconPainter(AppIconResource.PlayerAspectRatio),
                        description = stringResource(Res.string.compose_player_resize_fit),
                        onClick = interact(onResizeModeClick),
                    )
                    if (onPartyClick != null) {
                        CapsuleIconButton(
                            icon = Icons.Rounded.Groups,
                            description = stringResource(Res.string.party_title),
                            onClick = interact(onPartyClick),
                            tint = if (partyActive) Color(0xFF64A8FF) else ControlTint,
                        )
                    }
                    if (onSwitchEngineClick != null) {
                        CapsuleIconButton(
                            icon = Icons.Rounded.SwapHoriz,
                            description = stringResource(Res.string.cd_switch_player_engine),
                            onClick = interact(onSwitchEngineClick),
                        )
                    }
                    if (onOpenInExternalPlayer != null) {
                        CapsuleIconButton(
                            icon = Icons.AutoMirrored.Rounded.OpenInNew,
                            description = stringResource(Res.string.streams_open_external_player),
                            onClick = interact(onOpenInExternalPlayer),
                        )
                    }
                }
            }

            // Center: skip back, play/pause, skip forward.
            CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Ltr) {
                Row(
                    modifier = Modifier.align(Alignment.Center),
                    horizontalArrangement = Arrangement.spacedBy(64.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    GlassCircle(size = 64.dp, onClick = interact(onSeekBack)) {
                        GlassIcon(Icons.Rounded.Replay10, stringResource(Res.string.compose_player_seek_back_10), 36.dp)
                    }
                    GlassCircle(size = 92.dp, onClick = interact(onTogglePlayback)) {
                        if (playbackSnapshot.isLoading) {
                            NuvioLoadingIndicator(modifier = Modifier.size(44.dp))
                        } else {
                            Icon(
                                painter = appIconPainter(
                                    if (playbackSnapshot.isPlaying) AppIconResource.PlayerPause else AppIconResource.PlayerPlay,
                                ),
                                contentDescription = stringResource(
                                    if (playbackSnapshot.isPlaying) Res.string.compose_action_pause else Res.string.detail_btn_play,
                                ),
                                tint = ControlTint,
                                modifier = Modifier.size(44.dp),
                            )
                        }
                    }
                    GlassCircle(size = 64.dp, onClick = interact(onSeekForward)) {
                        GlassIcon(Icons.Rounded.Forward10, stringResource(Res.string.compose_player_seek_forward_10), 36.dp)
                    }
                }
            }

            // Bottom: title and track capsule, timeline, pills.
            Column(
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                Row(verticalAlignment = Alignment.Bottom) {
                    Column(modifier = Modifier.weight(1f)) {
                        if (!hideDetails) {
                            Text(
                                text = title,
                                style = AppleTvStyle.headline,
                                color = ControlTint,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                            )
                            if (seasonNumber != null && episodeNumber != null) {
                                val code = stringResource(Res.string.compose_player_episode_code_full, seasonNumber, episodeNumber)
                                val name = localizedEpisodeTitle(episodeTitle, episodeNumber)
                                Text(
                                    text = if (name.isNullOrBlank()) code else "$code · $name",
                                    style = AppleTvStyle.footnote,
                                    color = ControlTint.copy(alpha = 0.7f),
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                )
                            }
                        }
                        PlayerChapterTitle(chapters = chapters, positionMs = displayedPositionMs)
                    }
                    GlassCapsule {
                        CapsuleIconButton(
                            icon = Icons.Rounded.Speed,
                            description = stringResource(Res.string.compose_player_speed),
                            onClick = interact(onSpeedClick),
                        )
                        CapsuleIconButton(
                            painter = appIconPainter(AppIconResource.PlayerSubtitles),
                            description = stringResource(Res.string.compose_player_subtitles),
                            onClick = interact(onSubtitleClick),
                        )
                        CapsuleIconButton(
                            painter = appIconPainter(AppIconResource.PlayerAudioFilled),
                            description = stringResource(Res.string.compose_player_audio),
                            onClick = interact(onAudioClick),
                        )
                    }
                }

                AppleTvTimelineRow(
                    snapshot = playbackSnapshot,
                    displayedPositionMs = displayedPositionMs,
                    onScrubChange = onScrubChange,
                    onScrubFinished = {
                        onInteraction()
                        onScrubFinished(it)
                    },
                )

                Row(
                    modifier = Modifier.horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    TextPill(stringResource(Res.string.cd_stream_info), interact(onStreamInfoClick))
                    onNextEpisodeClick?.let { TextPill(stringResource(Res.string.player_next_episode), interact(it)) }
                    onEpisodesClick?.let { TextPill(stringResource(Res.string.compose_player_episodes), interact(it)) }
                    onSourcesClick?.let { TextPill(stringResource(Res.string.compose_player_sources), interact(it)) }
                    onChaptersClick?.let { TextPill(stringResource(Res.string.compose_player_chapters), interact(it)) }
                    onVideoSettingsClick?.let { TextPill(stringResource(Res.string.player_action_video_settings), interact(it)) }
                    onSubmitIntroClick?.let { TextPill(stringResource(Res.string.submit_intro_action), interact(it)) }
                }
            }
        }
    }
}

@Composable
private fun GlassCircle(
    size: Dp,
    onClick: () -> Unit,
    content: @Composable () -> Unit,
) {
    Box(
        modifier = Modifier
            .size(size)
            .clip(CircleShape)
            .background(GlassFill)
            .border(0.5.dp, GlassRim, CircleShape)
            .clickable(role = Role.Button, onClick = onClick),
        contentAlignment = Alignment.Center,
    ) {
        content()
    }
}

@Composable
private fun GlassIcon(icon: ImageVector, description: String, size: Dp) {
    Icon(
        imageVector = icon,
        contentDescription = description,
        tint = ControlTint,
        modifier = Modifier.size(size),
    )
}

@Composable
private fun GlassCapsule(content: @Composable () -> Unit) {
    Row(
        modifier = Modifier
            .height(44.dp)
            .clip(CircleShape)
            .background(GlassFill)
            .border(0.5.dp, GlassRim, CircleShape)
            .padding(horizontal = 6.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(2.dp),
    ) {
        content()
    }
}

@Composable
private fun CapsuleIconButton(
    description: String,
    onClick: () -> Unit,
    icon: ImageVector? = null,
    painter: Painter? = null,
    tint: Color = ControlTint,
) {
    Box(
        modifier = Modifier
            .size(width = 48.dp, height = 40.dp)
            .clip(CircleShape)
            .clickable(role = Role.Button, onClick = onClick),
        contentAlignment = Alignment.Center,
    ) {
        when {
            icon != null -> Icon(icon, contentDescription = description, tint = tint, modifier = Modifier.size(24.dp))
            painter != null -> Icon(painter, contentDescription = description, tint = tint, modifier = Modifier.size(24.dp))
        }
    }
}

@Composable
private fun TextPill(text: String, onClick: () -> Unit) {
    Box(
        modifier = Modifier
            .height(40.dp)
            .clip(CircleShape)
            .background(GlassFill)
            .border(0.5.dp, GlassRim, CircleShape)
            .clickable(role = Role.Button, onClick = onClick)
            .padding(horizontal = 16.dp),
        contentAlignment = Alignment.Center,
    ) {
        Text(
            text = text,
            style = AppleTvStyle.headline,
            color = ControlTint,
            maxLines = 1,
        )
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun AppleTvTimelineRow(
    snapshot: PlayerPlaybackSnapshot,
    displayedPositionMs: Long,
    onScrubChange: (Long) -> Unit,
    onScrubFinished: (Long) -> Unit,
) {
    val durationMs = snapshot.durationMs.coerceAtLeast(0L)
    val rangeEnd = durationMs.coerceAtLeast(1L).toFloat()
    val position = displayedPositionMs.coerceIn(0L, durationMs)
    val bufferedFraction = (snapshot.bufferedPositionMs.toFloat() / rangeEnd).coerceIn(0f, 1f)
    val description = stringResource(Res.string.player_seek_position)
    var scrubPosition by remember { mutableStateOf<Long?>(null) }
    val interactionSource = remember { MutableInteractionSource() }
    val pressed by interactionSource.collectIsPressedAsState()
    val dragged by interactionSource.collectIsDraggedAsState()
    val active = pressed || dragged
    val sliderState = remember(rangeEnd) { SliderState(trackRange = 0f..rangeEnd) }
    sliderState.value = position.toFloat()
    val timeStyle = AppleTvStyle.footnote.copy(
        fontWeight = FontWeight.Medium,
        fontFeatureSettings = "tnum",
    )

    CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Ltr) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            Text(formatPlaybackTime(position), style = timeStyle, color = ControlTint.copy(alpha = 0.7f))
            Slider(
                state = sliderState,
                onValueChange = { value ->
                    val next = value.toLong().coerceIn(0L, durationMs)
                    scrubPosition = next
                    onScrubChange(next)
                },
                onValueChangeFinished = {
                    onScrubFinished((scrubPosition ?: position).coerceIn(0L, durationMs))
                    scrubPosition = null
                },
                enabled = durationMs > 0L,
                interactionSource = interactionSource,
                thumb = {},
                track = { state ->
                    Box(
                        Modifier
                            .fillMaxWidth()
                            .height(24.dp)
                            .drawBehind {
                                val h = (if (active) 12.dp else 7.dp).toPx()
                                val top = (size.height - h) / 2f
                                val radius = CornerRadius(h / 2f)
                                drawRoundRect(
                                    color = Color.White.copy(alpha = 0.22f),
                                    topLeft = Offset(0f, top),
                                    size = Size(size.width, h),
                                    cornerRadius = radius,
                                )
                                drawRoundRect(
                                    color = Color.White.copy(alpha = 0.32f),
                                    topLeft = Offset(0f, top),
                                    size = Size(size.width * bufferedFraction, h),
                                    cornerRadius = radius,
                                )
                                drawRoundRect(
                                    color = Color.White.copy(alpha = 0.92f),
                                    topLeft = Offset(0f, top),
                                    size = Size(size.width * (state.value / rangeEnd).coerceIn(0f, 1f), h),
                                    cornerRadius = radius,
                                )
                            },
                    )
                },
                modifier = Modifier
                    .weight(1f)
                    .height(24.dp)
                    .semantics { contentDescription = description },
            )
            Text(
                text = "−" + formatPlaybackTime((durationMs - position).coerceAtLeast(0L)),
                style = timeStyle,
                color = ControlTint.copy(alpha = 0.7f),
            )
        }
    }
}
