package com.example.data.local

import android.content.Context
import androidx.room.Dao
import androidx.room.Database
import androidx.room.Entity
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.PrimaryKey
import androidx.room.Query
import androidx.room.Room
import androidx.room.RoomDatabase
import com.example.domain.DailyLog
import com.example.domain.FavoriteRecord
import com.example.domain.FavoriteType
import com.example.domain.PrayerEntry
import com.example.domain.PrayerKey
import com.example.domain.QadaKey
import com.example.domain.QadaState
import com.example.domain.QuranLog
import com.example.domain.ReflectionMood
import com.squareup.moshi.Moshi
import com.squareup.moshi.Types
import kotlinx.coroutines.flow.Flow

@Entity(tableName = "daily_logs")
data class DailyLogEntity(
    @PrimaryKey val dateKey: String,
    val prayersJson: String,
    val dhikrCountsJson: String,
    val naflCompletedJson: String,
    val goodDeedDone: Boolean,
    val goodDeedNote: String,
    val tasbihCount: Int,
    val tasbihTarget: Int,
    val ramadanFasted: Boolean,
    val taraweehDone: Boolean,
    val naflFasted: Boolean,
    val reflectionMoodId: String?,
    val reflectionNote: String
)

@Entity(tableName = "quran_logs")
data class QuranLogEntity(
    @PrimaryKey val dateKey: String,
    val pagesRead: Int,
    val versesRead: Int,
    val updatedAtEpochMs: Long
)

@Entity(tableName = "qada_state")
data class QadaStateEntity(
    @PrimaryKey val id: Int = 1,
    val countsJson: String,
    val dailyGoal: Int,
    val completedToday: Int,
    val lastCompletedDate: String
)

@Entity(tableName = "favorites")
data class FavoriteEntity(
    @PrimaryKey val id: String,
    val typeId: String,
    val savedAtEpochMs: Long
)

@Dao
interface SabeelDao {
    @Query("SELECT * FROM daily_logs ORDER BY dateKey DESC")
    fun observeDailyLogs(): Flow<List<DailyLogEntity>>

    @Query("SELECT * FROM daily_logs ORDER BY dateKey DESC")
    suspend fun getAllDailyLogsOnce(): List<DailyLogEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertDailyLog(entity: DailyLogEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertDailyLogs(entities: List<DailyLogEntity>)

    @Query("DELETE FROM daily_logs")
    suspend fun clearDailyLogs()

    @Query("SELECT * FROM quran_logs ORDER BY dateKey DESC")
    fun observeQuranLogs(): Flow<List<QuranLogEntity>>

    @Query("SELECT * FROM quran_logs ORDER BY dateKey DESC")
    suspend fun getAllQuranLogsOnce(): List<QuranLogEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertQuranLog(entity: QuranLogEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertQuranLogs(entities: List<QuranLogEntity>)

    @Query("DELETE FROM quran_logs")
    suspend fun clearQuranLogs()

    @Query("SELECT * FROM qada_state WHERE id = 1")
    fun observeQadaState(): Flow<QadaStateEntity?>

    @Query("SELECT * FROM qada_state WHERE id = 1")
    suspend fun getQadaStateOnce(): QadaStateEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertQadaState(entity: QadaStateEntity)

    @Query("DELETE FROM qada_state")
    suspend fun clearQadaState()

    @Query("SELECT * FROM favorites ORDER BY savedAtEpochMs DESC")
    fun observeFavorites(): Flow<List<FavoriteEntity>>

    @Query("SELECT * FROM favorites ORDER BY savedAtEpochMs DESC")
    suspend fun getAllFavoritesOnce(): List<FavoriteEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertFavorite(entity: FavoriteEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertFavorites(entities: List<FavoriteEntity>)

    @Query("DELETE FROM favorites WHERE id = :id")
    suspend fun deleteFavorite(id: String)

    @Query("DELETE FROM favorites")
    suspend fun clearFavorites()
}

@Database(
    entities = [
        DailyLogEntity::class,
        QuranLogEntity::class,
        QadaStateEntity::class,
        FavoriteEntity::class
    ],
    version = 1,
    exportSchema = false
)
abstract class SabeelDatabase : RoomDatabase() {
    abstract fun sabeelDao(): SabeelDao

    companion object {
        @Volatile
        private var INSTANCE: SabeelDatabase? = null

        fun getInstance(context: Context): SabeelDatabase =
            INSTANCE ?: synchronized(this) {
                INSTANCE ?: Room.databaseBuilder(
                    context.applicationContext,
                    SabeelDatabase::class.java,
                    "sabeel_local.db"
                ).build().also { INSTANCE = it }
            }
    }
}

object EntityMappers {
    private val moshi = Moshi.Builder().build()
    private val mapAnyType = Types.newParameterizedType(Map::class.java, String::class.java, Any::class.java)
    private val mapIntType = Types.newParameterizedType(Map::class.java, String::class.java, Int::class.javaObjectType)
    private val listStrType = Types.newParameterizedType(List::class.java, String::class.java)

    private val mapAnyAdapter = moshi.adapter<Map<String, Any?>>(mapAnyType)
    private val mapIntAdapter = moshi.adapter<Map<String, Int>>(mapIntType)
    private val listStrAdapter = moshi.adapter<List<String>>(listStrType)

    fun DailyLog.toEntity(): DailyLogEntity {
        val prayersMap = prayers.mapKeys { it.key.id }.mapValues { (_, e) ->
            mapOf(
                "fard" to e.fard,
                "sunnahBefore" to e.sunnahBefore,
                "sunnahAfter" to e.sunnahAfter,
                "jamaat" to e.jamaat,
                "witr" to e.witr,
                "qada" to e.qada,
                "postDhikr" to e.postDhikr
            )
        }
        return DailyLogEntity(
            dateKey = dateKey,
            prayersJson = mapAnyAdapter.toJson(prayersMap),
            dhikrCountsJson = mapIntAdapter.toJson(dhikrCounts),
            naflCompletedJson = listStrAdapter.toJson(naflCompleted.toList()),
            goodDeedDone = goodDeedDone,
            goodDeedNote = goodDeedNote,
            tasbihCount = tasbihCount,
            tasbihTarget = tasbihTarget,
            ramadanFasted = ramadanFasted,
            taraweehDone = taraweehDone,
            naflFasted = naflFasted,
            reflectionMoodId = reflectionMood?.id,
            reflectionNote = reflectionNote
        )
    }

    fun DailyLogEntity.toDomain(): DailyLog {
        val prayersRaw = runCatching { mapAnyAdapter.fromJson(prayersJson) }.getOrNull()
        val prayers = PrayerKey.entries.associateWith { key ->
            val raw = prayersRaw?.get(key.id) as? Map<*, *>
            PrayerEntry(
                fard = (raw?.get("fard") as? Boolean) ?: false,
                sunnahBefore = (raw?.get("sunnahBefore") as? Boolean) ?: false,
                sunnahAfter = (raw?.get("sunnahAfter") as? Boolean) ?: false,
                jamaat = (raw?.get("jamaat") as? Boolean) ?: false,
                witr = (raw?.get("witr") as? Boolean) ?: false,
                qada = (raw?.get("qada") as? Boolean) ?: false,
                postDhikr = (raw?.get("postDhikr") as? Boolean) ?: false
            )
        }
        val dhikr = runCatching { mapIntAdapter.fromJson(dhikrCountsJson) }.getOrNull() ?: emptyMap()
        val nafl = runCatching { listStrAdapter.fromJson(naflCompletedJson) }.getOrNull()?.toSet() ?: emptySet()
        return DailyLog(
            dateKey = dateKey,
            prayers = prayers,
            dhikrCounts = dhikr,
            naflCompleted = nafl,
            goodDeedDone = goodDeedDone,
            goodDeedNote = goodDeedNote,
            tasbihCount = tasbihCount,
            tasbihTarget = tasbihTarget.coerceIn(1, 9999),
            ramadanFasted = ramadanFasted,
            taraweehDone = taraweehDone,
            naflFasted = naflFasted,
            reflectionMood = ReflectionMood.fromId(reflectionMoodId),
            reflectionNote = reflectionNote
        )
    }

    fun QuranLog.toEntity(): QuranLogEntity = QuranLogEntity(
        dateKey = dateKey,
        pagesRead = pagesRead,
        versesRead = versesRead,
        updatedAtEpochMs = updatedAtEpochMs
    )

    fun QuranLogEntity.toDomain(): QuranLog = QuranLog(
        dateKey = dateKey,
        pagesRead = pagesRead,
        versesRead = versesRead,
        updatedAtEpochMs = updatedAtEpochMs
    )

    fun QadaState.toEntity(): QadaStateEntity = QadaStateEntity(
        id = 1,
        countsJson = mapIntAdapter.toJson(counts.mapKeys { it.key.id }),
        dailyGoal = dailyGoal,
        completedToday = completedToday,
        lastCompletedDate = lastCompletedDate
    )

    fun QadaStateEntity.toDomain(): QadaState {
        val raw = runCatching { mapIntAdapter.fromJson(countsJson) }.getOrNull() ?: emptyMap()
        val counts = QadaKey.entries.associateWith { (raw[it.id] ?: 0).coerceAtLeast(0) }
        return QadaState(
            counts = counts,
            dailyGoal = dailyGoal.coerceIn(1, 50),
            completedToday = completedToday.coerceAtLeast(0),
            lastCompletedDate = lastCompletedDate
        )
    }

    fun FavoriteRecord.toEntity(): FavoriteEntity = FavoriteEntity(
        id = id,
        typeId = type.id,
        savedAtEpochMs = savedAtEpochMs
    )

    fun FavoriteEntity.toDomain(): FavoriteRecord = FavoriteRecord(
        id = id,
        type = FavoriteType.fromId(typeId),
        savedAtEpochMs = savedAtEpochMs
    )
}
