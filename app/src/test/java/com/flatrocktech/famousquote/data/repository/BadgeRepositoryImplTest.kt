package com.flatrocktech.famousquote.data.repository

import androidx.datastore.preferences.core.PreferenceDataStoreFactory
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.TestScope
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.rules.TemporaryFolder

class BadgeRepositoryImplTest {

    @get:Rule
    val tempFolder = TemporaryFolder()

    private fun TestScope.repository() = BadgeRepositoryImpl(
        PreferenceDataStoreFactory.create(
            scope = backgroundScope,
            produceFile = { tempFolder.newFile("app_prefs.preferences_pb") },
        ),
    )

    @Test
    fun `badge is hidden by default`() = runTest {
        // Arrange
        val repository = repository()

        // Act
        val isShown = repository.profileBadge().first()

        // Assert
        assertFalse(isShown)
    }

    @Test
    fun `saved badge is read back`() = runTest {
        // Arrange
        val repository = repository()

        // Act
        repository.setProfileBadge(true)

        // Assert
        assertTrue(repository.profileBadge().first())
    }

    @Test
    fun `cleared badge is hidden`() = runTest {
        // Arrange
        val repository = repository()
        repository.setProfileBadge(true)

        // Act
        repository.setProfileBadge(false)

        // Assert
        assertFalse(repository.profileBadge().first())
    }
}
