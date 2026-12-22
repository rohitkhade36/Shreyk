package com.example.ui.screens

import android.net.Uri
import android.view.ViewGroup
import androidx.activity.compose.BackHandler
import androidx.annotation.OptIn
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.focusable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.VolumeOff
import androidx.compose.material.icons.automirrored.filled.VolumeUp
import androidx.compose.material.icons.filled.AspectRatio
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.ErrorOutline
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.List
import androidx.compose.material.icons.filled.Pause
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.SkipNext
import androidx.compose.material.icons.filled.SkipPrevious
import androidx.compose.material.icons.outlined.FavoriteBorder
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.input.key.Key
import androidx.compose.ui.input.key.KeyEventType
import androidx.compose.ui.input.key.key
import androidx.compose.ui.input.key.onPreviewKeyEvent
import androidx.compose.ui.input.key.type
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.media3.common.MediaItem
import androidx.media3.common.PlaybackException
import androidx.media3.common.Player
import androidx.media3.common.util.UnstableApi
import androidx.media3.datasource.okhttp.OkHttpDataSource
import androidx.media3.exoplayer.DefaultLivePlaybackSpeedControl
import androidx.media3.exoplayer.DefaultLoadControl
import androidx.media3.exoplayer.ExoPlayer
import androidx.media3.exoplayer.hls.HlsMediaSource
import androidx.media3.exoplayer.source.BehindLiveWindowException
import androidx.media3.exoplayer.source.DefaultMediaSourceFactory
import androidx.media3.ui.AspectRatioFrameLayout
import androidx.media3.ui.PlayerView
import coil.compose.AsyncImage
import com.example.R
import com.example.data.model.AspectMode
import com.example.data.model.TvChannel
import com.example.data.remote.IptvOrgClient
import com.example.ui.components.TvActionButton
import com.example.ui.components.TvLiveDot
import com.example.ui.theme.EmeraldBright
import com.example.ui.theme.EmeraldContainer
import com.example.ui.theme.EmeraldPrimary
import com.example.ui.theme.ErrorRose
import com.example.ui.theme.LiveRed
import com.example.ui.theme.OnEmeraldPrimary
import com.example.ui.theme.TvObsidian
import com.example.ui.theme.TvSurface
import com.example.ui.theme.TvSurfaceBorder
import com.example.ui.theme.TvSurfaceCard
import com.example.ui.theme.TvSurfaceFocused
import com.example.ui.theme.TvTextPrimary
import com.example.ui.theme.TvTextSecondary
import kotlinx.coroutines.delay
import okhttp3.OkHttpClient

@OptIn(UnstableApi::class)
@Composable
fun PlayerScreen(
    channel: TvChannel,
    guideChannels: List<TvChannel>,
    favoriteIds: Set<String>,
    aspectMode: AspectMode,
    okHttpClient: OkHttpClient,
    onClose: () -> Unit,
    onPreviousChannel: () -> Unit,
    onNextChannel: () -> Unit,
    onSelectChannel: (TvChannel) -> Unit,
    onToggleFavorite: (String) -> Unit,
    onCycleAspectMode: () -> Unit
) {
    val context = LocalContext.current
    var showControls by remember { mutableStateOf(true) }
    var showMiniGuide by remember { mutableStateOf(false) }
    var isBuffering by remember { mutableStateOf(true) }
    var isPlaying by remember { mutableStateOf(true) }
    var isMuted by remember { mutableStateOf(false) }
    var playbackError by remember { mutableStateOf<String?>(null) }
    var retryToken by remember { mutableIntStateOf(0) }
    var interactionTick by remember { mutableIntStateOf(0) }
    var liveWindowRetries by remember(channel.id, channel.streamUrl) { mutableIntStateOf(0) }
    val rootFocusRequester = remember { FocusRequester() }

    val exoPlayer = remember {
        val loadControl = DefaultLoadControl.Builder()
            .setBufferDurationsMs(
                /* minBufferMs = */ 15_000,
                /* maxBufferMs = */ 50_000,
                /* bufferForPlaybackMs = */ 2_500,
                /* bufferForPlaybackAfterRebufferMs = */ 5_000
            )
            .build()
        val liveSpeedControl = DefaultLivePlaybackSpeedControl.Builder()
            .setFallbackMaxPlaybackSpeed(1.04f)
            .setFallbackMinPlaybackSpeed(0.96f)
            .build()
        ExoPlayer.Builder(context)
            .setLoadControl(loadControl)
            .setLivePlaybackSpeedControl(liveSpeedControl)
            .build()
            .apply {
                playWhenReady = true
            }
    }

    // Listen to ExoPlayer state changes and recover seamlessly from BehindLiveWindowException
    DisposableEffect(exoPlayer, channel.id, channel.streamUrl) {
        val listener = object : Player.Listener {
            override fun onPlaybackStateChanged(playbackState: Int) {
                isBuffering = playbackState == Player.STATE_BUFFERING
                if (playbackState == Player.STATE_READY) {
                    playbackError = null
                    liveWindowRetries = 0
                }
            }

            override fun onIsPlayingChanged(playing: Boolean) {
                isPlaying = playing
            }

            override fun onPlayerError(error: PlaybackException) {
                if (isBehindLiveWindow(error) && liveWindowRetries < 3) {
                    // Re-sync to live edge when IPTV playlist window slides past current position
                    liveWindowRetries++
                    playbackError = null
                    isBuffering = true
                    exoPlayer.seekToDefaultPosition()
                    exoPlayer.prepare()
                    exoPlayer.playWhenReady = true
                    return
                }
                isBuffering = false
                playbackError = error.errorCodeName.replace("ERROR_CODE_", "").replace("_", " ")
                    .lowercase().replaceFirstChar { it.uppercase() }
                showControls = true
            }
        }
        exoPlayer.addListener(listener)
        onDispose {
            exoPlayer.removeListener(listener)
        }
    }

    DisposableEffect(exoPlayer) {
        onDispose {
            exoPlayer.release()
        }
    }

    // Load channel stream with custom iptv-org User-Agent and Referer headers
    LaunchedEffect(channel.id, channel.streamUrl, retryToken) {
        playbackError = null
        isBuffering = true
        liveWindowRetries = 0
        val headers = buildMap {
            if (channel.referrer.isNotBlank()) put("Referer", channel.referrer)
        }
        val userAgent = channel.userAgent.ifBlank { IptvOrgClient.DEFAULT_USER_AGENT }
        val dataSourceFactory = OkHttpDataSource.Factory(okHttpClient)
            .setUserAgent(userAgent)
            .setDefaultRequestProperties(headers)

        val mediaItem = MediaItem.Builder()
            .setUri(Uri.parse(channel.streamUrl))
            .setLiveConfiguration(
                MediaItem.LiveConfiguration.Builder()
                    .setMaxPlaybackSpeed(1.02f)
                    .setMinPlaybackSpeed(0.98f)
                    .build()
            )
            .build()
        val isHls = channel.streamUrl.contains(".m3u8", ignoreCase = true) ||
            !channel.streamUrl.contains(".mp4", ignoreCase = true)
        val mediaSource = if (isHls) {
            HlsMediaSource.Factory(dataSourceFactory)
                .setAllowChunklessPreparation(true)
                .createMediaSource(mediaItem)
        } else {
            DefaultMediaSourceFactory(dataSourceFactory).createMediaSource(mediaItem)
        }
        exoPlayer.setMediaSource(mediaSource)
        exoPlayer.seekToDefaultPosition()
        exoPlayer.prepare()
        exoPlayer.playWhenReady = true
    }

    // Auto-hide OSD overlay after 4.5s of idle time
    LaunchedEffect(showControls, showMiniGuide, interactionTick, playbackError) {
        if (showControls && !showMiniGuide && playbackError == null) {
            delay(4500)
            showControls = false
        }
    }

    LaunchedEffect(Unit) {
        runCatching { rootFocusRequester.requestFocus() }
    }

    BackHandler {
        if (showMiniGuide) {
            showMiniGuide = false
        } else {
            onClose()
        }
    }

    val resizeMode = when (aspectMode) {
        AspectMode.FIT -> AspectRatioFrameLayout.RESIZE_MODE_FIT
        AspectMode.FILL -> AspectRatioFrameLayout.RESIZE_MODE_FILL
        AspectMode.ZOOM -> AspectRatioFrameLayout.RESIZE_MODE_ZOOM
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.Black)
            .focusRequester(rootFocusRequester)
            .onPreviewKeyEvent { event ->
                if (event.type == KeyEventType.KeyDown) {
                    interactionTick++
                    when (event.key) {
                        Key.ChannelUp -> {
                            onNextChannel()
                            true
                        }
                        Key.ChannelDown -> {
                            onPreviousChannel()
                            true
                        }
                        Key.MediaPlayPause -> {
                            if (exoPlayer.isPlaying) exoPlayer.pause() else exoPlayer.play()
                            showControls = true
                            true
                        }
                        Key.DirectionUp -> {
                            if (!showControls && !showMiniGuide) {
                                onNextChannel()
                                true
                            } else false
                        }
                        Key.DirectionDown -> {
                            if (!showControls && !showMiniGuide) {
                                onPreviousChannel()
                                true
                            } else false
                        }
                        Key.DirectionCenter, Key.Enter -> {
                            if (!showControls && !showMiniGuide) {
                                showControls = true
                                true
                            } else false
                        }
                        else -> false
                    }
                } else {
                    false
                }
            }
            .focusable()
            .clickable(interactionSource = null, indication = null) {
                if (showMiniGuide) {
                    showMiniGuide = false
                } else {
                    showControls = !showControls
                    interactionTick++
                }
            }
    ) {
        // Video Surface
        AndroidView(
            factory = { ctx ->
                PlayerView(ctx).apply {
                    useController = false
                    keepScreenOn = true
                    layoutParams = ViewGroup.LayoutParams(
                        ViewGroup.LayoutParams.MATCH_PARENT,
                        ViewGroup.LayoutParams.MATCH_PARENT
                    )
                    player = exoPlayer
                }
            },
            update = { view ->
                view.resizeMode = resizeMode
            },
            modifier = Modifier.fillMaxSize()
        )

        // Buffering Spinner
        if (isBuffering && playbackError == null) {
            Box(
                modifier = Modifier
                    .align(Alignment.Center)
                    .clip(RoundedCornerShape(18.dp))
                    .background(TvObsidian.copy(alpha = 0.72f))
                    .border(1.dp, EmeraldPrimary.copy(alpha = 0.4f), RoundedCornerShape(18.dp))
                    .padding(horizontal = 24.dp, vertical = 18.dp)
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    CircularProgressIndicator(
                        color = EmeraldPrimary,
                        strokeWidth = 3.dp,
                        modifier = Modifier.size(26.dp)
                    )
                    Text(
                        text = "Tuning ${channel.name}…",
                        style = MaterialTheme.typography.titleSmall,
                        color = TvTextPrimary
                    )
                }
            }
        }

        // Stream Error Overlay with quick Retry & Channel Zap
        if (playbackError != null) {
            Surface(
                shape = RoundedCornerShape(22.dp),
                color = TvObsidian.copy(alpha = 0.92f),
                border = BorderStroke(1.dp, ErrorRose.copy(alpha = 0.55f)),
                modifier = Modifier
                    .align(Alignment.Center)
                    .padding(24.dp)
            ) {
                Column(
                    modifier = Modifier.padding(24.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Icon(
                        imageVector = Icons.Filled.ErrorOutline,
                        contentDescription = null,
                        tint = ErrorRose,
                        modifier = Modifier.size(40.dp)
                    )
                    Spacer(Modifier.height(10.dp))
                    Text(
                        text = "Stream temporarily offline",
                        style = MaterialTheme.typography.titleLarge,
                        color = TvTextPrimary
                    )
                    Spacer(Modifier.height(4.dp))
                    Text(
                        text = "${channel.name} • ${playbackError.orEmpty()}",
                        style = MaterialTheme.typography.bodySmall,
                        color = TvTextSecondary
                    )
                    Spacer(Modifier.height(18.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        TvActionButton(
                            text = stringResource(R.string.retry),
                            icon = Icons.Filled.Refresh,
                            filled = true,
                            onClick = { retryToken++ }
                        )
                        TvActionButton(
                            text = "Next Channel",
                            icon = Icons.Filled.SkipNext,
                            filled = false,
                            onClick = onNextChannel
                        )
                    }
                }
            }
        }

        // Auto-Hiding Smart TV OSD Overlay
        AnimatedVisibility(
            visible = showControls,
            enter = fadeIn(),
            exit = fadeOut(),
            modifier = Modifier.fillMaxSize()
        ) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(
                        Brush.verticalGradient(
                            listOf(
                                TvObsidian.copy(alpha = 0.85f),
                                Color.Transparent,
                                Color.Transparent,
                                TvObsidian.copy(alpha = 0.9f)
                            )
                        )
                    )
                    .windowInsetsPadding(WindowInsets.safeDrawing)
                    .padding(horizontal = 24.dp, vertical = 18.dp)
            ) {
                // Top Bar
                Row(
                    modifier = Modifier
                        .align(Alignment.TopStart)
                        .fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp),
                        modifier = Modifier.weight(1f)
                    ) {
                        PlayerIconControl(
                            icon = Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = stringResource(R.string.cd_back),
                            onClick = onClose,
                            modifier = Modifier.testTag("player_back_btn")
                        )

                        if (channel.logoUrl.isNotBlank()) {
                            AsyncImage(
                                model = channel.logoUrl,
                                contentDescription = stringResource(R.string.cd_channel_logo),
                                contentScale = ContentScale.Fit,
                                modifier = Modifier
                                    .size(width = 56.dp, height = 40.dp)
                                    .clip(RoundedCornerShape(8.dp))
                                    .background(TvSurfaceCard)
                                    .padding(4.dp)
                            )
                        }

                        Column(modifier = Modifier.weight(1f)) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Text(
                                    text = channel.name,
                                    style = MaterialTheme.typography.titleLarge,
                                    color = TvTextPrimary,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                                Row(
                                    modifier = Modifier
                                        .clip(RoundedCornerShape(8.dp))
                                        .background(LiveRed.copy(alpha = 0.22f))
                                        .padding(horizontal = 7.dp, vertical = 3.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                                ) {
                                    TvLiveDot(color = LiveRed, size = 6.dp)
                                    Text(
                                        text = stringResource(R.string.live_badge),
                                        style = MaterialTheme.typography.labelSmall,
                                        color = TvTextPrimary
                                    )
                                }
                            }
                            Text(
                                text = buildString {
                                    append(channel.displayCategory)
                                    if (channel.country.isNotBlank()) append(" • ${channel.country}")
                                    if (channel.quality.isNotBlank()) append(" • ${channel.quality.uppercase()}")
                                },
                                style = MaterialTheme.typography.bodySmall,
                                color = EmeraldPrimary
                            )
                        }
                    }

                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        PlayerIconControl(
                            icon = if (channel.id in favoriteIds) Icons.Filled.Favorite else Icons.Outlined.FavoriteBorder,
                            contentDescription = stringResource(R.string.cd_favorite_toggle),
                            tint = if (channel.id in favoriteIds) EmeraldPrimary else TvTextPrimary,
                            onClick = { onToggleFavorite(channel.id) }
                        )
                        PlayerIconControl(
                            icon = Icons.Filled.List,
                            contentDescription = "Open mini channel guide",
                            onClick = { showMiniGuide = !showMiniGuide },
                            modifier = Modifier.testTag("player_guide_btn")
                        )
                    }
                }

                // Bottom Control Deck
                Row(
                    modifier = Modifier
                        .align(Alignment.BottomCenter)
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(20.dp))
                        .background(TvObsidian.copy(alpha = 0.78f))
                        .border(1.dp, EmeraldPrimary.copy(alpha = 0.25f), RoundedCornerShape(20.dp))
                        .padding(horizontal = 16.dp, vertical = 10.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        PlayerIconControl(
                            icon = Icons.Filled.SkipPrevious,
                            contentDescription = stringResource(R.string.cd_previous_channel),
                            onClick = {
                                interactionTick++
                                onPreviousChannel()
                            },
                            modifier = Modifier.testTag("player_prev_btn")
                        )
                        Surface(
                            shape = CircleShape,
                            color = EmeraldPrimary,
                            modifier = Modifier
                                .size(50.dp)
                                .clickable {
                                    interactionTick++
                                    if (exoPlayer.isPlaying) {
                                        exoPlayer.pause()
                                    } else {
                                        if (exoPlayer.isCurrentMediaItemLive) {
                                            exoPlayer.seekToDefaultPosition()
                                            if (exoPlayer.playbackState == Player.STATE_IDLE) {
                                                exoPlayer.prepare()
                                            }
                                        }
                                        exoPlayer.play()
                                    }
                                }
                                .testTag("player_play_pause_btn")
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Icon(
                                    imageVector = if (isPlaying) Icons.Filled.Pause else Icons.Filled.PlayArrow,
                                    contentDescription = stringResource(R.string.cd_pause_toggle),
                                    tint = OnEmeraldPrimary,
                                    modifier = Modifier.size(28.dp)
                                )
                            }
                        }
                        PlayerIconControl(
                            icon = Icons.Filled.SkipNext,
                            contentDescription = stringResource(R.string.cd_next_channel),
                            onClick = {
                                interactionTick++
                                onNextChannel()
                            },
                            modifier = Modifier.testTag("player_next_btn")
                        )
                    }

                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        PlayerIconControl(
                            icon = if (isMuted) Icons.AutoMirrored.Filled.VolumeOff else Icons.AutoMirrored.Filled.VolumeUp,
                            contentDescription = stringResource(R.string.cd_mute_toggle),
                            onClick = {
                                interactionTick++
                                isMuted = !isMuted
                                exoPlayer.volume = if (isMuted) 0f else 1f
                            }
                        )
                        TvActionButton(
                            text = aspectMode.label,
                            icon = Icons.Filled.AspectRatio,
                            filled = false,
                            onClick = {
                                interactionTick++
                                onCycleAspectMode()
                            }
                        )
                    }
                }
            }
        }

        // Slide-over Mini Channel Guide Drawer for instant channel surfing
        AnimatedVisibility(
            visible = showMiniGuide,
            enter = slideInHorizontally(initialOffsetX = { it }),
            exit = slideOutHorizontally(targetOffsetX = { it }),
            modifier = Modifier.align(Alignment.CenterEnd)
        ) {
            Surface(
                color = TvSurface.copy(alpha = 0.96f),
                border = BorderStroke(1.dp, EmeraldPrimary.copy(alpha = 0.3f)),
                modifier = Modifier
                    .fillMaxHeight()
                    .width(300.dp)
                    .windowInsetsPadding(WindowInsets.safeDrawing)
            ) {
                Column(modifier = Modifier.fillMaxSize()) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp, vertical = 12.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text(
                            text = "Channel Guide",
                            style = MaterialTheme.typography.titleLarge,
                            color = TvTextPrimary
                        )
                        IconButton(onClick = { showMiniGuide = false }) {
                            Icon(Icons.Filled.Close, contentDescription = "Close guide", tint = TvTextSecondary)
                        }
                    }

                    LazyColumn(
                        modifier = Modifier
                            .weight(1f)
                            .padding(horizontal = 10.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        items(guideChannels.take(120), key = { "guide_${it.id}" }) { item ->
                            val isActive = item.id == channel.id
                            var focused by remember { mutableStateOf(false) }
                            Surface(
                                shape = RoundedCornerShape(12.dp),
                                color = when {
                                    isActive -> EmeraldContainer
                                    focused -> TvSurfaceFocused
                                    else -> TvSurfaceCard
                                },
                                border = when {
                                    focused -> BorderStroke(2.dp, EmeraldPrimary)
                                    isActive -> BorderStroke(1.dp, EmeraldPrimary.copy(alpha = 0.6f))
                                    else -> null
                                },
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .onFocusChanged { focused = it.isFocused }
                                    .focusable()
                                    .clickable {
                                        onSelectChannel(item)
                                        showMiniGuide = false
                                    }
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                                ) {
                                    if (isActive) {
                                        TvLiveDot(color = EmeraldPrimary, size = 8.dp)
                                    }
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(
                                            text = item.name,
                                            style = MaterialTheme.typography.titleSmall,
                                            color = if (isActive || focused) EmeraldBright else TvTextPrimary,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                        Text(
                                            text = "${item.displayCategory}${if (item.country.isNotBlank()) " • ${item.country}" else ""}",
                                            style = MaterialTheme.typography.bodySmall,
                                            color = TvTextSecondary,
                                            maxLines = 1
                                        )
                                    }
                                    if (item.quality.isNotBlank()) {
                                        Text(
                                            text = item.quality.uppercase(),
                                            style = MaterialTheme.typography.labelSmall,
                                            color = EmeraldPrimary,
                                            fontWeight = FontWeight.Bold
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

@Composable
private fun PlayerIconControl(
    icon: ImageVector,
    contentDescription: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    tint: Color = TvTextPrimary
) {
    var focused by remember { mutableStateOf(false) }
    Surface(
        shape = CircleShape,
        color = if (focused) EmeraldContainer else TvSurfaceCard.copy(alpha = 0.72f),
        border = if (focused) BorderStroke(2.dp, EmeraldPrimary) else BorderStroke(1.dp, TvSurfaceBorder),
        modifier = modifier
            .size(48.dp)
            .onFocusChanged { focused = it.isFocused }
            .focusable()
            .clickable(onClick = onClick)
    ) {
        Box(contentAlignment = Alignment.Center) {
            Icon(
                imageVector = icon,
                contentDescription = contentDescription,
                tint = if (focused) EmeraldBright else tint,
                modifier = Modifier.size(22.dp)
            )
        }
    }
}

@OptIn(UnstableApi::class)
private fun isBehindLiveWindow(error: PlaybackException): Boolean {
    if (error.errorCode == PlaybackException.ERROR_CODE_BEHIND_LIVE_WINDOW) return true
    var cause: Throwable? = error.cause
    while (cause != null) {
        if (cause is BehindLiveWindowException) return true
        cause = cause.cause
    }
    return false
}

