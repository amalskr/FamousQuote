package com.flatrocktech.famousquote.data.remote.dto

import kotlinx.serialization.Serializable

@Serializable
data class QuoteDto(
    val id: Int,
    val quote: String,
    val author: String,
)

// One page of GET /quotes: total is the count of all quotes, not just this page
@Serializable
data class QuotesPageDto(
    val quotes: List<QuoteDto>,
    val total: Int,
    val skip: Int,
    val limit: Int,
)