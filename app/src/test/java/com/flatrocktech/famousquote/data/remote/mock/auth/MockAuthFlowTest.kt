package com.flatrocktech.famousquote.data.remote.mock.auth

import com.flatrocktech.famousquote.data.local.token.AuthTokens
import com.flatrocktech.famousquote.data.local.token.InMemoryTokenStorage
import com.flatrocktech.famousquote.data.remote.dto.LoginRequestDto
import com.flatrocktech.famousquote.data.remote.dto.LoginResponseDto
import com.flatrocktech.famousquote.data.remote.dto.RefreshRequestDto
import com.flatrocktech.famousquote.data.remote.dto.RefreshResponseDto
import com.flatrocktech.famousquote.data.remote.installBearerAuth
import com.flatrocktech.famousquote.data.remote.mock.MOCK_HOST
import com.flatrocktech.famousquote.data.remote.mock.MockInterceptor
import com.flatrocktech.famousquote.data.remote.mock.MockResponse
import com.flatrocktech.famousquote.data.remote.mock.MockRoute
import com.flatrocktech.famousquote.data.remote.networkJson
import com.flatrocktech.famousquote.data.remote.safeApiCall
import com.flatrocktech.famousquote.domain.event.AppEventBus
import com.flatrocktech.famousquote.domain.model.DomainError
import io.ktor.client.HttpClient
import io.ktor.client.call.body
import io.ktor.client.engine.okhttp.OkHttp
import io.ktor.client.plugins.contentnegotiation.ContentNegotiation
import io.ktor.client.plugins.defaultRequest
import io.ktor.client.request.bearerAuth
import io.ktor.client.request.get
import io.ktor.client.request.post
import io.ktor.client.request.setBody
import io.ktor.http.ContentType
import io.ktor.http.contentType
import io.ktor.serialization.kotlinx.json.json
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Test

// Whole auth flow through a Ktor client and the mock interceptor, like the app does
class MockAuthFlowTest {

    private var clock = 1_000_000L
    private val tokenStore = MockTokenStore(now = { clock })
    private val api = MockAuthApi(tokenStore, networkJson)

    // Stands in for protected endpoints such as /auth/me and /quotes
    private val protectedRoute = MockRoute("GET", "/protected") { request ->
        tokenStore.withBearer(request) { MockResponse(200, """{"ok":true}""") }
    }

    private val client = HttpClient(OkHttp) {
        expectSuccess = false
        engine {
            addInterceptor(
                MockInterceptor(api.routes + protectedRoute, delayMs = { 0L }, sleep = {}, shouldFail = { false }),
            )
        }
        defaultRequest { url("https://$MOCK_HOST/") }
        install(ContentNegotiation) { json(networkJson) }
    }

    private suspend fun login(username: String, password: String): Result<LoginResponseDto> =
        safeApiCall {
            client.post("auth/login") {
                contentType(ContentType.Application.Json)
                setBody(LoginRequestDto(username, password))
            }
        }

    private suspend fun refresh(refreshToken: String): RefreshResponseDto =
        client.post("auth/refresh") {
            contentType(ContentType.Application.Json)
            setBody(RefreshRequestDto(refreshToken))
        }.body()

    private suspend fun callProtected(accessToken: String): Int =
        client.get("protected") { bearerAuth(accessToken) }.status.value

    @Test
    fun `login success returns the candidate`() = runTest {
        // Arrange
        val (username, password) = "candidate" to "quiz2026"

        // Act
        val result = login(username, password)

        // Assert
        assertEquals(MockUsers.candidate.username, result.getOrThrow().username)
    }

    @Test
    fun `wrong credentials map to WrongCredentials`() = runTest {
        // Arrange
        val (username, password) = "candidate" to "wrong"

        // Act
        val result = login(username, password)

        // Assert
        assertEquals(DomainError.WrongCredentials, result.exceptionOrNull())
    }

    @Test
    fun `login access token opens protected route`() = runTest {
        // Arrange
        val tokens = login("candidate", "quiz2026").getOrThrow()

        // Act
        val status = callProtected(tokens.accessToken)

        // Assert
        assertEquals(200, status)
    }

    @Test
    fun `expired access token is rejected by protected route`() = runTest {
        // Arrange
        val tokens = login("candidate", "quiz2026").getOrThrow()
        clock += ACCESS_TOKEN_LIFETIME_MS

        // Act
        val status = callProtected(tokens.accessToken)

        // Assert
        assertEquals(401, status)
    }

    @Test
    fun `refreshed access token opens protected route again`() = runTest {
        // Arrange
        val tokens = login("candidate", "quiz2026").getOrThrow()
        clock += ACCESS_TOKEN_LIFETIME_MS
        val refreshed = refresh(tokens.refreshToken)

        // Act
        val status = callProtected(refreshed.accessToken)

        // Assert
        assertEquals(200, status)
    }

    @Test
    fun `expired refresh token cannot refresh`() = runTest {
        // Arrange
        val tokens = login("candidate", "quiz2026").getOrThrow()
        clock += REFRESH_TOKEN_LIFETIME_MS

        // Act
        val status = client.post("auth/refresh") {
            contentType(ContentType.Application.Json)
            setBody(RefreshRequestDto(tokens.refreshToken))
        }.status.value

        // Assert
        assertEquals(401, status)
    }

    @Test
    fun `expired access token refreshes silently with Bearer auth`() = runTest {
        // Arrange
        val tokens = login("candidate", "quiz2026").getOrThrow()
        val storage = InMemoryTokenStorage().apply { save(AuthTokens(tokens.accessToken, tokens.refreshToken)) }
        val appClient = HttpClient(OkHttp) {
            expectSuccess = false
            engine {
                addInterceptor(
                    MockInterceptor(api.routes + protectedRoute, delayMs = { 0L }, sleep = {}, shouldFail = { false }),
                )
            }
            defaultRequest { url("https://$MOCK_HOST/") }
            install(ContentNegotiation) { json(networkJson) }
            installBearerAuth(storage, AppEventBus())
        }
        clock += ACCESS_TOKEN_LIFETIME_MS

        // Act
        val status = appClient.get("protected").status.value

        // Assert
        assertEquals(200, status)
    }
}
