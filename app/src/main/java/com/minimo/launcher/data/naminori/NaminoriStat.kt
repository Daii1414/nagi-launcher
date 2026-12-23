package com.minimo.launcher.data.naminori

/**
 * One small stat line in the top-right block of Home. [id] is the value saved in preferences.
 * [today] lines describe the current day; the others describe the whole study history.
 */
enum class NaminoriStat(val id: String, val today: Boolean) {
    TodayTime("today_time", true),
    CardsToday("cards_today", true),
    Retention("retention", true),
    Streak("streak", true),
    Words("words", false),
    Due("due", true),
    YearCards("year_cards", false),
    TotalTime("total_time", false),
    Goal("goal", false),
    Rank("rank", true),
    Quests("quests", true),
    TimeGoal("time_goal", true),
    BestStreak("best_streak", true),
    NewWords("new_words", false),
    Reading("reading", false),
    Deck("deck", false),
    Avg("avg", false);

    companion object {
        private val DEFAULT_ENABLED_IDS = listOf("today_time", "cards_today", "retention", "streak", "words")

        val DEFAULT_ENABLED: List<NaminoriStat> = DEFAULT_ENABLED_IDS.mapNotNull(::fromId)
        val DEFAULT_DISABLED: List<NaminoriStat> =
            entries.filterNot { it in DEFAULT_ENABLED }

        /** The stored value before the user changes anything: "enabled ids|disabled ids". */
        val DEFAULT_STORAGE: String = storage(DEFAULT_ENABLED, DEFAULT_DISABLED)

        fun storage(enabled: List<NaminoriStat>, disabled: List<NaminoriStat>): String =
            enabled.joinToString(",") { it.id } + "|" + disabled.joinToString(",") { it.id }

        /**
         * Splits the stored value into enabled and disabled stats, in order. Every stat shows up
         * exactly once: a new stat the stored value does not know yet goes to the disabled end.
         */
        fun parse(value: String): Pair<List<NaminoriStat>, List<NaminoriStat>> {
            val parts = value.split("|", limit = 2)
            val enabled = parts[0].split(",").mapNotNull(::fromId).distinct()
            val disabled = parts.getOrNull(1).orEmpty()
                .split(",").mapNotNull(::fromId).distinct() - enabled.toSet()
            val missing = entries.filter { it !in enabled && it !in disabled }
            return enabled to (disabled + missing)
        }

        /** Just the enabled stats in their order; what Home shows in the top-right block. */
        fun enabledFromStorage(value: String): List<NaminoriStat> = parse(value).first

        private fun fromId(id: String): NaminoriStat? =
            entries.firstOrNull { it.id == id.trim() }
    }
}
