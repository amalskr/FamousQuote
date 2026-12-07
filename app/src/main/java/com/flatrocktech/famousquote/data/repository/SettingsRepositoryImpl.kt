package com.flatrocktech.famousquote.data.repository

import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import com.flatrocktech.famousquote.domain.model.QuizMode
import com.flatrocktech.famousquote.domain.repository.SettingsRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

// Settings in DataStore; the mode is stored by name and stays after logout
// app_prefs is shared: edit only this class's keys, never clear()
class SettingsRepositoryImpl(
    private val dataStore: DataStore<Preferences>,
) : SettingsRepository {

    override fun quizMode(): Flow<QuizMode> {
        return dataStore.data.map { prefs ->
            QuizMode.entries.firstOrNull {
                it.name == prefs[KEY_QUIZ_MODE]
            } ?: QuizMode.Binary
        }
    }

    override suspend fun setQuizMode(mode: QuizMode) {
        dataStore.edit { prefs -> prefs[KEY_QUIZ_MODE] = mode.name }
    }

    private companion object {
        val KEY_QUIZ_MODE = stringPreferencesKey("quiz_mode")
    }
}
