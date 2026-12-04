package com.flatrocktech.famousquote.data.remote

import android.util.Log
import com.flatrocktech.famousquote.BuildConfig
import io.ktor.client.HttpClient
import io.ktor.client.engine.okhttp.OkHttp
import io.ktor.client.plugins.contentnegotiation.ContentNegotiation
import io.ktor.client.plugins.defaultRequest
import io.ktor.client.plugins.logging.LogLevel
import io.ktor.client.plugins.logging.Logger
import io.ktor.client.plugins.logging.Logging
import io.ktor.serialization.kotlinx.json.json
import kotlinx.serialization.json.Json

private const val LOG_TAG = "HttpClient"

val networkJson = Json {
    ignoreUnknownKeys = true
    explicitNulls = false
}

// Builds the app HttpClient: OkHttp engine, base URL, JSON, and request logging in debug builds only
fun createHttpClient(json: Json): HttpClient = HttpClient(OkHttp) {
    expectSuccess = false

    defaultRequest {
        url(BuildConfig.BASE_URL)
    }

    install(ContentNegotiation) {
        json(json)
    }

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