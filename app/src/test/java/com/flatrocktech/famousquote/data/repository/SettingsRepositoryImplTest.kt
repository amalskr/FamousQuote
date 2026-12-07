package com.flatrocktech.famousquote.data.repository

import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.PreferenceDataStoreFactory
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import com.flatrocktech.famousquote.domain.model.QuizMode
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.TestScope
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test
import org.junit.rules.TemporaryFolder

class SettingsRepositoryImplTest {

    @get:Rule
    val tempFolder = TemporaryFolder()

    private fun TestScope.dataStore(): DataStore<Preferences> = PreferenceDataStoreFactory.create(
        scope = backgroundScope,
        produceFile = { tempFolder.newFile("app_prefs.preferences_pb") },
    )

    @Test
    fun `mode is Binary until one is saved`() = runTest {
        // Arrange
        val repository = SettingsRepositoryImpl(dataStore())

        // Act
        val mode = repository.quizMode().first()

        // Assert
        assertEquals(QuizMode.Binary, mode)
    }

    @Test
    fun `saved mode is read back`() = runTest {
        // Arrange
        val repository = SettingsRepositoryImpl(dataStore())

        // Act
        repository.setQuizMode(QuizMode.MultipleChoice)

        // Assert
        assertEquals(QuizMode.MultipleChoice, repository.quizMode().first())
    }

    @Test
    fun `unknown stored mode reads as Binary`() = runTest {
        // Arrange
        val dataStore = dataStore()
        dataStore.edit { it[stringPreferencesKey("quiz_mode")] = "Removed" }
        val repository = SettingsRepositoryImpl(dataStore)

        // Act
        val mode = repository.quizMode().first()

        // Assert
        assertEquals(QuizMode.Binary, mode)
    }
}
