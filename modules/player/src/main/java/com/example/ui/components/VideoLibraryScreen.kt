package com.example.ui.components

import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import com.example.data.model.Track
import com.example.viewmodel.MainViewModel

/**
 * Dedicated video view of the same library data. Audio remains in All Songs; video gets
 * its own entry point without duplicating library/search/sort behaviour.
 */
/** Keeps the video library stable when the media scan contains duplicate provider rows. */
internal fun videoTracksForLibrary(allTracks: List<Track>): List<Track> =
    allTracks.filter(Track::isVideo).distinctBy { it.id }

/** Keeps video files out of the audio navigation list. */
internal fun audioTracksForLibrary(allTracks: List<Track>): List<Track> =
    allTracks.filterNot(Track::isVideo)

@Composable
fun VideoLibraryScreen(
    viewModel: MainViewModel,
    onBack: () -> Unit,
    modifier: Modifier = Modifier
) {
    val allTracks by viewModel.allTracks.collectAsState()
    LibraryScreen(
        viewModel = viewModel,
        title = "ALL VIDEOS",
        tracksOverride = videoTracksForLibrary(allTracks),
        onBack = onBack,
        modifier = modifier
    )
}
