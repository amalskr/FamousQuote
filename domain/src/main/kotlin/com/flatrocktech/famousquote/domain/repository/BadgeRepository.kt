package com.flatrocktech.famousquote.domain.repository

import kotlinx.coroutines.flow.Flow

interface BadgeRepository {

    // True while the Profile tab has news to show, false until a badge is saved
    fun profileBadge(): Flow<Boolean>

    suspend fun setProfileBadge(isShown: Boolean)
}
