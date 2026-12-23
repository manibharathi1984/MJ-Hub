package com.example.ui.components

import android.app.Presentation
import android.content.Context
import android.graphics.Color as AndroidColor
import android.graphics.drawable.ColorDrawable
import android.hardware.display.DisplayManager
import android.os.Bundle
import android.view.Display
import android.view.ViewGroup
import android.view.WindowManager
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.rememberUpdatedState
import androidx.media3.common.Player
import androidx.media3.common.util.UnstableApi
import androidx.media3.ui.AspectRatioFrameLayout
import androidx.media3.ui.PlayerView

/**
 * The screen of a wireless (Miracast) display or any other external display, or null when none
 * is connected. A display that Android marks for presentations is preferred.
 */
internal fun findTvDisplay(context: Context): Display? {
    val manager = context.getSystemService(Context.DISPLAY_SERVICE) as? DisplayManager ?: return null
    return manager.getDisplays(DisplayManager.DISPLAY_CATEGORY_PRESENTATION).firstOrNull()
        ?: manager.displays.firstOrNull { it.displayId != Display.DEFAULT_DISPLAY }
}

/**
 * Full-screen video on the TV only. While it is shown, Android sends this window to the TV
 * instead of mirroring the phone screen, so the phone itself can stay black.
 */
@OptIn(UnstableApi::class)
internal class TvPresentation(
    activityContext: Context,
    display: Display,
    private val mediaPlayer: Player
) : Presentation(activityContext, display) {

    private var tvView: PlayerView? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        window?.setBackgroundDrawable(ColorDrawable(AndroidColor.BLACK))
        // A plain SurfaceView-based PlayerView: it does not need a hardware-accelerated window.
        val view = PlayerView(context).apply {
            useController = false
            setResizeMode(AspectRatioFrameLayout.RESIZE_MODE_FIT)
            setShutterBackgroundColor(AndroidColor.BLACK)
            player = mediaPlayer
        }
        tvView = view
        setContentView(
            view,
            ViewGroup.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT)
        )
    }

    override fun onStop() {
        tvView?.player = null
        super.onStop()
    }
}

/**
 * Shows the TV-only presentation while [active] is true and removes it when it turns false or
 * the screen leaves composition. [onEnded] is called when it cannot be shown, or when the TV
 * disconnects, so the caller can switch back to showing the video on the phone.
 */
@Composable
internal fun TvOnlyPresentationEffect(
    active: Boolean,
    activityContext: Context,
    player: Player?,
    onEnded: () -> Unit
) {
    val endedNow = rememberUpdatedState(onEnded)
    DisposableEffect(active, player) {
        var presentation: TvPresentation? = null
        if (active && player != null) {
            val display = findTvDisplay(activityContext)
            if (display != null) {
                presentation = try {
                    TvPresentation(activityContext, display, player).also {
                        it.setOnDismissListener { endedNow.value() }
                        it.show()
                    }
                } catch (e: WindowManager.InvalidDisplayException) {
                    null
                }
            }
            if (presentation == null) endedNow.value()
        }
        onDispose {
            presentation?.setOnDismissListener(null)
            presentation?.dismiss()
        }
    }
}
