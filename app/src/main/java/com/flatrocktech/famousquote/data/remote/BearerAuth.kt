package com.flatrocktech.famousquote.data.remote

import com.flatrocktech.famousquote.data.local.token.AuthTokens
import com.flatrocktech.famousquote.data.local.token.TokenStorage
import com.flatrocktech.famousquote.data.remote.dto.RefreshRequestDto
import com.flatrocktech.famousquote.data.remote.dto.RefreshResponseDto
import com.flatrocktech.famousquote.domain.event.AppEvent
import com.flatrocktech.famousquote.domain.event.AppEventBus
import io.ktor.client.HttpClientConfig
import io.ktor.client.call.body
import io.ktor.client.plugins.auth.Auth
import io.ktor.client.plugins.auth.providers.BearerTokens
import io.ktor.client.plugins.auth.providers.RefreshTokensParams
import io.ktor.client.plugins.auth.providers.bearer
import io.ktor.client.request.post
import io.ktor.client.request.setBody
import io.ktor.http.ContentType
import io.ktor.http.HttpStatusCode
import io.ktor.http.contentType
import io.ktor.http.encodedPath
import io.ktor.http.isSuccess

// Endpoints that must not carry a Bearer token, matched on the path end so a base URL prefix still works
private val publicPaths = listOf("auth/login", "auth/refresh")

// Adds the saved access token to every request except login and refresh.
// On 401 the token is refreshed once (parallel calls share it) and the request is retried.
// A rejected refresh ends the session: tokens are cleared and SessionExpired is emitted.
fun HttpClientConfig<*>.installBearerAuth(tokenStorage: TokenStorage, eventBus: AppEventBus) {
    install(Auth) {
        bearer {
            loadTokens {
                tokenStorage.tokens()?.let { BearerTokens(it.accessToken, it.refreshToken) }
            }
            refreshTokens { refresh(tokenStorage, eventBus) }
            sendWithoutRequest { request -> publicPaths.none { request.url.encodedPath.endsWith(it) } }
            // A started refresh always finishes, so rotated tokens are never lost
            nonCancellableRefresh = true
        }
    }
}

// Calls /auth/refresh and saves the new tokens, null when refresh is not possible.
// Only a 401 ends the session; a server error keeps the tokens for the next try.
private suspend fun RefreshTokensParams.refresh(tokenStorage: TokenStorage, eventBus: AppEventBus): BearerTokens? {
    val refreshToken = oldTokens?.refreshToken ?: return null
    val response = client.post("auth/refresh") {
        markAsRefreshTokenRequest()
        contentType(ContentType.Application.Json)
        setBody(RefreshRequestDto(refreshToken))
    }
    if (response.status == HttpStatusCode.Unauthorized) {
        tokenStorage.clear()
        eventBus.emit(AppEvent.SessionExpired)
        return null
    }
    if (!response.status.isSuccess()) return null

    val tokens = response.body<RefreshResponseDto>()
    tokenStorage.save(AuthTokens(tokens.accessToken, tokens.refreshToken))
    return BearerTokens(tokens.accessToken, tokens.refreshToken)
}
