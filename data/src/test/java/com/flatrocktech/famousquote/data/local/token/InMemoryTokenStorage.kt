package com.flatrocktech.famousquote.data.local.token

// In-memory stand-in for the encrypted storage
class InMemoryTokenStorage(private val failOnSave: Boolean = false) : TokenStorage {
    var saved: AuthTokens? = null

    override suspend fun save(tokens: AuthTokens) {
        check(!failOnSave) { "disk full" }
        saved = tokens
    }

    override suspend fun tokens() = saved

    override suspend fun clear() {
        saved = null
    }
}
