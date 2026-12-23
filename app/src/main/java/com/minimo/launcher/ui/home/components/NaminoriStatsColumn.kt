package com.minimo.launcher.ui.home.components

import android.content.Context
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.height
import androidx.compose.material3.LocalTextStyle
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shadow
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.minimo.launcher.R
import com.minimo.launcher.data.naminori.NaminoriData
import com.minimo.launcher.data.naminori.NaminoriStat
import java.util.Locale

private data class StatLine(val label: String, val value: String, val today: Boolean)

/**
 * The small stats in the top-right corner of Home: one short line per enabled stat, right
 * aligned, with a muted label and a solid value, e.g. "今日 3分" / "カード 0/30".
 * Today's lines are brighter than the all-time lines, and a small gap separates the two groups.
 * The label is short on purpose, so the Japanese layout stays clean.
 */
@Composable
fun NaminoriStatsColumn(
    data: NaminoriData?,
    stats: List<NaminoriStat>,
    textColor: Color,
    textShadow: Shadow?,
    modifier: Modifier = Modifier,
    // Distance from the first line's top to its text baseline; used to align it with the date.
    onFirstLineBaseline: ((Float) -> Unit)? = null
) {
    if (data == null || stats.isEmpty()) return
    val context = LocalContext.current
    val locale = LocalConfiguration.current.locales[0]
    val lines = remember(data, stats, locale) {
        stats.map { stat -> statLine(context, data, stat, locale) }
    }

    Column(
        modifier = modifier,
        horizontalAlignment = Alignment.End
    ) {
        lines.forEachIndexed { index, line ->
            if (index > 0 && lines[index - 1].today != line.today) {
                Spacer(modifier = Modifier.height(5.dp))
            }
            Text(
                onTextLayout = { layout ->
                    if (index == 0) onFirstLineBaseline?.invoke(layout.firstBaseline)
                },
                text = buildAnnotatedString {
                    withStyle(SpanStyle(color = textColor.copy(alpha = 0.55f))) {
                        append(line.label)
                    }
                    append(" ")
                    withStyle(
                        SpanStyle(
                            color = textColor.copy(alpha = if (line.today) 1f else 0.8f),
                            fontWeight = FontWeight.Medium
                        )
                    ) {
                        append(line.value)
                    }
                },
                fontSize = 14.sp,
                lineHeight = 19.sp,
                textAlign = TextAlign.End,
                style = LocalTextStyle.current.copy(shadow = textShadow)
            )
        }
    }
}

private fun statLine(
    context: Context,
    data: NaminoriData,
    stat: NaminoriStat,
    locale: Locale
): StatLine {
    fun text(resId: Int, vararg args: Any) = context.getString(resId, *args)
    fun line(label: Int, value: String) = StatLine(text(label), value, stat.today)
    return when (stat) {
        NaminoriStat.TodayTime -> line(
            R.string.naminori_stat_today,
            naminoriDuration(context, data.todayMs)
        )

        NaminoriStat.CardsToday -> line(
            R.string.naminori_stat_cards,
            "${data.todayCards}/${data.dailyCardsGoal}"
        )

        NaminoriStat.Retention -> line(
            R.string.naminori_stat_retention,
            data.retentionPercent?.let { "$it%" } ?: "—"
        )

        NaminoriStat.Streak -> line(
            R.string.naminori_stat_streak,
            text(R.string.naminori_days_count, data.streakDays)
        )

        NaminoriStat.Words -> line(
            R.string.naminori_stat_words,
            naminoriNumber(data.wordsLearned, locale)
        )

        NaminoriStat.Due -> line(
            R.string.naminori_stat_due,
            naminoriNumber(data.dueReviews, locale)
        )

        NaminoriStat.YearCards -> line(
            R.string.naminori_stat_year,
            text(
                R.string.naminori_card_count,
                naminoriNumber(data.totalCards, locale)
            )
        )

        NaminoriStat.TotalTime -> line(
            R.string.naminori_stat_total,
            naminoriDuration(context, data.totalTimeMs, hoursOnlyFrom = 100L)
        )

        NaminoriStat.Goal -> line(
            R.string.naminori_stat_goal,
            "${data.goalPct}%"
        )

        NaminoriStat.Rank -> line(
            R.string.naminori_stat_rank,
            if (data.rankTotal > 0) "${data.rank}/${data.rankTotal}" else "—"
        )

        NaminoriStat.Quests -> line(
            R.string.naminori_stat_quests,
            if (data.questsTotal > 0) "${data.questsDone}/${data.questsTotal}" else "—"
        )

        NaminoriStat.TimeGoal -> line(
            R.string.naminori_stat_time_goal,
            if (data.dailyTimeGoalMs > 0) {
                "${(data.todayMs * 100f / data.dailyTimeGoalMs).toInt().coerceIn(0, 100)}%"
            } else {
                "—"
            }
        )

        NaminoriStat.BestStreak -> line(
            R.string.naminori_stat_best_streak,
            if (data.bestStreak > 0) {
                text(R.string.naminori_days_count, data.bestStreak)
            } else {
                "—"
            }
        )

        NaminoriStat.NewWords -> line(
            R.string.naminori_stat_new_words,
            naminoriNumber(data.newWordsYear, locale)
        )

        NaminoriStat.Reading -> line(
            R.string.naminori_stat_reading,
            if (data.readingTitle.isNotEmpty()) "${data.readingPercent}%" else "—"
        )

        NaminoriStat.Deck -> line(
            R.string.naminori_stat_deck,
            if (data.deckTotalCards > 0) {
                "${naminoriNumber(data.deckLearnedCards, locale)}/" +
                    naminoriNumber(data.deckTotalCards, locale)
            } else {
                "—"
            }
        )

        NaminoriStat.Avg -> line(
            R.string.naminori_stat_avg,
            naminoriDuration(context, data.avgPerDayMs)
        )
    }
}
