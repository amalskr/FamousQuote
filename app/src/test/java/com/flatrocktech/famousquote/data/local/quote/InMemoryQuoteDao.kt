package com.flatrocktech.famousquote.data.local.quote

// QuoteDao kept in a map by id, so upserts replace like Room does
class InMemoryQuoteDao : QuoteDao {

    private val quotes = linkedMapOf<Int, QuoteEntity>()

    val all: List<QuoteEntity> get() = quotes.values.sortedBy { it.id }

    override suspend fun upsertAll(quotes: List<QuoteEntity>) {
        quotes.forEach { this.quotes[it.id] = it }
    }

    override suspend fun count(): Int = quotes.size

    override suspend fun randomQuotes(count: Int): List<QuoteEntity> =
        quotes.values.shuffled().take(count)

    override suspend fun randomAuthorsExcept(author: String, count: Int): List<String> =
        quotes.values.map { it.author }.distinct().filter { it != author }.shuffled().take(count)
}
