package com.flatrocktech.famousquote.data.repository

import com.flatrocktech.famousquote.data.local.quote.QuoteDao
import com.flatrocktech.famousquote.data.local.quote.QuoteSyncStorage
import com.flatrocktech.famousquote.data.mapper.toEntity
import com.flatrocktech.famousquote.data.mapper.toQuote
import com.flatrocktech.famousquote.data.remote.dto.QuotesPageDto
import com.flatrocktech.famousquote.data.remote.safeApiCall
import com.flatrocktech.famousquote.domain.model.Quote
import com.flatrocktech.famousquote.domain.repository.QuoteRepository
import io.ktor.client.HttpClient
import io.ktor.client.request.get
import io.ktor.client.request.parameter

const val QUOTES_PAGE_SIZE = 30

//offline-first
class QuoteRepositoryImpl(
    private val client: HttpClient,
    private val quoteDao: QuoteDao,
    private val syncStorage: QuoteSyncStorage,
) : QuoteRepository {

    // Does nothing once a sync has completed, so the app works offline after the first sync.
    // Otherwise calls /quotes page by page and saves each page as it arrives, the Bearer token is added by the client.
    // Stops at the first failed page with its error, pages saved before it stay in Room
    override suspend fun syncQuotes(): Result<Unit> {
        if (syncStorage.isSynced()) return Result.success(Unit)

        var skip = 0
        while (true) {
            val page = fetchPage(skip).getOrElse { return Result.failure(it) }
            quoteDao.upsertAll(page.quotes.map { it.toEntity() })

            skip += page.quotes.size
            // An empty page also ends the loop, so a wrong total can never loop forever
            if (page.quotes.isEmpty() || skip >= page.total) {
                syncStorage.setSynced(true)
                return Result.success(Unit)
            }
        }
    }

    // Quiz reads never touch the network, so they work offline after the first sync
    override suspend fun randomQuotes(count: Int): List<Quote> {
        return quoteDao.randomQuotes(count).map { it.toQuote() }
    }

    override suspend fun randomAuthorsExcept(author: String, count: Int): List<String> {
        return quoteDao.randomAuthorsExcept(author, count)
    }

    private suspend fun fetchPage(skip: Int): Result<QuotesPageDto> {
        return safeApiCall {
            client.get("quotes") {
                parameter("limit", QUOTES_PAGE_SIZE)
                parameter("skip", skip)
            }
        }
    }
}
