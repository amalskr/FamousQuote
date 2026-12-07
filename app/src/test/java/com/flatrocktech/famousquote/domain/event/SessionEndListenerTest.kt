package com.flatrocktech.famousquote.domain.event

import com.flatrocktech.famousquote.domain.repository.InMemoryBadgeRepository
import kotlinx.coroutines.test.TestScope
import kotlinx.coroutines.test.runCurrent
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class SessionEndListenerTest {

    private val eventBus = AppEventBus()
    private val badgeRepo = InMemoryBadgeRepository(isShown = true)

    // Starts listening like the app does on launch
    private fun TestScope.startListener() {
        SessionEndListener(eventBus, badgeRepo).start(backgroundScope)
        runCurrent()
    }

    @Test
    fun `logout clears the badge`() = runTest {
        // Arrange
        startListener()

        // Act
        eventBus.emit(AppEvent.Logout)
        runCurrent()

        // Assert
        assertFalse(badgeRepo.isShown)
    }

    @Test
    fun `session expired clears the badge`() = runTest {
        // Arrange
        startListener()

        // Act
        eventBus.emit(AppEvent.SessionExpired)
        runCurrent()

        // Assert
        assertFalse(badgeRepo.isShown)
    }

    @Test
    fun `other events keep the badge`() = runTest {
        // Arrange
        startListener()

        // Act
        eventBus.emit(AppEvent.QuizCompleted)
        eventBus.emit(AppEvent.QuizRestarted)
        runCurrent()

        // Assert
        assertTrue(badgeRepo.isShown)
    }
}
