package com.example.service

import android.media.audiofx.BassBoost
import android.media.audiofx.Equalizer
import android.util.Log

/**
 * Keeps the requested EQ curve independently of the Android audio-effect instance.
 * ExoPlayer can create/replace its audio session after the service starts; when that happens
 * [init] attaches a fresh effect and reapplies the user's settings to the new session.
 */
class EqualizerHelper {
    private var equalizer: Equalizer? = null
    private var bassBoost: BassBoost? = null
    private var attachedSessionId: Int = 0

    private var requestedEnabled: Boolean = true
    private var requestedBassStrength: Int = 0
    private var requestedBandLevels: IntArray = IntArray(5)
    var isSupported: Boolean = false
        private set

    fun init(audioSessionId: Int) {
        if (audioSessionId <= 0 || audioSessionId == attachedSessionId && equalizer != null) return
        releaseEffects()
        attachedSessionId = audioSessionId

        try {
            equalizer = Equalizer(0, audioSessionId).also { eq ->
                val range = eq.bandLevelRange
                for (band in 0 until minOf(eq.numberOfBands.toInt(), requestedBandLevels.size)) {
                    eq.setBandLevel(
                        band.toShort(),
                        requestedBandLevels[band].coerceIn(range[0].toInt(), range[1].toInt()).toShort()
                    )
                }
                eq.enabled = requestedEnabled
            }
        } catch (e: Exception) {
            Log.w("EqualizerHelper", "Unable to attach Equalizer to audio session $audioSessionId: ${e.message}")
            try { equalizer?.release() } catch (_: Exception) {}
            equalizer = null
        }

        try {
            bassBoost = BassBoost(0, audioSessionId).also { boost ->
                boost.setStrength(requestedBassStrength.coerceIn(0, 1000).toShort())
                boost.enabled = requestedEnabled
            }
        } catch (e: Exception) {
            Log.w("EqualizerHelper", "Unable to attach BassBoost to audio session $audioSessionId: ${e.message}")
            try { bassBoost?.release() } catch (_: Exception) {}
            bassBoost = null
        }
        isSupported = equalizer != null
    }

    fun setEnabled(enabled: Boolean) {
        requestedEnabled = enabled
        try {
            equalizer?.enabled = enabled
            bassBoost?.enabled = enabled
        } catch (e: Exception) {
            Log.w("EqualizerHelper", "Error toggling equalizer: ${e.message}")
        }
    }

    fun getBandLevels(): IntArray {
        val eq = equalizer ?: return requestedBandLevels.copyOf()
        return try {
            val count = minOf(eq.numberOfBands.toInt(), requestedBandLevels.size)
            requestedBandLevels.copyOf().also { levels ->
                for (band in 0 until count) levels[band] = eq.getBandLevel(band.toShort()).toInt()
            }
        } catch (e: Exception) {
            requestedBandLevels.copyOf()
        }
    }

    fun setBandLevel(bandIndex: Int, levelMilliBels: Int) {
        if (bandIndex !in requestedBandLevels.indices) return
        requestedBandLevels[bandIndex] = levelMilliBels.coerceIn(-1000, 1000)
        try {
            val eq = equalizer ?: return
            if (bandIndex >= eq.numberOfBands.toInt()) return
            val range = eq.bandLevelRange
            val clamped = requestedBandLevels[bandIndex].coerceIn(range[0].toInt(), range[1].toInt()).toShort()
            eq.setBandLevel(bandIndex.toShort(), clamped)
        } catch (e: Exception) {
            Log.w("EqualizerHelper", "Error setting band level: ${e.message}")
        }
    }

    fun setBassBoost(strength: Int) {
        requestedBassStrength = strength.coerceIn(0, 1000)
        try {
            bassBoost?.setStrength(requestedBassStrength.toShort())
        } catch (e: Exception) {
            Log.w("EqualizerHelper", "Error setting bass boost: ${e.message}")
        }
    }

    fun applyPreset(presetName: String) {
        val gains = presetGains(presetName)
        requestedBandLevels = gains.copyOf()
        gains.forEachIndexed { index, level -> setBandLevel(index, level) }
    }

    companion object {
        val PRESETS = listOf(
            "Flat", "Bass Boost", "Vocal", "Rock", "Pop", "Jazz",
            "Classical", "Dance", "Hip Hop", "Heavy Metal", "Folk"
        )

        fun presetGains(presetName: String): IntArray = when (presetName.lowercase()) {
            "bass boost" -> intArrayOf(600, 400, 100, 0, 0)
            "vocal" -> intArrayOf(-200, 0, 400, 300, 0)
            "rock" -> intArrayOf(500, 300, -100, 300, 500)
            "pop" -> intArrayOf(-100, 200, 500, 100, -200)
            "jazz" -> intArrayOf(400, 200, -200, 200, 500)
            "classical" -> intArrayOf(500, 300, -200, 400, 400)
            "dance" -> intArrayOf(600, 0, 200, 400, 100)
            "hip hop" -> intArrayOf(500, 300, 0, 100, 300)
            "heavy metal" -> intArrayOf(400, 100, 900, 300, 0)
            "folk" -> intArrayOf(300, 0, 0, 200, -100)
            else -> intArrayOf(0, 0, 0, 0, 0)
        }
    }

    private fun releaseEffects() {
        try { equalizer?.release() } catch (_: Exception) {}
        try { bassBoost?.release() } catch (_: Exception) {}
        equalizer = null
        bassBoost = null
        isSupported = false
    }

    fun release() {
        releaseEffects()
        attachedSessionId = 0
    }
}
