package com.flatrocktech.famousquote.data.remote.mock.auth

import com.flatrocktech.famousquote.data.remote.dto.LoginResponseDto
import com.flatrocktech.famousquote.data.remote.dto.RefreshResponseDto
import com.flatrocktech.famousquote.data.remote.dto.UserDto
import com.flatrocktech.famousquote.data.remote.mock.MOCK_HOST
import com.flatrocktech.famousquote.data.remote.mock.MockInterceptor
import com.flatrocktech.famousquote.data.remote.networkJson
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.OkHttpClient
import okhttp3.Request
import okhttp3.RequestBody.Companion.toRequestBody
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotEquals
import org.junit.Assert.assertNotNull
import org.junit.Test

class MockAuthApiTest {

    private data class Reply(val code: Int, val body: String)

    private var clock = 1_000_000L
    private val tokenStore = MockTokenStore(now = { clock })
    private val api = MockAuthApi(tokenStore, networkJson)

    private val client = OkHttpClient.Builder()
        .addInterceptor(MockInterceptor(api.routes, delayMs = { 0L }, sleep = {}, shouldFail = { false }))
        .build()

    private fun post(path: String, body: String): Reply {
        val request = Request.Builder()
            .url("https://$MOCK_HOST$path")
            .post(body.toRequestBody("application/json".toMediaType()))
            .build()
        return client.newCall(request).execute().use { Reply(it.code, it.body.string()) }
    }

    private fun postLogin(body: String): Reply = post("/auth/login", body)

    private fun postRefresh(body: String): Reply = post("/auth/refresh", body)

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
        assertFalse(reply.body.contains("\"password\""))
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

    @Test
    fun `valid refresh token returns 200`() {
        // Arrange
        val tokens = tokenStore.issue(MockUsers.candidate.id)
        val body = """{"refreshToken":"${tokens.refreshToken}"}"""

        // Act
        val reply = postRefresh(body)

        // Assert
        assertEquals(200, reply.code)
    }

    @Test
    fun `refresh returns new working tokens`() {
        // Arrange
        val old = tokenStore.issue(MockUsers.candidate.id)
        clock += ACCESS_TOKEN_LIFETIME_MS
        val body = """{"refreshToken":"${old.refreshToken}"}"""

        // Act
        val reply = postRefresh(body)

        // Assert
        val response = networkJson.decodeFromString<RefreshResponseDto>(reply.body)
        assertNotEquals(old.accessToken, response.accessToken)
        assertNotEquals(old.refreshToken, response.refreshToken)
        assertEquals(MockUsers.candidate.id, tokenStore.userIdForAccessToken(response.accessToken))
    }

    @Test
    fun `expired refresh token returns 401`() {
        // Arrange
        val tokens = tokenStore.issue(MockUsers.candidate.id)
        clock += REFRESH_TOKEN_LIFETIME_MS
        val body = """{"refreshToken":"${tokens.refreshToken}"}"""

        // Act
        val reply = postRefresh(body)

        // Assert
        assertEquals(Reply(401, """{"message":"Invalid refresh token"}"""), reply)
    }

    @Test
    fun `access token used as refresh token returns 401`() {
        // Arrange
        val tokens = tokenStore.issue(MockUsers.candidate.id)
        val body = """{"refreshToken":"${tokens.accessToken}"}"""

        // Act
        val reply = postRefresh(body)

        // Assert
        assertEquals(401, reply.code)
    }

    @Test
    fun `unknown refresh token returns 401`() {
        // Arrange
        val body = """{"refreshToken":"not-a-token"}"""

        // Act
        val reply = postRefresh(body)

        // Assert
        assertEquals(401, reply.code)
    }

    @Test
    fun `malformed refresh body returns 401`() {
        // Arrange
        val body = "not json"

        // Act
        val reply = postRefresh(body)

        // Assert
        assertEquals(401, reply.code)
    }

    @Test
    fun `GET refresh is not a route`() {
        // Arrange
        val request = Request.Builder().url("https://$MOCK_HOST/auth/refresh").build()

        // Act
        val code = client.newCall(request).execute().use { it.code }

        // Assert
        assertEquals(404, code)
    }

    @Test
    fun `logout with a valid access token returns 204`() {
        // Arrange
        val tokens = tokenStore.issue(MockUsers.candidate.id)

        // Act
        val reply = postLogout(bearer = tokens.accessToken)

        // Assert
        assertEquals(204, reply.code)
    }

    @Test
    fun `logout without a token returns 401`() {
        // Arrange
        val bearer: String? = null

        // Act
        val reply = postLogout(bearer)

        // Assert
        assertEquals(401, reply.code)
    }

    @Test
    fun `logout with an expired access token returns 401`() {
        // Arrange
        val tokens = tokenStore.issue(MockUsers.candidate.id)
        clock += ACCESS_TOKEN_LIFETIME_MS

        // Act
        val reply = postLogout(bearer = tokens.accessToken)

        // Assert
        assertEquals(401, reply.code)
    }

    private fun postLogout(bearer: String?): Reply {
        val request = Request.Builder()
            .url("https://$MOCK_HOST/auth/logout")
            .post("".toRequestBody("application/json".toMediaType()))
            .apply { bearer?.let { header("Authorization", "Bearer $it") } }
            .build()
        return client.newCall(request).execute().use { Reply(it.code, it.body.string()) }
    }

    @Test
    fun `me with a valid access token returns 200`() {
        // Arrange
        val tokens = tokenStore.issue(MockUsers.candidate.id)

        // Act
        val reply = getMe(bearer = tokens.accessToken)

        // Assert
        assertEquals(200, reply.code)
    }

    @Test
    fun `me returns the token user`() {
        // Arrange
        val tokens = tokenStore.issue(MockUsers.candidate.id)

        // Act
        val reply = getMe(bearer = tokens.accessToken)

        // Assert
        val candidate = MockUsers.candidate
        val expected = UserDto(
            id = candidate.id,
            username = candidate.username,
            email = candidate.email,
            firstName = candidate.firstName,
            lastName = candidate.lastName,
        )
        assertEquals(expected, networkJson.decodeFromString<UserDto>(reply.body))
    }

    @Test
    fun `me never contains the password`() {
        // Arrange
        val tokens = tokenStore.issue(MockUsers.candidate.id)

        // Act
        val reply = getMe(bearer = tokens.accessToken)

        // Assert
        assertFalse(reply.body.contains("\"password\""))
    }

    @Test
    fun `me without a token returns 401`() {
        // Arrange
        val bearer: String? = null

        // Act
        val reply = getMe(bearer)

        // Assert
        assertEquals(Reply(401, """{"message":"Invalid or expired access token"}"""), reply)
    }

    @Test
    fun `me with an expired access token returns 401`() {
        // Arrange
        val tokens = tokenStore.issue(MockUsers.candidate.id)
        clock += ACCESS_TOKEN_LIFETIME_MS

        // Act
        val reply = getMe(bearer = tokens.accessToken)

        // Assert
        assertEquals(401, reply.code)
    }

    @Test
    fun `me with a refresh token returns 401`() {
        // Arrange
        val tokens = tokenStore.issue(MockUsers.candidate.id)

        // Act
        val reply = getMe(bearer = tokens.refreshToken)

        // Assert
        assertEquals(401, reply.code)
    }

    @Test
    fun `POST me is not a route`() {
        // Arrange
        val body = ""

        // Act
        val reply = post("/auth/me", body)

        // Assert
        assertEquals(404, reply.code)
    }

    private fun getMe(bearer: String?): Reply {
        val request = Request.Builder()
            .url("https://$MOCK_HOST/auth/me")
            .apply { bearer?.let { header("Authorization", "Bearer $it") } }
            .build()
        return client.newCall(request).execute().use { Reply(it.code, it.body.string()) }
    }
}
