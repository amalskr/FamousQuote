package com.flatrocktech.famousquote.data.local.token

data class AuthTokens(val accessToken: String, val refreshToken: String)

interface TokenStorage {
    suspend fun save(tokens: AuthTokens)
    suspend fun tokens(): AuthTokens?
    suspend fun clear()
}
