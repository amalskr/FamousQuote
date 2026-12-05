package com.flatrocktech.famousquote.domain.repository

import com.flatrocktech.famousquote.domain.model.User

interface ProfileRepository {
    suspend fun getProfile(): Result<User>
}
