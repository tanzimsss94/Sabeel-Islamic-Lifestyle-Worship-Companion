package com.example.ui.viewmodel

import android.app.Application
import android.content.Context
import android.location.LocationManager
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.AyatCorpus
import com.example.data.HadithCorpus
import com.example.data.QuotesAndAdhkarCorpus
import com.example.data.SabeelRepository
import com.example.domain.AppLanguage
import com.example.domain.AppSettings
import com.example.domain.BackupErrorCode
import com.example.domain.BackupValidationResult
import com.example.domain.CityPreset
import com.example.domain.DailyLog
import com.example.domain.DailyPrayerSchedule
import com.example.domain.DailyProgressSummary
import com.example.domain.FavoriteRecord
import com.example.domain.FavoriteType
import com.example.domain.HijriCalendarEngine
import com.example.domain.HijriDate
import com.example.domain.I18n
import com.example.domain.PrayerEntry
import com.example.domain.PrayerKey
import com.example.domain.ProgressAndStreakEngine
import com.example.domain.QadaKey
import com.example.domain.QadaState
import com.example.domain.QuranLog
import com.example.domain.ReflectionMood
import com.example.domain.StreakSummary
import com.example.notifications.InAppReminderBanner
import com.example.notifications.ReminderScheduler
import com.example.widget.SabeelPrayerWidgetProvider
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import java.time.LocalDate
import java.time.LocalTime
import java.util.TimeZone

data class ToastMessage(
    val text: String,
    val isError: Boolean = false
)

data class SabeelUiState(
    val isLoaded: Boolean = false,
    val today: LocalDate = LocalDate.now(),
    val settings: AppSettings = AppSettings(),
    val dailyLogs: Map<String, DailyLog> = emptyMap(),
    val quranLogs: Map<String, QuranLog> = emptyMap(),
    val qadaState: QadaState = QadaState(),
    val favorites: List<FavoriteRecord> = emptyList(),
    val todayLog: DailyLog = DailyLog(LocalDate.now().toString()),
    val todayProgress: DailyProgressSummary = ProgressAndStreakEngine.calculateDailyProgress(
        null,
        QuotesAndAdhkarCorpus.morningAdhkar,
        QuotesAndAdhkarCorpus.eveningAdhkar,
        QuotesAndAdhkarCorpus.afterPrayerAdhkar
    ),
    val streakSummary: StreakSummary = StreakSummary(0, 0, 0),
    val todaySchedule: DailyPrayerSchedule = com.example.domain.PrayerTimeCalculator.calculate(LocalDate.now(), AppSettings()),
    val hijriDate: HijriDate = HijriCalendarEngine.fromGregorian(LocalDate.now(), 0),
    val activeBanner: InAppReminderBanner? = null,
    val toast: ToastMessage? = null,
    val storageError: String? = null
)

class SabeelViewModel(application: Application) : AndroidViewModel(application) {

    private val repository = SabeelRepository(application)

    private val optimisticLogs = MutableStateFlow<Map<String, DailyLog>>(emptyMap())
    private val optimisticSettings = MutableStateFlow<AppSettings?>(null)
    private val toastFlow = MutableStateFlow<ToastMessage?>(null)
    private val storageErrorFlow = MutableStateFlow<String?>(null)
    private val dismissedBannerIds = MutableStateFlow<Set<String>>(emptySet())
    private val dataLoaded = MutableStateFlow(false)

    private var dailySaveJob: Job? = null
    private var settingsSaveJob: Job? = null
    private var toastClearJob: Job? = null

    val uiState: StateFlow<SabeelUiState> = combine(
        repository.settingsFlow,
        repository.dailyLogsFlow,
        repository.quranLogsFlow,
        repository.qadaStateFlow,
        repository.favoritesFlow
    ) { storedSettings, storedLogs, quranLogs, qadaState, favorites ->
        dataLoaded.value = true
        CoreDataSnapshot(storedSettings, storedLogs, quranLogs, qadaState, favorites)
    }.combine(
        combine(
            optimisticSettings,
            optimisticLogs,
            toastFlow,
            storageErrorFlow,
            dismissedBannerIds
        ) { optSettings, optLogs, toast, err, dismissed ->
            OverlaySnapshot(optSettings, optLogs, toast, err, dismissed)
        }
    ) { core, overlay ->
        val today = LocalDate.now()
        val todayKey = today.toString()
        val settings = overlay.optSettings ?: core.settings
        val mergedLogs = core.dailyLogs + overlay.optLogs
        val todayLog = mergedLogs[todayKey] ?: DailyLog(dateKey = todayKey)
        val schedule = com.example.domain.PrayerTimeCalculator.calculate(today, settings)
        val hijri = HijriCalendarEngine.fromGregorian(today, settings.hijriAdjustmentDays)
        val progress = ProgressAndStreakEngine.calculateDailyProgress(
            log = todayLog,
            morningAdhkar = QuotesAndAdhkarCorpus.morningAdhkar,
            eveningAdhkar = QuotesAndAdhkarCorpus.eveningAdhkar,
            afterPrayerAdhkar = QuotesAndAdhkarCorpus.afterPrayerAdhkar
        )
        val streaks = ProgressAndStreakEngine.calculateStreaks(mergedLogs, today)
        val now = LocalTime.now()
        val nowMinutes = now.hour * 60 + now.minute
        val banner = ReminderScheduler.evaluateInAppBanner(schedule, settings, nowMinutes, overlay.dismissed)

        SabeelUiState(
            isLoaded = dataLoaded.value,
            today = today,
            settings = settings,
            dailyLogs = mergedLogs,
            quranLogs = core.quranLogs,
            qadaState = core.qadaState,
            favorites = core.favorites,
            todayLog = todayLog,
            todayProgress = progress,
            streakSummary = streaks,
            todaySchedule = schedule,
            hijriDate = hijri,
            activeBanner = banner,
            toast = overlay.toast,
            storageError = overlay.err
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = SabeelUiState()
    )

    private data class CoreDataSnapshot(
        val settings: AppSettings,
        val dailyLogs: Map<String, DailyLog>,
        val quranLogs: Map<String, QuranLog>,
        val qadaState: QadaState,
        val favorites: List<FavoriteRecord>
    )

    private data class OverlaySnapshot(
        val optSettings: AppSettings?,
        val optLogs: Map<String, DailyLog>,
        val toast: ToastMessage?,
        val err: String?,
        val dismissed: Set<String>
    )

    fun showToast(message: String, isError: Boolean = false) {
        toastFlow.value = ToastMessage(message, isError)
        toastClearJob?.cancel()
        toastClearJob = viewModelScope.launch {
            delay(2800)
            toastFlow.value = null
        }
    }

    fun dismissStorageError() {
        storageErrorFlow.value = null
    }

    fun dismissBanner(bannerId: String) {
        dismissedBannerIds.value = dismissedBannerIds.value + bannerId
    }

    fun snoozeBanner(banner: InAppReminderBanner) {
        dismissBanner(banner.id)
        val snoozeMin = uiState.value.settings.reminders.snoozeMinutes
        ReminderScheduler.scheduleSnooze(getApplication(), banner.title, banner.subtitle, snoozeMin)
        val lang = uiState.value.settings.language
        val msg = if (lang == AppLanguage.BN) {
            "${com.example.domain.Formatters.formatNumber(snoozeMin, lang)} মিনিটের জন্য স্নুজ করা হয়েছে"
        } else {
            "Snoozed for $snoozeMin min"
        }
        showToast(msg)
    }

    // --- Independent Prayer Toggles (no auto-check between fields!) ---

    fun updatePrayerEntry(
        prayerKey: PrayerKey,
        dateKey: String = uiState.value.today.toString(),
        transform: (PrayerEntry) -> PrayerEntry
    ) {
        mutateDailyLog(dateKey) { log ->
            val current = log.prayer(prayerKey)
            val updated = transform(current)
            log.copy(prayers = log.prayers + (prayerKey to updated))
        }
    }

    // --- Dhikr & Nafl ---

    fun incrementDhikr(dhikrId: String, targetCount: Int) {
        val dateKey = uiState.value.today.toString()
        mutateDailyLog(dateKey) { log ->
            val next = ((log.dhikrCounts[dhikrId] ?: 0) + 1).coerceAtMost(targetCount)
            log.copy(dhikrCounts = log.dhikrCounts + (dhikrId to next))
        }
    }

    fun resetDhikr(dhikrId: String) {
        val dateKey = uiState.value.today.toString()
        mutateDailyLog(dateKey) { log ->
            log.copy(dhikrCounts = log.dhikrCounts + (dhikrId to 0))
        }
    }

    fun toggleNafl(naflId: String) {
        val dateKey = uiState.value.today.toString()
        mutateDailyLog(dateKey) { log ->
            val next = if (naflId in log.naflCompleted) log.naflCompleted - naflId else log.naflCompleted + naflId
            log.copy(naflCompleted = next)
        }
    }

    // --- Good Deed ---

    fun setGoodDeedDone(done: Boolean) {
        mutateDailyLog(uiState.value.today.toString()) { it.copy(goodDeedDone = done) }
    }

    fun setGoodDeedNote(note: String) {
        mutateDailyLog(uiState.value.today.toString()) { it.copy(goodDeedNote = note) }
    }

    fun applyGoodDeedSuggestion(suggestion: String) {
        mutateDailyLog(uiState.value.today.toString()) {
            it.copy(goodDeedDone = true, goodDeedNote = suggestion)
        }
    }

    // --- Tasbih ---

    fun incrementTasbih(): Boolean {
        val currentLog = uiState.value.todayLog
        val nextCount = currentLog.tasbihCount + 1
        mutateDailyLog(uiState.value.today.toString()) { it.copy(tasbihCount = nextCount) }
        return nextCount == currentLog.tasbihTarget
    }

    fun resetTasbih() {
        mutateDailyLog(uiState.value.today.toString()) { it.copy(tasbihCount = 0) }
    }

    fun setTasbihTarget(target: Int) {
        val clamped = target.coerceIn(1, 9999)
        mutateDailyLog(uiState.value.today.toString()) { it.copy(tasbihTarget = clamped, tasbihCount = 0) }
    }

    // --- Ramadan & Nafl Fasting ---

    fun setRamadanFasted(fasted: Boolean) {
        mutateDailyLog(uiState.value.today.toString()) { it.copy(ramadanFasted = fasted) }
    }

    fun setTaraweehDone(done: Boolean) {
        mutateDailyLog(uiState.value.today.toString()) { it.copy(taraweehDone = done) }
    }

    fun setNaflFasted(fasted: Boolean) {
        mutateDailyLog(uiState.value.today.toString()) { it.copy(naflFasted = fasted) }
    }

    // --- Night Soft Reflection ---

    fun setReflection(mood: ReflectionMood, note: String = uiState.value.todayLog.reflectionNote) {
        mutateDailyLog(uiState.value.today.toString()) {
            it.copy(reflectionMood = mood, reflectionNote = note)
        }
    }

    fun setReflectionNote(note: String) {
        mutateDailyLog(uiState.value.today.toString()) { it.copy(reflectionNote = note) }
    }

    // --- Favorites ---

    fun toggleFavorite(id: String, type: FavoriteType) {
        val saved = uiState.value.favorites.any { it.id == id }
        viewModelScope.launch {
            repository.toggleFavorite(id, type, saved).onFailure {
                storageErrorFlow.value = it.localizedMessage ?: "Storage write error"
            }
        }
    }

    // --- Quran Tracker ---

    fun logQuranToday(pagesDelta: Int = 0, versesDelta: Int = 0) {
        val todayKey = uiState.value.today.toString()
        val existing = uiState.value.quranLogs[todayKey] ?: QuranLog(todayKey)
        val updated = existing.copy(
            pagesRead = (existing.pagesRead + pagesDelta).coerceAtLeast(0),
            versesRead = (existing.versesRead + versesDelta).coerceAtLeast(0),
            updatedAtEpochMs = System.currentTimeMillis()
        )
        viewModelScope.launch {
            repository.saveQuranLog(updated).onFailure {
                storageErrorFlow.value = it.localizedMessage ?: "Storage write error"
            }
        }
    }

    fun updateQuranBookmark(surah: Int, ayah: Int) {
        updateSettings { s ->
            s.copy(
                quran = s.quran.copy(
                    bookmarkSurahNumber = surah.coerceIn(1, 114),
                    bookmarkAyahNumber = ayah.coerceIn(1, 286)
                )
            )
        }
    }

    fun updateKhatamGoalDays(days: Int) {
        updateSettings { s ->
            s.copy(
                quran = s.quran.copy(
                    khatamDaysGoal = days.coerceIn(7, 365),
                    khatamStartDate = s.quran.khatamStartDate.ifBlank { uiState.value.today.toString() }
                )
            )
        }
    }

    // --- Qada Tracker ---

    fun adjustQadaCount(key: QadaKey, delta: Int) {
        val current = uiState.value.qadaState
        val todayKey = uiState.value.today.toString()
        val prevCount = current.counts[key] ?: 0
        val nextCount = (prevCount + delta).coerceAtLeast(0)
        val prayedNow = delta < 0 && prevCount > 0
        val completedToday = if (current.lastCompletedDate == todayKey) {
            current.completedToday + if (prayedNow) 1 else 0
        } else {
            if (prayedNow) 1 else 0
        }
        val nextState = current.copy(
            counts = current.counts + (key to nextCount),
            completedToday = completedToday,
            lastCompletedDate = if (prayedNow) todayKey else current.lastCompletedDate
        )
        viewModelScope.launch {
            repository.saveQadaState(nextState).onFailure {
                storageErrorFlow.value = it.localizedMessage ?: "Storage write error"
            }
        }
    }

    fun updateQadaDailyGoal(goal: Int) {
        val nextState = uiState.value.qadaState.copy(dailyGoal = goal.coerceIn(1, 50))
        viewModelScope.launch {
            repository.saveQadaState(nextState).onFailure {
                storageErrorFlow.value = it.localizedMessage ?: "Storage write error"
            }
        }
    }

    // --- Settings & Location ---

    fun updateSettings(immediate: Boolean = false, transform: (AppSettings) -> AppSettings) {
        val next = transform(uiState.value.settings)
        optimisticSettings.value = next
        settingsSaveJob?.cancel()
        settingsSaveJob = viewModelScope.launch {
            if (!immediate) delay(450)
            repository.saveSettings(next)
                .onSuccess {
                    ReminderScheduler.scheduleAllForTodayAndTomorrow(getApplication(), next)
                    SabeelPrayerWidgetProvider.requestUpdate(getApplication())
                }
                .onFailure {
                    storageErrorFlow.value = it.localizedMessage ?: "Settings save failed"
                }
        }
    }

    fun selectCity(city: CityPreset) {
        updateSettings(immediate = true) { s ->
            s.copy(
                cityId = city.id,
                cityNameEn = city.nameEn,
                cityNameBn = city.nameBn,
                latitude = city.latitude,
                longitude = city.longitude,
                timezoneOffsetMinutes = city.timezoneOffsetMinutes,
                calculationMethod = city.defaultMethod,
                asrMadhab = city.defaultMadhab
            )
        }
    }

    @Suppress("MissingPermission")
    fun applyDeviceCoarseLocation(): Boolean {
        val context = getApplication<Application>()
        val lm = context.getSystemService(Context.LOCATION_SERVICE) as? LocationManager ?: return false
        val loc = runCatching {
            lm.getLastKnownLocation(LocationManager.NETWORK_PROVIDER)
                ?: lm.getLastKnownLocation(LocationManager.PASSIVE_PROVIDER)
        }.getOrNull() ?: return false

        val tzMinutes = TimeZone.getDefault().getOffset(System.currentTimeMillis()) / 60_000
        updateSettings(immediate = true) { s ->
            s.copy(
                cityId = "gps",
                cityNameEn = "Current Location",
                cityNameBn = "বর্তমান অবস্থান",
                latitude = loc.latitude,
                longitude = loc.longitude,
                timezoneOffsetMinutes = tzMinutes
            )
        }
        return true
    }

    fun completeOnboarding() {
        updateSettings(immediate = true) { it.copy(onboardingCompleted = true) }
    }

    fun replayOnboarding() {
        updateSettings(immediate = true) { it.copy(onboardingCompleted = false) }
    }

    // --- Backup, Import, CSV, 2-Step Reset ---

    suspend fun generateBackupJson(): Result<String> = repository.exportBackupJson()

    suspend fun generateHistoryCsv(): Result<String> = repository.exportHistoryCsv()

    fun importBackupJson(rawJson: String) {
        viewModelScope.launch {
            val strings = I18n.stringsFor(uiState.value.settings.language)
            when (val res = repository.importBackupJson(rawJson)) {
                is BackupValidationResult.Valid -> {
                    optimisticSettings.value = null
                    optimisticLogs.value = emptyMap()
                    ReminderScheduler.scheduleAllForTodayAndTomorrow(getApplication(), res.data.settings)
                    SabeelPrayerWidgetProvider.requestUpdate(getApplication())
                    showToast(strings.importSuccessToast)
                }
                is BackupValidationResult.Invalid -> {
                    val errText = when (res.errorCode) {
                        BackupErrorCode.INVALID_JSON -> strings.errorInvalidJson
                        BackupErrorCode.UNSUPPORTED_SCHEMA -> strings.errorUnsupportedSchema
                        BackupErrorCode.MISSING_FIELDS -> strings.errorMissingFields
                    }
                    showToast(errText, isError = true)
                }
            }
        }
    }

    fun resetAllData() {
        viewModelScope.launch {
            val strings = I18n.stringsFor(uiState.value.settings.language)
            repository.resetAllData()
                .onSuccess {
                    optimisticLogs.value = emptyMap()
                    optimisticSettings.value = null
                    ReminderScheduler.cancelAll(getApplication())
                    SabeelPrayerWidgetProvider.requestUpdate(getApplication())
                    showToast(strings.resetCompletedToast)
                }
                .onFailure {
                    storageErrorFlow.value = it.localizedMessage ?: "Reset failed"
                }
        }
    }

    // --- Search across notes, dhikr, favorites ---

    data class SearchMatch(
        val id: String,
        val badge: String,
        val title: String,
        val subtitle: String
    )

    fun searchAll(query: String): List<SearchMatch> {
        val q = query.trim().lowercase()
        if (q.isEmpty()) return emptyList()
        val state = uiState.value
        val lang = state.settings.language
        val results = mutableListOf<SearchMatch>()

        // Search daily notes (good deed + reflection)
        state.dailyLogs.values.forEach { log ->
            if (log.goodDeedNote.lowercase().contains(q) || log.reflectionNote.lowercase().contains(q)) {
                val combined = listOf(log.goodDeedNote, log.reflectionNote).filter { it.isNotBlank() }.joinToString(" • ")
                results.add(
                    SearchMatch(
                        id = "log_${log.dateKey}",
                        badge = log.dateKey,
                        title = if (lang == AppLanguage.BN) "দৈনিক নোট" else "Daily Note",
                        subtitle = combined
                    )
                )
            }
        }

        // Search all dhikr
        QuotesAndAdhkarCorpus.allDhikr.forEach { d ->
            val hay = "${d.titleBn} ${d.titleEn} ${d.meaningBn} ${d.meaningEn} ${d.transliteration} ${d.arabic}".lowercase()
            if (hay.contains(q)) {
                results.add(
                    SearchMatch(
                        id = "dhikr_${d.id}",
                        badge = if (lang == AppLanguage.BN) "জিকির" else "Dhikr",
                        title = if (lang == AppLanguage.BN) d.titleBn else d.titleEn,
                        subtitle = if (lang == AppLanguage.BN) d.meaningBn else d.meaningEn
                    )
                )
            }
        }

        // Search saved favorites
        state.favorites.forEach { fav ->
            val textItem = QuotesAndAdhkarCorpus.findReligiousItem(fav.id)
            if (textItem != null) {
                val hay = "${textItem.translationBn} ${textItem.translationEn} ${textItem.referenceBn} ${textItem.referenceEn}".lowercase()
                if (hay.contains(q)) {
                    results.add(
                        SearchMatch(
                            id = "fav_${fav.id}",
                            badge = if (lang == AppLanguage.BN) "ফেভারিট" else "Favorite",
                            title = if (lang == AppLanguage.BN) textItem.referenceBn else textItem.referenceEn,
                            subtitle = if (lang == AppLanguage.BN) textItem.translationBn else textItem.translationEn
                        )
                    )
                }
            }
        }

        return results.distinctBy { it.id }.take(25)
    }

    // --- Debounced ~500ms DailyLog Persistence ---

    private fun mutateDailyLog(dateKey: String, transform: (DailyLog) -> DailyLog) {
        val current = uiState.value.dailyLogs[dateKey] ?: DailyLog(dateKey = dateKey)
        val updated = transform(current)
        optimisticLogs.value = optimisticLogs.value + (dateKey to updated)
        dailySaveJob?.cancel()
        dailySaveJob = viewModelScope.launch {
            delay(500)
            repository.saveDailyLog(updated)
                .onSuccess {
                    SabeelPrayerWidgetProvider.requestUpdate(getApplication())
                }
                .onFailure {
                    storageErrorFlow.value = it.localizedMessage ?: "Could not save daily log"
                }
        }
    }
}
