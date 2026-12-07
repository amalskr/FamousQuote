package com.flatrocktech.famousquote.data.remote

import com.flatrocktech.famousquote.domain.model.DomainError
import io.ktor.client.HttpClient
import io.ktor.client.engine.mock.MockEngine
import io.ktor.client.engine.mock.respond
import io.ktor.client.plugins.contentnegotiation.ContentNegotiation
import io.ktor.client.request.get
import io.ktor.http.HttpHeaders
import io.ktor.http.HttpStatusCode
import io.ktor.http.headersOf
import io.ktor.serialization.kotlinx.json.json
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.test.runTest
import kotlinx.serialization.Serializable
import org.junit.Assert.assertEquals
import org.junit.Assert.assertSame
import org.junit.Assert.assertTrue
import org.junit.Test
import java.io.IOException
import java.net.SocketTimeoutException
import java.net.UnknownHostException

class ErrorMapperTest {

    @Serializable
    data class Pong(val pong: Boolean)

    private fun clientReturning(status: HttpStatusCode, body: String = "") = HttpClient(MockEngine) {
        engine {
            addHandler {
                respond(body, status, headersOf(HttpHeaders.ContentType, "application/json"))
            }
        }
        install(ContentNegotiation) { json(networkJson) }
    }

    @Test
    fun `success status maps to null`() {
        // Arrange
        val statuses = listOf(HttpStatusCode.OK, HttpStatusCode.Created, HttpStatusCode.NoContent)

        // Act
        val errors = statuses.map { it.toDomainError() }

        // Assert
        assertEquals(listOf(null, null, null), errors)
    }

    @Test
    fun `401 maps to wrong credentials`() {
        // Arrange
        val status = HttpStatusCode.Unauthorized

        // Act
        val error = status.toDomainError()

        // Assert
        assertEquals(DomainError.WrongCredentials, error)
    }

    @Test
    fun `5xx maps to server error`() {
        // Arrange
        val statuses = listOf(HttpStatusCode.InternalServerError, HttpStatusCode.ServiceUnavailable)

        // Act
        val errors = statuses.map { it.toDomainError() }

        // Assert
        assertEquals(listOf(DomainError.ServerError, DomainError.ServerError), errors)
    }

    @Test
    fun `other status maps to unknown`() {
        // Arrange
        val statuses = listOf(HttpStatusCode.NotFound, HttpStatusCode.BadRequest)

        // Act
        val errors = statuses.map { it.toDomainError() }

        // Assert
        assertTrue(errors.all { it is DomainError.Unknown })
    }

    @Test
    fun `IO exceptions map to no connection`() {
        // Arrange
        val exceptions = listOf(IOException(), UnknownHostException(), SocketTimeoutException())

        // Act
        val errors = exceptions.map { it.toDomainError() }

        // Assert
        assertTrue(errors.all { it == DomainError.NoConnection })
    }

    @Test
    fun `other exceptions map to unknown with cause`() {
        // Arrange
        val cause = IllegalStateException("boom")

        // Act
        val error = cause.toDomainError()

        // Assert
        assertTrue(error is DomainError.Unknown)
        assertSame(cause, error.cause)
    }

    @Test
    fun `domain error stays the same`() {
        // Arrange
        val original = DomainError.ServerError

        // Act
        val error = original.toDomainError()

        // Assert
        assertSame(original, error)
    }

    @Test
    fun `safeApiCall returns parsed body on success`() = runTest {
        // Arrange
        val client = clientReturning(HttpStatusCode.OK, """{"pong":true}""")

        // Act
        val result = safeApiCall<Pong> { client.get("/ping") }

        // Assert
        assertEquals(Pong(true), result.getOrNull())
    }

    @Test
    fun `safeApiCall returns domain error for bad status`() = runTest {
        // Arrange
        val client = clientReturning(HttpStatusCode.InternalServerError, """{"message":"Server error"}""")

        // Act
        val result = safeApiCall<Pong> { client.get("/ping") }

        // Assert
        assertEquals(DomainError.ServerError, result.exceptionOrNull())
    }

    @Test
    fun `safeApiCall maps thrown IOException to no connection`() = runTest {
        // Arrange
        val offline = IOException("offline")

        // Act
        val result = safeApiCall<Pong> { throw offline }

        // Assert
        assertEquals(DomainError.NoConnection, result.exceptionOrNull())
    }

    @Test
    fun `safeApiCall maps bad body to unknown`() = runTest {
        // Arrange
        val client = clientReturning(HttpStatusCode.OK, "not json")

        // Act
        val result = safeApiCall<Pong> { client.get("/ping") }

        // Assert
        assertTrue(result.exceptionOrNull() is DomainError.Unknown)
    }

    @Test
    fun `safeApiCall rethrows cancellation`() = runTest {
        // Arrange
        val cancellation = CancellationException("cancelled")

        // Act
        val thrown = runCatching { safeApiCall<Pong> { throw cancellation } }.exceptionOrNull()

        // Assert
        assertSame(cancellation, thrown)
    }
}
