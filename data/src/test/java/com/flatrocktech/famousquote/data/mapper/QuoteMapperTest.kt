package com.flatrocktech.famousquote.data.mapper

import com.flatrocktech.famousquote.data.local.quote.QuoteEntity
import com.flatrocktech.famousquote.data.remote.dto.QuoteDto
import com.flatrocktech.famousquote.domain.model.Quote
import org.junit.Assert.assertEquals
import org.junit.Test

class QuoteMapperTest {

    @Test
    fun `quote dto maps to entity`() {
        // Arrange
        val dto = QuoteDto(id = 7, quote = "Knowledge is power.", author = "Francis Bacon")

        // Act
        val entity = dto.toEntity()

        // Assert
        assertEquals(QuoteEntity(id = 7, quote = "Knowledge is power.", author = "Francis Bacon"), entity)
    }

    @Test
    fun `quote entity maps to domain quote`() {
        // Arrange
        val entity = QuoteEntity(id = 7, quote = "Knowledge is power.", author = "Francis Bacon")

        // Act
        val quote = entity.toQuote()

        // Assert
        assertEquals(Quote(id = 7, text = "Knowledge is power.", author = "Francis Bacon"), quote)
    }
}
