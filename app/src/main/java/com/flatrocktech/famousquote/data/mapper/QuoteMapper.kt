package com.flatrocktech.famousquote.data.mapper

import com.flatrocktech.famousquote.data.local.quote.QuoteEntity
import com.flatrocktech.famousquote.data.remote.dto.QuoteDto
import com.flatrocktech.famousquote.domain.model.Quote

fun QuoteDto.toEntity(): QuoteEntity = QuoteEntity(
    id = id,
    quote = quote,
    author = author,
)

fun QuoteEntity.toQuote(): Quote = Quote(
    id = id,
    text = quote,
    author = author,
)
