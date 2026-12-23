package com.example.ui.components

import androidx.compose.animation.Crossfade
import androidx.compose.animation.core.tween
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.foundation.background
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.WindowInsetsSides
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.layout.only
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.shape.CutCornerShape
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Equalizer
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.FavoriteBorder
import androidx.compose.material.icons.filled.Lyrics
import androidx.compose.material.icons.filled.MoreVert
import androidx.compose.material.icons.filled.Pause
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Repeat
import androidx.compose.material.icons.filled.RepeatOne
import androidx.compose.material.icons.filled.Shuffle
import androidx.compose.material.icons.filled.SkipNext
import androidx.compose.material.icons.filled.SkipPrevious
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.blur
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.media3.common.Player
import coil.compose.AsyncImage
import com.example.data.artModel
import com.example.data.model.Track
import com.example.ui.theme.LocalAccentColor
import com.example.ui.theme.PrimaryText
import com.example.ui.theme.SecondaryText
import com.example.ui.theme.TerminalBorder
import com.example.ui.theme.TerminalRaisedPanel
import com.example.ui.theme.buttonContentColorFor
import com.example.viewmodel.MainViewModel
import com.example.viewmodel.Screen

/**
 * Material 3 now-playing surface. The media session and all transport operations remain owned
 * by MainViewModel/PlaybackService; this composable only presents and forwards user actions.
 */
@Composable
fun AudioPlayerContent(
    viewModel: MainViewModel,
    track: Track?,
    isPlaying: Boolean,
    isFavorite: Boolean,
    isShuffle: Boolean,
    repeatMode: Int,
    lyricsOpen: Boolean,
    techText: String,
    showRemainingTime: Boolean,
    onShowSongInfo: () -> Unit,
    onOpenHome: () -> Unit
) {
    val accent = LocalAccentColor.current
    val position by viewModel.currentPositionMs.collectAsState()
    val duration by viewModel.durationMs.collectAsState()
    val abLoopStart by viewModel.abLoopStartMs.collectAsState()
    val abLoopEnd by viewModel.abLoopEndMs.collectAsState()
    val total = (duration.takeIf { it > 0L } ?: track?.durationMs ?: 0L).coerceAtLeast(0L)
    var dragging by remember(track?.id) { mutableStateOf(false) }
    var dragFraction by remember(track?.id) { mutableStateOf(0f) }
    var showMenu by remember { mutableStateOf(false) }

    BoxWithConstraints(
        modifier = Modifier.fillMaxSize().background(MaterialTheme.colorScheme.background)
    ) {
        val landscape = maxWidth > maxHeight
        val artworkHeight = if (landscape) maxHeight * 0.34f else maxHeight * 0.43f
        val panelWidth = maxWidth.coerceAtMost(560.dp)
        Box(Modifier.fillMaxSize()) {
            Column(
                modifier = Modifier
                    .width(panelWidth)
                    .align(Alignment.Center)
                    .fillMaxSize()
                    .windowInsetsPadding(WindowInsets.navigationBars)
                    .then(if (landscape) Modifier.verticalScroll(rememberScrollState()) else Modifier)
                    .padding(vertical = 0.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = if (landscape) Arrangement.Top else Arrangement.SpaceBetween
            ) {
                if (track == null) {
                    Box(
                        modifier = Modifier.fillMaxWidth().height(64.dp).windowInsetsPadding(WindowInsets.statusBars),
                        contentAlignment = Alignment.Center
                    ) {
                        Text("Now Playing", style = MaterialTheme.typography.titleLarge, color = PrimaryText, fontWeight = FontWeight.Bold)
                        IconButton(onClick = onOpenHome, modifier = Modifier.align(Alignment.CenterStart).padding(start = 12.dp)) {
                            Icon(Icons.Default.Home, contentDescription = "Home", tint = PrimaryText)
                        }
                        Box(Modifier.align(Alignment.CenterEnd).padding(end = 12.dp)) {
                            IconButton(onClick = { showMenu = true }) {
                                Icon(Icons.Default.MoreVert, contentDescription = "More options", tint = PrimaryText)
                            }
                            DropdownMenu(
                                expanded = showMenu,
                                onDismissRequest = { showMenu = false },
                                modifier = Modifier.background(Color.Black),
                                containerColor = Color.Black,
                                tonalElevation = 0.dp
                            ) {
                                DropdownMenuItem(text = { Text("Song info") }, onClick = { showMenu = false; onShowSongInfo() })
                                DropdownMenuItem(text = { Text("Equalizer") }, onClick = { showMenu = false; viewModel.openEqualizer() })
                                DropdownMenuItem(text = { Text("Sleep timer") }, onClick = { showMenu = false; viewModel.openSleepTimer() })
                                DropdownMenuItem(text = { Text("Browse library") }, onClick = { showMenu = false; viewModel.navigateTo(Screen.LIBRARY) })
                            }
                        }
                    }
                    Column(
                        modifier = Modifier.weight(1f, fill = false).fillMaxWidth().padding(vertical = 36.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Icon(Icons.Default.Equalizer, contentDescription = null, tint = accent, modifier = Modifier.size(76.dp))
                        Spacer(Modifier.height(18.dp))
                        Text("Nothing playing", color = PrimaryText, style = MaterialTheme.typography.headlineSmall)
                        Text("Choose a song from your library to get started.", color = SecondaryText, textAlign = TextAlign.Center)
                        Spacer(Modifier.height(18.dp))
                        Surface(onClick = { viewModel.navigateTo(Screen.LIBRARY) }, color = accent, shape = RoundedCornerShape(24.dp)) {
                            Text("Browse music", color = buttonContentColorFor(accent), fontWeight = FontWeight.Bold, modifier = Modifier.padding(horizontal = 24.dp, vertical = 12.dp))
                        }
                    }
                } else {
                    // The artwork is the background of the entire upper player region.
                    // This lets it continue behind the punch-hole while the header controls
                    // remain safely positioned below the camera cutout.
                    Column(
                        modifier = Modifier.fillMaxWidth()
                            .then(if (landscape) Modifier.height(artworkHeight + 58.dp) else Modifier.weight(1f)),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Box(Modifier.fillMaxSize()) {
                            if (!lyricsOpen) {
                                AsyncImage(
                                    model = track.artModel,
                                    contentDescription = "Album artwork for ${track.title}",
                                    contentScale = ContentScale.Crop,
                                    modifier = Modifier.matchParentSize()
                                )
                            }
                            Column(
                                modifier = Modifier.fillMaxSize(),
                                horizontalAlignment = Alignment.CenterHorizontally
                            ) {
                                Box(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .windowInsetsPadding(WindowInsets.safeDrawing.only(WindowInsetsSides.Top))
                                        .height(58.dp)
                                        .background(Color.Transparent),
                                    contentAlignment = Alignment.Center
                                ) {
                                    // Keep this top overlay free of a centered title: the artwork
                                    // remains visible behind the Home and overflow controls.
                                    IconButton(
                                        onClick = onOpenHome,
                                        modifier = Modifier.align(Alignment.CenterStart).padding(start = 12.dp).offset(y = (-4).dp)
                                    ) {
                                        Icon(Icons.Default.Home, contentDescription = "Home", tint = PrimaryText)
                                    }
                                    Box(Modifier.align(Alignment.CenterEnd).padding(end = 12.dp).offset(y = (-4).dp)) {
                                        IconButton(onClick = { showMenu = true }) {
                                            Icon(Icons.Default.MoreVert, contentDescription = "More options", tint = PrimaryText)
                                        }
                                        DropdownMenu(
                                expanded = showMenu,
                                onDismissRequest = { showMenu = false },
                                modifier = Modifier.background(Color.Black),
                                containerColor = Color.Black,
                                tonalElevation = 0.dp
                            ) {
                                            DropdownMenuItem(text = { Text("Song info") }, onClick = { showMenu = false; onShowSongInfo() })
                                            DropdownMenuItem(text = { Text("Equalizer") }, onClick = { showMenu = false; viewModel.openEqualizer() })
                                            DropdownMenuItem(text = { Text("Sleep timer") }, onClick = { showMenu = false; viewModel.openSleepTimer() })
                                            DropdownMenuItem(
                                                text = {
                                                    Text(
                                                        when {
                                                            abLoopStart == null -> "A–B Loop: Set A"
                                                            abLoopEnd == null -> "A–B Loop: Set B (" + Track.formatDuration(abLoopStart ?: 0L) + ")"
                                                            else -> "A–B Loop: Clear"
                                                        }
                                                    )
                                                },
                                                onClick = { viewModel.setAbLoop() }
                                            )
                                            DropdownMenuItem(text = { Text("Add to playlist") }, onClick = { showMenu = false; track?.let(viewModel::setTrackToAddToPlaylist) })
                                            DropdownMenuItem(text = { Text("Browse library") }, onClick = { showMenu = false; viewModel.navigateTo(Screen.LIBRARY) })
                                        }
                                    }
                                }
                                Box(
                                    modifier = Modifier.fillMaxWidth().weight(1f),
                                    contentAlignment = Alignment.Center
                                ) {
                                    if (lyricsOpen) {
                                        LyricsPanel(viewModel, Modifier.fillMaxSize())
                                    }
                                }
                            }
                        }
                    }

                    // Keep song information on the left and the two icon-only actions on the right.
                    Row(
                        modifier = Modifier.fillMaxWidth()
                            .background(MaterialTheme.colorScheme.background)
                            .padding(horizontal = 22.dp, vertical = 12.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(
                            modifier = Modifier.weight(1f),
                            horizontalAlignment = Alignment.Start
                        ) {
                            Text(track.title, color = PrimaryText, style = MaterialTheme.typography.headlineSmall,
                                fontSize = 25.sp, fontWeight = FontWeight.Bold, maxLines = 1, overflow = TextOverflow.Ellipsis)
                            Text(
                                listOf(track.artist, track.album.takeIf { it.isNotBlank() && it != track.title }).filterNotNull().joinToString(" · "),
                                color = SecondaryText, style = MaterialTheme.typography.bodyLarge, fontSize = 15.sp,
                                maxLines = 1, overflow = TextOverflow.Ellipsis
                            )
                        }
                        Spacer(Modifier.width(24.dp))
                        Row(
                            horizontalArrangement = Arrangement.spacedBy(12.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            PlayerUtilityButton(Icons.Default.Lyrics, "Lyrics", lyricsOpen, accent, "lyrics_button", size = 38.dp) {
                                if (lyricsOpen) viewModel.closeLyrics() else viewModel.openLyrics()
                            }
                            PlayerUtilityButton(
                                if (isFavorite) Icons.Default.Favorite else Icons.Default.FavoriteBorder,
                                "Favorite", isFavorite, accent, "favorite_button", size = 38.dp
                            ) { track?.let { viewModel.toggleFavorite(it.id) } }
                        }
                    }

                    Column(Modifier.fillMaxWidth().padding(horizontal = 22.dp).padding(top = 18.dp)) {
                        val fraction = if (total > 0L) (if (dragging) dragFraction else position.toFloat() / total).coerceIn(0f, 1f) else 0f
                        // Animate a continuous phase so the waveform visibly travels while audio is displayed.
                        val waveformPhase by rememberInfiniteTransition(label = "audio_waveform")
                            .animateFloat(
                                initialValue = 0f,
                                targetValue = (2f * Math.PI).toFloat(),
                                animationSpec = infiniteRepeatable(
                                    animation = tween(durationMillis = 850, easing = LinearEasing),
                                    repeatMode = RepeatMode.Restart
                                ),
                                label = "audio_waveform_phase"
                            )
                        // Read the phase during composition so every animation frame invalidates
                        // the Canvas content instead of leaving a captured, static draw value.
                        val visibleWavePhase = if (isPlaying) waveformPhase else 0f
                        Box(Modifier.fillMaxWidth().height(38.dp)) {
                            Canvas(Modifier.fillMaxSize().padding(horizontal = 8.dp, vertical = 7.dp)) {
                                val bars = 72
                                val gap = 2.dp.toPx()
                                val barWidth = ((size.width - gap * (bars - 1)) / bars).coerceAtLeast(1f)
                                for (i in 0 until bars) {
                                    val travel = i * 0.22f - visibleWavePhase
                                    val envelope = (0.5f + 0.5f * kotlin.math.sin(travel)).coerceIn(0f, 1f)
                                    val detail = 0.5f + 0.5f * kotlin.math.sin(i * 0.51f + visibleWavePhase * 1.7f)
                                    val wave = (0.12f + envelope * 0.66f + detail * 0.22f).coerceIn(0.08f, 1f)
                                    val barHeight = size.height * (0.12f + wave * 0.88f)
                                    val x = i * (barWidth + gap)
                                    val y = (size.height - barHeight) / 2f
                                    val played = i.toFloat() / bars <= fraction
                                    drawRoundRect(
                                        color = if (played) accent else accent.copy(alpha = 0.28f),
                                        topLeft = Offset(x, y),
                                        size = Size(barWidth, barHeight),
                                        cornerRadius = CornerRadius(barWidth / 2f)
                                    )
                                }
                            }
                            Slider(
                                value = fraction,
                                onValueChange = { dragging = true; dragFraction = it },
                                onValueChangeFinished = {
                                    viewModel.seekTo((dragFraction * total).toLong())
                                    dragging = false
                                },
                                modifier = Modifier.fillMaxSize().testTag("player_seek_slider"),
                                colors = SliderDefaults.colors(
                                    thumbColor = Color.Transparent,
                                    activeTrackColor = Color.Transparent,
                                    inactiveTrackColor = Color.Transparent,
                                    activeTickColor = Color.Transparent,
                                    inactiveTickColor = Color.Transparent
                                )
                            )
                        }
                        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                            Text(Track.formatDuration(if (dragging) (dragFraction * total).toLong() else position), color = SecondaryText, style = MaterialTheme.typography.labelMedium)
                            Spacer(Modifier.width(8.dp))
                            Text(
                                if (showRemainingTime) "-${Track.formatDuration((total - position).coerceAtLeast(0L))}" else Track.formatDuration(total),
                                color = SecondaryText,
                                style = MaterialTheme.typography.labelMedium,
                                modifier = Modifier.clickable { viewModel.setShowRemainingTime(!showRemainingTime) }
                            )
                        }
                    }

                    // All five playback controls share one balanced row.
                    Row(
                        modifier = Modifier.fillMaxWidth().padding(horizontal = 14.dp).padding(top = 18.dp, bottom = 14.dp),
                        horizontalArrangement = Arrangement.SpaceEvenly,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        TransportButton(Icons.Default.Shuffle, "Shuffle", Modifier.size(48.dp).testTag("shuffle_button"), Color.Transparent, if (isShuffle) accent else PrimaryText, iconSize = 27.dp) { viewModel.toggleShuffle() }
                        TransportButton(Icons.Default.SkipPrevious, "Previous", Modifier.size(48.dp).testTag("previous_button"), Color.Transparent, PrimaryText, iconSize = 31.dp) { viewModel.skipToPrevious() }
                        TransportButton(if (isPlaying) Icons.Default.Pause else Icons.Default.PlayArrow, if (isPlaying) "Pause" else "Play", Modifier.size(64.dp).testTag("play_pause_button"), accent.copy(alpha = 0.22f), Color.White, iconSize = 38.dp) { viewModel.togglePlayPause() }
                        TransportButton(Icons.Default.SkipNext, "Next", Modifier.size(48.dp).testTag("next_button"), Color.Transparent, PrimaryText, iconSize = 31.dp) { viewModel.skipToNext() }
                        val repeatIcon = if (repeatMode == Player.REPEAT_MODE_ONE) Icons.Default.RepeatOne else Icons.Default.Repeat
                        TransportButton(repeatIcon, "Repeat", Modifier.size(48.dp).testTag("repeat_button"), Color.Transparent, if (repeatMode != Player.REPEAT_MODE_OFF) accent else PrimaryText, iconSize = 27.dp) { viewModel.toggleRepeatMode() }
                    }
                }
            }
        }
    }
}

@Composable
private fun TransportButton(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    description: String,
    modifier: Modifier,
    background: Color,
    foreground: Color,
    iconSize: androidx.compose.ui.unit.Dp = 32.dp,
    onClick: () -> Unit
) {
    Surface(onClick = onClick, modifier = modifier, shape = CircleShape, color = background,
        border = if (background == Color.Transparent) null else androidx.compose.foundation.BorderStroke(1.dp, foreground.copy(alpha = 0.30f)),
        tonalElevation = 0.dp) {
        Box(contentAlignment = Alignment.Center) {
            Icon(icon, contentDescription = description, tint = foreground, modifier = Modifier.size(iconSize))
        }
    }
}

@Composable
private fun PlayerUtilityButton(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    description: String,
    active: Boolean,
    accent: Color,
    testTag: String? = null,
    size: androidx.compose.ui.unit.Dp = 46.dp,
    onClick: () -> Unit
) {
    Surface(
        onClick = onClick,
        shape = CircleShape,
        color = Color.Transparent,
        border = null,
        tonalElevation = 0.dp,
        modifier = Modifier.size(size).then(if (testTag != null) Modifier.testTag(testTag) else Modifier)
    ) {
        Box(contentAlignment = Alignment.Center) {
            Icon(icon, contentDescription = description, tint = if (active) accent else PrimaryText, modifier = Modifier.size(26.dp))
        }
    }
}
