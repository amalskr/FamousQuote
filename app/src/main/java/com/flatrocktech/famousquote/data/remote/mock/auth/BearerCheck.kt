package com.flatrocktech.famousquote.data.remote.mock.auth

import com.flatrocktech.famousquote.data.remote.mock.MockResponse
import okhttp3.Request

private const val BEARER_PREFIX = "Bearer "

private val invalidAccessToken = MockResponse(
    code = 401,
    body = """{"message":"Invalid or expired access token"}""",
    headers = mapOf("WWW-Authenticate" to "Bearer"),
)

// Runs the handler with the user id from a valid Bearer access token, 401 when missing or expired
fun MockTokenStore.withBearer(request: Request, handler: (userId: Int) -> MockResponse): MockResponse {
    val header = request.header("Authorization")
        ?.takeIf { it.startsWith(BEARER_PREFIX, ignoreCase = true) }
        ?: return invalidAccessToken
    val userId = userIdForAccessToken(header.substring(BEARER_PREFIX.length).trim())
        ?: return invalidAccessToken
    return handler(userId)
}
