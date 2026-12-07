package com.flatrocktech.famousquote.domain.model

// App errors without any HTTP knowledge, mapped from network failures in data
sealed class DomainError(cause: Throwable? = null) : Exception(cause) {
    data object NoConnection : DomainError()
    data object WrongCredentials : DomainError()
    data object ServerError : DomainError()
    class Unknown(cause: Throwable? = null) : DomainError(cause)
}
