package com.flatrocktech.famousquote.data.repository

import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.intPreferencesKey
import com.flatrocktech.famousquote.domain.model.QuizStats
import com.flatrocktech.famousquote.domain.repository.StatsRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

// Quiz stats in DataStore; they stay after logout
// app_prefs is shared: edit only this class's keys, never clear()
class StatsRepositoryImpl(
    private val dataStore: DataStore<Preferences>,
) : StatsRepository {

    override fun stats(): Flow<QuizStats> = dataStore.data.map { prefs ->
        QuizStats(
            sessionsPlayed = prefs[KEY_SESSIONS_PLAYED] ?: 0,
            bestScore = prefs[KEY_BEST_SCORE] ?: 0,
        )
    }

    // One edit, so the count and the best score change together
    override suspend fun recordSession(score: Int) {
        dataStore.edit { prefs ->
            prefs[KEY_SESSIONS_PLAYED] = (prefs[KEY_SESSIONS_PLAYED] ?: 0) + 1
            prefs[KEY_BEST_SCORE] = maxOf(prefs[KEY_BEST_SCORE] ?: 0, score)
        }
    }

    private companion object {
        val KEY_SESSIONS_PLAYED = intPreferencesKey("sessions_played")
        val KEY_BEST_SCORE = intPreferencesKey("best_score")
    }
}
