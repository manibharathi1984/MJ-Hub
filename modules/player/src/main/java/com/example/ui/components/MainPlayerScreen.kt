package com.example.ui.components

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.gestures.detectHorizontalDragGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.sizeIn
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.wrapContentWidth
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.displayCutout
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.layout.WindowInsetsSides
import androidx.compose.foundation.layout.only
import androidx.compose.material.icons.filled.Speed
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.Audiotrack
import androidx.compose.material.icons.filled.Subtitles
import androidx.compose.material.icons.filled.Replay10
import androidx.compose.material.icons.filled.Forward10
import androidx.compose.material.icons.filled.AspectRatio
import com.example.ui.theme.buttonContentColorFor
import androidx.compose.material.icons.filled.Bedtime
import androidx.compose.material.icons.filled.Cast
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Equalizer
import androidx.compose.material.icons.filled.FastForward
import androidx.compose.material.icons.filled.FastRewind
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.FavoriteBorder
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.MoreVert
import androidx.compose.material.icons.filled.Pause
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.QueueMusic
import androidx.compose.material.icons.filled.Repeat
import androidx.compose.material.icons.filled.RepeatOne
import androidx.compose.material.icons.filled.Shuffle
import androidx.compose.material.icons.filled.SkipNext
import androidx.compose.material.icons.filled.SkipPrevious
import androidx.compose.material.icons.filled.Lyrics
import androidx.compose.material.icons.filled.KeyboardArrowUp
import androidx.compose.material.icons.filled.Fullscreen
import androidx.compose.material.icons.filled.FullscreenExit
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.LockOpen
import androidx.compose.material.icons.filled.FitScreen
import androidx.compose.material.icons.filled.ScreenRotation
import androidx.compose.material.icons.filled.Brightness6
import androidx.compose.material.icons.filled.VolumeUp
import androidx.compose.material.icons.outlined.Info
import androidx.compose.animation.Crossfade
import androidx.compose.animation.core.tween
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.OutlinedButton
import androidx.compose.material.icons.filled.CreateNewFolder
import androidx.compose.material.icons.filled.LibraryMusic
import androidx.compose.material.icons.filled.PlaylistPlay
import androidx.compose.material.icons.filled.PictureInPicture
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TextField
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.keepScreenOn
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.gestures.detectVerticalDragGestures
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.layout.layout
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.media3.common.C
import androidx.media3.common.Player
import coil.compose.AsyncImage
import com.example.data.artModel
import com.example.data.repository.audioFormatLabel
import com.example.R
import com.example.data.model.Track
import com.example.data.model.splitTitle
import com.example.ui.theme.LocalAccentColor
import com.example.ui.theme.MutedText
import com.example.ui.theme.PrimaryText
import com.example.ui.theme.SecondaryText
import com.example.ui.theme.TerminalBlack
import com.example.ui.theme.TerminalBorder
import com.example.ui.theme.TerminalRaisedPanel
import com.example.ui.theme.TerminalSurfaceElevated
import com.example.ui.theme.WarmIvory
import com.example.viewmodel.MainViewModel
import com.example.viewmodel.Screen
import androidx.media3.ui.AspectRatioFrameLayout
import androidx.media3.common.util.UnstableApi

@OptIn(ExperimentalMaterial3Api::class, UnstableApi::class)
@Composable
fun MainPlayerScreen(
    viewModel: MainViewModel,
    onOpenDrawer: () -> Unit,
    modifier: Modifier = Modifier
) {
    val currentTrack by viewModel.currentTrack.collectAsState()
    val isPlaying by viewModel.isPlaying.collectAsState()
    val currentVideoTrack by viewModel.currentTrack.collectAsState()
    val queue by viewModel.queue.collectAsState()
    val playingFrom by viewModel.playingFrom.collectAsState()
    val currentIndex by viewModel.currentIndex.collectAsState()
    val repeatMode by viewModel.repeatMode.collectAsState()
    val isShuffle by viewModel.isShuffleMode.collectAsState()
    val playOrder by viewModel.playOrder.collectAsState()
    val speed by viewModel.playbackSpeed.collectAsState()
    val sleepTimerSecs by viewModel.sleepTimerRemaining.collectAsState()
    val stopAtEnd by viewModel.isStopAtEndActive.collectAsState()
    val abStart by viewModel.abLoopStartMs.collectAsState()
    val abEnd by viewModel.abLoopEndMs.collectAsState()
    val favoriteIds by viewModel.favoriteTrackIds.collectAsState()
    val settings by viewModel.settings.collectAsState()
    val lyricsOpen by viewModel.lyricsOpen.collectAsState()
    val fileMissing by viewModel.currentFileMissing.collectAsState()

    val accent = LocalAccentColor.current
    val hostActivity = LocalContext.current as? com.example.MainActivity
    val isFavorite = currentTrack?.let { favoriteIds.contains(it.id) } ?: false

    var showOverflowMenu by remember { mutableStateOf(false) }
    var showSongInfo by remember { mutableStateOf(false) }
    var videoScaleMode by rememberSaveable { mutableStateOf(1) }
    var videoMuted by rememberSaveable { mutableStateOf(false) }
    var videoFullscreen by rememberSaveable { mutableStateOf(false) }
    var displayUnderNotch by rememberSaveable { mutableStateOf(true) }
    var videoControlsLocked by rememberSaveable { mutableStateOf(false) }
    var videoSeekSeconds by rememberSaveable { mutableFloatStateOf(10f) }
    var subtitleDelayMs by rememberSaveable { mutableFloatStateOf(0f) }
    var subtitleFontScale by rememberSaveable { mutableFloatStateOf(1.0f) }
    var subtitleBottomPadding by rememberSaveable { mutableFloatStateOf(0.08f) }
    var subtitleStyle by rememberSaveable { mutableStateOf(0) }
    var trackDialogType by remember { mutableStateOf<Int?>(null) }

    // Only what the file actually reported; unknown values are left out instead of faked.
    val techText = currentTrack?.let { t ->
        val videoFormat = if (t.isVideo) com.example.service.PlaybackService.instance?.localPlayer?.videoFormat else null
        listOfNotNull(
            t.mimeType.takeIf { it.isNotBlank() }?.let(::audioFormatLabel),
            videoFormat?.let { format ->
                listOfNotNull(
                    format.width.takeIf { it > 0 }?.let { "${it}P" },
                    format.codecs?.takeIf { it.isNotBlank() }
                ).joinToString(" · ").takeIf { it.isNotBlank() }
            },
            t.bitrateKbps.takeIf { it > 0 }?.let { "$it KBPS" },
            t.sampleRateHz.takeIf { it > 0 }?.let { "%.1f".format(it / 1000f).removeSuffix(".0") + " KHZ" }
        ).joinToString(" · ")
    }.orEmpty().ifBlank { "--" }

    if (showSongInfo) currentTrack?.let { trk ->
        SongInfoSheet(viewModel, trk, techText, onDismiss = { showSongInfo = false })
    }

    trackDialogType?.let { type ->
        val groups = com.example.service.PlaybackService.instance?.player?.currentTracks?.groups
            ?.filter { it.type == type }
            .orEmpty()
        val title = if (type == C.TRACK_TYPE_AUDIO) "SELECT AUDIO TRACK" else "SELECT SUBTITLE TRACK"
        AlertDialog(
            onDismissRequest = { trackDialogType = null },
            title = { Text(title) },
            text = {
                Column {
                    groups.forEachIndexed { groupIndex, group ->
                        for (trackIndex in 0 until group.length) {
                            val format = group.getTrackFormat(trackIndex)
                            val label = listOfNotNull(
                                format.label?.takeIf { it.isNotBlank() },
                                format.language?.takeIf { it.isNotBlank() }?.uppercase(),
                                format.sampleMimeType?.substringAfter('/')?.uppercase()
                            ).distinct().joinToString(" · ").ifBlank { "Track ${trackIndex + 1}" }
                            val selected = group.isTrackSelected(trackIndex)
                            TextButton(
                                onClick = {
                                    viewModel.selectTrack(type, groupIndex, trackIndex)
                                    trackDialogType = null
                                },
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Text(
                                    text = if (selected) "✓ $label" else label,
                                    modifier = Modifier.fillMaxWidth()
                                )
                            }
                        }
                    }
                    if (groups.isEmpty()) {
                        Text("No available tracks.")
                    }
                }
            },
            confirmButton = {
                TextButton(onClick = { trackDialogType = null }) { Text("CLOSE") }
            }
        )
    }

    if (currentTrack?.isVideo == true) {
        FullscreenVideoPlayer(
            viewModel = viewModel,
            hostActivity = hostActivity,
            videoScaleMode = videoScaleMode,
            videoControlsLocked = videoControlsLocked,
            videoSeekSeconds = videoSeekSeconds,
            initialSubtitleFontScale = subtitleFontScale,
            initialSubtitleBottomPadding = subtitleBottomPadding,
            initialSubtitleStyle = subtitleStyle,
            displayUnderNotch = displayUnderNotch,
            onCycleScale = { videoScaleMode = (videoScaleMode + 1) % 5 },
            onSelectAspectRatio = { mode -> videoScaleMode = mode },
            onToggleNotch = {
                displayUnderNotch = !displayUnderNotch
                hostActivity?.setVideoDisplayUnderNotch(displayUnderNotch)
            },
            onToggleLock = {
                videoControlsLocked = !videoControlsLocked
                if (videoControlsLocked) {
                    // When locked, all controls disappear; the unlock icon is revealed only by a tap.
                }
            },
            onShowInfo = { showSongInfo = true },
            onAudioTracks = { trackDialogType = C.TRACK_TYPE_AUDIO },
            onSubtitleTracks = { trackDialogType = C.TRACK_TYPE_TEXT },
            onEnterPiP = { hostActivity?.enterVideoPictureInPicture() },
            onHome = { viewModel.navigateTo(Screen.HOME) }
        )
        return
    }

    AudioPlayerContent(
        viewModel = viewModel,
        track = currentTrack,
        isPlaying = isPlaying,
        isFavorite = isFavorite,
        isShuffle = isShuffle,
        repeatMode = repeatMode,
        lyricsOpen = lyricsOpen,
        techText = techText,
        showRemainingTime = settings.showRemainingTime,
        onShowSongInfo = { showSongInfo = true },
        onOpenHome = { viewModel.navigateTo(Screen.HOME) }
    )
}

/**
 * Title, version note and artist · album. A long title first loses its version note to the grey
 * line below ("- From THE FIRST TAKE", "(feat. X)"), then drops to two smaller lines, then ends
 * in "…"; only then does tapping it show everything. The album is left out when it just repeats
 * the title, as singles do.
 */
@Composable
private fun TrackTitleBlock(track: Track, accent: Color, modifier: Modifier = Modifier) {
    val (title, version) = remember(track.title, track.isVideo) {
        if (track.isVideo) track.title to null else splitTitle(track.title)
    }
    var twoLines by remember(track.title) { mutableStateOf(false) }
    var cut by remember(track.title) { mutableStateOf(false) }
    var showFull by remember(track.title) { mutableStateOf(false) }
    val album = track.album.takeIf {
        it.isNotBlank() && !it.trim().equals(track.title.trim(), ignoreCase = true) && !it.trim().equals(title, ignoreCase = true)
    }

    Box(modifier = modifier) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .clickable(enabled = cut, onClickLabel = "Show full title") { showFull = true }
        ) {
            Text(
                text = title,
                style = MaterialTheme.typography.headlineSmall.copy(
                    fontWeight = FontWeight.Bold,
                    fontSize = if (twoLines) 18.sp else 21.sp,
                    lineHeight = if (twoLines) 22.sp else 28.sp
                ),
                color = PrimaryText,
                maxLines = if (twoLines) 2 else 1,
                overflow = TextOverflow.Ellipsis,
                onTextLayout = { layout ->
                    if (!twoLines) {
                        if (layout.hasVisualOverflow) twoLines = true
                    } else {
                        cut = layout.hasVisualOverflow
                    }
                }
            )
            version?.let {
                Text(
                    text = it,
                    style = MaterialTheme.typography.bodySmall,
                    color = SecondaryText,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
            Spacer(modifier = Modifier.height(3.dp))
            Text(
                text = buildAnnotatedString {
                    withStyle(SpanStyle(color = accent)) { append(track.artist) }
                    album?.let { withStyle(SpanStyle(color = MutedText)) { append(" · $it") } }
                },
                style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Medium),
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
        DropdownMenu(
            expanded = showFull,
            onDismissRequest = { showFull = false },
            modifier = Modifier.background(TerminalRaisedPanel)
        ) {
            Column(modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp).widthIn(max = 320.dp)) {
                Text(track.title, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold, color = PrimaryText)
                Spacer(modifier = Modifier.height(4.dp))
                Text(track.artist, style = MaterialTheme.typography.bodyMedium, color = accent)
                if (track.album.isNotBlank()) {
                    Text(track.album, style = MaterialTheme.typography.bodySmall, color = SecondaryText)
                }
            }
        }
    }
}

// Isolated so the 200ms position ticks recompose only the seek bar, not the whole player.
@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun SeekBarSection(
    viewModel: MainViewModel,
    fallbackDurationMs: Long,
    showRemainingTime: Boolean,
    middle: @Composable () -> Unit = {}
) {
    val positionMs by viewModel.currentPositionMs.collectAsState()
    val durationMs by viewModel.durationMs.collectAsState()
    val accent = LocalAccentColor.current

    var isDraggingSlider by remember { mutableStateOf(false) }
    var dragPositionMs by remember { mutableFloatStateOf(0f) }

    val activePositionMs = if (isDraggingSlider) dragPositionMs.toLong() else positionMs
    val totalDuration = if (durationMs > 0) durationMs else fallbackDurationMs

    Column(
        modifier = Modifier.fillMaxWidth()
    ) {
        val sliderValue = if (totalDuration > 0) {
            (activePositionMs.toFloat() / totalDuration.toFloat()).coerceIn(0f, 1f)
        } else 0f

        Slider(
            value = sliderValue,
            onValueChange = { frac ->
                isDraggingSlider = true
                dragPositionMs = frac * totalDuration
            },
            onValueChangeFinished = {
                viewModel.seekTo(dragPositionMs.toLong())
                isDraggingSlider = false
            },
            // A thin line with a vertical handle; dragging thickens both and shows the target time.
            thumb = {
                Box(
                    modifier = Modifier
                        .size(width = 4.dp, height = if (isDraggingSlider) 34.dp else 22.dp)
                        .background(accent, RoundedCornerShape(2.dp))
                ) {
                    if (isDraggingSlider) Text(
                        text = Track.formatDuration(activePositionMs),
                        style = MaterialTheme.typography.labelSmall,
                        color = PrimaryText,
                        fontFamily = FontFamily.Monospace,
                        modifier = Modifier
                            .align(Alignment.TopCenter)
                            .wrapContentWidth(unbounded = true)
                            .offset(y = (-30).dp)
                            .background(TerminalRaisedPanel, RoundedCornerShape(11.dp))
                            .border(1.dp, TerminalBorder, RoundedCornerShape(11.dp))
                            .padding(horizontal = 10.dp, vertical = 3.dp)
                    )
                }
            },
            track = {
                val line = if (isDraggingSlider) 6.dp else 4.dp
                Canvas(modifier = Modifier.fillMaxWidth().height(line)) {
                    // The track spans the thumb centre's travel, so x is where the handle sits.
                    val x = sliderValue * size.width
                    val gap = 5.dp.toPx()
                    val r = CornerRadius(size.height / 2)
                    if (x - gap > 0f) drawRoundRect(accent, size = Size(x - gap, size.height), cornerRadius = r)
                    if (x + gap < size.width) drawRoundRect(
                        TerminalBorder,
                        topLeft = Offset(x + gap, 0f),
                        size = Size(size.width - x - gap, size.height),
                        cornerRadius = r
                    )
                }
            },
            modifier = Modifier
                .fillMaxWidth()
                .testTag("player_seek_slider")
        )

        Row(
            modifier = Modifier
                .fillMaxWidth()
                // The slider's 48dp touch height leaves empty space under the thin line; tuck into it.
                // The format's tap area reaches 16dp further down, over the gap above the controls,
                // without pushing them down.
                .layout { measurable, constraints ->
                    val placeable = measurable.measure(constraints)
                    val up = 8.dp.roundToPx()
                    val overhang = 16.dp.roundToPx()
                    layout(placeable.width, (placeable.height - up - overhang).coerceAtLeast(0)) { placeable.place(0, -up) }
                },
            // No side padding: the times line up with the title's left edge.
            horizontalArrangement = Arrangement.SpaceBetween,
            // Top: the format's tap area below the text mustn't push the times down.
            verticalAlignment = Alignment.Top
        ) {
            Text(
                text = Track.formatDuration(activePositionMs),
                style = MaterialTheme.typography.labelSmall,
                color = accent,
                fontFamily = FontFamily.Monospace
            )

            Box(modifier = Modifier.weight(1f), contentAlignment = Alignment.TopCenter) { middle() }

            val rightTimeText = if (showRemainingTime) {
                val remaining = (totalDuration - activePositionMs).coerceAtLeast(0L)
                "-${Track.formatDuration(remaining)}"
            } else {
                Track.formatDuration(totalDuration)
            }

            Text(
                text = rightTimeText,
                style = MaterialTheme.typography.labelSmall,
                color = MutedText,
                fontFamily = FontFamily.Monospace,
                modifier = Modifier.clickable {
                    viewModel.setShowRemainingTime(!showRemainingTime)
                }
            )
        }
    }
}

/** The cover square's artwork, over a placeholder shown when a track has none. */
@Composable
private fun CoverArt(track: Track?, accent: Color) {
    Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center,
            modifier = Modifier
                .fillMaxSize()
                .padding(24.dp)
        ) {
            Surface(
                shape = CircleShape,
                color = TerminalSurfaceElevated,
                border = androidx.compose.foundation.BorderStroke(1.dp, TerminalBorder),
                modifier = Modifier.size(80.dp)
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Icon(
                        imageVector = Icons.Default.Equalizer,
                        contentDescription = null,
                        tint = accent,
                        modifier = Modifier.size(40.dp)
                    )
                }
            }
            Spacer(modifier = Modifier.height(14.dp))
            Text(
                text = (track?.album ?: "MJ PLAYER").take(24).uppercase(),
                style = MaterialTheme.typography.labelSmall,
                color = MutedText,
                fontFamily = FontFamily.Monospace,
                letterSpacing = 1.2.sp,
                textAlign = TextAlign.Center,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
        track?.let {
            AsyncImage(
                model = it.artModel,
                contentDescription = "Album Art for ${it.title}",
                contentScale = ContentScale.Crop,
                modifier = Modifier.fillMaxSize()
            )
        }
    }
}

/** A player-menu row: the tool's name, its current state on the right (accent when on). */
@Composable
private fun PlayerMenuItem(label: String, status: String, active: Boolean, onClick: () -> Unit) {
    DropdownMenuItem(
        text = {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(label, color = PrimaryText, modifier = Modifier.padding(end = 24.dp))
                Spacer(modifier = Modifier.weight(1f))
                Text(
                    text = status,
                    style = MaterialTheme.typography.bodySmall,
                    color = if (active) LocalAccentColor.current else MutedText
                )
            }
        },
        onClick = onClick
    )
}

/** The next song at the foot of the player; opens the queue. */
@Composable
private fun UpNextCard(nextTitle: String, onClick: () -> Unit) {
    Surface(
        onClick = onClick,
        shape = RoundedCornerShape(14.dp),
        color = TerminalRaisedPanel,
        border = androidx.compose.foundation.BorderStroke(1.dp, TerminalBorder),
        modifier = Modifier
            .fillMaxWidth()
            .testTag("up_next_card")
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(Icons.Default.QueueMusic, contentDescription = null, tint = MutedText, modifier = Modifier.size(20.dp))
            Spacer(modifier = Modifier.width(12.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = "UP NEXT",
                    style = MaterialTheme.typography.labelSmall,
                    color = MutedText,
                    fontFamily = FontFamily.Monospace,
                    letterSpacing = 1.2.sp
                )
                Text(
                    text = nextTitle,
                    style = MaterialTheme.typography.bodyMedium,
                    fontWeight = FontWeight.SemiBold,
                    color = PrimaryText,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
            Icon(Icons.Default.KeyboardArrowUp, contentDescription = "Open queue", tint = MutedText)
        }
    }
}

/**
 * Shown in place of the track details when nothing is loaded: points to a playlist or the full
 * song list, or to adding a folder when the library is still empty.
 */
@Composable
private fun NothingPlayingPrompt(viewModel: MainViewModel) {
    val allTracks by viewModel.allTracks.collectAsState()
    val accent = LocalAccentColor.current
    val pickFolder = rememberFolderPicker { uri, flags -> viewModel.addFolder(uri, flags) }

    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp)
    ) {
        Text(
            text = "Nothing playing",
            style = MaterialTheme.typography.headlineSmall.copy(fontWeight = FontWeight.Bold, fontSize = 20.sp),
            color = PrimaryText
        )
        Spacer(modifier = Modifier.height(4.dp))
        Text(
            text = if (allTracks.isEmpty()) "Add a music folder to get started" else "Pick something to play",
            style = MaterialTheme.typography.bodyMedium,
            color = MutedText,
            textAlign = TextAlign.Center
        )
        Spacer(modifier = Modifier.height(14.dp))

        val filled = ButtonDefaults.buttonColors(
            containerColor = accent,
            contentColor = com.example.ui.theme.buttonContentColorFor(accent)
        )
        if (allTracks.isEmpty()) {
            Button(onClick = pickFolder, colors = filled) {
                Icon(Icons.Default.CreateNewFolder, contentDescription = null, modifier = Modifier.size(18.dp))
                Spacer(modifier = Modifier.width(8.dp))
                Text("Add Music Folder", fontWeight = FontWeight.Bold)
            }
        } else {
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                Button(onClick = { viewModel.navigateTo(Screen.PLAYLISTS) }, colors = filled) {
                    Icon(Icons.Default.PlaylistPlay, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("Playlists", fontWeight = FontWeight.Bold)
                }
                OutlinedButton(
                    onClick = { viewModel.navigateTo(Screen.LIBRARY) },
                    border = androidx.compose.foundation.BorderStroke(1.dp, TerminalBorder)
                ) {
                    Icon(Icons.Default.LibraryMusic, contentDescription = null, tint = accent, modifier = Modifier.size(18.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("All Songs", color = PrimaryText)
                }
            }
        }
    }
}

/**
 * Shuffle for the player and the queue: tap toggles it. Long press offers "Shuffle all songs"
 * (played ones included) in a menu, so a press held by accident doesn't reshuffle the queue.
 */
@OptIn(androidx.compose.foundation.ExperimentalFoundationApi::class)
@Composable
internal fun ShuffleButton(viewModel: MainViewModel, isShuffle: Boolean, accent: Color, iconSize: androidx.compose.ui.unit.Dp, modifier: Modifier = Modifier) {
    val haptics = androidx.compose.ui.platform.LocalHapticFeedback.current
    var menuOpen by remember { mutableStateOf(false) }
    // The menu offers whichever shuffle a tap doesn't do, per Settings › Shuffle All Songs.
    val settings by viewModel.settings.collectAsState()
    val otherWay = if (settings.shuffleAll) "Shuffle songs after this" else "Shuffle all songs"
    Box(
        contentAlignment = Alignment.Center,
        modifier = modifier
            .size(48.dp)
            .clip(CircleShape)
            .combinedClickable(
                role = androidx.compose.ui.semantics.Role.Button,
                onClickLabel = if (isShuffle) "Turn shuffle off" else "Turn shuffle on",
                onLongClickLabel = otherWay,
                onLongClick = {
                    haptics.performHapticFeedback(androidx.compose.ui.hapticfeedback.HapticFeedbackType.LongPress)
                    menuOpen = true
                },
                onClick = { viewModel.toggleShuffle() }
            )
    ) {
        Icon(
            imageVector = Icons.Default.Shuffle,
            contentDescription = if (isShuffle) "Shuffle on" else "Shuffle off",
            tint = if (isShuffle) accent else MutedText,
            modifier = Modifier.size(iconSize)
        )
        DropdownMenu(expanded = menuOpen, onDismissRequest = { menuOpen = false }) {
            DropdownMenuItem(
                text = { Text(otherWay) },
                leadingIcon = { Icon(Icons.Default.Shuffle, contentDescription = null) },
                onClick = {
                    menuOpen = false
                    viewModel.reshuffleOtherWay()
                }
            )
        }
    }
}


@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun FullscreenVideoPlayer(
    viewModel: MainViewModel,
    hostActivity: com.example.MainActivity?,
    videoScaleMode: Int,
    videoControlsLocked: Boolean,
    videoSeekSeconds: Float,
    initialSubtitleFontScale: Float,
    initialSubtitleBottomPadding: Float,
    initialSubtitleStyle: Int,
    displayUnderNotch: Boolean,
    onCycleScale: () -> Unit,
    onSelectAspectRatio: (Int) -> Unit,
    onToggleNotch: () -> Unit,
    onToggleLock: () -> Unit,
    onShowInfo: () -> Unit,
    onAudioTracks: () -> Unit,
    onSubtitleTracks: () -> Unit,
    onEnterPiP: () -> Unit,
    onHome: () -> Unit
) {
    val accent = LocalAccentColor.current
    val context = LocalContext.current
    var seekFeedback by remember { mutableStateOf<String?>(null) }
    var levelFeedbackKind by remember { mutableStateOf<String?>(null) }
    var levelFeedbackProgress by remember { mutableFloatStateOf(0f) }
    val playbackPositionMs by viewModel.currentPositionMs.collectAsState()
    val playbackDurationMs by viewModel.durationMs.collectAsState()
    val isPlaying by viewModel.isPlaying.collectAsState()
    val playbackSpeedNow by viewModel.playbackSpeed.collectAsState()
    val repeatModeNow by viewModel.repeatMode.collectAsState()
    val abLoopStart by viewModel.abLoopStartMs.collectAsState()
    val abLoopEnd by viewModel.abLoopEndMs.collectAsState()
    // Volume swipe: collect small drags and move one volume step per ~6% of travel, instead of
    // one step for every touch event (which made the volume race up or down).
    val volumeAccumulator = remember { floatArrayOf(0f) }
    val currentTrackNow by viewModel.currentTrack.collectAsState()
    // Seek preview: the time the video will jump to, shown while swiping and after a double tap.
    var seekTargetMs by remember { mutableStateOf<Long?>(null) }
    var sliderDragPositionMs by remember { mutableStateOf<Long?>(null) }
    var seekDeltaMs by remember { mutableStateOf(0L) }
    var seekDragging by remember { mutableStateOf(false) }
    val seekDragStart = remember { longArrayOf(-1L) }
    // Bumped on every touch of the controls so the 5 s auto-hide timer starts over.
    var interactionTick by remember { mutableStateOf(0) }
    var controlsVisible by remember { mutableStateOf(true) }
    var resizeModeLabel by remember { mutableStateOf<String?>(null) }
    var showVideoOptions by remember { mutableStateOf(false) }
    var showResizeOptions by remember { mutableStateOf(false) }
    var showJumpToTime by remember { mutableStateOf(false) }
    var jumpToTimeText by rememberSaveable { mutableStateOf("") }
    var subtitleFontScale by rememberSaveable { mutableFloatStateOf(initialSubtitleFontScale) }
    var subtitleBottomPadding by rememberSaveable { mutableFloatStateOf(initialSubtitleBottomPadding) }
    var subtitleStyle by rememberSaveable { mutableStateOf(initialSubtitleStyle) }
    var isVideoFullscreen by rememberSaveable { mutableStateOf(true) }
    var tvOnly by remember { mutableStateOf(false) }

    // TV-only mode: a presentation window shows the video on the Miracast TV while the
    // phone stays black.
    TvOnlyPresentationEffect(
        active = tvOnly,
        activityContext = hostActivity ?: context,
        player = com.example.service.PlaybackService.instance?.player,
        onEnded = { tvOnly = false }
    )
    val phoneBlack = tvOnly

    LaunchedEffect(isVideoFullscreen) {
        hostActivity?.setVideoFullscreen(isVideoFullscreen)
    }

    // Apply the cutout policy as soon as a video opens, not only after the user
    // manually toggles the notch option. This keeps the video behind the camera hole.
    LaunchedEffect(displayUnderNotch) {
        hostActivity?.setVideoDisplayUnderNotch(displayUnderNotch)
    }

    LaunchedEffect(viewModel.currentTrack.value?.contentUri) {
        val activity = context as? com.example.MainActivity
        viewModel.currentTrack.value?.contentUri?.takeIf { it.isNotBlank() }?.let { activity?.restoreVideoBrightness(it) }
    }

    // Keep the system PiP policy synchronized with playback state:
    // auto-enter is enabled only for an actively playing video and is disabled
    // immediately when playback is paused/stopped.
    LaunchedEffect(isPlaying) {
        (context as? com.example.MainActivity)?.prepareVideoPictureInPicture()
    }

    DisposableEffect(Unit) {
        val activity = context as? com.example.MainActivity
        activity?.requestedOrientation = android.content.pm.ActivityInfo.SCREEN_ORIENTATION_SENSOR
        val originalBrightness = activity?.window?.attributes?.screenBrightness
        onDispose {
            activity?.resetVideoOrientation()
            activity?.setVideoDisplayUnderNotch(false)
            if (activity != null && originalBrightness != null) {
                val restore = activity.window.attributes
                restore.screenBrightness = originalBrightness
                activity.window.attributes = restore
                activity.setVideoFullscreen(false)
            }
        }
    }

    LaunchedEffect(seekFeedback) {
        if (seekFeedback != null) {
            kotlinx.coroutines.delay(700)
            seekFeedback = null
        }
    }

    LaunchedEffect(resizeModeLabel) {
        if (resizeModeLabel != null) {
            kotlinx.coroutines.delay(1_100L)
            resizeModeLabel = null
        }
    }

    LaunchedEffect(levelFeedbackKind, levelFeedbackProgress) {
        if (levelFeedbackKind != null) {
            kotlinx.coroutines.delay(900)
            levelFeedbackKind = null
        }
    }

    LaunchedEffect(seekTargetMs, seekDragging) {
        if (!seekDragging && seekTargetMs != null) {
            kotlinx.coroutines.delay(800)
            seekTargetMs = null
        }
    }

    LaunchedEffect(
        interactionTick,
        controlsVisible,
        videoControlsLocked,
        showVideoOptions,
        showResizeOptions,
        showJumpToTime
    ) {
        // Never auto-hide the video controls while the user is inside an active
        // option flow. This includes the video-options menu, resize menu, and
        // jump-to-time dialog. The previous timer could remove the whole control
        // layer after five seconds, which also dismissed an option the user was
        // still using (notably Cast/Resize/More).
        if (
            controlsVisible &&
            !videoControlsLocked &&
            !showVideoOptions &&
            !showResizeOptions &&
            !showJumpToTime
        ) {
            kotlinx.coroutines.delay(5_000L)
            if (
                !showVideoOptions &&
                !showResizeOptions &&
                !showJumpToTime &&
                !videoControlsLocked
            ) {
                controlsVisible = false
            }
        }
    }

    if (showJumpToTime) {
        AlertDialog(
            onDismissRequest = { showJumpToTime = false },
            title = { Text("JUMP TO TIME") },
            text = {
                TextField(
                    value = jumpToTimeText,
                    onValueChange = { jumpToTimeText = it },
                    singleLine = true,
                    label = { Text("Seconds or HH:MM:SS") }
                )
            },
            confirmButton = {
                TextButton(onClick = {
                    val value = jumpToTimeText.trim()
                    val targetMs = value.toLongOrNull()?.times(1000L) ?: run {
                        val parts = value.split(":").mapNotNull { it.toLongOrNull() }
                        when (parts.size) {
                            3 -> (parts[0] * 3600L + parts[1] * 60L + parts[2]) * 1000L
                            2 -> (parts[0] * 60L + parts[1]) * 1000L
                            else -> -1L
                        }
                    }
                    if (targetMs >= 0L) {
                        viewModel.seekTo(targetMs.coerceIn(0L, playbackDurationMs))
                        showJumpToTime = false
                    }
                }) { Text("GO") }
            },
            dismissButton = { TextButton(onClick = { showJumpToTime = false }) { Text("CANCEL") } }
        )
    }
    BoxWithConstraints(
        Modifier
            .fillMaxSize()
            .background(Color.Black)
            // Video goes under the camera hole by default; only when the user turns that off
            // does the whole player keep out of the cutout.
            .then(if (displayUnderNotch) Modifier else Modifier.windowInsetsPadding(WindowInsets.displayCutout))
    ) {
        val isLandscape = maxWidth > maxHeight
        val showLocalVideo = !phoneBlack
        // Keep the gesture-capable PlayerView attached to the phone while TV-only mode is
        // active, but detach its video output. The TV Presentation owns the real video surface;
        // this phone-side PlayerView remains black and receives seek / tap / swipe gestures.
        VideoPlayerSurface(
            modifier = Modifier.fillMaxSize(),
            player = if (phoneBlack) null else com.example.service.PlaybackService.instance?.player,
            // Taps remain active while locked so the one unlock icon can be revealed.
            touchEnabled = true,
            gestureEnabled = !videoControlsLocked,
            onSingleTap = {
                if (!videoControlsLocked) {
                    interactionTick++
                    controlsVisible = !controlsVisible
                }
            },
            onDoubleTap = { x, width ->
                if (x > width * 0.35f && x < width * 0.65f) {
                    viewModel.togglePlayPause()
                    seekFeedback = if (viewModel.isPlaying.value) "PAUSED" else "PLAYING"
                } else {
                    val duration = viewModel.durationMs.value
                    // Rapid double taps add up: start from the last target while it is on screen.
                    val base = seekTargetMs ?: viewModel.currentPositionMs.value
                    val seekMs = (videoSeekSeconds * 1000f).toLong().coerceAtLeast(1_000L)
                    val jump = if (x < width / 2f) -seekMs else seekMs
                    val target = (base + jump).coerceIn(0L, duration.coerceAtLeast(0L))
                    viewModel.seekTo(target)
                    seekDeltaMs = target - base
                    seekTargetMs = target
                }
            },
            onSeekDrag = { total, finished ->
                val duration = viewModel.durationMs.value.coerceAtLeast(0L)
                if (seekDragStart[0] < 0L) seekDragStart[0] = viewModel.currentPositionMs.value
                val target = (seekDragStart[0] + total).coerceIn(0L, duration)
                seekTargetMs = target
                seekDeltaMs = target - seekDragStart[0]
                seekDragging = !finished
                if (finished) {
                    viewModel.seekTo(target)
                    seekDragStart[0] = -1L
                }
            },            onVerticalLevel = { leftSide, delta ->
                val activity = hostActivity ?: return@VideoPlayerSurface
                if (leftSide) {
                    activity.adjustVideoBrightness(delta)
                    val brightness = activity.window.attributes.screenBrightness
                        .takeIf { it in 0f..1f } ?: 0.5f
                    levelFeedbackKind = "BRIGHTNESS"
                    levelFeedbackProgress = brightness.coerceIn(0f, 1f)
                } else {
                    volumeAccumulator[0] += delta
                    if (kotlin.math.abs(volumeAccumulator[0]) >= 0.06f) {
                        activity.adjustVideoVolume(if (volumeAccumulator[0] > 0f) 1 else -1)
                        volumeAccumulator[0] = 0f
                    }
                    val audio = activity.getSystemService(android.content.Context.AUDIO_SERVICE)
                        as android.media.AudioManager
                    val max = audio.getStreamMaxVolume(android.media.AudioManager.STREAM_MUSIC).coerceAtLeast(1)
                    val current = audio.getStreamVolume(android.media.AudioManager.STREAM_MUSIC)
                    levelFeedbackKind = "VOLUME"
                    levelFeedbackProgress = (current.toFloat() / max.toFloat()).coerceIn(0f, 1f)
                }
            },
            resizeMode = when (videoScaleMode) {
                1 -> AspectRatioFrameLayout.RESIZE_MODE_ZOOM
                2 -> AspectRatioFrameLayout.RESIZE_MODE_FILL
                3, 4 -> AspectRatioFrameLayout.RESIZE_MODE_FIT
                else -> AspectRatioFrameLayout.RESIZE_MODE_FIT
            },
            subtitleFontScale = subtitleFontScale,
            subtitleBottomPaddingFraction = subtitleBottomPadding,
            subtitleStyle = subtitleStyle,
            forcedAspectRatio = when (videoScaleMode) {
                3 -> 16f / 9f
                4 -> 4f / 3f
                else -> null
            }
        )

        resizeModeLabel?.let { mode ->
            Surface(
                modifier = Modifier.align(Alignment.Center),
                shape = RoundedCornerShape(16.dp),
                color = Color.Black.copy(alpha = 0.68f),
                border = androidx.compose.foundation.BorderStroke(1.dp, Color.White.copy(alpha = 0.24f))
            ) {
                Text(mode, modifier = Modifier.padding(horizontal = 22.dp, vertical = 12.dp),
                    color = Color.White, fontSize = 15.sp, fontWeight = FontWeight.Bold,
                    letterSpacing = 1.2.sp)
            }
        }

        // Everything below is the control layer. It is kept clear of the camera hole, system
        // bars and gesture areas, while the video above stays edge to edge.
        Box(Modifier.fillMaxSize().windowInsetsPadding(WindowInsets.safeDrawing.only(WindowInsetsSides.Vertical))) {

        // Locked state: keep one persistent lock icon on screen. Tapping it unlocks.
        // No swipe-to-unlock gesture is required.
        if (showLocalVideo && videoControlsLocked) {
            IconButton(
                onClick = {
                    onToggleLock()
                    controlsVisible = true
                },
                modifier = Modifier
                    .align(Alignment.TopEnd)
                    .padding(10.dp)
                    .size(50.dp)
            ) {
                Icon(
                    Icons.Default.Lock,
                    contentDescription = "Unlock video controls",
                    tint = Color.White,
                    modifier = Modifier.size(30.dp)
                )
            }
        }

        if (controlsVisible && !videoControlsLocked) {
            val tracksPlayer = com.example.service.PlaybackService.instance?.player
            val hasAudioTracks = tracksPlayer?.currentTracks?.groups?.any { it.type == C.TRACK_TYPE_AUDIO } == true
            val hasTextTracks = tracksPlayer?.currentTracks?.groups?.any { it.type == C.TRACK_TYPE_TEXT } == true

            // TOP BAR (VLC layout, MJ Player colours): back + title on the left, tools on the right.
            Row(
                modifier = Modifier
                    .align(Alignment.TopCenter)
                    .fillMaxWidth()
                    .background(Color.Black.copy(alpha = 0.28f), RoundedCornerShape(18.dp))
                    .padding(horizontal = 8.dp, vertical = 4.dp)
                    .windowInsetsPadding(WindowInsets.displayCutout.only(WindowInsetsSides.Horizontal)),
                verticalAlignment = Alignment.CenterVertically
            ) {
                IconButton(onClick = onHome, modifier = Modifier.size(44.dp)) {
                    Icon(Icons.Default.ArrowBack, contentDescription = "Back", tint = Color.White, modifier = Modifier.size(24.dp))
                }
                Text(
                    text = currentTrackNow?.title.orEmpty(),
                    color = Color.White,
                    fontWeight = FontWeight.SemiBold,
                    fontSize = 15.sp,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.weight(1f).padding(horizontal = 6.dp)
                )
                if (hasAudioTracks) {
                    IconButton(onClick = { interactionTick++; onAudioTracks() }, modifier = Modifier.size(42.dp)) {
                        Icon(Icons.Default.Audiotrack, contentDescription = "Audio track", tint = Color.White, modifier = Modifier.size(23.dp))
                    }
                }
                if (hasTextTracks) {
                    IconButton(onClick = { interactionTick++; onSubtitleTracks() }, modifier = Modifier.size(42.dp)) {
                        Icon(Icons.Default.Subtitles, contentDescription = "Subtitles", tint = Color.White, modifier = Modifier.size(23.dp))
                    }
                }
                IconButton(
                    onClick = {
                        interactionTick++
                        if (tvOnly) {
                            tvOnly = false
                        } else if (findTvDisplay(hostActivity ?: context) != null) {
                            tvOnly = true
                        } else {
                            android.widget.Toast.makeText(
                                context,
                                "No mirrored TV display found. Connect screen mirroring first.",
                                android.widget.Toast.LENGTH_LONG
                            ).show()
                        }
                    },
                    modifier = Modifier.size(42.dp)
                ) {
                    Icon(
                        Icons.Default.Cast,
                        contentDescription = if (tvOnly) "Stop TV-only playback" else "Play video on mirrored TV only",
                        tint = if (tvOnly) accent else Color.White,
                        modifier = Modifier.size(23.dp)
                    )
                }
                IconButton(
                    onClick = { interactionTick++; hostActivity?.toggleVideoOrientation() },
                    modifier = Modifier.size(42.dp)
                ) {
                    Icon(Icons.Default.ScreenRotation, contentDescription = "Rotate", tint = Color.White, modifier = Modifier.size(23.dp))
                }
                Box {
                    IconButton(
                        onClick = { showVideoOptions = !showVideoOptions },
                        modifier = Modifier.size(42.dp)
                    ) {
                        Icon(Icons.Default.MoreVert, contentDescription = "More video options", tint = Color.White, modifier = Modifier.size(23.dp))
                    }
                    DropdownMenu(
                        expanded = showVideoOptions,
                        onDismissRequest = { showVideoOptions = false },
                        modifier = Modifier.background(Color.Black.copy(alpha = 0.88f), RoundedCornerShape(16.dp))
                    ) {
                        DropdownMenuItem(
                            leadingIcon = { Icon(Icons.Outlined.Info, contentDescription = null) },
                            text = { Text("Video information") },
                            onClick = { showVideoOptions = false; onShowInfo() }
                        )
                        DropdownMenuItem(
                            leadingIcon = { Icon(Icons.Default.Lock, contentDescription = null) },
                            text = { Text("Lock controls") },
                            onClick = { showVideoOptions = false; onToggleLock() }
                        )
                        HorizontalDivider(color = Color.White.copy(alpha = 0.14f))
                        Text(
                            "PLAYBACK",
                            color = accent,
                            style = MaterialTheme.typography.labelSmall,
                            fontWeight = FontWeight.Bold,
                            letterSpacing = 1.2.sp,
                            modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp)
                        )
                        DropdownMenuItem(
                            leadingIcon = { Icon(Icons.Default.Speed, contentDescription = null) },
                            text = { Text("Playback speed: ${playbackSpeedNow}x") },
                            onClick = {
                                viewModel.setPlaybackSpeed(
                                    when (playbackSpeedNow) {
                                        0.5f -> 0.75f
                                        0.75f -> 1.0f
                                        1.0f -> 1.25f
                                        1.25f -> 1.5f
                                        1.5f -> 2.0f
                                        else -> 0.5f
                                    }
                                )
                            }
                        )
                        DropdownMenuItem(
                            leadingIcon = {
                                Icon(
                                    if (repeatModeNow == Player.REPEAT_MODE_ONE) Icons.Default.RepeatOne else Icons.Default.Repeat,
                                    contentDescription = null
                                )
                            },
                            text = {
                                Text(
                                    when (repeatModeNow) {
                                        Player.REPEAT_MODE_ONE -> "Repeat: this video"
                                        Player.REPEAT_MODE_ALL -> "Repeat: all videos"
                                        else -> "Repeat: off"
                                    }
                                )
                            },
                            onClick = { viewModel.toggleRepeatMode() }
                        )

                        DropdownMenuItem(
                            leadingIcon = { Icon(Icons.Default.Repeat, contentDescription = null) },
                            text = {
                                Text(
                                    when {
                                        abLoopStart == null -> "A–B Loop: Set A"
                                        abLoopEnd == null -> "A–B Loop: Set B (" + Track.formatDuration(abLoopStart ?: 0L) + ")"
                                        else -> "A–B Loop: Clear"
                                    }
                                )
                            },
                            onClick = { viewModel.setAbLoop(); interactionTick++ }
                        )
                        HorizontalDivider(color = Color.White.copy(alpha = 0.14f))
                        Text(
                            "FRAME",
                            color = accent,
                            style = MaterialTheme.typography.labelSmall,
                            fontWeight = FontWeight.Bold,
                            letterSpacing = 1.2.sp,
                            modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp)
                        )
                        DropdownMenuItem(
                            leadingIcon = { Icon(Icons.Default.FitScreen, contentDescription = null) },
                            text = { Text(if (videoScaleMode == 0) "✓ Best fit" else "Best fit") },
                            onClick = { onSelectAspectRatio(0) }
                        )
                        DropdownMenuItem(
                            leadingIcon = { Icon(Icons.Default.FitScreen, contentDescription = null) },
                            text = { Text(if (videoScaleMode == 1) "✓ Fit screen" else "Fit screen") },
                            onClick = { onSelectAspectRatio(1) }
                        )
                        DropdownMenuItem(
                            leadingIcon = { Icon(Icons.Default.FitScreen, contentDescription = null) },
                            text = { Text(if (videoScaleMode == 2) "✓ Fill" else "Fill") },
                            onClick = { onSelectAspectRatio(2) }
                        )
                        DropdownMenuItem(
                            leadingIcon = { Icon(Icons.Default.FitScreen, contentDescription = null) },
                            text = { Text(if (videoScaleMode == 3) "✓ 16:9" else "16:9") },
                            onClick = { onSelectAspectRatio(3) }
                        )
                        DropdownMenuItem(
                            leadingIcon = { Icon(Icons.Default.FitScreen, contentDescription = null) },
                            text = { Text(if (videoScaleMode == 4) "✓ 4:3" else "4:3") },
                            onClick = { onSelectAspectRatio(4) }
                        )
                        DropdownMenuItem(
                            leadingIcon = { Icon(Icons.Default.Fullscreen, contentDescription = null) },
                            text = { Text(if (displayUnderNotch) "✓ Display video under notch" else "Display video under notch") },
                            onClick = { onToggleNotch() }
                        )
                        DropdownMenuItem(
                            leadingIcon = { Icon(Icons.Default.FastRewind, contentDescription = null) },
                            text = { Text("Frame step −1") },
                            onClick = {
                                val fps = com.example.service.PlaybackService.instance?.localPlayer?.videoFormat?.frameRate?.takeIf { it > 0f } ?: 30f
                                viewModel.seekTo((playbackPositionMs - (1000f / fps)).toLong().coerceAtLeast(0L))
                                showVideoOptions = false
                            }
                        )
                        DropdownMenuItem(
                            leadingIcon = { Icon(Icons.Default.FastForward, contentDescription = null) },
                            text = { Text("Frame step +1") },
                            onClick = {
                                val fps = com.example.service.PlaybackService.instance?.localPlayer?.videoFormat?.frameRate?.takeIf { it > 0f } ?: 30f
                                viewModel.seekTo((playbackPositionMs + (1000f / fps)).toLong().coerceAtMost(playbackDurationMs))
                                showVideoOptions = false
                            }
                        )
                        DropdownMenuItem(
                            text = { Text("RESET FRAME", color = accent, fontWeight = FontWeight.Bold) },
                            onClick = {
                                onSelectAspectRatio(0)
                                if (!displayUnderNotch) onToggleNotch()
                            }
                        )

                        HorizontalDivider(color = Color.White.copy(alpha = 0.14f))
                        Text(
                            "SUBTITLE",
                            color = accent,
                            style = MaterialTheme.typography.labelSmall,
                            fontWeight = FontWeight.Bold,
                            letterSpacing = 1.2.sp,
                            modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp)
                        )
                        DropdownMenuItem(
                            leadingIcon = { Icon(Icons.Default.Lyrics, contentDescription = null) },
                            text = { Text("Subtitle style: " + when (subtitleStyle) { 1 -> "Outline"; 2 -> "Yellow"; 3 -> "Cyan mono"; else -> "Default" }) },
                            onClick = { subtitleStyle = (subtitleStyle + 1) % 4 }
                        )
                        DropdownMenuItem(
                            leadingIcon = { Icon(Icons.Default.Lyrics, contentDescription = null) },
                            text = { Text("Subtitle size: " + String.format("%.1fx", subtitleFontScale)) },
                            onClick = {
                                subtitleFontScale = when {
                                    subtitleFontScale < 0.75f -> 1.0f
                                    subtitleFontScale < 1.25f -> 1.5f
                                    subtitleFontScale < 1.75f -> 2.0f
                                    else -> 0.6f
                                }
                            }
                        )
                        DropdownMenuItem(
                            leadingIcon = { Icon(Icons.Default.Lyrics, contentDescription = null) },
                            text = { Text("Subtitle position: " + String.format("%d%%", (subtitleBottomPadding * 100).toInt())) },
                            onClick = {
                                subtitleBottomPadding = when {
                                    subtitleBottomPadding < 0.15f -> 0.20f
                                    subtitleBottomPadding < 0.25f -> 0.32f
                                    else -> 0.05f
                                }
                            }
                        )
                        DropdownMenuItem(
                            text = { Text("RESET SUBTITLE", color = accent, fontWeight = FontWeight.Bold) },
                            onClick = {
                                subtitleFontScale = 1.0f
                                subtitleBottomPadding = 0.08f
                                subtitleStyle = 0
                            }
                        )

                        DropdownMenuItem(
                            leadingIcon = { Icon(Icons.Default.PictureInPicture, contentDescription = null) },
                            text = { Text("Picture in picture") },
                            onClick = { showVideoOptions = false; onEnterPiP() }
                        )
                    }
                }
            }

            // BOTTOM: seek bar on top, then lock | prev  -10  play  +10  next | resize
            Column(
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .fillMaxWidth()
                    .background(Color.Black.copy(alpha = 0.30f), RoundedCornerShape(20.dp))
                    .padding(horizontal = if (isLandscape) 8.dp else 12.dp)
                    .padding(top = if (isLandscape) 4.dp else 14.dp, bottom = 2.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth().height(if (isLandscape) 22.dp else 28.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        Track.formatDuration(sliderDragPositionMs ?: playbackPositionMs),
                        color = Color.White,
                        fontSize = 11.sp,
                        fontFamily = FontFamily.Monospace
                    )
                    Slider(
                        value = (sliderDragPositionMs ?: playbackPositionMs).toFloat()
                            .coerceIn(0f, playbackDurationMs.coerceAtLeast(1L).toFloat()),
                        onValueChange = {
                            interactionTick++
                            val target = it.toLong().coerceIn(0L, playbackDurationMs.coerceAtLeast(0L))
                            sliderDragPositionMs = target
                            seekTargetMs = target
                            seekDeltaMs = target - playbackPositionMs
                        },
                        onValueChangeFinished = {
                            sliderDragPositionMs?.let(viewModel::seekTo)
                            sliderDragPositionMs = null
                        },
                        valueRange = 0f..playbackDurationMs.coerceAtLeast(1L).toFloat(),

                        track = {

                            Canvas(Modifier.fillMaxWidth().height(5.dp)) {

                                val fraction = ((sliderDragPositionMs ?: playbackPositionMs).toFloat() /

                                    playbackDurationMs.coerceAtLeast(1L).toFloat()).coerceIn(0f, 1f)

                                val playedWidth = size.width * fraction

                                val radius = CornerRadius(size.height / 2f)

                                drawRoundRect(Color.White.copy(alpha = 0.28f), cornerRadius = radius)

                                if (playedWidth > 0f) drawRoundRect(Color.White, size = Size(playedWidth, size.height), cornerRadius = radius)

                            }

                        },

                        modifier = Modifier.weight(1f).padding(horizontal = 8.dp),

                        colors = SliderDefaults.colors(

                            thumbColor = Color.White,

                            activeTrackColor = Color.Transparent,

                            inactiveTrackColor = Color.Transparent

                        )
                    )
                    Text(
                        Track.formatDuration(playbackDurationMs),
                        color = Color.White,
                        fontSize = 11.sp,
                        fontFamily = FontFamily.Monospace
                    )
                }

                Row(
                    modifier = Modifier.fillMaxWidth()
                        .windowInsetsPadding(WindowInsets.displayCutout.only(WindowInsetsSides.Horizontal)),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(Modifier.weight(1f)) {
                        IconButton(onClick = { onToggleLock() }, modifier = Modifier.size(if (isLandscape) 38.dp else 46.dp)) {
                            Icon(Icons.Default.Lock, contentDescription = "Lock controls", tint = Color.White, modifier = Modifier.size(24.dp))
                        }
                    }
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(4.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        IconButton(onClick = { interactionTick++; viewModel.skipToPrevious() }, modifier = Modifier.size(if (isLandscape) 38.dp else 46.dp)) {
                            Icon(Icons.Default.SkipPrevious, contentDescription = "Previous video", tint = Color.White, modifier = Modifier.size(28.dp))
                        }
                        IconButton(
                            onClick = {
                                interactionTick++
                                val back = (videoSeekSeconds * 1000f).toLong().coerceAtLeast(1_000L)
                                val base = seekTargetMs ?: playbackPositionMs
                                val target = (base - back).coerceAtLeast(0L)
                                viewModel.seekTo(target)
                                seekDeltaMs = target - base
                                seekTargetMs = target
                            },
                            modifier = Modifier.size(if (isLandscape) 38.dp else 46.dp)
                        ) {
                            Icon(Icons.Default.Replay10, contentDescription = "Back", tint = Color.White, modifier = Modifier.size(28.dp))
                        }
                        Box(
                            modifier = Modifier
                                .size(58.dp)
                                .clip(RoundedCornerShape(999.dp))
                                .background(Color.White.copy(alpha = 0.14f))
                                .border(1.dp, Color.White.copy(alpha = 0.35f), RoundedCornerShape(999.dp))
                                .clickable { interactionTick++; viewModel.togglePlayPause() },
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                if (isPlaying) Icons.Default.Pause else Icons.Default.PlayArrow,
                                contentDescription = if (isPlaying) "Pause" else "Play",
                                tint = Color.White,
                                modifier = Modifier.size(34.dp)
                            )
                        }
                        IconButton(
                            onClick = {
                                interactionTick++
                                val fwd = (videoSeekSeconds * 1000f).toLong().coerceAtLeast(1_000L)
                                val base = seekTargetMs ?: playbackPositionMs
                                val target = (base + fwd).coerceIn(0L, playbackDurationMs.coerceAtLeast(0L))
                                viewModel.seekTo(target)
                                seekDeltaMs = target - base
                                seekTargetMs = target
                            },
                            modifier = Modifier.size(46.dp)
                        ) {
                            Icon(Icons.Default.Forward10, contentDescription = "Forward", tint = Color.White, modifier = Modifier.size(28.dp))
                        }
                        IconButton(onClick = { interactionTick++; viewModel.skipToNext() }, modifier = Modifier.size(46.dp)) {
                            Icon(Icons.Default.SkipNext, contentDescription = "Next video", tint = Color.White, modifier = Modifier.size(28.dp))
                        }
                    }
                    Row(Modifier.weight(1f), horizontalArrangement = Arrangement.End) {
                        IconButton(onClick = {
                            interactionTick++
                            onCycleScale()
                            resizeModeLabel = when ((videoScaleMode + 1) % 5) {
                                0 -> "BEST FIT"
                                1 -> "FIT SCREEN"
                                2 -> "FILL"
                                3 -> "16:9"
                                else -> "4:3"
                            }
                        }, modifier = Modifier.size(46.dp)) {
                            Icon(Icons.Default.AspectRatio, contentDescription = "Resize", tint = Color.White, modifier = Modifier.size(24.dp))
                        }
                    }
                }
            }
        }

        levelFeedbackKind?.let { kind ->
            Surface(
                modifier = Modifier.align(Alignment.CenterStart).padding(start = 22.dp),
                shape = RoundedCornerShape(18.dp),
                color = Color.Black.copy(alpha = 0.32f)
            ) {
                Column(
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 14.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Icon(
                        imageVector = if (kind == "VOLUME") Icons.Default.VolumeUp else Icons.Default.Brightness6,
                        contentDescription = null,
                        tint = Color.White,
                        modifier = Modifier.size(22.dp)
                    )
                    Spacer(Modifier.height(6.dp))
                    Text(
                        text = "${(levelFeedbackProgress.coerceIn(0f, 1f) * 100f).toInt()}%",
                        color = Color.White,
                        fontSize = 14.sp,
                        fontWeight = FontWeight.Bold,
                        fontFamily = FontFamily.Monospace
                    )
                    Spacer(Modifier.height(8.dp))
                    Box(
                        modifier = Modifier.width(10.dp).height(150.dp)
                            .clip(RoundedCornerShape(999.dp))
                            .background(Color.White.copy(alpha = 0.18f))
                    ) {
                        Box(
                            modifier = Modifier.align(Alignment.BottomCenter)
                                .width(10.dp)
                                .height(150.dp * levelFeedbackProgress.coerceIn(0f, 1f))
                                .background(Color.White)
                        )
                    }
                }
            }
        }

        seekTargetMs?.let { target ->
            Surface(
                modifier = Modifier.align(Alignment.Center),
                shape = RoundedCornerShape(12.dp),
                color = Color.Black.copy(alpha = 0.55f)
            ) {
                Column(
                    modifier = Modifier.padding(horizontal = 22.dp, vertical = 12.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text(
                        Track.formatDuration(target),
                        color = Color.White,
                        fontSize = 32.sp,
                        fontWeight = FontWeight.Bold,
                        fontFamily = FontFamily.Monospace
                    )
                    Text(
                        (if (seekDeltaMs < 0) "−" else "+") + Track.formatDuration(kotlin.math.abs(seekDeltaMs)) +
                            "   /   " + Track.formatDuration(playbackDurationMs),
                        color = accent,
                        fontSize = 13.sp,
                        fontFamily = FontFamily.Monospace
                    )
                    Text(
                        text = if (playbackDurationMs > 0L) "${(target * 100L / playbackDurationMs).coerceIn(0L, 100L)}%" else "0%",
                        color = Color.White.copy(alpha = 0.88f),
                        fontSize = 11.sp,
                        fontFamily = FontFamily.Monospace
                    )
                }
            }
        }

        seekFeedback?.let { message ->
            Surface(
                modifier = Modifier.align(Alignment.Center),
                shape = RoundedCornerShape(14.dp),
                color = Color.Black.copy(alpha = 0.72f),
                border = androidx.compose.foundation.BorderStroke(1.dp, accent)
            ) {
                Text(
                    message,
                    color = Color.White,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier.padding(horizontal = 18.dp, vertical = 10.dp)
                )
            }
        }
        }
    }
}

@Composable
private fun VideoWideButton(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    description: String,
    onClick: () -> Unit,
    active: Boolean = false,
    accent: Color = Color.White,
    modifier: Modifier = Modifier
) {
    IconButton(
        onClick = onClick,
        modifier = modifier.sizeIn(minWidth = 48.dp, minHeight = 48.dp)
    ) {
        Icon(
            imageVector = icon,
            contentDescription = description,
            tint = if (active) accent else Color.White,
            modifier = Modifier.size(28.dp)
        )
    }
}