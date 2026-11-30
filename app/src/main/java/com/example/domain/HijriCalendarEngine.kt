package com.example.domain

import java.time.DayOfWeek
import java.time.LocalDate
import kotlin.math.floor

data class HijriDate(
    val year: Int,
    val month: Int, // 1..12
    val day: Int    // 1..30
) {
    val isRamadan: Boolean get() = month == 9
    val isAyyamAlBid: Boolean get() = day in 13..15

    fun monthName(lang: AppLanguage): String =
        HijriCalendarEngine.monthName(month, lang)

    fun formatted(lang: AppLanguage): String {
        val era = if (lang == AppLanguage.BN) "হিজরি" else "AH"
        return "${Formatters.formatNumber(day, lang)} ${monthName(lang)} ${Formatters.formatNumber(year, lang)} $era"
    }
}

/**
 * Pure Kuwaiti/Tabular Hijri calendar converter with ±1 day user adjustment
 * and verified Bengali & English Islamic month names.
 */
object HijriCalendarEngine {

    private val monthsBn = listOf(
        "মুহাররম",
        "সফর",
        "রবিউল আউয়াল",
        "রবিউস সানি",
        "জুমাদাল ঊলা",
        "জুমাদাল আখিরা",
        "রজব",
        "শাবান",
        "রমজান",
        "শাওয়াল",
        "জিলকদ",
        "জিলহজ"
    )

    private val monthsEn = listOf(
        "Muharram",
        "Safar",
        "Rabi' al-Awwal",
        "Rabi' al-Thani",
        "Jumada al-Ula",
        "Jumada al-Akhirah",
        "Rajab",
        "Sha'ban",
        "Ramadan",
        "Shawwal",
        "Dhu al-Qi'dah",
        "Dhu al-Hijjah"
    )

    fun monthName(month: Int, lang: AppLanguage): String {
        val index = (month - 1).coerceIn(0, 11)
        return if (lang == AppLanguage.BN) monthsBn[index] else monthsEn[index]
    }

    fun fromGregorian(date: LocalDate, adjustmentDays: Int = 0): HijriDate {
        val adjusted = date.plusDays(adjustmentDays.coerceIn(-2, 2).toLong())
        val jd = gregorianToJulianDay(adjusted.year, adjusted.monthValue, adjusted.dayOfMonth)
        return julianDayToHijri(jd)
    }

    fun isMondayOrThursday(date: LocalDate): Boolean =
        date.dayOfWeek == DayOfWeek.MONDAY || date.dayOfWeek == DayOfWeek.THURSDAY

    private fun gregorianToJulianDay(year: Int, month: Int, day: Int): Long {
        val a = (14 - month) / 12
        val y = year + 4800 - a
        val m = month + 12 * a - 3
        return day.toLong() +
            ((153L * m + 2) / 5) +
            365L * y +
            y / 4 -
            y / 100 +
            y / 400 -
            32045L
    }

    private fun julianDayToHijri(jd: Long): HijriDate {
        val l0 = jd - 1948440L + 10632L
        val n = floor((l0 - 1).toDouble() / 10631.0).toLong()
        val l1 = l0 - 10631L * n + 354L
        val j = (floor((10985.0 - l1) / 5316.0).toLong() *
            floor((50.0 * l1) / 17719.0).toLong()) +
            (floor(l1.toDouble() / 5670.0).toLong() *
                floor((43.0 * l1) / 15238.0).toLong())
        val l2 = l1 - (floor((30.0 - j) / 15.0).toLong() *
            floor((17719.0 * j) / 50.0).toLong()) -
            (floor(j.toDouble() / 16.0).toLong() *
                floor((15238.0 * j) / 43.0).toLong()) + 29L
        val month = floor((24.0 * l2) / 709.0).toInt().coerceIn(1, 12)
        val day = (l2 - floor((709.0 * month) / 24.0).toLong()).toInt().coerceIn(1, 30)
        val year = (30L * n + j - 30L).toInt()
        return HijriDate(year = year, month = month, day = day)
    }
}
