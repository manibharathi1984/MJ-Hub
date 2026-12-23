package com.example.ui.theme

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.composed
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlinx.coroutines.delay

// ---------------------------------------------------------------------------------------------
// Palette: warm ink canvas, three signature colours for Audio / Video / FM.
// ---------------------------------------------------------------------------------------------
val InkBase = Color(0xFF0D1016)
val InkCard = Color(0xFF171B23)
val InkLine = Color(0xFF272D3A)
val WarmWhite = Color(0xFFF2EFE9)
val DimText = Color(0xFF8E96A8)

val EmberAccent = Color(0xFFFF6B4A)   // Audio, default accent
val IrisAccent = Color(0xFF8F84FF)    // Video
val MintAccent = Color(0xFF2EE6A6)    // FM
val SandAccent = Color(0xFFF5C86B)
val RoseAccent = Color(0xFFFF7BA9)
val SkyAccent = Color(0xFF5CC8FF)

// ---------------------------------------------------------------------------------------------
// Signature shape: every corner round except one sharp-ish corner.
// ---------------------------------------------------------------------------------------------
fun mjShape(radius: Dp = 20.dp, notch: Dp = 6.dp) = RoundedCornerShape(
    topStart = radius,
    topEnd = radius,
    bottomEnd = radius,
    bottomStart = notch
)

val MjShape = mjShape()

// ---------------------------------------------------------------------------------------------
// Motion
// ---------------------------------------------------------------------------------------------

/** Click with a springy press-down squash. Used on every tappable element in the app. */
fun Modifier.mjClickable(
    enabled: Boolean = true,
    pressedScale: Float = 0.93f,
    onClick: () -> Unit
): Modifier = composed {
    val source = remember { MutableInteractionSource() }
    val pressed by source.collectIsPressedAsState()
    val scale by animateFloatAsState(
        targetValue = if (pressed) pressedScale else 1f,
        animationSpec = spring(dampingRatio = 0.5f, stiffness = 500f),
        label = "mjPress"
    )
    this
        .graphicsLayer {
            scaleX = scale
            scaleY = scale
        }
        .clickable(
            interactionSource = source,
            indication = null,
            enabled = enabled,
            onClick = onClick
        )
}

/** Fade + rise entrance, staggered by [index]. With enabled = false the item just appears. */
fun Modifier.mjEnter(index: Int, enabled: Boolean = true): Modifier = composed {
    var shown by remember { mutableStateOf(!enabled) }
    LaunchedEffect(Unit) {
        if (!shown) {
            delay(45L * index.coerceIn(0, 10))
            shown = true
        }
    }
    val p by animateFloatAsState(
        targetValue = if (shown) 1f else 0f,
        animationSpec = tween(460, easing = FastOutSlowInEasing),
        label = "mjEnter"
    )
    this.graphicsLayer {
        alpha = p
        translationY = (1f - p) * 36.dp.toPx()
    }
}

/** Three bouncing bars: the "now playing" mark. Still and short when not playing. */
@Composable
fun MjEqBars(playing: Boolean, color: Color, modifier: Modifier = Modifier) {
    val t = rememberInfiniteTransition(label = "eq")
    val a by t.animateFloat(
        0.3f, 1f,
        infiniteRepeatable(tween(420, easing = FastOutSlowInEasing), RepeatMode.Reverse),
        label = "eqA"
    )
    val b by t.animateFloat(
        1f, 0.25f,
        infiniteRepeatable(tween(560, easing = FastOutSlowInEasing), RepeatMode.Reverse),
        label = "eqB"
    )
    val c by t.animateFloat(
        0.4f, 0.95f,
        infiniteRepeatable(tween(350, easing = FastOutSlowInEasing), RepeatMode.Reverse),
        label = "eqC"
    )
    Canvas(modifier.size(18.dp)) {
        val bw = size.width / 5f
        listOf(a, b, c).forEachIndexed { i, h ->
            val hh = size.height * (if (playing) h else 0.25f)
            drawRoundRect(
                color = color,
                topLeft = Offset(i * 2 * bw, size.height - hh),
                size = Size(bw, hh),
                cornerRadius = CornerRadius(bw / 2f)
            )
        }
    }
}

// ---------------------------------------------------------------------------------------------
// Controls
// ---------------------------------------------------------------------------------------------

/** Switch with a sliding squircle knob. */
@Composable
fun MjSwitch(
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit,
    accent: Color,
    enabled: Boolean = true
) {
    val knobX by animateDpAsState(
        targetValue = if (checked) 24.dp else 4.dp,
        animationSpec = spring(dampingRatio = 0.55f, stiffness = 600f),
        label = "knobX"
    )
    val track by animateColorAsState(
        targetValue = if (checked) accent else Color(0xFF2A3040),
        animationSpec = tween(220),
        label = "track"
    )
    val knob by animateColorAsState(
        targetValue = if (checked) buttonContentColorFor(accent) else DimText,
        animationSpec = tween(220),
        label = "knob"
    )
    Box(
        Modifier
            .alpha(if (enabled) 1f else 0.4f)
            .mjClickable(enabled = enabled, pressedScale = 0.9f) { onCheckedChange(!checked) }
            .clip(RoundedCornerShape(topStart = 15.dp, topEnd = 15.dp, bottomEnd = 15.dp, bottomStart = 5.dp))
            .background(track)
            .size(width = 54.dp, height = 30.dp)
    ) {
        Box(
            Modifier
                .offset(x = knobX, y = 4.dp)
                .size(22.dp)
                .clip(RoundedCornerShape(topStart = 11.dp, topEnd = 11.dp, bottomEnd = 11.dp, bottomStart = 4.dp))
                .background(knob)
        )
    }
}

/** Selectable pill with animated fill. */
@Composable
fun MjChip(
    text: String,
    selected: Boolean,
    accent: Color,
    modifier: Modifier = Modifier,
    onClick: () -> Unit
) {
    val shape = mjShape(14.dp, 4.dp)
    val bg by animateColorAsState(if (selected) accent else InkCard, tween(220), label = "chipBg")
    val fg by animateColorAsState(
        if (selected) buttonContentColorFor(accent) else WarmWhite,
        tween(220),
        label = "chipFg"
    )
    val line by animateColorAsState(if (selected) accent else InkLine, tween(220), label = "chipLine")
    Box(
        modifier
            .mjClickable(onClick = onClick)
            .clip(shape)
            .background(bg)
            .border(1.dp, line, shape)
            .padding(horizontal = 14.dp, vertical = 10.dp),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text,
            color = fg,
            fontSize = 12.sp,
            fontWeight = FontWeight.SemiBold,
            maxLines = 1
        )
    }
}

@Composable
fun MjSlider(
    value: Float,
    onValueChange: (Float) -> Unit,
    onValueChangeFinished: () -> Unit,
    valueRange: ClosedFloatingPointRange<Float>,
    accent: Color,
    modifier: Modifier = Modifier
) {
    Slider(
        value = value,
        onValueChange = onValueChange,
        onValueChangeFinished = onValueChangeFinished,
        valueRange = valueRange,
        modifier = modifier,
        colors = SliderDefaults.colors(
            thumbColor = accent,
            activeTrackColor = accent,
            inactiveTrackColor = InkLine
        )
    )
}
