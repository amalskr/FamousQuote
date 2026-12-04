package com.flatrocktech.famousquote.data.remote.mock.auth

import com.flatrocktech.famousquote.data.remote.dto.LoginResponseDto
import com.flatrocktech.famousquote.data.remote.mock.MOCK_HOST
import com.flatrocktech.famousquote.data.remote.mock.MockInterceptor
import com.flatrocktech.famousquote.data.remote.networkJson
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.OkHttpClient
import okhttp3.Request
import okhttp3.RequestBody.Companion.toRequestBody
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Test

class MockAuthApiTest {

    private data class Reply(val code: Int, val body: String)

    private val tokenStore = MockTokenStore()
    private val api = MockAuthApi(tokenStore, networkJson)

    private val client = OkHttpClient.Builder()
        .addInterceptor(MockInterceptor(api.routes, delayMs = { 0L }, sleep = {}, shouldFail = { false }))
        .build()

    private fun postLogin(body: String): Reply {
        val request = Request.Builder()
            .url("https://$MOCK_HOST/auth/login")
            .post(body.toRequestBody("application/json".toMediaType()))
            .build()
        return client.newCall(request).execute().use { Reply(it.code, it.body.string()) }
    }

    @Test
    fun `valid credentials return 200`() {
        // Arrange
        val body = """{"username":"candidate","password":"quiz2026"}"""

        // Act
        val reply = postLogin(body)

        // Assert
        assertEquals(200, reply.code)
    }

    @Test
    fun `valid credentials return the user`() {
        // Arrange
        val body = """{"username":"candidate","password":"quiz2026"}"""

        // Act
        val reply = postLogin(body)

        // Assert
        val response = networkJson.decodeFromString<LoginResponseDto>(reply.body)
        val candidate = MockUsers.candidate
        assertEquals(candidate.id, response.id)
        assertEquals(candidate.username, response.username)
        assertEquals(candidate.email, response.email)
        assertEquals(candidate.firstName, response.firstName)
        assertEquals(candidate.lastName, response.lastName)
    }

    @Test
    fun `valid credentials return working tokens`() {
        // Arrange
        val body = """{"username":"candidate","password":"quiz2026"}"""

        // Act
        val reply = postLogin(body)

        // Assert
        val response = networkJson.decodeFromString<LoginResponseDto>(reply.body)
        assertEquals(MockUsers.candidate.id, tokenStore.userIdForAccessToken(response.accessToken))
        assertNotNull(tokenStore.refresh(response.refreshToken))
    }

    @Test
    fun `response never contains the password`() {
        // Arrange
        val body = """{"username":"candidate","password":"quiz2026"}"""

        // Act
        val reply = postLogin(body)

        // Assert
        assertFalse(reply.body.contains("quiz2026"))
    }

    @Test
    fun `wrong password returns 401`() {
        // Arrange
        val body = """{"username":"candidate","password":"wrong"}"""

        // Act
        val reply = postLogin(body)

        // Assert
        assertEquals(Reply(401, """{"message":"Invalid credentials"}"""), reply)
    }

    @Test
    fun `unknown user returns 401`() {
        // Arrange
        val body = """{"username":"someone","password":"quiz2026"}"""

        // Act
        val reply = postLogin(body)

        // Assert
        assertEquals(401, reply.code)
    }

    @Test
    fun `empty fields return 401`() {
        // Arrange
        val body = """{"username":"","password":""}"""

        // Act
        val reply = postLogin(body)

        // Assert
        assertEquals(401, reply.code)
    }

    @Test
    fun `malformed body returns 401`() {
        // Arrange
        val body = "not json"

        // Act
        val reply = postLogin(body)

        // Assert
        assertEquals(401, reply.code)
    }

    @Test
    fun `missing field returns 401`() {
        // Arrange
        val body = """{"username":"candidate"}"""

        // Act
        val reply = postLogin(body)

        // Assert
        assertEquals(401, reply.code)
    }

    @Test
    fun `GET login is not a route`() {
        // Arrange
        val request = Request.Builder().url("https://$MOCK_HOST/auth/login").build()

        // Act
        val code = client.newCall(request).execute().use { it.code }

        // Assert
        assertEquals(404, code)
    }
}
