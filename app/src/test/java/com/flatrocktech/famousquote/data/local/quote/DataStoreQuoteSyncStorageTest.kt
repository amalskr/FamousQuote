package com.flatrocktech.famousquote.data.local.quote

import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.PreferenceDataStoreFactory
import androidx.datastore.preferences.core.Preferences
import kotlinx.coroutines.test.TestScope
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.rules.TemporaryFolder

class DataStoreQuoteSyncStorageTest {

    @get:Rule
    val tempFolder = TemporaryFolder()

    private fun TestScope.dataStore(): DataStore<Preferences> = PreferenceDataStoreFactory.create(
        scope = backgroundScope,
        produceFile = { tempFolder.newFile("quote_sync.preferences_pb") },
    )

    @Test
    fun `new storage is not synced`() = runTest {
        // Arrange
        val storage = DataStoreQuoteSyncStorage(dataStore())

        // Act
        val synced = storage.isSynced()

        // Assert
        assertFalse(synced)
    }

    @Test
    fun `synced flag is read back`() = runTest {
        // Arrange
        val storage = DataStoreQuoteSyncStorage(dataStore())

        // Act
        storage.setSynced(true)

        // Assert
        assertTrue(storage.isSynced())
    }

    @Test
    fun `synced flag can be cleared`() = runTest {
        // Arrange
        val storage = DataStoreQuoteSyncStorage(dataStore())
        storage.setSynced(true)

        // Act
        storage.setSynced(false)

        // Assert
        assertFalse(storage.isSynced())
    }
}
