package com.flatrocktech.famousquote.data.remote.mock

import okhttp3.Interceptor
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.Protocol
import okhttp3.Request
import okhttp3.Response
import okhttp3.ResponseBody.Companion.toResponseBody

// Host of the mock API, must match BuildConfig.BASE_URL while the mock is in use
const val MOCK_HOST = "mock.famousquote.app"

data class MockResponse(val code: Int, val body: String = "")

class MockRoute(
    val method: String,
    val path: String,
    val handle: (Request) -> MockResponse,
)

private val jsonType = "application/json".toMediaType()

// Mock host requests from the matching route (method and path), 404 for unknown.
// Other hosts go to the real network, so only the base URL changes for a real server.
class MockInterceptor(private val routes: List<MockRoute>) : Interceptor {

    override fun intercept(chain: Interceptor.Chain): Response {
        val request = chain.request()
        if (request.url.host != MOCK_HOST) return chain.proceed(request)

        val route = routes.firstOrNull {
            it.method == request.method && it.path == request.url.encodedPath
        }
        val mock = route?.handle(request) ?: MockResponse(404, """{"message":"Not found"}""")

        return Response.Builder()
            .request(request)
            .protocol(Protocol.HTTP_1_1)
            .code(mock.code)
            .message(mock.code.toString())
            .body(mock.body.toResponseBody(jsonType))
            .build()
    }
}
