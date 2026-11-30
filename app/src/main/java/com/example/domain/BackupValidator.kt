package com.example.domain

import com.squareup.moshi.JsonDataException
import com.squareup.moshi.Moshi
import com.squareup.moshi.Types
import java.io.IOException

data class SabeelBackupData(
    val schemaVersion: Int = AppSettings.CURRENT_SCHEMA_VERSION,
    val exportedAtEpochMs: Long,
    val settings: AppSettings,
    val dailyLogs: List<DailyLog>,
    val quranLogs: List<QuranLog>,
    val qadaState: QadaState,
    val favorites: List<FavoriteRecord>
)

sealed class BackupValidationResult {
    data class Valid(
        val data: SabeelBackupData,
        val migratedFromVersion: Int? = null
    ) : BackupValidationResult()

    data class Invalid(val errorCode: BackupErrorCode, val detail: String) : BackupValidationResult()
}

enum class BackupErrorCode {
    INVALID_JSON,
    UNSUPPORTED_SCHEMA,
    MISSING_FIELDS
}

/**
 * Schema-versioned JSON backup serializer, strict validator (zod-style runtime checks),
 * and automatic schema migrator (v1 -> v2). Pure Kotlin + Moshi (100% JVM unit testable).
 */
object BackupValidator {

    private val moshi = Moshi.Builder().build()
    private val mapType = Types.newParameterizedType(Map::class.java, String::class.java, Any::class.java)
    private val mapAdapter = moshi.adapter<Map<String, Any?>>(mapType).indent("  ")

    fun serialize(backup: SabeelBackupData): String {
        val root = linkedMapOf<String, Any?>(
            "app" to "Sabeel",
            "schemaVersion" to backup.schemaVersion,
            "exportedAtEpochMs" to backup.exportedAtEpochMs,
            "settings" to serializeSettings(backup.settings),
            "dailyLogs" to backup.dailyLogs.map { serializeDailyLog(it) },
            "quranLogs" to backup.quranLogs.map { serializeQuranLog(it) },
            "qadaState" to serializeQada(backup.qadaState),
            "favorites" to backup.favorites.map { serializeFavorite(it) }
        )
        return mapAdapter.toJson(root)
    }

    fun parseAndValidate(rawJson: String): BackupValidationResult {
        if (rawJson.isBlank()) {
            return BackupValidationResult.Invalid(BackupErrorCode.INVALID_JSON, "Empty input")
        }
        val root = try {
            mapAdapter.fromJson(rawJson)
        } catch (e: JsonDataException) {
            return BackupValidationResult.Invalid(BackupErrorCode.INVALID_JSON, e.message ?: "Malformed JSON")
        } catch (e: IOException) {
            return BackupValidationResult.Invalid(BackupErrorCode.INVALID_JSON, e.message ?: "IO error")
        } ?: return BackupValidationResult.Invalid(BackupErrorCode.INVALID_JSON, "Null root object")

        val appTag = root["app"] as? String
        if (appTag != null && appTag != "Sabeel") {
            return BackupValidationResult.Invalid(BackupErrorCode.MISSING_FIELDS, "Unknown app marker: $appTag")
        }

        val rawVersion = (root["schemaVersion"] as? Number)?.toInt()
            ?: return BackupValidationResult.Invalid(BackupErrorCode.MISSING_FIELDS, "Missing schemaVersion")

        if (rawVersion < 1 || rawVersion > AppSettings.CURRENT_SCHEMA_VERSION) {
            return BackupValidationResult.Invalid(
                BackupErrorCode.UNSUPPORTED_SCHEMA,
                "Unsupported schemaVersion=$rawVersion"
            )
        }

        val migratedRoot = if (rawVersion < AppSettings.CURRENT_SCHEMA_VERSION) {
            migrateSchemaMap(root, rawVersion)
        } else {
            root
        }

        val settingsMap = migratedRoot["settings"] as? Map<*, *>
            ?: return BackupValidationResult.Invalid(BackupErrorCode.MISSING_FIELDS, "Missing settings object")
        val dailyLogsRaw = migratedRoot["dailyLogs"] as? List<*>
            ?: return BackupValidationResult.Invalid(BackupErrorCode.MISSING_FIELDS, "Missing dailyLogs array")

        val quranLogsRaw = (migratedRoot["quranLogs"] as? List<*>) ?: emptyList<Any>()
        val qadaRaw = migratedRoot["qadaState"] as? Map<*, *>
        val favoritesRaw = (migratedRoot["favorites"] as? List<*>) ?: emptyList<Any>()

        val parsedSettings = parseSettings(settingsMap)
        val parsedDailyLogs = mutableListOf<DailyLog>()
        for (item in dailyLogsRaw) {
            val map = item as? Map<*, *>
                ?: return BackupValidationResult.Invalid(BackupErrorCode.MISSING_FIELDS, "Invalid dailyLog entry")
            val parsed = parseDailyLog(map)
                ?: return BackupValidationResult.Invalid(BackupErrorCode.MISSING_FIELDS, "Invalid dateKey in dailyLog")
            parsedDailyLogs.add(parsed)
        }

        val parsedQuranLogs = quranLogsRaw.mapNotNull { (it as? Map<*, *>)?.let(::parseQuranLog) }
        val parsedQada = qadaRaw?.let(::parseQada) ?: QadaState()
        val parsedFavorites = favoritesRaw.mapNotNull { (it as? Map<*, *>)?.let(::parseFavorite) }
        val exportedAt = (migratedRoot["exportedAtEpochMs"] as? Number)?.toLong() ?: 0L

        return BackupValidationResult.Valid(
            data = SabeelBackupData(
                schemaVersion = AppSettings.CURRENT_SCHEMA_VERSION,
                exportedAtEpochMs = exportedAt,
                settings = parsedSettings.copy(schemaVersion = AppSettings.CURRENT_SCHEMA_VERSION),
                dailyLogs = parsedDailyLogs,
                quranLogs = parsedQuranLogs,
                qadaState = parsedQada,
                favorites = parsedFavorites
            ),
            migratedFromVersion = if (rawVersion < AppSettings.CURRENT_SCHEMA_VERSION) rawVersion else null
        )
    }

    /**
     * Migrates v1 payloads to v2:
     * - Ensures quranLogs, qadaState, favorites exist with safe defaults.
     * - Ensures settings contains asrMadhab="hanafi" and hijriAdjustmentDays=0 if absent.
     */
    fun migrateSchemaMap(raw: Map<String, Any?>, fromVersion: Int): Map<String, Any?> {
        val mutable = raw.toMutableMap()
        if (fromVersion == 1) {
            val existingSettings = (mutable["settings"] as? Map<*, *>)?.toMutableMap() ?: mutableMapOf<Any?, Any?>()
            if (!existingSettings.containsKey("asrMadhab")) {
                existingSettings["asrMadhab"] = AsrMadhab.HANAFI.id
            }
            if (!existingSettings.containsKey("hijriAdjustmentDays")) {
                existingSettings["hijriAdjustmentDays"] = 0
            }
            if (!existingSettings.containsKey("reducedMotionOverride")) {
                existingSettings["reducedMotionOverride"] = false
            }
            mutable["settings"] = existingSettings
            if (!mutable.containsKey("quranLogs")) mutable["quranLogs"] = emptyList<Any>()
            if (!mutable.containsKey("favorites")) mutable["favorites"] = emptyList<Any>()
            mutable["schemaVersion"] = AppSettings.CURRENT_SCHEMA_VERSION
        }
        return mutable
    }

    private fun serializeSettings(s: AppSettings): Map<String, Any?> = linkedMapOf(
        "schemaVersion" to s.schemaVersion,
        "onboardingCompleted" to s.onboardingCompleted,
        "language" to s.language.code,
        "themeMode" to s.themeMode.id,
        "themePalette" to s.themePalette.id,
        "accentOption" to s.accentOption.id,
        "hapticEnabled" to s.hapticEnabled,
        "showTransliteration" to s.showTransliteration,
        "cityId" to s.cityId,
        "cityNameEn" to s.cityNameEn,
        "cityNameBn" to s.cityNameBn,
        "latitude" to s.latitude,
        "longitude" to s.longitude,
        "timezoneOffsetMinutes" to s.timezoneOffsetMinutes,
        "calculationMethod" to s.calculationMethod.id,
        "asrMadhab" to s.asrMadhab.id,
        "prayerAdjustments" to s.prayerAdjustments.mapKeys { it.key.id },
        "manualMode" to s.manualMode,
        "manualTimes" to linkedMapOf(
            "fajrMinutes" to s.manualTimes.fajrMinutes,
            "sunriseMinutes" to s.manualTimes.sunriseMinutes,
            "dhuhrMinutes" to s.manualTimes.dhuhrMinutes,
            "asrMinutes" to s.manualTimes.asrMinutes,
            "maghribMinutes" to s.manualTimes.maghribMinutes,
            "ishaMinutes" to s.manualTimes.ishaMinutes
        ),
        "hijriAdjustmentDays" to s.hijriAdjustmentDays,
        "customNaflTitle" to s.customNaflTitle,
        "jamaat" to linkedMapOf(
            "globalEnabled" to s.jamaat.globalEnabled,
            "perPrayerEnabled" to s.jamaat.perPrayerEnabled.mapKeys { it.key.id },
            "weeklyGoal" to s.jamaat.weeklyGoal
        ),
        "reminders" to linkedMapOf(
            "enabled" to s.reminders.enabled,
            "beforePrayerMinutes" to s.reminders.beforePrayerMinutes,
            "prayerEnabled" to s.reminders.prayerEnabled.mapKeys { it.key.id },
            "snoozeMinutes" to s.reminders.snoozeMinutes,
            "quietHoursEnabled" to s.reminders.quietHoursEnabled,
            "quietStartMinutes" to s.reminders.quietStartMinutes,
            "quietEndMinutes" to s.reminders.quietEndMinutes,
            "morningAdhkarEnabled" to s.reminders.morningAdhkarEnabled,
            "eveningAdhkarEnabled" to s.reminders.eveningAdhkarEnabled,
            "witrReminderEnabled" to s.reminders.witrReminderEnabled,
            "dailyAmalReminderEnabled" to s.reminders.dailyAmalReminderEnabled
        ),
        "quran" to linkedMapOf(
            "khatamDaysGoal" to s.quran.khatamDaysGoal,
            "khatamStartDate" to s.quran.khatamStartDate,
            "bookmarkSurahNumber" to s.quran.bookmarkSurahNumber,
            "bookmarkAyahNumber" to s.quran.bookmarkAyahNumber,
            "totalPagesGoal" to s.quran.totalPagesGoal
        ),
        "reducedMotionOverride" to s.reducedMotionOverride
    )

    private fun parseSettings(m: Map<*, *>): AppSettings {
        val adjMap = (m["prayerAdjustments"] as? Map<*, *>)?.let { raw ->
            PrayerKey.entries.associateWith { key ->
                ((raw[key.id] as? Number)?.toInt() ?: 0).coerceIn(-30, 30)
            }
        } ?: PrayerKey.entries.associateWith { 0 }

        val manualMap = m["manualTimes"] as? Map<*, *>
        val manualTimes = ManualPrayerTimes(
            fajrMinutes = (manualMap?.get("fajrMinutes") as? Number)?.toInt() ?: (4 * 60 + 45),
            sunriseMinutes = (manualMap?.get("sunriseMinutes") as? Number)?.toInt() ?: (6 * 60 + 5),
            dhuhrMinutes = (manualMap?.get("dhuhrMinutes") as? Number)?.toInt() ?: (12 * 60 + 10),
            asrMinutes = (manualMap?.get("asrMinutes") as? Number)?.toInt() ?: (16 * 60 + 15),
            maghribMinutes = (manualMap?.get("maghribMinutes") as? Number)?.toInt() ?: (18 * 60 + 5),
            ishaMinutes = (manualMap?.get("ishaMinutes") as? Number)?.toInt() ?: (19 * 60 + 25)
        )

        val jamaatMap = m["jamaat"] as? Map<*, *>
        val jamaatPerPrayer = (jamaatMap?.get("perPrayerEnabled") as? Map<*, *>)?.let { raw ->
            PrayerKey.entries.associateWith { (raw[it.id] as? Boolean) ?: true }
        } ?: PrayerKey.entries.associateWith { true }
        val jamaat = JamaatSettings(
            globalEnabled = (jamaatMap?.get("globalEnabled") as? Boolean) ?: true,
            perPrayerEnabled = jamaatPerPrayer,
            weeklyGoal = ((jamaatMap?.get("weeklyGoal") as? Number)?.toInt() ?: 21).coerceIn(1, 35)
        )

        val remMap = m["reminders"] as? Map<*, *>
        val remPerPrayer = (remMap?.get("prayerEnabled") as? Map<*, *>)?.let { raw ->
            PrayerKey.entries.associateWith { (raw[it.id] as? Boolean) ?: true }
        } ?: PrayerKey.entries.associateWith { true }
        val reminders = ReminderSettings(
            enabled = (remMap?.get("enabled") as? Boolean) ?: true,
            beforePrayerMinutes = ((remMap?.get("beforePrayerMinutes") as? Number)?.toInt() ?: 10).coerceIn(5, 30),
            prayerEnabled = remPerPrayer,
            snoozeMinutes = ((remMap?.get("snoozeMinutes") as? Number)?.toInt() ?: 10).coerceIn(5, 30),
            quietHoursEnabled = (remMap?.get("quietHoursEnabled") as? Boolean) ?: false,
            quietStartMinutes = (remMap?.get("quietStartMinutes") as? Number)?.toInt() ?: (22 * 60 + 30),
            quietEndMinutes = (remMap?.get("quietEndMinutes") as? Number)?.toInt() ?: (4 * 60),
            morningAdhkarEnabled = (remMap?.get("morningAdhkarEnabled") as? Boolean) ?: true,
            eveningAdhkarEnabled = (remMap?.get("eveningAdhkarEnabled") as? Boolean) ?: true,
            witrReminderEnabled = (remMap?.get("witrReminderEnabled") as? Boolean) ?: true,
            dailyAmalReminderEnabled = (remMap?.get("dailyAmalReminderEnabled") as? Boolean) ?: false
        )

        val quranMap = m["quran"] as? Map<*, *>
        val quran = QuranSettings(
            khatamDaysGoal = ((quranMap?.get("khatamDaysGoal") as? Number)?.toInt() ?: 30).coerceIn(7, 365),
            khatamStartDate = (quranMap?.get("khatamStartDate") as? String) ?: "",
            bookmarkSurahNumber = ((quranMap?.get("bookmarkSurahNumber") as? Number)?.toInt() ?: 1).coerceIn(1, 114),
            bookmarkAyahNumber = ((quranMap?.get("bookmarkAyahNumber") as? Number)?.toInt() ?: 1).coerceIn(1, 286),
            totalPagesGoal = ((quranMap?.get("totalPagesGoal") as? Number)?.toInt() ?: 604).coerceIn(1, 1000)
        )

        return AppSettings(
            schemaVersion = AppSettings.CURRENT_SCHEMA_VERSION,
            onboardingCompleted = (m["onboardingCompleted"] as? Boolean) ?: true,
            language = AppLanguage.fromCode(m["language"] as? String),
            themeMode = ThemeMode.fromId(m["themeMode"] as? String),
            themePalette = ThemePalette.fromId(m["themePalette"] as? String),
            accentOption = AccentOption.fromId(m["accentOption"] as? String),
            hapticEnabled = (m["hapticEnabled"] as? Boolean) ?: true,
            showTransliteration = (m["showTransliteration"] as? Boolean) ?: true,
            cityId = (m["cityId"] as? String) ?: "dhaka",
            cityNameEn = (m["cityNameEn"] as? String) ?: "Dhaka",
            cityNameBn = (m["cityNameBn"] as? String) ?: "ঢাকা",
            latitude = (m["latitude"] as? Number)?.toDouble() ?: 23.8103,
            longitude = (m["longitude"] as? Number)?.toDouble() ?: 90.4125,
            timezoneOffsetMinutes = (m["timezoneOffsetMinutes"] as? Number)?.toInt() ?: 360,
            calculationMethod = PrayerCalculationMethod.fromId(m["calculationMethod"] as? String),
            asrMadhab = AsrMadhab.fromId(m["asrMadhab"] as? String),
            prayerAdjustments = adjMap,
            manualMode = (m["manualMode"] as? Boolean) ?: false,
            manualTimes = manualTimes,
            hijriAdjustmentDays = ((m["hijriAdjustmentDays"] as? Number)?.toInt() ?: 0).coerceIn(-1, 1),
            customNaflTitle = (m["customNaflTitle"] as? String) ?: "",
            jamaat = jamaat,
            reminders = reminders,
            quran = quran,
            reducedMotionOverride = (m["reducedMotionOverride"] as? Boolean) ?: false
        )
    }

    private fun serializeDailyLog(log: DailyLog): Map<String, Any?> = linkedMapOf(
        "dateKey" to log.dateKey,
        "prayers" to log.prayers.mapKeys { it.key.id }.mapValues { (_, e) ->
            linkedMapOf(
                "fard" to e.fard,
                "sunnahBefore" to e.sunnahBefore,
                "sunnahAfter" to e.sunnahAfter,
                "jamaat" to e.jamaat,
                "witr" to e.witr,
                "qada" to e.qada,
                "postDhikr" to e.postDhikr
            )
        },
        "dhikrCounts" to log.dhikrCounts,
        "naflCompleted" to log.naflCompleted.toList(),
        "goodDeedDone" to log.goodDeedDone,
        "goodDeedNote" to log.goodDeedNote,
        "tasbihCount" to log.tasbihCount,
        "tasbihTarget" to log.tasbihTarget,
        "ramadanFasted" to log.ramadanFasted,
        "taraweehDone" to log.taraweehDone,
        "naflFasted" to log.naflFasted,
        "reflectionMood" to log.reflectionMood?.id,
        "reflectionNote" to log.reflectionNote
    )

    private fun parseDailyLog(m: Map<*, *>): DailyLog? {
        val dateKey = (m["dateKey"] as? String)?.takeIf { Regex("^\\d{4}-\\d{2}-\\d{2}$").matches(it) }
            ?: return null
        val prayersRaw = m["prayers"] as? Map<*, *>
        val prayers = PrayerKey.entries.associateWith { key ->
            val pMap = prayersRaw?.get(key.id) as? Map<*, *>
            PrayerEntry(
                fard = (pMap?.get("fard") as? Boolean) ?: false,
                sunnahBefore = (pMap?.get("sunnahBefore") as? Boolean) ?: false,
                sunnahAfter = (pMap?.get("sunnahAfter") as? Boolean) ?: false,
                jamaat = (pMap?.get("jamaat") as? Boolean) ?: false,
                witr = (pMap?.get("witr") as? Boolean) ?: false,
                qada = (pMap?.get("qada") as? Boolean) ?: false,
                postDhikr = (pMap?.get("postDhikr") as? Boolean) ?: false
            )
        }
        val dhikrCounts = (m["dhikrCounts"] as? Map<*, *>)?.entries?.mapNotNull { (k, v) ->
            val id = k as? String ?: return@mapNotNull null
            val cnt = (v as? Number)?.toInt()?.coerceAtLeast(0) ?: return@mapNotNull null
            id to cnt
        }?.toMap() ?: emptyMap()

        val naflCompleted = (m["naflCompleted"] as? List<*>)?.mapNotNull { it as? String }?.toSet() ?: emptySet()

        return DailyLog(
            dateKey = dateKey,
            prayers = prayers,
            dhikrCounts = dhikrCounts,
            naflCompleted = naflCompleted,
            goodDeedDone = (m["goodDeedDone"] as? Boolean) ?: false,
            goodDeedNote = (m["goodDeedNote"] as? String) ?: "",
            tasbihCount = ((m["tasbihCount"] as? Number)?.toInt() ?: 0).coerceAtLeast(0),
            tasbihTarget = ((m["tasbihTarget"] as? Number)?.toInt() ?: 33).coerceIn(1, 9999),
            ramadanFasted = (m["ramadanFasted"] as? Boolean) ?: false,
            taraweehDone = (m["taraweehDone"] as? Boolean) ?: false,
            naflFasted = (m["naflFasted"] as? Boolean) ?: false,
            reflectionMood = ReflectionMood.fromId(m["reflectionMood"] as? String),
            reflectionNote = (m["reflectionNote"] as? String) ?: ""
        )
    }

    private fun serializeQuranLog(q: QuranLog): Map<String, Any?> = linkedMapOf(
        "dateKey" to q.dateKey,
        "pagesRead" to q.pagesRead,
        "versesRead" to q.versesRead,
        "updatedAtEpochMs" to q.updatedAtEpochMs
    )

    private fun parseQuranLog(m: Map<*, *>): QuranLog? {
        val dateKey = (m["dateKey"] as? String)?.takeIf { Regex("^\\d{4}-\\d{2}-\\d{2}$").matches(it) }
            ?: return null
        return QuranLog(
            dateKey = dateKey,
            pagesRead = ((m["pagesRead"] as? Number)?.toInt() ?: 0).coerceAtLeast(0),
            versesRead = ((m["versesRead"] as? Number)?.toInt() ?: 0).coerceAtLeast(0),
            updatedAtEpochMs = (m["updatedAtEpochMs"] as? Number)?.toLong() ?: 0L
        )
    }

    private fun serializeQada(q: QadaState): Map<String, Any?> = linkedMapOf(
        "counts" to q.counts.mapKeys { it.key.id },
        "dailyGoal" to q.dailyGoal,
        "completedToday" to q.completedToday,
        "lastCompletedDate" to q.lastCompletedDate
    )

    private fun parseQada(m: Map<*, *>): QadaState {
        val countsRaw = m["counts"] as? Map<*, *>
        val counts = QadaKey.entries.associateWith { key ->
            ((countsRaw?.get(key.id) as? Number)?.toInt() ?: 0).coerceAtLeast(0)
        }
        return QadaState(
            counts = counts,
            dailyGoal = ((m["dailyGoal"] as? Number)?.toInt() ?: 5).coerceIn(1, 50),
            completedToday = ((m["completedToday"] as? Number)?.toInt() ?: 0).coerceAtLeast(0),
            lastCompletedDate = (m["lastCompletedDate"] as? String) ?: ""
        )
    }

    private fun serializeFavorite(f: FavoriteRecord): Map<String, Any?> = linkedMapOf(
        "id" to f.id,
        "type" to f.type.id,
        "savedAtEpochMs" to f.savedAtEpochMs
    )

    private fun parseFavorite(m: Map<*, *>): FavoriteRecord? {
        val id = (m["id"] as? String)?.takeIf { it.isNotBlank() } ?: return null
        val type = FavoriteType.fromId(m["type"] as? String)
        val savedAt = (m["savedAtEpochMs"] as? Number)?.toLong() ?: 0L
        return FavoriteRecord(id = id, type = type, savedAtEpochMs = savedAt)
    }
}
