package com.flatrocktech.famousquote.data.local.token

import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.withContext

private val ACCESS_TOKEN = stringPreferencesKey("access_token")
private val REFRESH_TOKEN = stringPreferencesKey("refresh_token")

// Keeps tokens in DataStore, encrypted with a Keystore key. Only encrypted values touch the disk.
class EncryptedTokenStorage(
    private val dataStore: DataStore<Preferences>,
    private val cipher: TokenCipher,
    private val ioDispatcher: CoroutineDispatcher = Dispatchers.IO,
) : TokenStorage {

    override suspend fun save(tokens: AuthTokens) = withContext(ioDispatcher) {
        val access = cipher.encrypt(tokens.accessToken)
        val refresh = cipher.encrypt(tokens.refreshToken)
        dataStore.edit {
            it[ACCESS_TOKEN] = access
            it[REFRESH_TOKEN] = refresh
        }
        Unit
    }

    // Tokens that cannot be decrypted (key lost, backup restored on another device) are cleared
    override suspend fun tokens(): AuthTokens? = withContext(ioDispatcher) {
        val prefs = dataStore.data.first()
        val access = prefs[ACCESS_TOKEN] ?: return@withContext null
        val refresh = prefs[REFRESH_TOKEN] ?: return@withContext null
        runCatching { AuthTokens(cipher.decrypt(access), cipher.decrypt(refresh)) }
            .onFailure { clear() }
            .getOrNull()
    }

    override suspend fun clear() = withContext(ioDispatcher) {
        dataStore.edit { it.clear() }
        Unit
    }
}
