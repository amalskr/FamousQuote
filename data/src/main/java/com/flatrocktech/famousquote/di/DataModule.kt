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

// Shared by quote sync, stats, settings and badges; each owns only its own keys
private val Context.appPrefsDataStore: DataStore<Preferences> by preferencesDataStore(name = "app_prefs")

private val AUTH_DATA_STORE = named("authDataStore")
private val APP_PREFS_DATA_STORE = named("appPrefsDataStore")

// The one Koin module :data exposes: network, database, storage and repository implementations
val dataModule = module {
    includes(networkModule, buildTypeModule)
    single(AUTH_DATA_STORE) { androidContext().authDataStore }
    single(APP_PREFS_DATA_STORE) { androidContext().appPrefsDataStore }
    single {
        Room.databaseBuilder(androidContext(), AppDatabase::class.java, DATABASE_NAME).build()
    }
    single { get<AppDatabase>().quoteDao() }
    single<QuoteSyncStorage> { DataStoreQuoteSyncStorage(dataStore = get(APP_PREFS_DATA_STORE)) }
    single<TokenCipher> { KeystoreTokenCipher() }
    single<TokenStorage> { EncryptedTokenStorage(dataStore = get(AUTH_DATA_STORE), cipher = get()) }
    single<AuthRepository> { AuthRepositoryImpl(client = get(), tokenStorage = get()) }
    single<ProfileRepository> { ProfileRepositoryImpl(client = get()) }
    single<QuoteRepository> { QuoteRepositoryImpl(client = get(), quoteDao = get(), syncStorage = get()) }
    single<StatsRepository> { StatsRepositoryImpl(dataStore = get(APP_PREFS_DATA_STORE)) }
    single<SettingsRepository> { SettingsRepositoryImpl(dataStore = get(APP_PREFS_DATA_STORE)) }
    single<BadgeRepository> { BadgeRepositoryImpl(dataStore = get(APP_PREFS_DATA_STORE)) }
}
