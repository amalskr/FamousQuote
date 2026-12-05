package com.flatrocktech.famousquote.data.repository

import com.flatrocktech.famousquote.data.local.quote.InMemoryQuoteDao
import com.flatrocktech.famousquote.data.local.quote.InMemoryQuoteSyncStorage
import com.flatrocktech.famousquote.data.local.quote.QuoteEntity
import com.flatrocktech.famousquote.data.local.token.AuthTokens
import com.flatrocktech.famousquote.data.local.token.InMemoryTokenStorage
import com.flatrocktech.famousquote.data.remote.dto.QuoteDto
import com.flatrocktech.famousquote.data.remote.dto.QuotesPageDto
import com.flatrocktech.famousquote.data.remote.installBearerAuth
import com.flatrocktech.famousquote.data.remote.networkJson
import com.flatrocktech.famousquote.domain.event.AppEventBus
import com.flatrocktech.famousquote.domain.model.DomainError
import com.flatrocktech.famousquote.domain.model.Quote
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
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import java.io.IOException

class QuoteRepositoryImplTest {

    private val serverQuotes = (1..75).map { QuoteDto(id = it, quote = "Quote $it", author = "Author $it") }
    private val storedQuotes = serverQuotes.map { QuoteEntity(it.id, it.quote, it.author) }

    private val tokenStorage = InMemoryTokenStorage()
    private val quoteDao = InMemoryQuoteDao()
    private val syncStorage = InMemoryQuoteSyncStorage()
    private val requests = mutableListOf<HttpRequestData>()

    private fun client(
        handler: suspend MockRequestHandleScope.(HttpRequestData) -> HttpResponseData,
    ) = HttpClient(MockEngine) {
        engine {
            addHandler { request ->
                requests += request
                handler(request)
            }
        }
        defaultRequest { url("https://mock.famousquote.app/") }
        install(ContentNegotiation) { json(networkJson) }
        installBearerAuth(tokenStorage, AppEventBus())
    }

    // Serves one page of quotes like the mock API
    private fun MockRequestHandleScope.servePage(
        request: HttpRequestData,
        quotes: List<QuoteDto> = serverQuotes,
        total: Int = quotes.size,
    ): HttpResponseData {
        val limit = request.url.parameters["limit"]!!.toInt()
        val skip = request.url.parameters["skip"]!!.toInt()
        val page = QuotesPageDto(quotes.drop(skip).take(limit), total, skip, limit)
        return respond(
            networkJson.encodeToString(page),
            HttpStatusCode.OK,
            headersOf(HttpHeaders.ContentType, "application/json"),
        )
    }

    private fun repository(client: HttpClient) = QuoteRepositoryImpl(client, quoteDao, syncStorage)

    private val pagingClient get() = client { servePage(it) }

    private val offlineClient get() = client { throw IOException("offline") }

    @Test
    fun `sync stores every quote from all pages`() = runTest {
        // Arrange
        val repository = repository(pagingClient)

        // Act
        val result = repository.syncQuotes()

        // Assert
        assertTrue(result.isSuccess)
        assertEquals(storedQuotes, quoteDao.all)
    }

    @Test
    fun `sync requests pages in order with the page size`() = runTest {
        // Arrange
        val repository = repository(pagingClient)

        // Act
        repository.syncQuotes()

        // Assert
        val skips = requests.map { it.url.parameters["skip"] }
        val limits = requests.map { it.url.parameters["limit"] }.distinct()
        assertEquals(listOf("0", "30", "60"), skips)
        assertEquals(listOf(QUOTES_PAGE_SIZE.toString()), limits)
    }

    @Test
    fun `sync calls GET quotes with the Bearer token`() = runTest {
        // Arrange
        tokenStorage.save(AuthTokens("access-1", "refresh-1"))
        val repository = repository(pagingClient)

        // Act
        repository.syncQuotes()

        // Assert
        val request = requests.first()
        assertEquals(HttpMethod.Get, request.method)
        assertEquals("/quotes", request.url.encodedPath)
        assertEquals("Bearer access-1", request.headers[HttpHeaders.Authorization])
    }

    @Test
    fun `sync with an exact last page stops without an extra call`() = runTest {
        // Arrange
        val quotes = serverQuotes.take(60)
        val repository = repository(client { servePage(it, quotes) })

        // Act
        repository.syncQuotes()

        // Assert
        assertEquals(2, requests.size)
        assertEquals(60, quoteDao.count())
    }

    @Test
    fun `sync of an empty server stores nothing and succeeds`() = runTest {
        // Arrange
        val repository = repository(client { servePage(it, emptyList()) })

        // Act
        val result = repository.syncQuotes()

        // Assert
        assertTrue(result.isSuccess)
        assertEquals(0, quoteDao.count())
    }

    @Test
    fun `sync stops on an empty page even when total says more`() = runTest {
        // Arrange
        val repository = repository(client { servePage(it, serverQuotes, total = 1_000) })

        // Act
        val result = repository.syncQuotes()

        // Assert
        assertTrue(result.isSuccess)
        assertEquals(75, quoteDao.count())
    }

    @Test
    fun `completed sync is marked as synced`() = runTest {
        // Arrange
        val repository = repository(pagingClient)

        // Act
        repository.syncQuotes()

        // Assert
        assertTrue(syncStorage.isSynced())
    }

    @Test
    fun `sync after a completed sync makes no calls`() = runTest {
        // Arrange
        val repository = repository(pagingClient)
        repository.syncQuotes()
        requests.clear()

        // Act
        val result = repository.syncQuotes()

        // Assert
        assertTrue(result.isSuccess)
        assertTrue(requests.isEmpty())
    }

    @Test
    fun `already synced skips the server even with no connection`() = runTest {
        // Arrange
        syncStorage.setSynced(true)
        val repository = repository(client { throw IOException("offline") })

        // Act
        val result = repository.syncQuotes()

        // Assert
        assertTrue(result.isSuccess)
        assertTrue(requests.isEmpty())
    }

    @Test
    fun `quotes left by a failed sync do not count as synced`() = runTest {
        // Arrange
        quoteDao.upsertAll(storedQuotes.take(30))
        val repository = repository(pagingClient)

        // Act
        repository.syncQuotes()

        // Assert
        assertEquals(storedQuotes, quoteDao.all)
        assertTrue(syncStorage.isSynced())
    }

    @Test
    fun `server error on a page returns ServerError`() = runTest {
        // Arrange
        val repository = repository(client { respond("", HttpStatusCode.InternalServerError) })

        // Act
        val result = repository.syncQuotes()

        // Assert
        assertEquals(DomainError.ServerError, result.exceptionOrNull())
    }

    @Test
    fun `no connection returns NoConnection`() = runTest {
        // Arrange
        val repository = repository(client { throw IOException("offline") })

        // Act
        val result = repository.syncQuotes()

        // Assert
        assertEquals(DomainError.NoConnection, result.exceptionOrNull())
    }

    @Test
    fun `failed page keeps the pages saved before it`() = runTest {
        // Arrange
        val repository = repository(client { request ->
            if (request.url.parameters["skip"] == "60") respond("", HttpStatusCode.InternalServerError)
            else servePage(request)
        })

        // Act
        repository.syncQuotes()

        // Assert
        assertEquals(storedQuotes.take(60), quoteDao.all)
    }

    @Test
    fun `failed page is not marked as synced`() = runTest {
        // Arrange
        val repository = repository(client { request ->
            if (request.url.parameters["skip"] == "60") respond("", HttpStatusCode.InternalServerError)
            else servePage(request)
        })

        // Act
        repository.syncQuotes()

        // Assert
        assertFalse(syncStorage.isSynced())
    }

    @Test
    fun `failed page stops the sync`() = runTest {
        // Arrange
        val repository = repository(client { request ->
            if (request.url.parameters["skip"] == "30") respond("", HttpStatusCode.InternalServerError)
            else servePage(request)
        })

        // Act
        repository.syncQuotes()

        // Assert
        assertEquals(listOf("0", "30"), requests.map { it.url.parameters["skip"] })
    }

    @Test
    fun `random quotes are read from Room without network calls`() = runTest {
        // Arrange
        quoteDao.upsertAll(storedQuotes)
        val repository = repository(offlineClient)

        // Act
        val quotes = repository.randomQuotes(10)

        // Assert
        assertEquals(10, quotes.size)
        assertTrue(requests.isEmpty())
    }

    @Test
    fun `random quotes have no repeats`() = runTest {
        // Arrange
        quoteDao.upsertAll(storedQuotes)
        val repository = repository(offlineClient)

        // Act
        val quotes = repository.randomQuotes(10)

        // Assert
        assertEquals(10, quotes.map { it.id }.distinct().size)
    }

    @Test
    fun `random quotes map stored rows to domain quotes`() = runTest {
        // Arrange
        quoteDao.upsertAll(storedQuotes.take(1))
        val repository = repository(offlineClient)

        // Act
        val quotes = repository.randomQuotes(10)

        // Assert
        assertEquals(listOf(Quote(id = 1, text = "Quote 1", author = "Author 1")), quotes)
    }

    @Test
    fun `random authors exclude the given author and come from Room`() = runTest {
        // Arrange
        quoteDao.upsertAll(storedQuotes)
        val repository = repository(offlineClient)

        // Act
        val authors = repository.randomAuthorsExcept("Author 1", 2)

        // Assert
        assertEquals(2, authors.distinct().size)
        assertFalse("Author 1" in authors)
        assertTrue(requests.isEmpty())
    }
}
