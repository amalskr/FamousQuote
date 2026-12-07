package com.flatrocktech.famousquote.data.remote.mock

import okhttp3.OkHttpClient
import okhttp3.Request
import okhttp3.RequestBody.Companion.toRequestBody
import org.junit.Assert.assertEquals
import org.junit.Test

class MockInterceptorTest {

    private data class Reply(val code: Int, val body: String, val authenticate: String? = null)

    private val sleeps = mutableListOf<Long>()
    private var routeCalls = 0
    private var fail = false

    private val client = OkHttpClient.Builder()
        .addInterceptor(
            MockInterceptor(
                routes = listOf(
                    MockRoute("GET", "/ping") { routeCalls++; MockResponse(200, """{"pong":true}""") },
                    MockRoute("POST", "/ping") { MockResponse(201) },
                    MockRoute("GET", "/header") { MockResponse(401, headers = mapOf("WWW-Authenticate" to "Bearer")) },
                ),
                delayMs = { 700L },
                sleep = { sleeps += it },
                shouldFail = { fail },
            ),
        )
        .build()

    private fun request(path: String) = Request.Builder().url("https://$MOCK_HOST$path")

    private fun call(request: Request): Reply =
        client.newCall(request).execute().use { Reply(it.code, it.body.string(), it.header("WWW-Authenticate")) }

    @Test
    fun `matching method and path returns route response`() {
        // Arrange
        val request = request("/ping").build()

        // Act
        val reply = call(request)

        // Assert
        assertEquals(Reply(200, """{"pong":true}"""), reply)
    }

    @Test
    fun `route matches by method`() {
        // Arrange
        val request = request("/ping").post("".toRequestBody()).build()

        // Act
        val reply = call(request)

        // Assert
        assertEquals(201, reply.code)
    }

    @Test
    fun `query string is ignored when matching path`() {
        // Arrange
        val request = request("/ping?limit=10&skip=0").build()

        // Act
        val reply = call(request)

        // Assert
        assertEquals(200, reply.code)
    }

    @Test
    fun `unknown path returns 404`() {
        // Arrange
        val request = request("/missing").build()

        // Act
        val reply = call(request)

        // Assert
        assertEquals(Reply(404, """{"message":"Not found"}"""), reply)
    }

    @Test
    fun `unknown method returns 404`() {
        // Arrange
        val request = request("/ping").delete().build()

        // Act
        val reply = call(request)

        // Assert
        assertEquals(404, reply.code)
    }

    @Test
    fun `route call waits for the delay`() {
        // Arrange
        val request = request("/ping").build()

        // Act
        call(request)

        // Assert
        assertEquals(listOf(700L), sleeps)
    }

    @Test
    fun `unknown path call waits for the delay`() {
        // Arrange
        val request = request("/missing").build()

        // Act
        call(request)

        // Assert
        assertEquals(listOf(700L), sleeps)
    }

    @Test
    fun `delay range is 300 to 1500 ms`() {
        // Arrange
        val expected = 300L..1500L

        // Act
        val range = MOCK_DELAY_MS

        // Assert
        assertEquals(expected, range)
    }

    @Test
    fun `failed call returns 500 without reaching the route`() {
        // Arrange
        fail = true
        val request = request("/ping").build()

        // Act
        val reply = call(request)

        // Assert
        assertEquals(Reply(500, """{"message":"Server error"}"""), reply)
        assertEquals(0, routeCalls)
    }

    @Test
    fun `failed call still waits for the delay`() {
        // Arrange
        fail = true
        val request = request("/ping").build()

        // Act
        call(request)

        // Assert
        assertEquals(listOf(700L), sleeps)
    }

    @Test
    fun `failure rate is 10 percent`() {
        // Arrange
        val expected = 0.1

        // Act
        val rate = MOCK_FAILURE_RATE

        // Assert
        assertEquals(expected, rate, 0.0)
    }

    @Test
    fun `route response headers are returned`() {
        // Arrange
        val request = request("/header").build()

        // Act
        val reply = call(request)

        // Assert
        assertEquals("Bearer", reply.authenticate)
    }

    @Test
    fun `response has JSON content type header`() {
        // Arrange
        val request = request("/ping").build()

        // Act
        val contentType = client.newCall(request).execute().use { it.header("Content-Type") }

        // Assert
        assertEquals("application/json", contentType)
    }
}
