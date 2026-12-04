package com.flatrocktech.famousquote.data.remote.mock

import okhttp3.Headers.Companion.toHeaders
import okhttp3.Interceptor
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.Protocol
import okhttp3.Request
import okhttp3.Response
import okhttp3.ResponseBody.Companion.toResponseBody
import kotlin.random.Random

// Host of the mock API, must match BuildConfig.BASE_URL while the mock is in use
const val MOCK_HOST = "mock.famousquote.app"

data class MockResponse(
    val code: Int,
    val body: String = "",
    val headers: Map<String, String> = emptyMap(),
)

class MockRoute(
    val method: String,
    val path: String,
    val handle: (Request) -> MockResponse,
)

// Random network delay range for every mock call
val MOCK_DELAY_MS = 300L..1500L

// Share of mock calls that fail with 500
const val MOCK_FAILURE_RATE = 0.1

private val jsonType = "application/json".toMediaType()

// Mock host requests from the matching route (method and path) after a random delay, 404 for unknown.
// About 10% of mock calls fail with 500 before reaching a route.
// Other hosts go to the real network, so only the base URL changes for a real server.
class MockInterceptor(
    private val routes: List<MockRoute>,
    private val delayMs: () -> Long = { MOCK_DELAY_MS.random() },
    private val sleep: (Long) -> Unit = { Thread.sleep(it) },
    private val shouldFail: () -> Boolean = { Random.nextDouble() < MOCK_FAILURE_RATE },
) : Interceptor {

    override fun intercept(chain: Interceptor.Chain): Response {
        val request = chain.request()
        if (request.url.host != MOCK_HOST) return chain.proceed(request)

        // custom Random network delay
        sleep(delayMs())

        val mock = if (shouldFail()) {
            MockResponse(500, """{"message":"Server error"}""")
        } else {
            val route = routes.firstOrNull {
                it.method == request.method && it.path == request.url.encodedPath
            }
            route?.handle(request) ?: MockResponse(404, """{"message":"Not found"}""")
        }

        return Response.Builder()
            .request(request)
            .protocol(Protocol.HTTP_1_1)
            .code(mock.code)
            .message(mock.code.toString())
            .headers(mock.headers.toHeaders())
            .header("Content-Type", jsonType.toString())
            .body(mock.body.toResponseBody(jsonType))
            .build()
    }
}