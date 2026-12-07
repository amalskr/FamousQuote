package com.flatrocktech.famousquote.data.local

import androidx.datastore.preferences.core.PreferenceDataStoreFactory
import com.flatrocktech.famousquote.data.local.quote.DataStoreQuoteSyncStorage
import com.flatrocktech.famousquote.data.repository.SettingsRepositoryImpl
import com.flatrocktech.famousquote.data.repository.StatsRepositoryImpl
import com.flatrocktech.famousquote.domain.model.QuizMode
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.rules.TemporaryFolder

// Quote sync, stats and settings share one app_prefs file; each must leave the others' keys alone
class AppPrefsSharingTest {

    @get:Rule
    val tempFolder = TemporaryFolder()

    @Test
    fun `recording a session keeps the saved mode and sync flag`() = runTest {
        // Arrange
        val appPrefs = PreferenceDataStoreFactory.create(
            scope = backgroundScope,
            produceFile = { tempFolder.newFile("app_prefs.preferences_pb") },
        )
        val stats = StatsRepositoryImpl(appPrefs)
        val settings = SettingsRepositoryImpl(appPrefs)
        val syncStorage = DataStoreQuoteSyncStorage(appPrefs)
        settings.setQuizMode(QuizMode.MultipleChoice)
        syncStorage.setSynced(true)

        // Act
        stats.recordSession(score = 5)

        // Assert
        assertEquals(QuizMode.MultipleChoice, settings.quizMode().first())
        assertTrue(syncStorage.isSynced())
    }
}
