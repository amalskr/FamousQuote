package com.flatrocktech.famousquote.data.repository

import com.flatrocktech.famousquote.data.mapper.toUser
import com.flatrocktech.famousquote.data.remote.dto.UserDto
import com.flatrocktech.famousquote.data.remote.safeApiCall
import com.flatrocktech.famousquote.domain.model.User
import com.flatrocktech.famousquote.domain.repository.ProfileRepository
import io.ktor.client.HttpClient
import io.ktor.client.request.get

class ProfileRepositoryImpl(
    private val client: HttpClient,
) : ProfileRepository {

    // Calls /auth/me, the Bearer token is added by the client
    override suspend fun getProfile(): Result<User> {
        return safeApiCall<UserDto> {
            client.get("auth/me")
        }.map { it.toUser() }
    }
}
