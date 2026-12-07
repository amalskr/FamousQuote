package com.flatrocktech.famousquote.data.local.quote

import androidx.room.Dao
import androidx.room.Query
import androidx.room.Upsert

@Dao
interface QuoteDao {

    // Inserts new quotes and replaces ones with the same id
    @Upsert
    suspend fun upsertAll(quotes: List<QuoteEntity>)

    @Query("SELECT COUNT(*) FROM quotes")
    suspend fun count(): Int

    // Random quotes without repeats, fewer when the table holds less than count
    @Query("SELECT * FROM quotes ORDER BY RANDOM() LIMIT :count")
    suspend fun randomQuotes(count: Int): List<QuoteEntity>

    // Random distinct authors other than the given one, for wrong answer options
    @Query("SELECT DISTINCT author FROM quotes WHERE author != :author ORDER BY RANDOM() LIMIT :count")
    suspend fun randomAuthorsExcept(author: String, count: Int): List<String>
}
