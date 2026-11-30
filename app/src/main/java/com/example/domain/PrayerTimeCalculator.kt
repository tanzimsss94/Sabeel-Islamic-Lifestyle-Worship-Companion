package com.example.domain

import java.time.LocalDate
import kotlin.math.PI
import kotlin.math.abs
import kotlin.math.acos
import kotlin.math.asin
import kotlin.math.atan
import kotlin.math.atan2
import kotlin.math.cos
import kotlin.math.floor
import kotlin.math.roundToInt
import kotlin.math.sin
import kotlin.math.tan

data class MakruhWindow(
    val id: String,
    val startMinutes: Int,
    val endMinutes: Int
)

data class DailyPrayerSchedule(
    val date: LocalDate,
    val fajr: Int,
    val sunrise: Int,
    val ishraq: Int,
    val dhuhr: Int,
    val asr: Int,
    val maghrib: Int,
    val isha: Int,
    val tahajjudLastThird: Int,
    val makruhWindows: List<MakruhWindow>
) {
    fun timeFor(key: PrayerKey): Int = when (key) {
        PrayerKey.FAJR -> fajr
        PrayerKey.DHUHR -> dhuhr
        PrayerKey.ASR -> asr
        PrayerKey.MAGHRIB -> maghrib
        PrayerKey.ISHA -> isha
    }

    fun activeMakruhWindow(currentMinutes: Int): MakruhWindow? =
        makruhWindows.firstOrNull { currentMinutes in it.startMinutes until it.endMinutes }

    fun isAfterIsha(currentMinutes: Int): Boolean =
        currentMinutes >= isha || currentMinutes < fajr
}

data class NextPrayerInfo(
    val prayer: PrayerKey,
    val timeMinutes: Int,
    val remainingSeconds: Long,
    val isTomorrow: Boolean
)

/**
 * Pure offline astronomical prayer time calculator (Jean Meeus solar coordinates).
 * Supports Karachi, MWL, Umm al-Qura, ISNA, Egyptian + Hanafi (2x) / Shafi'i (1x) Asr,
 * per-prayer offsets (±30 min), manual mode, sunrise, Ishraq, Makruh windows, and Tahajjud.
 */
object PrayerTimeCalculator {

    private const val DEG_TO_RAD = PI / 180.0
    private const val RAD_TO_DEG = 180.0 / PI

    fun calculate(
        date: LocalDate,
        latitude: Double,
        longitude: Double,
        timezoneOffsetMinutes: Int,
        method: PrayerCalculationMethod,
        madhab: AsrMadhab,
        adjustments: Map<PrayerKey, Int> = emptyMap(),
        manualMode: Boolean = false,
        manualTimes: ManualPrayerTimes = ManualPrayerTimes()
    ): DailyPrayerSchedule {
        if (manualMode) {
            return buildSchedule(
                date = date,
                fajr = clampDay(manualTimes.fajrMinutes),
                sunrise = clampDay(manualTimes.sunriseMinutes),
                dhuhr = clampDay(manualTimes.dhuhrMinutes),
                asr = clampDay(manualTimes.asrMinutes),
                maghrib = clampDay(manualTimes.maghribMinutes),
                isha = clampDay(manualTimes.ishaMinutes)
            )
        }

        val tzHours = timezoneOffsetMinutes / 60.0
        val jd = julianDate(date.year, date.monthValue, date.dayOfMonth) - longitude / (15.0 * 24.0)

        val noon = computeMidDay(jd, 0.5)
        val sunriseHours = computeSunAngleTime(jd, 0.833, 5.0 / 24.0, latitude, ccw = true)
        val sunsetHours = computeSunAngleTime(jd, 0.833, 18.0 / 24.0, latitude, ccw = false)
        val fajrHours = computeSunAngleTime(jd, method.fajrAngle, 5.0 / 24.0, latitude, ccw = true)
        val asrHours = computeAsrTime(jd, madhab.shadowFactor.toDouble(), 13.0 / 24.0, latitude)
        val ishaHours = if (method.ishaMinutesAfterMaghrib != null) {
            sunsetHours + method.ishaMinutesAfterMaghrib / 60.0
        } else {
            computeSunAngleTime(jd, method.ishaAngle, 18.0 / 24.0, latitude, ccw = false)
        }

        val lonOffset = tzHours - longitude / 15.0
        fun toMinutes(rawHours: Double, adj: Int = 0): Int {
            val h = fixHour(rawHours + lonOffset)
            return clampDay((h * 60.0).roundToInt() + adj)
        }

        val fajrMin = toMinutes(fajrHours, adjustments[PrayerKey.FAJR] ?: 0)
        val sunriseMin = toMinutes(sunriseHours, 0)
        val dhuhrMin = toMinutes(noon, (adjustments[PrayerKey.DHUHR] ?: 0) + 1) // +1m Zawal safety
        val asrMin = toMinutes(asrHours, adjustments[PrayerKey.ASR] ?: 0)
        val maghribMin = toMinutes(sunsetHours, adjustments[PrayerKey.MAGHRIB] ?: 0)
        val ishaMin = toMinutes(ishaHours, adjustments[PrayerKey.ISHA] ?: 0)

        return buildSchedule(
            date = date,
            fajr = fajrMin,
            sunrise = sunriseMin,
            dhuhr = dhuhrMin,
            asr = asrMin,
            maghrib = maghribMin,
            isha = ishaMin
        )
    }

    fun calculate(date: LocalDate, settings: AppSettings): DailyPrayerSchedule =
        calculate(
            date = date,
            latitude = settings.latitude,
            longitude = settings.longitude,
            timezoneOffsetMinutes = settings.timezoneOffsetMinutes,
            method = settings.calculationMethod,
            madhab = settings.asrMadhab,
            adjustments = settings.prayerAdjustments,
            manualMode = settings.manualMode,
            manualTimes = settings.manualTimes
        )

    fun nextPrayer(
        schedule: DailyPrayerSchedule,
        nowSecondsOfDay: Long
    ): NextPrayerInfo {
        val ordered = listOf(
            PrayerKey.FAJR to schedule.fajr,
            PrayerKey.DHUHR to schedule.dhuhr,
            PrayerKey.ASR to schedule.asr,
            PrayerKey.MAGHRIB to schedule.maghrib,
            PrayerKey.ISHA to schedule.isha
        )
        for ((key, mins) in ordered) {
            val targetSec = mins * 60L
            if (targetSec > nowSecondsOfDay) {
                return NextPrayerInfo(
                    prayer = key,
                    timeMinutes = mins,
                    remainingSeconds = targetSec - nowSecondsOfDay,
                    isTomorrow = false
                )
            }
        }
        val tomorrowFajrSec = (24L * 3600L - nowSecondsOfDay) + schedule.fajr * 60L
        return NextPrayerInfo(
            prayer = PrayerKey.FAJR,
            timeMinutes = schedule.fajr,
            remainingSeconds = tomorrowFajrSec,
            isTomorrow = true
        )
    }

    private fun buildSchedule(
        date: LocalDate,
        fajr: Int,
        sunrise: Int,
        dhuhr: Int,
        asr: Int,
        maghrib: Int,
        isha: Int
    ): DailyPrayerSchedule {
        val ishraq = clampDay(sunrise + 15)
        val nightDuration = ((fajr + 1440) - maghrib).coerceAtLeast(180)
        val tahajjudLastThird = clampDay((maghrib + (nightDuration * 2) / 3) % 1440)
        val makruhWindows = listOf(
            MakruhWindow("sunrise", sunrise, clampDay(sunrise + 15)),
            MakruhWindow("zawal", clampDay(dhuhr - 10), dhuhr),
            MakruhWindow("sunset", clampDay(maghrib - 15), maghrib)
        )
        return DailyPrayerSchedule(
            date = date,
            fajr = fajr,
            sunrise = sunrise,
            ishraq = ishraq,
            dhuhr = dhuhr,
            asr = asr,
            maghrib = maghrib,
            isha = isha,
            tahajjudLastThird = tahajjudLastThird,
            makruhWindows = makruhWindows
        )
    }

    private fun julianDate(year: Int, month: Int, day: Int): Double {
        var y = year
        var m = month
        if (m <= 2) {
            y -= 1
            m += 12
        }
        val a = floor(y / 100.0)
        val b = 2 - a + floor(a / 4.0)
        return floor(365.25 * (y + 4716)) + floor(30.6001 * (m + 1)) + day + b - 1524.5
    }

    private fun sunPosition(jd: Double): Pair<Double, Double> {
        val d = jd - 2451545.0
        val g = fixAngle(357.529 + 0.98560028 * d)
        val q = fixAngle(280.459 + 0.98564736 * d)
        val l = fixAngle(q + 1.915 * sinDeg(g) + 0.020 * sinDeg(2 * g))
        val e = 23.439 - 0.00000036 * d
        val ra = atan2Deg(cosDeg(e) * sinDeg(l), cosDeg(l)) / 15.0
        val eqTime = q / 15.0 - fixHour(ra)
        val decl = asinDeg(sinDeg(e) * sinDeg(l))
        return decl to eqTime
    }

    private fun computeMidDay(jd: Double, dayFraction: Double): Double {
        val (_, eqTime) = sunPosition(jd + dayFraction)
        return fixHour(12.0 - eqTime)
    }

    private fun computeSunAngleTime(
        jd: Double,
        angle: Double,
        dayFraction: Double,
        latitude: Double,
        ccw: Boolean
    ): Double {
        val (decl, _) = sunPosition(jd + dayFraction)
        val noon = computeMidDay(jd, dayFraction)
        val cosVal = (-sinDeg(angle) - sinDeg(decl) * sinDeg(latitude)) /
            (cosDeg(decl) * cosDeg(latitude))
        val clamped = cosVal.coerceIn(-0.9999, 0.9999)
        val t = acosDeg(clamped) / 15.0
        return noon + if (ccw) -t else t
    }

    private fun computeAsrTime(
        jd: Double,
        factor: Double,
        dayFraction: Double,
        latitude: Double
    ): Double {
        val (decl, _) = sunPosition(jd + dayFraction)
        val angle = -acotDeg(factor + tanDeg(abs(latitude - decl)))
        return computeSunAngleTime(jd, angle, dayFraction, latitude, ccw = false)
    }

    private fun clampDay(minutes: Int): Int = ((minutes % 1440) + 1440) % 1440
    private fun fixAngle(a: Double): Double = a - 360.0 * floor(a / 360.0)
    private fun fixHour(h: Double): Double = h - 24.0 * floor(h / 24.0)
    private fun sinDeg(d: Double): Double = sin(d * DEG_TO_RAD)
    private fun cosDeg(d: Double): Double = cos(d * DEG_TO_RAD)
    private fun tanDeg(d: Double): Double = tan(d * DEG_TO_RAD)
    private fun asinDeg(x: Double): Double = asin(x.coerceIn(-1.0, 1.0)) * RAD_TO_DEG
    private fun acosDeg(x: Double): Double = acos(x.coerceIn(-1.0, 1.0)) * RAD_TO_DEG
    private fun atan2Deg(y: Double, x: Double): Double = atan2(y, x) * RAD_TO_DEG
    private fun acotDeg(x: Double): Double = atan(1.0 / x) * RAD_TO_DEG
}
