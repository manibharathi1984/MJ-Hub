package com.example.service

import android.content.Context
import android.net.Uri
import androidx.media3.cast.MediaItemConverter
import androidx.media3.common.MediaItem
import androidx.media3.common.MediaMetadata
import androidx.media3.common.MimeTypes
import androidx.media3.common.util.UnstableApi
import com.google.android.gms.cast.MediaInfo
import com.google.android.gms.cast.MediaMetadata as CastMetadata
import com.google.android.gms.cast.MediaQueueItem
import com.google.android.gms.common.images.WebImage

/**
 * Converts phone-local media URIs into LAN HTTP URLs only for the Cast receiver.
 * The local ExoPlayer continues to use the original content:// URI.
 */
@UnstableApi
class LocalCastMediaItemConverter(
    private val context: Context,
    private val server: LocalMediaCastServer
) : MediaItemConverter {

    override fun toMediaQueueItem(mediaItem: MediaItem): MediaQueueItem {
        val local = requireNotNull(mediaItem.localConfiguration)
        val originalUri = local.uri
        val castUri = if (originalUri.scheme == "content" || originalUri.scheme == "file") {
            // If no LAN address is available, do not crash the player: the receiver will just
            // report that it cannot load the item.
            try {
                server.urlFor(originalUri, local.mimeType)
            } catch (_: Exception) {
                originalUri.toString()
            }
        } else {
            originalUri.toString()
        }

        val metadata = CastMetadata(
            if (MimeTypes.isAudio(local.mimeType)) {
                CastMetadata.MEDIA_TYPE_MUSIC_TRACK
            } else {
                CastMetadata.MEDIA_TYPE_MOVIE
            }
        )
        mediaItem.mediaMetadata.title?.let { metadata.putString(CastMetadata.KEY_TITLE, it.toString()) }
        mediaItem.mediaMetadata.artist?.let { metadata.putString(CastMetadata.KEY_ARTIST, it.toString()) }
        mediaItem.mediaMetadata.albumTitle?.let {
            metadata.putString(CastMetadata.KEY_ALBUM_TITLE, it.toString())
        }
        mediaItem.mediaMetadata.artworkUri?.let { metadata.addImage(WebImage(it)) }

        val contentType = local.mimeType
            ?: context.contentResolver.getType(originalUri)
            ?: "application/octet-stream"

        val mediaInfo = MediaInfo.Builder(
            mediaItem.mediaId.takeIf { it != MediaItem.DEFAULT_MEDIA_ID } ?: castUri
        )
            .setContentUrl(castUri)
            // Without a stream type the default receiver may refuse or mis-handle the load.
            .setStreamType(MediaInfo.STREAM_TYPE_BUFFERED)
            .setContentType(contentType)
            .setMetadata(metadata)
            .apply {
                mediaItem.mediaMetadata.durationMs?.takeIf { it > 0L }?.let { setStreamDuration(it) }
            }
            .build()

        return MediaQueueItem.Builder(mediaInfo).build()
    }

    override fun toMediaItem(mediaQueueItem: MediaQueueItem): MediaItem {
        val info = requireNotNull(mediaQueueItem.media)
        val metadata = MediaMetadata.Builder()
        info.metadata?.let { cast ->
            cast.getString(CastMetadata.KEY_TITLE)?.let(metadata::setTitle)
            cast.getString(CastMetadata.KEY_ARTIST)?.let(metadata::setArtist)
            cast.getString(CastMetadata.KEY_ALBUM_TITLE)?.let(metadata::setAlbumTitle)
            cast.images.firstOrNull()?.url?.let(metadata::setArtworkUri)
        }
        return MediaItem.Builder()
            .setMediaId(info.contentId ?: MediaItem.DEFAULT_MEDIA_ID)
            // When Cast ends, hand the local player the original file, not our LAN address.
            .setUri(
                requireNotNull(info.contentUrl).let { url ->
                    server.originalUriFor(url) ?: Uri.parse(url)
                }
            )
            .setMimeType(info.contentType)
            .setMediaMetadata(metadata.build())
            .build()
    }
}
