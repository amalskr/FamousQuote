package com.flatrocktech.famousquote.presentation.home

import androidx.lifecycle.SavedStateHandle
import com.flatrocktech.famousquote.domain.event.AppEvent
import com.flatrocktech.famousquote.domain.event.AppEventBus
import com.flatrocktech.famousquote.domain.repository.InMemoryBadgeRepository
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.launch
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.TestScope
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class HomeViewModelTest {

    private val dispatcher = StandardTestDispatcher()
    private val eventBus = AppEventBus()
    private val badgeRepo = InMemoryBadgeRepository()

    // Opens Home and waits until it listens to app events
    private fun TestScope.openHome(savedState: SavedStateHandle = SavedStateHandle()): HomeViewModel {
        val viewModel = HomeViewModel(savedState, eventBus, badgeRepo)
        testScheduler.advanceUntilIdle()
        return viewModel
    }

    // Collects effects like the screen does; a new call is like the screen after rotation
    private fun TestScope.collectEffects(viewModel: HomeViewModel): List<HomeEffect> {
        val effects = mutableListOf<HomeEffect>()
        backgroundScope.launch(UnconfinedTestDispatcher(testScheduler)) { viewModel.effect.collect { effects += it } }
        return effects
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
    fun `quiz restarted shows the snackbar once`() = runTest(dispatcher) {
        // Arrange
        val viewModel = openHome()
        val effects = collectEffects(viewModel)

        // Act
        eventBus.emit(AppEvent.QuizRestarted)
        testScheduler.advanceUntilIdle()

        // Assert
        assertEquals(listOf(HomeEffect.ShowQuizRestarted), effects)
    }

    @Test
    fun `snackbar is not shown again to a new collector`() = runTest(dispatcher) {
        // Arrange
        val viewModel = openHome()
        collectEffects(viewModel)
        eventBus.emit(AppEvent.QuizRestarted)
        testScheduler.advanceUntilIdle()

        // Act
        val afterRotation = collectEffects(viewModel)
        testScheduler.advanceUntilIdle()

        // Assert
        assertTrue(afterRotation.isEmpty())
    }

    @Test
    fun `restart while no one collects is shown when the screen collects again`() = runTest(dispatcher) {
        // Arrange
        val viewModel = openHome()
        eventBus.emit(AppEvent.QuizRestarted)
        testScheduler.advanceUntilIdle()

        // Act
        val effects = collectEffects(viewModel)
        testScheduler.advanceUntilIdle()

        // Assert
        assertEquals(listOf(HomeEffect.ShowQuizRestarted), effects)
    }

    @Test
    fun `other app events show no snackbar`() = runTest(dispatcher) {
        // Arrange
        val viewModel = openHome()
        val effects = collectEffects(viewModel)

        // Act
        eventBus.emit(AppEvent.QuizCompleted)
        testScheduler.advanceUntilIdle()

        // Assert
        assertTrue(effects.isEmpty())
    }

    @Test
    fun `changing tab shows no snackbar`() = runTest(dispatcher) {
        // Arrange
        val viewModel = openHome()
        val effects = collectEffects(viewModel)
        eventBus.emit(AppEvent.QuizRestarted)
        testScheduler.advanceUntilIdle()

        // Act
        viewModel.onIntent(HomeIntent.SelectTab(HomeTab.Quiz))
        testScheduler.advanceUntilIdle()

        // Assert
        assertEquals(listOf(HomeEffect.ShowQuizRestarted), effects)
    }

    @Test
    fun `badge is hidden by default`() = runTest(dispatcher) {
        // Arrange
        val viewModel = openHome()

        // Act
        val isShown = viewModel.state.value.showProfileBadge

        // Assert
        assertFalse(isShown)
    }

    @Test
    fun `quiz completed shows the badge`() = runTest(dispatcher) {
        // Arrange
        val viewModel = openHome()

        // Act
        eventBus.emit(AppEvent.QuizCompleted)
        testScheduler.advanceUntilIdle()

        // Assert
        assertTrue(viewModel.state.value.showProfileBadge)
        assertTrue(badgeRepo.isShown)
    }

    @Test
    fun `opening Profile clears the badge`() = runTest(dispatcher) {
        // Arrange
        val viewModel = openHome()
        eventBus.emit(AppEvent.QuizCompleted)
        testScheduler.advanceUntilIdle()

        // Act
        viewModel.onIntent(HomeIntent.SelectTab(HomeTab.Profile))
        testScheduler.advanceUntilIdle()

        // Assert
        assertFalse(viewModel.state.value.showProfileBadge)
        assertFalse(badgeRepo.isShown)
    }

    @Test
    fun `opening another tab keeps the badge`() = runTest(dispatcher) {
        // Arrange
        val viewModel = openHome()
        eventBus.emit(AppEvent.QuizCompleted)
        testScheduler.advanceUntilIdle()

        // Act
        viewModel.onIntent(HomeIntent.SelectTab(HomeTab.Settings))
        testScheduler.advanceUntilIdle()

        // Assert
        assertTrue(viewModel.state.value.showProfileBadge)
    }

    @Test
    fun `saved badge is shown after process death`() = runTest(dispatcher) {
        // Arrange
        badgeRepo.setProfileBadge(true)

        // Act
        val restored = openHome()

        // Assert
        assertTrue(restored.state.value.showProfileBadge)
    }

    @Test
    fun `restored on the Profile tab clears the badge`() = runTest(dispatcher) {
        // Arrange
        badgeRepo.setProfileBadge(true)
        val savedState = SavedStateHandle(mapOf("selected_tab" to HomeTab.Profile))

        // Act
        val restored = openHome(savedState)

        // Assert
        assertFalse(restored.state.value.showProfileBadge)
        assertFalse(badgeRepo.isShown)
    }
}
