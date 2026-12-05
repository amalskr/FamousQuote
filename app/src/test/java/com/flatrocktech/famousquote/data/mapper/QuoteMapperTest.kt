package com.flatrocktech.famousquote.data.mapper

import com.flatrocktech.famousquote.data.local.quote.QuoteEntity
import com.flatrocktech.famousquote.data.remote.dto.QuoteDto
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
}
