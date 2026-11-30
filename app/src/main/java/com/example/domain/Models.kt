package com.example.domain

enum class AppLanguage(val code: String) {
    BN("bn"),
    EN("en");

    companion object {
        fun fromCode(code: String?): AppLanguage =
            entries.firstOrNull { it.code.equals(code, ignoreCase = true) } ?: BN
    }
}

enum class ThemeMode(val id: String) {
    SYSTEM("system"),
    LIGHT("light"),
    DARK("dark");

    companion object {
        fun fromId(id: String?): ThemeMode =
            entries.firstOrNull { it.id == id } ?: SYSTEM
    }
}

enum class ThemePalette(val id: String) {
    EMERALD("emerald"),
    IVORY("ivory"),
    MIDNIGHT("midnight"),
    SAND("sand"),
    ROSE("rose");

    companion object {
        fun fromId(id: String?): ThemePalette =
            entries.firstOrNull { it.id == id } ?: EMERALD
    }
}

enum class AccentOption(val id: String) {
    EMERALD("emerald"),
    GOLD("gold"),
    SAPPHIRE("sapphire"),
    TERRACOTTA("terracotta"),
    PLUM("plum");

    companion object {
        fun fromId(id: String?): AccentOption =
            entries.firstOrNull { it.id == id } ?: EMERALD
    }
}

enum class PrayerKey(val id: String) {
    FAJR("fajr"),
    DHUHR("dhuhr"),
    ASR("asr"),
    MAGHRIB("maghrib"),
    ISHA("isha");

    companion object {
        fun fromId(id: String?): PrayerKey =
            entries.firstOrNull { it.id == id } ?: FAJR
    }
}

enum class QadaKey(val id: String) {
    FAJR("fajr"),
    DHUHR("dhuhr"),
    ASR("asr"),
    MAGHRIB("maghrib"),
    ISHA("isha"),
    WITR("witr");

    companion object {
        fun fromId(id: String?): QadaKey =
            entries.firstOrNull { it.id == id } ?: FAJR
    }
}

enum class PrayerCalculationMethod(
    val id: String,
    val fajrAngle: Double,
    val ishaAngle: Double,
    val ishaMinutesAfterMaghrib: Int? = null
) {
    KARACHI("karachi", 18.0, 18.0),
    MWL("mwl", 18.0, 17.0),
    UMM_AL_QURA("umm_al_qura", 18.5, 0.0, 90),
    ISNA("isna", 15.0, 15.0),
    EGYPTIAN("egyptian", 19.5, 17.5);

    companion object {
        fun fromId(id: String?): PrayerCalculationMethod =
            entries.firstOrNull { it.id == id } ?: KARACHI
    }
}

enum class AsrMadhab(val id: String, val shadowFactor: Int) {
    HANAFI("hanafi", 2),
    SHAFII("shafii", 1);

    companion object {
        fun fromId(id: String?): AsrMadhab =
            entries.firstOrNull { it.id == id } ?: HANAFI
    }
}

enum class ReflectionMood(val id: String) {
    ALHAMDULILLAH("alhamdulillah"),
    OKAY("okay"),
    HARD("hard");

    companion object {
        fun fromId(id: String?): ReflectionMood? =
            entries.firstOrNull { it.id == id }
    }
}

enum class AmalCategory(val id: String) {
    MORNING("morning"),
    EVENING("evening"),
    AFTER_PRAYER("after_prayer"),
    NAFL("nafl")
}

enum class FavoriteType(val id: String) {
    AYAH("ayah"),
    HADITH("hadith"),
    QUOTE("quote"),
    DHIKR("dhikr");

    companion object {
        fun fromId(id: String?): FavoriteType =
            entries.firstOrNull { it.id == id } ?: AYAH
    }
}

data class PrayerEntry(
    val fard: Boolean = false,
    val sunnahBefore: Boolean = false,
    val sunnahAfter: Boolean = false,
    val jamaat: Boolean = false,
    val witr: Boolean = false,
    val qada: Boolean = false,
    val postDhikr: Boolean = false
) {
    fun hasAnySunnahMuakkadah(prayer: PrayerKey): Boolean = when (prayer) {
        PrayerKey.FAJR -> sunnahBefore
        PrayerKey.DHUHR -> sunnahBefore && sunnahAfter
        PrayerKey.ASR -> sunnahBefore
        PrayerKey.MAGHRIB -> sunnahAfter
        PrayerKey.ISHA -> sunnahAfter
    }
}

data class DailyLog(
    val dateKey: String, // yyyy-MM-dd
    val prayers: Map<PrayerKey, PrayerEntry> = PrayerKey.entries.associateWith { PrayerEntry() },
    val dhikrCounts: Map<String, Int> = emptyMap(),
    val naflCompleted: Set<String> = emptySet(),
    val goodDeedDone: Boolean = false,
    val goodDeedNote: String = "",
    val tasbihCount: Int = 0,
    val tasbihTarget: Int = 33,
    val ramadanFasted: Boolean = false,
    val taraweehDone: Boolean = false,
    val naflFasted: Boolean = false,
    val reflectionMood: ReflectionMood? = null,
    val reflectionNote: String = ""
) {
    fun prayer(key: PrayerKey): PrayerEntry = prayers[key] ?: PrayerEntry()
}

data class QuranLog(
    val dateKey: String,
    val pagesRead: Int = 0,
    val versesRead: Int = 0,
    val updatedAtEpochMs: Long = 0L
)

data class QadaState(
    val counts: Map<QadaKey, Int> = QadaKey.entries.associateWith { 0 },
    val dailyGoal: Int = 5,
    val completedToday: Int = 0,
    val lastCompletedDate: String = ""
) {
    val totalPending: Int get() = counts.values.sum()
}

data class FavoriteRecord(
    val id: String,
    val type: FavoriteType,
    val savedAtEpochMs: Long
)

data class CityPreset(
    val id: String,
    val nameEn: String,
    val nameBn: String,
    val countryEn: String,
    val countryBn: String,
    val latitude: Double,
    val longitude: Double,
    val timezoneOffsetMinutes: Int,
    val defaultMethod: PrayerCalculationMethod = PrayerCalculationMethod.KARACHI,
    val defaultMadhab: AsrMadhab = AsrMadhab.HANAFI
)

data class ManualPrayerTimes(
    val fajrMinutes: Int = 4 * 60 + 45,
    val sunriseMinutes: Int = 6 * 60 + 5,
    val dhuhrMinutes: Int = 12 * 60 + 10,
    val asrMinutes: Int = 16 * 60 + 15,
    val maghribMinutes: Int = 18 * 60 + 5,
    val ishaMinutes: Int = 19 * 60 + 25
)

data class ReminderSettings(
    val enabled: Boolean = true,
    val beforePrayerMinutes: Int = 10,
    val prayerEnabled: Map<PrayerKey, Boolean> = PrayerKey.entries.associateWith { true },
    val snoozeMinutes: Int = 10,
    val quietHoursEnabled: Boolean = false,
    val quietStartMinutes: Int = 22 * 60 + 30,
    val quietEndMinutes: Int = 4 * 60 + 0,
    val morningAdhkarEnabled: Boolean = true,
    val eveningAdhkarEnabled: Boolean = true,
    val witrReminderEnabled: Boolean = true,
    val dailyAmalReminderEnabled: Boolean = false
)

data class JamaatSettings(
    val globalEnabled: Boolean = true,
    val perPrayerEnabled: Map<PrayerKey, Boolean> = PrayerKey.entries.associateWith { true },
    val weeklyGoal: Int = 21
)

data class QuranSettings(
    val khatamDaysGoal: Int = 30,
    val khatamStartDate: String = "",
    val bookmarkSurahNumber: Int = 1,
    val bookmarkAyahNumber: Int = 1,
    val totalPagesGoal: Int = 604
)

data class AppSettings(
    val schemaVersion: Int = CURRENT_SCHEMA_VERSION,
    val onboardingCompleted: Boolean = false,
    val language: AppLanguage = AppLanguage.BN,
    val themeMode: ThemeMode = ThemeMode.SYSTEM,
    val themePalette: ThemePalette = ThemePalette.EMERALD,
    val accentOption: AccentOption = AccentOption.EMERALD,
    val hapticEnabled: Boolean = true,
    val showTransliteration: Boolean = true,
    val cityId: String = "dhaka",
    val cityNameEn: String = "Dhaka",
    val cityNameBn: String = "ঢাকা",
    val latitude: Double = 23.8103,
    val longitude: Double = 90.4125,
    val timezoneOffsetMinutes: Int = 360,
    val calculationMethod: PrayerCalculationMethod = PrayerCalculationMethod.KARACHI,
    val asrMadhab: AsrMadhab = AsrMadhab.HANAFI,
    val prayerAdjustments: Map<PrayerKey, Int> = PrayerKey.entries.associateWith { 0 },
    val manualMode: Boolean = false,
    val manualTimes: ManualPrayerTimes = ManualPrayerTimes(),
    val hijriAdjustmentDays: Int = 0,
    val customNaflTitle: String = "",
    val jamaat: JamaatSettings = JamaatSettings(),
    val reminders: ReminderSettings = ReminderSettings(),
    val quran: QuranSettings = QuranSettings(),
    val reducedMotionOverride: Boolean = false
) {
    companion object {
        const val CURRENT_SCHEMA_VERSION = 2
    }
}

data class DailyProgressSummary(
    val completedCore: Int,
    val totalCore: Int,
    val percent: Int,
    val fardCount: Int,
    val sunnahCount: Int,
    val jamaatCount: Int,
    val witrDone: Boolean,
    val morningDhikrDone: Boolean,
    val eveningDhikrDone: Boolean,
    val afterPrayerDhikrDone: Boolean,
    val goodDeedDone: Boolean,
    val naflBonusCount: Int
)

data class StreakSummary(
    val currentStreak: Int,
    val bestStreak: Int,
    val totalPerfectFardDays: Int
)

data class ReligiousTextItem(
    val id: String,
    val type: FavoriteType,
    val arabic: String,
    val transliteration: String,
    val translationEn: String,
    val translationBn: String,
    val referenceEn: String,
    val referenceBn: String
)

data class DhikrItem(
    val id: String,
    val category: AmalCategory,
    val titleEn: String,
    val titleBn: String,
    val arabic: String,
    val transliteration: String,
    val meaningEn: String,
    val meaningBn: String,
    val referenceEn: String,
    val referenceBn: String,
    val targetCount: Int
)

data class NaflItem(
    val id: String,
    val titleEn: String,
    val titleBn: String,
    val subtitleEn: String,
    val subtitleBn: String,
    val referenceEn: String,
    val referenceBn: String,
    val isCustom: Boolean = false
)
