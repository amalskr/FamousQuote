package com.flatrocktech.famousquote.data.repository

import com.flatrocktech.famousquote.data.local.token.AuthTokens
import com.flatrocktech.famousquote.data.local.token.InMemoryTokenStorage
import com.flatrocktech.famousquote.data.remote.installBearerAuth
import com.flatrocktech.famousquote.data.remote.networkJson
import com.flatrocktech.famousquote.domain.event.AppEventBus
import com.flatrocktech.famousquote.domain.model.DomainError
import com.flatrocktech.famousquote.domain.model.User
import io.ktor.client.HttpClient
import io.ktor.client.engine.mock.MockEngine
import io.ktor.client.engine.mock.MockRequestHandleScope
import io.ktor.client.engine.mock.respond
import io.ktor.client.plugins.contentnegotiation.ContentNegotiation
import io.ktor.client.plugins.defaultRequest
import io.ktor.client.request.HttpRequestData
import io.ktor.client.request.HttpResponseData
import io.ktor.http.HttpHeaders
import io.ktor.http.HttpMethod
import io.ktor.http.HttpStatusCode
import io.ktor.http.headersOf
import io.ktor.serialization.kotlinx.json.json
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Test
import java.io.IOException

class ProfileRepositoryImplTest {

    private val userJson = """
        {"id":1,"username":"candidate","email":"candidate@famousquote.app","firstName":"Quiz","lastName":"Candidate"}
    """
    private val user = User(1, "candidate", "candidate@famousquote.app", "Quiz", "Candidate")
    private val tokenStorage = InMemoryTokenStorage()
    private var lastRequest: HttpRequestData? = null

    private fun client(
        handler: suspend MockRequestHandleScope.(HttpRequestData) -> HttpResponseData,
    ) = HttpClient(MockEngine) {
        engine {
            addHandler { request ->
                lastRequest = request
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

    @Test
    fun `profile success returns the user`() = runTest {
        // Arrange
        val repository = ProfileRepositoryImpl(clientReturning(HttpStatusCode.OK, userJson))

        // Act
        val result = repository.getProfile()

        // Assert
        assertEquals(user, result.getOrNull())
    }

    @Test
    fun `profile calls GET auth me with the Bearer token`() = runTest {
        // Arrange
        tokenStorage.save(AuthTokens("access-1", "refresh-1"))
        val repository = ProfileRepositoryImpl(clientReturning(HttpStatusCode.OK, userJson))

        // Act
        repository.getProfile()

        // Assert
        assertEquals(HttpMethod.Get, lastRequest?.method)
        assertEquals("/auth/me", lastRequest?.url?.encodedPath)
        assertEquals("Bearer access-1", lastRequest?.headers?.get(HttpHeaders.Authorization))
    }

    @Test
    fun `server error returns ServerError`() = runTest {
        // Arrange
        val repository = ProfileRepositoryImpl(clientReturning(HttpStatusCode.InternalServerError))

        // Act
        val result = repository.getProfile()

        // Assert
        assertEquals(DomainError.ServerError, result.exceptionOrNull())
    }

    @Test
    fun `no connection returns NoConnection`() = runTest {
        // Arrange
        val repository = ProfileRepositoryImpl(client { throw IOException("offline") })

        // Act
        val result = repository.getProfile()

        // Assert
        assertEquals(DomainError.NoConnection, result.exceptionOrNull())
    }

    @Test
    fun `malformed body returns Unknown`() = runTest {
        // Arrange
        val repository = ProfileRepositoryImpl(clientReturning(HttpStatusCode.OK, "not json"))

        // Act
        val result = repository.getProfile()

        // Assert
        assertEquals(DomainError.Unknown::class, result.exceptionOrNull()?.let { it::class })
    }
}
