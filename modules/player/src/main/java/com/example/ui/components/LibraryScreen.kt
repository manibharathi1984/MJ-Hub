package com.example.ui.components

import android.media.MediaMetadataRetriever
import android.net.Uri
import android.content.res.Configuration
import android.app.RecoverableSecurityException
import android.os.Build
import android.provider.DocumentsContract
import android.provider.MediaStore
import android.widget.Toast

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items as gridItems
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.Clear
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.FavoriteBorder
import androidx.compose.material.icons.filled.Folder
import androidx.compose.material.icons.filled.ChevronRight
import androidx.compose.material.icons.filled.MoreVert
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.SkipNext
import androidx.compose.material.icons.filled.QueueMusic
import androidx.compose.material.icons.filled.PlaylistAdd
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Sort
import androidx.compose.material.icons.filled.GridView
import androidx.compose.material.icons.filled.ViewList
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.IntentSenderRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.TextButton
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.produceState
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.example.data.artModel
import com.example.R
import com.example.data.model.Track
import com.example.ui.theme.LocalAccentColor
import com.example.ui.theme.MutedText
import com.example.ui.theme.PrimaryText
import com.example.ui.theme.SecondaryText
import com.example.ui.theme.TerminalBlack
import com.example.ui.theme.TerminalBorder
import com.example.ui.theme.TerminalRaisedPanel
import com.example.ui.theme.TerminalSurfaceElevated
import com.example.viewmodel.LibrarySortOrder
import com.example.viewmodel.searchAndSort
import com.example.viewmodel.MainViewModel
import com.example.viewmodel.Screen
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun LibraryScreen(
    viewModel: MainViewModel,
    title: String = "ALL TRACKS",
    tracksOverride: List<Track>? = null,
    onBack: () -> Unit,
    modifier: Modifier = Modifier
) {
    val filteredTracks by viewModel.filteredTracks.collectAsState()
    val currentTrack by viewModel.currentTrack.collectAsState()
    val playHistory by viewModel.playHistory.collectAsState()
    val allLibraryTracks by viewModel.allTracks.collectAsState()
    val isPlaying by viewModel.isPlaying.collectAsState()
    val favoriteIdList by viewModel.favoriteTrackIds.collectAsState()
    // Set lookup per row instead of scanning the favourites list for every visible item
    val favoriteIds = remember(favoriteIdList) { favoriteIdList.toHashSet() }
    val searchQuery by viewModel.searchQuery.collectAsState()
    val sortOrder by viewModel.sortOrder.collectAsState()
    val folderAccessError by viewModel.folderAccessError.collectAsState()
    val selectedFolderName by viewModel.selectedFolderName.collectAsState()
    val accent = LocalAccentColor.current
    val context = LocalContext.current
    var pendingDeleteTrack by remember { mutableStateOf<Track?>(null) }
    val deleteRequestLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.StartIntentSenderForResult()
    ) { result ->
        val deletedTrack = pendingDeleteTrack
        pendingDeleteTrack = null
        if (result.resultCode == android.app.Activity.RESULT_OK && deletedTrack != null) {
            viewModel.forgetDeletedTrack(deletedTrack.id)
            Toast.makeText(context, "File deleted", Toast.LENGTH_SHORT).show()
        }
    }
    fun requestDelete(track: Track) {
        val uri = Uri.parse(track.contentUri)
        try {
            when {
                DocumentsContract.isDocumentUri(context, uri) -> {
                    if (DocumentsContract.deleteDocument(context.contentResolver, uri)) {
                        viewModel.forgetDeletedTrack(track.id)
                        Toast.makeText(context, "File deleted", Toast.LENGTH_SHORT).show()
                    } else {
                        Toast.makeText(context, "Could not delete this file", Toast.LENGTH_LONG).show()
                    }
                }
                Build.VERSION.SDK_INT >= Build.VERSION_CODES.R -> {
                    pendingDeleteTrack = track
                    val request = MediaStore.createDeleteRequest(context.contentResolver, listOf(uri))
                    deleteRequestLauncher.launch(IntentSenderRequest.Builder(request.intentSender).build())
                }
                else -> {
                    val count = context.contentResolver.delete(uri, null, null)
                    if (count > 0) {
                        viewModel.forgetDeletedTrack(track.id)
                        Toast.makeText(context, "File deleted", Toast.LENGTH_SHORT).show()
                    } else {
                        Toast.makeText(context, "Could not delete this file", Toast.LENGTH_LONG).show()
                    }
                }
            }
        } catch (error: RecoverableSecurityException) {
            pendingDeleteTrack = track
            deleteRequestLauncher.launch(
                IntentSenderRequest.Builder(error.userAction.actionIntent.intentSender).build()
            )
        } catch (error: Exception) {
            Toast.makeText(context, "Delete failed: ${error.localizedMessage ?: "access denied"}", Toast.LENGTH_LONG).show()
        }
    }
    val folderPlaylists by viewModel.folderPlaylists.collectAsState()
    var folderMode by remember(title) { mutableStateOf(false) }
    var selectedFolder by remember(title) { mutableStateOf<String?>(null) }

    val mediaFolders = remember(folderPlaylists, tracksOverride) {
        folderPlaylists.mapNotNull { (name, folderTracks) ->
            val matching = folderTracks.filter { if (tracksOverride != null) it.isVideo else !it.isVideo }
            if (matching.isEmpty()) null else name to matching
        }
    }
    val allMediaTracks = if (tracksOverride == null) audioTracksForLibrary(filteredTracks) else remember(tracksOverride, searchQuery, sortOrder) {
        searchAndSort(tracksOverride, searchQuery, sortOrder)
    }
    val folderTracks = mediaFolders.firstOrNull { it.first == selectedFolder }?.second.orEmpty()
    val tracks = if (folderMode && selectedFolder != null) {
        searchAndSort(folderTracks, searchQuery, sortOrder)
    } else allMediaTracks
    var showSortMenu by remember { mutableStateOf(false) }
    val persistedGridView by viewModel.listGridView(title).collectAsState(initial = true)
    var gridView by remember(title) { mutableStateOf(true) }

    LaunchedEffect(persistedGridView) {
        gridView = persistedGridView
    }
    val isLandscape = LocalConfiguration.current.orientation == Configuration.ORIENTATION_LANDSCAPE

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(Brush.verticalGradient(listOf(accent.copy(alpha = 0.16f), TerminalBlack, accent.copy(alpha = 0.07f))))
            .padding(horizontal = 16.dp, vertical = 8.dp)
            .then(if (isLandscape) Modifier.verticalScroll(rememberScrollState()) else Modifier)
    ) {
        // TOP APP BAR
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 4.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                IconButton(
                    onClick = { if (folderMode && selectedFolder != null) selectedFolder = null else onBack() },
                    modifier = Modifier.minimumInteractiveComponentSize()
                ) {
                    Icon(
                        imageVector = Icons.Default.ArrowBack,
                        contentDescription = "Back",
                        tint = PrimaryText
                    )
                }
                Spacer(modifier = Modifier.width(4.dp))
                Column {
                    Text(
                        text = selectedFolder ?: title,
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        color = PrimaryText
                    )
                    Text(
                        text = "[ ${tracks.size} ${if (tracksOverride != null) "VIDEOS" else "TRACKS"} ]",
                        style = MaterialTheme.typography.labelSmall,
                        color = MutedText,
                        fontFamily = FontFamily.Monospace
                    )
                }
            }

            Row(verticalAlignment = Alignment.CenterVertically) {
                val resumeTrack = playHistory.firstNotNullOfOrNull { entry ->
                    allLibraryTracks.firstOrNull { track ->
                        track.id == entry.trackId && (if (tracksOverride != null) track.isVideo else !track.isVideo)
                    }
                }
                if (resumeTrack != null) {
                    IconButton(
                        onClick = {
                            viewModel.playTrack(resumeTrack)
                            viewModel.navigateTo(Screen.PLAYER)
                        },
                        modifier = Modifier.minimumInteractiveComponentSize()
                    ) {
                        Icon(
                            imageVector = Icons.Default.PlayArrow,
                            contentDescription = if (tracksOverride != null) "Resume video" else "Resume audio",
                            tint = PrimaryText
                        )
                    }
                }
                // Sort Menu Button
                Box {
                    IconButton(
                        onClick = { showSortMenu = true },
                        modifier = Modifier.minimumInteractiveComponentSize()
                    ) {
                        Icon(
                            imageVector = Icons.Default.Sort,
                            contentDescription = "Sort order",
                            tint = PrimaryText
                        )
                    }

                    DropdownMenu(
                        expanded = showSortMenu,
                        onDismissRequest = { showSortMenu = false },
                        modifier = Modifier.background(TerminalRaisedPanel)
                    ) {
                        DropdownMenuItem(
                            text = { Text("Title (A-Z)", color = PrimaryText) },
                            onClick = {
                                viewModel.setSortOrder(LibrarySortOrder.TITLE_ASC)
                                showSortMenu = false
                            }
                        )
                        DropdownMenuItem(
                            text = { Text("Artist (A-Z)", color = PrimaryText) },
                            onClick = {
                                viewModel.setSortOrder(LibrarySortOrder.ARTIST_ASC)
                                showSortMenu = false
                            }
                        )
                        DropdownMenuItem(
                            text = { Text("Album (A-Z)", color = PrimaryText) },
                            onClick = {
                                viewModel.setSortOrder(LibrarySortOrder.ALBUM_ASC)
                                showSortMenu = false
                            }
                        )
                        DropdownMenuItem(
                            text = { Text("Duration (Longest first)", color = PrimaryText) },
                            onClick = {
                                viewModel.setSortOrder(LibrarySortOrder.DURATION_DESC)
                                showSortMenu = false
                            }
                        )
                        DropdownMenuItem(
                            text = { Text("Date Added (Newest)", color = PrimaryText) },
                            onClick = {
                                viewModel.setSortOrder(LibrarySortOrder.DATE_ADDED_DESC)
                                showSortMenu = false
                            }
                        )
                    }
                }

                IconButton(
                    onClick = { viewModel.rescanLibrary() },
                    modifier = Modifier.minimumInteractiveComponentSize()
                ) {
                    Icon(
                        imageVector = Icons.Default.Refresh,
                        contentDescription = "Rescan Library",
                        tint = PrimaryText
                    )
                }
            }
        }

        // Unified search, list/grid and folder controls.
        Row(
            modifier = Modifier.fillMaxWidth().padding(vertical = 8.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            OutlinedTextField(
                value = searchQuery,
                onValueChange = { viewModel.setSearchQuery(it) },
                placeholder = { Text(if (tracksOverride != null) "Search videos..." else "Search audio...", color = MutedText) },
                leadingIcon = {
                    Icon(Icons.Default.Search, contentDescription = "Search", tint = accent)
                },
                trailingIcon = {
                    if (searchQuery.isNotEmpty()) {
                        IconButton(onClick = { viewModel.setSearchQuery("") }) {
                            Icon(Icons.Default.Clear, contentDescription = "Clear search", tint = MutedText)
                        }
                    }
                },
                singleLine = true,
                modifier = Modifier.weight(1f).height(48.dp).testTag("library_search_input"),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedContainerColor = TerminalRaisedPanel,
                    unfocusedContainerColor = TerminalRaisedPanel,
                    focusedBorderColor = accent,
                    unfocusedBorderColor = TerminalBorder,
                    focusedTextColor = PrimaryText,
                    unfocusedTextColor = PrimaryText
                ),
                shape = RoundedCornerShape(16.dp)
            )
            Surface(
                onClick = {
                    val nextGrid = !gridView
                    gridView = nextGrid
                    viewModel.setListGridView(title, nextGrid)
                },
                modifier = Modifier.size(42.dp),
                shape = RoundedCornerShape(16.dp),
                color = if (!folderMode) accent.copy(alpha = 0.18f) else TerminalRaisedPanel,
                border = androidx.compose.foundation.BorderStroke(1.dp, if (!folderMode) accent else TerminalBorder)
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Icon(
                        if (gridView) Icons.Default.ViewList else Icons.Default.GridView,
                        contentDescription = if (gridView) "List view" else "Grid view",
                        tint = if (!folderMode) accent else PrimaryText,
                        modifier = Modifier.size(19.dp)
                    )
                }
            }
            Surface(
                onClick = { folderMode = !folderMode; selectedFolder = null },
                modifier = Modifier.size(42.dp),
                shape = RoundedCornerShape(16.dp),
                color = if (folderMode) accent.copy(alpha = 0.18f) else TerminalRaisedPanel,
                border = androidx.compose.foundation.BorderStroke(1.dp, if (folderMode) accent else TerminalBorder)
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Icon(
                        Icons.Default.Folder,
                        contentDescription = if (folderMode) "Browse folders" else "Folder mode",
                        tint = if (folderMode) accent else PrimaryText,
                        modifier = Modifier.size(19.dp)
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(4.dp))

        // FOLDER BROWSER: choose a folder first, then show only its media files.
        if (folderMode && selectedFolder == null) {
            if (mediaFolders.isEmpty()) {
                Box(
                    modifier = Modifier.fillMaxWidth().weight(1f),
                    contentAlignment = Alignment.Center
                ) {
                    Text("No folders found in this library", color = MutedText)
                }
            } else if (isLandscape) {
                Column(
                    modifier = Modifier.fillMaxWidth(),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    mediaFolders.forEach { (folderName, folderItems) ->
                        Row(
                            modifier = Modifier.fillMaxWidth()
                                .clip(RoundedCornerShape(10.dp))
                                .background(TerminalRaisedPanel)
                                .clickable { selectedFolder = folderName }
                                .padding(horizontal = 14.dp, vertical = 14.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(Icons.Default.Folder, contentDescription = null, tint = accent)
                            Spacer(Modifier.width(12.dp))
                            Column(Modifier.weight(1f)) {
                                Text(folderName, color = PrimaryText, fontWeight = FontWeight.SemiBold)
                                Text("${folderItems.size} ${if (tracksOverride != null) "videos" else "tracks"}", color = MutedText, style = MaterialTheme.typography.bodySmall)
                            }
                            Icon(Icons.Default.ChevronRight, contentDescription = "Open folder", tint = MutedText)
                        }
                    }
                }
            } else {
                LazyColumn(
                    modifier = Modifier.fillMaxSize().weight(1f),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    itemsIndexed(mediaFolders, key = { _, item -> item.first }) { _, (folderName, folderItems) ->
                        Row(
                            modifier = Modifier.fillMaxWidth()
                                .clip(RoundedCornerShape(10.dp))
                                .background(TerminalRaisedPanel)
                                .clickable { selectedFolder = folderName }
                                .padding(horizontal = 14.dp, vertical = 14.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(Icons.Default.Folder, contentDescription = null, tint = accent)
                            Spacer(Modifier.width(12.dp))
                            Column(Modifier.weight(1f)) {
                                Text(folderName, color = PrimaryText, fontWeight = FontWeight.SemiBold)
                                Text("${folderItems.size} ${if (tracksOverride != null) "videos" else "tracks"}", color = MutedText, style = MaterialTheme.typography.bodySmall)
                            }
                            Icon(Icons.Default.ChevronRight, contentDescription = "Open folder", tint = MutedText)
                        }
                    }
                }
            }
        } else if (tracks.isEmpty()) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .then(if (isLandscape) Modifier.heightIn(min = 180.dp) else Modifier.fillMaxSize().weight(1f)),
                contentAlignment = Alignment.Center
            ) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Image(
                        painter = painterResource(id = R.drawable.mj_player_logo),
                        contentDescription = null,
                        modifier = Modifier
                            .size(64.dp)
                            .clip(CircleShape)
                            .background(TerminalRaisedPanel)
                            .padding(8.dp)
                    )
                    Spacer(modifier = Modifier.height(12.dp))
                    Text(
                        text = when {
                            tracksOverride != null -> "> NO VIDEOS FOUND"
                            selectedFolderName.isBlank() -> "> NO MUSIC FOLDER SELECTED"
                            else -> "> NO TRACKS FOUND"
                        },
                        style = MaterialTheme.typography.labelLarge,
                        color = MutedText
                    )
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(
                        text = when {
                            tracksOverride != null -> "No video files found in your library"
                            selectedFolderName.isBlank() -> "Choose a folder to browse its music"
                            else -> "No music files found in $selectedFolderName"
                        },
                        style = MaterialTheme.typography.bodySmall,
                        color = MutedText
                    )
                    folderAccessError?.let { error ->
                        Spacer(modifier = Modifier.height(6.dp))
                        Text(
                            text = error,
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.error
                        )
                    }
                }
            }
        } else {
            if (gridView && !isLandscape) {
                LazyVerticalGrid(
                    columns = GridCells.Fixed(3),
                    modifier = Modifier.fillMaxSize().weight(1f),
                    contentPadding = androidx.compose.foundation.layout.PaddingValues(bottom = 12.dp),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    gridItems(tracks) { track ->
                        val index = tracks.indexOf(track)
                        TrackGridCard(
                            track = track,
                            isCurrent = track.id == currentTrack?.id,
                            isPlaying = track.id == currentTrack?.id && isPlaying,
                            isFavorite = favoriteIds.contains(track.id),
                            accentColor = accent,
                            onPlay = {
                                viewModel.playTrackList(tracks, index, source = title)
                                viewModel.navigateTo(Screen.PLAYER)
                            },
                            onDelete = { requestDelete(track) }
                        )
                    }
                }
            } else if (isLandscape) {
                // In landscape, keep the header, search field, actions and every track in
                // one scrollable column so the search controls do not consume the list viewport.
                Column(
                    modifier = Modifier.fillMaxWidth(),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    tracks.forEachIndexed { index, track ->
                        val isCurrent = track.id == currentTrack?.id
                        TrackListItem(
                            track = track,
                            index = index + 1,
                            isCurrent = isCurrent,
                            isPlaying = isCurrent && isPlaying,
                            isFavorite = favoriteIds.contains(track.id),
                            accentColor = accent,
                            onPlay = {
                                viewModel.playTrackList(tracks, index, source = title)
                                viewModel.navigateTo(Screen.PLAYER)
                            },
                            onPlayNext = { viewModel.playNext(track) },
                            onAddToQueue = { viewModel.addToQueue(track) },
                            onAddToPlaylist = { viewModel.setTrackToAddToPlaylist(track) },
                            onToggleFavorite = { viewModel.toggleFavorite(track.id) },
                            onDelete = { requestDelete(track) }
                        )
                    }
                }
            } else {
                LazyColumn(
                    modifier = Modifier.fillMaxSize().weight(1f),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    itemsIndexed(tracks, key = { index, trk -> "${trk.id}_${index}" }) { index, track ->
                        val isCurrent = track.id == currentTrack?.id
                        TrackListItem(
                            track = track,
                            index = index + 1,
                            isCurrent = isCurrent,
                            isPlaying = isCurrent && isPlaying,
                            isFavorite = favoriteIds.contains(track.id),
                            accentColor = accent,
                            onPlay = {
                                viewModel.playTrackList(tracks, index, source = title)
                                viewModel.navigateTo(Screen.PLAYER)
                            },
                            onPlayNext = { viewModel.playNext(track) },
                            onAddToQueue = { viewModel.addToQueue(track) },
                            onAddToPlaylist = { viewModel.setTrackToAddToPlaylist(track) },
                            onToggleFavorite = { viewModel.toggleFavorite(track.id) },
                            onDelete = { requestDelete(track) }
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun TrackGridCard(
    track: Track,
    isCurrent: Boolean,
    isPlaying: Boolean,
    isFavorite: Boolean,
    accentColor: androidx.compose.ui.graphics.Color,
    onPlay: () -> Unit,
    onDelete: () -> Unit
) {
    var showDeleteConfirmation by remember { mutableStateOf(false) }
    var showGridDeleteAction by remember { mutableStateOf(false) }
    androidx.compose.material3.Card(
        modifier = Modifier.fillMaxWidth().combinedClickable(
            onClick = onPlay,
            onLongClick = { showGridDeleteAction = true }
        ),
        shape = RoundedCornerShape(14.dp),
        colors = androidx.compose.material3.CardDefaults.cardColors(containerColor = TerminalRaisedPanel),
        border = androidx.compose.foundation.BorderStroke(1.dp, TerminalBorder)
    ) {
        Column {
            Box(modifier = Modifier.fillMaxWidth().height(104.dp).background(TerminalSurfaceElevated)) {
                if (track.isVideo) {
                    VideoThumbnail(track)
                } else {
                    AsyncImage(model = track.artModel, contentDescription = "Album art",
                        contentScale = ContentScale.Crop, modifier = Modifier.fillMaxSize())
                }
                if (showGridDeleteAction) {
                    IconButton(
                        onClick = { showDeleteConfirmation = true },
                        modifier = Modifier
                            .align(Alignment.TopEnd)
                            .padding(4.dp)
                            .size(34.dp)
                            .clip(CircleShape)
                            .background(Color.Black.copy(alpha = 0.78f))
                    ) {
                        Icon(Icons.Default.Delete, contentDescription = "Delete file", tint = Color(0xFFFF6B6B))
                    }
                }
                Icon(
                    imageVector = Icons.Default.PlayArrow,
                    contentDescription = if (isPlaying) "Playing" else "Play",
                    tint = Color.White,
                    modifier = Modifier.align(Alignment.Center).size(34.dp)
                )
                if (isFavorite) {
                    Icon(Icons.Default.Favorite, contentDescription = "Favorite",
                        tint = accentColor,
                        modifier = Modifier
                            .align(if (showGridDeleteAction) Alignment.TopStart else Alignment.TopEnd)
                            .padding(8.dp)
                            .size(18.dp))
                }
            }
            Column(Modifier.padding(7.dp)) {
                Text(track.title, color = PrimaryText, fontWeight = FontWeight.Bold, fontSize = 12.sp, maxLines = 1, overflow = TextOverflow.Ellipsis)
                if (track.isVideo) {
                    VideoMetadataLabel(track = track, color = SecondaryText, fontSize = 11.sp, showDuration = true)
                } else {
                    Text(track.artist.ifBlank { "Unknown artist" },
                        color = SecondaryText, fontSize = 9.sp, maxLines = 1, overflow = TextOverflow.Ellipsis)
                }
            }
        }
    }
    if (showDeleteConfirmation) {
        AlertDialog(
            onDismissRequest = { showDeleteConfirmation = false },
            title = { Text("Delete file?") },
            text = { Text("Delete ${track.title} from your device? This removes the actual file, not just the library entry.") },
            confirmButton = {
                TextButton(onClick = {
                    showDeleteConfirmation = false
                    onDelete()
                }) { Text("Continue") }
            },
            dismissButton = {
                TextButton(onClick = { showDeleteConfirmation = false }) { Text("Cancel") }
            }
        )
    }
}

@Composable
private fun VideoMetadataLabel(
    track: Track,
    color: Color,
    fontSize: androidx.compose.ui.unit.TextUnit,
    showDuration: Boolean = false
) {
    val context = LocalContext.current
    val quality by produceState(initialValue = "VIDEO", key1 = track.contentUri) {
        value = withContext(Dispatchers.IO) {
            runCatching {
                MediaMetadataRetriever().use { retriever ->
                    retriever.setDataSource(context, Uri.parse(track.contentUri))
                    val width = retriever.extractMetadata(MediaMetadataRetriever.METADATA_KEY_VIDEO_WIDTH)?.toIntOrNull() ?: 0
                    val height = retriever.extractMetadata(MediaMetadataRetriever.METADATA_KEY_VIDEO_HEIGHT)?.toIntOrNull() ?: 0
                    val rotation = retriever.extractMetadata(MediaMetadataRetriever.METADATA_KEY_VIDEO_ROTATION)?.toIntOrNull() ?: 0
                    val w = if (rotation == 90 || rotation == 270) height else width
                    val h = if (rotation == 90 || rotation == 270) width else height
                    if (w > 0 && h > 0) "${h}p" else "VIDEO"
                }
            }.getOrDefault("VIDEO")
        }
    }
    Text(
        text = if (showDuration) "$quality · ${track.formattedDuration}" else quality,
        color = color,
        fontSize = fontSize,
        maxLines = 1,
        overflow = TextOverflow.Ellipsis
    )
}

@Composable
private fun VideoThumbnail(track: Track) {
    val context = LocalContext.current
    val frame = produceState<android.graphics.Bitmap?>(initialValue = null, key1 = track.contentUri) {
        value = withContext(Dispatchers.IO) {
            runCatching {
                MediaMetadataRetriever().use { retriever ->
                    retriever.setDataSource(context, Uri.parse(track.contentUri))
                    retriever.getFrameAtTime(0L, MediaMetadataRetriever.OPTION_CLOSEST_SYNC)
                }
            }.getOrNull()
        }
    }.value
    if (frame != null) {
        androidx.compose.foundation.Image(
            bitmap = frame.asImageBitmap(),
            contentDescription = "Video thumbnail",
            modifier = Modifier.fillMaxSize(),
            contentScale = ContentScale.Crop
        )
    } else {
        Image(
            painter = painterResource(id = R.drawable.mj_player_logo_thumb),
            contentDescription = "Video thumbnail fallback",
            modifier = Modifier.size(30.dp)
        )
    }
}

@Composable
fun TrackListItem(
    track: Track,
    index: Int,
    isCurrent: Boolean,
    isPlaying: Boolean,
    isFavorite: Boolean,
    accentColor: androidx.compose.ui.graphics.Color,
    onPlay: () -> Unit,
    onPlayNext: () -> Unit,
    onAddToQueue: () -> Unit,
    onAddToPlaylist: () -> Unit,
    onToggleFavorite: () -> Unit,
    onDelete: () -> Unit = {},
    allowDelete: Boolean = true
) {
    var showTrackMenu by remember { mutableStateOf(false) }
    var showDeleteConfirmation by remember { mutableStateOf(false) }

    Surface(
        shape = RoundedCornerShape(18.dp),
        color = if (isCurrent) accentColor.copy(alpha = 0.13f) else TerminalRaisedPanel.copy(alpha = 0.92f),
        border = androidx.compose.foundation.BorderStroke(
            1.dp,
            if (isCurrent) accentColor.copy(alpha = 0.8f) else TerminalBorder
        ),
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onPlay() }
            .testTag("track_item_${track.id}")
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 12.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            // Artwork / Mascot Thumbnail
            Box(
                modifier = Modifier
                    .size(50.dp)
                    .clip(RoundedCornerShape(13.dp))
                    .background(TerminalBlack)
                    .border(0.5.dp, TerminalBorder, RoundedCornerShape(6.dp)),
                contentAlignment = Alignment.Center
            ) {
                // Placeholder stays visible underneath when the file has no artwork.
                if (track.isVideo) {
                    VideoThumbnail(track)
                } else {
                    Image(
                        painter = painterResource(id = R.drawable.mj_player_logo_thumb),
                        contentDescription = null,
                        modifier = Modifier.size(28.dp)
                    )
                    AsyncImage(
                        model = track.artModel,
                        contentDescription = null,
                        modifier = Modifier.fillMaxSize(),
                        contentScale = ContentScale.Crop
                    )
                }
            }

            Spacer(modifier = Modifier.width(10.dp))

            // Metadata
            Column(
                modifier = Modifier
                    .weight(1f)
                    .padding(end = 4.dp)
            ) {
                Text(
                    text = track.title,
                    style = MaterialTheme.typography.bodyMedium,
                    color = if (isCurrent) accentColor else PrimaryText,
                    fontWeight = if (isCurrent) FontWeight.Bold else FontWeight.Medium,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                if (track.isVideo) {
                    VideoMetadataLabel(track = track, color = MutedText, fontSize = 11.sp, showDuration = true)
                } else {
                    Text(
                        text = "${track.artist} · ${track.album}",
                        style = MaterialTheme.typography.bodySmall,
                        color = MutedText,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }

            // Duration in monospace
            Text(
                text = track.formattedDuration,
                style = MaterialTheme.typography.labelSmall,
                color = MutedText,
                fontFamily = FontFamily.Monospace,
                modifier = Modifier.padding(end = 6.dp)
            )

            // Favorite Icon
            IconButton(
                onClick = onToggleFavorite,
                modifier = Modifier
                    .size(32.dp)
                    .minimumInteractiveComponentSize()
            ) {
                Icon(
                    imageVector = if (isFavorite) Icons.Default.Favorite else Icons.Default.FavoriteBorder,
                    contentDescription = "Favorite",
                    tint = if (isFavorite) accentColor else MutedText,
                    modifier = Modifier.size(18.dp)
                )
            }

            // Overflow Menu
            Box {
                IconButton(
                    onClick = { showTrackMenu = true },
                    modifier = Modifier
                        .size(32.dp)
                        .minimumInteractiveComponentSize()
                ) {
                    Icon(
                        imageVector = Icons.Default.MoreVert,
                        contentDescription = "More actions",
                        tint = MutedText,
                        modifier = Modifier.size(18.dp)
                    )
                }

                DropdownMenu(
                    expanded = showTrackMenu,
                    onDismissRequest = { showTrackMenu = false },
                    modifier = Modifier.background(TerminalRaisedPanel)
                ) {
                    DropdownMenuItem(
                        text = { Row(verticalAlignment = Alignment.CenterVertically) { Icon(Icons.Default.PlayArrow, null, tint = accentColor, modifier = Modifier.size(18.dp)); Spacer(Modifier.width(10.dp)); Text("Play Now", color = PrimaryText) } },
                        onClick = {
                            showTrackMenu = false
                            onPlay()
                        }
                    )
                    DropdownMenuItem(
                        text = { Row(verticalAlignment = Alignment.CenterVertically) { Icon(Icons.Default.SkipNext, null, tint = accentColor, modifier = Modifier.size(18.dp)); Spacer(Modifier.width(10.dp)); Text("Play Next", color = PrimaryText) } },
                        onClick = {
                            showTrackMenu = false
                            onPlayNext()
                        }
                    )
                    DropdownMenuItem(
                        text = { Row(verticalAlignment = Alignment.CenterVertically) { Icon(Icons.Default.QueueMusic, null, tint = accentColor, modifier = Modifier.size(18.dp)); Spacer(Modifier.width(10.dp)); Text("Add to Queue", color = PrimaryText) } },
                        onClick = {
                            showTrackMenu = false
                            onAddToQueue()
                        }
                    )
                    DropdownMenuItem(
                        text = { Row(verticalAlignment = Alignment.CenterVertically) { Icon(Icons.Default.PlaylistAdd, null, tint = accentColor, modifier = Modifier.size(18.dp)); Spacer(Modifier.width(10.dp)); Text("Add to Playlist", color = PrimaryText) } },
                        onClick = {
                            showTrackMenu = false
                            onAddToPlaylist()
                        }
                    )
                    if (allowDelete) {
                        DropdownMenuItem(
                            text = { Row(verticalAlignment = Alignment.CenterVertically) { Icon(Icons.Default.Delete, null, tint = Color(0xFFFF6B6B), modifier = Modifier.size(18.dp)); Spacer(Modifier.width(10.dp)); Text("Delete", color = Color(0xFFFF6B6B)) } },
                            onClick = {
                                showTrackMenu = false
                                showDeleteConfirmation = true
                            }
                        )
                    }
                }
            }
        }
    }
    if (showDeleteConfirmation) {
        AlertDialog(
            onDismissRequest = { showDeleteConfirmation = false },
            title = { Text("Delete file?") },
            text = { Text("Delete ${track.title} from your device? This removes the actual file, not just the library entry.") },
            confirmButton = {
                TextButton(onClick = {
                    showDeleteConfirmation = false
                    onDelete()
                }) { Text("Continue") }
            },
            dismissButton = {
                TextButton(onClick = { showDeleteConfirmation = false }) { Text("Cancel") }
            }
        )
    }
}
