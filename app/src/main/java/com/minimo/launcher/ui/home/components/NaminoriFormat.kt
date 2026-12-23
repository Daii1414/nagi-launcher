package com.minimo.launcher.ui.home.components

import android.content.Context
import com.minimo.launcher.R
import java.text.NumberFormat
import java.util.Locale

/**
 * A study time as "3 мин", "5 ч 38 мин", or from [hoursOnlyFrom] hours on only "213 ч".
 * The unit words come from the string resources, so each language reads naturally.
 */
internal fun naminoriDuration(
    context: Context,
    millis: Long,
    hoursOnlyFrom: Long = Long.MAX_VALUE
): String {
    val totalMinutes = (millis / 60_000L).coerceAtLeast(0L)
    val hours = totalMinutes / 60
    if (hours >= hoursOnlyFrom) return context.getString(R.string.naminori_hours, hours)
    val minutes = totalMinutes % 60
    return when {
        hours > 0 && minutes > 0 ->
            context.getString(R.string.naminori_hours_minutes, hours, minutes)

        hours > 0 -> context.getString(R.string.naminori_hours, hours)
        else -> context.getString(R.string.naminori_minutes, minutes)
    }
}

/** A count in the locale's digit grouping: "23,552" in Japanese and English, "23 552" in Russian. */
internal fun naminoriNumber(value: Int, locale: Locale): String =
    NumberFormat.getIntegerInstance(locale).format(value)
