package com.flatrocktech.famousquote.domain.usecase

import com.flatrocktech.famousquote.domain.model.User
import com.flatrocktech.famousquote.domain.repository.AuthRepository

class LoginUseCase(private val authRepository: AuthRepository) {

    // Username is trimmed, password is sent as typed
    suspend operator fun invoke(username: String, password: String): Result<User> {
        return authRepository.login(username.trim(), password)
    }
}
