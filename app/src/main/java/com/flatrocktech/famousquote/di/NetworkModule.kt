package com.flatrocktech.famousquote.di

import com.flatrocktech.famousquote.BuildConfig
import com.flatrocktech.famousquote.data.remote.createHttpClient
import com.flatrocktech.famousquote.data.remote.mock.MockInterceptor
import com.flatrocktech.famousquote.data.remote.mock.NoConnectionInterceptor
import com.flatrocktech.famousquote.data.remote.mock.NoConnectionSwitch
import com.flatrocktech.famousquote.data.remote.mock.auth.MockAuthApi
import com.flatrocktech.famousquote.data.remote.mock.auth.MockTokenStore
import com.flatrocktech.famousquote.data.remote.mock.quotes.MockQuotesApi
import com.flatrocktech.famousquote.data.remote.mock.quotes.QUOTES_ASSET
import com.flatrocktech.famousquote.data.remote.networkJson
import org.koin.android.ext.koin.androidContext
import org.koin.dsl.module

// HttpClient, JSON and mock API
val networkModule = module {
    single { networkJson }
    single { NoConnectionSwitch() }
    single { NoConnectionInterceptor(get()) }
    single { MockTokenStore() }
    single { MockAuthApi(tokenStore = get(), json = get()) }
    single { MockInterceptor(routes = get<MockAuthApi>().routes + get<MockQuotesApi>().routes) }
    single {
        // No connection check runs first, debug builds only
        val interceptors = buildList {
            if (BuildConfig.DEBUG) add(get<NoConnectionInterceptor>())
            add(get<MockInterceptor>())
        }
        createHttpClient(
            json = get(),
            interceptors = interceptors,
            tokenStorage = get(),
            eventBus = get()
        )
    }
    single {
        val assets = androidContext().assets
        MockQuotesApi(tokenStore = get(), json = get()) {
            assets.open(QUOTES_ASSET).bufferedReader().use { it.readText() }
        }
    }
}
