package com.cedarpath.data

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

// One small file for the app settings. DataStore keeps it after the app is closed.
val Context.dataStore: DataStore<Preferences> by preferencesDataStore(name = "settings")

// Which reminders the hiker wants. Every reminder is on until the hiker turns it off.
data class ReminderSettings(
    val dayBefore: Boolean = true,
    val weather: Boolean = true,
    val journal: Boolean = true,
    val newHike: Boolean = true
)

// The one place that reads and saves the reminder settings.
// The keys stay here: the screens and the workers only see ReminderSettings.
class SettingsRepository(private val dataStore: DataStore<Preferences>) {

    private val dayBeforeKey = booleanPreferencesKey("reminder_day_before")
    private val weatherKey = booleanPreferencesKey("reminder_weather")
    private val journalKey = booleanPreferencesKey("reminder_journal")
    private val newHikeKey = booleanPreferencesKey("reminder_new_hike")

    // Gives the current settings, then the new ones each time a switch changes.
    // A key that was never saved means "on" (true).
    val reminderSettings: Flow<ReminderSettings> = dataStore.data.map { preferences ->
        ReminderSettings(
            dayBefore = preferences[dayBeforeKey] ?: true,
            weather = preferences[weatherKey] ?: true,
            journal = preferences[journalKey] ?: true,
            newHike = preferences[newHikeKey] ?: true
        )
    }

    suspend fun setDayBefore(enabled: Boolean) = save(dayBeforeKey, enabled)

    suspend fun setWeather(enabled: Boolean) = save(weatherKey, enabled)

    suspend fun setJournal(enabled: Boolean) = save(journalKey, enabled)

    suspend fun setNewHike(enabled: Boolean) = save(newHikeKey, enabled)

    // edit runs in a coroutine and saves the new value in the file.
    private suspend fun save(key: Preferences.Key<Boolean>, enabled: Boolean) {
        dataStore.edit { preferences ->
            preferences[key] = enabled
        }
    }
}
