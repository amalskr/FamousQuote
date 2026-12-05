package com.flatrocktech.famousquote.domain.repository

interface QuoteRepository {

    // Downloads every quote from the server into local storage, skipped once a sync has completed
    suspend fun syncQuotes(): Result<Unit>
}
