package com.example.data.settings

import android.content.Context
import android.net.Uri
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.withContext
import java.io.File

/** Everything the user can tune about the app's background image. A null [imagePath] = default look. */
data class BackdropSettings(
    val imagePath: String? = null,
    val blur: Int = 12,          // 0..40
    val dim: Int = 55,           // 0..90 (%)
    val cardAlpha: Int = 80,     // 30..100 (%)
    val fit: Int = 0,            // 0 fill, 1 fit, 2 centre
    val showHome: Boolean = true,
    val showLists: Boolean = true,
    val showMore: Boolean = true,
    val animate: Boolean = true
)

/**
 * Keeps the background image settings in the same DataStore file as the other settings
 * ("mj_player_settings") under their own keys, so nothing existing is touched.
 */
class BackdropStore private constructor(private val context: Context) {

    companion object {
        private val KEY_PATH = stringPreferencesKey("backdrop_image_path")
        private val KEY_BLUR = intPreferencesKey("backdrop_blur")
        private val KEY_DIM = intPreferencesKey("backdrop_dim")
        private val KEY_CARD_ALPHA = intPreferencesKey("backdrop_card_alpha")
        private val KEY_FIT = intPreferencesKey("backdrop_fit")
        private val KEY_SHOW_HOME = booleanPreferencesKey("backdrop_show_home")
        private val KEY_SHOW_LISTS = booleanPreferencesKey("backdrop_show_lists")
        private val KEY_SHOW_MORE = booleanPreferencesKey("backdrop_show_more")
        private val KEY_ANIMATE = booleanPreferencesKey("backdrop_animate")

        fun get(context: Context) = BackdropStore(context.applicationContext)
    }

    val flow: Flow<BackdropSettings> = context.dataStore.data.map { p ->
        BackdropSettings(
            imagePath = p[KEY_PATH]?.takeIf { it.isNotBlank() && File(it).exists() },
            blur = (p[KEY_BLUR] ?: 12).coerceIn(0, 40),
            dim = (p[KEY_DIM] ?: 55).coerceIn(0, 90),
            cardAlpha = (p[KEY_CARD_ALPHA] ?: 80).coerceIn(30, 100),
            fit = (p[KEY_FIT] ?: 0).coerceIn(0, 2),
            showHome = p[KEY_SHOW_HOME] ?: true,
            showLists = p[KEY_SHOW_LISTS] ?: true,
            showMore = p[KEY_SHOW_MORE] ?: true,
            animate = p[KEY_ANIMATE] ?: true
        )
    }

    private suspend fun <T> put(key: Preferences.Key<T>, value: T) {
        context.dataStore.edit { it[key] = value }
    }

    suspend fun setBlur(value: Int) = put(KEY_BLUR, value.coerceIn(0, 40))
    suspend fun setDim(value: Int) = put(KEY_DIM, value.coerceIn(0, 90))
    suspend fun setCardAlpha(value: Int) = put(KEY_CARD_ALPHA, value.coerceIn(30, 100))
    suspend fun setFit(value: Int) = put(KEY_FIT, value.coerceIn(0, 2))
    suspend fun setShowHome(value: Boolean) = put(KEY_SHOW_HOME, value)
    suspend fun setShowLists(value: Boolean) = put(KEY_SHOW_LISTS, value)
    suspend fun setShowMore(value: Boolean) = put(KEY_SHOW_MORE, value)
    suspend fun setAnimate(value: Boolean) = put(KEY_ANIMATE, value)

    /** Copies the picked image into the app's own storage and makes it the background. */
    suspend fun setImage(uri: Uri): Boolean = withContext(Dispatchers.IO) {
        try {
            val dir = File(context.filesDir, "backdrop").apply { mkdirs() }
            val out = File(dir, "bg_${System.currentTimeMillis()}.img")
            val input = context.contentResolver.openInputStream(uri) ?: return@withContext false
            input.use { source -> out.outputStream().use { sink -> source.copyTo(sink) } }
            val old = context.dataStore.data.first()[KEY_PATH]
            context.dataStore.edit { it[KEY_PATH] = out.absolutePath }
            if (!old.isNullOrBlank()) File(old).delete()
            true
        } catch (_: Exception) {
            false
        }
    }

    /** Back to the default look. */
    suspend fun clearImage() {
        withContext(Dispatchers.IO) {
            val old = context.dataStore.data.first()[KEY_PATH]
            context.dataStore.edit { it.remove(KEY_PATH) }
            if (!old.isNullOrBlank()) File(old).delete()
        }
    }
}
