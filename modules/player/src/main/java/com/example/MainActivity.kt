package com.example

import android.os.Bundle
import android.Manifest
import android.content.pm.PackageManager
import androidx.activity.result.contract.ActivityResultContracts
import androidx.core.content.ContextCompat
import android.content.res.Configuration
import android.app.PictureInPictureParams
import android.media.AudioManager
import android.content.pm.ActivityInfo
import android.os.Build
import android.view.View
import android.graphics.Rect
import android.util.Rational
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.activity.SystemBarStyle
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.lifecycle.lifecycleScope
import kotlinx.coroutines.launch
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.withTimeoutOrNull
import androidx.core.view.WindowCompat
import androidx.core.view.WindowInsetsCompat
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.material3.Scaffold
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.Text
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.NavigationRailItemDefaults
import androidx.compose.material3.Icon
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.MusicNote
import androidx.compose.material.icons.filled.Movie
import androidx.compose.material.icons.filled.Radio
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.runtime.SideEffect
import androidx.compose.ui.platform.LocalView
import androidx.core.view.WindowInsetsControllerCompat
import android.app.Activity
import androidx.compose.ui.Modifier
import androidx.compose.ui.Alignment
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalConfiguration
import com.example.ui.components.AddToPlaylistDialog
import com.example.ui.components.CollectionKind
import com.example.ui.components.CollectionScreen
import com.example.ui.components.EqualizerDialog
import com.example.ui.components.GroupMode
import com.example.ui.components.GroupedTracksScreen
import com.example.ui.components.LibraryScreen
import com.example.ui.components.VideoLibraryScreen
import com.example.ui.components.HomeScreen
import com.example.ui.components.MiniPlayerBar
import com.example.ui.components.OnboardingDialog
import com.example.ui.components.PlaylistDetailScreen
import com.example.ui.components.PlayerQueuePager
import com.example.ui.components.PlaylistsScreen
import com.example.ui.components.RadioScreen
import com.example.ui.components.SearchScreen
import com.example.ui.components.tamilFmStations
import com.example.ui.components.SettingsScreen
import com.example.ui.components.AppBackdrop
import com.example.ui.components.backdropAllowed
import com.example.ui.components.SleepTimerDialog
import com.example.ui.components.StatsScreen
import com.example.ui.theme.MJPlayerTheme
import com.example.ui.theme.TerminalBlack
import com.example.ui.theme.TerminalRaisedPanel
import com.example.ui.theme.TerminalSurfaceElevated
import com.example.ui.theme.SecondaryText
import com.example.ui.theme.LocalAccentColor
import com.example.ui.theme.WarmIvory
import com.example.data.settings.ThemeMode
import com.example.data.settings.BackdropSettings
import com.example.data.settings.BackdropStore
import androidx.compose.ui.unit.dp
import com.example.service.PlaybackService
import com.example.viewmodel.MainViewModel
import com.example.viewmodel.Screen

class MainActivity : ComponentActivity() {
    // CI rebuild marker: verified punch-hole fullscreen/cutout implementation.

    // Build verification: Home/Audio/Video/Others/Radio navigation and FM top back action.

    private val viewModel: MainViewModel by viewModels()

    private fun handleIncomingMedia(source: android.content.Intent?) {
        val incoming = source?.data ?: return
        lifecycleScope.launch {
            val matches = withTimeoutOrNull(15_000L) {
                viewModel.allTracks.first { tracks -> tracks.any { it.contentUri == incoming.toString() } }
            }.orEmpty()
            matches.firstOrNull { it.contentUri == incoming.toString() }?.let(viewModel::playTrack)
        }
    }

    override fun onNewIntent(intent: android.content.Intent) {
        super.onNewIntent(intent)
        setIntent(intent)
        openLookSettingsRequested = intent.getBooleanExtra("com.example.OPEN_SETTINGS", false)
        if (openLookSettingsRequested) viewModel.navigateTo(Screen.SETTINGS)
        handleIncomingMedia(intent)
    }
    private val mediaPermissionLauncher = registerForActivityResult(
        ActivityResultContracts.RequestMultiplePermissions()
    ) { grants ->
        if (grants.values.any { it }) { viewModel.scanDeviceMedia(); handleIncomingMedia(intent) }
    }
    // Video brightness is session-persistent, but is applied only while the video screen is visible.
    private var videoBrightness: Float? = null
    private var wasInPictureInPicture = false
    private var videoFullscreenActive = false
    private var videoUnderNotchActive = true
    private var openLookSettingsRequested = false

    fun restoreVideoBrightness(uri: String) {
        lifecycleScope.launch {
            val saved = viewModel.settingsManager.videoBrightness(uri).first()
            if (saved != null) {
                videoBrightness = saved
                val attrs = window.attributes
                attrs.screenBrightness = saved
                window.attributes = attrs
            } else {
                applyVideoBrightness()
            }
        }
    }

    fun applyVideoBrightness() {
        val attrs = window.attributes
        if (videoBrightness == null) {
            videoBrightness = if (attrs.screenBrightness in 0f..1f) attrs.screenBrightness else 0.5f
        }
        attrs.screenBrightness = videoBrightness!!.coerceIn(0.05f, 1f)
        window.attributes = attrs
        val uri = viewModel.currentTrack.value?.contentUri.orEmpty()
        if (uri.isNotBlank()) {
            lifecycleScope.launch {
                viewModel.settingsManager.setVideoBrightness(uri, videoBrightness!!.coerceIn(0.05f, 1f))
            }
        }
    }

    fun adjustVideoBrightness(delta: Float) {
        val attrs = window.attributes
        val current = videoBrightness
            ?: (attrs.screenBrightness.takeIf { it in 0f..1f } ?: 0.5f)
        videoBrightness = (current + delta).coerceIn(0.05f, 1f)
        attrs.screenBrightness = videoBrightness!!
        window.attributes = attrs
        val uri = viewModel.currentTrack.value?.contentUri.orEmpty()
        if (uri.isNotBlank()) lifecycleScope.launch { viewModel.settingsManager.setVideoBrightness(uri, videoBrightness!!) }
    }

    fun adjustVideoVolume(delta: Int) {
        val audioManager = getSystemService(AudioManager::class.java)
        audioManager.adjustStreamVolume(
            AudioManager.STREAM_MUSIC,
            if (delta > 0) AudioManager.ADJUST_RAISE else AudioManager.ADJUST_LOWER,
            0
        )
    }

    /**
     * Video fullscreen uses the complete physical display bounds.
     *
     * Edge-to-edge is forced, display-cutout mode is ALWAYS, and the window's
     * decor is laid out behind system bars/cutouts. This is intentionally
     * independent of the normal app content insets so a landscape punch-hole
     * does not reserve a black strip beside the video.
     */
    fun setVideoDisplayUnderNotch(enabled: Boolean) {
        videoUnderNotchActive = enabled
        // Keep the activity edge-to-edge for the entire video session. The Compose
        // controls apply safe insets separately, while the TextureView may draw behind
        // the punch-hole when enabled.
        WindowCompat.setDecorFitsSystemWindows(window, false)
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.P) {
            window.attributes = window.attributes.apply {
                layoutInDisplayCutoutMode = if (enabled) {
                    android.view.WindowManager.LayoutParams.LAYOUT_IN_DISPLAY_CUTOUT_MODE_ALWAYS
                } else {
                    android.view.WindowManager.LayoutParams.LAYOUT_IN_DISPLAY_CUTOUT_MODE_DEFAULT
                }
            }
        }
        window.decorView.systemUiVisibility =
            View.SYSTEM_UI_FLAG_LAYOUT_STABLE or
                View.SYSTEM_UI_FLAG_LAYOUT_FULLSCREEN or
                View.SYSTEM_UI_FLAG_LAYOUT_HIDE_NAVIGATION
    }

    fun setCastRemoteMode(enabled: Boolean) {
        // During Cast, the receiver owns the video surface. Keep the app visually blank and
        // do not keep the phone display awake. When Cast ends, normal video rendering resumes.
        if (enabled) {
            window.clearFlags(android.view.WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON)
        } else {
            window.addFlags(android.view.WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON)
        }
    }

    fun setVideoFullscreen(enabled: Boolean) {
        videoFullscreenActive = enabled
        // Video fullscreen is a true edge-to-edge landscape window. The cutout mode is
        // ALWAYS so the video canvas is allowed to occupy the camera/hole-punch side too.
        requestedOrientation = if (enabled) {
            ActivityInfo.SCREEN_ORIENTATION_SENSOR_LANDSCAPE
        } else {
            ActivityInfo.SCREEN_ORIENTATION_SENSOR
        }
        // Do not use FLAG_LAYOUT_NO_LIMITS here. Edge-to-edge + an explicit cutout mode
        // lets the video surface occupy the whole display, including the camera/cutout
        // side when the phone is rotated to landscape.
        // Fullscreen video owns the entire physical display, including the
        // punch-hole/cutout side. Never let the normal app safe-area policy shrink it.
        WindowCompat.setDecorFitsSystemWindows(window, false)
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.P) {
            window.attributes = window.attributes.apply {
                layoutInDisplayCutoutMode = if (videoUnderNotchActive) {
                    android.view.WindowManager.LayoutParams.LAYOUT_IN_DISPLAY_CUTOUT_MODE_ALWAYS
                } else {
                    android.view.WindowManager.LayoutParams.LAYOUT_IN_DISPLAY_CUTOUT_MODE_DEFAULT
                }
            }
        }
        window.decorView.systemUiVisibility =
            View.SYSTEM_UI_FLAG_LAYOUT_STABLE or
                View.SYSTEM_UI_FLAG_LAYOUT_FULLSCREEN or
                View.SYSTEM_UI_FLAG_LAYOUT_HIDE_NAVIGATION

        val controller = WindowCompat.getInsetsController(window, window.decorView)
        controller.systemBarsBehavior =
            androidx.core.view.WindowInsetsControllerCompat.BEHAVIOR_SHOW_TRANSIENT_BARS_BY_SWIPE

        if (enabled) {
            controller.hide(WindowInsetsCompat.Type.systemBars())
            window.decorView.post {
                WindowCompat.getInsetsController(window, window.decorView)
                    .hide(WindowInsetsCompat.Type.systemBars())
            }
        } else {
            controller.show(WindowInsetsCompat.Type.systemBars())
            // The app was edge-to-edge before video playback; keep that policy so the
            // video surface can continue drawing behind the camera cutout in portrait too.
            WindowCompat.setDecorFitsSystemWindows(window, false)
            window.decorView.post {
                WindowCompat.getInsetsController(window, window.decorView)
                    .show(WindowInsetsCompat.Type.systemBars())
            }
        }
    }

    fun toggleVideoOrientation() {
        requestedOrientation = if (requestedOrientation == ActivityInfo.SCREEN_ORIENTATION_SENSOR_LANDSCAPE) {
            ActivityInfo.SCREEN_ORIENTATION_UNSPECIFIED
        } else {
            ActivityInfo.SCREEN_ORIENTATION_SENSOR_LANDSCAPE
        }
    }

    fun resetVideoOrientation() {
        requestedOrientation = ActivityInfo.SCREEN_ORIENTATION_UNSPECIFIED
    }

    /**
     * Re-apply the immersive/cutout policy after a landscape-to-landscape rotation.
     * The player itself stays in the media service, so the surface can resize without
     * restarting playback or losing the selected fullscreen mode.
     */
    override fun onConfigurationChanged(newConfig: Configuration) {
        super.onConfigurationChanged(newConfig)
        if (videoFullscreenActive && !isInPictureInPictureMode) {
            WindowCompat.setDecorFitsSystemWindows(window, false)
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.P) {
                window.attributes = window.attributes.apply {
                    layoutInDisplayCutoutMode = if (videoUnderNotchActive) {
                        android.view.WindowManager.LayoutParams.LAYOUT_IN_DISPLAY_CUTOUT_MODE_ALWAYS
                    } else {
                        android.view.WindowManager.LayoutParams.LAYOUT_IN_DISPLAY_CUTOUT_MODE_DEFAULT
                    }
                }
            }
            window.decorView.systemUiVisibility =
                View.SYSTEM_UI_FLAG_LAYOUT_STABLE or
                    View.SYSTEM_UI_FLAG_LAYOUT_FULLSCREEN or
                    View.SYSTEM_UI_FLAG_LAYOUT_HIDE_NAVIGATION
            window.decorView.post {
                WindowCompat.getInsetsController(window, window.decorView)
                    .hide(WindowInsetsCompat.Type.systemBars())
            }
        }
    }

    fun prepareVideoPictureInPicture() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O &&
            packageManager.hasSystemFeature(android.content.pm.PackageManager.FEATURE_PICTURE_IN_PICTURE) &&
            viewModel.currentTrack.value?.isVideo == true
        ) {
            val player = PlaybackService.instance?.player
            val videoSize = player?.videoSize
            val builder = PictureInPictureParams.Builder()
            if (videoSize != null && videoSize.width > 0 && videoSize.height > 0) {
                val ratio = (videoSize.width.toFloat() / videoSize.height.toFloat())
                    .coerceIn(1f / 2.39f, 2.39f)
                builder.setAspectRatio(Rational((ratio * 1000).toInt(), 1000))
            }
            val sourceRect = Rect()
            window.decorView.getGlobalVisibleRect(sourceRect)
            if (!sourceRect.isEmpty) builder.setSourceRectHint(sourceRect)
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
                builder.setAutoEnterEnabled(player?.isPlaying == true)
                builder.setSeamlessResizeEnabled(true)
            }
            setPictureInPictureParams(builder.build())
        }
    }

    fun enterVideoPictureInPicture() {
        // PiP is intentionally restricted to actively playing video.
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O &&
            packageManager.hasSystemFeature(android.content.pm.PackageManager.FEATURE_PICTURE_IN_PICTURE) &&
            viewModel.currentTrack.value?.isVideo == true &&
            PlaybackService.instance?.player?.isPlaying == true
        ) {
            val player = PlaybackService.instance?.player
            val videoSize = player?.videoSize
            val builder = PictureInPictureParams.Builder()
            if (videoSize != null && videoSize.width > 0 && videoSize.height > 0) {
                val ratio = (videoSize.width.toFloat() / videoSize.height.toFloat())
                    .coerceIn(1f / 2.39f, 2.39f)
                builder.setAspectRatio(Rational((ratio * 1000).toInt(), 1000))
            }
            val sourceRect = Rect()
            window.decorView.getGlobalVisibleRect(sourceRect)
            if (!sourceRect.isEmpty) builder.setSourceRectHint(sourceRect)
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
                // Android 12+ supports a smooth automatic transition to PiP when the user
                // leaves the activity with an active video.
                builder.setAutoEnterEnabled(player?.isPlaying == true)
                builder.setSeamlessResizeEnabled(true)
            }
            setPictureInPictureParams(builder.build())
            enterPictureInPictureMode(builder.build())
        }
    }

    override fun onUserLeaveHint() {
        super.onUserLeaveHint()
        // PiP is allowed only while a video is actively playing. Paused/stopped videos
        // must stay in the normal player and must never enter PiP.
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O &&
            !isInPictureInPictureMode &&
            viewModel.currentTrack.value?.isVideo == true &&
            PlaybackService.instance?.player?.isPlaying == true
        ) {
            enterVideoPictureInPicture()
        }
    }

    override fun onPictureInPictureModeChanged(isInPictureInPictureMode: Boolean) {
        super.onPictureInPictureModeChanged(isInPictureInPictureMode)
        if (wasInPictureInPicture && !isInPictureInPictureMode) {
            // Closing the PiP window must stop the video rather than leaving
            // background playback running.
            PlaybackService.instance?.player?.stop()
        }
        wasInPictureInPicture = isInPictureInPictureMode
    }

    override fun onStop() {
        // Do not stop the video here: onStop is also part of the transition into PiP.
        // The playback service owns the player lifecycle.
        super.onStop()
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        openLookSettingsRequested = intent.getBooleanExtra("com.example.OPEN_SETTINGS", false)
        if (openLookSettingsRequested) viewModel.navigateTo(Screen.SETTINGS)
        val mediaPermissions = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            arrayOf(Manifest.permission.READ_MEDIA_AUDIO, Manifest.permission.READ_MEDIA_VIDEO)
        } else {
            arrayOf(Manifest.permission.READ_EXTERNAL_STORAGE)
        }
        val missingMediaPermissions = mediaPermissions.filter {
            ContextCompat.checkSelfPermission(this, it) != PackageManager.PERMISSION_GRANTED
        }
        if (missingMediaPermissions.isEmpty()) {
            viewModel.scanDeviceMedia()
            handleIncomingMedia(intent)
        } else {
            mediaPermissionLauncher.launch(missingMediaPermissions.toTypedArray())
        }
        // The UI is always dark, so force light system-bar icons regardless of the system theme.
        enableEdgeToEdge(
            statusBarStyle = SystemBarStyle.dark(android.graphics.Color.TRANSPARENT),
            navigationBarStyle = SystemBarStyle.dark(android.graphics.Color.TRANSPARENT)
        )
        // Allow the now-playing artwork to extend behind the camera punch-hole.
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.P) {
            window.attributes = window.attributes.apply {
                layoutInDisplayCutoutMode =
                    android.view.WindowManager.LayoutParams.LAYOUT_IN_DISPLAY_CUTOUT_MODE_ALWAYS
            }
        }

        setContent {
            val activeAccent by viewModel.activeAccentColor.collectAsState()
            val appSettings by viewModel.settings.collectAsState()
            val glassEnabled = appSettings.themeMode == ThemeMode.AUTO_MEDIA
            val accent = if (glassEnabled) activeAccent else WarmIvory
            val glassColor = activeAccent

            MJPlayerTheme(accentColor = accent, glassBackground = glassEnabled) {
                Box(
                    modifier = Modifier.fillMaxSize().background(
                        if (glassEnabled) Color.Transparent else Color.Black
                    )
                ) {
                    // Keep the app in one stable composition position while changing colourways.
                    com.example.ui.theme.GlassBackground(color = glassColor, enabled = glassEnabled) {
                        MJPlayerApp(viewModel = viewModel, openLookSettingsRequested = openLookSettingsRequested, onCloseLookSettings = { finish() })
                    }
                }
            }
        }
    }
}

@Composable
fun MJPlayerApp(viewModel: MainViewModel, openLookSettingsRequested: Boolean = false, onCloseLookSettings: () -> Unit = {}) {
    val isLandscape = LocalConfiguration.current.orientation == Configuration.ORIENTATION_LANDSCAPE
    val currentScreen by viewModel.currentScreen.collectAsState()
    val backdropContext = androidx.compose.ui.platform.LocalContext.current
    val backdropStore = remember(backdropContext) { BackdropStore.get(backdropContext) }
    val backdropSettings by backdropStore.flow.collectAsState(initial = BackdropSettings())
    val showBackdrop = backdropSettings.imagePath != null && backdropAllowed(currentScreen, backdropSettings)
    val appSettings by viewModel.settings.collectAsState()
    val activeAccent by viewModel.activeAccentColor.collectAsState()
    val autoMediaTheme = appSettings.themeMode == ThemeMode.AUTO_MEDIA
    val currentTrack by viewModel.currentTrack.collectAsState()
    val isPlaying by viewModel.isPlaying.collectAsState()
    val isEqOpen by viewModel.isEqualizerOpen.collectAsState()
    val isSleepTimerOpen by viewModel.isSleepTimerOpen.collectAsState()
    val trackToAddToPlaylist by viewModel.trackToAddToPlaylist.collectAsState()
    val selectedPlaylist by viewModel.selectedPlaylist.collectAsState()
    val favoriteTracks by viewModel.favoriteTracks.collectAsState(initial = emptyList())
    val playHistory by viewModel.playHistory.collectAsState()
    val onboardingComplete by viewModel.onboardingComplete.collectAsState()
    val systemBarView = LocalView.current
    var radioLaunchIndex by remember { mutableStateOf<Int?>(null) }

    // Hide only the status bar on the audio player. Keep navigation controls available;
    // the artwork itself draws behind both system-bar regions and the camera cutout.
    SideEffect {
        val activity = systemBarView.context as? Activity
        val controller = activity?.window?.let { WindowInsetsControllerCompat(it, systemBarView) }
        when {
            (currentScreen == Screen.PLAYER || currentScreen == Screen.QUEUE) && currentTrack?.isVideo == true -> Unit
            currentScreen == Screen.PLAYER || currentScreen == Screen.QUEUE -> {
                // Reassert edge-to-edge for the audio viewer whenever it becomes active.
                // This prevents the window from reserving a black status-bar/cutout strip:
                // the artwork layer can draw underneath, while Compose keeps the controls
                // inside WindowInsets.safeDrawing below the physical camera cutout.
                activity?.let { host ->
                    WindowCompat.setDecorFitsSystemWindows(host.window, false)
                    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.P) {
                        val attributes = host.window.attributes
                        if (attributes.layoutInDisplayCutoutMode !=
                            android.view.WindowManager.LayoutParams.LAYOUT_IN_DISPLAY_CUTOUT_MODE_ALWAYS
                        ) {
                            host.window.attributes = attributes.apply {
                                layoutInDisplayCutoutMode =
                                    android.view.WindowManager.LayoutParams.LAYOUT_IN_DISPLAY_CUTOUT_MODE_ALWAYS
                            }
                        }
                    }
                }
                controller?.hide(WindowInsetsCompat.Type.statusBars())
                controller?.systemBarsBehavior = WindowInsetsControllerCompat.BEHAVIOR_SHOW_TRANSIENT_BARS_BY_SWIPE
            }
            else -> controller?.show(WindowInsetsCompat.Type.statusBars())
        }
    }

    if (onboardingComplete == false) OnboardingDialog(viewModel = viewModel)

    BackHandler(enabled = currentScreen != Screen.HOME) {
        when (currentScreen) {
            Screen.PLAYLIST_DETAIL -> viewModel.navigateTo(Screen.PLAYLISTS)
            Screen.PLAYER, Screen.QUEUE -> viewModel.navigateTo(Screen.HOME)
            Screen.AUDIO, Screen.LIBRARY, Screen.VIDEO, Screen.VIDEOS, Screen.OTHERS,
            Screen.SETTINGS, Screen.ABOUT, Screen.PLAYLISTS, Screen.FAVORITES,
            Screen.HISTORY, Screen.STATS, Screen.ALBUMS, Screen.ARTISTS, Screen.RADIO, Screen.SEARCH ->
                viewModel.navigateTo(Screen.HOME)
            Screen.HOME -> Unit
        }
    }

    Box(Modifier.fillMaxSize()) {
        AppBackdrop(settings = backdropSettings, visible = showBackdrop)
        Scaffold(
        modifier = Modifier.fillMaxSize().background(if (autoMediaTheme || showBackdrop) Color.Transparent else TerminalBlack),
        containerColor = if (autoMediaTheme || showBackdrop) Color.Transparent else TerminalBlack,
        // Video owns the full physical display; its own overlay applies safe insets
        // while the TextureView remains free to draw under the camera cutout.
        contentWindowInsets = if (
            currentScreen == Screen.PLAYER || currentScreen == Screen.QUEUE
        ) {
            // The player owns the full top display; artwork draws behind the status bar
            // and punch-hole. Player controls and lyrics apply their own safe insets.
            androidx.compose.foundation.layout.WindowInsets(0, 0, 0, 0)
        } else {
            androidx.compose.material3.ScaffoldDefaults.contentWindowInsets
        },
        bottomBar = { }
    ) { innerPadding ->
        Column(Modifier.fillMaxSize().padding(innerPadding)) {
            AnimatedContent(
                targetState = currentScreen,
                contentKey = { if (it == Screen.QUEUE) Screen.PLAYER else it },
                transitionSpec = { fadeIn(tween(200)) togetherWith fadeOut(tween(150)) },
                label = "screen",
                modifier = Modifier.weight(1f)
            ) { screen ->
                when (screen) {
                    Screen.HOME -> HomeScreen(viewModel, onRadioSelected = { station ->
                        radioLaunchIndex = tamilFmStations.indexOf(station)
                        viewModel.navigateTo(Screen.RADIO)
                    })
                    Screen.SEARCH -> SearchScreen(
                        viewModel = viewModel,
                        onBack = { viewModel.navigateTo(Screen.HOME) },
                        onRadioSelected = { station ->
                            radioLaunchIndex = tamilFmStations.indexOf(station)
                            viewModel.navigateTo(Screen.RADIO)
                        }
                    )
                    Screen.RADIO -> RadioScreen(
                        initialStationIndex = radioLaunchIndex,
                        onInitialStationConsumed = { radioLaunchIndex = null },
                        onBack = { viewModel.navigateTo(Screen.HOME) }
                    )
                    Screen.OTHERS -> viewModel.navigateTo(Screen.HOME)
                    Screen.AUDIO, Screen.LIBRARY -> LibraryScreen(
                        viewModel = viewModel, title = "ALL AUDIO",
                        onBack = { viewModel.navigateTo(Screen.HOME) }
                    )
                    Screen.VIDEO, Screen.VIDEOS -> VideoLibraryScreen(
                        viewModel = viewModel,
                        onBack = { viewModel.navigateTo(Screen.HOME) }
                    )
                    Screen.PLAYER, Screen.QUEUE -> PlayerQueuePager(
                        viewModel = viewModel, currentScreen = screen,
                        onOpenDrawer = { viewModel.navigateTo(Screen.HOME) }
                    )
                    Screen.STATS -> StatsScreen(viewModel, onBack = { viewModel.navigateTo(Screen.HOME) })
                    Screen.PLAYLISTS -> PlaylistsScreen(viewModel, onBack = { viewModel.navigateTo(Screen.HOME) })
                    Screen.PLAYLIST_DETAIL -> selectedPlaylist?.let { pl ->
                        PlaylistDetailScreen(viewModel, pl, onBack = { viewModel.navigateTo(Screen.PLAYLISTS) })
                    } ?: viewModel.navigateTo(Screen.PLAYLISTS)
                    Screen.ALBUMS -> GroupedTracksScreen(viewModel, GroupMode.ALBUMS, onBack = { viewModel.navigateTo(Screen.HOME) })
                    Screen.ARTISTS -> GroupedTracksScreen(viewModel, GroupMode.ARTISTS, onBack = { viewModel.navigateTo(Screen.HOME) })
                    Screen.FAVORITES -> CollectionScreen(viewModel, CollectionKind.FAVORITES, "Favorites", favoriteTracks, onBack = { viewModel.navigateTo(Screen.HOME) })
                    Screen.HISTORY -> {
                        val historyTracks = playHistory.map {
                            com.example.data.model.Track(
                                id = it.trackId, contentUri = it.uri, title = it.title,
                                artist = it.artist, album = it.album, durationMs = it.durationMs,
                                albumArtUri = it.albumArtUri
                            )
                        }
                        CollectionScreen(viewModel, CollectionKind.HISTORY, "Recently played",
                            historyTracks, onBack = { viewModel.navigateTo(Screen.HOME) })
                    }
                    Screen.SETTINGS, Screen.ABOUT -> SettingsScreen(viewModel, onBack = { if (openLookSettingsRequested) onCloseLookSettings() else viewModel.navigateTo(Screen.HOME) }, initialTabIndex = if (openLookSettingsRequested) 2 else 0)
                }
            }

            val track = currentTrack
            if (track != null && currentScreen != Screen.PLAYER &&
                currentScreen != Screen.QUEUE && currentScreen != Screen.PLAYLIST_DETAIL && currentScreen != Screen.RADIO) {
                MiniPlayerBar(viewModel = viewModel, track = track)
            }
            }
        }
    }
    
    if (isEqOpen) EqualizerDialog(viewModel, onDismiss = { viewModel.closeEqualizer() })
    if (isSleepTimerOpen) SleepTimerDialog(viewModel, onDismiss = { viewModel.closeSleepTimer() })
    trackToAddToPlaylist?.let { track ->
        AddToPlaylistDialog(viewModel, track, onDismiss = { viewModel.setTrackToAddToPlaylist(null) })
    }
}
