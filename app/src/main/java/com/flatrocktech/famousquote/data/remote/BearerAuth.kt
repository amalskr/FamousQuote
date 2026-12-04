package com.flatrocktech.famousquote.data.remote

import com.flatrocktech.famousquote.data.local.token.TokenStorage
import io.ktor.client.HttpClientConfig
import io.ktor.client.plugins.auth.Auth
import io.ktor.client.plugins.auth.providers.BearerTokens
import io.ktor.client.plugins.auth.providers.bearer
import io.ktor.http.encodedPath

// Endpoints that must not carry a Bearer token, matched on the path end so a base URL prefix still works
private val publicPaths = listOf("auth/login", "auth/refresh")

// Adds the saved access token as a Bearer header to every request except login and refresh
fun HttpClientConfig<*>.installBearerAuth(tokenStorage: TokenStorage) {
    install(Auth) {
        bearer {
            loadTokens {
                tokenStorage.tokens()?.let { BearerTokens(it.accessToken, it.refreshToken) }
            }
            sendWithoutRequest { request -> publicPaths.none { request.url.encodedPath.endsWith(it) } }
        }
    }
}
