package com.flatrocktech.famousquote.data.remote.mock.auth

import com.flatrocktech.famousquote.data.remote.dto.LoginRequestDto
import com.flatrocktech.famousquote.data.remote.dto.LoginResponseDto
import com.flatrocktech.famousquote.data.remote.dto.RefreshRequestDto
import com.flatrocktech.famousquote.data.remote.dto.RefreshResponseDto
import com.flatrocktech.famousquote.data.remote.dto.UserDto
import com.flatrocktech.famousquote.data.remote.mock.MockResponse
import com.flatrocktech.famousquote.data.remote.mock.MockRoute
import kotlinx.serialization.json.Json
import okhttp3.Request
import okio.Buffer

private val unauthorized = MockResponse(401, """{"message":"Invalid credentials"}""")
private val invalidRefreshToken = MockResponse(401, """{"message":"Invalid refresh token"}""")
private val userNotFound = MockResponse(404, """{"message":"User not found"}""")

// Mock auth endpoints served by MockInterceptor
class MockAuthApi(
    private val tokenStore: MockTokenStore,
    private val json: Json,
) {

    val routes: List<MockRoute> = listOf(
        MockRoute("POST", "/auth/login", ::login),
        MockRoute("POST", "/auth/refresh", ::refresh),
        MockRoute("POST", "/auth/logout", ::logout),
        MockRoute("GET", "/auth/me", ::aboutMe),
    )

    // Valid username and password return the user and both tokens, anything else 401
    private fun login(request: Request): MockResponse {
        val body = request.decode<LoginRequestDto>() ?: return unauthorized
        val user = MockUsers.find(body.username, body.password) ?: return unauthorized
        val tokens = tokenStore.issue(user.id)

        val response = LoginResponseDto(
            id = user.id,
            username = user.username,
            email = user.email,
            firstName = user.firstName,
            lastName = user.lastName,
            accessToken = tokens.accessToken,
            refreshToken = tokens.refreshToken,
        )
        return MockResponse(200, json.encodeToString(response))
    }

    // Valid refresh token returns a new access and refresh token, anything else 401
    private fun refresh(request: Request): MockResponse {
        val body = request.decode<RefreshRequestDto>() ?: return invalidRefreshToken
        val tokens = tokenStore.refresh(body.refreshToken) ?: return invalidRefreshToken

        val response = RefreshResponseDto(
            accessToken = tokens.accessToken,
            refreshToken = tokens.refreshToken,
        )
        return MockResponse(200, json.encodeToString(response))
    }

    // Valid Bearer access token returns 204, anything else 401. Tokens are stateless, so nothing is revoked
    private fun logout(request: Request): MockResponse =
        tokenStore.withBearer(request) { MockResponse(204) }

    // Valid Bearer access token returns the token's user without the password, anything else 401
    private fun aboutMe(request: Request): MockResponse = tokenStore.withBearer(request) { userId ->
        val user = MockUsers.findById(userId) ?: return@withBearer userNotFound
        val response = UserDto(
            id = user.id,
            username = user.username,
            email = user.email,
            firstName = user.firstName,
            lastName = user.lastName,
        )
        MockResponse(200, json.encodeToString(response))
    }

    // Request body as T, null when missing or malformed
    private inline fun <reified T> Request.decode(): T? = runCatching {
        val buffer = Buffer()
        body?.writeTo(buffer)
        json.decodeFromString<T>(buffer.readUtf8())
    }.getOrNull()
}