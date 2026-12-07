package com.flatrocktech.famousquote.domain.repository

import com.flatrocktech.famousquote.domain.model.Quote

interface QuoteRepository {

    // Downloads every quote from the server into local storage, skipped once a sync has completed
    suspend fun syncQuotes(): Result<Unit>

    // Random stored quotes without repeats, read only from local storage
    suspend fun randomQuotes(count: Int): List<Quote>

    // Random distinct stored authors other than the given one, read only from local storage
    suspend fun randomAuthorsExcept(author: String, count: Int): List<String>
}
