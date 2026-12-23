package com.example.ui.components

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.gestures.detectHorizontalDragGestures
import androidx.compose.ui.input.pointer.PointerEventPass
import androidx.compose.ui.input.pointer.positionChange
import androidx.compose.foundation.Canvas
import androidx.compose.ui.geometry.Offset
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.runtime.snapshotFlow
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.FavoriteBorder
import androidx.compose.material.icons.filled.Pause
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.PowerSettingsNew
import androidx.compose.material.icons.filled.Radio
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.SkipNext
import androidx.compose.material.icons.filled.SkipPrevious
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.tween
import androidx.compose.animation.core.RepeatMode
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.platform.LocalContext
import androidx.media3.common.AudioAttributes
import androidx.media3.common.C
import androidx.media3.common.MediaItem
import androidx.media3.common.Player
import androidx.media3.datasource.DefaultHttpDataSource
import androidx.media3.exoplayer.ExoPlayer
import androidx.media3.exoplayer.source.DefaultMediaSourceFactory
import com.example.service.PlaybackService
import kotlinx.coroutines.delay
import com.example.ui.theme.LocalAccentColor
import com.example.ui.theme.PrimaryText
import com.example.ui.theme.SecondaryText
import com.example.ui.theme.TerminalBorder
import com.example.ui.theme.TerminalRaisedPanel
import com.example.ui.theme.buttonContentColorFor

data class RadioStation(
    val name: String,
    val city: String,
    val frequency: String,
    val streamUrls: List<String>,
    val category: String = "Private FM"
) {
    val key: String get() = "$name|$city"
}

private const val privateFmStreamHost = "http://radios.crabdance.com:8002"

private fun air(name: String, city: String, frequency: String, stream: String) = RadioStation(
    name, city, frequency, listOf(stream), "Akashvani"
)

val tamilFmStations = listOf(
    // User-tested primary stream. Keep this first so the player starts with the known-good URL.
    RadioStation("Suryan FM", "Chennai", "93.5 MHz", listOf("$privateFmStreamHost/2")),
    // User-provided private FM endpoints; unverified stations automatically advance on stream errors.
    RadioStation("Hello FM", "Chennai", "106.4 MHz", listOf("$privateFmStreamHost/3")),
    RadioStation("Radio Mirchi", "Chennai", "98.3 MHz", listOf("$privateFmStreamHost/1")),

    air("Akashvani Tamil Nadu", "Tamil Nadu", "720 kHz", "https://radio.wavespb.com/live/d533f2af4f49bd6f/d533f2af4f49bd6f.m3u8"),
    air("FM Gold Chennai", "Chennai", "100.1 MHz", "https://radio.wavespb.com/live/84ad819b3f45dc08/84ad819b3f45dc08.m3u8"),
    air("FM Rainbow Chennai", "Chennai", "101.4 MHz", "https://radio.wavespb.com/live/b20ff2fc0bb34b3d/b20ff2fc0bb34b3d.m3u8"),
    air("VB Tamil Chennai", "Chennai", "102.3 MHz", "https://radio.wavespb.com/live/f893db91dedcb4ab/f893db91dedcb4ab.m3u8"),
    air("Akashvani Coimbatore", "Coimbatore", "999 kHz", "https://radio.wavespb.com/live/a6eec8ec7d6ee49d/a6eec8ec7d6ee49d.m3u8"),
    air("FM Rainbow Coimbatore", "Coimbatore", "103.0 MHz", "https://radio.wavespb.com/live/3622d8d5aa1809b2/3622d8d5aa1809b2.m3u8"),
    air("Akashvani Dharmapuri", "Dharmapuri", "102.5 MHz", "https://radio.wavespb.com/live/36378083c1be092b/36378083c1be092b.m3u8"),
    air("Akashvani Kodaikanal", "Kodaikanal", "100.5 MHz", "https://radio.wavespb.com/live/eef8fc0421c2cc48/eef8fc0421c2cc48.m3u8"),
    air("Akashvani Madurai", "Madurai", "1269 kHz", "https://radio.wavespb.com/live/5c28fdbb318c1f13/5c28fdbb318c1f13.m3u8"),
    air("Akashvani Madurai FM", "Madurai", "103.3 MHz", "https://radio.wavespb.com/live/f910c4cf0415b953/f910c4cf0415b953.m3u8"),
    air("FM Nagercoil Kumari", "Nagercoil", "101.0 MHz", "https://radio.wavespb.com/live/10c64309264eb009/10c64309264eb009.m3u8"),
    air("Akashvani Ooty", "Ooty", "101.8 MHz", "https://radio.wavespb.com/live/e2ac3971fdada7d1/e2ac3971fdada7d1.m3u8"),
    air("Akashvani Tiruchirappalli", "Tiruchirappalli", "936 kHz", "https://radio.wavespb.com/live/bd8f073da8cde368/bd8f073da8cde368.m3u8"),
    air("Akashvani Tiruchirappalli FM", "Tiruchirappalli", "102.1 MHz", "https://radio.wavespb.com/live/340834aaac8e1081/340834aaac8e1081.m3u8"),
    air("Akashvani Tirunelveli", "Tirunelveli", "1197 kHz", "https://radio.wavespb.com/live/ee7f2a29ab3b6bf9/ee7f2a29ab3b6bf9.m3u8"),
    air("FM Rainbow Tirunelveli", "Tirunelveli", "102.6 MHz", "https://radio.wavespb.com/live/a8b9f00a52568fbd/a8b9f00a52568fbd.m3u8")
)

@Composable
fun RadioScreen(
    initialStationIndex: Int? = null,
    onInitialStationConsumed: () -> Unit = {},
    onBack: () -> Unit
) {
    val context = LocalContext.current
    val accent = LocalAccentColor.current
    val radioAccent = Color(0xFFE53935)
    val glassMode = MaterialTheme.colorScheme.background == Color.Transparent
    val radioPanelColor = if (glassMode) Color(0xA8101018) else MaterialTheme.colorScheme.surfaceContainer
    val radioListPanelColor = if (glassMode) Color(0x99101018) else MaterialTheme.colorScheme.surfaceContainer.copy(alpha = 0.75f)
    var selectedIndex by remember { mutableStateOf(initialStationIndex ?: tamilFmStations.indexOfFirst { it.name == "Suryan FM" }.coerceAtLeast(0)) }
    var selectedCategory by remember { mutableStateOf("All") }
    var searchOpen by remember { mutableStateOf(false) }
    var searchQuery by remember { mutableStateOf("") }
    var isPlaying by remember { mutableStateOf(false) }
    var radioEnabled by remember { mutableStateOf(false) }
    val livePulse = rememberInfiniteTransition(label = "livePulse").animateFloat(initialValue = 0.35f, targetValue = 1f, animationSpec = infiniteRepeatable(animation = tween(700), repeatMode = RepeatMode.Reverse), label = "livePulseAlpha").value
    var playbackError by remember { mutableStateOf<String?>(null) }
    var service by remember { mutableStateOf(PlaybackService.instance) }
    val player = service?.player
    val selected = tamilFmStations.getOrNull(selectedIndex)
    val categories = listOf("All", "Akashvani", "Private FM")
    val matchingStations = tamilFmStations.filter { station ->
        (selectedCategory == "All" || station.category == selectedCategory) &&
            (searchQuery.isBlank() || station.name.contains(searchQuery, ignoreCase = true) ||
                station.city.contains(searchQuery, ignoreCase = true))
    }
    val tunerStations = matchingStations.ifEmpty { tamilFmStations }

    DisposableEffect(player) {
        val listener = object : Player.Listener {
            override fun onIsPlayingChanged(playing: Boolean) {
                isPlaying = playing && service?.isRadioActive() == true
            }
            override fun onPlayerError(error: androidx.media3.common.PlaybackException) {
                isPlaying = false
                playbackError = "Connection unavailable. Trying an alternate stream..."
            }
        }
        player?.addListener(listener)
        onDispose { player?.removeListener(listener) }
    }

    LaunchedEffect(service) {
        isPlaying = service?.isRadioActive() == true && service?.player?.isPlaying == true
        radioEnabled = service?.isRadioActive() == true
    }

    LaunchedEffect(Unit) {
        RadioStationStore.load(context)
        while (service == null) {
            delay(100)
            service = PlaybackService.instance
        }
        val activeKey = RadioStationStore.lastPlayedKey(context)
        val restoredIndex = tamilFmStations.indexOfFirst { it.key == activeKey }
        if (initialStationIndex == null && restoredIndex >= 0) selectedIndex = restoredIndex
        radioEnabled = service?.isRadioActive() == true
        isPlaying = radioEnabled && service?.player?.isPlaying == true
    }

    LaunchedEffect(initialStationIndex) {
        if (initialStationIndex != null) {
            selectedIndex = initialStationIndex.coerceIn(tamilFmStations.indices)
            onInitialStationConsumed()
        }
    }

    fun chooseStation(index: Int) {
        selectedIndex = index.coerceIn(tamilFmStations.indices)
        playbackError = null
        searchOpen = false
        searchQuery = ""
        RadioStationStore.recordRecent(context, tamilFmStations[selectedIndex].key)
        if (radioEnabled) {
            val station = tamilFmStations[selectedIndex]
            RadioStationStore.recordLastPlayed(context, station.key)
            if (station.streamUrls.isNotEmpty()) service?.playRadioStation(station.name, station.city, station.streamUrls)
            else playbackError = "This station stream is currently unavailable."
        }
    }


    BackHandler(enabled = searchOpen) {
        searchOpen = false
        searchQuery = ""
    }

    BoxWithConstraints(Modifier.fillMaxSize()) {
        val landscape = maxWidth > maxHeight
        Column(
            Modifier.fillMaxSize().background(MaterialTheme.colorScheme.background)
                .padding(horizontal = if (landscape) 14.dp else 18.dp, vertical = if (landscape) 5.dp else 12.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Row(Modifier.fillMaxWidth().height(if (landscape) 36.dp else 48.dp), verticalAlignment = Alignment.CenterVertically) {
                IconButton(onClick = onBack) {
                    Icon(Icons.Default.ArrowBack, contentDescription = "Back", tint = PrimaryText, modifier = Modifier.size(25.dp))
                }
                Icon(Icons.Default.Radio, null, tint = accent, modifier = Modifier.size(29.dp))
                Spacer(Modifier.width(10.dp))
                Text("RADIO", color = PrimaryText, style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
                Spacer(Modifier.weight(1f))
                IconButton(onClick = { searchOpen = !searchOpen; searchQuery = "" }) {
                    Icon(if (searchOpen) Icons.Default.ArrowBack else Icons.Default.Search,
                        contentDescription = "Search radio stations", tint = PrimaryText, modifier = Modifier.size(27.dp))
                }
            }
            if (searchOpen) {
                androidx.compose.material3.OutlinedTextField(
                    value = searchQuery, onValueChange = { searchQuery = it }, modifier = Modifier.fillMaxWidth(),
                    singleLine = true, placeholder = { Text("Search radio station") },
                    leadingIcon = { Icon(Icons.Default.Search, null) }
                )
                LazyColumn(Modifier.fillMaxWidth().weight(1f)) {
                    items(matchingStations, key = { it.key }) { station ->
                        Surface(onClick = { chooseStation(tamilFmStations.indexOf(station)) },
                            modifier = Modifier.fillMaxWidth().padding(vertical = 3.dp),
                            color = MaterialTheme.colorScheme.surfaceContainerHigh, shape = RoundedCornerShape(16.dp)) {
                            Column(Modifier.padding(14.dp)) {
                                Text(station.name, color = PrimaryText, fontWeight = FontWeight.SemiBold)
                                Text(station.city + " · " + station.frequency, color = SecondaryText)
                            }
                        }
                    }
                }
            } else {
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    categories.forEach { category ->
                        val active = selectedCategory == category
                        Surface(onClick = {
                            selectedCategory = category
                            if (category != "All") {
                                val first = tamilFmStations.indexOfFirst { it.category == category }
                                if (first >= 0 && selected?.category != category) chooseStation(first)
                            }
                        }, modifier = Modifier.weight(1f), shape = RoundedCornerShape(28.dp),
                            color = if (active) accent.copy(alpha = 0.22f) else Color.Transparent,
                            border = BorderStroke(if (active) 1.5.dp else 1.dp, if (active) accent else TerminalBorder)) {
                            Box(Modifier.padding(vertical = if (landscape) 7.dp else 11.dp), contentAlignment = Alignment.Center) {
                                Text(category, color = if (active) PrimaryText else SecondaryText,
                                    fontWeight = if (active) FontWeight.Bold else FontWeight.Medium,
                                    fontSize = if (landscape) 11.sp else 13.sp, maxLines = 1)
                            }
                        }
                    }
                }
                Spacer(Modifier.height(if (landscape) 8.dp else 14.dp))
                Surface(Modifier.fillMaxWidth().weight(0.92f), shape = RoundedCornerShape(26.dp),
                    color = Color.Transparent,
                    border = BorderStroke(1.dp, Color.White.copy(alpha = 0.16f)), tonalElevation = 0.dp) {
                    Box(Modifier.fillMaxSize().background(Brush.linearGradient(
                        listOf(
                            MaterialTheme.colorScheme.surface,
                            MaterialTheme.colorScheme.surfaceContainerHigh,
                            accent.copy(alpha = 0.16f),
                            MaterialTheme.colorScheme.surface
                        )
                    ))) {
                        Canvas(Modifier.fillMaxSize()) {
                            // Matching mirrored glass-ring ornaments on both sides.
                            for (n in 0..3) {
                                val diameter = size.width * 0.46f
                                val ringSize = androidx.compose.ui.geometry.Size(diameter, size.height * 0.62f)
                                val vertical = size.height * 0.10f + n * 9.dp.toPx()
                                val inset = -size.width * 0.20f - n * 10.dp.toPx()
                                val ringColor = accent.copy(alpha = 0.12f + n * 0.06f)
                                drawArc(
                                    color = ringColor,
                                    startAngle = 115f,
                                    sweepAngle = 250f,
                                    useCenter = false,
                                    topLeft = Offset(inset, vertical),
                                    size = ringSize,
                                    style = androidx.compose.ui.graphics.drawscope.Stroke(width = 2.dp.toPx())
                                )
                                drawArc(
                                    color = ringColor,
                                    startAngle = -155f,
                                    sweepAngle = 250f,
                                    useCenter = false,
                                    topLeft = Offset(size.width - diameter - inset, vertical),
                                    size = ringSize,
                                    style = androidx.compose.ui.graphics.drawscope.Stroke(width = 2.dp.toPx())
                                )
                            }
                        }
                        Column(Modifier.fillMaxSize().padding(horizontal = 12.dp, vertical = if (landscape) 6.dp else 14.dp),
                            horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.Center) {
                            Text(selected?.name ?: "Radio Station", color = PrimaryText,
                                fontSize = if (landscape) 24.sp else 31.sp, fontWeight = FontWeight.Bold,
                                maxLines = 1, overflow = TextOverflow.Ellipsis, textAlign = TextAlign.Center)
                            Spacer(Modifier.height(4.dp))
                            Text(selected?.let { it.city + " · " + it.frequency } ?: "Tamil Internet Radio",
                                color = SecondaryText, fontSize = if (landscape) 14.sp else 17.sp)
                            Spacer(Modifier.height(8.dp))
                            if (radioEnabled) {
                                Surface(shape = RoundedCornerShape(30.dp), color = Color(0xFFE53935).copy(alpha = 0.14f),
                                    border = BorderStroke(1.dp, Color(0xFFE53935).copy(alpha = 0.55f))) {
                                    Row(Modifier.padding(horizontal = 12.dp, vertical = 4.dp), verticalAlignment = Alignment.CenterVertically) {
                                        Box(Modifier.size(8.dp).background(Color(0xFFE53935).copy(alpha = livePulse), CircleShape))
                                        Spacer(Modifier.width(7.dp))
                                        Text("LIVE", color = Color(0xFFE53935), fontSize = 13.sp, fontWeight = FontWeight.Bold)
                                    }
                                }
                            }
                            if (playbackError != null) {
                                Spacer(Modifier.height(5.dp))
                                Text(playbackError!!, color = MaterialTheme.colorScheme.error,
                                    style = MaterialTheme.typography.bodySmall, textAlign = TextAlign.Center)
                            }
                            Spacer(Modifier.height(if (landscape) 8.dp else 16.dp))
                            Row(horizontalArrangement = Arrangement.spacedBy(if (landscape) 24.dp else 28.dp),
                                verticalAlignment = Alignment.CenterVertically) {
                                Surface(onClick = {
                                    val list = matchingStations.ifEmpty { tamilFmStations }
                                    val pos = list.indexOfFirst { tamilFmStations.indexOf(it) == selectedIndex }
                                    chooseStation(tamilFmStations.indexOf(list[(pos - 1 + list.size) % list.size]))
                                }, modifier = Modifier.size(if (landscape) 48.dp else 58.dp), shape = CircleShape,
                                    color = MaterialTheme.colorScheme.surfaceContainerHigh, border = BorderStroke(1.dp, TerminalBorder)) {
                                    Box(contentAlignment = Alignment.Center) {
                                        Icon(Icons.Default.SkipPrevious, "Previous station", tint = PrimaryText, modifier = Modifier.size(29.dp))
                                    }
                                }
                                Surface(onClick = {
                                    val station = selected
                                    if (station != null) {
                                        if (radioEnabled) {
                                            service?.stopRadioPlayback(); radioEnabled = false; isPlaying = false
                                        } else if (station.streamUrls.isEmpty()) {
                                            playbackError = "Connection unavailable for this station."
                                        } else {
                                            playbackError = null
                                            service?.playRadioStation(station.name, station.city, station.streamUrls)
                                            radioEnabled = true
                                            RadioStationStore.recordRecent(context, station.key)
                                            RadioStationStore.recordLastPlayed(context, station.key)
                                        }
                                    }
                                }, modifier = Modifier.size(if (landscape) 68.dp else 82.dp), shape = CircleShape,
                                    color = if (radioEnabled) Color(0xFFE53935).copy(alpha = 0.20f) else accent.copy(alpha = 0.14f),
                                    border = BorderStroke(2.dp, if (radioEnabled) Color(0xFFE53935) else accent)) {
                                    Box(contentAlignment = Alignment.Center) {
                                        Icon(if (radioEnabled) Icons.Default.Pause else Icons.Default.PlayArrow,
                                            if (radioEnabled) "Pause radio" else "Play radio",
                                            tint = if (radioEnabled) Color(0xFFE53935) else accent, modifier = Modifier.size(if (landscape) 34.dp else 40.dp))
                                    }
                                }
                                Surface(onClick = {
                                    val list = matchingStations.ifEmpty { tamilFmStations }
                                    val pos = list.indexOfFirst { tamilFmStations.indexOf(it) == selectedIndex }
                                    chooseStation(tamilFmStations.indexOf(list[(pos + 1) % list.size]))
                                }, modifier = Modifier.size(if (landscape) 48.dp else 58.dp), shape = CircleShape,
                                    color = MaterialTheme.colorScheme.surfaceContainerHigh, border = BorderStroke(1.dp, TerminalBorder)) {
                                    Box(contentAlignment = Alignment.Center) {
                                        Icon(Icons.Default.SkipNext, "Next station", tint = PrimaryText, modifier = Modifier.size(29.dp))
                                    }
                                }
                            }
                        }
                    }
                }
                Spacer(Modifier.height(if (landscape) 7.dp else 10.dp))
                // Station selection is explicit: scrolling the list never silently changes
                // the selected station back to whichever row happens to sit at the viewport centre.
                Surface(Modifier.fillMaxWidth().weight(1f), shape = RoundedCornerShape(22.dp),
                    color = radioListPanelColor,
                    border = BorderStroke(1.dp, if (glassMode) accent.copy(alpha = 0.24f) else TerminalBorder)) {
                    LazyColumn(Modifier.fillMaxSize().padding(horizontal = 9.dp, vertical = 5.dp),
                        verticalArrangement = Arrangement.spacedBy(3.dp)) {
                        items(matchingStations, key = { it.key }) { station ->
                            val active = tamilFmStations.indexOf(station) == selectedIndex
                            Surface(onClick = { chooseStation(tamilFmStations.indexOf(station)) },
                                modifier = Modifier.fillMaxWidth().height(52.dp), shape = RoundedCornerShape(15.dp),
                                color = if (active) accent.copy(alpha = if (glassMode) 0.18f else 0.17f) else Color.Transparent,
                                border = if (active) BorderStroke(1.5.dp, accent.copy(alpha = if (glassMode) 0.78f else 1f)) else null) {
                                Row(Modifier.fillMaxSize().padding(horizontal = 13.dp), verticalAlignment = Alignment.CenterVertically) {
                                    Icon(Icons.Default.Radio, null, tint = if (active) accent else SecondaryText, modifier = Modifier.size(22.dp))
                                    Spacer(Modifier.width(10.dp))
                                    Text(station.name, Modifier.weight(1f), color = if (active) PrimaryText else SecondaryText,
                                        fontSize = 14.sp, fontWeight = if (active) FontWeight.Bold else FontWeight.Medium,
                                        maxLines = 1, overflow = TextOverflow.Ellipsis)
                                    Text(station.frequency, color = SecondaryText, fontSize = 12.sp)
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}