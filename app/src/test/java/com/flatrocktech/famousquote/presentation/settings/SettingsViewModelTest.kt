package com.flatrocktech.famousquote.presentation.settings

import com.flatrocktech.famousquote.domain.model.QuizMode
import org.junit.Assert.assertEquals
import org.junit.Test

class SettingsViewModelTest {

    @Test
    fun `settings start in Binary mode`() {
        // Arrange
        val viewModel = SettingsViewModel()

        // Act
        val mode = viewModel.state.value.mode

        // Assert
        assertEquals(QuizMode.Binary, mode)
    }

    @Test
    fun `selecting Multiple choice updates the mode`() {
        // Arrange
        val viewModel = SettingsViewModel()

        // Act
        viewModel.onIntent(SettingsIntent.SelectMode(QuizMode.MultipleChoice))

        // Assert
        assertEquals(QuizMode.MultipleChoice, viewModel.state.value.mode)
    }

    @Test
    fun `selecting Binary after Multiple choice switches back`() {
        // Arrange
        val viewModel = SettingsViewModel()
        viewModel.onIntent(SettingsIntent.SelectMode(QuizMode.MultipleChoice))

        // Act
        viewModel.onIntent(SettingsIntent.SelectMode(QuizMode.Binary))

        // Assert
        assertEquals(QuizMode.Binary, viewModel.state.value.mode)
    }
}
