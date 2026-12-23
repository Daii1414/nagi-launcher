package com.minimo.launcher.data.naminori

import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.json.JSONObject
import java.io.IOException
import java.net.HttpURLConnection
import java.net.URL
import java.time.LocalDate
import java.time.YearMonth
import kotlin.math.roundToInt
import javax.inject.Inject
import javax.inject.Singleton

/**
 * Reads the Naminori study stats (naminori.fun) with the user's personal API token.
 * The requests are the same ones the site uses for the stats page, the year heatmap and Home.
 */
@Singleton
class NaminoriClient @Inject constructor() {

    /**
     * Throws [IOException] when a request fails. One request covers the totals, this week and
     * the current month; one request per earlier month fills the year heatmap. The extra stats
     * (today's cards, the goals, the leaderboard, the books) are optional and never break
     * the time stats.
     */
    suspend fun fetch(token: String, today: LocalDate = LocalDate.now()): NaminoriData =
        withContext(Dispatchers.IO) {
            val current = getJson("/api/v1/time/stats", token)
            val currentMonth = YearMonth.from(today)
            val dayTimeMs = mutableMapOf<LocalDate, Long>()
            addMonthDays(current, dayTimeMs)

            val total = current.optJSONObject("total")
            val since = total?.optString("since")?.let(::parseDate)
            val earliestMonth = currentMonth.minusMonths(MAX_MONTHS - 1)
            val firstMonth = (since?.let { YearMonth.from(it) } ?: earliestMonth)
                .coerceAtLeast(earliestMonth)
            var month = firstMonth
            while (month.isBefore(currentMonth)) {
                addMonthDays(getJson("/api/v1/time/stats?month=$month", token), dayTimeMs)
                month = month.plusMonths(1)
            }

            var todayBySkillMs: Map<String, Long> = emptyMap()
            val weekDays = current.optJSONObject("week")?.optJSONArray("days")
            if (weekDays != null) {
                for (i in 0 until weekDays.length()) {
                    val day = weekDays.optJSONObject(i) ?: continue
                    if (parseDate(day.optString("date")) != today) continue
                    val bySkill = day.optJSONObject("bySkill") ?: break
                    todayBySkillMs = bySkill.keys().asSequence()
                        .mapNotNull { skill ->
                            bySkill.optLong(skill).takeIf { it > 0 }?.let { skill to it }
                        }
                        .toMap()
                    break
                }
            }

            var monthMs = 0L
            val monthDays = current.optJSONObject("month")?.optJSONArray("days")
            if (monthDays != null) {
                for (i in 0 until monthDays.length()) {
                    val ms = monthDays.optJSONObject(i)?.optLong("ms") ?: 0L
                    if (ms > 0) monthMs += ms
                }
            }

            // The card totals, the year activity table and the retention are optional: the time
            // stats still work when this request fails.
            var totalCards = 0
            var retentionPercent: Int? = null
            var newWordsYear = 0
            val dayCards = mutableMapOf<LocalDate, Int>()
            try {
                val stats = getJson("/api/v1/stats?days=365", token)
                val totals = stats.optJSONObject("totals")
                totalCards = totals?.optInt("reviewsDone") ?: 0
                newWordsYear = totals?.optInt("newVocab") ?: 0
                retentionPercent = parseRetention(stats.optJSONObject("retention"))
                val daily = stats.optJSONArray("daily")
                if (daily != null) {
                    for (i in 0 until daily.length()) {
                        val day = daily.optJSONObject(i) ?: continue
                        val cards = day.optInt("cards")
                        val date = parseDate(day.optString("date")) ?: continue
                        if (cards > 0) dayCards[date] = cards
                    }
                }
            } catch (_: IOException) {
            }

            var todayCards = 0
            try {
                todayCards = getJson("/api/v1/stats/today", token).optInt("cards")
            } catch (_: IOException) {
            }

            var dailyCardsGoal = 0
            var dueReviews = 0
            var bestStreak = 0
            var questsDone = 0
            var questsTotal = 0
            var deckLearnedCards = 0
            var deckTotalCards = 0
            try {
                val overview = getJson("/api/v1/overview", token)
                dailyCardsGoal =
                    overview.optJSONObject("goal")?.optJSONObject("daily")?.optInt("target") ?: 0
                dueReviews = overview.optJSONObject("today")?.optInt("remainingTotal") ?: 0
                bestStreak = overview.optJSONObject("streak")?.optInt("best") ?: 0
                val quests = overview.optJSONObject("quests")
                questsDone = quests?.optInt("completed") ?: 0
                questsTotal = quests?.optInt("total") ?: 0
                val deck = overview.optJSONObject("deck")
                deckLearnedCards = deck?.optInt("learnedCards") ?: 0
                deckTotalCards = deck?.optInt("totalCards") ?: 0
            } catch (_: IOException) {
            }

            var wordsLearned = 0
            try {
                wordsLearned = getJson("/api/v1/me", token).optInt("vocabLearned")
            } catch (_: IOException) {
            }

            var rank = 0
            var rankTotal = 0
            try {
                val me = getJson("/api/v1/leaderboard", token).optJSONObject("me")
                rank = me?.optInt("rank") ?: 0
                rankTotal = me?.optInt("total") ?: 0
            } catch (_: IOException) {
            }

            var readingTitle = ""
            var readingPercent = 0
            var readingLeftMs = 0L
            try {
                val books = getJson("/api/v1/reading/books", token).optJSONArray("books")
                if (books != null) {
                    var latest: JSONObject? = null
                    var latestAt = ""
                    for (i in 0 until books.length()) {
                        val book = books.optJSONObject(i) ?: continue
                        val at = book.optString("readAt").ifEmpty { book.optString("createdAt") }
                        if (latest == null || at > latestAt) {
                            latest = book
                            latestAt = at
                        }
                    }
                    latest?.let { book ->
                        readingTitle = book.optString("title")
                        readingPercent = book.optInt("percent")
                        readingLeftMs = book.optJSONObject("pace")?.optLong("leftMs") ?: 0L
                    }
                }
            } catch (_: IOException) {
            }

            NaminoriData(
                totalTimeMs = total?.optLong("ms") ?: 0L,
                todayMs = todayBySkillMs.values.sum(),
                todayBySkillMs = todayBySkillMs,
                monthMs = monthMs,
                streakDays = current.optInt("streakDays"),
                totalCards = totalCards,
                todayCards = todayCards,
                dailyCardsGoal = dailyCardsGoal,
                retentionPercent = retentionPercent,
                wordsLearned = wordsLearned,
                dueReviews = dueReviews,
                goalPct = total?.optDouble("goalPct")?.takeIf { !it.isNaN() }?.roundToInt() ?: 0,
                dayTimeMs = dayTimeMs,
                dayCards = dayCards,
                rank = rank,
                rankTotal = rankTotal,
                questsDone = questsDone,
                questsTotal = questsTotal,
                dailyTimeGoalMs =
                    current.optJSONObject("week")?.optLong("goalMs") ?: 0L,
                bestStreak = bestStreak,
                newWordsYear = newWordsYear,
                readingTitle = readingTitle,
                readingPercent = readingPercent,
                readingLeftMs = readingLeftMs,
                deckLearnedCards = deckLearnedCards,
                deckTotalCards = deckTotalCards,
                avgPerDayMs = current.optJSONObject("avgPerDay")?.optLong("ms") ?: 0L
            )
        }

    private fun getJson(path: String, token: String): JSONObject {
        val connection = URL(BASE_URL + path).openConnection() as HttpURLConnection
        try {
            connection.connectTimeout = TIMEOUT_MILLIS
            connection.readTimeout = TIMEOUT_MILLIS
            connection.setRequestProperty("Authorization", "Bearer $token")
            connection.setRequestProperty("Accept", "application/json")
            connection.setRequestProperty("User-Agent", "MinimoLauncher")
            val code = connection.responseCode
            if (code != HttpURLConnection.HTTP_OK) throw IOException("Naminori returned HTTP $code")
            val body = connection.inputStream.bufferedReader().use { it.readText() }
            return JSONObject(body)
        } finally {
            connection.disconnect()
        }
    }

    private fun addMonthDays(json: JSONObject, into: MutableMap<LocalDate, Long>) {
        val days = json.optJSONObject("month")?.optJSONArray("days") ?: return
        for (i in 0 until days.length()) {
            val day = days.optJSONObject(i) ?: continue
            val ms = day.optLong("ms")
            if (ms <= 0) continue
            val date = parseDate(day.optString("date")) ?: continue
            into[date] = (into[date] ?: 0L) + ms
        }
    }

    /** Today's retention when there were reviews, else the 7-day, else the 30-day one. */
    private fun parseRetention(retention: JSONObject?): Int? {
        if (retention == null) return null
        val value = listOf("today", "days7", "days30")
            .map { key -> retention.optDouble(key, Double.NaN) }
            .firstOrNull { !it.isNaN() && it > 0.0 }
            ?: return null
        return (value * 100).roundToInt()
    }

    private fun parseDate(value: String): LocalDate? =
        if (value.length >= 10) {
            runCatching { LocalDate.parse(value.substring(0, 10)) }.getOrNull()
        } else {
            null
        }

    companion object {
        private const val BASE_URL = "https://naminori.fun"
        private const val TIMEOUT_MILLIS = 15_000
        private const val MAX_MONTHS = 12L
    }
}
