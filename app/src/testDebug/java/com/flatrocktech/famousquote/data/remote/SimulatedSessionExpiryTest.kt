package com.flatrocktech.famousquote.data.remote

import com.flatrocktech.famousquote.data.local.token.InMemoryTokenStorage
import com.flatrocktech.famousquote.data.remote.mock.ExpireSessionInterceptor
import com.flatrocktech.famousquote.data.remote.mock.ExpireSessionSwitch
import com.flatrocktech.famousquote.data.remote.mock.MockInterceptor
import com.flatrocktech.famousquote.data.remote.mock.NoConnectionInterceptor
import com.flatrocktech.famousquote.data.remote.mock.NoConnectionSwitch
import com.flatrocktech.famousquote.data.remote.mock.auth.ACCESS_TOKEN_LIFETIME_MS
import com.flatrocktech.famousquote.data.remote.mock.auth.MockAuthApi
import com.flatrocktech.famousquote.data.remote.mock.auth.MockTokenStore
import com.flatrocktech.famousquote.data.repository.AuthRepositoryImpl
import com.flatrocktech.famousquote.data.repository.ProfileRepositoryImpl
import com.flatrocktech.famousquote.domain.event.AppEvent
import com.flatrocktech.famousquote.domain.event.AppEventBus
import io.ktor.client.HttpClient
import io.ktor.client.engine.okhttp.OkHttp
import io.ktor.client.plugins.contentnegotiation.ContentNegotiation
import io.ktor.client.plugins.defaultRequest
import io.ktor.serialization.kotlinx.json.json
import kotlinx.coroutines.launch
import kotlinx.coroutines.test.TestScope
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.runTest
import okhttp3.Interceptor
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

// The debug "Expire session" action on the real network stack: OkHttp, mock API and Bearer auth
class SimulatedSessionExpiryTest {

    private val expireSwitch = ExpireSessionSwitch()
    private val noConnectionSwitch = NoConnectionSwitch()
    private var now = 1_000_000L
    private val mockTokens = MockTokenStore(now = { now })
    private val tokenStorage = InMemoryTokenStorage()
    private val eventBus = AppEventBus()

    // Path and status of every call, recorded around the debug interceptors
    private val calls = mutableListOf<Pair<String, Int>>()
    private val recordCalls = Interceptor { chain ->
        chain.proceed(chain.request()).also { calls += chain.request().url.encodedPath to it.code }
    }

    // Same order as the app client; the mock has no delay and no random 500s here
    private val client = HttpClient(OkHttp) {
        engine {
            addInterceptor(NoConnectionInterceptor(noConnectionSwitch))
            addInterceptor(recordCalls)
            addInterceptor(ExpireSessionInterceptor(expireSwitch))
            addInterceptor(
                MockInterceptor(
                    routes = MockAuthApi(mockTokens, networkJson).routes,
                    delayMs = { 0 },
                    shouldFail = { false },
                ),
            )
        }
        defaultRequest { url("https://mock.famousquote.app/") }
        install(ContentNegotiation) { json(networkJson) }
        installBearerAuth(tokenStorage, eventBus)
    }

    private val authRepo = AuthRepositoryImpl(client, tokenStorage)
    private val profileRepo = ProfileRepositoryImpl(client)

    // Collects every app event sent while the test runs
    private fun TestScope.collectEvents(): List<AppEvent> {
        val events = mutableListOf<AppEvent>()
        backgroundScope.launch(UnconfinedTestDispatcher(testScheduler)) { eventBus.events.collect { events += it } }
        return events
    }

    @Test
    fun `armed rejects the authorized call and then the refresh`() = runTest {
        // Arrange
        authRepo.login("candidate", "quiz2026")
        calls.clear()
        expireSwitch.arm()

        // Act
        profileRepo.getProfile()

        // Assert
        assertEquals(listOf("/auth/me" to 401, "/auth/refresh" to 401), calls)
    }

    @Test
    fun `armed clears the tokens and emits SessionExpired once`() = runTest {
        // Arrange
        val events = collectEvents()
        authRepo.login("candidate", "quiz2026")
        expireSwitch.arm()

        // Act
        val result = profileRepo.getProfile()

        // Assert
        assertTrue(result.isFailure)
        assertNull(tokenStorage.tokens())
        assertEquals(listOf(AppEvent.SessionExpired), events)
    }

    @Test
    fun `flag turns off after the rejected refresh`() = runTest {
        // Arrange
        authRepo.login("candidate", "quiz2026")
        expireSwitch.arm()

        // Act
        profileRepo.getProfile()

        // Assert
        assertFalse(expireSwitch.expireArmed)
    }

    @Test
    fun `after expiry a new login works and the next calls succeed`() = runTest {
        // Arrange
        authRepo.login("candidate", "quiz2026")
        expireSwitch.arm()
        profileRepo.getProfile()

        // Act
        val login = authRepo.login("candidate", "quiz2026")
        val profile = profileRepo.getProfile()

        // Assert
        assertTrue(login.isSuccess)
        assertEquals("candidate", profile.getOrThrow().username)
    }

    @Test
    fun `not armed an expired access token still refreshes silently`() = runTest {
        // Arrange
        val events = collectEvents()
        authRepo.login("candidate", "quiz2026")
        now += ACCESS_TOKEN_LIFETIME_MS + 1

        // Act
        val profile = profileRepo.getProfile()

        // Assert
        assertTrue(profile.isSuccess)
        assertTrue(authRepo.isLoggedIn())
        assertTrue(events.isEmpty())
    }

    @Test
    fun `armed with no connection keeps the user logged in and stays armed`() = runTest {
        // Arrange
        val events = collectEvents()
        authRepo.login("candidate", "quiz2026")
        noConnectionSwitch.set(true)
        expireSwitch.arm()

        // Act
        profileRepo.getProfile()

        // Assert
        assertTrue(authRepo.isLoggedIn())
        assertTrue(events.isEmpty())
        assertTrue(expireSwitch.expireArmed)
    }

    @Test
    fun `armed with no connection logs out on the next call once connection is back`() = runTest {
        // Arrange
        val events = collectEvents()
        authRepo.login("candidate", "quiz2026")
        noConnectionSwitch.set(true)
        expireSwitch.arm()
        profileRepo.getProfile()
        noConnectionSwitch.set(false)

        // Act
        profileRepo.getProfile()

        // Assert
        assertNull(tokenStorage.tokens())
        assertEquals(listOf(AppEvent.SessionExpired), events)
    }
}
