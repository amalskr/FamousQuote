package com.flatrocktech.famousquote.domain.repository

import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow

// Keeps the badge in memory like DataStore keeps it on disk; share one instance to act like a restart
class InMemoryBadgeRepository(isShown: Boolean = false) : BadgeRepository {

    private val badge = MutableStateFlow(isShown)

    val isShown: Boolean get() = badge.value

    override fun profileBadge(): Flow<Boolean> = badge

    override suspend fun setProfileBadge(isShown: Boolean) {
        badge.value = isShown
    }
}
