package com.flatrocktech.famousquote.di

import okhttp3.Interceptor
import org.koin.dsl.module

// Release builds: no debug tools, so no extra interceptors
internal val buildTypeModule = module {
    single(BUILD_TYPE_INTERCEPTORS) { emptyList<Interceptor>() }
}
