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
import org.junit.Assert.assertNull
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
        assertNull(HttpStatusCode.OK.toDomainError())
        assertNull(HttpStatusCode.Created.toDomainError())
    }

    @Test
    fun `401 maps to wrong credentials`() {
        assertEquals(DomainError.WrongCredentials, HttpStatusCode.Unauthorized.toDomainError())
    }

    @Test
    fun `5xx maps to server error`() {
        assertEquals(DomainError.ServerError, HttpStatusCode.InternalServerError.toDomainError())
        assertEquals(DomainError.ServerError, HttpStatusCode.ServiceUnavailable.toDomainError())
    }

    @Test
    fun `other status maps to unknown`() {
        assertTrue(HttpStatusCode.NotFound.toDomainError() is DomainError.Unknown)
        assertTrue(HttpStatusCode.BadRequest.toDomainError() is DomainError.Unknown)
    }

    @Test
    fun `IO exceptions map to no connection`() {
        assertEquals(DomainError.NoConnection, IOException().toDomainError())
        assertEquals(DomainError.NoConnection, UnknownHostException().toDomainError())
        assertEquals(DomainError.NoConnection, SocketTimeoutException().toDomainError())
    }

    @Test
    fun `other exceptions map to unknown with cause`() {
        val cause = IllegalStateException("boom")
        val error = cause.toDomainError()
        assertTrue(error is DomainError.Unknown)
        assertSame(cause, error.cause)
    }

    @Test
    fun `domain error stays the same`() {
        assertSame(DomainError.ServerError, DomainError.ServerError.toDomainError())
    }

    @Test
    fun `safeApiCall returns parsed body on success`() = runTest {
        val client = clientReturning(HttpStatusCode.OK, """{"pong":true}""")
        val result = safeApiCall<Pong> { client.get("/ping") }
        assertEquals(Pong(true), result.getOrNull())
    }

    @Test
    fun `safeApiCall returns domain error for bad status`() = runTest {
        val client = clientReturning(HttpStatusCode.InternalServerError, """{"message":"Server error"}""")
        val result = safeApiCall<Pong> { client.get("/ping") }
        assertEquals(DomainError.ServerError, result.exceptionOrNull())
    }

    @Test
    fun `safeApiCall maps thrown IOException to no connection`() = runTest {
        val result = safeApiCall<Pong> { throw IOException("offline") }
        assertEquals(DomainError.NoConnection, result.exceptionOrNull())
    }

    @Test
    fun `safeApiCall maps bad body to unknown`() = runTest {
        val client = clientReturning(HttpStatusCode.OK, "not json")
        val result = safeApiCall<Pong> { client.get("/ping") }
        assertTrue(result.exceptionOrNull() is DomainError.Unknown)
    }

    @Test(expected = CancellationException::class)
    fun `safeApiCall rethrows cancellation`() = runTest {
        safeApiCall<Pong> { throw CancellationException("cancelled") }
    }
}
