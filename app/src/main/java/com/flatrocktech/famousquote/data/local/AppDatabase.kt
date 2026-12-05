package com.flatrocktech.famousquote.data.local

import androidx.room.Database
import androidx.room.RoomDatabase
import com.flatrocktech.famousquote.data.local.quote.QuoteDao
import com.flatrocktech.famousquote.data.local.quote.QuoteEntity

const val DATABASE_NAME = "famous_quote.db"

@Database(entities = [QuoteEntity::class], version = 1, exportSchema = false)
abstract class AppDatabase : RoomDatabase() {
    abstract fun quoteDao(): QuoteDao
}