package com.flatrocktech.famousquote.domain.usecase

import com.flatrocktech.famousquote.domain.repository.AuthRepository

class IsLoggedInUseCase(private val authRepository: AuthRepository) {
    suspend operator fun invoke(): Boolean = authRepository.isLoggedIn()
}
