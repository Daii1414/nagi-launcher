package com.minimo.launcher.data.naminori

import java.time.LocalDate

/** Naminori study data for the home widgets, parsed from the public API responses. */
data class NaminoriData(
    /** Tracked study time in total, in milliseconds. */
    val totalTimeMs: Long,
    /** Study time today, in milliseconds. */
    val todayMs: Long,
    /** Study time today by skill, in milliseconds; skills with no time are absent. */
    val todayBySkillMs: Map<String, Long>,
    /** Study time in the current calendar month, in milliseconds. */
    val monthMs: Long,
    /** Days in a row with study time. */
    val streakDays: Int,
    /** Cards reviewed in total. */
    val totalCards: Int,
    /** Cards reviewed today. */
    val todayCards: Int,
    /** Cards a day goal from the Naminori goals; 0 when unknown. */
    val dailyCardsGoal: Int,
    /** Review accuracy in percent: today, else the last 7, else the last 30 days; null without reviews. */
    val retentionPercent: Int?,
    /** Words known according to Naminori. */
    val wordsLearned: Int,
    /** Cards waiting for review now. */
    val dueReviews: Int,
    /** Progress to the year goal in percent. */
    val goalPct: Int,
    /** Tracked study time for each day of the last 12 months, in milliseconds. */
    val dayTimeMs: Map<LocalDate, Long>,
    /** Cards reviewed for each active day of the last year, as on Naminori's activity table. */
    val dayCards: Map<LocalDate, Int>,
    /** Place in the weekly leaderboard; 0 when unknown. */
    val rank: Int = 0,
    /** How many people are in the weekly leaderboard. */
    val rankTotal: Int = 0,
    /** Daily quests done and their total. */
    val questsDone: Int = 0,
    val questsTotal: Int = 0,
    /** Study time goal for today, in milliseconds; 0 when unknown. */
    val dailyTimeGoalMs: Long = 0L,
    /** The best streak in days. */
    val bestStreak: Int = 0,
    /** New words learned in the last year. */
    val newWordsYear: Int = 0,
    /** The book opened last: title, percent read, and time left in milliseconds. */
    val readingTitle: String = "",
    val readingPercent: Int = 0,
    val readingLeftMs: Long = 0L,
    /** Cards learned in all decks and the total card count of all decks. */
    val deckLearnedCards: Int = 0,
    val deckTotalCards: Int = 0,
    /** Average study time per day, in milliseconds. */
    val avgPerDayMs: Long = 0L
)

sealed interface NaminoriState {
    data object Idle : NaminoriState
    data object Loading : NaminoriState
    data class Ready(val data: NaminoriData) : NaminoriState
    data object Error : NaminoriState
}
