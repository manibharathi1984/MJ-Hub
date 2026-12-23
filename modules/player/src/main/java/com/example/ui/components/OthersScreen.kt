package com.example.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.History
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.LibraryMusic
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.Star
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.example.ui.theme.LocalAccentColor
import com.example.ui.theme.MutedText
import com.example.ui.theme.PrimaryText
import com.example.ui.theme.TerminalBlack
import com.example.ui.theme.TerminalBorder
import com.example.ui.theme.TerminalRaisedPanel
import com.example.viewmodel.MainViewModel
import com.example.viewmodel.Screen

@Composable
fun OthersScreen(viewModel: MainViewModel) {
    val accent = LocalAccentColor.current
    val items = listOf(
        Triple("Settings", Icons.Default.Settings, Screen.SETTINGS),
        Triple("About MJ Player", Icons.Default.Info, Screen.ABOUT),
        Triple("Playlists", Icons.Default.LibraryMusic, Screen.PLAYLISTS),
        Triple("Favorites", Icons.Default.Favorite, Screen.FAVORITES),
        Triple("Recently Played", Icons.Default.History, Screen.HISTORY),
        Triple("Statistics", Icons.Default.PlayArrow, Screen.STATS),
        Triple("Albums", Icons.Default.Star, Screen.ALBUMS),
        Triple("Artists", Icons.Default.Person, Screen.ARTISTS)
    )
    LazyColumn(
        modifier = Modifier.fillMaxSize().background(TerminalBlack),
        contentPadding = PaddingValues(18.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        item {
            Column(Modifier.padding(top = 8.dp, bottom = 4.dp)) {
                Text("OTHERS", color = accent, style = MaterialTheme.typography.headlineSmall)
                Text("SETTINGS / ABOUT / COLLECTIONS", color = MutedText,
                    style = MaterialTheme.typography.labelSmall)
            }
        }
        items(items) { (label, icon, screen) ->
            Card(
                modifier = Modifier.fillMaxWidth().clickable { viewModel.navigateTo(screen) },
                colors = CardDefaults.cardColors(containerColor = TerminalRaisedPanel),
                border = androidx.compose.foundation.BorderStroke(1.dp, TerminalBorder)
            ) {
                Row(Modifier.padding(15.dp), verticalAlignment = Alignment.CenterVertically) {
                    Icon(icon, contentDescription = null, tint = accent)
                    Spacer(Modifier.size(12.dp))
                    Text(label, color = PrimaryText)
                }
            }
        }
    }
}
