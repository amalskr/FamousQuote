package com.flatrocktech.famousquote.data.remote

import com.flatrocktech.famousquote.data.local.token.AuthTokens
import com.flatrocktech.famousquote.data.local.token.InMemoryTokenStorage
import com.flatrocktech.famousquote.data.remote.dto.RefreshRequestDto
import com.flatrocktech.famousquote.domain.event.AppEvent
import com.flatrocktech.famousquote.domain.event.AppEventBus
import io.ktor.client.HttpClient
import io.ktor.client.engine.mock.MockEngine
import io.ktor.client.engine.mock.respond
import io.ktor.client.engine.mock.toByteArray
import io.ktor.client.plugins.contentnegotiation.ContentNegotiation
import io.ktor.client.plugins.defaultRequest
import io.ktor.client.request.get
import io.ktor.http.HttpHeaders
import io.ktor.http.HttpStatusCode
import io.ktor.http.headersOf
import io.ktor.serialization.kotlinx.json.json
import kotlinx.coroutines.async
import kotlinx.coroutines.launch
import kotlinx.coroutines.test.TestScope
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.awaitAll
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import java.io.IOException
import java.util.concurrent.atomic.AtomicInteger

class TokenRefreshTest {

    private val tokenStorage = InMemoryTokenStorage()
    private val eventBus = AppEventBus()

    // Small fake server: only the current access and refresh tokens are valid
    @Volatile private var validAccess = "access-1"
    @Volatile private var validRefresh = "refresh-1"
    private var refreshStatus = HttpStatusCode.OK
    private var refreshOffline = false
    private val refreshCalls = AtomicInteger()
    private val issued = AtomicInteger(1)
    @Volatile private var refreshAuthorization: String? = "not checked"

    private val jsonHeaders = headersOf(HttpHeaders.ContentType, "application/json")

    private val client = HttpClient(MockEngine) {
        engine {
            addHandler { request ->
                when (request.url.encodedPath) {
                    "/auth/refresh" -> {
                        refreshCalls.incrementAndGet()
                        if (refreshOffline) throw IOException("offline")
                        refreshAuthorization = request.headers[HttpHeaders.Authorization]
                        val body = networkJson.decodeFromString<RefreshRequestDto>(String(request.body.toByteArray()))
                        if (refreshStatus != HttpStatusCode.OK || body.refreshToken != validRefresh) {
                            respond("", if (refreshStatus != HttpStatusCode.OK) refreshStatus else HttpStatusCode.Unauthorized)
                        } else {
                            val n = issued.incrementAndGet()
                            validAccess = "access-$n"
                            validRefresh = "refresh-$n"
                            respond("""{"accessToken":"$validAccess","refreshToken":"$validRefresh"}""", HttpStatusCode.OK, jsonHeaders)
                        }
                    }
                    else ->
                        if (request.headers[HttpHeaders.Authorization] == "Bearer $validAccess") {
                            respond("""{"ok":true}""", HttpStatusCode.OK, jsonHeaders)
                        } else {
                            respond("", HttpStatusCode.Unauthorized, headersOf(HttpHeaders.WWWAuthenticate, "Bearer"))
                        }
                }
            }
        }
        defaultRequest { url("https://mock.famousquote.app/") }
        install(ContentNegotiation) { json(networkJson) }
        installBearerAuth(tokenStorage, eventBus)
    }

    // Collects every bus event for the rest of the test
    private fun TestScope.collectEvents(): List<AppEvent> {
        val events = mutableListOf<AppEvent>()
        backgroundScope.launch(UnconfinedTestDispatcher(testScheduler)) { eventBus.events.collect { events += it } }
        return events
    }

    // Saved access token is no longer accepted by the server, refresh token still is
    private suspend fun saveExpiredSession() {
        tokenStorage.save(AuthTokens("expired-access", "refresh-1"))
    }

    @Test
    fun `valid access token needs no refresh`() = runTest {
        // Arrange
        tokenStorage.save(AuthTokens("access-1", "refresh-1"))

        // Act
        val status = client.get("quotes").status

        // Assert
        assertEquals(HttpStatusCode.OK, status)
        assertEquals(0, refreshCalls.get())
    }

    @Test
    fun `expired access token is refreshed and the request retried`() = runTest {
        // Arrange
        saveExpiredSession()

        // Act
        val status = client.get("quotes").status

        // Assert
        assertEquals(HttpStatusCode.OK, status)
        assertEquals(1, refreshCalls.get())
    }

    @Test
    fun `refreshed tokens are saved`() = runTest {
        // Arrange
        saveExpiredSession()

        // Act
        client.get("quotes")

        // Assert
        assertEquals(AuthTokens("access-2", "refresh-2"), tokenStorage.saved)
    }

    @Test
    fun `parallel calls share one refresh`() = runTest {
        // Arrange
        saveExpiredSession()

        // Act
        val statuses = List(5) { async { client.get("quotes").status } }.awaitAll()

        // Assert
        assertEquals(List(5) { HttpStatusCode.OK }, statuses)
        assertEquals(1, refreshCalls.get())
    }

    @Test
    fun `refresh request carries no Bearer header`() = runTest {
        // Arrange
        saveExpiredSession()

        // Act
        client.get("quotes")

        // Assert
        assertNull(refreshAuthorization)
    }

    @Test
    fun `rejected refresh leaves the request unauthorized`() = runTest {
        // Arrange
        tokenStorage.save(AuthTokens("expired-access", "unknown-refresh"))

        // Act
        val status = client.get("quotes").status

        // Assert
        assertEquals(HttpStatusCode.Unauthorized, status)
    }

    @Test
    fun `server error on refresh leaves the request unauthorized`() = runTest {
        // Arrange
        saveExpiredSession()
        refreshStatus = HttpStatusCode.InternalServerError

        // Act
        val status = client.get("quotes").status

        // Assert
        assertEquals(HttpStatusCode.Unauthorized, status)
    }

    @Test
    fun `rejected refresh clears tokens`() = runTest {
        // Arrange
        tokenStorage.save(AuthTokens("expired-access", "unknown-refresh"))

        // Act
        client.get("quotes")

        // Assert
        assertNull(tokenStorage.saved)
    }

    @Test
    fun `rejected refresh emits SessionExpired`() = runTest {
        // Arrange
        val events = collectEvents()
        tokenStorage.save(AuthTokens("expired-access", "unknown-refresh"))

        // Act
        client.get("quotes")

        // Assert
        assertEquals(listOf(AppEvent.SessionExpired), events)
    }

    @Test
    fun `server error on refresh keeps tokens and emits nothing`() = runTest {
        // Arrange
        val events = collectEvents()
        saveExpiredSession()
        refreshStatus = HttpStatusCode.InternalServerError

        // Act
        client.get("quotes")

        // Assert
        assertEquals(AuthTokens("expired-access", "refresh-1"), tokenStorage.saved)
        assertTrue(events.isEmpty())
    }

    @Test
    fun `no connection on refresh keeps tokens and emits nothing`() = runTest {
        // Arrange
        val events = collectEvents()
        saveExpiredSession()
        refreshOffline = true

        // Act
        val result = runCatching { client.get("quotes") }

        // Assert
        assertTrue(result.exceptionOrNull() is IOException)
        assertEquals(AuthTokens("expired-access", "refresh-1"), tokenStorage.saved)
        assertTrue(events.isEmpty())
    }

    @Test
    fun `successful refresh emits nothing`() = runTest {
        // Arrange
        val events = collectEvents()
        saveExpiredSession()

        // Act
        client.get("quotes")

        // Assert
        assertTrue(events.isEmpty())
    }
}
