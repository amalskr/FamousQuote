package com.flatrocktech.famousquote.data.remote.mock

import okhttp3.OkHttpClient
import okhttp3.Request
import okhttp3.RequestBody.Companion.toRequestBody
import org.junit.Assert.assertEquals
import org.junit.Test

class MockInterceptorTest {

    private val routes = listOf(
        MockRoute("GET", "/ping") { MockResponse(200, """{"pong":true}""") },
        MockRoute("POST", "/ping") { MockResponse(201) },
    )

    private val sleeps = mutableListOf<Long>()

    private var routeCalls = 0
    private var fail = false

    private val client = OkHttpClient.Builder()
        .addInterceptor(
            MockInterceptor(
                routes = routes + MockRoute("GET", "/count") { routeCalls++; MockResponse(200) },
                delayMs = { 700L },
                sleep = { sleeps += it },
                shouldFail = { fail },
            ),
        )
        .build()

    private fun get(path: String) = Request.Builder().url("https://$MOCK_HOST$path").build()

    @Test
    fun `matching method and path returns route response`() {
        client.newCall(get("/ping")).execute().use {
            assertEquals(200, it.code)
            assertEquals("""{"pong":true}""", it.body.string())
        }
    }

    @Test
    fun `route matches by method`() {
        val request = Request.Builder()
            .url("https://$MOCK_HOST/ping")
            .post("".toRequestBody())
            .build()
        client.newCall(request).execute().use { assertEquals(201, it.code) }
    }

    @Test
    fun `query string is ignored when matching path`() {
        client.newCall(get("/ping?limit=10&skip=0")).execute().use { assertEquals(200, it.code) }
    }

    @Test
    fun `unknown path returns 404`() {
        client.newCall(get("/missing")).execute().use { assertEquals(404, it.code) }
    }

    @Test
    fun `unknown method returns 404`() {
        val request = Request.Builder().url("https://$MOCK_HOST/ping").delete().build()
        client.newCall(request).execute().use { assertEquals(404, it.code) }
    }

    @Test
    fun `every mock call waits for the delay`() {
        client.newCall(get("/ping")).execute().close()
        client.newCall(get("/missing")).execute().close()
        assertEquals(listOf(700L, 700L), sleeps)
    }

    @Test
    fun `delay range is 300 to 1500 ms`() {
        assertEquals(300L, MOCK_DELAY_MS.first)
        assertEquals(1500L, MOCK_DELAY_MS.last)
    }

    @Test
    fun `failed call returns 500 without reaching the route`() {
        fail = true
        client.newCall(get("/count")).execute().use {
            assertEquals(500, it.code)
            assertEquals("""{"message":"Server error"}""", it.body.string())
        }
        assertEquals(0, routeCalls)
    }

    @Test
    fun `failed call still waits for the delay`() {
        fail = true
        client.newCall(get("/ping")).execute().close()
        assertEquals(listOf(700L), sleeps)
    }

    @Test
    fun `failure rate is 10 percent`() {
        assertEquals(0.1, MOCK_FAILURE_RATE, 0.0)
    }
}
