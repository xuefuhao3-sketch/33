package com.example.data.local

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.core.stringSetPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val Context.lineupDataStore: DataStore<Preferences> by preferencesDataStore(name = "delta_lineups_prefs")

data class LineupPreferences(
    val mapId: String = "zero_dam",
    val favoriteLineupIds: Set<String> = emptySet()
)

class TacticalPreferencesRepository(private val context: Context) {

    private object Keys {
        val MAP_ID = stringPreferencesKey("selected_map_id")
        val FAVORITES = stringSetPreferencesKey("favorite_lineup_ids")
    }

    val preferencesFlow: Flow<LineupPreferences> = context.lineupDataStore.data.map { prefs ->
        LineupPreferences(
            mapId = prefs[Keys.MAP_ID] ?: "zero_dam",
            favoriteLineupIds = prefs[Keys.FAVORITES] ?: emptySet()
        )
    }

    suspend fun updateMapId(mapId: String) {
        context.lineupDataStore.edit { it[Keys.MAP_ID] = mapId }
    }

    suspend fun toggleFavorite(lineupId: String) {
        context.lineupDataStore.edit { prefs ->
            val current = prefs[Keys.FAVORITES] ?: emptySet()
            prefs[Keys.FAVORITES] = if (lineupId in current) {
                current - lineupId
            } else {
                current + lineupId
            }
        }
    }
}
