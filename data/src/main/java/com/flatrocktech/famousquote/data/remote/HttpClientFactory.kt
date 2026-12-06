package com.flatrocktech.famousquote.data.remote

import android.util.Log
import com.flatrocktech.famousquote.data.BuildConfig
import com.flatrocktech.famousquote.data.local.token.TokenStorage
import com.flatrocktech.famousquote.domain.event.AppEventBus
import io.ktor.client.HttpClient
import io.ktor.client.engine.okhttp.OkHttp
import io.ktor.client.plugins.contentnegotiation.ContentNegotiation
import io.ktor.client.plugins.defaultRequest
import io.ktor.client.plugins.logging.LogLevel
import io.ktor.client.plugins.logging.Logger
import io.ktor.client.plugins.logging.Logging
import io.ktor.serialization.kotlinx.json.json
import kotlinx.serialization.json.Json
import okhttp3.Interceptor

private const val LOG_TAG = "HttpClient"

val networkJson = Json {
    ignoreUnknownKeys = true
    explicitNulls = false
}

// Builds the app HttpClient: OkHttp engine with interceptors, base URL, JSON, Bearer auth, and request logging in debug builds only
fun createHttpClient(
    json: Json,
    interceptors: List<Interceptor>,
    tokenStorage: TokenStorage,
    eventBus: AppEventBus,
): HttpClient = HttpClient(OkHttp) {
    expectSuccess = false

    engine {
        interceptors.forEach { addInterceptor(it) }
    }

    defaultRequest {
        url(BuildConfig.BASE_URL)
    }

    install(ContentNegotiation) {
        json(json)
    }

    installBearerAuth(tokenStorage, eventBus)

    if (BuildConfig.DEBUG) {
        install(Logging) {
            level = LogLevel.ALL
            logger = object : Logger {
                override fun log(message: String) {
                    Log.d(LOG_TAG, message)
                }
            }
        }
    }
}