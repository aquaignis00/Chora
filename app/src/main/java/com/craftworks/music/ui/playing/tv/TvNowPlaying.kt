@file:OptIn(UnstableApi::class)

package com.craftworks.music.ui.playing.tv
import androidx.compose.foundation.Canvas
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke

import android.view.KeyEvent
import androidx.annotation.OptIn
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.animateIntAsState
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.background
import androidx.compose.foundation.basicMarquee
import androidx.compose.foundation.focusGroup
import androidx.compose.foundation.focusable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.wrapContentHeight
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusProperties
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.TransformOrigin
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.key.KeyEventType
import androidx.compose.ui.input.key.onKeyEvent
import androidx.compose.ui.input.key.type
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.media3.common.MediaItem
import androidx.media3.common.MediaMetadata
import androidx.media3.common.util.UnstableApi
import androidx.media3.session.MediaController
import androidx.compose.ui.text.font.FontWeight
import androidx.tv.material3.IconButton
import androidx.tv.material3.IconButtonDefaults
import androidx.tv.material3.MaterialTheme
import androidx.tv.material3.StandardCardContainer
import androidx.tv.material3.Text
import coil3.compose.AsyncImage
import coil3.request.CachePolicy
import coil3.request.ImageRequest
import coil3.request.crossfade
import com.craftworks.music.R
import com.craftworks.music.data.model.id
import com.craftworks.music.data.repository.LyricsState
import com.craftworks.music.managers.settings.AppearanceSettingsManager
import com.craftworks.music.managers.settings.PlaybackSettingsManager
import com.craftworks.music.managers.settings.OLEDProtectionMode
import com.craftworks.music.player.ChoraMediaLibraryService
import com.craftworks.music.ui.elements.tv.TvHorizontalSongCard
import com.craftworks.music.ui.playing.LyricsView
import com.craftworks.music.ui.playing.dpToPx
import com.craftworks.music.ui.screens.tv.requestFocusOnFirstGainingVisibility
import com.gigamole.composefadingedges.marqueeHorizontalFadingEdges
import kotlinx.coroutines.FlowPreview
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.debounce
import kotlin.time.Duration.Companion.milliseconds

@kotlin.OptIn(FlowPreview::class)
@Preview(device = "id:tv_1080p", showBackground = true, showSystemUi = true)
@Composable
fun TvNowPlaying(
    mediaController: MediaController? = null,
    iconColor: Color = Color.Black,
    metadata: MediaMetadata? = null,
    onRefreshLyrics: () -> Unit = {}
){
    var controlsVisible by remember { mutableStateOf(false) }
    var showLyrics by remember { mutableStateOf(true) }
    val lyrics by LyricsState.lyrics.collectAsStateWithLifecycle()

    // Auto-hide after 5 seconds of visibility
    val interactionFlow = remember { MutableSharedFlow<Unit>(extraBufferCapacity = 1) }

    val oledProtectionMode by AppearanceSettingsManager(LocalContext.current).oledProtectionMode.collectAsStateWithLifecycle(
        OLEDProtectionMode.OFF
    )
    val wifiTranscodingBitrate by PlaybackSettingsManager(LocalContext.current).wifiTranscodingBitrateFlow.collectAsStateWithLifecycle(
        "No Transcoding"
    )
    val transcodingFormat by PlaybackSettingsManager(LocalContext.current).transcodingFormatFlow.collectAsStateWithLifecycle(
        "opus"
    )

    LaunchedEffect(Unit) {
        interactionFlow
            .debounce(10000.milliseconds)
            .collect { controlsVisible = false }
    }

    val iconTextColor by animateColorAsState(
        targetValue = iconColor,
        animationSpec = tween(1000, 0, FastOutSlowInEasing),
        label = "Animated text color"
    )

    val bottomPadding by animateDpAsState(
        targetValue = if (controlsVisible && oledProtectionMode != OLEDProtectionMode.LYRICS_ONLY) 116.dp else 0.dp,
        animationSpec = tween(400, 0, FastOutSlowInEasing),
        label = "Reserve space for controls"
    )

    val coverSize by animateDpAsState(
        targetValue = if (controlsVisible) 210.dp else 300.dp,
        animationSpec = tween(400, 0, FastOutSlowInEasing),
        label = "Animated cover size"
    )

    Box(
        modifier = Modifier
            .padding(horizontal = 48.dp, vertical = 24.dp)
            .focusable(true)
            .onKeyEvent { keyEvent ->
                if (keyEvent.type == KeyEventType.KeyDown) {
                    if (!controlsVisible) {
                        when (keyEvent.nativeKeyEvent.keyCode) {
                            KeyEvent.KEYCODE_DPAD_CENTER, KeyEvent.KEYCODE_ENTER, KeyEvent.KEYCODE_DPAD_DOWN, KeyEvent.KEYCODE_DPAD_UP -> {
                                controlsVisible = true
                                interactionFlow.tryEmit(Unit)
                            }

                            KeyEvent.KEYCODE_DPAD_LEFT -> {
                                mediaController?.seekBack()
                            }

                            KeyEvent.KEYCODE_DPAD_RIGHT -> {
                                mediaController?.seekForward()
                            }

                            else -> return@onKeyEvent false
                        }
                        return@onKeyEvent true
                    }
                }
                false
            },
        contentAlignment = Alignment.Center
    ) {
        if (oledProtectionMode == OLEDProtectionMode.LYRICS_ONLY) {
            Text(
                text = StringBuilder()
                    .append(metadata?.title)
                    .append(" • ")
                    .append(metadata?.albumTitle)
                    .append(" • ")
                    .append(metadata?.artist)
                    .toString(),
                color = iconTextColor,
                maxLines = 1,
                modifier = Modifier
                    .widthIn(max = 320.dp)
                    .align(Alignment.TopCenter)
                    .marqueeHorizontalFadingEdges(marqueeProvider = { Modifier.basicMarquee() })
            )
        }

        Row (
            Modifier
                .padding(bottom = bottomPadding)
                .fillMaxSize(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.Center
        ) {
            if (oledProtectionMode == OLEDProtectionMode.OFF) {
                Column(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxHeight(),
                    verticalArrangement = Arrangement.SpaceEvenly,
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    StandardCardContainer(
                        imageCard = {
                            Box(
                                Modifier
                                    .height(coverSize)
                                    .fillMaxWidth(),
                                contentAlignment = Alignment.Center
                            ) {
                                AsyncImage(
                                    model = ImageRequest.Builder(LocalContext.current)
                                        .data(metadata?.artworkUri)
                                        .placeholderMemoryCacheKey(metadata?.id)
                                        .diskCachePolicy(CachePolicy.ENABLED)
                                        .memoryCachePolicy(CachePolicy.ENABLED)
                                        .crossfade(true)
                                        .build(),
                                    contentDescription = "Album Cover Art",
                                    fallback = painterResource(R.drawable.placeholder),
                                    contentScale = ContentScale.FillWidth,
                                    modifier = Modifier
                                        .aspectRatio(1f)
                                        .shadow(4.dp, RoundedCornerShape(12.dp), clip = true)
                                        .background(MaterialTheme.colorScheme.surfaceVariant),
                                )
                            }
                        },
                        title = {
                            Text(
                                text = metadata?.title.toString(),
                                color = iconTextColor,
                                maxLines = 1,
                                modifier = Modifier
                                    .padding(top = 8.dp)
                                    .marqueeHorizontalFadingEdges(marqueeProvider = { Modifier.basicMarquee() })
                            )
                        },
                        subtitle = {
                            if (metadata?.albumTitle != null && metadata.recordingYear != null) {
                                Text(
                                    text = metadata.albumTitle.toString() + if (metadata.recordingYear != 0) " • " + metadata.recordingYear else "",
                                    color = iconTextColor,
                                    maxLines = 1,
                                    modifier = Modifier
                                        .marqueeHorizontalFadingEdges(marqueeProvider = { Modifier.basicMarquee() })
                                )
                            }
                        },
                        description = {
                            Column(
                                horizontalAlignment = Alignment.CenterHorizontally,
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Text(
                                    text = metadata?.artist.toString(),
                                    color = iconTextColor,
                                    maxLines = 1,
                                    modifier = Modifier
                                        .marqueeHorizontalFadingEdges(marqueeProvider = { Modifier.basicMarquee() })
                                )
                                val isTranscoding = wifiTranscodingBitrate != "No Transcoding" && wifiTranscodingBitrate.isNotBlank()
                                val format = if (isTranscoding) transcodingFormat.uppercase() else metadata?.extras?.getString("format")?.uppercase()
                                val sampleRate = if (isTranscoding) 0 else (metadata?.extras?.getInt("sampleRate") ?: 0)
                                val bitrate = if (isTranscoding) (wifiTranscodingBitrate.toLongOrNull() ?: 0L) else (metadata?.extras?.getLong("bitrate") ?: 0L)
                                if (!format.isNullOrBlank() || sampleRate > 0 || bitrate > 0L) {
                                    val qualityText = buildString {
                                        if (!format.isNullOrBlank()) append(format)
                                        if (sampleRate > 0) {
                                            if (isNotEmpty()) append(" • ")
                                            val khz = if (sampleRate % 1000 == 0) {
                                                "${sampleRate / 1000} kHz"
                                            } else {
                                                String.format(java.util.Locale.US, "%.1f kHz", sampleRate / 1000.0)
                                            }
                                            append(khz)
                                        }
                                        if (bitrate > 0L) {
                                            if (isNotEmpty()) append(" • ")
                                            append("$bitrate kbps")
                                        }
                                    }
                                    Box(
                                        modifier = Modifier
                                            .padding(top = 6.dp)
                                            .background(
                                                color = iconTextColor.copy(alpha = 0.14f),
                                                shape = RoundedCornerShape(50)
                                            )
                                            .padding(horizontal = 10.dp, vertical = 3.dp)
                                    ) {
                                        Text(
                                            text = qualityText,
                                            color = iconTextColor.copy(alpha = 0.85f),
                                            style = MaterialTheme.typography.labelSmall,
                                            fontWeight = FontWeight.Medium,
                                            maxLines = 1
                                        )
                                    }
                                }
                            }
                        }
                    )
                }
            }

            if (oledProtectionMode == OLEDProtectionMode.MINIMAL) {
                TvHorizontalSongCard(
                    song = mediaController?.currentMediaItem ?: MediaItem.EMPTY,
                    modifier = Modifier
                        .focusable(false)
                        .graphicsLayer {
                            alpha = 0.75f
                        },
                    showTrackNumber = false,
                    onClick = { },
                    onLongClick = { }
                )
            }

            AnimatedVisibility(
                visible = showLyrics && metadata?.mediaType != MediaMetadata.MEDIA_TYPE_RADIO_STATION && lyrics != null && oledProtectionMode != OLEDProtectionMode.MINIMAL,
                modifier = Modifier
                    .weight(1f)
                    .fillMaxHeight(
                        if (oledProtectionMode == OLEDProtectionMode.LYRICS_ONLY) 0.5f
                        else 1f
                    )
            ) {
                Box(
                    modifier = Modifier
                        .focusable(false)
                        .focusProperties {
                            canFocus = false
                        }
                ) {
                    LyricsView(
                        iconTextColor,
                        true,
                        mediaController,
                        PaddingValues(24.dp),
                        onRefreshLyrics
                    )
                }
            }
        }

        AnimatedVisibility(
            visible = controlsVisible,
            enter = fadeIn(
                animationSpec = tween(durationMillis = 300)
            ) + slideInVertically(
                initialOffsetY = { it },
                animationSpec = tween(durationMillis = 300, easing = FastOutSlowInEasing)
            ) + scaleIn(
                initialScale = 0.8f,
                transformOrigin = TransformOrigin(0.5f, 1f),
            ),
            exit = fadeOut(
                animationSpec = tween(durationMillis = 300)
            ) + slideOutVertically(
                targetOffsetY = { it },
                animationSpec = tween(durationMillis = 300, easing = FastOutSlowInEasing)
            ) + scaleOut(
                targetScale = 0.8f,
                transformOrigin = TransformOrigin(0.5f, 1f)
            ),
            modifier = Modifier
                .padding(horizontal = 24.dp)
                .align(Alignment.BottomCenter)
                .focusGroup()
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .wrapContentHeight()
                    .focusGroup(),
                verticalArrangement = Arrangement.spacedBy(12.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Box(
                    modifier = Modifier
                        .widthIn(max = 620.dp)
                        .fillMaxWidth()
                        .focusGroup()
                        .onKeyEvent { keyEvent ->
                            if (keyEvent.type == KeyEventType.KeyDown) {
                                if (controlsVisible) {
                                    if (keyEvent.nativeKeyEvent.keyCode == KeyEvent.KEYCODE_DPAD_UP || keyEvent.nativeKeyEvent.keyCode == KeyEvent.KEYCODE_BACK) {
                                        controlsVisible = false
                                        return@onKeyEvent true
                                    }
                                    interactionFlow.tryEmit(Unit)
                                }
                            }
                            false
                        }
                ) {
                    Row(
                        modifier = Modifier
                            .widthIn(max = 480.dp)
                            .fillMaxWidth()
                            .align(Alignment.Center),
                        horizontalArrangement = Arrangement.SpaceEvenly,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        ChoraMediaLibraryService.getInstance()?.player?.let {
                            ShuffleButton(
                                it,
                                Modifier
                                    .size(IconButtonDefaults.SmallButtonSize)
                                    .focusProperties {
                                        up = FocusRequester.Cancel
                                    }
                            )

                            PreviousSongButton(
                                it,
                                Modifier
                                    .size(IconButtonDefaults.MediumButtonSize)
                                    .focusProperties {
                                        up = FocusRequester.Cancel
                                    }
                            )

                            PlayPauseButton(
                                it,
                                Modifier
                                    .size(IconButtonDefaults.LargeButtonSize)
                                    .requestFocusOnFirstGainingVisibility()
                                    .focusProperties {
                                        up = FocusRequester.Cancel
                                    }
                            )

                            NextSongButton(
                                it,
                                Modifier
                                    .size(IconButtonDefaults.MediumButtonSize)
                                    .focusProperties {
                                        up = FocusRequester.Cancel
                                    }
                            )

                            RepeatButton(
                                it,
                                Modifier
                                    .size(IconButtonDefaults.SmallButtonSize)
                                    .focusProperties {
                                        up = FocusRequester.Cancel
                                    }
                            )
                        }
                    }

                    val hasLyrics = metadata?.mediaType != MediaMetadata.MEDIA_TYPE_RADIO_STATION && lyrics != null
                    Column(
                        modifier = Modifier.align(Alignment.CenterEnd),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        IconButton(
                            onClick = { if (hasLyrics) showLyrics = !showLyrics },
                            enabled = hasLyrics,
                            modifier = Modifier
                                .size(IconButtonDefaults.SmallButtonSize)
                                .focusProperties {
                                    up = FocusRequester.Cancel
                                }
                        ) {
                            Canvas(
                                modifier = Modifier
                                    .size(18.dp)
                                    .graphicsLayer {
                                        alpha = when {
                                            !hasLyrics -> 0.25f
                                            showLyrics -> 1f
                                            else -> 0.45f
                                        }
                                    }
                            ) {
                                val stroke = 1.8.dp.toPx()
                                val w = size.width
                                val h = size.height
                                // Marco redondeado estilo tarjeta de letras
                                drawRoundRect(
                                    color = iconTextColor,
                                    topLeft = Offset(stroke / 2f, stroke / 2f),
                                    size = Size(w - stroke, h - stroke),
                                    cornerRadius = CornerRadius(4.dp.toPx(), 4.dp.toPx()),
                                    style = Stroke(width = stroke)
                                )
                                // 3 líneas de texto internas
                                drawLine(
                                    color = iconTextColor,
                                    start = Offset(w * 0.25f, h * 0.34f),
                                    end = Offset(w * 0.75f, h * 0.34f),
                                    strokeWidth = stroke,
                                    cap = StrokeCap.Round
                                )
                                drawLine(
                                    color = iconTextColor,
                                    start = Offset(w * 0.25f, h * 0.52f),
                                    end = Offset(w * 0.75f, h * 0.52f),
                                    strokeWidth = stroke,
                                    cap = StrokeCap.Round
                                )
                                drawLine(
                                    color = iconTextColor,
                                    start = Offset(w * 0.25f, h * 0.70f),
                                    end = Offset(w * 0.55f, h * 0.70f),
                                    strokeWidth = stroke,
                                    cap = StrokeCap.Round
                                )
                            }
                        }
                        Box(
                            modifier = Modifier
                                .size(4.dp)
                                .graphicsLayer {
                                    alpha = if (hasLyrics && showLyrics) 1f else 0f
                                }
                                .background(iconTextColor, RoundedCornerShape(50))
                        )
                    }
                }

                if (metadata?.mediaType != MediaMetadata.MEDIA_TYPE_RADIO_STATION) {
                    Box(modifier = Modifier.widthIn(max = 480.dp).fillMaxWidth()) {
                        PlaybackProgressSlider(iconTextColor, mediaController)
                    }
                }
            }
        }
    }
}