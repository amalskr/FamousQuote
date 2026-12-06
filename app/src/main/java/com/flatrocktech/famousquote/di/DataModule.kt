package com.flatrocktech.famousquote.di

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.preferencesDataStore
import androidx.room.Room
import com.flatrocktech.famousquote.data.local.AppDatabase
import com.flatrocktech.famousquote.data.local.DATABASE_NAME
import com.flatrocktech.famousquote.data.local.quote.DataStoreQuoteSyncStorage
import com.flatrocktech.famousquote.data.local.quote.QuoteSyncStorage
import com.flatrocktech.famousquote.data.local.token.EncryptedTokenStorage
import com.flatrocktech.famousquote.data.local.token.KeystoreTokenCipher
import com.flatrocktech.famousquote.data.local.token.TokenCipher
import com.flatrocktech.famousquote.data.local.token.TokenStorage
import com.flatrocktech.famousquote.data.repository.AuthRepositoryImpl
import com.flatrocktech.famousquote.data.repository.BadgeRepositoryImpl
import com.flatrocktech.famousquote.data.repository.ProfileRepositoryImpl
import com.flatrocktech.famousquote.data.repository.QuoteRepositoryImpl
import com.flatrocktech.famousquote.data.repository.SettingsRepositoryImpl
import com.flatrocktech.famousquote.data.repository.StatsRepositoryImpl
import com.flatrocktech.famousquote.domain.repository.AuthRepository
import com.flatrocktech.famousquote.domain.repository.BadgeRepository
import com.flatrocktech.famousquote.domain.repository.ProfileRepository
import com.flatrocktech.famousquote.domain.repository.QuoteRepository
import com.flatrocktech.famousquote.domain.repository.SettingsRepository
import com.flatrocktech.famousquote.domain.repository.StatsRepository
import org.koin.android.ext.koin.androidContext
import org.koin.core.qualifier.named
import org.koin.dsl.module

private val Context.authDataStore: DataStore<Preferences> by preferencesDataStore(name = "auth_tokens")

private val Context.quoteSyncDataStore: DataStore<Preferences> by preferencesDataStore(name = "quote_sync")

private val Context.quizStatsDataStore: DataStore<Preferences> by preferencesDataStore(name = "quiz_stats")

private val Context.settingsDataStore: DataStore<Preferences> by preferencesDataStore(name = "settings")

private val Context.badgeDataStore: DataStore<Preferences> by preferencesDataStore(name = "badges")

private val AUTH_DATA_STORE = named("authDataStore")
private val QUOTE_SYNC_DATA_STORE = named("quoteSyncDataStore")
private val QUIZ_STATS_DATA_STORE = named("quizStatsDataStore")
private val SETTINGS_DATA_STORE = named("settingsDataStore")
private val BADGE_DATA_STORE = named("badgeDataStore")

// Network, database, storage and repository implementations
val dataModule = module {
    single(AUTH_DATA_STORE) { androidContext().authDataStore }
    single {
        Room.databaseBuilder(androidContext(), AppDatabase::class.java, DATABASE_NAME).build()
    }
    single { get<AppDatabase>().quoteDao() }
    single(QUOTE_SYNC_DATA_STORE) { androidContext().quoteSyncDataStore }
    single<QuoteSyncStorage> { DataStoreQuoteSyncStorage(dataStore = get(QUOTE_SYNC_DATA_STORE)) }
    single<TokenCipher> { KeystoreTokenCipher() }
    single<TokenStorage> { EncryptedTokenStorage(dataStore = get(AUTH_DATA_STORE), cipher = get()) }
    single<AuthRepository> { AuthRepositoryImpl(client = get(), tokenStorage = get()) }
    single<ProfileRepository> { ProfileRepositoryImpl(client = get()) }
    single<QuoteRepository> { QuoteRepositoryImpl(client = get(), quoteDao = get(), syncStorage = get()) }
    single(QUIZ_STATS_DATA_STORE) { androidContext().quizStatsDataStore }
    single<StatsRepository> { StatsRepositoryImpl(dataStore = get(QUIZ_STATS_DATA_STORE)) }
    single(SETTINGS_DATA_STORE) { androidContext().settingsDataStore }
    single<SettingsRepository> { SettingsRepositoryImpl(dataStore = get(SETTINGS_DATA_STORE)) }
    single(BADGE_DATA_STORE) { androidContext().badgeDataStore }
    single<BadgeRepository> { BadgeRepositoryImpl(dataStore = get(BADGE_DATA_STORE)) }
}
