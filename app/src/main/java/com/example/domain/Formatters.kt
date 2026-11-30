package com.example.domain

import java.time.DayOfWeek
import java.time.LocalDate
import java.time.Month

object Formatters {

    private val bengaliDigits = charArrayOf('০', '১', '২', '৩', '৪', '৫', '৬', '৭', '৮', '৯')

    fun formatNumber(value: Number, lang: AppLanguage): String =
        formatDigits(value.toString(), lang)

    fun formatDigits(raw: String, lang: AppLanguage): String {
        if (lang != AppLanguage.BN) return raw
        val sb = StringBuilder(raw.length)
        for (ch in raw) {
            if (ch in '0'..'9') {
                sb.append(bengaliDigits[ch - '0'])
            } else {
                sb.append(ch)
            }
        }
        return sb.toString()
    }

    fun formatPercent(percent: Int, lang: AppLanguage): String =
        "${formatNumber(percent.coerceIn(0, 100), lang)}%"

    fun formatTime12h(minutesSinceMidnight: Int, lang: AppLanguage): String {
        val normalized = ((minutesSinceMidnight % 1440) + 1440) % 1440
        val hour24 = normalized / 60
        val minute = normalized % 60
        val isPm = hour24 >= 12
        val hour12 = when {
            hour24 == 0 -> 12
            hour24 > 12 -> hour24 - 12
            else -> hour24
        }
        val minStr = minute.toString().padStart(2, '0')
        val timeRaw = "$hour12:$minStr"
        val period = when (lang) {
            AppLanguage.EN -> if (isPm) "PM" else "AM"
            AppLanguage.BN -> when {
                hour24 < 5 -> "রাত"
                hour24 < 12 -> "ভোর/সকাল"
                hour24 < 15 -> "দুপুর"
                hour24 < 18 -> "বিকেল"
                hour24 < 20 -> "সন্ধ্যা"
                else -> "রাত"
            }.let {
                if (isPm) "PM" else "AM"
            }
        }
        // Keep compact, crisp tabular 12h indicator (পূর্বাহ্ণ/অপরাহ্ণ can wrap awkwardly in narrow strips)
        val compactPeriod = if (lang == AppLanguage.BN) {
            if (isPm) "অপরাহ্ণ" else "পূর্বাহ্ণ"
        } else {
            period
        }
        return "${formatDigits(timeRaw, lang)} $compactPeriod"
    }

    fun formatCompactTime(minutesSinceMidnight: Int, lang: AppLanguage): String {
        val normalized = ((minutesSinceMidnight % 1440) + 1440) % 1440
        val hour24 = normalized / 60
        val minute = normalized % 60
        val hour12 = when {
            hour24 == 0 -> 12
            hour24 > 12 -> hour24 - 12
            else -> hour24
        }
        val minStr = minute.toString().padStart(2, '0')
        return formatDigits("$hour12:$minStr", lang)
    }

    fun formatCountdown(totalSeconds: Long, lang: AppLanguage): String {
        val clamped = totalSeconds.coerceAtLeast(0L)
        val hours = clamped / 3600
        val minutes = (clamped % 3600) / 60
        val seconds = clamped % 60
        val raw = "%02d:%02d:%02d".format(hours, minutes, seconds)
        return formatDigits(raw, lang)
    }

    fun formatSignedMinutes(offsetMinutes: Int, lang: AppLanguage): String {
        val sign = when {
            offsetMinutes > 0 -> "+"
            offsetMinutes < 0 -> "-"
            else -> ""
        }
        val absVal = kotlin.math.abs(offsetMinutes)
        val unit = if (lang == AppLanguage.BN) "মি." else "m"
        return "$sign${formatNumber(absVal, lang)} $unit"
    }

    fun formatGregorianDate(date: LocalDate, lang: AppLanguage): String {
        return if (lang == AppLanguage.BN) {
            val dayName = when (date.dayOfWeek) {
                DayOfWeek.SATURDAY -> "শনিবার"
                DayOfWeek.SUNDAY -> "রবিবার"
                DayOfWeek.MONDAY -> "সোমবার"
                DayOfWeek.TUESDAY -> "মঙ্গলবার"
                DayOfWeek.WEDNESDAY -> "বুধবার"
                DayOfWeek.THURSDAY -> "বৃহস্পতিবার"
                DayOfWeek.FRIDAY -> "শুক্রবার"
            }
            val monthName = when (date.month) {
                Month.JANUARY -> "জানুয়ারি"
                Month.FEBRUARY -> "ফেব্রুয়ারি"
                Month.MARCH -> "মার্চ"
                Month.APRIL -> "এপ্রিল"
                Month.MAY -> "মে"
                Month.JUNE -> "জুন"
                Month.JULY -> "জুলাই"
                Month.AUGUST -> "আগস্ট"
                Month.SEPTEMBER -> "সেপ্টেম্বর"
                Month.OCTOBER -> "অক্টোবর"
                Month.NOVEMBER -> "নভেম্বর"
                Month.DECEMBER -> "ডিসেম্বর"
            }
            "$dayName, ${formatNumber(date.dayOfMonth, lang)} $monthName ${formatNumber(date.year, lang)}"
        } else {
            val dayName = date.dayOfWeek.name.lowercase().replaceFirstChar { it.uppercase() }.take(3)
            val monthName = date.month.name.lowercase().replaceFirstChar { it.uppercase() }.take(3)
            "$dayName, ${date.dayOfMonth} $monthName ${date.year}"
        }
    }

    fun formatShortMonthYear(date: LocalDate, lang: AppLanguage): String {
        return if (lang == AppLanguage.BN) {
            val monthName = when (date.month) {
                Month.JANUARY -> "জানুয়ারি"
                Month.FEBRUARY -> "ফেব্রুয়ারি"
                Month.MARCH -> "মার্চ"
                Month.APRIL -> "এপ্রিল"
                Month.MAY -> "মে"
                Month.JUNE -> "জুন"
                Month.JULY -> "জুলাই"
                Month.AUGUST -> "আগস্ট"
                Month.SEPTEMBER -> "সেপ্টেম্বর"
                Month.OCTOBER -> "অক্টোবর"
                Month.NOVEMBER -> "নভেম্বর"
                Month.DECEMBER -> "ডিসেম্বর"
            }
            "$monthName ${formatNumber(date.year, lang)}"
        } else {
            val monthName = date.month.name.lowercase().replaceFirstChar { it.uppercase() }
            "$monthName ${date.year}"
        }
    }

    fun shortWeekdayInitials(lang: AppLanguage): List<String> =
        if (lang == AppLanguage.BN) {
            listOf("র", "সো", "ম", "বু", "বৃ", "শু", "শ")
        } else {
            listOf("S", "M", "T", "W", "T", "F", "S")
        }

    fun shortWeekdayLabel(date: LocalDate, lang: AppLanguage): String {
        return if (lang == AppLanguage.BN) {
            when (date.dayOfWeek) {
                DayOfWeek.SUNDAY -> "রবি"
                DayOfWeek.MONDAY -> "সোম"
                DayOfWeek.TUESDAY -> "মঙ্গল"
                DayOfWeek.WEDNESDAY -> "বুধ"
                DayOfWeek.THURSDAY -> "বৃহঃ"
                DayOfWeek.FRIDAY -> "শুক্র"
                DayOfWeek.SATURDAY -> "শনি"
            }
        } else {
            date.dayOfWeek.name.lowercase().replaceFirstChar { it.uppercase() }.take(3)
        }
    }
}
