package com.flatrocktech.famousquote.data.remote.mock

import okhttp3.OkHttpClient
import okhttp3.Request
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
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

    @Test
    fun `switch is off by default`() {
        assertFalse(switch.enabled.value)
    }

    @Test
    fun `switch off lets the call through`() {
        client.newCall(request).execute().use { assertEquals(200, it.code) }
        assertEquals(1, mockCalls)
    }

    @Test(expected = IOException::class)
    fun `switch on throws IOException`() {
        switch.set(true)
        client.newCall(request).execute()
    }

    @Test
    fun `switch on stops the call before the mock`() {
        switch.set(true)
        runCatching { client.newCall(request).execute() }
        assertEquals(0, mockCalls)
    }

    @Test
    fun `switching back off restores calls`() {
        switch.set(true)
        runCatching { client.newCall(request).execute() }
        switch.set(false)
        client.newCall(request).execute().use { assertEquals(200, it.code) }
    }
}
