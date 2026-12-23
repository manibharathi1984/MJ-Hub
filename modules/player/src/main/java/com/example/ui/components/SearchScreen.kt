package com.example.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.Movie
import androidx.compose.material.icons.filled.MusicNote
import androidx.compose.material.icons.filled.Radio
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.data.model.Track
import com.example.ui.theme.LocalAccentColor
import com.example.ui.theme.TerminalBorder
import com.example.ui.theme.TerminalRaisedPanel
import com.example.viewmodel.MainViewModel
import com.example.viewmodel.Screen

@Composable
fun SearchScreen(
    viewModel: MainViewModel,
    onBack: () -> Unit,
    onRadioSelected: (RadioStation) -> Unit
) {
    var query by remember { mutableStateOf("") }
    val tracks by viewModel.allTracks.collectAsState()
    val accent = LocalAccentColor.current
    val needle = query.trim()
    fun matches(value: String) = needle.isNotEmpty() && value.contains(needle, ignoreCase = true)
    val audioResults = tracks.filter { !it.isVideo && (matches(it.title) || matches(it.artist) || matches(it.album) || matches(it.folderPath)) }
    val videoResults = tracks.filter { it.isVideo && (matches(it.title) || matches(it.artist) || matches(it.album) || matches(it.folderPath)) }
    val radioResults = tamilFmStations.filter { matches(it.name) || matches(it.city) || matches(it.frequency) }

    Column(
        modifier = Modifier.fillMaxSize().background(MaterialTheme.colorScheme.background)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth().padding(start = 8.dp, end = 16.dp, top = 8.dp, bottom = 6.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            IconButton(onClick = onBack) {
                Icon(Icons.Default.ArrowBack, contentDescription = "Back", tint = MaterialTheme.colorScheme.onBackground)
            }
            Text("Search", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onBackground)
        }
        OutlinedTextField(
            value = query,
            onValueChange = { query = it },
            modifier = Modifier.fillMaxWidth().padding(horizontal = 18.dp, vertical = 8.dp),
            singleLine = true,
            leadingIcon = { Icon(Icons.Default.Search, contentDescription = null) },
            placeholder = { Text("Search audio, video or FM") },
            shape = RoundedCornerShape(18.dp)
        )
        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = androidx.compose.foundation.layout.PaddingValues(start = 18.dp, end = 18.dp, top = 10.dp, bottom = 28.dp),
            verticalArrangement = Arrangement.spacedBy(9.dp)
        ) {
            if (needle.isBlank()) {
                item {
                    Text("Search across your audio library, videos and FM stations.",
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        style = MaterialTheme.typography.bodyMedium,
                        modifier = Modifier.padding(vertical = 14.dp))
                }
            } else {
                item { SearchSectionTitle("AUDIO", audioResults.size, accent) }
                items(audioResults, key = { "audio-${it.id}" }) { track ->
                    SearchTrackRow(track, Icons.Default.MusicNote) {
                        viewModel.playTrack(track)
                        viewModel.navigateTo(Screen.PLAYER)
                    }
                }
                item { SearchSectionTitle("VIDEO", videoResults.size, accent) }
                items(videoResults, key = { "video-${it.id}" }) { track ->
                    SearchTrackRow(track, Icons.Default.Movie) {
                        viewModel.playTrack(track)
                        viewModel.navigateTo(Screen.PLAYER)
                    }
                }
                item { SearchSectionTitle("FM RADIO", radioResults.size, accent) }
                items(radioResults, key = { "radio-${it.name}-${it.city}" }) { station ->
                    Card(
                        modifier = Modifier.fillMaxWidth().clickable { onRadioSelected(station) },
                        shape = RoundedCornerShape(17.dp),
                        colors = CardDefaults.cardColors(containerColor = TerminalRaisedPanel),
                        border = BorderStroke(1.dp, TerminalBorder)
                    ) {
                        Row(Modifier.fillMaxWidth().padding(14.dp), verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Default.Radio, contentDescription = null, tint = accent, modifier = Modifier.size(25.dp))
                            Column(Modifier.weight(1f).padding(start = 13.dp)) {
                                Text(station.name, color = MaterialTheme.colorScheme.onSurface, fontWeight = FontWeight.SemiBold)
                                Text("${station.city} · ${station.frequency}", color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    style = MaterialTheme.typography.bodySmall)
                            }
                            Text("Listen", color = accent, style = MaterialTheme.typography.labelMedium)
                        }
                    }
                }
                if (audioResults.isEmpty() && videoResults.isEmpty() && radioResults.isEmpty()) {
                    item {
                        Text("No matching audio, video or FM station found.",
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.padding(vertical = 18.dp))
                    }
                }
            }
        }
    }
}

@Composable
private fun SearchSectionTitle(title: String, count: Int, accent: Color) {
    Row(Modifier.fillMaxWidth().padding(top = 12.dp, bottom = 2.dp), verticalAlignment = Alignment.CenterVertically) {
        Text(title, modifier = Modifier.weight(1f), color = accent,
            style = MaterialTheme.typography.labelLarge, fontWeight = FontWeight.Bold)
        Text(count.toString(), color = MaterialTheme.colorScheme.onSurfaceVariant,
            style = MaterialTheme.typography.labelSmall)
    }
}

@Composable
private fun SearchTrackRow(track: Track, icon: androidx.compose.ui.graphics.vector.ImageVector, onClick: () -> Unit) {
    Card(
        modifier = Modifier.fillMaxWidth().clickable(onClick = onClick),
        shape = RoundedCornerShape(17.dp),
        colors = CardDefaults.cardColors(containerColor = TerminalRaisedPanel),
        border = BorderStroke(1.dp, TerminalBorder)
    ) {
        Row(Modifier.fillMaxWidth().padding(14.dp), verticalAlignment = Alignment.CenterVertically) {
            Icon(icon, contentDescription = null, tint = LocalAccentColor.current, modifier = Modifier.size(25.dp))
            Column(Modifier.weight(1f).padding(start = 13.dp)) {
                Text(track.title, color = MaterialTheme.colorScheme.onSurface, fontWeight = FontWeight.SemiBold,
                    maxLines = 1)
                Text(track.artist, color = MaterialTheme.colorScheme.onSurfaceVariant,
                    style = MaterialTheme.typography.bodySmall, maxLines = 1)
            }
        }
    }
}
