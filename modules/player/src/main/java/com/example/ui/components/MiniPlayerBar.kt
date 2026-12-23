package com.example.ui.components

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.Crossfade
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.gestures.detectHorizontalDragGestures
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.example.data.artModel
import com.example.data.model.Track
import com.example.ui.theme.DimText
import com.example.ui.theme.InkBase
import com.example.ui.theme.InkCard
import com.example.ui.theme.LocalAccentColor
import com.example.ui.theme.MjEqBars
import com.example.ui.theme.MjIcons
import com.example.ui.theme.WarmWhite
import com.example.ui.theme.buttonContentColorFor
import com.example.ui.theme.mjClickable
import com.example.ui.theme.mjShape
import com.example.viewmodel.MainViewModel
import com.example.viewmodel.Screen
import kotlin.math.roundToInt

/**
 * Floating now-playing capsule shared by audio and video screens.
 * Swipe it sideways to skip, tap it to open the player. The play button wears a progress ring.
 */
@Composable
fun MiniPlayerBar(viewModel: MainViewModel, track: Track, modifier: Modifier = Modifier) {
    val isPlaying by viewModel.isPlaying.collectAsState()
    val position by viewModel.currentPositionMs.collectAsState()
    val duration by viewModel.durationMs.collectAsState()
    val accent = LocalAccentColor.current
    val progress = if (duration > 0L) (position.toFloat() / duration).coerceIn(0f, 1f) else 0f
    val shape = mjShape(26.dp, 8.dp)

    // Horizontal swipe: right = previous, left = next. The capsule follows the finger and springs back.
    var dragX by remember { mutableStateOf(0f) }
    val offsetX by animateFloatAsState(
        targetValue = dragX,
        animationSpec = spring(dampingRatio = 0.7f, stiffness = 500f),
        label = "miniDrag"
    )

    Box(modifier.fillMaxWidth().padding(horizontal = 14.dp, vertical = 8.dp)) {
        Row(
            Modifier
                .fillMaxWidth()
                .offset { IntOffset(offsetX.roundToInt(), 0) }
                .pointerInput(track.id) {
                    detectHorizontalDragGestures(
                        onDragEnd = {
                            if (dragX > 140f) viewModel.skipToPrevious()
                            else if (dragX < -140f) viewModel.skipToNext()
                            dragX = 0f
                        },
                        onDragCancel = { dragX = 0f }
                    ) { change, amount ->
                        change.consume()
                        dragX = (dragX + amount).coerceIn(-220f, 220f)
                    }
                }
                .mjClickable(pressedScale = 0.97f) { viewModel.navigateTo(Screen.PLAYER) }
                .clip(shape)
                .background(InkCard.copy(alpha = 0.97f))
                .border(1.dp, accent.copy(alpha = 0.4f), shape)
                .padding(start = 8.dp, end = 10.dp, top = 8.dp, bottom = 8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            // Artwork with the live bars in its corner
            Box(
                Modifier.size(52.dp).clip(mjShape(17.dp, 5.dp)).background(accent.copy(alpha = 0.16f)),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    if (track.isVideo) MjIcons.Video else MjIcons.Audio,
                    contentDescription = null, tint = accent, modifier = Modifier.size(24.dp)
                )
                AsyncImage(
                    model = track.artModel, contentDescription = null,
                    contentScale = ContentScale.Crop, modifier = Modifier.fillMaxSize()
                )
                if (isPlaying) {
                    Box(
                        Modifier
                            .align(Alignment.BottomStart)
                            .padding(4.dp)
                            .clip(mjShape(6.dp, 2.dp))
                            .background(InkBase.copy(alpha = 0.72f))
                            .padding(3.dp)
                    ) { MjEqBars(playing = true, color = accent, modifier = Modifier.size(12.dp)) }
                }
            }

            // Title changes with a vertical slide
            AnimatedContent(
                targetState = track.id,
                transitionSpec = {
                    (slideInVertically(tween(280)) { it / 2 } + fadeIn(tween(240))) togetherWith
                        (slideOutVertically(tween(200)) { -it / 2 } + fadeOut(tween(140)))
                },
                modifier = Modifier.weight(1f).padding(horizontal = 12.dp),
                label = "miniTitle"
            ) { _ ->
                Column {
                    Text(
                        track.title, color = WarmWhite, fontSize = 14.sp, fontWeight = FontWeight.Bold,
                        maxLines = 1, overflow = TextOverflow.Ellipsis
                    )
                    Text(
                        (if (track.isVideo) "VIDEO · " else "") + track.artist,
                        color = DimText, fontSize = 12.sp, maxLines = 1, overflow = TextOverflow.Ellipsis
                    )
                }
            }

            MiniButton(MjIcons.Prev, "Previous", WarmWhite) { viewModel.skipToPrevious() }
            PlayRing(isPlaying, progress, accent) { viewModel.togglePlayPause() }
            MiniButton(MjIcons.Next, "Next", WarmWhite) { viewModel.skipToNext() }
        }
    }
}

@Composable
private fun MiniButton(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    description: String,
    tint: Color,
    onClick: () -> Unit
) {
    Box(
        Modifier.mjClickable(pressedScale = 0.8f, onClick = onClick).size(36.dp),
        contentAlignment = Alignment.Center
    ) {
        Icon(icon, contentDescription = description, tint = tint, modifier = Modifier.size(20.dp))
    }
}

/** Play/pause orb with a thin progress ring drawn around it. */
@Composable
private fun PlayRing(playing: Boolean, progress: Float, accent: Color, onClick: () -> Unit) {
    val sweep by animateFloatAsState(progress, tween(250, easing = LinearEasing), label = "ring")
    Box(
        Modifier.mjClickable(pressedScale = 0.85f, onClick = onClick).size(50.dp),
        contentAlignment = Alignment.Center
    ) {
        Canvas(Modifier.fillMaxSize()) {
            val w = 3.dp.toPx()
            val inset = w / 2f
            val arcSize = Size(size.width - w, size.height - w)
            drawArc(
                color = accent.copy(alpha = 0.22f), startAngle = 0f, sweepAngle = 360f, useCenter = false,
                topLeft = Offset(inset, inset), size = arcSize, style = Stroke(w)
            )
            drawArc(
                color = accent, startAngle = -90f, sweepAngle = 360f * sweep, useCenter = false,
                topLeft = Offset(inset, inset), size = arcSize, style = Stroke(w, cap = StrokeCap.Round)
            )
        }
        Box(
            Modifier.size(38.dp).clip(CircleShape).background(accent),
            contentAlignment = Alignment.Center
        ) {
            Crossfade(targetState = playing, animationSpec = tween(180), label = "ringIcon") { isPlaying ->
                Icon(
                    if (isPlaying) MjIcons.Pause else MjIcons.Play,
                    contentDescription = if (isPlaying) "Pause" else "Play",
                    tint = buttonContentColorFor(accent),
                    modifier = Modifier.size(21.dp)
                )
            }
        }
    }
}
