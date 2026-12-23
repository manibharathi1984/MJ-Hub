package com.example.ui.theme

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color

data class GlassPaletteColor(val name: String, val color: Color)

/** Twenty selectable colourways for the optional glass background. */
val GlassBackgroundPalette = listOf(
    GlassPaletteColor("Amethyst", Color(0xFF8B5CF6)),
    GlassPaletteColor("Violet", Color(0xFF6D4AFF)),
    GlassPaletteColor("Royal Blue", Color(0xFF4169E1)),
    GlassPaletteColor("Ocean", Color(0xFF1677C8)),
    GlassPaletteColor("Ice Blue", Color(0xFF56B4E9)),
    GlassPaletteColor("Cyan", Color(0xFF00B8D9)),
    GlassPaletteColor("Teal", Color(0xFF0F9D8A)),
    GlassPaletteColor("Emerald", Color(0xFF16A36A)),
    GlassPaletteColor("Mint", Color(0xFF55B89A)),
    GlassPaletteColor("Lime", Color(0xFF84B547)),
    GlassPaletteColor("Olive", Color(0xFF8B8D35)),
    GlassPaletteColor("Gold", Color(0xFFD6A52A)),
    GlassPaletteColor("Amber", Color(0xFFE58A24)),
    GlassPaletteColor("Sunset", Color(0xFFE36B45)),
    GlassPaletteColor("Coral", Color(0xFFE76F75)),
    GlassPaletteColor("Rose", Color(0xFFD95786)),
    GlassPaletteColor("Pink", Color(0xFFE65AA8)),
    GlassPaletteColor("Magenta", Color(0xFFC044B5)),
    GlassPaletteColor("Crimson", Color(0xFFC43D55)),
    GlassPaletteColor("Silver", Color(0xFF9AA7B5))
)

/** Full-screen frosted-glass backdrop used by the optional Glass Background theme. */
@Composable
fun GlassBackground(
    color: Color,
    enabled: Boolean,
    content: @Composable () -> Unit
) {
    Box(modifier = Modifier.fillMaxSize()) {
        if (enabled) {
            AnimatedGlassGlow(color)
        }
        content()
    }
}

@Composable
private fun AnimatedGlassGlow(color: Color) {
    val transition = rememberInfiniteTransition(label = "glass-background-motion")
    val phase by transition.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 12_000, easing = LinearEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "glass-gradient-position"
    )

    Canvas(modifier = Modifier.fillMaxSize()) {
        drawRect(GlassBase)
        val radius = maxOf(size.minDimension * 0.95f, size.maxDimension * 0.5f)
        val glows = listOf(
            Triple(
                Offset(size.width * (0.06f + 0.30f * phase), size.height * (0.06f + 0.20f * phase)),
                radius,
                color
            ),
            Triple(
                Offset(size.width * (0.94f - 0.30f * phase), size.height * (0.58f - 0.22f * phase)),
                radius * 0.95f,
                color
            ),
            Triple(
                Offset(size.width * (0.08f + 0.28f * phase), size.height * (0.94f - 0.16f * phase)),
                radius,
                color
            )
        )
        glows.forEach { (center, r, glowColor) ->
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(
                        glowColor.copy(alpha = 0.58f),
                        glowColor.copy(alpha = 0.27f),
                        glowColor.copy(alpha = 0f)
                    ),
                    center = center,
                    radius = r
                ),
                radius = r,
                center = center
            )
        }
        // A very soft moving highlight adds depth without changing the selected theme colour.
        val highlightCenter = Offset(
            size.width * (0.08f + 0.84f * phase),
            size.height * (0.10f + 0.48f * (1f - phase))
        )
        drawCircle(
            brush = Brush.radialGradient(
                colors = listOf(Color.White.copy(alpha = 0.085f), Color.Transparent),
                center = highlightCenter,
                radius = radius * 0.42f
            ),
            radius = radius * 0.42f,
            center = highlightCenter
        )
    }
}
