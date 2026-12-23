package com.example.ui.components

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.History
import androidx.compose.material.icons.filled.LibraryMusic
import androidx.compose.material.icons.filled.Movie
import androidx.compose.material.icons.filled.PlayCircle
import androidx.compose.material.icons.filled.Radio
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.ui.theme.LocalAccentColor
import com.example.ui.theme.MutedText
import com.example.ui.theme.PrimaryText
import com.example.ui.theme.SecondaryText
import com.example.ui.theme.TerminalBlack
import com.example.ui.theme.TerminalBorder
import com.example.ui.theme.TerminalRaisedPanel
import com.example.ui.theme.TerminalSurfaceElevated
import com.example.viewmodel.MainViewModel
import com.example.viewmodel.Screen

@Composable
fun NavigationDrawerContent(
    viewModel: MainViewModel,
    onCloseDrawer: () -> Unit,
    modifier: Modifier = Modifier
) {
    val currentScreen by viewModel.currentScreen.collectAsState()
    val allTracks by viewModel.allTracks.collectAsState()
    val accent = LocalAccentColor.current

    Surface(
        modifier = modifier
            .safeDrawingPadding()
            .fillMaxHeight()
            .width(272.dp),
        color = TerminalRaisedPanel,
        border = androidx.compose.foundation.BorderStroke(1.dp, TerminalBorder)
    ) {
        Column(
            modifier = Modifier
                .fillMaxHeight()
                .padding(horizontal = 14.dp, vertical = 16.dp),
            verticalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth().padding(horizontal = 4.dp, vertical = 2.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Image(
                    painter = painterResource(R.drawable.mj_player_logo),
                    contentDescription = "MJ Player",
                    modifier = Modifier.size(42.dp).clip(CircleShape)
                        .background(TerminalBlack)
                        .border(1.dp, TerminalBorder, CircleShape)
                        .padding(4.dp)
                )
                Spacer(Modifier.width(10.dp))
                Column(Modifier.weight(1f)) {
                    Text("MJ PLAYER", color = accent, fontWeight = FontWeight.Bold,
                        fontSize = 16.sp, letterSpacing = 1.4.sp)
                    Text("MEDIA CONSOLE", color = MutedText, fontSize = 9.sp,
                        letterSpacing = 1.5.sp)
                }
                Text("×", color = SecondaryText, fontSize = 24.sp,
                    modifier = Modifier.clickable { onCloseDrawer() })
            }

            Spacer(Modifier.size(8.dp))
            HorizontalDivider(color = TerminalBorder)
            Spacer(Modifier.size(6.dp))

            Text("PLAY", color = MutedText, fontSize = 9.sp, letterSpacing = 1.5.sp,
                modifier = Modifier.padding(start = 10.dp, bottom = 2.dp))
            MinimalDrawerItem(Icons.Default.PlayCircle, "Now Playing",
                currentScreen == Screen.PLAYER, accent) {
                viewModel.navigateTo(Screen.PLAYER); onCloseDrawer()
            }
            MinimalDrawerItem(Icons.Default.LibraryMusic, "Library · ${allTracks.count { !it.isVideo }}",
                currentScreen == Screen.LIBRARY, accent) {
                viewModel.navigateTo(Screen.LIBRARY); onCloseDrawer()
            }
            MinimalDrawerItem(Icons.Default.Movie, "Videos · ${allTracks.count { it.isVideo }}",
                currentScreen == Screen.VIDEOS, accent) {
                viewModel.navigateTo(Screen.VIDEOS); onCloseDrawer()
            }
            MinimalDrawerItem(Icons.Default.Radio, "Internet Radio",
                currentScreen == Screen.RADIO, accent) {
                viewModel.navigateTo(Screen.RADIO); onCloseDrawer()
            }
            MinimalDrawerItem(Icons.Default.LibraryMusic, "Playlists",
                currentScreen == Screen.PLAYLISTS, accent) {
                viewModel.navigateTo(Screen.PLAYLISTS); onCloseDrawer()
            }

            Spacer(Modifier.size(8.dp))
            Text("COLLECTION", color = MutedText, fontSize = 9.sp, letterSpacing = 1.5.sp,
                modifier = Modifier.padding(start = 10.dp, bottom = 2.dp))
            MinimalDrawerItem(Icons.Default.Favorite, "Favorites",
                currentScreen == Screen.FAVORITES, accent) {
                viewModel.navigateTo(Screen.FAVORITES); onCloseDrawer()
            }
            MinimalDrawerItem(Icons.Default.History, "Recently Played",
                currentScreen == Screen.HISTORY, accent) {
                viewModel.navigateTo(Screen.HISTORY); onCloseDrawer()
            }

            Spacer(Modifier.weight(1f))
            HorizontalDivider(color = TerminalBorder)
            Spacer(Modifier.size(6.dp))
            MinimalDrawerItem(Icons.Default.Settings, "Settings",
                currentScreen == Screen.SETTINGS, accent) {
                viewModel.navigateTo(Screen.SETTINGS); onCloseDrawer()
            }
        }
    }
}

@Composable
private fun MinimalDrawerItem(
    icon: ImageVector,
    label: String,
    selected: Boolean,
    accent: androidx.compose.ui.graphics.Color,
    onClick: () -> Unit
) {
    Surface(
        shape = RoundedCornerShape(10.dp),
        color = if (selected) TerminalSurfaceElevated else androidx.compose.ui.graphics.Color.Transparent,
        border = if (selected) androidx.compose.foundation.BorderStroke(1.dp, accent.copy(alpha = 0.45f)) else null,
        modifier = Modifier.fillMaxWidth().clickable { onClick() }
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 11.dp, vertical = 9.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(icon, contentDescription = null,
                tint = if (selected) accent else SecondaryText, modifier = Modifier.size(19.dp))
            Spacer(Modifier.width(11.dp))
            Text(label, color = if (selected) accent else PrimaryText,
                style = MaterialTheme.typography.bodyMedium,
                fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Normal,
                maxLines = 1, overflow = TextOverflow.Ellipsis)
        }
    }
}

