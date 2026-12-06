package com.flatrocktech.famousquote.domain.repository

import com.flatrocktech.famousquote.domain.model.User

interface AuthRepository {
    suspend fun login(username: String, password: String): Result<User>
    suspend fun logout()
    suspend fun isLoggedIn(): Boolean
}
