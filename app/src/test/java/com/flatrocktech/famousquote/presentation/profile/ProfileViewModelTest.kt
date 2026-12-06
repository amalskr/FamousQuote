package com.flatrocktech.famousquote.presentation.profile

import androidx.lifecycle.SavedStateHandle
import com.flatrocktech.famousquote.R
import com.flatrocktech.famousquote.domain.event.AppEvent
import com.flatrocktech.famousquote.domain.event.AppEventBus
import com.flatrocktech.famousquote.domain.model.DomainError
import com.flatrocktech.famousquote.domain.model.QuizStats
import com.flatrocktech.famousquote.domain.model.User
import com.flatrocktech.famousquote.domain.repository.AuthRepository
import com.flatrocktech.famousquote.domain.repository.ProfileRepository
import com.flatrocktech.famousquote.domain.repository.StatsRepository
import io.mockk.coEvery
import io.mockk.coVerify
import io.mockk.every
import io.mockk.mockk
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.async
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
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
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class ProfileViewModelTest {

    private val dispatcher = StandardTestDispatcher()
    private val authRepo = mockk<AuthRepository>()
    private val profileRepo = mockk<ProfileRepository>()
    private val statsRepo = mockk<StatsRepository>()
    private val storedStats = MutableStateFlow(QuizStats(sessionsPlayed = 0, bestScore = 0))
    private val eventBus = AppEventBus()
    private val savedStateHandle = SavedStateHandle()
    private val user = User(1, "candidate", "candidate@famousquote.app", "Quiz", "Candidate")

    // Created on first use, after Main is set, because init starts loading the profile
    private val viewModel by lazy { newViewModel() }

    private fun newViewModel() = ProfileViewModel(authRepo, profileRepo, statsRepo, eventBus, savedStateHandle)

    @Before
    fun setUp() {
        Dispatchers.setMain(dispatcher)
        coEvery { authRepo.logout() } returns Unit
        coEvery { profileRepo.getProfile() } returns Result.success(user)
        every { statsRepo.stats() } returns storedStats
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
        val state = viewModel.state.value
        assertFalse(state.showLogoutDialog)
        assertTrue(state.isLoggingOut)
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
        val restored = newViewModel()

        // Assert
        assertTrue(restored.state.value.showLogoutDialog)
    }

    @Test
    fun `opening shows loading`() {
        // Arrange
        val state = viewModel.state.value

        // Act
        val isLoading = state.isLoading

        // Assert
        assertTrue(isLoading)
    }

    @Test
    fun `loaded profile shows the user`() = runTest(dispatcher) {
        // Arrange
        val viewModel = newViewModel()

        // Act
        advanceUntilIdle()

        // Assert
        assertEquals(user, viewModel.state.value.user)
        assertFalse(viewModel.state.value.isLoading)
        assertNull(viewModel.state.value.error)
    }

    @Test
    fun `no connection shows its error`() = runTest(dispatcher) {
        // Arrange
        coEvery { profileRepo.getProfile() } returns Result.failure(DomainError.NoConnection)
        val viewModel = newViewModel()

        // Act
        advanceUntilIdle()

        // Assert
        assertEquals(R.string.profile_error_no_connection, viewModel.state.value.error)
        assertFalse(viewModel.state.value.isLoading)
    }

    @Test
    fun `server error shows its error`() = runTest(dispatcher) {
        // Arrange
        coEvery { profileRepo.getProfile() } returns Result.failure(DomainError.ServerError)
        val viewModel = newViewModel()

        // Act
        advanceUntilIdle()

        // Assert
        assertEquals(R.string.profile_error_server, viewModel.state.value.error)
    }

    @Test
    fun `other failure shows the unknown error`() = runTest(dispatcher) {
        // Arrange
        coEvery { profileRepo.getProfile() } returns Result.failure(DomainError.Unknown())
        val viewModel = newViewModel()

        // Act
        advanceUntilIdle()

        // Assert
        assertEquals(R.string.profile_error_unknown, viewModel.state.value.error)
    }

    @Test
    fun `retry after an error loads the user`() = runTest(dispatcher) {
        // Arrange
        coEvery { profileRepo.getProfile() } returns Result.failure(DomainError.NoConnection) andThen Result.success(user)
        viewModel.state.value
        advanceUntilIdle()

        // Act
        viewModel.onIntent(ProfileIntent.Retry)
        advanceUntilIdle()

        // Assert
        assertEquals(user, viewModel.state.value.user)
        assertNull(viewModel.state.value.error)
    }

    @Test
    fun `retry while loading does not load again`() = runTest(dispatcher) {
        // Arrange
        coEvery { profileRepo.getProfile() } coAnswers { delay(1_000); Result.success(user) }
        viewModel.state.value

        // Act
        repeat(3) { viewModel.onIntent(ProfileIntent.Retry) }
        advanceUntilIdle()

        // Assert
        coVerify(exactly = 1) { profileRepo.getProfile() }
    }

    @Test
    fun `stats are zero before any quiz`() = runTest(dispatcher) {
        // Arrange
        val viewModel = newViewModel()

        // Act
        advanceUntilIdle()

        // Assert
        assertEquals(QuizStats(sessionsPlayed = 0, bestScore = 0), viewModel.state.value.stats)
    }

    @Test
    fun `stored stats are shown`() = runTest(dispatcher) {
        // Arrange
        storedStats.value = QuizStats(sessionsPlayed = 3, bestScore = 8)
        val viewModel = newViewModel()

        // Act
        advanceUntilIdle()

        // Assert
        assertEquals(QuizStats(sessionsPlayed = 3, bestScore = 8), viewModel.state.value.stats)
    }

    @Test
    fun `finished quiz updates the stats live`() = runTest(dispatcher) {
        // Arrange
        val viewModel = newViewModel()
        advanceUntilIdle()

        // Act
        storedStats.value = QuizStats(sessionsPlayed = 1, bestScore = 7)
        advanceUntilIdle()

        // Assert
        assertEquals(QuizStats(sessionsPlayed = 1, bestScore = 7), viewModel.state.value.stats)
    }

    @Test
    fun `stats are shown when the profile fails to load`() = runTest(dispatcher) {
        // Arrange
        coEvery { profileRepo.getProfile() } returns Result.failure(DomainError.NoConnection)
        storedStats.value = QuizStats(sessionsPlayed = 2, bestScore = 5)
        val viewModel = newViewModel()

        // Act
        advanceUntilIdle()

        // Assert
        assertEquals(QuizStats(sessionsPlayed = 2, bestScore = 5), viewModel.state.value.stats)
        assertEquals(R.string.profile_error_no_connection, viewModel.state.value.error)
    }
}
