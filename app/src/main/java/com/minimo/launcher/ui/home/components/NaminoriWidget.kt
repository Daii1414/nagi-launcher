package com.minimo.launcher.ui.home.components

import android.content.Context
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.LocalTextStyle
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.RectangleShape
import androidx.compose.ui.graphics.Shadow
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.TextStyle as ComposeTextStyle
import androidx.compose.ui.text.drawText
import androidx.compose.ui.text.rememberTextMeasurer
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.minimo.launcher.R
import com.minimo.launcher.data.naminori.NaminoriData
import com.minimo.launcher.data.naminori.NaminoriHeatmapShape
import com.minimo.launcher.data.naminori.NaminoriHeatmapSize
import com.minimo.launcher.data.naminori.NaminoriHeatmapTheme
import com.minimo.launcher.data.naminori.NaminoriWidgetStyle
import java.time.LocalDate
import java.time.Month
import java.time.YearMonth
import java.time.format.TextStyle
import java.time.temporal.ChronoUnit
import java.time.temporal.WeekFields
import java.util.Locale
import kotlin.math.ceil

private val CALENDAR_CELL = 22.dp
private val CALENDAR_GAP = 4.dp
private val STRIP_HEIGHT = 22.dp
private val STRIP_GAP = 2.dp
private val MONTH_LABEL_HEIGHT = 14.dp

/**
 * The Naminori block on Home: study time, cards and streak, plus a heatmap of tracked study
 * time per day in the style the user picked. Tapping it opens Naminori.
 * [heatmapTheme], [heatmapShape], [heatmapSize] and [showMonthLabels] customize the year grid
 * like the Review Heatmap add-on in Anki.
 */
@Composable
fun NaminoriWidget(
    data: NaminoriData,
    style: NaminoriWidgetStyle,
    heatmapTheme: NaminoriHeatmapTheme,
    heatmapShape: NaminoriHeatmapShape,
    heatmapSize: NaminoriHeatmapSize,
    showMonthLabels: Boolean,
    horizontalAlignment: Alignment.Horizontal,
    textColor: Color,
    textShadow: Shadow?,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val locale = LocalConfiguration.current.locales[0]
    val today = remember { LocalDate.now() }

    val header = remember(data, style, locale, today) {
        naminoriHeader(context, data, style, locale, today)
    }
    val todaySkills = if (style == NaminoriWidgetStyle.Line) {
        remember(data, locale) { naminoriTodaySkills(context, data.todayBySkillMs) }
    } else {
        null
    }

    Column(
        modifier = modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(8.dp))
            .clickable(onClick = onClick)
            .padding(vertical = 2.dp),
        horizontalAlignment = horizontalAlignment
    ) {
        // The year grid has no header line: the same numbers sit in the top-right stats.
        if (header.isNotEmpty()) {
            Text(
                text = header,
                fontSize = 12.sp,
                color = textColor.copy(alpha = 0.70f),
                style = LocalTextStyle.current.copy(shadow = textShadow)
            )
        }
        if (todaySkills != null) {
            Spacer(modifier = Modifier.height(2.dp))
            Text(
                text = todaySkills,
                fontSize = 13.sp,
                color = textColor,
                style = LocalTextStyle.current.copy(shadow = textShadow)
            )
        }
        if (style == NaminoriWidgetStyle.MonthStrip ||
            style == NaminoriWidgetStyle.MonthCalendar
        ) {
            Spacer(modifier = Modifier.height(6.dp))
        }
        when (style) {
            NaminoriWidgetStyle.Year -> YearHeatmap(
                data, today, locale, textColor, heatmapTheme, heatmapShape, heatmapSize,
                showMonthLabels
            )

            NaminoriWidgetStyle.MonthStrip ->
                MonthStrip(data, today, textColor, heatmapTheme, heatmapShape)

            NaminoriWidgetStyle.MonthCalendar ->
                MonthCalendar(data, today, locale, textColor, heatmapTheme, heatmapShape)

            else -> Unit
        }
    }
}

/** Year grid like Naminori's activity table: a column per week, a cell per day, by cards. */
@Composable
private fun YearHeatmap(
    data: NaminoriData,
    today: LocalDate,
    locale: Locale,
    textColor: Color,
    theme: NaminoriHeatmapTheme,
    shape: NaminoriHeatmapShape,
    cellSize: NaminoriHeatmapSize,
    showMonthLabels: Boolean
) {
    val cellDp = cellSize.cellDp.dp
    val gapDp = cellSize.gapDp.dp
    val firstDayOfWeek = remember(locale) { WeekFields.of(locale).firstDayOfWeek }
    val grid = remember(today, firstDayOfWeek) {
        var start = today.minusDays(DAYS_IN_YEAR_HEATMAP - 1)
        while (start.dayOfWeek != firstDayOfWeek) start = start.minusDays(1)
        val days = ChronoUnit.DAYS.between(start, today).toInt() + 1
        start to ceil(days / 7.0).toInt()
    }
    val start = grid.first
    val columns = grid.second
    val width: Dp = (cellDp + gapDp) * (columns - 1) + cellDp
    val height: Dp = (cellDp + gapDp) * 6 + cellDp
    val labelHeight: Dp = if (showMonthLabels) MONTH_LABEL_HEIGHT else 0.dp
    val scrollState = rememberScrollState()
    // The newest weeks are on the right: open there; drag left to see older weeks.
    var scrolledToNewest by remember(today, columns) { mutableStateOf(false) }
    LaunchedEffect(scrollState.maxValue, columns) {
        if (!scrolledToNewest && scrollState.maxValue > 0) {
            scrollState.scrollTo(scrollState.maxValue)
            scrolledToNewest = true
        }
    }
    // One short month name under the week its 1st day falls in.
    val monthLabels = remember(start, today, locale) {
        val endMonth = YearMonth.from(today)
        buildList {
            var month = YearMonth.from(start)
            while (!month.isAfter(endMonth)) {
                val column = ChronoUnit.DAYS.between(start, month.atDay(1)).toInt() / 7
                add(column to month.month.getDisplayName(TextStyle.SHORT, locale))
                month = month.plusMonths(1)
            }
        }
    }
    val palette = remember(theme, textColor) { theme.colors(textColor) }
    val labelStyle = ComposeTextStyle(fontSize = 9.sp, color = textColor.copy(alpha = 0.45f))
    val textMeasurer = rememberTextMeasurer()
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .horizontalScroll(scrollState)
    ) {
        Canvas(modifier = Modifier.width(width).height(height + labelHeight)) {
            val cell = cellDp.toPx()
            val gap = gapDp.toPx()
            val rounded = CornerRadius(2.dp.toPx(), 2.dp.toPx())
            var index = 0
            var date = start
            while (!date.isAfter(today)) {
                val color = palette[cardLevel(data.dayCards[date] ?: 0)]
                val x = (index / 7) * (cell + gap)
                val y = (index % 7) * (cell + gap)
                when (shape) {
                    NaminoriHeatmapShape.Circle -> drawCircle(
                        color = color,
                        radius = cell / 2f,
                        center = Offset(x + cell / 2f, y + cell / 2f)
                    )

                    NaminoriHeatmapShape.Square -> drawRect(
                        color = color,
                        topLeft = Offset(x, y),
                        size = Size(cell, cell)
                    )

                    NaminoriHeatmapShape.Rounded -> drawRoundRect(
                        color = color,
                        topLeft = Offset(x, y),
                        size = Size(cell, cell),
                        cornerRadius = rounded
                    )
                }
                index++
                date = date.plusDays(1)
            }
            if (showMonthLabels) {
                // Month names: labels that would overlap the previous one are skipped.
                val labelTop = height.toPx() + 3.dp.toPx()
                var lastRight = -Float.MAX_VALUE
                for ((column, label) in monthLabels) {
                    val layout =
                        textMeasurer.measure(label, labelStyle, softWrap = false, maxLines = 1)
                    val x = (column * (cell + gap))
                        .coerceIn(0f, size.width - layout.size.width)
                    if (x < lastRight) continue
                    drawText(layout, topLeft = Offset(x, labelTop))
                    lastRight = x + layout.size.width + 4.dp.toPx()
                }
            }
        }
    }
}

/** One row for the current month: a cell per day. */
@Composable
private fun MonthStrip(
    data: NaminoriData,
    today: LocalDate,
    textColor: Color,
    theme: NaminoriHeatmapTheme,
    shape: NaminoriHeatmapShape
) {
    val palette = remember(theme, textColor) { theme.colors(textColor) }
    val first = today.withDayOfMonth(1)
    val length = today.lengthOfMonth()
    Canvas(
        modifier = Modifier
            .fillMaxWidth()
            .height(STRIP_HEIGHT)
    ) {
        val gap = STRIP_GAP.toPx()
        val cell = (size.width - gap * (length - 1)) / length
        val corner = when (shape) {
            NaminoriHeatmapShape.Rounded -> CornerRadius(2.dp.toPx(), 2.dp.toPx())
            NaminoriHeatmapShape.Square -> CornerRadius.Zero
            NaminoriHeatmapShape.Circle -> CornerRadius(cell / 2f, cell / 2f)
        }
        for (i in 0 until length) {
            val date = first.plusDays(i.toLong())
            val color = if (date.isAfter(today)) {
                palette[0]
            } else {
                palette[timeLevel(dayMinutes(data, date))]
            }
            drawRoundRect(
                color = color,
                topLeft = Offset(i * (cell + gap), 0f),
                size = Size(cell, size.height),
                cornerRadius = corner
            )
        }
    }
}

/** The current month as a calendar: 7 columns, one per weekday, cells for the days. */
@Composable
private fun MonthCalendar(
    data: NaminoriData,
    today: LocalDate,
    locale: Locale,
    textColor: Color,
    theme: NaminoriHeatmapTheme,
    shape: NaminoriHeatmapShape
) {
    val palette = remember(theme, textColor) { theme.colors(textColor) }
    val cellShape = when (shape) {
        NaminoriHeatmapShape.Rounded -> RoundedCornerShape(5.dp)
        NaminoriHeatmapShape.Square -> RectangleShape
        NaminoriHeatmapShape.Circle -> CircleShape
    }
    val firstDayOfWeek = remember(locale) { WeekFields.of(locale).firstDayOfWeek }
    val first = today.withDayOfMonth(1)
    val offset = (first.dayOfWeek.value - firstDayOfWeek.value + 7) % 7
    val length = today.lengthOfMonth()
    val weeks = ceil((offset + length) / 7.0).toInt()
    Column {
        Row(horizontalArrangement = Arrangement.spacedBy(CALENDAR_GAP)) {
            for (i in 0 until 7) {
                Text(
                    text = firstDayOfWeek.plus(i.toLong())
                        .getDisplayName(TextStyle.NARROW, locale),
                    fontSize = 9.sp,
                    color = textColor.copy(alpha = 0.45f),
                    textAlign = TextAlign.Center,
                    modifier = Modifier.width(CALENDAR_CELL)
                )
            }
        }
        Spacer(modifier = Modifier.height(3.dp))
        for (week in 0 until weeks) {
            Row(horizontalArrangement = Arrangement.spacedBy(CALENDAR_GAP)) {
                for (column in 0 until 7) {
                    val dayOfMonth = week * 7 + column - offset + 1
                    if (dayOfMonth in 1..length) {
                        val date = first.withDayOfMonth(dayOfMonth)
                        val color = if (date.isAfter(today)) {
                            palette[0]
                        } else {
                            palette[timeLevel(dayMinutes(data, date))]
                        }
                        Box(
                            modifier = Modifier
                                .size(CALENDAR_CELL)
                                .clip(cellShape)
                                .background(color)
                        )
                    } else {
                        Spacer(modifier = Modifier.size(CALENDAR_CELL))
                    }
                }
            }
            if (week < weeks - 1) Spacer(modifier = Modifier.height(CALENDAR_GAP))
        }
    }
}

private fun dayMinutes(data: NaminoriData, date: LocalDate): Long =
    (data.dayTimeMs[date] ?: 0L) / 60_000L

/** Naminori's activity table: cards reviewed per day, as on the Naminori home screen. */
private fun cardLevel(cards: Int): Int = when {
    cards <= 0 -> 0
    cards < 100 -> 1
    cards < 300 -> 2
    cards < 600 -> 3
    cards < 1000 -> 4
    else -> 5
}

/** Empty days stay faint; more study time gives a more solid cell. */
private fun timeLevel(minutes: Long): Int = when {
    minutes <= 0 -> 0
    minutes < 15 -> 1
    minutes < 30 -> 2
    minutes < 60 -> 3
    minutes < 120 -> 4
    else -> 5
}

private fun naminoriHeader(
    context: Context,
    data: NaminoriData,
    style: NaminoriWidgetStyle,
    locale: Locale,
    today: LocalDate
): String {
    val parts = mutableListOf<String>()
    val monthTotal = context.getString(
        R.string.naminori_month_total,
        Month.from(today).getDisplayName(TextStyle.SHORT, locale),
        naminoriDuration(context, data.monthMs)
    )
    when (style) {
        // The year grid shows no header line: it would only repeat the top-right stats.
        NaminoriWidgetStyle.Year -> Unit

        NaminoriWidgetStyle.MonthStrip, NaminoriWidgetStyle.MonthCalendar -> {
            parts += monthTotal
            parts += context.getString(
                R.string.naminori_today,
                naminoriDuration(context, data.todayMs)
            )
        }

        NaminoriWidgetStyle.Line -> {
            parts += context.getString(
                R.string.naminori_today,
                naminoriDuration(context, data.todayMs)
            )
            parts += monthTotal
            if (data.streakDays > 0) {
                parts += context.getString(R.string.naminori_streak, data.streakDays)
            }
        }

        NaminoriWidgetStyle.Off -> return ""
    }
    return parts.joinToString(" · ")
}

private fun naminoriTodaySkills(context: Context, bySkill: Map<String, Long>): String? {
    if (bySkill.isEmpty()) return null
    val parts = bySkill.entries
        .sortedByDescending { it.value }
        .map { (skill, ms) -> skillLabel(context, skill) + " " + naminoriDuration(context, ms) }
    return context.getString(R.string.naminori_today_skills, parts.joinToString(" · "))
}

private fun skillLabel(context: Context, skill: String): String {
    val label = when (skill) {
        "reading" -> R.string.naminori_skill_reading
        "listening" -> R.string.naminori_skill_listening
        "speaking" -> R.string.naminori_skill_speaking
        "cards" -> R.string.naminori_skill_cards
        "grammar" -> R.string.naminori_skill_grammar
        "jlpt" -> R.string.naminori_skill_jlpt
        "writing" -> R.string.naminori_skill_writing
        "pronunciation" -> R.string.naminori_skill_pronunciation
        else -> R.string.naminori_skill_other
    }
    return context.getString(label)
}


private const val DAYS_IN_YEAR_HEATMAP = 365L
