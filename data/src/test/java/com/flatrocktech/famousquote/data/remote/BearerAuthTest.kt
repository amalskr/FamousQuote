package com.flatrocktech.famousquote.data.remote

import com.flatrocktech.famousquote.data.local.token.AuthTokens
import com.flatrocktech.famousquote.data.local.token.InMemoryTokenStorage
import com.flatrocktech.famousquote.domain.event.AppEventBus
import io.ktor.client.HttpClient
import io.ktor.client.engine.mock.MockEngine
import io.ktor.client.engine.mock.respondOk
import io.ktor.client.plugins.defaultRequest
import io.ktor.client.request.get
import io.ktor.client.request.post
import io.ktor.http.HttpHeaders
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class BearerAuthTest {

    private val tokenStorage = InMemoryTokenStorage()
    private var authorization: String? = null

    private val client = HttpClient(MockEngine) {
        engine {
            addHandler { request ->
                authorization = request.headers[HttpHeaders.Authorization]
                respondOk()
            }
        }
        defaultRequest { url("https://mock.famousquote.app/") }
        installBearerAuth(tokenStorage, AppEventBus())
    }

    @Test
    fun `saved access token is sent as Bearer header`() = runTest {
        // Arrange
        tokenStorage.save(AuthTokens("access-1", "refresh-1"))

        // Act
        client.get("quotes")

        // Assert
        assertEquals("Bearer access-1", authorization)
    }

    @Test
    fun `no saved tokens sends no header`() = runTest {
        // Arrange
        tokenStorage.clear()

        // Act
        client.get("quotes")

        // Assert
        assertNull(authorization)
    }

    @Test
    fun `login request carries no token`() = runTest {
        // Arrange
        tokenStorage.save(AuthTokens("access-1", "refresh-1"))

        // Act
        client.post("auth/login")

        // Assert
        assertNull(authorization)
    }

    @Test
    fun `refresh request carries no token`() = runTest {
        // Arrange
        tokenStorage.save(AuthTokens("access-1", "refresh-1"))

        // Act
        client.post("auth/refresh")

        // Assert
        assertNull(authorization)
    }
}
