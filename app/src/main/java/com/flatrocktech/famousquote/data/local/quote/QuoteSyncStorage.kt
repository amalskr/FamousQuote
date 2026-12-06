package com.flatrocktech.famousquote.data.local.quote

import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import kotlinx.coroutines.flow.first

// Whether every quote page has been saved. Room alone can't tell, a failed sync leaves some pages behind
interface QuoteSyncStorage {
    suspend fun isSynced(): Boolean
    suspend fun setSynced(synced: Boolean)
}

// app_prefs is shared: edit only this class's keys, never clear()
class DataStoreQuoteSyncStorage(
    private val dataStore: DataStore<Preferences>,
) : QuoteSyncStorage {

    override suspend fun isSynced(): Boolean = dataStore.data.first()[KEY_SYNCED] ?: false

    override suspend fun setSynced(synced: Boolean) {
        dataStore.edit { it[KEY_SYNCED] = synced }
    }

    private companion object {
        val KEY_SYNCED = booleanPreferencesKey("quotes_synced")
    }
}
