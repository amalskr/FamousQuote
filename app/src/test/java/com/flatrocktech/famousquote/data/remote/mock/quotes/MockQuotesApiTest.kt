package com.flatrocktech.famousquote.data.remote.mock.quotes

import com.flatrocktech.famousquote.data.remote.dto.QuoteDto
import com.flatrocktech.famousquote.data.remote.dto.QuotesPageDto
import com.flatrocktech.famousquote.data.remote.mock.MOCK_HOST
import com.flatrocktech.famousquote.data.remote.mock.MockInterceptor
import com.flatrocktech.famousquote.data.remote.mock.auth.MockTokenStore
import com.flatrocktech.famousquote.data.remote.mock.auth.MockUsers
import com.flatrocktech.famousquote.data.remote.networkJson
import okhttp3.OkHttpClient
import okhttp3.Request
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class MockQuotesApiTest {

    private data class Reply(val code: Int, val body: String)

    private val allQuotes = (1..75).map { QuoteDto(id = it, quote = "Quote $it", author = "Author $it") }

    private val tokenStore = MockTokenStore(now = { 1_000_000L })
    private val api = MockQuotesApi(tokenStore, networkJson) { networkJson.encodeToString(allQuotes) }
    private val token = tokenStore.issue(MockUsers.candidate.id).accessToken

    private val client = OkHttpClient.Builder()
        .addInterceptor(MockInterceptor(api.routes, delayMs = { 0L }, sleep = {}, shouldFail = { false }))
        .build()

    private fun getQuotes(query: String = "", authorization: String? = "Bearer $token"): Reply {
        val request = Request.Builder()
            .url("https://$MOCK_HOST/quotes$query")
            .apply { authorization?.let { header("Authorization", it) } }
            .build()
        return client.newCall(request).execute().use { Reply(it.code, it.body.string()) }
    }

    private fun Reply.page(): QuotesPageDto = networkJson.decodeFromString(body)

    @Test
    fun `valid token returns 200`() {
        // Arrange
        val query = "?limit=10&skip=0"

        // Act
        val reply = getQuotes(query)

        // Assert
        assertEquals(200, reply.code)
    }

    @Test
    fun `first page returns the first quotes`() {
        // Arrange
        val query = "?limit=10&skip=0"

        // Act
        val page = getQuotes(query).page()

        // Assert
        assertEquals(allQuotes.take(10), page.quotes)
    }

    @Test
    fun `skip returns the next quotes`() {
        // Arrange
        val query = "?limit=10&skip=20"

        // Act
        val page = getQuotes(query).page()

        // Assert
        assertEquals(allQuotes.subList(20, 30), page.quotes)
    }

    @Test
    fun `page echoes total, skip and limit`() {
        // Arrange
        val query = "?limit=10&skip=20"

        // Act
        val page = getQuotes(query).page()

        // Assert
        assertEquals(75, page.total)
        assertEquals(20, page.skip)
        assertEquals(10, page.limit)
    }

    @Test
    fun `last page returns only the remaining quotes`() {
        // Arrange
        val query = "?limit=30&skip=60"

        // Act
        val page = getQuotes(query).page()

        // Assert
        assertEquals(allQuotes.subList(60, 75), page.quotes)
    }

    @Test
    fun `skip past the end returns an empty page`() {
        // Arrange
        val query = "?limit=10&skip=100"

        // Act
        val page = getQuotes(query).page()

        // Assert
        assertTrue(page.quotes.isEmpty())
        assertEquals(75, page.total)
    }

    @Test
    fun `walking all pages returns every quote once`() {
        // Arrange
        val limit = 20
        val collected = mutableListOf<QuoteDto>()

        // Act
        var skip = 0
        do {
            val page = getQuotes("?limit=$limit&skip=$skip").page()
            collected += page.quotes
            skip += limit
        } while (skip < page.total)

        // Assert
        assertEquals(allQuotes, collected)
    }

    @Test
    fun `missing paging uses the default limit and skip`() {
        // Arrange
        val query = ""

        // Act
        val page = getQuotes(query).page()

        // Assert
        assertEquals(DEFAULT_QUOTES_LIMIT, page.limit)
        assertEquals(0, page.skip)
        assertEquals(allQuotes.take(DEFAULT_QUOTES_LIMIT), page.quotes)
    }

    @Test
    fun `limit above the max is capped`() {
        // Arrange
        val query = "?limit=500"

        // Act
        val page = getQuotes(query).page()

        // Assert
        assertEquals(MAX_QUOTES_LIMIT, page.limit)
    }

    @Test
    fun `zero limit returns 400`() {
        // Arrange
        val query = "?limit=0"

        // Act
        val reply = getQuotes(query)

        // Assert
        assertEquals(400, reply.code)
    }

    @Test
    fun `negative skip returns 400`() {
        // Arrange
        val query = "?skip=-1"

        // Act
        val reply = getQuotes(query)

        // Assert
        assertEquals(400, reply.code)
    }

    @Test
    fun `non numeric limit returns 400`() {
        // Arrange
        val query = "?limit=ten"

        // Act
        val reply = getQuotes(query)

        // Assert
        assertEquals(400, reply.code)
    }

    @Test
    fun `missing token returns 401`() {
        // Arrange
        val authorization: String? = null

        // Act
        val reply = getQuotes("?limit=10", authorization)

        // Assert
        assertEquals(401, reply.code)
    }

    @Test
    fun `invalid token returns 401`() {
        // Arrange
        val authorization = "Bearer not-a-token"

        // Act
        val reply = getQuotes("?limit=10", authorization)

        // Assert
        assertEquals(401, reply.code)
    }

    @Test
    fun `expired token returns 401`() {
        // Arrange
        var clock = 1_000_000L
        val store = MockTokenStore(now = { clock })
        val expiringApi = MockQuotesApi(store, networkJson) { networkJson.encodeToString(allQuotes) }
        val expiringClient = OkHttpClient.Builder()
            .addInterceptor(MockInterceptor(expiringApi.routes, delayMs = { 0L }, sleep = {}, shouldFail = { false }))
            .build()
        val expired = store.issue(MockUsers.candidate.id).accessToken
        clock += 61_000L
        val request = Request.Builder()
            .url("https://$MOCK_HOST/quotes")
            .header("Authorization", "Bearer $expired")
            .build()

        // Act
        val code = expiringClient.newCall(request).execute().use { it.code }

        // Assert
        assertEquals(401, code)
    }
}
