package com.example.data

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.emptyPreferences
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.map
import java.io.IOException

private val Context.arenaDataStore: DataStore<Preferences> by preferencesDataStore(
    name = "arena_ai_preferences"
)

/** Device-local user preferences for Arena AI mobile controls. */
data class ArenaPreferences(
    val keepScreenAwake: Boolean = true,
    val desktopMode: Boolean = false
)

/** Jetpack DataStore repository persisting screen-awake and viewport preferences. */
class UserPreferencesRepository(
    private val context: Context
) {
    private object Keys {
        val KEEP_SCREEN_AWAKE = booleanPreferencesKey("keep_screen_awake")
        val DESKTOP_MODE = booleanPreferencesKey("desktop_mode")
    }

    val preferences: Flow<ArenaPreferences> = context.arenaDataStore.data
        .catch { exception ->
            if (exception is IOException) {
                emit(emptyPreferences())
            } else {
                throw exception
            }
        }
        .map { prefs ->
            ArenaPreferences(
                keepScreenAwake = prefs[Keys.KEEP_SCREEN_AWAKE] ?: true,
                desktopMode = prefs[Keys.DESKTOP_MODE] ?: false
            )
        }

    suspend fun setKeepScreenAwake(enabled: Boolean) {
        context.arenaDataStore.edit { prefs ->
            prefs[Keys.KEEP_SCREEN_AWAKE] = enabled
        }
    }

    suspend fun setDesktopMode(enabled: Boolean) {
        context.arenaDataStore.edit { prefs ->
            prefs[Keys.DESKTOP_MODE] = enabled
        }
    }
}
