package com.flatrocktech.famousquote.data.remote.mock.auth

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Test

class MockTokenStoreTest {

    private var clock = 1_000_000L
    private var nonceCount = 0
    private val store = MockTokenStore(now = { clock }, nonce = { "n${nonceCount++}" })
    private val userId = MockUsers.candidate.id

    @Test
    fun `issue returns access and refresh tokens`() {
        // Arrange
        val id = userId

        // Act
        val tokens = store.issue(id)

        // Assert
        assertNotEquals("", tokens.accessToken)
        assertNotEquals("", tokens.refreshToken)
        assertNotEquals(tokens.accessToken, tokens.refreshToken)
    }

    @Test
    fun `access token lifetime is 1 minute`() {
        // Arrange
        val expected = 60_000L

        // Act
        val lifetime = ACCESS_TOKEN_LIFETIME_MS

        // Assert
        assertEquals(expected, lifetime)
    }

    @Test
    fun `fresh access token returns its user id`() {
        // Arrange
        val tokens = store.issue(userId)

        // Act
        val id = store.userIdForAccessToken(tokens.accessToken)

        // Assert
        assertEquals(userId, id)
    }

    @Test
    fun `access token is valid just before expiry`() {
        // Arrange
        val tokens = store.issue(userId)
        clock += ACCESS_TOKEN_LIFETIME_MS - 1

        // Act
        val id = store.userIdForAccessToken(tokens.accessToken)

        // Assert
        assertEquals(userId, id)
    }

    @Test
    fun `access token expires after 1 minute`() {
        // Arrange
        val tokens = store.issue(userId)
        clock += ACCESS_TOKEN_LIFETIME_MS

        // Act
        val id = store.userIdForAccessToken(tokens.accessToken)

        // Assert
        assertNull(id)
    }

    @Test
    fun `refresh token is not accepted as access token`() {
        // Arrange
        val tokens = store.issue(userId)

        // Act
        val id = store.userIdForAccessToken(tokens.refreshToken)

        // Assert
        assertNull(id)
    }

    @Test
    fun `random string is not a valid access token`() {
        // Arrange
        val token = "not-a-token"

        // Act
        val id = store.userIdForAccessToken(token)

        // Assert
        assertNull(id)
    }

    @Test
    fun `access token for unknown user is rejected`() {
        // Arrange
        val token = store.issue(99).accessToken

        // Act
        val id = store.userIdForAccessToken(token)

        // Assert
        assertNull(id)
    }

    @Test
    fun `access token still works in a new store after restart`() {
        // Arrange
        val tokens = store.issue(userId)
        val storeAfterRestart = MockTokenStore(now = { clock })

        // Act
        val id = storeAfterRestart.userIdForAccessToken(tokens.accessToken)

        // Assert
        assertEquals(userId, id)
    }

    @Test
    fun `refresh returns a new working token pair`() {
        // Arrange
        val old = store.issue(userId)
        clock += ACCESS_TOKEN_LIFETIME_MS

        // Act
        val new = store.refresh(old.refreshToken)

        // Assert
        assertNotNull(new)
        assertNotEquals(old, new)
        assertEquals(userId, store.userIdForAccessToken(new!!.accessToken))
    }

    @Test
    fun `access token is not accepted as refresh token`() {
        // Arrange
        val tokens = store.issue(userId)

        // Act
        val new = store.refresh(tokens.accessToken)

        // Assert
        assertNull(new)
    }

    @Test
    fun `random string is not a valid refresh token`() {
        // Arrange
        val token = "not-a-token"

        // Act
        val new = store.refresh(token)

        // Assert
        assertNull(new)
    }

    @Test
    fun `refresh token for unknown user is rejected`() {
        // Arrange
        val token = store.issue(99).refreshToken

        // Act
        val new = store.refresh(token)

        // Assert
        assertNull(new)
    }

    @Test
    fun `refresh token lifetime is 7 days`() {
        // Arrange
        val expected = 7 * 24 * 60 * 60 * 1000L

        // Act
        val lifetime = REFRESH_TOKEN_LIFETIME_MS

        // Assert
        assertEquals(expected, lifetime)
    }

    @Test
    fun `refresh token is valid just before expiry`() {
        // Arrange
        val tokens = store.issue(userId)
        clock += REFRESH_TOKEN_LIFETIME_MS - 1

        // Act
        val new = store.refresh(tokens.refreshToken)

        // Assert
        assertNotNull(new)
    }

    @Test
    fun `refresh token expires after 7 days`() {
        // Arrange
        val tokens = store.issue(userId)
        clock += REFRESH_TOKEN_LIFETIME_MS

        // Act
        val new = store.refresh(tokens.refreshToken)

        // Assert
        assertNull(new)
    }

    @Test
    fun `refresh restarts the refresh token lifetime`() {
        // Arrange
        val first = store.issue(userId)
        clock += REFRESH_TOKEN_LIFETIME_MS - 1
        val second = store.refresh(first.refreshToken)!!
        clock += REFRESH_TOKEN_LIFETIME_MS - 1

        // Act
        val third = store.refresh(second.refreshToken)

        // Assert
        assertNotNull(third)
    }
}
