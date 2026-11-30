package com.example.domain

import java.time.LocalDate

data class DayChartPoint(
    val date: LocalDate,
    val percent: Int,
    val fardCount: Int,
    val jamaatCount: Int
)

data class HeatmapCell(
    val date: LocalDate,
    val level: Int, // 0..4
    val percent: Int,
    val fardCount: Int
)

/**
 * Pure progress, streak, chart, heatmap, and CSV export calculation engine.
 * Core daily progress = exactly 20 items:
 *   5 Fard + 5 Sunnah Mu'akkadah + 5 Jamaat + 1 Witr
 *   + 1 Morning Adhkar + 1 Evening Adhkar + 1 After-Prayer Adhkar + 1 Good Deed.
 * Nafl acts are tracked separately as a bonus counter and NEVER affect core percentage.
 */
object ProgressAndStreakEngine {

    const val TOTAL_CORE_ITEMS = 20

    fun calculateDailyProgress(
        log: DailyLog?,
        morningAdhkar: List<DhikrItem>,
        eveningAdhkar: List<DhikrItem>,
        afterPrayerAdhkar: List<DhikrItem>
    ): DailyProgressSummary {
        if (log == null) {
            return DailyProgressSummary(
                completedCore = 0,
                totalCore = TOTAL_CORE_ITEMS,
                percent = 0,
                fardCount = 0,
                sunnahCount = 0,
                jamaatCount = 0,
                witrDone = false,
                morningDhikrDone = false,
                eveningDhikrDone = false,
                afterPrayerDhikrDone = false,
                goodDeedDone = false,
                naflBonusCount = 0
            )
        }

        val fardCount = PrayerKey.entries.count { log.prayer(it).fard }
        val sunnahCount = PrayerKey.entries.count { key ->
            val entry = log.prayer(key)
            when (key) {
                PrayerKey.FAJR -> entry.sunnahBefore
                PrayerKey.DHUHR -> entry.sunnahBefore || entry.sunnahAfter
                PrayerKey.ASR -> entry.sunnahBefore
                PrayerKey.MAGHRIB -> entry.sunnahAfter
                PrayerKey.ISHA -> entry.sunnahAfter
            }
        }
        val jamaatCount = PrayerKey.entries.count { log.prayer(it).jamaat }
        val witrDone = log.prayer(PrayerKey.ISHA).witr

        val morningDone = morningAdhkar.isNotEmpty() &&
            morningAdhkar.all { (log.dhikrCounts[it.id] ?: 0) >= it.targetCount }
        val eveningDone = eveningAdhkar.isNotEmpty() &&
            eveningAdhkar.all { (log.dhikrCounts[it.id] ?: 0) >= it.targetCount }
        val afterPrayerSetDone = afterPrayerAdhkar.isNotEmpty() &&
            afterPrayerAdhkar.all { (log.dhikrCounts[it.id] ?: 0) >= it.targetCount }
        val afterPrayerDone = afterPrayerSetDone ||
            PrayerKey.entries.any { log.prayer(it).postDhikr }

        val goodDeedDone = log.goodDeedDone

        val completedCore = fardCount +
            sunnahCount +
            jamaatCount +
            (if (witrDone) 1 else 0) +
            (if (morningDone) 1 else 0) +
            (if (eveningDone) 1 else 0) +
            (if (afterPrayerDone) 1 else 0) +
            (if (goodDeedDone) 1 else 0)

        val percent = ((completedCore * 100.0) / TOTAL_CORE_ITEMS).toInt().coerceIn(0, 100)
        val naflBonus = log.naflCompleted.size + (if (log.naflFasted) 1 else 0)

        return DailyProgressSummary(
            completedCore = completedCore,
            totalCore = TOTAL_CORE_ITEMS,
            percent = percent,
            fardCount = fardCount,
            sunnahCount = sunnahCount,
            jamaatCount = jamaatCount,
            witrDone = witrDone,
            morningDhikrDone = morningDone,
            eveningDhikrDone = eveningDone,
            afterPrayerDhikrDone = afterPrayerDone,
            goodDeedDone = goodDeedDone,
            naflBonusCount = naflBonus
        )
    }

    fun isPerfectFardDay(log: DailyLog?): Boolean {
        if (log == null) return false
        return PrayerKey.entries.all { log.prayer(it).fard }
    }

    /**
     * Current streak counts consecutive 5/5 Fard days ending at [today]
     * (or ending at yesterday if today isn't completed yet, so a user doesn't lose
     * their streak mid-day before Isha).
     */
    fun calculateStreaks(
        logsByDate: Map<String, DailyLog>,
        today: LocalDate
    ): StreakSummary {
        val perfectDates = logsByDate.entries
            .filter { isPerfectFardDay(it.value) }
            .mapNotNull { runCatching { LocalDate.parse(it.key) }.getOrNull() }
            .toSet()

        if (perfectDates.isEmpty()) {
            return StreakSummary(currentStreak = 0, bestStreak = 0, totalPerfectFardDays = 0)
        }

        // Current streak
        var cursor = if (today in perfectDates) today else today.minusDays(1)
        var current = 0
        while (cursor in perfectDates) {
            current++
            cursor = cursor.minusDays(1)
        }

        // Best streak
        val sorted = perfectDates.sorted()
        var best = 1
        var run = 1
        for (i in 1 until sorted.size) {
            if (sorted[i] == sorted[i - 1].plusDays(1)) {
                run++
                if (run > best) best = run
            } else {
                run = 1
            }
        }

        return StreakSummary(
            currentStreak = current,
            bestStreak = best,
            totalPerfectFardDays = perfectDates.size
        )
    }

    fun buildLast7DaysChart(
        logsByDate: Map<String, DailyLog>,
        today: LocalDate,
        morningAdhkar: List<DhikrItem>,
        eveningAdhkar: List<DhikrItem>,
        afterPrayerAdhkar: List<DhikrItem>
    ): List<DayChartPoint> {
        return (6 downTo 0).map { offset ->
            val date = today.minusDays(offset.toLong())
            val log = logsByDate[date.toString()]
            val summary = calculateDailyProgress(log, morningAdhkar, eveningAdhkar, afterPrayerAdhkar)
            DayChartPoint(
                date = date,
                percent = summary.percent,
                fardCount = summary.fardCount,
                jamaatCount = summary.jamaatCount
            )
        }
    }

    fun averagePercentOverDays(
        logsByDate: Map<String, DailyLog>,
        today: LocalDate,
        days: Int,
        morningAdhkar: List<DhikrItem>,
        eveningAdhkar: List<DhikrItem>,
        afterPrayerAdhkar: List<DhikrItem>
    ): Int {
        if (days <= 0 || logsByDate.isEmpty()) return 0
        var sum = 0
        var activeCount = 0
        for (offset in 0 until days) {
            val dateKey = today.minusDays(offset.toLong()).toString()
            val log = logsByDate[dateKey] ?: continue
            sum += calculateDailyProgress(log, morningAdhkar, eveningAdhkar, afterPrayerAdhkar).percent
            activeCount++
        }
        return if (activeCount == 0) 0 else sum / activeCount
    }

    fun buildAnnualHeatmap(
        logsByDate: Map<String, DailyLog>,
        today: LocalDate,
        morningAdhkar: List<DhikrItem>,
        eveningAdhkar: List<DhikrItem>,
        afterPrayerAdhkar: List<DhikrItem>,
        days: Int = 365
    ): List<HeatmapCell> {
        return (days - 1 downTo 0).map { offset ->
            val date = today.minusDays(offset.toLong())
            val log = logsByDate[date.toString()]
            val summary = calculateDailyProgress(log, morningAdhkar, eveningAdhkar, afterPrayerAdhkar)
            val level = when {
                summary.completedCore == 0 && summary.naflBonusCount == 0 -> 0
                summary.percent < 25 -> 1
                summary.percent < 55 -> 2
                summary.percent < 80 -> 3
                else -> 4
            }
            HeatmapCell(
                date = date,
                level = level,
                percent = summary.percent,
                fardCount = summary.fardCount
            )
        }
    }

    fun exportHistoryCsv(
        logsByDate: Map<String, DailyLog>,
        morningAdhkar: List<DhikrItem>,
        eveningAdhkar: List<DhikrItem>,
        afterPrayerAdhkar: List<DhikrItem>
    ): String {
        val sb = StringBuilder()
        sb.appendLine("date,progress_percent,fard_count,sunnah_count,jamaat_count,witr,good_deed,good_deed_note,tasbih_count,nafl_bonus,reflection_mood,reflection_note")
        logsByDate.toSortedMap().forEach { (dateKey, log) ->
            val p = calculateDailyProgress(log, morningAdhkar, eveningAdhkar, afterPrayerAdhkar)
            val deedNote = escapeCsv(log.goodDeedNote)
            val refNote = escapeCsv(log.reflectionNote)
            val mood = log.reflectionMood?.id ?: ""
            sb.appendLine(
                "$dateKey,${p.percent},${p.fardCount},${p.sunnahCount},${p.jamaatCount},${p.witrDone},${p.goodDeedDone},$deedNote,${log.tasbihCount},${p.naflBonusCount},$mood,$refNote"
            )
        }
        return sb.toString()
    }

    private fun escapeCsv(raw: String): String {
        val clean = raw.replace("\n", " ").replace("\r", " ")
        return if (clean.contains(',') || clean.contains('"')) {
            "\"${clean.replace("\"", "\"\"")}\""
        } else {
            clean
        }
    }
}
