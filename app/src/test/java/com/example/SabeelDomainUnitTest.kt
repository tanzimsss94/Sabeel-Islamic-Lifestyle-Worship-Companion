package com.example

import com.example.data.AyatCorpus
import com.example.data.HadithCorpus
import com.example.data.QuotesAndAdhkarCorpus
import com.example.domain.AppLanguage
import com.example.domain.AppSettings
import com.example.domain.AsrMadhab
import com.example.domain.BackupErrorCode
import com.example.domain.BackupValidationResult
import com.example.domain.BackupValidator
import com.example.domain.DailyLog
import com.example.domain.FavoriteRecord
import com.example.domain.FavoriteType
import com.example.domain.Formatters
import com.example.domain.HijriCalendarEngine
import com.example.domain.ManualPrayerTimes
import com.example.domain.PrayerCalculationMethod
import com.example.domain.PrayerEntry
import com.example.domain.PrayerKey
import com.example.domain.PrayerTimeCalculator
import com.example.domain.ProgressAndStreakEngine
import com.example.domain.QadaKey
import com.example.domain.QadaState
import com.example.domain.QuranLog
import com.example.domain.ReflectionMood
import com.example.domain.ReminderSettings
import com.example.domain.SabeelBackupData
import com.example.notifications.ReminderScheduler
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import java.time.LocalDate

class SabeelDomainUnitTest {

    private val morning = QuotesAndAdhkarCorpus.morningAdhkar
    private val evening = QuotesAndAdhkarCorpus.eveningAdhkar
    private val afterPrayer = QuotesAndAdhkarCorpus.afterPrayerAdhkar

    @Test
    fun `01 new user empty log shows zero progress and zero bonus`() {
        val summary = ProgressAndStreakEngine.calculateDailyProgress(null, morning, evening, afterPrayer)
        assertEquals(0, summary.completedCore)
        assertEquals(20, summary.totalCore)
        assertEquals(0, summary.percent)
        assertEquals(0, summary.naflBonusCount)
    }

    @Test
    fun `02 all 20 core items yield exactly 100 percent`() {
        val fullPrayers = mapOf(
            PrayerKey.FAJR to PrayerEntry(fard = true, sunnahBefore = true, jamaat = true),
            PrayerKey.DHUHR to PrayerEntry(fard = true, sunnahBefore = true, sunnahAfter = true, jamaat = true),
            PrayerKey.ASR to PrayerEntry(fard = true, sunnahBefore = true, jamaat = true),
            PrayerKey.MAGHRIB to PrayerEntry(fard = true, sunnahAfter = true, jamaat = true),
            PrayerKey.ISHA to PrayerEntry(fard = true, sunnahAfter = true, jamaat = true, witr = true)
        )
        val allDhikrCounts = (morning + evening + afterPrayer).associate { it.id to it.targetCount }
        val log = DailyLog(
            dateKey = "2026-11-30",
            prayers = fullPrayers,
            dhikrCounts = allDhikrCounts,
            goodDeedDone = true
        )
        val summary = ProgressAndStreakEngine.calculateDailyProgress(log, morning, evening, afterPrayer)
        assertEquals(20, summary.completedCore)
        assertEquals(100, summary.percent)
        assertEquals(5, summary.fardCount)
        assertEquals(5, summary.sunnahCount)
        assertEquals(5, summary.jamaatCount)
        assertTrue(summary.witrDone)
        assertTrue(summary.morningDhikrDone)
        assertTrue(summary.eveningDhikrDone)
        assertTrue(summary.afterPrayerDhikrDone)
        assertTrue(summary.goodDeedDone)
    }

    @Test
    fun `03 nafl acts are tracked as separate bonus and never affect core percentage`() {
        val log = DailyLog(
            dateKey = "2026-11-30",
            naflCompleted = setOf("nafl_tahajjud", "nafl_duha", "nafl_sadaqah"),
            naflFasted = true
        )
        val summary = ProgressAndStreakEngine.calculateDailyProgress(log, morning, evening, afterPrayer)
        assertEquals(0, summary.completedCore)
        assertEquals(0, summary.percent)
        assertEquals(4, summary.naflBonusCount)
    }

    @Test
    fun `04 empty history yields zero current and best streak`() {
        val streak = ProgressAndStreakEngine.calculateStreaks(emptyMap(), LocalDate.of(2026, 11, 30))
        assertEquals(0, streak.currentStreak)
        assertEquals(0, streak.bestStreak)
        assertEquals(0, streak.totalPerfectFardDays)
    }

    @Test
    fun `05 streak counts consecutive 5 of 5 fard days and preserves streak before today finishes`() {
        val today = LocalDate.of(2026, 11, 30)
        val perfectPrayers = PrayerKey.entries.associateWith { PrayerEntry(fard = true) }
        val logs = mapOf(
            today.minusDays(3).toString() to DailyLog(today.minusDays(3).toString(), prayers = perfectPrayers),
            today.minusDays(2).toString() to DailyLog(today.minusDays(2).toString(), prayers = perfectPrayers),
            today.minusDays(1).toString() to DailyLog(today.minusDays(1).toString(), prayers = perfectPrayers)
        )
        val streak = ProgressAndStreakEngine.calculateStreaks(logs, today)
        assertEquals(3, streak.currentStreak)
        assertEquals(3, streak.bestStreak)
        assertEquals(3, streak.totalPerfectFardDays)
    }

    @Test
    fun `06 gap breaks current streak while preserving historical best streak`() {
        val today = LocalDate.of(2026, 11, 30)
        val perfectPrayers = PrayerKey.entries.associateWith { PrayerEntry(fard = true) }
        val logs = mapOf(
            today.minusDays(10).toString() to DailyLog(today.minusDays(10).toString(), prayers = perfectPrayers),
            today.minusDays(9).toString() to DailyLog(today.minusDays(9).toString(), prayers = perfectPrayers),
            today.minusDays(8).toString() to DailyLog(today.minusDays(8).toString(), prayers = perfectPrayers),
            today.minusDays(7).toString() to DailyLog(today.minusDays(7).toString(), prayers = perfectPrayers),
            today.toString() to DailyLog(today.toString(), prayers = perfectPrayers)
        )
        val streak = ProgressAndStreakEngine.calculateStreaks(logs, today)
        assertEquals(1, streak.currentStreak)
        assertEquals(4, streak.bestStreak)
        assertEquals(5, streak.totalPerfectFardDays)
    }

    @Test
    fun `07 bengali number and countdown formatters convert digits accurately`() {
        assertEquals("২০২৬", Formatters.formatNumber(2026, AppLanguage.BN))
        assertEquals("2026", Formatters.formatNumber(2026, AppLanguage.EN))
        assertEquals("০১:০৫:০৯", Formatters.formatCountdown(3909L, AppLanguage.BN))
        assertEquals("৭৫%", Formatters.formatPercent(75, AppLanguage.BN))
    }

    @Test
    fun `08 dhaka karachi prayer times maintain strict chronological order`() {
        val schedule = PrayerTimeCalculator.calculate(
            date = LocalDate.of(2026, 11, 30),
            latitude = 23.8103,
            longitude = 90.4125,
            timezoneOffsetMinutes = 360,
            method = PrayerCalculationMethod.KARACHI,
            madhab = AsrMadhab.HANAFI
        )
        assertTrue("Fajr < Sunrise", schedule.fajr < schedule.sunrise)
        assertTrue("Sunrise < Ishraq", schedule.sunrise < schedule.ishraq)
        assertTrue("Ishraq < Dhuhr", schedule.ishraq < schedule.dhuhr)
        assertTrue("Dhuhr < Asr", schedule.dhuhr < schedule.asr)
        assertTrue("Asr < Maghrib", schedule.asr < schedule.maghrib)
        assertTrue("Maghrib < Isha", schedule.maghrib < schedule.isha)
        assertEquals(schedule.sunrise + 15, schedule.ishraq)
    }

    @Test
    fun `09 hanafi asr time is strictly later than shafii asr time`() {
        val date = LocalDate.of(2026, 6, 15)
        val hanafi = PrayerTimeCalculator.calculate(
            date, 23.8103, 90.4125, 360, PrayerCalculationMethod.KARACHI, AsrMadhab.HANAFI
        )
        val shafii = PrayerTimeCalculator.calculate(
            date, 23.8103, 90.4125, 360, PrayerCalculationMethod.KARACHI, AsrMadhab.SHAFII
        )
        assertTrue("Hanafi Asr (${hanafi.asr}) > Shafi'i Asr (${shafii.asr})", hanafi.asr > shafii.asr)
    }

    @Test
    fun `10 prayer adjustments and manual mode apply accurately`() {
        val date = LocalDate.of(2026, 11, 30)
        val base = PrayerTimeCalculator.calculate(date, 23.8103, 90.4125, 360, PrayerCalculationMethod.KARACHI, AsrMadhab.HANAFI)
        val adjusted = PrayerTimeCalculator.calculate(
            date, 23.8103, 90.4125, 360, PrayerCalculationMethod.KARACHI, AsrMadhab.HANAFI,
            adjustments = mapOf(PrayerKey.FAJR to 5, PrayerKey.MAGHRIB to -3)
        )
        assertEquals(base.fajr + 5, adjusted.fajr)
        assertEquals(base.maghrib - 3, adjusted.maghrib)

        val manual = PrayerTimeCalculator.calculate(
            date, 23.8103, 90.4125, 360, PrayerCalculationMethod.KARACHI, AsrMadhab.HANAFI,
            manualMode = true,
            manualTimes = ManualPrayerTimes(fajrMinutes = 300, dhuhrMinutes = 730)
        )
        assertEquals(300, manual.fajr)
        assertEquals(730, manual.dhuhr)
    }

    @Test
    fun `11 makruh windows and next prayer rollover after isha work accurately`() {
        val schedule = PrayerTimeCalculator.calculate(
            date = LocalDate.of(2026, 11, 30),
            latitude = 23.8103,
            longitude = 90.4125,
            timezoneOffsetMinutes = 360,
            method = PrayerCalculationMethod.KARACHI,
            madhab = AsrMadhab.HANAFI
        )
        assertNotNull(schedule.activeMakruhWindow(schedule.sunrise + 5))
        assertNull(schedule.activeMakruhWindow(schedule.asr + 10))

        val afterIshaSec = (schedule.isha + 30) * 60L
        val next = PrayerTimeCalculator.nextPrayer(schedule, afterIshaSec)
        assertEquals(PrayerKey.FAJR, next.prayer)
        assertTrue(next.isTomorrow)
        assertTrue(next.remainingSeconds > 0)
    }

    @Test
    fun `12 hijri conversion bengali month names and plus minus 1 day adjustment work`() {
        val date = LocalDate.of(2026, 11, 30)
        val h0 = HijriCalendarEngine.fromGregorian(date, 0)
        val hPlus1 = HijriCalendarEngine.fromGregorian(date, 1)
        assertTrue(h0.month in 1..12)
        assertTrue(h0.day in 1..30)
        assertTrue(h0.year >= 1447)
        assertTrue(hPlus1.day != h0.day || hPlus1.month != h0.month)
        assertEquals("মুহাররম", HijriCalendarEngine.monthName(1, AppLanguage.BN))
        assertEquals("রমজান", HijriCalendarEngine.monthName(9, AppLanguage.BN))
        assertEquals("জিলহজ", HijriCalendarEngine.monthName(12, AppLanguage.BN))
    }

    @Test
    fun `13 backup json round trip validates and preserves all data`() {
        val backup = SabeelBackupData(
            schemaVersion = AppSettings.CURRENT_SCHEMA_VERSION,
            exportedAtEpochMs = 1_700_000_000_000L,
            settings = AppSettings(
                language = AppLanguage.EN,
                asrMadhab = AsrMadhab.SHAFII,
                hijriAdjustmentDays = -1,
                onboardingCompleted = true
            ),
            dailyLogs = listOf(
                DailyLog(
                    dateKey = "2026-11-30",
                    goodDeedDone = true,
                    goodDeedNote = "Helped family",
                    tasbihCount = 33,
                    tasbihTarget = 33,
                    reflectionMood = ReflectionMood.ALHAMDULILLAH
                )
            ),
            quranLogs = listOf(QuranLog("2026-11-30", pagesRead = 4, versesRead = 48, updatedAtEpochMs = 100L)),
            qadaState = QadaState(counts = mapOf(QadaKey.FAJR to 3, QadaKey.ISHA to 2), dailyGoal = 4),
            favorites = listOf(FavoriteRecord("ayah_01", FavoriteType.AYAH, 999L))
        )
        val json = BackupValidator.serialize(backup)
        val parsed = BackupValidator.parseAndValidate(json)
        assertTrue(parsed is BackupValidationResult.Valid)
        val data = (parsed as BackupValidationResult.Valid).data
        assertEquals(AppLanguage.EN, data.settings.language)
        assertEquals(AsrMadhab.SHAFII, data.settings.asrMadhab)
        assertEquals(-1, data.settings.hijriAdjustmentDays)
        assertEquals(1, data.dailyLogs.size)
        assertEquals("Helped family", data.dailyLogs.first().goodDeedNote)
        assertEquals(4, data.quranLogs.first().pagesRead)
        assertEquals(3, data.qadaState.counts[QadaKey.FAJR])
        assertEquals("ayah_01", data.favorites.first().id)
    }

    @Test
    fun `14 invalid json and unsupported schema version are rejected cleanly`() {
        val broken = BackupValidator.parseAndValidate("{not-valid-json")
        assertTrue(broken is BackupValidationResult.Invalid)
        assertEquals(BackupErrorCode.INVALID_JSON, (broken as BackupValidationResult.Invalid).errorCode)

        val futureSchema = BackupValidator.parseAndValidate("""{"app":"Sabeel","schemaVersion":99,"settings":{},"dailyLogs":[]}""")
        assertTrue(futureSchema is BackupValidationResult.Invalid)
        assertEquals(BackupErrorCode.UNSUPPORTED_SCHEMA, (futureSchema as BackupValidationResult.Invalid).errorCode)

        val missingLogs = BackupValidator.parseAndValidate("""{"app":"Sabeel","schemaVersion":2,"settings":{}}""")
        assertTrue(missingLogs is BackupValidationResult.Invalid)
        assertEquals(BackupErrorCode.MISSING_FIELDS, (missingLogs as BackupValidationResult.Invalid).errorCode)
    }

    @Test
    fun `15 schema v1 backup migrates automatically to v2 with safe defaults`() {
        val v1Json = """
            {
              "app": "Sabeel",
              "schemaVersion": 1,
              "settings": {
                "language": "bn",
                "onboardingCompleted": true
              },
              "dailyLogs": [
                {
                  "dateKey": "2026-11-29",
                  "goodDeedDone": true
                }
              ]
            }
        """.trimIndent()
        val result = BackupValidator.parseAndValidate(v1Json)
        assertTrue(result is BackupValidationResult.Valid)
        val valid = result as BackupValidationResult.Valid
        assertEquals(1, valid.migratedFromVersion)
        assertEquals(AppSettings.CURRENT_SCHEMA_VERSION, valid.data.schemaVersion)
        assertEquals(AsrMadhab.HANAFI, valid.data.settings.asrMadhab)
        assertEquals(0, valid.data.settings.hijriAdjustmentDays)
        assertEquals(1, valid.data.dailyLogs.size)
    }

    @Test
    fun `16 quiet hours crossing midnight and authentic corpus minimums hold`() {
        val rem = ReminderSettings(
            quietHoursEnabled = true,
            quietStartMinutes = 22 * 60 + 30,
            quietEndMinutes = 4 * 60
        )
        assertTrue(ReminderScheduler.isInQuietHours(23 * 60, rem))
        assertTrue(ReminderScheduler.isInQuietHours(2 * 60, rem))
        assertFalse(ReminderScheduler.isInQuietHours(12 * 60, rem))

        assertTrue(AyatCorpus.items.size >= 30)
        assertTrue(HadithCorpus.items.size >= 30)
        assertTrue(QuotesAndAdhkarCorpus.quotes.size >= 30)
        assertEquals(7, QuotesAndAdhkarCorpus.naflActs.size) // 6 authentic + 1 custom
        assertEquals(5, QuotesAndAdhkarCorpus.goodDeedSuggestionsBn.size)
        assertEquals(5, QuotesAndAdhkarCorpus.goodDeedSuggestionsEn.size)
    }
}
