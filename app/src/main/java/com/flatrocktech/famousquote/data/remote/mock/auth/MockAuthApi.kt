package com.flatrocktech.famousquote.data.remote.mock.auth

import com.flatrocktech.famousquote.data.remote.dto.LoginRequestDto
import com.flatrocktech.famousquote.data.remote.dto.LoginResponseDto
import com.flatrocktech.famousquote.data.remote.mock.MockResponse
import com.flatrocktech.famousquote.data.remote.mock.MockRoute
import kotlinx.serialization.json.Json
import okhttp3.Request
import okio.Buffer

private val unauthorized = MockResponse(401, """{"message":"Invalid credentials"}""")

// Mock auth endpoints served by MockInterceptor
class MockAuthApi(
    private val tokenStore: MockTokenStore,
    private val json: Json,
) {

    val routes: List<MockRoute> = listOf(
        MockRoute("POST", "/auth/login", ::login),
    )

    // Valid username and password return the user and both tokens, anything else 401
    private fun login(request: Request): MockResponse {
        val body = runCatching { json.decodeFromString<LoginRequestDto>(request.bodyText()) }
            .getOrNull() ?: return unauthorized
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

    private fun Request.bodyText(): String {
        val buffer = Buffer()
        body?.writeTo(buffer)
        return buffer.readUtf8()
    }
}