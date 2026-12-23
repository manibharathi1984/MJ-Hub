package com.example.ui.components

import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.media.MediaMetadataRetriever
import android.net.Uri
import androidx.compose.animation.Crossfade
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.produceState
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.example.data.artModel
import com.example.data.model.Track
import com.example.ui.theme.DimText
import com.example.ui.theme.EmberAccent
import com.example.ui.theme.InkBase
import com.example.ui.theme.InkCard
import com.example.ui.theme.InkLine
import com.example.ui.theme.IrisAccent
import com.example.ui.theme.LocalAccentColor
import com.example.ui.theme.MintAccent
import com.example.ui.theme.MjIcons
import com.example.ui.theme.RoseAccent
import com.example.ui.theme.SandAccent
import com.example.ui.theme.SkyAccent
import com.example.ui.theme.WarmWhite
import com.example.ui.theme.buttonContentColorFor
import com.example.ui.theme.mjClickable
import com.example.ui.theme.mjEnter
import com.example.ui.theme.mjShape
import com.example.viewmodel.MainViewModel
import com.example.viewmodel.Screen
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.withContext

@Composable
fun HomeScreen(viewModel: MainViewModel, onRadioSelected: (RadioStation) -> Unit = {}) {
    val tracks by viewModel.allTracks.collectAsState()
    val history by viewModel.playHistory.collectAsState()
    val current by viewModel.currentTrack.collectAsState()
    val isPlaying by viewModel.isPlaying.collectAsState()
    val position by viewModel.currentPositionMs.collectAsState()
    val duration by viewModel.durationMs.collectAsState()
    val radioRecentKeys by RadioStationStore.recents.collectAsState()
    val context = LocalContext.current
    LaunchedEffect(Unit) { RadioStationStore.load(context) }
    val accent = LocalAccentColor.current

    val audio = remember(tracks) { tracks.filter { !it.isVideo }.sortedByDescending { it.dateAdded } }
    val videos = remember(tracks) { tracks.filter { it.isVideo }.sortedByDescending { it.dateAdded } }
    val recentHistory = remember(history) { history.distinctBy { it.trackId }.take(5) }
    val recentRadio = remember(radioRecentKeys) {
        radioRecentKeys.mapNotNull { key -> tamilFmStations.firstOrNull { it.key == key } }.take(4)
    }
    val stations = if (recentRadio.isEmpty()) tamilFmStations.take(3) else recentRadio

    // Staggered entrance plays only once, while the screen first appears.
    var intro by remember { mutableStateOf(true) }
    LaunchedEffect(Unit) {
        delay(1500)
        intro = false
    }

    val hour = remember { java.util.Calendar.getInstance().get(java.util.Calendar.HOUR_OF_DAY) }
    val greeting = when {
        hour < 5 -> "LATE NIGHT"
        hour < 12 -> "GOOD MORNING"
        hour < 17 -> "GOOD AFTERNOON"
        hour < 21 -> "GOOD EVENING"
        else -> "NIGHT OWL"
    }

    val heroTrack = current ?: audio.firstOrNull()
    val titleGlow by rememberInfiniteTransition(label = "home_title_soft_glow").animateFloat(
        initialValue = 0.28f,
        targetValue = 0.82f,
        animationSpec = infiniteRepeatable(
            animation = tween(1900, easing = LinearEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "home_title_soft_glow_alpha"
    )
    val progress = if (current != null && duration > 0L) (position.toFloat() / duration).coerceIn(0f, 1f) else 0f

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(start = 18.dp, end = 18.dp, top = 8.dp, bottom = 24.dp),
        verticalArrangement = Arrangement.spacedBy(18.dp)
    ) {
        // Header
        item {
            Row(
                Modifier.fillMaxWidth().mjEnter(0, intro),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(Modifier.weight(1f)) {
                    Text(greeting, color = DimText, fontSize = 11.sp, letterSpacing = 2.sp, fontWeight = FontWeight.SemiBold)
                    Text(
                        "MJ Player",
                        color = WarmWhite,
                        fontSize = 31.sp,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.drawBehind {
                            drawCircle(
                                brush = Brush.radialGradient(
                                    colors = listOf(
                                        accent.copy(alpha = titleGlow * 0.34f),
                                        accent.copy(alpha = titleGlow * 0.12f),
                                        Color.Transparent
                                    ),
                                    center = Offset(size.width * 0.5f, size.height * 0.5f),
                                    radius = size.maxDimension * 0.9f
                                ),
                                radius = size.maxDimension * 0.9f,
                                center = Offset(size.width * 0.5f, size.height * 0.5f)
                            )
                        }
                    )
                }
                HeaderButton(MjIcons.Search, "Search", accent) { viewModel.navigateTo(Screen.SEARCH) }
                Box(Modifier.width(10.dp))
                HeaderButton(MjIcons.Tune, "Settings", accent) { viewModel.navigateTo(Screen.SETTINGS) }
            }
        }

        // Hero: continue listening
        item {
            HeroCard(
                track = heroTrack,
                hasCurrent = current != null,
                playing = isPlaying && current != null,
                progress = progress,
                positionMs = position,
                durationMs = duration,
                accent = accent,
                modifier = Modifier.mjEnter(1, intro),
                onToggle = {
                    if (current != null) viewModel.togglePlayPause()
                    else heroTrack?.let {
                        viewModel.playTrack(it)
                        viewModel.navigateTo(Screen.PLAYER)
                    } ?: viewModel.navigateTo(Screen.SETTINGS)
                },
                onOpen = {
                    if (current != null) viewModel.navigateTo(Screen.PLAYER)
                    else heroTrack?.let {
                        viewModel.playTrack(it)
                        viewModel.navigateTo(Screen.PLAYER)
                    } ?: viewModel.navigateTo(Screen.SETTINGS)
                }
            )
        }

        // Audio / Video / FM
        item {
            Row(
                Modifier.fillMaxWidth().mjEnter(2, intro),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                SourceTile(
                    "Audio", "${audio.size} songs", MjIcons.Audio, EmberAccent,
                    RoundedCornerShape(topStart = 22.dp, topEnd = 22.dp, bottomEnd = 22.dp, bottomStart = 6.dp),
                    Modifier.weight(1f)
                ) { viewModel.navigateTo(Screen.AUDIO) }
                SourceTile(
                    "Video", "${videos.size} clips", MjIcons.Video, IrisAccent,
                    RoundedCornerShape(topStart = 22.dp, topEnd = 6.dp, bottomEnd = 22.dp, bottomStart = 22.dp),
                    Modifier.weight(1f)
                ) { viewModel.navigateTo(Screen.VIDEO) }
                SourceTile(
                    "FM", "Live", MjIcons.Radio, MintAccent,
                    RoundedCornerShape(topStart = 22.dp, topEnd = 22.dp, bottomEnd = 6.dp, bottomStart = 22.dp),
                    Modifier.weight(1f)
                ) { viewModel.navigateTo(Screen.RADIO) }
            }
        }

        // Quick access
        item {
            Column(Modifier.fillMaxWidth().mjEnter(3, intro), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    QuickChip("Playlists", MjIcons.Playlist, SandAccent, Modifier.weight(1f)) { viewModel.navigateTo(Screen.PLAYLISTS) }
                    QuickChip("Favourites", MjIcons.Heart, RoseAccent, Modifier.weight(1f)) { viewModel.navigateTo(Screen.FAVORITES) }
                }
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    QuickChip("History", MjIcons.History, SkyAccent, Modifier.weight(1f)) { viewModel.navigateTo(Screen.HISTORY) }
                    QuickChip("Stats", MjIcons.Stats, MintAccent, Modifier.weight(1f)) { viewModel.navigateTo(Screen.STATS) }
                }
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    QuickChip("Albums", MjIcons.Album, IrisAccent, Modifier.weight(1f)) { viewModel.navigateTo(Screen.ALBUMS) }
                    QuickChip("Artists", MjIcons.Artist, EmberAccent, Modifier.weight(1f)) { viewModel.navigateTo(Screen.ARTISTS) }
                }
            }
        }

        // Recently added audio
        item {
            Column(Modifier.mjEnter(6, intro), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                SectionTitle("RECENTLY ADDED", EmberAccent, "Open audio") { viewModel.navigateTo(Screen.AUDIO) }
                if (audio.isEmpty()) {
                    EmptyPanel("No audio tracks found in your library")
                } else {
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                        items(audio.take(10), key = { it.id }) { track ->
                            AudioCard(track) {
                                viewModel.playTrack(track)
                                viewModel.navigateTo(Screen.PLAYER)
                            }
                        }
                    }
                }
            }
        }


        // Videos
        item {
            Column(Modifier.mjEnter(4, intro), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                SectionTitle("RECENT VIDEOS", IrisAccent, "All videos") { viewModel.navigateTo(Screen.VIDEO) }
                if (videos.isEmpty()) {
                    EmptyPanel("No videos found in your library")
                } else {
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                        items(videos.take(10), key = { it.id }) { track ->
                            VideoCard(track) {
                                viewModel.playTrack(track)
                                viewModel.navigateTo(Screen.PLAYER)
                            }
                        }
                    }
                }
            }
        }


        // FM
        item {
            Column(Modifier.mjEnter(5, intro), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                SectionTitle(
                    if (recentRadio.isEmpty()) "LIVE FM" else "RECENT FM",
                    MintAccent, "All stations"
                ) { viewModel.navigateTo(Screen.RADIO) }
                stations.forEach { station -> StationRow(station) { onRadioSelected(station) } }
            }
        }

        // History
        item {
            Column(Modifier.mjEnter(7, intro), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                SectionTitle("PLAYED BEFORE", SkyAccent, "View history") { viewModel.navigateTo(Screen.HISTORY) }
                if (recentHistory.isEmpty()) {
                    EmptyPanel("Your played media will appear here")
                } else {
                    recentHistory.forEach { item ->
                        HistoryRow(item.title, item.artist, item.albumArtUri) { viewModel.navigateTo(Screen.HISTORY) }
                    }
                }
            }
        }
    }
}

// ---------------------------------------------------------------------------------------------

@Composable
private fun HeaderButton(icon: ImageVector, description: String, accent: Color, onClick: () -> Unit) {
    val shape = mjShape(14.dp, 4.dp)
    Box(
        Modifier
            .mjClickable(pressedScale = 0.86f, onClick = onClick)
            .clip(shape)
            .background(InkCard)
            .border(1.dp, InkLine, shape)
            .size(44.dp),
        contentAlignment = Alignment.Center
    ) {
        Icon(icon, contentDescription = description, tint = accent, modifier = Modifier.size(22.dp))
    }
}

@Composable
private fun HeroCard(
    track: Track?,
    hasCurrent: Boolean,
    playing: Boolean,
    progress: Float,
    positionMs: Long,
    durationMs: Long,
    accent: Color,
    modifier: Modifier,
    onToggle: () -> Unit,
    onOpen: () -> Unit
) {
    val shape = mjShape(28.dp, 8.dp)
    val fg = buttonContentColorFor(accent)
    val p by animateFloatAsState(progress, tween(300, easing = LinearEasing), label = "heroProgress")
    Column(
        modifier
            .fillMaxWidth()
            .mjClickable(pressedScale = 0.97f, onClick = onOpen)
            .clip(shape)
            .background(accent)
            .padding(16.dp)
    ) {
        Text(
            if (track == null) "WELCOME" else if (hasCurrent) "CONTINUE LISTENING" else "JUMP IN",
            color = fg.copy(alpha = 0.75f), fontSize = 11.sp, letterSpacing = 2.sp, fontWeight = FontWeight.Bold
        )
        Row(Modifier.padding(top = 12.dp), verticalAlignment = Alignment.CenterVertically) {
            Box(
                Modifier.size(78.dp).clip(mjShape(20.dp, 6.dp)).background(fg.copy(alpha = 0.18f)),
                contentAlignment = Alignment.Center
            ) {
                Icon(MjIcons.Audio, null, tint = fg.copy(alpha = 0.7f), modifier = Modifier.size(34.dp))
                if (track != null) {
                    AsyncImage(
                        model = track.artModel,
                        contentDescription = null,
                        contentScale = ContentScale.Crop,
                        modifier = Modifier.fillMaxSize()
                    )
                }
            }
            Column(Modifier.weight(1f).padding(horizontal = 14.dp)) {
                Text(
                    track?.title ?: "Nothing to play yet",
                    color = fg, fontSize = 18.sp, fontWeight = FontWeight.Bold,
                    maxLines = 1, overflow = TextOverflow.Ellipsis
                )
                Text(
                    track?.artist ?: "Add a music folder in Settings",
                    color = fg.copy(alpha = 0.75f), fontSize = 13.sp,
                    maxLines = 1, overflow = TextOverflow.Ellipsis
                )
            }
            Box(
                Modifier
                    .mjClickable(pressedScale = 0.86f, onClick = onToggle)
                    .clip(CircleShape)
                    .background(fg)
                    .size(54.dp),
                contentAlignment = Alignment.Center
            ) {
                Crossfade(targetState = if (track == null) 2 else if (playing) 1 else 0, label = "heroIcon") { state ->
                    Icon(
                        when (state) {
                            1 -> MjIcons.Pause
                            2 -> MjIcons.Tune
                            else -> MjIcons.Play
                        },
                        contentDescription = if (playing) "Pause" else "Play",
                        tint = accent,
                        modifier = Modifier.size(26.dp)
                    )
                }
            }
        }
        if (hasCurrent) {
            Box(
                Modifier
                    .padding(top = 16.dp)
                    .fillMaxWidth()
                    .height(5.dp)
                    .clip(RoundedCornerShape(3.dp))
                    .background(fg.copy(alpha = 0.22f))
            ) {
                Box(
                    Modifier
                        .fillMaxWidth(p)
                        .fillMaxHeight()
                        .clip(RoundedCornerShape(3.dp))
                        .background(fg)
                )
            }
            Row(Modifier.fillMaxWidth().padding(top = 4.dp), horizontalArrangement = Arrangement.SpaceBetween) {
                Text(Track.formatDuration(positionMs), color = fg.copy(alpha = 0.75f), fontSize = 11.sp)
                Text(Track.formatDuration(durationMs), color = fg.copy(alpha = 0.75f), fontSize = 11.sp)
            }
        }
    }
}

@Composable
private fun SourceTile(
    title: String,
    subtitle: String,
    icon: ImageVector,
    color: Color,
    shape: Shape,
    modifier: Modifier,
    onClick: () -> Unit
) {
    Box(
        modifier
            .height(120.dp)
            .mjClickable(pressedScale = 0.92f, onClick = onClick)
            .clip(shape)
            .background(color.copy(alpha = 0.14f))
            .border(1.dp, color.copy(alpha = 0.4f), shape)
    ) {
        Icon(
            icon, null,
            tint = color.copy(alpha = 0.12f),
            modifier = Modifier.align(Alignment.BottomEnd).offset(x = 16.dp, y = 16.dp).size(88.dp)
        )
        Column(
            Modifier.fillMaxSize().padding(12.dp),
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            Box(
                Modifier.size(38.dp).clip(mjShape(12.dp, 4.dp)).background(color),
                contentAlignment = Alignment.Center
            ) {
                Icon(icon, null, tint = InkBase, modifier = Modifier.size(21.dp))
            }
            Column {
                Text(title, color = WarmWhite, fontSize = 16.sp, fontWeight = FontWeight.Bold, maxLines = 1)
                Text(subtitle, color = DimText, fontSize = 11.sp, maxLines = 1)
            }
        }
    }
}

@Composable
private fun QuickChip(label: String, icon: ImageVector, color: Color, modifier: Modifier, onClick: () -> Unit) {
    val shape = mjShape(16.dp, 5.dp)
    Row(
        modifier
            .mjClickable(onClick = onClick)
            .clip(shape)
            .background(InkCard.copy(alpha = 0.92f))
            .border(1.dp, InkLine, shape)
            .padding(horizontal = 14.dp, vertical = 13.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(icon, null, tint = color, modifier = Modifier.size(21.dp))
        Text(
            label, color = WarmWhite, fontSize = 13.sp, fontWeight = FontWeight.SemiBold,
            maxLines = 1, overflow = TextOverflow.Ellipsis,
            modifier = Modifier.padding(start = 10.dp)
        )
    }
}

@Composable
private fun SectionTitle(title: String, color: Color, action: String? = null, onAction: (() -> Unit)? = null) {
    Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
        Box(Modifier.size(width = 4.dp, height = 16.dp).clip(RoundedCornerShape(2.dp)).background(color))
        Text(
            title, color = WarmWhite, fontSize = 13.sp, fontWeight = FontWeight.Bold, letterSpacing = 1.4.sp,
            modifier = Modifier.padding(start = 10.dp).weight(1f)
        )
        if (action != null && onAction != null) {
            Text(
                action, color = color, fontSize = 12.sp, fontWeight = FontWeight.SemiBold,
                modifier = Modifier.mjClickable(onClick = onAction).padding(horizontal = 8.dp, vertical = 6.dp)
            )
        }
    }
}

@Composable
private fun EmptyPanel(message: String) {
    val shape = mjShape(16.dp, 5.dp)
    Text(
        message, color = DimText, fontSize = 12.sp,
        modifier = Modifier
            .fillMaxWidth()
            .clip(shape)
            .background(InkCard.copy(alpha = 0.92f))
            .border(1.dp, InkLine, shape)
            .padding(18.dp)
    )
}

@Composable
private fun StationRow(station: RadioStation, onClick: () -> Unit) {
    val shape = mjShape(18.dp, 5.dp)
    val pulse by rememberInfiniteTransition(label = "live").animateFloat(
        initialValue = 0.35f, targetValue = 1f,
        animationSpec = infiniteRepeatable(tween(900), RepeatMode.Reverse),
        label = "livePulse"
    )
    Row(
        Modifier
            .fillMaxWidth()
            .mjClickable(pressedScale = 0.97f, onClick = onClick)
            .clip(shape)
            .background(InkCard.copy(alpha = 0.92f))
            .border(1.dp, InkLine, shape)
            .padding(10.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(
            Modifier.size(44.dp).clip(mjShape(14.dp, 4.dp)).background(MintAccent.copy(alpha = 0.16f)),
            contentAlignment = Alignment.Center
        ) { Icon(MjIcons.Radio, null, tint = MintAccent, modifier = Modifier.size(23.dp)) }
        Column(Modifier.weight(1f).padding(horizontal = 12.dp)) {
            Text(station.name, color = WarmWhite, fontSize = 13.sp, fontWeight = FontWeight.SemiBold, maxLines = 1, overflow = TextOverflow.Ellipsis)
            Text(station.city + " · " + station.frequency, color = DimText, fontSize = 11.sp, maxLines = 1)
        }
        Box(Modifier.size(7.dp).alpha(pulse).clip(CircleShape).background(MintAccent))
        Text("LIVE", color = MintAccent, fontSize = 10.sp, fontWeight = FontWeight.Bold, modifier = Modifier.padding(start = 5.dp, end = 4.dp))
    }
}

@Composable
private fun HistoryRow(title: String, artist: String, artUri: String?, onClick: () -> Unit) {
    val shape = mjShape(18.dp, 5.dp)
    Row(
        Modifier
            .fillMaxWidth()
            .mjClickable(pressedScale = 0.97f, onClick = onClick)
            .clip(shape)
            .background(InkCard.copy(alpha = 0.92f))
            .border(1.dp, InkLine, shape)
            .padding(10.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(
            Modifier.size(44.dp).clip(mjShape(14.dp, 4.dp)).background(SkyAccent.copy(alpha = 0.14f)),
            contentAlignment = Alignment.Center
        ) {
            Icon(MjIcons.History, null, tint = SkyAccent, modifier = Modifier.size(22.dp))
            AsyncImage(model = artUri, contentDescription = null, contentScale = ContentScale.Crop, modifier = Modifier.fillMaxSize())
        }
        Column(Modifier.weight(1f).padding(start = 12.dp)) {
            Text(title, color = WarmWhite, fontSize = 13.sp, fontWeight = FontWeight.SemiBold, maxLines = 1, overflow = TextOverflow.Ellipsis)
            Text(artist, color = DimText, fontSize = 11.sp, maxLines = 1, overflow = TextOverflow.Ellipsis)
        }
    }
}

@Composable
private fun AudioCard(track: Track, onClick: () -> Unit) {
    Column(Modifier.width(116.dp).mjClickable(pressedScale = 0.92f, onClick = onClick)) {
        Box(
            Modifier.size(116.dp).clip(mjShape(22.dp, 6.dp)).background(EmberAccent.copy(alpha = 0.14f)),
            contentAlignment = Alignment.Center
        ) {
            Icon(MjIcons.Audio, null, tint = EmberAccent.copy(alpha = 0.6f), modifier = Modifier.size(34.dp))
            TrackArtwork(track, Modifier.fillMaxSize(), ContentScale.Crop)
        }
        Text(
            track.title, color = WarmWhite, fontSize = 12.sp, fontWeight = FontWeight.SemiBold,
            maxLines = 1, overflow = TextOverflow.Ellipsis, modifier = Modifier.padding(top = 8.dp)
        )
        Text(track.artist, color = DimText, fontSize = 11.sp, maxLines = 1, overflow = TextOverflow.Ellipsis)
    }
}

@Composable
private fun VideoCard(track: Track, onClick: () -> Unit) {
    Column(Modifier.width(176.dp).mjClickable(pressedScale = 0.93f, onClick = onClick)) {
        Box(
            Modifier
                .fillMaxWidth()
                .height(102.dp)
                .clip(RoundedCornerShape(topStart = 22.dp, topEnd = 6.dp, bottomEnd = 22.dp, bottomStart = 22.dp))
                .background(IrisAccent.copy(alpha = 0.16f))
        ) {
            TrackArtwork(track, Modifier.fillMaxSize(), ContentScale.Crop)
            Box(
                Modifier.align(Alignment.Center).size(36.dp).clip(CircleShape).background(InkBase.copy(alpha = 0.7f)),
                contentAlignment = Alignment.Center
            ) { Icon(MjIcons.Play, null, tint = IrisAccent, modifier = Modifier.size(20.dp)) }
            Text(
                track.formattedDuration, color = WarmWhite, fontSize = 10.sp, fontWeight = FontWeight.SemiBold,
                modifier = Modifier
                    .align(Alignment.BottomEnd)
                    .padding(8.dp)
                    .clip(mjShape(8.dp, 3.dp))
                    .background(InkBase.copy(alpha = 0.75f))
                    .padding(horizontal = 7.dp, vertical = 3.dp)
            )
        }
        Text(
            track.title, color = WarmWhite, fontSize = 12.sp, fontWeight = FontWeight.SemiBold,
            maxLines = 1, overflow = TextOverflow.Ellipsis, modifier = Modifier.padding(top = 8.dp)
        )
    }
}

/** Embedded art for audio, a still frame for video. */
@Composable
private fun TrackArtwork(track: Track, modifier: Modifier, contentScale: ContentScale) {
    val context = LocalContext.current
    val bitmap by produceState<Bitmap?>(initialValue = null, track.contentUri, track.albumArtUri) {
        value = withContext(Dispatchers.IO) {
            var result: Bitmap? = null
            val retriever = MediaMetadataRetriever()
            try {
                retriever.setDataSource(context, Uri.parse(track.contentUri))
                if (track.isVideo) {
                    result = retriever.getFrameAtTime(1_000_000L, MediaMetadataRetriever.OPTION_CLOSEST_SYNC)
                } else {
                    val bytes = retriever.embeddedPicture
                    if (bytes != null) result = BitmapFactory.decodeByteArray(bytes, 0, bytes.size)
                }
            } catch (_: Exception) {
            } finally {
                runCatching { retriever.release() }
            }
            if (result == null && !track.albumArtUri.isNullOrBlank()) {
                result = runCatching {
                    context.contentResolver.openInputStream(Uri.parse(track.albumArtUri))?.use {
                        BitmapFactory.decodeStream(it)
                    }
                }.getOrNull()
            }
            result
        }
    }
    if (bitmap != null) {
        Image(
            bitmap = bitmap!!.asImageBitmap(),
            contentDescription = null,
            contentScale = contentScale,
            modifier = modifier
        )
    }
}
