package com.flatrocktech.famousquote.data.remote.mock.quotes

import com.flatrocktech.famousquote.data.remote.dto.QuoteDto
import com.flatrocktech.famousquote.data.remote.dto.QuotesPageDto
import com.flatrocktech.famousquote.data.remote.mock.MockResponse
import com.flatrocktech.famousquote.data.remote.mock.MockRoute
import com.flatrocktech.famousquote.data.remote.mock.auth.MockTokenStore
import com.flatrocktech.famousquote.data.remote.mock.auth.withBearer
import kotlinx.serialization.json.Json
import okhttp3.Request

// Bundled quotes file in assets, served by GET /quotes
const val QUOTES_ASSET = "quotes.json"

const val DEFAULT_QUOTES_LIMIT = 30
const val MAX_QUOTES_LIMIT = 100

private val invalidPaging = MockResponse(400, """{"message":"limit and skip must be whole numbers, limit at least 1"}""")

// Mock quotes endpoint served by MockInterceptor. Quotes are read once, on the first call
class MockQuotesApi(
    private val tokenStore: MockTokenStore,
    private val json: Json,
    private val loadQuotes: () -> String,
) {

    private val quotes: List<QuoteDto> by lazy { json.decodeFromString(loadQuotes()) }

    val routes: List<MockRoute> = listOf(
        MockRoute("GET", "/quotes", ::quotes),
    )

    // Valid Bearer access token returns one page of quotes, anything else 401.
    // limit defaults to 30 and is capped at 100, skip defaults to 0, skip past the end gives an empty page
    private fun quotes(request: Request): MockResponse = tokenStore.withBearer(request) {
        val limit = request.intParam("limit", DEFAULT_QUOTES_LIMIT)
            ?.takeIf { it >= 1 }
            ?.coerceAtMost(MAX_QUOTES_LIMIT)
            ?: return@withBearer invalidPaging
        val skip = request.intParam("skip", 0)
            ?.takeIf { it >= 0 }
            ?: return@withBearer invalidPaging

        val page = QuotesPageDto(
            quotes = quotes.drop(skip).take(limit),
            total = quotes.size,
            skip = skip,
            limit = limit,
        )
        MockResponse(200, json.encodeToString(page))
    }

    // Query parameter as Int, default when missing, null when not a number
    private fun Request.intParam(name: String, default: Int): Int? {
        val value = url.queryParameter(name) ?: return default
        return value.toIntOrNull()
    }
}
