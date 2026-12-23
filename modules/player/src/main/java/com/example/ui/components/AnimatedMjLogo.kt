package com.example.ui.components

import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Image
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.dp
import com.example.R

/** Small, continuously animated MJ Player mark shared by every app destination. */
@Composable
fun AnimatedMjLogo(modifier: Modifier = Modifier) {
    val transition = rememberInfiniteTransition(label = "mj_logo_motion")
    val rotation by transition.animateFloat(
        initialValue = -8f,
        targetValue = 8f,
        animationSpec = infiniteRepeatable(
            animation = tween(2_400, easing = LinearEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "mj_logo_rotation"
    )
    val alpha by transition.animateFloat(
        initialValue = 0.72f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(1_500),
            repeatMode = RepeatMode.Reverse
        ),
        label = "mj_logo_alpha"
    )
    Image(
        painter = painterResource(R.drawable.mj_player_logo_thumb),
        contentDescription = "MJ Player",
        modifier = modifier.graphicsLayer {
            rotationZ = rotation
            this.alpha = alpha
        }
    )
}
