package com.example

import com.example.data.model.Track
import com.example.ui.components.videoTracksForLibrary
import com.example.ui.components.audioTracksForLibrary
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class VideoLibraryTest {
    private fun track(id: String, video: Boolean) = Track(
        id = id,
        contentUri = "content://$id",
        title = id,
        artist = "",
        album = "",
        durationMs = 0,
        mimeType = if (video) "video/mp4" else "audio/mpeg"
    )

    @Test
    fun `audio library excludes video tracks`() {
        val result = audioTracksForLibrary(
            listOf(track("audio", false), track("video", true))
        )
        assertEquals(listOf("audio"), result.map { it.id })
    }

    @Test
    fun `video library excludes audio tracks`() {
        val result = videoTracksForLibrary(
            listOf(track("audio", false), track("video", true))
        )
        assertEquals(listOf("video"), result.map { it.id })
    }

    @Test
    fun `duplicate video provider rows are reduced to one stable entry`() {
        val first = track("video-1", true)
        val duplicate = track("video-1", true)
        val result = videoTracksForLibrary(
            listOf(first, duplicate, track("video-2", true))
        )
        assertEquals(listOf("video-1", "video-2"), result.map { it.id })
        assertTrue(result.first() === first)
    }

    @Test
    fun `empty media scan produces an empty video library`() {
        assertTrue(videoTracksForLibrary(emptyList()).isEmpty())
    }
}
