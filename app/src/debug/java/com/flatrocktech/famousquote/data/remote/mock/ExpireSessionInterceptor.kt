package com.flatrocktech.famousquote.data.remote.mock

import okhttp3.Interceptor
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.Protocol
import okhttp3.Request
import okhttp3.Response
import okhttp3.ResponseBody.Companion.toResponseBody
import java.util.concurrent.atomic.AtomicBoolean

// Debug builds only: one shot "expire session", armed from Settings; in memory, off after a restart
class ExpireSessionSwitch {
    private val armed = AtomicBoolean(false)

    val expireArmed: Boolean get() = armed.get()

    fun arm() = armed.set(true)

    // Turns the flag off, true only for the caller that found it armed
    fun disarm(): Boolean = armed.compareAndSet(true, false)
}

// While armed, rejects Bearer calls (as if the access token expired) and then the refresh,
// so the real refresh path logs the user out; the rejected refresh turns the flag off
class ExpireSessionInterceptor(private val switch: ExpireSessionSwitch) : Interceptor {

    override fun intercept(chain: Interceptor.Chain): Response {
        val request = chain.request()
        if (!switch.expireArmed) return chain.proceed(request)

        if (request.url.encodedPath.endsWith("auth/refresh")) {
            if (switch.disarm()) return unauthorized(request, """{"message":"Invalid refresh token"}""")
        } else if (request.header("Authorization")?.startsWith("Bearer ") == true) {
            return unauthorized(request, """{"message":"Token expired"}""", "WWW-Authenticate" to "Bearer")
        }
        return chain.proceed(request)
    }

    private fun unauthorized(request: Request, body: String, vararg headers: Pair<String, String>): Response {
        val builder = Response.Builder()
            .request(request)
            .protocol(Protocol.HTTP_1_1)
            .code(401)
            .message("Unauthorized")
            .body(body.toResponseBody(jsonType))
        headers.forEach { (name, value) -> builder.header(name, value) }
        return builder.build()
    }

    private companion object {
        val jsonType = "application/json".toMediaType()
    }
}
