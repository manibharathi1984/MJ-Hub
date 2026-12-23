package com.example.ui.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.LocalContentColor
import androidx.compose.material3.LocalTextStyle
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp

val LocalAccentColor = staticCompositionLocalOf { EmberAccent }

/** Every Material card, dialog, sheet and menu in the app inherits the signature corner. */
private val MjShapes = Shapes(
    extraSmall = RoundedCornerShape(topStart = 8.dp, topEnd = 8.dp, bottomEnd = 8.dp, bottomStart = 3.dp),
    small = RoundedCornerShape(topStart = 12.dp, topEnd = 12.dp, bottomEnd = 12.dp, bottomStart = 4.dp),
    medium = RoundedCornerShape(topStart = 16.dp, topEnd = 16.dp, bottomEnd = 16.dp, bottomStart = 5.dp),
    large = RoundedCornerShape(topStart = 22.dp, topEnd = 22.dp, bottomEnd = 22.dp, bottomStart = 6.dp),
    extraLarge = RoundedCornerShape(topStart = 28.dp, topEnd = 28.dp, bottomEnd = 28.dp, bottomStart = 8.dp)
)

@Composable
fun MJPlayerTheme(
    accentColor: Color = EmberAccent,
    glassBackground: Boolean = false,
    // 1f = solid cards. Lower while a background image is showing so the photo shows through.
    cardAlpha: Float = 1f,
    content: @Composable () -> Unit
) {
    // The canvas itself (ink colour, background image or glass) is painted once at the app root,
    // so the colour scheme's background is always transparent.
    val colors = darkColorScheme(
        primary = accentColor,
        onPrimary = buttonContentColorFor(accentColor),
        primaryContainer = InkCard,
        onPrimaryContainer = WarmWhite,
        secondary = accentColor.copy(alpha = 0.85f),
        onSecondary = buttonContentColorFor(accentColor),
        secondaryContainer = Color(0xFF1D222D),
        onSecondaryContainer = WarmWhite,
        tertiary = MintAccent,
        onTertiary = Color(0xFF04140F),
        background = Color.Transparent,
        onBackground = WarmWhite,
        surface = if (glassBackground) accentColor.copy(alpha = 0.08f) else Color(0xFF141821),
        onSurface = WarmWhite,
        surfaceVariant = if (glassBackground) TerminalRaisedPanel else InkCard.copy(alpha = cardAlpha),
        onSurfaceVariant = Color(0xFFC9CCD6),
        surfaceContainer = if (glassBackground) accentColor.copy(alpha = 0.16f) else InkCard.copy(alpha = cardAlpha),
        surfaceContainerHigh = if (glassBackground) accentColor.copy(alpha = 0.22f) else Color(0xFF1D222D).copy(alpha = cardAlpha),
        surfaceContainerHighest = if (glassBackground) accentColor.copy(alpha = 0.28f) else Color(0xFF262C38).copy(alpha = cardAlpha),
        outline = Color(0xFF3A4252),
        outlineVariant = InkLine,
        error = Color(0xFFFF6B6B),
        onError = Color(0xFF2A0707)
    )

    CompositionLocalProvider(LocalAccentColor provides accentColor) {
        MaterialTheme(
            colorScheme = colors,
            typography = Typography,
            shapes = MjShapes
        ) {
            CompositionLocalProvider(
                LocalTextStyle provides Typography.bodyLarge.copy(color = Color.Unspecified),
                LocalContentColor provides WarmWhite,
                content = content
            )
        }
    }
}
