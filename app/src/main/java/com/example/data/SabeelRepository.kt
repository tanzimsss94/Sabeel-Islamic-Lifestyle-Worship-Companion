package com.example.data

import android.content.Context
import com.example.data.local.EntityMappers.toDomain
import com.example.data.local.EntityMappers.toEntity
import com.example.data.local.SabeelDatabase
import com.example.data.local.SettingsDataStore
import com.example.domain.AppSettings
import com.example.domain.BackupValidationResult
import com.example.domain.BackupValidator
import com.example.domain.DailyLog
import com.example.domain.FavoriteRecord
import com.example.domain.FavoriteType
import com.example.domain.ProgressAndStreakEngine
import com.example.domain.QadaState
import com.example.domain.QuranLog
import com.example.domain.SabeelBackupData
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.withContext

class SabeelRepository(context: Context) {

    private val db = SabeelDatabase.getInstance(context)
    private val dao = db.sabeelDao()
    private val settingsStore = SettingsDataStore(context)

    val settingsFlow: Flow<AppSettings> = settingsStore.settingsFlow

    val dailyLogsFlow: Flow<Map<String, DailyLog>> = dao.observeDailyLogs()
        .map { list -> list.associate { it.dateKey to it.toDomain() } }

    val quranLogsFlow: Flow<Map<String, QuranLog>> = dao.observeQuranLogs()
        .map { list -> list.associate { it.dateKey to it.toDomain() } }

    val qadaStateFlow: Flow<QadaState> = dao.observeQadaState()
        .map { entity -> entity?.toDomain() ?: QadaState() }

    val favoritesFlow: Flow<List<FavoriteRecord>> = dao.observeFavorites()
        .map { list -> list.map { it.toDomain() } }

    suspend fun saveSettings(settings: AppSettings): Result<Unit> = runCatching {
        withContext(Dispatchers.IO) {
            settingsStore.saveSettings(settings)
        }
    }

    suspend fun saveDailyLog(log: DailyLog): Result<Unit> = runCatching {
        withContext(Dispatchers.IO) {
            dao.upsertDailyLog(log.toEntity())
        }
    }

    suspend fun saveQuranLog(log: QuranLog): Result<Unit> = runCatching {
        withContext(Dispatchers.IO) {
            dao.upsertQuranLog(log.toEntity())
        }
    }

    suspend fun saveQadaState(state: QadaState): Result<Unit> = runCatching {
        withContext(Dispatchers.IO) {
            dao.upsertQadaState(state.toEntity())
        }
    }

    suspend fun toggleFavorite(id: String, type: FavoriteType, currentlySaved: Boolean): Result<Unit> = runCatching {
        withContext(Dispatchers.IO) {
            if (currentlySaved) {
                dao.deleteFavorite(id)
            } else {
                dao.upsertFavorite(
                    FavoriteRecord(
                        id = id,
                        type = type,
                        savedAtEpochMs = System.currentTimeMillis()
                    ).toEntity()
                )
            }
        }
    }

    suspend fun exportBackupJson(): Result<String> = runCatching {
        withContext(Dispatchers.IO) {
            val payload = SabeelBackupData(
                schemaVersion = AppSettings.CURRENT_SCHEMA_VERSION,
                exportedAtEpochMs = System.currentTimeMillis(),
                settings = settingsStore.readSettingsOnce(),
                dailyLogs = dao.getAllDailyLogsOnce().map { it.toDomain() },
                quranLogs = dao.getAllQuranLogsOnce().map { it.toDomain() },
                qadaState = dao.getQadaStateOnce()?.toDomain() ?: QadaState(),
                favorites = dao.getAllFavoritesOnce().map { it.toDomain() }
            )
            BackupValidator.serialize(payload)
        }
    }

    suspend fun importBackupJson(rawJson: String): BackupValidationResult {
        val result = BackupValidator.parseAndValidate(rawJson)
        if (result is BackupValidationResult.Valid) {
            withContext(Dispatchers.IO) {
                // Save automatic pre-import backup snapshot before replacing current data
                exportBackupJson().onSuccess { snapshot ->
                    settingsStore.writePreImportAutoBackup(snapshot)
                }

                dao.clearDailyLogs()
                dao.clearQuranLogs()
                dao.clearQadaState()
                dao.clearFavorites()

                dao.upsertDailyLogs(result.data.dailyLogs.map { it.toEntity() })
                dao.upsertQuranLogs(result.data.quranLogs.map { it.toEntity() })
                dao.upsertQadaState(result.data.qadaState.toEntity())
                dao.upsertFavorites(result.data.favorites.map { it.toEntity() })
                settingsStore.saveSettings(result.data.settings)
            }
        }
        return result
    }

    suspend fun exportHistoryCsv(): Result<String> = runCatching {
        withContext(Dispatchers.IO) {
            val logs = dao.getAllDailyLogsOnce().associate { it.dateKey to it.toDomain() }
            ProgressAndStreakEngine.exportHistoryCsv(
                logsByDate = logs,
                morningAdhkar = QuotesAndAdhkarCorpus.morningAdhkar,
                eveningAdhkar = QuotesAndAdhkarCorpus.eveningAdhkar,
                afterPrayerAdhkar = QuotesAndAdhkarCorpus.afterPrayerAdhkar
            )
        }
    }

    suspend fun resetAllData(): Result<Unit> = runCatching {
        withContext(Dispatchers.IO) {
            dao.clearDailyLogs()
            dao.clearQuranLogs()
            dao.clearQadaState()
            dao.clearFavorites()
            settingsStore.clearSettings()
        }
    }
}
