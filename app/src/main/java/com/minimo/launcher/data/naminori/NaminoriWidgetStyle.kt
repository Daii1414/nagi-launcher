package com.minimo.launcher.data.naminori

/** How Home draws the Naminori block; [storage] is the value saved in preferences. */
enum class NaminoriWidgetStyle(val storage: Int) {
    Off(0),
    Year(1),
    MonthStrip(2),
    MonthCalendar(3),
    Line(4);

    companion object {
        fun fromStorage(value: Int): NaminoriWidgetStyle =
            entries.firstOrNull { it.storage == value } ?: Off
    }
}
