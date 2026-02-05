package com.workout.timer.data.preferences

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.longPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

// Extension f\u00fcr DataStore
private val Context.dataStore: DataStore<Preferences> by preferencesDataStore(name = "settings")

class UserPreferences(private val context: Context) {
    
    companion object {
        private val PRIMARY_COLOR_KEY = longPreferencesKey("primary_color")
        private val ACCENT_COLOR_KEY = longPreferencesKey("accent_color")
        private val SOUND_TYPE_KEY = intPreferencesKey("sound_type")
        private val VIBRATE_ENABLED_KEY = booleanPreferencesKey("vibrate_enabled")
        private val DARK_MODE_KEY = booleanPreferencesKey("dark_mode_enabled")
    }
    
    // Prim\u00e4rfarbe als Long (Color.value.toLong())
    val primaryColor: Flow<Long?> = context.dataStore.data.map { preferences ->
        preferences[PRIMARY_COLOR_KEY]
    }
    
    // Akzentfarbe
    val accentColor: Flow<Long?> = context.dataStore.data.map { preferences ->
        preferences[ACCENT_COLOR_KEY]
    }
    
    // Sound-Typ (0-4)
    val soundType: Flow<Int> = context.dataStore.data.map { preferences ->
        preferences[SOUND_TYPE_KEY] ?: 0 // Standard: Piepston
    }
    
    // Vibrieren aktiviert
    val vibrateEnabled: Flow<Boolean> = context.dataStore.data.map { preferences ->
        preferences[VIBRATE_ENABLED_KEY] ?: false
    }
    
    // Dark Mode aktiviert
    val darkModeEnabled: Flow<Boolean> = context.dataStore.data.map { preferences ->
        preferences[DARK_MODE_KEY] ?: false
    }
    
    suspend fun savePrimaryColor(color: Long) {
        context.dataStore.edit { preferences ->
            preferences[PRIMARY_COLOR_KEY] = color
        }
    }
    
    suspend fun saveAccentColor(color: Long) {
        context.dataStore.edit { preferences ->
            preferences[ACCENT_COLOR_KEY] = color
        }
    }
    
    suspend fun saveSoundType(type: Int) {
        context.dataStore.edit { preferences ->
            preferences[SOUND_TYPE_KEY] = type
        }
    }
    
    suspend fun saveVibrateEnabled(enabled: Boolean) {
        context.dataStore.edit { preferences ->
            preferences[VIBRATE_ENABLED_KEY] = enabled
        }
    }
    
    suspend fun saveDarkMode(enabled: Boolean) {
        context.dataStore.edit { preferences ->
            preferences[DARK_MODE_KEY] = enabled
        }
    }
}
