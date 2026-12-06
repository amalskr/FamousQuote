package com.flatrocktech.famousquote.data.remote

import com.flatrocktech.famousquote.data.local.quote.InMemoryQuoteDao
import com.flatrocktech.famousquote.data.local.quote.InMemoryQuoteSyncStorage
import com.flatrocktech.famousquote.data.local.token.InMemoryTokenStorage
import com.flatrocktech.famousquote.data.remote.mock.MockInterceptor
import com.flatrocktech.famousquote.data.remote.mock.NoConnectionInterceptor
import com.flatrocktech.famousquote.data.remote.mock.NoConnectionSwitch
import com.flatrocktech.famousquote.data.remote.mock.auth.ACCESS_TOKEN_LIFETIME_MS
import com.flatrocktech.famousquote.data.remote.mock.auth.MockAuthApi
import com.flatrocktech.famousquote.data.remote.mock.auth.MockTokenStore
import com.flatrocktech.famousquote.data.remote.mock.quotes.MockQuotesApi
import com.flatrocktech.famousquote.data.remote.mock.quotes.QUOTES_ASSET
import com.flatrocktech.famousquote.data.repository.AuthRepositoryImpl
import com.flatrocktech.famousquote.data.repository.QuoteRepositoryImpl
import com.flatrocktech.famousquote.domain.event.AppEvent
import com.flatrocktech.famousquote.domain.event.AppEventBus
import com.flatrocktech.famousquote.domain.model.DomainError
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
import org.junit.Assert.assertTrue
import org.junit.Test
import java.io.File

// The debug no connection switch on the real network stack: OkHttp, mock API and Bearer auth
class SimulatedNoConnectionTest {

    private val switch = NoConnectionSwitch()
    private var now = 1_000_000L
    private val mockTokens = MockTokenStore(now = { now })
    private val tokenStorage = InMemoryTokenStorage()
    private val eventBus = AppEventBus()
    private val quoteDao = InMemoryQuoteDao()

    // Every path the app tries to call, recorded before the no connection check
    private val attemptedPaths = mutableListOf<String>()
    private val recordAttempts = Interceptor { chain ->
        attemptedPaths += chain.request().url.encodedPath
        chain.proceed(chain.request())
    }

    // Same order as the app client; the mock has no delay and no random 500s here
    private val client = HttpClient(OkHttp) {
        engine {
            addInterceptor(recordAttempts)
            addInterceptor(NoConnectionInterceptor(switch))
            addInterceptor(
                MockInterceptor(
                    routes = MockAuthApi(mockTokens, networkJson).routes +
                        MockQuotesApi(mockTokens, networkJson) { File("src/main/assets/$QUOTES_ASSET").readText() }.routes,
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
    private val quoteRepo = QuoteRepositoryImpl(client, quoteDao, InMemoryQuoteSyncStorage())

    // Collects every app event sent while the test runs
    private fun TestScope.collectEvents(): List<AppEvent> {
        val events = mutableListOf<AppEvent>()
        backgroundScope.launch(UnconfinedTestDispatcher(testScheduler)) { eventBus.events.collect { events += it } }
        return events
    }

    @Test
    fun `switch on makes login fail with no connection`() = runTest {
        // Arrange
        switch.set(true)

        // Act
        val result = authRepo.login("candidate", "quiz2026")

        // Assert
        assertEquals(DomainError.NoConnection, result.exceptionOrNull())
    }

    @Test
    fun `switch on makes quote sync fail with no connection`() = runTest {
        // Arrange
        authRepo.login("candidate", "quiz2026")
        switch.set(true)

        // Act
        val result = quoteRepo.syncQuotes()

        // Assert
        assertEquals(DomainError.NoConnection, result.exceptionOrNull())
    }

    @Test
    fun `switch on saves no quotes`() = runTest {
        // Arrange
        authRepo.login("candidate", "quiz2026")
        switch.set(true)

        // Act
        quoteRepo.syncQuotes()

        // Assert
        assertEquals(0, quoteDao.count())
    }

    @Test
    fun `switch on then off lets the next call succeed`() = runTest {
        // Arrange
        switch.set(true)
        authRepo.login("candidate", "quiz2026")
        switch.set(false)

        // Act
        val result = authRepo.login("candidate", "quiz2026")

        // Assert
        assertTrue(result.isSuccess)
    }

    @Test
    fun `switch on with an expired token does not try a token refresh`() = runTest {
        // Arrange
        authRepo.login("candidate", "quiz2026")
        now += ACCESS_TOKEN_LIFETIME_MS + 1
        switch.set(true)

        // Act
        quoteRepo.syncQuotes()

        // Assert
        assertFalse("/auth/refresh" in attemptedPaths)
    }

    @Test
    fun `switch on with an expired token keeps the user logged in`() = runTest {
        // Arrange
        val events = collectEvents()
        authRepo.login("candidate", "quiz2026")
        now += ACCESS_TOKEN_LIFETIME_MS + 1
        switch.set(true)

        // Act
        quoteRepo.syncQuotes()

        // Assert
        assertTrue(authRepo.isLoggedIn())
        assertTrue(AppEvent.SessionExpired !in events)
    }
}
