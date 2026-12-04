package com.flatrocktech.famousquote.di

import com.flatrocktech.famousquote.BuildConfig
import com.flatrocktech.famousquote.data.remote.createHttpClient
import com.flatrocktech.famousquote.data.remote.networkJson
import org.koin.dsl.module

// HttpClient and JSON
val networkModule = module {
    single { networkJson }
    single { createHttpClient(json = get()) }
}
