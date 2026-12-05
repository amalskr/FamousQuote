package com.flatrocktech.famousquote.presentation.profile

import androidx.lifecycle.SavedStateHandle
import com.flatrocktech.famousquote.domain.event.AppEvent
import com.flatrocktech.famousquote.domain.event.AppEventBus
import com.flatrocktech.famousquote.domain.repository.AuthRepository
import io.mockk.coEvery
import io.mockk.coVerify
import io.mockk.mockk
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.async
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runCurrent
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class ProfileViewModelTest {

    private val dispatcher = StandardTestDispatcher()
    private val authRepo = mockk<AuthRepository>()
    private val eventBus = AppEventBus()
    private val savedStateHandle = SavedStateHandle()
    private val viewModel = ProfileViewModel(authRepo, eventBus, savedStateHandle)

    @Before
    fun setUp() {
        Dispatchers.setMain(dispatcher)
        coEvery { authRepo.logout() } returns Unit
    }

    @After
    fun tearDown() {
        Dispatchers.resetMain()
    }

    @Test
    fun `logout dialog is hidden by default`() {
        // Arrange
        val state = viewModel.state.value

        // Act
        val dialogShown = state.showLogoutDialog

        // Assert
        assertFalse(dialogShown)
    }

    @Test
    fun `logout click opens the confirmation dialog`() {
        // Arrange
        val intent = ProfileIntent.LogoutClicked

        // Act
        viewModel.onIntent(intent)

        // Assert
        assertTrue(viewModel.state.value.showLogoutDialog)
    }

    @Test
    fun `cancel closes the dialog without logging out`() = runTest(dispatcher) {
        // Arrange
        viewModel.onIntent(ProfileIntent.LogoutClicked)

        // Act
        viewModel.onIntent(ProfileIntent.LogoutDismissed)
        advanceUntilIdle()

        // Assert
        assertFalse(viewModel.state.value.showLogoutDialog)
        coVerify(exactly = 0) { authRepo.logout() }
    }

    @Test
    fun `confirm logs out and emits Logout`() = runTest(dispatcher) {
        // Arrange
        val event = async { eventBus.events.first() }
        runCurrent()
        viewModel.onIntent(ProfileIntent.LogoutClicked)

        // Act
        viewModel.onIntent(ProfileIntent.LogoutConfirmed)
        advanceUntilIdle()

        // Assert
        coVerify(exactly = 1) { authRepo.logout() }
        assertEquals(AppEvent.Logout, event.await())
    }

    @Test
    fun `confirm closes the dialog and shows logging out`() = runTest(dispatcher) {
        // Arrange
        viewModel.onIntent(ProfileIntent.LogoutClicked)

        // Act
        viewModel.onIntent(ProfileIntent.LogoutConfirmed)

        // Assert
        assertEquals(ProfileState(showLogoutDialog = false, isLoggingOut = true), viewModel.state.value)
    }

    @Test
    fun `repeated confirms log out once`() = runTest(dispatcher) {
        // Arrange
        coEvery { authRepo.logout() } coAnswers { delay(1_000) }
        viewModel.onIntent(ProfileIntent.LogoutConfirmed)
        runCurrent()

        // Act
        repeat(3) { viewModel.onIntent(ProfileIntent.LogoutConfirmed) }
        advanceUntilIdle()

        // Assert
        coVerify(exactly = 1) { authRepo.logout() }
    }

    @Test
    fun `open dialog is restored after process death`() {
        // Arrange
        viewModel.onIntent(ProfileIntent.LogoutClicked)

        // Act
        val restored = ProfileViewModel(authRepo, eventBus, savedStateHandle)

        // Assert
        assertTrue(restored.state.value.showLogoutDialog)
    }
}
