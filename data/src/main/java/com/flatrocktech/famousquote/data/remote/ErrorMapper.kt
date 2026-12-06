package com.flatrocktech.famousquote.data.remote

import com.flatrocktech.famousquote.domain.model.DomainError
import io.ktor.client.call.body
import io.ktor.client.statement.HttpResponse
import io.ktor.http.HttpStatusCode
import io.ktor.http.isSuccess
import kotlinx.coroutines.CancellationException
import java.io.IOException

// Null for success, otherwise the matching domain error
fun HttpStatusCode.toDomainError(): DomainError? = when {
    isSuccess() -> null
    this == HttpStatusCode.Unauthorized -> DomainError.WrongCredentials
    value in 500..599 -> DomainError.ServerError
    else -> DomainError.Unknown()
}

fun Throwable.toDomainError(): DomainError = when (this) {
    is DomainError -> this
    is IOException -> DomainError.NoConnection
    else -> DomainError.Unknown(this)
}

// Runs a request and returns the parsed body, or a domain error for bad status and exceptions
suspend inline fun <reified T> safeApiCall(crossinline call: suspend () -> HttpResponse): Result<T> =
    try {
        val response = call()
        when (val error = response.status.toDomainError()) {
            null -> Result.success(response.body<T>())
            else -> Result.failure(error)
        }
    } catch (e: CancellationException) {
        throw e
    } catch (e: Throwable) {
        Result.failure(e.toDomainError())
    }
