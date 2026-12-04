package com.flatrocktech.famousquote.data.repository

import com.flatrocktech.famousquote.data.local.token.AuthTokens
import com.flatrocktech.famousquote.data.local.token.TokenStorage
import com.flatrocktech.famousquote.data.mapper.toUser
import com.flatrocktech.famousquote.data.remote.dto.LoginRequestDto
import com.flatrocktech.famousquote.data.remote.dto.LoginResponseDto
import com.flatrocktech.famousquote.data.remote.safeApiCall
import com.flatrocktech.famousquote.data.remote.toDomainError
import com.flatrocktech.famousquote.domain.model.User
import com.flatrocktech.famousquote.domain.repository.AuthRepository
import io.ktor.client.HttpClient
import io.ktor.client.request.post
import io.ktor.client.request.setBody
import io.ktor.http.ContentType
import io.ktor.http.contentType
import kotlinx.coroutines.CancellationException

class AuthRepositoryImpl(
    private val client: HttpClient,
    private val tokenStorage: TokenStorage,
) : AuthRepository {

    // Calls /auth/login and saves both tokens, the user is returned only once tokens are saved
    override suspend fun login(username: String, password: String): Result<User> {
        val response = safeApiCall<LoginResponseDto> {
            client.post("auth/login") {
                contentType(ContentType.Application.Json)
                setBody(LoginRequestDto(username, password))
            }
        }.getOrElse { return Result.failure(it) }

        return try {
            tokenStorage.save(AuthTokens(response.accessToken, response.refreshToken))
            Result.success(response.toUser())
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            Result.failure(e.toDomainError())
        }
    }

    override suspend fun logout() = tokenStorage.clear()

    override suspend fun isLoggedIn(): Boolean = tokenStorage.tokens() != null
}
