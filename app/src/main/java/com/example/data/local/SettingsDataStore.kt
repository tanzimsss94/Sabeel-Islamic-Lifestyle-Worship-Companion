package com.example.data.local

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.example.domain.AppSettings
import com.example.domain.BackupValidationResult
import com.example.domain.BackupValidator
import com.example.domain.QadaState
import com.example.domain.SabeelBackupData
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map
import java.io.File
import java.io.IOException

private val Context.sabeelDataStore: DataStore<Preferences> by preferencesDataStore(name = "sabeel_settings")

class SettingsDataStore(private val context: Context) {

    private val settingsJsonKey = stringPreferencesKey("settings_payload_v2")

    val settingsFlow: Flow<AppSettings> = context.sabeelDataStore.data
        .catch { e ->
            if (e is IOException) {
                emit(androidx.datastore.preferences.core.emptyPreferences())
            } else {
                throw e
            }
        }
        .map { prefs ->
            val raw = prefs[settingsJsonKey] ?: return@map AppSettings()
            when (val res = BackupValidator.parseAndValidate(raw)) {
                is BackupValidationResult.Valid -> res.data.settings
                is BackupValidationResult.Invalid -> AppSettings()
            }
        }

    suspend fun readSettingsOnce(): AppSettings = settingsFlow.first()

    suspend fun saveSettings(settings: AppSettings) {
        val wrapper = SabeelBackupData(
            schemaVersion = AppSettings.CURRENT_SCHEMA_VERSION,
            exportedAtEpochMs = System.currentTimeMillis(),
            settings = settings,
            dailyLogs = emptyList(),
            quranLogs = emptyList(),
            qadaState = QadaState(),
            favorites = emptyList()
        )
        val json = BackupValidator.serialize(wrapper)
        context.sabeelDataStore.edit { prefs ->
            prefs[settingsJsonKey] = json
        }
    }

    suspend fun clearSettings() {
        context.sabeelDataStore.edit { prefs ->
            prefs.clear()
        }
    }

    /**
     * Automatically saves a pre-import snapshot on device before overwriting user data.
     */
    fun writePreImportAutoBackup(json: String) {
        val file = File(context.filesDir, "sabeel_pre_import_auto_backup.json")
        file.writeText(json, Charsets.UTF_8)
    }
}
