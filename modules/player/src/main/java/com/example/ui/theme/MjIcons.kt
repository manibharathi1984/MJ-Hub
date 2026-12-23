package com.example.ui.theme

import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.graphics.vector.addPathNodes
import androidx.compose.ui.unit.dp

/** Builds a 24x24 icon from SVG path strings. Strokes and fills are black; Icon() tints them. */
private fun mj(
    name: String,
    strokes: List<String> = emptyList(),
    fills: List<String> = emptyList(),
    width: Float = 1.9f
): ImageVector {
    val b = ImageVector.Builder(
        name = name,
        defaultWidth = 24.dp,
        defaultHeight = 24.dp,
        viewportWidth = 24f,
        viewportHeight = 24f
    )
    strokes.forEach { d ->
        b.addPath(
            pathData = addPathNodes(d),
            stroke = SolidColor(Color.Black),
            strokeLineWidth = width,
            strokeLineCap = StrokeCap.Round,
            strokeLineJoin = StrokeJoin.Round
        )
    }
    fills.forEach { d ->
        b.addPath(pathData = addPathNodes(d), fill = SolidColor(Color.Black))
    }
    return b.build()
}

/** MJ Player's own icon family: rounded strokes, each with one signature detail. */
object MjIcons {
    val Home: ImageVector by lazy {
        mj(
            "MjHome",
            strokes = listOf("M4 11.2L12 4.5l8 6.7V19a1 1 0 0 1-1 1h-4v-5.5H9V20H5a1 1 0 0 1-1-1z"),
            fills = listOf("M16 5.2a1.1 1.1 0 1 0 2.2 0 1.1 1.1 0 1 0-2.2 0z")
        )
    }
    val Audio: ImageVector by lazy {
        mj(
            "MjAudio",
            strokes = listOf("M4.5 14v-4M9.2 19V5M14 16V8M18.8 13.5v-3"),
            fills = listOf("M19.5 4.6a1.2 1.2 0 1 0 2.4 0 1.2 1.2 0 1 0-2.4 0z")
        )
    }
    val Video: ImageVector by lazy {
        mj(
            "MjVideo",
            strokes = listOf("M8 5h8a5 5 0 0 1 5 5v4a5 5 0 0 1-5 5H8a5 5 0 0 1-5-5v-4a5 5 0 0 1 5-5z"),
            fills = listOf("M10.2 9.4v5.2l4.4-2.6z")
        )
    }
    val Radio: ImageVector by lazy {
        mj(
            "MjRadio",
            strokes = listOf(
                "M7.5 8.5a6.4 6.4 0 0 0 0 9M16.5 8.5a6.4 6.4 0 0 1 0 9",
                "M4.6 5.6a10.5 10.5 0 0 0 0 14.8M19.4 5.6a10.5 10.5 0 0 1 0 14.8"
            ),
            fills = listOf("M10 13a2 2 0 1 0 4 0 2 2 0 1 0-4 0z")
        )
    }
    val Playlist: ImageVector by lazy {
        mj(
            "MjPlaylist",
            strokes = listOf("M4 7h11M4 12h8M4 17h5", "M18 14.5V8.5l3 1"),
            fills = listOf("M15.5 16.5a2.5 2.5 0 1 0 5 0 2.5 2.5 0 1 0-5 0z")
        )
    }
    val Heart: ImageVector by lazy {
        mj(
            "MjHeart",
            strokes = listOf("M12 20s-7.5-4.6-7.5-10.2A4.1 4.1 0 0 1 12 7.6a4.1 4.1 0 0 1 7.5 2.2C19.5 15.4 12 20 12 20z")
        )
    }
    val HeartFilled: ImageVector by lazy {
        mj(
            "MjHeartFilled",
            fills = listOf("M12 20s-7.5-4.6-7.5-10.2A4.1 4.1 0 0 1 12 7.6a4.1 4.1 0 0 1 7.5 2.2C19.5 15.4 12 20 12 20z")
        )
    }
    val History: ImageVector by lazy {
        mj(
            "MjHistory",
            strokes = listOf("M12 4a8 8 0 1 1-7.5 5.2", "M4 4.5v4.8h4.8", "M12 8v4.2l2.8 1.8")
        )
    }
    val Stats: ImageVector by lazy {
        mj(
            "MjStats",
            strokes = listOf("M5 19v-6M12 19V5M19 19v-9"),
            fills = listOf("M3.8 8a1.2 1.2 0 1 0 2.4 0 1.2 1.2 0 1 0-2.4 0z")
        )
    }
    val Search: ImageVector by lazy {
        mj(
            "MjSearch",
            strokes = listOf("M10.5 4a6.5 6.5 0 1 0 0 13 6.5 6.5 0 0 0 0-13z", "M15.3 15.3L20 20")
        )
    }
    val Tune: ImageVector by lazy {
        mj(
            "MjTune",
            strokes = listOf(
                "M4 8h8.5M17.5 8H20M4 16h2.5M11.5 16H20",
                "M15 5.5a2.5 2.5 0 1 0 0 5 2.5 2.5 0 0 0 0-5z",
                "M9 13.5a2.5 2.5 0 1 0 0 5 2.5 2.5 0 0 0 0-5z"
            )
        )
    }
    val Play: ImageVector by lazy {
        mj(
            "MjPlay",
            fills = listOf("M8.2 5.6c0-.8.9-1.3 1.6-.9l9 5.9c.6.4.6 1.3 0 1.8l-9 5.9c-.7.4-1.6-.1-1.6-.9z")
        )
    }
    val Pause: ImageVector by lazy {
        mj(
            "MjPause",
            fills = listOf(
                "M7 5.5h3.2a1 1 0 0 1 1 1v11a1 1 0 0 1-1 1H7a1 1 0 0 1-1-1v-11a1 1 0 0 1 1-1z",
                "M13.8 5.5H17a1 1 0 0 1 1 1v11a1 1 0 0 1-1 1h-3.2a1 1 0 0 1-1-1v-11a1 1 0 0 1 1-1z"
            )
        )
    }
    val Next: ImageVector by lazy {
        mj(
            "MjNext",
            strokes = listOf("M18.5 6v12"),
            fills = listOf("M6 6.6c0-.8.8-1.2 1.5-.8l7 5.4c.5.4.5 1.2 0 1.6l-7 5.4c-.7.5-1.5 0-1.5-.8z"),
            width = 2.2f
        )
    }
    val Prev: ImageVector by lazy {
        mj(
            "MjPrev",
            strokes = listOf("M5.5 6v12"),
            fills = listOf("M18 6.6c0-.8-.8-1.2-1.5-.8l-7 5.4c-.5.4-.5 1.2 0 1.6l7 5.4c.7.5 1.5 0 1.5-.8z"),
            width = 2.2f
        )
    }
    val Shuffle: ImageVector by lazy {
        mj(
            "MjShuffle",
            strokes = listOf(
                "M4 7h3c3 0 4 2 5.5 5S16 17 19 17h1",
                "M4 17h3c1.5 0 2.5-.6 3.3-1.6",
                "M13.7 8.6C14.6 7.6 15.6 7 17 7h3",
                "M18 5l2 2-2 2",
                "M18 15l2 2-2 2"
            )
        )
    }
    val Repeat: ImageVector by lazy {
        mj(
            "MjRepeat",
            strokes = listOf(
                "M5 11V9.5A2.5 2.5 0 0 1 7.5 7H19",
                "M19 13.5V15a2.5 2.5 0 0 1-2.5 2.5H5",
                "M16.5 4.5L19 7l-2.5 2.5",
                "M7.5 14.5L5 17l2.5 2.5"
            )
        )
    }
    val RepeatOne: ImageVector by lazy {
        mj(
            "MjRepeatOne",
            strokes = listOf(
                "M5 11V9.5A2.5 2.5 0 0 1 7.5 7H19",
                "M19 13.5V15a2.5 2.5 0 0 1-2.5 2.5H5",
                "M16.5 4.5L19 7l-2.5 2.5",
                "M7.5 14.5L5 17l2.5 2.5",
                "M11 10.9l1.3-.9v4.2"
            )
        )
    }
    val Lyrics: ImageVector by lazy {
        mj(
            "MjLyrics",
            strokes = listOf(
                "M5 5h14a1 1 0 0 1 1 1v9a1 1 0 0 1-1 1h-6l-4 3.5V16H5a1 1 0 0 1-1-1V6a1 1 0 0 1 1-1z",
                "M8 9h8M8 12h5"
            )
        )
    }
    val Photo: ImageVector by lazy {
        mj(
            "MjPhoto",
            strokes = listOf(
                "M6 4h12a2 2 0 0 1 2 2v12a2 2 0 0 1-2 2H6a2 2 0 0 1-2-2V6a2 2 0 0 1 2-2z",
                "M4 16l4.5-4.5 3.5 3.5 3-3 5 5"
            ),
            fills = listOf("M14.5 8.8a1.3 1.3 0 1 0 2.6 0 1.3 1.3 0 1 0-2.6 0z")
        )
    }
    val Album: ImageVector by lazy {
        mj(
            "MjAlbum",
            strokes = listOf("M12 4a8 8 0 1 0 0 16 8 8 0 0 0 0-16z"),
            fills = listOf("M10 12a2 2 0 1 0 4 0 2 2 0 1 0-4 0z")
        )
    }
    val Artist: ImageVector by lazy {
        mj(
            "MjArtist",
            strokes = listOf("M12 4a3.5 3.5 0 1 0 0 7 3.5 3.5 0 0 0 0-7z", "M5 20c.5-3.6 3.3-5.5 7-5.5s6.5 1.9 7 5.5")
        )
    }
    val Back: ImageVector by lazy {
        mj("MjBack", strokes = listOf("M20 12H8M12.5 6.5L7 12l5.5 5.5"))
    }
    val Check: ImageVector by lazy {
        mj("MjCheck", strokes = listOf("M5 12.5l4.5 4.5L19 7.5"))
    }
    val Close: ImageVector by lazy {
        mj("MjClose", strokes = listOf("M6 6l12 12M18 6L6 18"))
    }
}
