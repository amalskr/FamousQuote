package com.flatrocktech.famousquote.presentation.settings

import com.flatrocktech.famousquote.domain.event.AppEvent
import com.flatrocktech.famousquote.domain.event.AppEventBus
import com.flatrocktech.famousquote.domain.model.QuizMode
import com.flatrocktech.famousquote.domain.repository.InMemorySettingsRepository
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.TestScope
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class SettingsViewModelTest {

    private val dispatcher = StandardTestDispatcher()
    private val settingsRepo = InMemorySettingsRepository()
    private val eventBus = AppEventBus()

    // Opens Settings and waits until the saved mode is shown
    private fun TestScope.openSettings(): SettingsViewModel {
        val viewModel = SettingsViewModel(settingsRepo, eventBus)
        testScheduler.advanceUntilIdle()
        return viewModel
    }

    // Collects every app event sent while the test runs
    private fun TestScope.collectEvents(): List<AppEvent> {
        val events = mutableListOf<AppEvent>()
        backgroundScope.launch(UnconfinedTestDispatcher(testScheduler)) { eventBus.events.collect { events += it } }
        return events
    }

    @Before
    fun setUp() {
        Dispatchers.setMain(dispatcher)
    }

    @After
    fun tearDown() {
        Dispatchers.resetMain()
    }

    @Test
    fun `settings start in Binary mode`() = runTest(dispatcher) {
        // Arrange
        val viewModel = SettingsViewModel(settingsRepo, eventBus)

        // Act
        testScheduler.advanceUntilIdle()

        // Assert
        assertEquals(QuizMode.Binary, viewModel.state.value.mode)
    }

    @Test
    fun `selecting a new mode saves it`() = runTest(dispatcher) {
        // Arrange
        val viewModel = openSettings()

        // Act
        viewModel.onIntent(SettingsIntent.SelectMode(QuizMode.MultipleChoice))
        testScheduler.advanceUntilIdle()

        // Assert
        assertEquals(QuizMode.MultipleChoice, settingsRepo.quizMode().first())
        assertEquals(QuizMode.MultipleChoice, viewModel.state.value.mode)
    }

    @Test
    fun `selecting a new mode emits QuizRestarted once`() = runTest(dispatcher) {
        // Arrange
        val viewModel = openSettings()
        val events = collectEvents()

        // Act
        viewModel.onIntent(SettingsIntent.SelectMode(QuizMode.MultipleChoice))
        testScheduler.advanceUntilIdle()

        // Assert
        assertEquals(listOf(AppEvent.QuizRestarted), events)
    }

    @Test
    fun `selecting the same mode neither saves nor emits`() = runTest(dispatcher) {
        // Arrange
        val viewModel = openSettings()
        val events = collectEvents()

        // Act
        viewModel.onIntent(SettingsIntent.SelectMode(QuizMode.Binary))
        testScheduler.advanceUntilIdle()

        // Assert
        assertEquals(0, settingsRepo.saveCount)
        assertTrue(events.isEmpty())
    }

    @Test
    fun `fast taps save the last selected mode`() = runTest(dispatcher) {
        // Arrange
        val viewModel = openSettings()

        // Act
        viewModel.onIntent(SettingsIntent.SelectMode(QuizMode.MultipleChoice))
        viewModel.onIntent(SettingsIntent.SelectMode(QuizMode.Binary))
        testScheduler.advanceUntilIdle()

        // Assert
        assertEquals(QuizMode.Binary, settingsRepo.quizMode().first())
        assertEquals(QuizMode.Binary, viewModel.state.value.mode)
    }

    @Test
    fun `saved mode is shown after a new ViewModel`() = runTest(dispatcher) {
        // Arrange
        openSettings().onIntent(SettingsIntent.SelectMode(QuizMode.MultipleChoice))
        testScheduler.advanceUntilIdle()

        // Act
        val restored = openSettings()

        // Assert
        assertEquals(QuizMode.MultipleChoice, restored.state.value.mode)
    }
}
