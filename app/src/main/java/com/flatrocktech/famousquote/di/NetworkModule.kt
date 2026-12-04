package com.flatrocktech.famousquote.di

import com.flatrocktech.famousquote.BuildConfig
import com.flatrocktech.famousquote.data.remote.createHttpClient
import com.flatrocktech.famousquote.data.remote.mock.MockInterceptor
import com.flatrocktech.famousquote.data.remote.mock.NoConnectionInterceptor
import com.flatrocktech.famousquote.data.remote.mock.NoConnectionSwitch
import com.flatrocktech.famousquote.data.remote.mock.auth.MockAuthApi
import com.flatrocktech.famousquote.data.remote.mock.auth.MockTokenStore
import com.flatrocktech.famousquote.data.remote.networkJson
import org.koin.dsl.module

// HttpClient, JSON and mock API
val networkModule = module {
    single { networkJson }
    single { NoConnectionSwitch() }
    single { NoConnectionInterceptor(get()) }
    single { MockTokenStore() }
    single { MockAuthApi(tokenStore = get(), json = get()) }
    single { MockInterceptor(routes = get<MockAuthApi>().routes) }
    single {
        // No connection check runs first, debug builds only
        val interceptors = buildList {
            if (BuildConfig.DEBUG) add(get<NoConnectionInterceptor>())
            add(get<MockInterceptor>())
        }
        createHttpClient(json = get(), interceptors = interceptors, tokenStorage = get(), eventBus = get())
    }
}
