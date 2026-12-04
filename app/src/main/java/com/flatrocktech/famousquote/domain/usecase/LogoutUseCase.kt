package com.flatrocktech.famousquote.domain.usecase

import com.flatrocktech.famousquote.domain.repository.AuthRepository

class LogoutUseCase(private val authRepository: AuthRepository) {
    suspend operator fun invoke() = authRepository.logout()
}
