package com.example.ui.components

import android.graphics.Typeface
import android.view.GestureDetector
import android.view.LayoutInflater
import android.view.MotionEvent
import android.view.ViewGroup
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.ui.Modifier
import androidx.compose.ui.keepScreenOn
import androidx.compose.ui.viewinterop.AndroidView
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.media3.common.Player
import androidx.media3.common.util.UnstableApi
import androidx.media3.ui.AspectRatioFrameLayout
import androidx.media3.ui.CaptionStyleCompat
import androidx.media3.ui.PlayerView
import com.example.R
import com.example.service.PlaybackService
import com.example.ui.theme.TerminalBlack

/**
 * Media3 video surface with one gesture layer.
 *
 * The stock PlayerView controller is disabled because MainPlayerScreen owns the
 * VLC-style overlay and progress bar. This prevents two seek bars being rendered.
 *
 * Gestures (one swipe = one job, decided by the first movement):
 *  - horizontal swipe: seek. [onSeekDrag] reports the total distance moved (in ms) while the
 *    finger is down, and once more with finished = true when it lifts. The screen shows the target
 *    time and seeks once, on release.
 *  - vertical swipe: left half brightness, right half volume.
 *  - double tap: left / right = seek back / forward, middle = play / pause.
 */
@Composable
@OptIn(UnstableApi::class)
fun VideoPlayerSurface(
    modifier: Modifier = Modifier,
    player: Player? = PlaybackService.instance?.player,
    resizeMode: Int = AspectRatioFrameLayout.RESIZE_MODE_FIT,
    touchEnabled: Boolean = true,
    gestureEnabled: Boolean = true,
    forcedAspectRatio: Float? = null,
    subtitleFontScale: Float = 1.0f,
    subtitleBottomPaddingFraction: Float = 0.08f,
    subtitleStyle: Int = 0,
    onSingleTap: (() -> Unit)? = null,
    onDoubleTap: ((x: Float, width: Int) -> Unit)? = null,
    onSeekDrag: ((totalDeltaMs: Long, finished: Boolean) -> Unit)? = null,
    onVerticalLevel: ((leftSide: Boolean, delta: Float) -> Unit)? = null
) {
    val resolvedPlayer = remember(player) { player }

    // The AndroidView factory runs once, so everything it listens to must be read through
    // these holders. Otherwise a later change (for example locking the controls) never
    // reaches the gesture code.
    val touchNow = rememberUpdatedState(touchEnabled)
    val gestureNow = rememberUpdatedState(gestureEnabled)
    val singleTapNow = rememberUpdatedState(onSingleTap)
    val doubleTapNow = rememberUpdatedState(onDoubleTap)
    val seekDragNow = rememberUpdatedState(onSeekDrag)
    val levelNow = rememberUpdatedState(onVerticalLevel)

    AndroidView(
        modifier = modifier
            .fillMaxSize()
            .keepScreenOn()
            .background(TerminalBlack),
        factory = { context ->
            // Use a TextureView for fullscreen video. SurfaceView is Media3's default, but its
            // separate surface can be clipped at a punch-hole display cutout even when the
            // Activity is edge-to-edge. TextureView stays inside the normal View hierarchy.
            (LayoutInflater.from(context).inflate(R.layout.mj_player_video_view, null) as PlayerView).apply {
                // The video surface must use the physical fullscreen window bounds, not
                // Android's safe drawing/cutout area.
                fitsSystemWindows = false
                clipToPadding = false
                clipChildren = false
                ViewCompat.setOnApplyWindowInsetsListener(this) { _, _ -> WindowInsetsCompat.CONSUMED }
                useController = false
                setResizeMode(resizeMode)
                (videoSurfaceView as? AspectRatioFrameLayout)?.setAspectRatio(forcedAspectRatio ?: 0f)
                setEnableComposeSurfaceSyncWorkaround(true)
                setShutterBackgroundColor(android.graphics.Color.BLACK)
                applySubtitleStyle(this, subtitleFontScale, subtitleBottomPaddingFraction, subtitleStyle)
                layoutParams = ViewGroup.LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT,
                    ViewGroup.LayoutParams.MATCH_PARENT
                )

                // 0 = undecided, 1 = horizontal (seek), 2 = vertical (brightness / volume)
                var gestureAxis = 0
                // Total horizontal travel of the current swipe, in milliseconds of video.
                var seekTotalMs = 0L

                val detector = GestureDetector(
                    context,
                    object : GestureDetector.SimpleOnGestureListener() {
                        override fun onDown(e: MotionEvent): Boolean = touchNow.value

                        override fun onSingleTapConfirmed(e: MotionEvent): Boolean {
                            if (touchNow.value) singleTapNow.value?.invoke()
                            return true
                        }

                        override fun onDoubleTap(e: MotionEvent): Boolean {
                            if (touchNow.value && gestureNow.value) doubleTapNow.value?.invoke(e.x, width)
                            return true
                        }

                        override fun onScroll(
                            e1: MotionEvent?,
                            e2: MotionEvent,
                            distanceX: Float,
                            distanceY: Float
                        ): Boolean {
                            if (!touchNow.value || !gestureNow.value || e1 == null) return false
                            if (gestureAxis == 0) {
                                gestureAxis =
                                    if (kotlin.math.abs(distanceX) > kotlin.math.abs(distanceY)) 1 else 2
                            }
                            if (gestureAxis == 1) {
                                // Roughly 100 px = 10 seconds, like VLC.
                                seekTotalMs += (-distanceX * 100f).toLong()
                                seekDragNow.value?.invoke(seekTotalMs, false)
                            } else {
                                // Left half = brightness; right half = media volume.
                                val delta = (distanceY / 900f).coerceIn(-0.08f, 0.08f)
                                levelNow.value?.invoke(e1.x < width / 2f, delta)
                            }
                            return true
                        }
                    }
                )

                // Prefer the actual video surface, but also listen on PlayerView itself.
                // Some devices route touches to the PlayerView (rather than its TextureView),
                // especially when the phone-side surface is detached in TV-only/blackout mode.
                // Child events are consumed here, so the parent listener is only a fallback.
                val gestureTouchHandler: (android.view.View, MotionEvent) -> Boolean = { target, event ->
                    if (!touchNow.value) {
                        true
                    } else {
                        if (event.actionMasked == MotionEvent.ACTION_DOWN) {
                            gestureAxis = 0
                            seekTotalMs = 0L
                        }
                        if (event.actionMasked == MotionEvent.ACTION_DOWN ||
                            event.actionMasked == MotionEvent.ACTION_MOVE
                        ) {
                            target.parent?.requestDisallowInterceptTouchEvent(true)
                        }
                        detector.onTouchEvent(event)
                        if (event.actionMasked == MotionEvent.ACTION_UP ||
                            event.actionMasked == MotionEvent.ACTION_CANCEL
                        ) {
                            if (gestureAxis == 1) seekDragNow.value?.invoke(seekTotalMs, true)
                            gestureAxis = 0
                            seekTotalMs = 0L
                            target.parent?.requestDisallowInterceptTouchEvent(false)
                        }
                        true
                    }
                }
                setOnTouchListener(gestureTouchHandler)
                (videoSurfaceView ?: this).setOnTouchListener(gestureTouchHandler)
            }
        },
        update = { view ->
            view.player = resolvedPlayer
            view.useController = false
            view.setEnableComposeSurfaceSyncWorkaround(true)
            view.setResizeMode(resizeMode)
            (view.videoSurfaceView as? AspectRatioFrameLayout)?.setAspectRatio(forcedAspectRatio ?: 0f)
            applySubtitleStyle(view, subtitleFontScale, subtitleBottomPaddingFraction, subtitleStyle)
            view.setCustomErrorMessage(
                resolvedPlayer?.playerError?.let { error ->
                    error.message?.takeIf { it.isNotBlank() } ?: "Video playback failed."
                }
            )
        }
    )
}

@OptIn(UnstableApi::class)
private fun applySubtitleStyle(view: PlayerView, fontScale: Float, bottomPadding: Float, style: Int) {
    view.subtitleView?.apply {
        setFractionalTextSize(fontScale.coerceIn(0.5f, 2.0f) * 5.0f)
        setBottomPaddingFraction(bottomPadding.coerceIn(0f, 0.45f))
        setStyle(
            when (style) {
                1 -> CaptionStyleCompat(
                    android.graphics.Color.WHITE, android.graphics.Color.TRANSPARENT,
                    android.graphics.Color.TRANSPARENT, CaptionStyleCompat.EDGE_TYPE_OUTLINE,
                    android.graphics.Color.BLACK, Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
                )
                2 -> CaptionStyleCompat(
                    android.graphics.Color.YELLOW, android.graphics.Color.argb(190, 0, 0, 0),
                    android.graphics.Color.TRANSPARENT, CaptionStyleCompat.EDGE_TYPE_NONE,
                    android.graphics.Color.TRANSPARENT, Typeface.create(Typeface.DEFAULT, Typeface.NORMAL)
                )
                3 -> CaptionStyleCompat(
                    android.graphics.Color.CYAN, android.graphics.Color.TRANSPARENT,
                    android.graphics.Color.TRANSPARENT, CaptionStyleCompat.EDGE_TYPE_DROP_SHADOW,
                    android.graphics.Color.BLACK, Typeface.create(Typeface.MONOSPACE, Typeface.BOLD)
                )
                else -> CaptionStyleCompat.DEFAULT
            }
        )
    }
}
