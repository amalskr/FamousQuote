package com.flatrocktech.famousquote.data.repository

import androidx.datastore.preferences.core.PreferenceDataStoreFactory
import com.flatrocktech.famousquote.domain.model.QuizStats
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.TestScope
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test
import org.junit.rules.TemporaryFolder

class StatsRepositoryImplTest {

    @get:Rule
    val tempFolder = TemporaryFolder()

    private fun TestScope.repository() = StatsRepositoryImpl(
        PreferenceDataStoreFactory.create(
            scope = backgroundScope,
            produceFile = { tempFolder.newFile("quiz_stats.preferences_pb") },
        ),
    )

    @Test
    fun `stats start at zero`() = runTest {
        // Arrange
        val repository = repository()

        // Act
        val stats = repository.stats().first()

        // Assert
        assertEquals(QuizStats(sessionsPlayed = 0, bestScore = 0), stats)
    }

    @Test
    fun `first session counts one and sets the best score`() = runTest {
        // Arrange
        val repository = repository()

        // Act
        repository.recordSession(score = 6)

        // Assert
        assertEquals(QuizStats(sessionsPlayed = 1, bestScore = 6), repository.stats().first())
    }

    @Test
    fun `lower score keeps the best score`() = runTest {
        // Arrange
        val repository = repository()
        repository.recordSession(score = 8)

        // Act
        repository.recordSession(score = 3)

        // Assert
        assertEquals(QuizStats(sessionsPlayed = 2, bestScore = 8), repository.stats().first())
    }

    @Test
    fun `higher score replaces the best score`() = runTest {
        // Arrange
        val repository = repository()
        repository.recordSession(score = 4)

        // Act
        repository.recordSession(score = 9)

        // Assert
        assertEquals(QuizStats(sessionsPlayed = 2, bestScore = 9), repository.stats().first())
    }
}
