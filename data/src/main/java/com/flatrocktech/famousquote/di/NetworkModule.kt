package com.flatrocktech.famousquote.di

import com.flatrocktech.famousquote.data.remote.createHttpClient
import com.flatrocktech.famousquote.data.remote.mock.MockInterceptor
import com.flatrocktech.famousquote.data.remote.mock.auth.MockAuthApi
import com.flatrocktech.famousquote.data.remote.mock.auth.MockTokenStore
import com.flatrocktech.famousquote.data.remote.mock.quotes.MockQuotesApi
import com.flatrocktech.famousquote.data.remote.mock.quotes.QUOTES_ASSET
import com.flatrocktech.famousquote.data.remote.networkJson
import okhttp3.Interceptor
import org.koin.android.ext.koin.androidContext
import org.koin.core.qualifier.named
import org.koin.dsl.module

// Interceptors from the debug or release source set (see buildTypeModule)
internal val BUILD_TYPE_INTERCEPTORS = named("buildTypeInterceptors")

// HttpClient, JSON and mock API
internal val networkModule = module {
    single { networkJson }
    single { MockTokenStore() }
    single { MockAuthApi(tokenStore = get(), json = get()) }
    single { MockInterceptor(routes = get<MockAuthApi>().routes + get<MockQuotesApi>().routes) }
    single {
        // Debug tools (no connection switch) run before the mock API; none in release
        val interceptors = get<List<Interceptor>>(BUILD_TYPE_INTERCEPTORS) + get<MockInterceptor>()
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
