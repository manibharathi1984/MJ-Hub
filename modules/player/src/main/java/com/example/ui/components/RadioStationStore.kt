package com.example.ui.components

import android.content.Context
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow

/**
 * Lightweight persistence for radio favourites and recently tuned stations.
 * The station key is stable (station name + city), not its list position.
 */
object RadioStationStore {
    private const val PREFS = "mj_radio_stations"
    private const val FAVORITES = "favorites"
    private const val RECENTS = "recents"
    private const val LAST_PLAYED = "last_played"
    private const val LIMIT = 12

    private val _favorites = MutableStateFlow<Set<String>>(emptySet())
    val favorites = _favorites.asStateFlow()

    private val _recents = MutableStateFlow<List<String>>(emptyList())
    val recents = _recents.asStateFlow()

    @Synchronized
    fun load(context: Context) {
        val prefs = context.applicationContext.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
        _favorites.value = prefs.getStringSet(FAVORITES, emptySet()).orEmpty().toSet()
        _recents.value = prefs.getString(RECENTS, "").orEmpty()
            .split('\n').filter { it.isNotBlank() }.take(LIMIT)
    }

    @Synchronized
    fun toggleFavorite(context: Context, stationKey: String) {
        val updated = _favorites.value.toMutableSet().apply {
            if (!add(stationKey)) remove(stationKey)
        }
        _favorites.value = updated
        context.applicationContext.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
            .edit().putStringSet(FAVORITES, updated).apply()
    }

    @Synchronized
    fun lastPlayedKey(context: Context): String? =
        context.applicationContext.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
            .getString(LAST_PLAYED, null)

    @Synchronized
    fun recordLastPlayed(context: Context, stationKey: String) {
        context.applicationContext.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
            .edit().putString(LAST_PLAYED, stationKey).apply()
    }

    @Synchronized
    fun recordRecent(context: Context, stationKey: String) {
        val updated = (listOf(stationKey) + _recents.value.filterNot { it == stationKey }).take(LIMIT)
        _recents.value = updated
        context.applicationContext.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
            .edit().putString(RECENTS, updated.joinToString("\n")).apply()
    }
}
