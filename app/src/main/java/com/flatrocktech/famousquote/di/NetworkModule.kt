package com.flatrocktech.famousquote.di

import com.flatrocktech.famousquote.data.remote.createHttpClient
import com.flatrocktech.famousquote.data.remote.mock.MockInterceptor
import com.flatrocktech.famousquote.data.remote.networkJson
import org.koin.dsl.module

// HttpClient, JSON and mock API
val networkModule = module {
    single { networkJson }
    single { MockInterceptor(routes = emptyList()) }
    single { createHttpClient(json = get(), interceptors = listOf(get<MockInterceptor>())) }
}
