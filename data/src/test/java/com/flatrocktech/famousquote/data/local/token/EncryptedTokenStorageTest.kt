package com.flatrocktech.famousquote.data.local.token

import androidx.datastore.preferences.core.PreferenceDataStoreFactory
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.core.DataStore
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.TestScope
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.rules.TemporaryFolder

class EncryptedTokenStorageTest {

    @get:Rule
    val tempFolder = TemporaryFolder()

    // Reversible stand-in for the Keystore cipher, which only runs on a device
    private class FakeCipher(private val failOnDecrypt: Boolean = false) : TokenCipher {
        override fun encrypt(plain: String) = "enc:" + plain.reversed()
        override fun decrypt(encrypted: String): String {
            check(!failOnDecrypt) { "key lost" }
            return encrypted.removePrefix("enc:").reversed()
        }
    }

    private val tokens = AuthTokens(accessToken = "access-1", refreshToken = "refresh-1")

    private fun TestScope.dataStore(): DataStore<Preferences> = PreferenceDataStoreFactory.create(
        scope = backgroundScope,
        produceFile = { tempFolder.newFile("auth_tokens.preferences_pb") },
    )

    private fun TestScope.storage(dataStore: DataStore<Preferences>, cipher: TokenCipher = FakeCipher()) =
        EncryptedTokenStorage(dataStore, cipher, UnconfinedTestDispatcher(testScheduler))

    @Test
    fun `empty storage returns null`() = runTest {
        // Arrange
        val storage = storage(dataStore())

        // Act
        val saved = storage.tokens()

        // Assert
        assertNull(saved)
    }

    @Test
    fun `saved tokens are read back`() = runTest {
        // Arrange
        val storage = storage(dataStore())
        storage.save(tokens)

        // Act
        val saved = storage.tokens()

        // Assert
        assertEquals(tokens, saved)
    }

    @Test
    fun `tokens are stored encrypted`() = runTest {
        // Arrange
        val dataStore = dataStore()
        val storage = storage(dataStore)

        // Act
        storage.save(tokens)

        // Assert
        val raw = dataStore.data.first().asMap().values.joinToString()
        assertFalse(raw.contains("access-1"))
        assertFalse(raw.contains("refresh-1"))
        assertTrue(raw.contains("enc:"))
    }

    @Test
    fun `save replaces old tokens`() = runTest {
        // Arrange
        val storage = storage(dataStore())
        storage.save(tokens)
        val newTokens = AuthTokens("access-2", "refresh-2")

        // Act
        storage.save(newTokens)

        // Assert
        assertEquals(newTokens, storage.tokens())
    }

    @Test
    fun `clear removes tokens`() = runTest {
        // Arrange
        val storage = storage(dataStore())
        storage.save(tokens)

        // Act
        storage.clear()

        // Assert
        assertNull(storage.tokens())
    }

    @Test
    fun `undecryptable tokens return null`() = runTest {
        // Arrange
        val dataStore = dataStore()
        storage(dataStore).save(tokens)
        val storageWithLostKey = storage(dataStore, FakeCipher(failOnDecrypt = true))

        // Act
        val saved = storageWithLostKey.tokens()

        // Assert
        assertNull(saved)
    }

    @Test
    fun `undecryptable tokens are cleared`() = runTest {
        // Arrange
        val dataStore = dataStore()
        storage(dataStore).save(tokens)
        val storageWithLostKey = storage(dataStore, FakeCipher(failOnDecrypt = true))

        // Act
        storageWithLostKey.tokens()

        // Assert
        assertTrue(dataStore.data.first().asMap().isEmpty())
    }
}
