package com.flatrocktech.famousquote.data.remote.mock.auth

import java.util.UUID

const val ACCESS_TOKEN_LIFETIME_MS = 60_000L
const val REFRESH_TOKEN_LIFETIME_MS = 7 * 24 * 60 * 60 * 1000L

private const val ACCESS_PREFIX = "access"
private const val REFRESH_PREFIX = "refresh"

data class MockTokens(val accessToken: String, val refreshToken: String)

// Issues and checks mock tokens. Each token carries its user id and expiry,
// so tokens saved on the device still work after the app restarts.
class MockTokenStore(
    private val now: () -> Long = { System.currentTimeMillis() },
    private val nonce: () -> String = { UUID.randomUUID().toString() },
) {

    fun issue(userId: Int): MockTokens = MockTokens(
        accessToken = "$ACCESS_PREFIX.$userId.${now() + ACCESS_TOKEN_LIFETIME_MS}.${nonce()}",
        refreshToken = "$REFRESH_PREFIX.$userId.${now() + REFRESH_TOKEN_LIFETIME_MS}.${nonce()}",
    )

    // User id for a valid access token, null when unknown or expired
    fun userIdForAccessToken(token: String): Int? = validUserId(token, ACCESS_PREFIX)

    // New token pair for a valid refresh token, null when unknown or expired
    fun refresh(refreshToken: String): MockTokens? = validUserId(refreshToken, REFRESH_PREFIX)?.let(::issue)

    // Token format: <prefix>.<userId>.<expiresAt>.<random>
    private fun validUserId(token: String, prefix: String): Int? {
        val parts = token.split(".")
        if (parts.size != 4 || parts[0] != prefix) return null
        val userId = parts[1].toIntOrNull()?.takeIf { MockUsers.findById(it) != null } ?: return null
        val expiresAt = parts[2].toLongOrNull() ?: return null
        return userId.takeIf { now() < expiresAt }
    }
}
