package com.example.ymp_yourmusicplayer.model

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.longPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.first

private val Context.playerStateDataStore: DataStore<Preferences> by preferencesDataStore(name = "player_state")

class PlayerStateStore(private val context: Context) {
    companion object {
        private val KEY_SONG_ID = longPreferencesKey("last_song_id")
        private val KEY_POSITION = longPreferencesKey("last_position")
    }

    suspend fun save(songId: Long, position: Long) {
        context.playerStateDataStore.edit { prefs ->
            prefs[KEY_SONG_ID] = songId
            prefs[KEY_POSITION] = position
        }
    }

    suspend fun load(): Pair<Long, Long>? {
        val prefs = context.playerStateDataStore.data.first()
        val songId = prefs[KEY_SONG_ID] ?: return null
        val position = prefs[KEY_POSITION] ?: 0L
        return songId to position
    }
}