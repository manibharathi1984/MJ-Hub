package com.example.ui.theme

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import com.example.data.settings.AccentMode
import com.example.data.settings.BackdropStore
import com.example.data.settings.SettingsManager
import com.example.data.settings.ThemeMode
import com.example.ui.components.AppBackdrop

enum class MJSharedLookSurface { HOME, LISTS, SETTINGS }

/**
 * Shared visual system for MJ Hub, MJ Files and MJ Gallery.
 * It deliberately reads the same DataStore used by MJ Player so the Look settings
 * are global and there is only one place to edit them.
 */
@Composable
fun MJSharedLookTheme(
    surface: MJSharedLookSurface = MJSharedLookSurface.LISTS,
    content: @Composable () -> Unit
) {
    val context = LocalContext.current
    val manager = remember { SettingsManager(context.applicationContext) }
    val backdropStore = remember { BackdropStore.get(context.applicationContext) }
    val settings by manager.settingsFlow.collectAsState(initial = com.example.data.settings.PlayerSettings())
    val backdrop by backdropStore.flow.collectAsState(initial = com.example.data.settings.BackdropSettings())

    val glassEnabled = settings.themeMode == ThemeMode.AUTO_MEDIA
    val glassColor = GlassBackgroundPalette
        .getOrNull(settings.glassBackgroundColorIndex.coerceIn(0, 19))?.color ?: EmberAccent
    val accent = when (settings.accentMode) {
        AccentMode.WARM_IVORY -> Color(0xFFD8D0C2)
        AccentMode.TERMINAL_GREEN -> Color(0xFF2EE6A6)
        AccentMode.AMBER_GLOW -> Color(0xFFF5C86B)
        AccentMode.CYAN_PULSE -> Color(0xFF5CC8FF)
        AccentMode.MOON_WHITE -> Color(0xFFE5E7EB)
        AccentMode.ROYAL_BLUE -> Color(0xFF4169E1)
        AccentMode.ELECTRIC_PURPLE -> Color(0xFF8F84FF)
        AccentMode.HOT_PINK -> Color(0xFFFF7BA9)
        AccentMode.SUNSET_ORANGE -> Color(0xFFFF8A50)
        AccentMode.LIME_POP -> Color(0xFFB7E35A)
        AccentMode.OCEAN_TEAL -> Color(0xFF35C7B0)
        AccentMode.DEEP_RED -> Color(0xFFE85D65)
        AccentMode.SKY_BLUE -> Color(0xFF5CC8FF)
        AccentMode.GRAPE -> Color(0xFF9B72CF)
        AccentMode.GOLD -> Color(0xFFF5C86B)
        AccentMode.SYSTEM, AccentMode.DYNAMIC_COVER -> EmberAccent
    }
    val activeAccent = if (glassEnabled) glassColor else accent
    val showBackdrop = when (surface) {
        MJSharedLookSurface.HOME -> backdrop.showHome
        MJSharedLookSurface.LISTS -> backdrop.showLists
        MJSharedLookSurface.SETTINGS -> backdrop.showMore
    }

    MJPlayerTheme(
        accentColor = activeAccent,
        glassBackground = glassEnabled,
        cardAlpha = backdrop.cardAlpha / 100f
    ) {
        Box(
            Modifier.fillMaxSize().background(
                if (glassEnabled) Color.Transparent else InkBase
            )
        ) {
            GlassBackground(color = glassColor, enabled = glassEnabled) {
                AppBackdrop(
                    settings = backdrop,
                    visible = backdrop.imagePath != null && showBackdrop,
                    modifier = Modifier.fillMaxSize()
                )
                content()
            }
        }
    }
}
