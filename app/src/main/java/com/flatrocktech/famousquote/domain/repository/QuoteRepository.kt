package com.flatrocktech.famousquote.domain.repository

interface QuoteRepository {

    // Downloads every quote from the server into local storage
    suspend fun syncQuotes(): Result<Unit>
}
