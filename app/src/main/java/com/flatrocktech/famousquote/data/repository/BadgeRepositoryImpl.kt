package com.flatrocktech.famousquote.data.repository

import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import com.flatrocktech.famousquote.domain.repository.BadgeRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

// Badge flag in DataStore, so it survives process death and app restart
// app_prefs is shared: edit only this class's keys, never clear()
class BadgeRepositoryImpl(
    private val dataStore: DataStore<Preferences>,
) : BadgeRepository {

    override fun profileBadge(): Flow<Boolean> = dataStore.data.map { prefs -> prefs[KEY_PROFILE_BADGE] ?: false }

    override suspend fun setProfileBadge(isShown: Boolean) {
        dataStore.edit { prefs -> prefs[KEY_PROFILE_BADGE] = isShown }
    }

    private companion object {
        val KEY_PROFILE_BADGE = booleanPreferencesKey("profile_badge")
    }
}
