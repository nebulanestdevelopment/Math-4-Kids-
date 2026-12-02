package com.example.data.preferences

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val Context.dataStore: DataStore<Preferences> by preferencesDataStore(name = "matekids_prefs")

data class StudyPreferences(
    val dailyGoalMinutes: Int = 35,
    val readingReminderEnabled: Boolean = true,
    val showHintsAutomatically: Boolean = true,
    val readingCompletedToday: Boolean = false
)

class UserPreferencesRepository(private val context: Context) {

    private object Keys {
        val DAILY_GOAL_MINUTES = intPreferencesKey("daily_goal_minutes")
        val READING_REMINDER = booleanPreferencesKey("reading_reminder_enabled")
        val AUTO_HINTS = booleanPreferencesKey("show_hints_auto")
        val READING_DONE_TODAY = booleanPreferencesKey("reading_done_today")
    }

    val preferences: Flow<StudyPreferences> = context.dataStore.data.map { prefs ->
        StudyPreferences(
            dailyGoalMinutes = prefs[Keys.DAILY_GOAL_MINUTES] ?: 35,
            readingReminderEnabled = prefs[Keys.READING_REMINDER] ?: true,
            showHintsAutomatically = prefs[Keys.AUTO_HINTS] ?: true,
            readingCompletedToday = prefs[Keys.READING_DONE_TODAY] ?: false
        )
    }

    suspend fun setDailyGoalMinutes(minutes: Int) {
        context.dataStore.edit { it[Keys.DAILY_GOAL_MINUTES] = minutes.coerceIn(15, 60) }
    }

    suspend fun setReadingReminderEnabled(enabled: Boolean) {
        context.dataStore.edit { it[Keys.READING_REMINDER] = enabled }
    }

    suspend fun setShowHintsAutomatically(enabled: Boolean) {
        context.dataStore.edit { it[Keys.AUTO_HINTS] = enabled }
    }

    suspend fun setReadingCompletedToday(done: Boolean) {
        context.dataStore.edit { it[Keys.READING_DONE_TODAY] = done }
    }
}
