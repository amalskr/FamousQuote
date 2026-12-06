package com.flatrocktech.famousquote.domain.event

import app.cash.turbine.test
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.withTimeout
import org.junit.Assert.assertEquals
import org.junit.Test

class AppEventBusTest {

    private val bus = AppEventBus()

    @Test
    fun `listener receives emitted event`() = runTest {
        bus.events.test {
            // Arrange
            val event = AppEvent.SessionExpired

            // Act
            bus.emit(event)

            // Assert
            assertEquals(event, awaitItem())
        }
    }

    @Test
    fun `listener receives events in order`() = runTest {
        bus.events.test {
            // Arrange
            val events = listOf(AppEvent.QuizCompleted, AppEvent.Logout)

            // Act
            events.forEach { bus.emit(it) }

            // Assert
            assertEquals(events, listOf(awaitItem(), awaitItem()))
        }
    }

    @Test
    fun `emit without listeners does not suspend`() = runTest {
        // Arrange
        val event = AppEvent.QuizRestarted

        // Act
        withTimeout(1_000) { bus.emit(event) }

        // Assert
        assertEquals(0, bus.events.replayCache.size)
    }

    @Test
    fun `late listener does not get old events`() = runTest {
        // Arrange
        bus.emit(AppEvent.Logout)

        bus.events.test {
            // Act
            bus.emit(AppEvent.SessionExpired)

            // Assert
            assertEquals(AppEvent.SessionExpired, awaitItem())
        }
    }
}
