package com.example.ui.components

import android.os.Build
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.BlurredEdgeTreatment
import androidx.compose.ui.draw.blur
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.example.data.settings.BackdropSettings
import com.example.data.settings.BackdropStore
import com.example.ui.theme.DimText
import com.example.ui.theme.InkBase
import com.example.ui.theme.InkCard
import com.example.ui.theme.InkLine
import com.example.ui.theme.MjChip
import com.example.ui.theme.MjIcons
import com.example.ui.theme.MjSlider
import com.example.ui.theme.MjSwitch
import com.example.ui.theme.WarmWhite
import com.example.ui.theme.buttonContentColorFor
import com.example.ui.theme.mjClickable
import com.example.ui.theme.mjShape
import com.example.viewmodel.Screen
import kotlinx.coroutines.launch
import java.io.File

/** Whether the background image should be visible on [screen], following the "Show on" settings. */
fun backdropAllowed(screen: Screen, s: BackdropSettings): Boolean = when (screen) {
    Screen.HOME -> s.showHome
    Screen.PLAYER, Screen.QUEUE -> false
    Screen.AUDIO, Screen.LIBRARY, Screen.VIDEO, Screen.VIDEOS, Screen.RADIO,
    Screen.PLAYLISTS, Screen.PLAYLIST_DETAIL, Screen.FAVORITES, Screen.HISTORY,
    Screen.ALBUMS, Screen.ARTISTS, Screen.SEARCH -> s.showLists
    else -> s.showMore
}

/** The user's background photo: blurred, dimmed and slowly breathing. Fades in and out. */
@Composable
fun AppBackdrop(settings: BackdropSettings, visible: Boolean, modifier: Modifier = Modifier) {
    val path = settings.imagePath
    AnimatedVisibility(
        visible = visible && path != null,
        enter = fadeIn(tween(500)),
        exit = fadeOut(tween(400)),
        modifier = modifier.fillMaxSize()
    ) {
        Box(Modifier.fillMaxSize().clipToBounds()) {
            val zoom by rememberInfiniteTransition(label = "backdropZoom").animateFloat(
                initialValue = 1.04f,
                targetValue = 1.14f,
                animationSpec = infiniteRepeatable(tween(26000, easing = LinearEasing), RepeatMode.Reverse),
                label = "backdropZoomValue"
            )
            val scale = if (settings.animate) zoom else 1.06f
            AsyncImage(
                model = path?.let { File(it) },
                contentDescription = null,
                contentScale = when (settings.fit) {
                    1 -> ContentScale.Fit
                    2 -> ContentScale.None
                    else -> ContentScale.Crop
                },
                modifier = Modifier
                    .fillMaxSize()
                    .graphicsLayer {
                        scaleX = scale
                        scaleY = scale
                    }
                    .blur(settings.blur.dp, BlurredEdgeTreatment.Unbounded)
            )
            Box(Modifier.fillMaxSize().background(InkBase.copy(alpha = settings.dim / 100f)))
        }
    }
}

/** The "Background image" block of Settings > Look. */
@Composable
fun BackdropSettingsSection(accent: Color) {
    val context = LocalContext.current
    val store = remember { BackdropStore.get(context) }
    val s by store.flow.collectAsState(initial = BackdropSettings())
    val scope = rememberCoroutineScope()
    var failed by remember { mutableStateOf(false) }
    val picker = rememberLauncherForActivityResult(ActivityResultContracts.GetContent()) { uri ->
        if (uri != null) scope.launch { failed = !store.setImage(uri) }
    }

    // Sliders move smoothly on local state and save once the finger lifts.
    var blur by remember(s.blur) { mutableStateOf(s.blur.toFloat()) }
    var dim by remember(s.dim) { mutableStateOf(s.dim.toFloat()) }
    var card by remember(s.cardAlpha) { mutableStateOf(s.cardAlpha.toFloat()) }
    val path = s.imagePath
    val previewShape = mjShape(22.dp, 6.dp)

    Column(Modifier.fillMaxWidth()) {
        // Live preview
        Box(
            Modifier
                .fillMaxWidth()
                .height(160.dp)
                .clip(previewShape)
                .background(InkCard)
                .border(1.dp, InkLine, previewShape),
            contentAlignment = Alignment.Center
        ) {
            if (path != null) {
                AsyncImage(
                    model = File(path),
                    contentDescription = "Background preview",
                    contentScale = when (s.fit) {
                        1 -> ContentScale.Fit
                        2 -> ContentScale.None
                        else -> ContentScale.Crop
                    },
                    modifier = Modifier
                        .fillMaxSize()
                        .blur((blur / 3f).dp, BlurredEdgeTreatment.Rectangle)
                )
                Box(Modifier.fillMaxSize().background(InkBase.copy(alpha = dim / 100f)))
                Box(
                    Modifier
                        .align(Alignment.BottomStart)
                        .padding(10.dp)
                        .clip(mjShape(10.dp, 3.dp))
                        .background(InkBase.copy(alpha = 0.78f))
                        .padding(horizontal = 10.dp, vertical = 5.dp)
                ) {
                    Text("Live preview", color = WarmWhite, fontSize = 11.sp, fontWeight = FontWeight.Medium)
                }
            } else {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Icon(MjIcons.Photo, contentDescription = null, tint = accent, modifier = Modifier.size(34.dp))
                    Spacer(Modifier.height(8.dp))
                    Text("Default background", color = WarmWhite, fontSize = 14.sp, fontWeight = FontWeight.SemiBold)
                    Text("Pick a photo to make the player yours", color = DimText, fontSize = 12.sp)
                }
            }
        }

        Spacer(Modifier.height(12.dp))
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            BackdropButton(
                text = if (path == null) "Choose image" else "Change image",
                icon = MjIcons.Photo,
                filled = true,
                accent = accent,
                modifier = Modifier.weight(1f)
            ) { picker.launch("image/*") }
            AnimatedVisibility(
                visible = path != null,
                enter = fadeIn(tween(250)),
                exit = fadeOut(tween(200))
            ) {
                BackdropButton(
                    text = "Use default",
                    icon = MjIcons.Close,
                    filled = false,
                    accent = accent,
                    modifier = Modifier
                ) { scope.launch { store.clearImage() } }
            }
        }
        if (failed) {
            Text(
                "That image could not be read. Try another one.",
                color = MaterialThemeErrorColor(),
                fontSize = 12.sp,
                modifier = Modifier.padding(top = 8.dp)
            )
        }

        AnimatedVisibility(
            visible = path != null,
            enter = fadeIn(tween(300)) + expandVertically(tween(350)),
            exit = fadeOut(tween(200)) + shrinkVertically(tween(250))
        ) {
            Column(Modifier.fillMaxWidth()) {
                Spacer(Modifier.height(18.dp))
                SettingLabel("LOOK OF THE IMAGE")
                BackdropSlider(
                    "Blur",
                    if (blur.toInt() == 0) "Off" else "${blur.toInt()}",
                    blur, 0f..40f, accent,
                    onChange = { blur = it },
                    onFinished = { scope.launch { store.setBlur(blur.toInt()) } }
                )
                if (Build.VERSION.SDK_INT < Build.VERSION_CODES.S) {
                    Text(
                        "Blur needs Android 12 or newer. Dim still works on this phone.",
                        color = DimText, fontSize = 11.sp, modifier = Modifier.padding(bottom = 6.dp)
                    )
                }
                BackdropSlider(
                    "Dim",
                    "${dim.toInt()}%",
                    dim, 0f..90f, accent,
                    onChange = { dim = it },
                    onFinished = { scope.launch { store.setDim(dim.toInt()) } }
                )
                BackdropSlider(
                    "Card transparency",
                    "${card.toInt()}% solid",
                    card, 30f..100f, accent,
                    onChange = { card = it },
                    onFinished = { scope.launch { store.setCardAlpha(card.toInt()) } }
                )

                Spacer(Modifier.height(10.dp))
                SettingLabel("FIT")
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    listOf("Fill", "Fit", "Centre").forEachIndexed { i, label ->
                        MjChip(label, s.fit == i, accent, Modifier.weight(1f)) { scope.launch { store.setFit(i) } }
                    }
                }

                Spacer(Modifier.height(16.dp))
                SettingLabel("SHOW ON")
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    MjChip("Home", s.showHome, accent, Modifier.weight(1f)) { scope.launch { store.setShowHome(!s.showHome) } }
                    MjChip("Lists & FM", s.showLists, accent, Modifier.weight(1.3f)) { scope.launch { store.setShowLists(!s.showLists) } }
                    MjChip("Settings", s.showMore, accent, Modifier.weight(1.1f)) { scope.launch { store.setShowMore(!s.showMore) } }
                }
                Text(
                    "The now-playing screen keeps its album art.",
                    color = DimText, fontSize = 11.sp, modifier = Modifier.padding(top = 6.dp)
                )

                Spacer(Modifier.height(16.dp))
                Row(
                    Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(Modifier.weight(1f).padding(end = 12.dp)) {
                        Text("Slow zoom animation", color = WarmWhite, fontSize = 14.sp, fontWeight = FontWeight.SemiBold)
                        Text("The photo gently breathes", color = DimText, fontSize = 12.sp)
                    }
                    MjSwitch(s.animate, { v -> scope.launch { store.setAnimate(v) } }, accent)
                }
            }
        }
    }
}

@Composable
private fun MaterialThemeErrorColor(): Color = androidx.compose.material3.MaterialTheme.colorScheme.error

@Composable
private fun SettingLabel(text: String) {
    Text(
        text,
        color = DimText,
        fontSize = 11.sp,
        letterSpacing = 1.4.sp,
        fontWeight = FontWeight.SemiBold,
        modifier = Modifier.padding(bottom = 4.dp)
    )
}

@Composable
private fun BackdropSlider(
    label: String,
    valueText: String,
    value: Float,
    range: ClosedFloatingPointRange<Float>,
    accent: Color,
    onChange: (Float) -> Unit,
    onFinished: () -> Unit
) {
    Column(Modifier.fillMaxWidth()) {
        Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
            Text(label, color = WarmWhite, fontSize = 14.sp, fontWeight = FontWeight.SemiBold, modifier = Modifier.weight(1f))
            Text(valueText, color = accent, fontSize = 12.sp, fontWeight = FontWeight.Bold)
        }
        MjSlider(value, onChange, onFinished, range, accent)
    }
}

@Composable
private fun BackdropButton(
    text: String,
    icon: ImageVector,
    filled: Boolean,
    accent: Color,
    modifier: Modifier,
    onClick: () -> Unit
) {
    val shape = mjShape(16.dp, 5.dp)
    val bg = if (filled) accent else InkCard
    val fg = if (filled) buttonContentColorFor(accent) else WarmWhite
    Row(
        modifier
            .mjClickable(onClick = onClick)
            .clip(shape)
            .background(bg)
            .border(1.dp, if (filled) accent else InkLine, shape)
            .padding(horizontal = 16.dp, vertical = 13.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.Center
    ) {
        Icon(icon, contentDescription = null, tint = fg, modifier = Modifier.size(18.dp))
        Text(text, color = fg, fontSize = 13.sp, fontWeight = FontWeight.Bold, maxLines = 1, modifier = Modifier.padding(start = 8.dp))
    }
}
