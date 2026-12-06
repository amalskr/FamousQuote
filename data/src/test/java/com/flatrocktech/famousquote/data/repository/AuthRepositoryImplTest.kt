package com.flatrocktech.famousquote.data.repository

import com.flatrocktech.famousquote.data.local.token.AuthTokens
import com.flatrocktech.famousquote.data.local.token.InMemoryTokenStorage
import com.flatrocktech.famousquote.data.local.token.TokenStorage
import com.flatrocktech.famousquote.data.remote.installBearerAuth
import com.flatrocktech.famousquote.data.remote.networkJson
import com.flatrocktech.famousquote.domain.event.AppEventBus
import com.flatrocktech.famousquote.domain.model.DomainError
import com.flatrocktech.famousquote.domain.model.User
import io.ktor.client.HttpClient
import io.ktor.client.engine.mock.MockEngine
import io.ktor.client.engine.mock.MockRequestHandleScope
import io.ktor.client.engine.mock.respond
import io.ktor.client.engine.mock.toByteArray
import io.ktor.client.plugins.contentnegotiation.ContentNegotiation
import io.ktor.client.plugins.defaultRequest
import io.ktor.client.request.HttpRequestData
import io.ktor.client.request.HttpResponseData
import io.ktor.client.request.get
import io.ktor.http.HttpHeaders
import io.ktor.http.HttpMethod
import io.ktor.http.HttpStatusCode
import io.ktor.http.headersOf
import io.ktor.serialization.kotlinx.json.json
import kotlinx.coroutines.test.runTest
import kotlinx.serialization.json.Json
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import java.io.IOException

class AuthRepositoryImplTest {

    private val loginJson = """
        {"id":1,"username":"candidate","email":"candidate@famousquote.app",
         "firstName":"Quiz","lastName":"Candidate","accessToken":"access-1","refreshToken":"refresh-1"}
    """
    private val user = User(1, "candidate", "candidate@famousquote.app", "Quiz", "Candidate")
    private val tokenStorage = InMemoryTokenStorage()
    private val requests = mutableListOf<HttpRequestData>()
    private var lastRequest: HttpRequestData? = null
    private var lastBody: String? = null

    private fun client(
        handler: suspend MockRequestHandleScope.(HttpRequestData) -> HttpResponseData,
    ) = HttpClient(MockEngine) {
        engine {
            addHandler { request ->
                requests += request
                lastRequest = request
                lastBody = String(request.body.toByteArray())
                handler(request)
            }
        }
        defaultRequest { url("https://mock.famousquote.app/") }
        install(ContentNegotiation) { json(networkJson) }
        installBearerAuth(tokenStorage, AppEventBus())
    }

    private fun clientReturning(status: HttpStatusCode, body: String = "") = client {
        respond(body, status, headersOf(HttpHeaders.ContentType, "application/json"))
    }

    private fun repository(client: HttpClient, storage: TokenStorage = tokenStorage) =
        AuthRepositoryImpl(client, storage)

    @Test
    fun `login success returns the user`() = runTest {
        // Arrange
        val repository = repository(clientReturning(HttpStatusCode.OK, loginJson))

        // Act
        val result = repository.login("candidate", "quiz2026")

        // Assert
        assertEquals(user, result.getOrNull())
    }

    @Test
    fun `login success saves both tokens`() = runTest {
        // Arrange
        val repository = repository(clientReturning(HttpStatusCode.OK, loginJson))

        // Act
        repository.login("candidate", "quiz2026")

        // Assert
        assertEquals(AuthTokens("access-1", "refresh-1"), tokenStorage.saved)
    }

    @Test
    fun `login posts credentials as JSON to auth login`() = runTest {
        // Arrange
        val repository = repository(clientReturning(HttpStatusCode.OK, loginJson))

        // Act
        repository.login("candidate", "quiz2026")

        // Assert
        assertEquals(HttpMethod.Post, lastRequest?.method)
        assertEquals("/auth/login", lastRequest?.url?.encodedPath)
        assertEquals(
            Json.parseToJsonElement("""{"username":"candidate","password":"quiz2026"}"""),
            Json.parseToJsonElement(lastBody!!),
        )
    }

    @Test
    fun `wrong credentials return WrongCredentials`() = runTest {
        // Arrange
        val repository = repository(clientReturning(HttpStatusCode.Unauthorized, """{"message":"Invalid credentials"}"""))

        // Act
        val result = repository.login("candidate", "wrong")

        // Assert
        assertEquals(DomainError.WrongCredentials, result.exceptionOrNull())
    }

    @Test
    fun `failed login saves no tokens`() = runTest {
        // Arrange
        val repository = repository(clientReturning(HttpStatusCode.Unauthorized))

        // Act
        repository.login("candidate", "wrong")

        // Assert
        assertNull(tokenStorage.saved)
    }

    @Test
    fun `server error returns ServerError`() = runTest {
        // Arrange
        val repository = repository(clientReturning(HttpStatusCode.InternalServerError))

        // Act
        val result = repository.login("candidate", "quiz2026")

        // Assert
        assertEquals(DomainError.ServerError, result.exceptionOrNull())
    }

    @Test
    fun `no connection returns NoConnection`() = runTest {
        // Arrange
        val repository = repository(client { throw IOException("offline") })

        // Act
        val result = repository.login("candidate", "quiz2026")

        // Assert
        assertEquals(DomainError.NoConnection, result.exceptionOrNull())
    }

    @Test
    fun `token save failure returns Unknown`() = runTest {
        // Arrange
        val repository = repository(clientReturning(HttpStatusCode.OK, loginJson), InMemoryTokenStorage(failOnSave = true))

        // Act
        val result = repository.login("candidate", "quiz2026")

        // Assert
        assertTrue(result.exceptionOrNull() is DomainError.Unknown)
    }

    @Test
    fun `logout clears tokens`() = runTest {
        // Arrange
        tokenStorage.save(AuthTokens("access-1", "refresh-1"))
        val repository = repository(clientReturning(HttpStatusCode.OK))

        // Act
        repository.logout()

        // Assert
        assertNull(tokenStorage.saved)
    }

    @Test
    fun `logout posts to auth logout with the access token`() = runTest {
        // Arrange
        tokenStorage.save(AuthTokens("access-1", "refresh-1"))
        val repository = repository(clientReturning(HttpStatusCode.NoContent))

        // Act
        repository.logout()

        // Assert
        assertEquals(HttpMethod.Post, lastRequest?.method)
        assertEquals("/auth/logout", lastRequest?.url?.encodedPath)
        assertEquals("Bearer access-1", lastRequest?.headers?.get(HttpHeaders.Authorization))
    }

    @Test
    fun `logout clears tokens when the server fails`() = runTest {
        // Arrange
        tokenStorage.save(AuthTokens("access-1", "refresh-1"))
        val repository = repository(clientReturning(HttpStatusCode.InternalServerError))

        // Act
        repository.logout()

        // Assert
        assertNull(tokenStorage.saved)
    }

    @Test
    fun `logout clears tokens when offline`() = runTest {
        // Arrange
        tokenStorage.save(AuthTokens("access-1", "refresh-1"))
        val repository = repository(client { throw IOException("offline") })

        // Act
        repository.logout()

        // Assert
        assertNull(tokenStorage.saved)
    }

    @Test
    fun `logged in when tokens are saved`() = runTest {
        // Arrange
        tokenStorage.save(AuthTokens("access-1", "refresh-1"))
        val repository = repository(clientReturning(HttpStatusCode.OK))

        // Act
        val loggedIn = repository.isLoggedIn()

        // Assert
        assertTrue(loggedIn)
    }

    // A new repository and client stand in for the next app launch, the token storage is kept
    @Test
    fun `login session is still there on next launch`() = runTest {
        // Arrange
        repository(clientReturning(HttpStatusCode.OK, loginJson)).login("candidate", "quiz2026")
        val nextLaunch = repository(clientReturning(HttpStatusCode.OK))

        // Act
        val loggedIn = nextLaunch.isLoggedIn()

        // Assert
        assertTrue(loggedIn)
    }

    @Test
    fun `failed login leaves user logged out on next launch`() = runTest {
        // Arrange
        repository(clientReturning(HttpStatusCode.Unauthorized)).login("candidate", "wrong")
        val nextLaunch = repository(clientReturning(HttpStatusCode.OK))

        // Act
        val loggedIn = nextLaunch.isLoggedIn()

        // Assert
        assertFalse(loggedIn)
    }

    @Test
    fun `not logged in when no tokens are saved`() = runTest {
        // Arrange
        val repository = repository(clientReturning(HttpStatusCode.OK))

        // Act
        val loggedIn = repository.isLoggedIn()

        // Assert
        assertFalse(loggedIn)
    }

    @Test
    fun `requests after login carry the new access token`() = runTest {
        // Arrange
        val client = clientReturning(HttpStatusCode.OK, loginJson)
        val repository = repository(client)
        repository.login("candidate", "quiz2026")

        // Act
        client.get("quotes")

        // Assert
        assertEquals("Bearer access-1", requests.last().headers[HttpHeaders.Authorization])
    }

    @Test
    fun `requests after logout carry no token`() = runTest {
        // Arrange
        tokenStorage.save(AuthTokens("old-access", "old-refresh"))
        val client = clientReturning(HttpStatusCode.OK)
        val repository = repository(client)
        client.get("quotes")
        repository.logout()

        // Act
        client.get("quotes")

        // Assert
        assertNull(requests.last().headers[HttpHeaders.Authorization])
    }

    @Test
    fun `new login replaces the cached token`() = runTest {
        // Arrange
        tokenStorage.save(AuthTokens("old-access", "old-refresh"))
        val client = clientReturning(HttpStatusCode.OK, loginJson)
        val repository = repository(client)
        client.get("quotes")
        repository.login("candidate", "quiz2026")

        // Act
        client.get("quotes")

        // Assert
        assertEquals("Bearer access-1", requests.last().headers[HttpHeaders.Authorization])
    }
}
