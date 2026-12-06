package com.flatrocktech.famousquote.data.remote.mock.quotes

import com.flatrocktech.famousquote.data.remote.dto.QuoteDto
import com.flatrocktech.famousquote.data.remote.networkJson
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import java.io.File

// Checks the bundled quotes file the mock API serves
class QuotesAssetTest {

    // Unit tests run from the app module folder
    private fun loadAsset(): List<QuoteDto> =
        networkJson.decodeFromString(File("src/main/assets/$QUOTES_ASSET").readText())

    @Test
    fun `asset has more than 100 quotes`() {
        // Arrange
        val file = File("src/main/assets/$QUOTES_ASSET")

        // Act
        val quotes = loadAsset()

        // Assert
        assertTrue(file.exists())
        assertTrue(quotes.size > 100)
    }

    @Test
    fun `asset ids are unique`() {
        // Arrange
        val quotes = loadAsset()

        // Act
        val uniqueIds = quotes.map { it.id }.toSet()

        // Assert
        assertEquals(quotes.size, uniqueIds.size)
    }

    @Test
    fun `asset quotes and authors are not blank`() {
        // Arrange
        val quotes = loadAsset()

        // Act
        val blank = quotes.filter { it.quote.isBlank() || it.author.isBlank() }

        // Assert
        assertTrue(blank.isEmpty())
    }
}
