package com.flatrocktech.famousquote.domain.event

import com.flatrocktech.famousquote.domain.repository.BadgeRepository
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.launch

// Lives as long as the app, so it hears Logout and SessionExpired even while navigation
// destroys the screens; clears what belonged to the ended session so the next login starts clean
class SessionEndListener(
    private val eventBus: AppEventBus,
    private val badgeRepo: BadgeRepository,
) {

    fun start(scope: CoroutineScope) {
        scope.launch {
            eventBus.events.collect { event ->
                if (event == AppEvent.Logout || event == AppEvent.SessionExpired) {
                    badgeRepo.setProfileBadge(false)
                }
            }
        }
    }
}
