package com.example

import android.app.Application
import coil.ImageLoader
import coil.ImageLoaderFactory
import com.example.data.EmbeddedArtFetcher
import com.example.data.EmbeddedArtKeyer
import androidx.media3.cast.Cast

class MJPlayerApplication : Application(), ImageLoaderFactory {
    override fun onCreate() {
        super.onCreate()
        // Configure Media3 Cast routing explicitly so the CastPlayer can transfer
        // local playback to the receiver and return cleanly to the phone when uncast.
        val castParams = androidx.media3.cast.CastParams.Builder()
            .setRemoteToLocalEnabled(true)
            .setShowSystemOutputSwitcherOnCastButtonClick(false)
            .build()
        Cast.getSingletonInstance(this).initialize(castParams)
    }
    // Every AsyncImage uses this loader, so artwork embedded in audio files works app-wide.
    override fun newImageLoader(): ImageLoader = ImageLoader.Builder(this)
        .components {
            add(EmbeddedArtKeyer())
            add(EmbeddedArtFetcher.Factory())
        }
        .build()
}
