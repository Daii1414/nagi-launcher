package com.minimo.launcher.data.naminori

import androidx.compose.ui.graphics.Color

/**
 * Colour scheme of the Naminori heatmap, like the schemes of Anki's Review Heatmap add-on.
 * Each scheme gives six colours: level 0 for days without study, then levels 1..5 for more.
 */
enum class NaminoriHeatmapTheme(val storage: Int) {
    Mono(0),
    Lime(1),
    Olive(2),
    Ice(3),
    Magenta(4),
    Flame(5);

    fun colors(textColor: Color): List<Color> {
        val empty = textColor.copy(alpha = 0.09f)
        return when (this) {
            Mono -> listOf(
                empty,
                textColor.copy(alpha = 0.28f),
                textColor.copy(alpha = 0.45f),
                textColor.copy(alpha = 0.62f),
                textColor.copy(alpha = 0.80f),
                textColor
            )

            Lime -> listOf(
                empty,
                Color(0xFF0E4429), Color(0xFF006D32), Color(0xFF26A641),
                Color(0xFF39D353), Color(0xFF7EE787)
            )

            Olive -> listOf(
                empty,
                Color(0xFF2F3A17), Color(0xFF4F6322), Color(0xFF738C33),
                Color(0xFF9BB649), Color(0xFFC4DB77)
            )

            Ice -> listOf(
                empty,
                Color(0xFF0B3A5A), Color(0xFF12608F), Color(0xFF1E8BC3),
                Color(0xFF4CB8E8), Color(0xFFA9E4FF)
            )

            Magenta -> listOf(
                empty,
                Color(0xFF4A1235), Color(0xFF7D1F58), Color(0xFFB83684),
                Color(0xFFE562B0), Color(0xFFFFB3DA)
            )

            Flame -> listOf(
                empty,
                Color(0xFF4A1E0A), Color(0xFF7F3710), Color(0xFFBC5817),
                Color(0xFFF08A2C), Color(0xFFFFC77A)
            )
        }
    }

    companion object {
        fun fromStorage(value: Int): NaminoriHeatmapTheme =
            entries.firstOrNull { it.storage == value } ?: Mono
    }
}

/** Shape of the heatmap cells. */
enum class NaminoriHeatmapShape(val storage: Int) {
    Rounded(0), Square(1), Circle(2);

    companion object {
        fun fromStorage(value: Int): NaminoriHeatmapShape =
            entries.firstOrNull { it.storage == value } ?: Rounded
    }
}

/** Size of the year grid: cell and gap in dp. */
enum class NaminoriHeatmapSize(val storage: Int, val cellDp: Int, val gapDp: Int) {
    Compact(0, 7, 2), Normal(1, 9, 3), Large(2, 11, 4);

    companion object {
        fun fromStorage(value: Int): NaminoriHeatmapSize =
            entries.firstOrNull { it.storage == value } ?: Normal
    }
}
