package com.workout.timer.data.preferences

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val Context.reminderDataStore: DataStore<Preferences> by preferencesDataStore(name = "reminders")

data class ReminderTime(
    val hour: Int,
    val minute: Int
) {
    override fun toString(): String = "$hour:$minute"
    
    companion object {
        fun fromString(s: String): ReminderTime? {
            val parts = s.split(":")
            return if (parts.size == 2) {
                ReminderTime(parts[0].toInt(), parts[1].toInt())
            } else null
        }
    }
}

class ReminderPreferences(private val context: Context) {
    
    companion object {
        private val ENABLED_KEY = booleanPreferencesKey("reminders_enabled")
        private val MONDAY_KEY = booleanPreferencesKey("reminder_monday")
        private val TUESDAY_KEY = booleanPreferencesKey("reminder_tuesday")
        private val WEDNESDAY_KEY = booleanPreferencesKey("reminder_wednesday")
        private val THURSDAY_KEY = booleanPreferencesKey("reminder_thursday")
        private val FRIDAY_KEY = booleanPreferencesKey("reminder_friday")
        private val SATURDAY_KEY = booleanPreferencesKey("reminder_saturday")
        private val SUNDAY_KEY = booleanPreferencesKey("reminder_sunday")
        private val TIMES_KEY = stringPreferencesKey("reminder_times")
    }
    
    val isEnabled: Flow<Boolean> = context.reminderDataStore.data.map { prefs ->
        prefs[ENABLED_KEY] ?: false
    }
    
    val monday: Flow<Boolean> = context.reminderDataStore.data.map { prefs ->
        prefs[MONDAY_KEY] ?: true
    }
    
    val tuesday: Flow<Boolean> = context.reminderDataStore.data.map { prefs ->
        prefs[TUESDAY_KEY] ?: true
    }
    
    val wednesday: Flow<Boolean> = context.reminderDataStore.data.map { prefs ->
        prefs[WEDNESDAY_KEY] ?: true
    }
    
    val thursday: Flow<Boolean> = context.reminderDataStore.data.map { prefs ->
        prefs[THURSDAY_KEY] ?: true
    }
    
    val friday: Flow<Boolean> = context.reminderDataStore.data.map { prefs ->
        prefs[FRIDAY_KEY] ?: true
    }
    
    val saturday: Flow<Boolean> = context.reminderDataStore.data.map { prefs ->
        prefs[SATURDAY_KEY] ?: true
    }
    
    val sunday: Flow<Boolean> = context.reminderDataStore.data.map { prefs ->
        prefs[SUNDAY_KEY] ?: false
    }
    
    val times: Flow<List<ReminderTime>> = context.reminderDataStore.data.map { prefs ->
        val timesString = prefs[TIMES_KEY] ?: "9:0"
        timesString.split(";").mapNotNull { ReminderTime.fromString(it) }
    }
    
    suspend fun setEnabled(enabled: Boolean) {
        context.reminderDataStore.edit { prefs ->
            prefs[ENABLED_KEY] = enabled
        }
    }
    
    suspend fun setDay(day: String, enabled: Boolean) {
        context.reminderDataStore.edit { prefs ->
            when (day) {
                "monday" -> prefs[MONDAY_KEY] = enabled
                "tuesday" -> prefs[TUESDAY_KEY] = enabled
                "wednesday" -> prefs[WEDNESDAY_KEY] = enabled
                "thursday" -> prefs[THURSDAY_KEY] = enabled
                "friday" -> prefs[FRIDAY_KEY] = enabled
                "saturday" -> prefs[SATURDAY_KEY] = enabled
                "sunday" -> prefs[SUNDAY_KEY] = enabled
            }
        }
    }
    
    suspend fun setTimes(times: List<ReminderTime>) {
        context.reminderDataStore.edit { prefs ->
            prefs[TIMES_KEY] = times.joinToString(";") { it.toString() }
        }
    }
}
