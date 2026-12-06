package com.flatrocktech.famousquote.di

import com.flatrocktech.famousquote.data.remote.mock.NoConnectionInterceptor
import com.flatrocktech.famousquote.data.remote.mock.NoConnectionSwitch
import okhttp3.Interceptor
import org.koin.dsl.module

// Debug builds: the no connection switch and its interceptor, which runs before the mock API
val buildTypeModule = module {
    single { NoConnectionSwitch() }
    single(BUILD_TYPE_INTERCEPTORS) { listOf<Interceptor>(NoConnectionInterceptor(get())) }
}
