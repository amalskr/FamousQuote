package com.flatrocktech.famousquote.data.remote.mock

import okhttp3.OkHttpClient
import okhttp3.Request
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import java.io.IOException

class NoConnectionInterceptorTest {

    private val switch = NoConnectionSwitch()
    private var mockCalls = 0

    private val client = OkHttpClient.Builder()
        .addInterceptor(NoConnectionInterceptor(switch))
        .addInterceptor(
            MockInterceptor(
                routes = listOf(MockRoute("GET", "/ping") { mockCalls++; MockResponse(200) }),
                delayMs = { 0L },
                sleep = {},
                shouldFail = { false },
            ),
        )
        .build()

    private val request = Request.Builder().url("https://$MOCK_HOST/ping").build()

    private fun call(): Result<Int> = runCatching { client.newCall(request).execute().use { it.code } }

    @Test
    fun `switch is off by default`() {
        // Arrange
        val newSwitch = NoConnectionSwitch()

        // Act
        val enabled = newSwitch.enabled.value

        // Assert
        assertFalse(enabled)
    }

    @Test
    fun `switch off lets the call through`() {
        // Arrange
        switch.set(false)

        // Act
        val result = call()

        // Assert
        assertEquals(200, result.getOrNull())
        assertEquals(1, mockCalls)
    }

    @Test
    fun `switch on throws IOException`() {
        // Arrange
        switch.set(true)

        // Act
        val result = call()

        // Assert
        assertTrue(result.exceptionOrNull() is IOException)
    }

    @Test
    fun `switch on stops the call before the mock`() {
        // Arrange
        switch.set(true)

        // Act
        call()

        // Assert
        assertEquals(0, mockCalls)
    }

    @Test
    fun `switching back off restores calls`() {
        // Arrange
        switch.set(true)
        call()
        switch.set(false)

        // Act
        val result = call()

        // Assert
        assertEquals(200, result.getOrNull())
    }
}
