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
import com.example.data.model.TacticalBriefing
import com.example.data.model.ThreatLevel
import kotlinx.coroutines.flow.Flow

@Entity(tableName = "tactical_logs")
data class TacticalLogEntity(
    @PrimaryKey val id: String,
    val timestampMs: Long,
    val mapName: String,
    val modeName: String,
    val operatorName: String,
    val rawIntel: String,
    val threatLevelName: String,
    val situationAssessment: String,
    val primaryCommand: String,
    val actionStepsJoined: String,
    val movementAdvice: String,
    val operatorSynergy: String,
    val voiceCallout: String,
    val isOfflineEngine: Boolean,
    val recommendedLineupId: String? = null
) {
    fun toDomain(): TacticalBriefing = TacticalBriefing(
        id = id,
        timestampMs = timestampMs,
        mapName = mapName,
        modeName = modeName,
        operatorName = operatorName,
        rawIntel = rawIntel,
        threatLevel = ThreatLevel.entries.firstOrNull { it.name == threatLevelName } ?: ThreatLevel.ELEVATED,
        situationAssessment = situationAssessment,
        primaryCommand = primaryCommand,
        actionSteps = actionStepsJoined.split("\n").filter { it.isNotBlank() },
        movementAdvice = movementAdvice,
        operatorSynergy = operatorSynergy,
        voiceCallout = voiceCallout,
        isOfflineEngine = isOfflineEngine,
        recommendedLineupId = recommendedLineupId
    )

    companion object {
        fun fromDomain(briefing: TacticalBriefing): TacticalLogEntity = TacticalLogEntity(
            id = briefing.id,
            timestampMs = briefing.timestampMs,
            mapName = briefing.mapName,
            modeName = briefing.modeName,
            operatorName = briefing.operatorName,
            rawIntel = briefing.rawIntel,
            threatLevelName = briefing.threatLevel.name,
            situationAssessment = briefing.situationAssessment,
            primaryCommand = briefing.primaryCommand,
            actionStepsJoined = briefing.actionSteps.joinToString("\n"),
            movementAdvice = briefing.movementAdvice,
            operatorSynergy = briefing.operatorSynergy,
            voiceCallout = briefing.voiceCallout,
            isOfflineEngine = briefing.isOfflineEngine,
            recommendedLineupId = briefing.recommendedLineupId
        )
    }
}

@Dao
interface TacticalLogDao {
    @Query("SELECT * FROM tactical_logs ORDER BY timestampMs DESC LIMIT 50")
    fun observeRecentLogs(): Flow<List<TacticalLogEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertLog(entity: TacticalLogEntity)

    @Query("DELETE FROM tactical_logs")
    suspend fun clearAll()
}

@Database(entities = [TacticalLogEntity::class], version = 3, exportSchema = false)
abstract class TacticalLogDatabase : RoomDatabase() {
    abstract fun tacticalLogDao(): TacticalLogDao

    companion object {
        @Volatile
        private var INSTANCE: TacticalLogDatabase? = null

        fun getInstance(context: Context): TacticalLogDatabase {
            return INSTANCE ?: synchronized(this) {
                INSTANCE ?: Room.databaseBuilder(
                    context.applicationContext,
                    TacticalLogDatabase::class.java,
                    "delta_tac_logs.db"
                )
                    .fallbackToDestructiveMigration(dropAllTables = true)
                    .build()
                    .also { INSTANCE = it }
            }
        }
    }
}
