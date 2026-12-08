package com.example.data.local

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.example.data.model.GameMode
import com.example.data.model.OperatorRole
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val Context.tacticalDataStore: DataStore<Preferences> by preferencesDataStore(name = "delta_tac_prefs")

data class TacticalPreferences(
    val mode: GameMode = GameMode.HAZARD_OPS,
    val mapId: String = "zero_dam",
    val operator: OperatorRole = OperatorRole.D_WOLF,
    val autoVoiceBroadcast: Boolean = true,
    val preferOfflineMode: Boolean = false
)

class TacticalPreferencesRepository(private val context: Context) {

    private object Keys {
        val MODE = stringPreferencesKey("game_mode")
        val MAP_ID = stringPreferencesKey("map_id")
        val OPERATOR = stringPreferencesKey("operator_role")
        val AUTO_TTS = booleanPreferencesKey("auto_tts")
        val PREFER_OFFLINE = booleanPreferencesKey("prefer_offline")
    }

    val preferencesFlow: Flow<TacticalPreferences> = context.tacticalDataStore.data.map { prefs ->
        TacticalPreferences(
            mode = prefs[Keys.MODE]?.let { name ->
                GameMode.entries.firstOrNull { it.name == name }
            } ?: GameMode.HAZARD_OPS,
            mapId = prefs[Keys.MAP_ID] ?: "zero_dam",
            operator = prefs[Keys.OPERATOR]?.let { name ->
                OperatorRole.entries.firstOrNull { it.name == name }
            } ?: OperatorRole.D_WOLF,
            autoVoiceBroadcast = prefs[Keys.AUTO_TTS] ?: true,
            preferOfflineMode = prefs[Keys.PREFER_OFFLINE] ?: false
        )
    }

    suspend fun updateMode(mode: GameMode) {
        context.tacticalDataStore.edit { it[Keys.MODE] = mode.name }
    }

    suspend fun updateMapId(mapId: String) {
        context.tacticalDataStore.edit { it[Keys.MAP_ID] = mapId }
    }

    suspend fun updateOperator(operator: OperatorRole) {
        context.tacticalDataStore.edit { it[Keys.OPERATOR] = operator.name }
    }

    suspend fun updateAutoVoiceBroadcast(enabled: Boolean) {
        context.tacticalDataStore.edit { it[Keys.AUTO_TTS] = enabled }
    }

    suspend fun updatePreferOfflineMode(enabled: Boolean) {
        context.tacticalDataStore.edit { it[Keys.PREFER_OFFLINE] = enabled }
    }
}
