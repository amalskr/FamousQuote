package com.flatrocktech.famousquote.data.local.quote

import androidx.room.Entity
import androidx.room.PrimaryKey

// Quote stored on the device. Id comes from the server, so syncing the same page twice replaces rows
@Entity(tableName = "quotes")
data class QuoteEntity(
    @PrimaryKey val id: Int,
    val quote: String,
    val author: String,
)
