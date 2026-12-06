package com.flatrocktech.famousquote.data.remote.mock.auth

import com.flatrocktech.famousquote.data.remote.mock.MOCK_HOST
import com.flatrocktech.famousquote.data.remote.mock.MockResponse
import okhttp3.Request
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class BearerCheckTest {

    private var clock = 1_000_000L
    private val tokenStore = MockTokenStore(now = { clock })
    private val ok = MockResponse(200, """{"ok":true}""")
    private var handledUserId: Int? = null

    private fun request(authorization: String? = null): Request = Request.Builder()
        .url("https://$MOCK_HOST/auth/me")
        .apply { authorization?.let { header("Authorization", it) } }
        .build()

    private fun check(request: Request): MockResponse =
        tokenStore.withBearer(request) { userId -> handledUserId = userId; ok }

    @Test
    fun `valid access token runs the handler`() {
        // Arrange
        val token = tokenStore.issue(MockUsers.candidate.id).accessToken

        // Act
        val response = check(request("Bearer $token"))

        // Assert
        assertEquals(ok, response)
    }

    @Test
    fun `handler gets the token user id`() {
        // Arrange
        val token = tokenStore.issue(MockUsers.candidate.id).accessToken

        // Act
        check(request("Bearer $token"))

        // Assert
        assertEquals(MockUsers.candidate.id, handledUserId)
    }

    @Test
    fun `missing header returns 401`() {
        // Arrange
        val request = request(authorization = null)

        // Act
        val response = check(request)

        // Assert
        assertEquals(401, response.code)
        assertNull(handledUserId)
    }

    @Test
    fun `expired access token returns 401`() {
        // Arrange
        val token = tokenStore.issue(MockUsers.candidate.id).accessToken
        clock += ACCESS_TOKEN_LIFETIME_MS

        // Act
        val response = check(request("Bearer $token"))

        // Assert
        assertEquals(401, response.code)
        assertNull(handledUserId)
    }

    @Test
    fun `token without Bearer scheme returns 401`() {
        // Arrange
        val token = tokenStore.issue(MockUsers.candidate.id).accessToken

        // Act
        val response = check(request(token))

        // Assert
        assertEquals(401, response.code)
    }

    @Test
    fun `refresh token as Bearer returns 401`() {
        // Arrange
        val token = tokenStore.issue(MockUsers.candidate.id).refreshToken

        // Act
        val response = check(request("Bearer $token"))

        // Assert
        assertEquals(401, response.code)
    }

    @Test
    fun `empty Bearer token returns 401`() {
        // Arrange
        val header = "Bearer "

        // Act
        val response = check(request(header))

        // Assert
        assertEquals(401, response.code)
    }

    @Test
    fun `401 asks for Bearer auth with message`() {
        // Arrange
        val request = request(authorization = null)

        // Act
        val response = check(request)

        // Assert
        assertEquals(mapOf("WWW-Authenticate" to "Bearer"), response.headers)
        assertEquals("""{"message":"Invalid or expired access token"}""", response.body)
    }
}
