package com.flatrocktech.famousquote.di

import com.flatrocktech.famousquote.data.remote.mock.ExpireSessionInterceptor
import com.flatrocktech.famousquote.data.remote.mock.ExpireSessionSwitch
import com.flatrocktech.famousquote.data.remote.mock.NoConnectionInterceptor
import com.flatrocktech.famousquote.data.remote.mock.NoConnectionSwitch
import okhttp3.Interceptor
import org.koin.dsl.module

// Debug builds: the debug switches and their interceptors, which run before the mock API.
// No connection goes first, so while it is on an armed expiry waits for the next real call
internal val buildTypeModule = module {
    single { NoConnectionSwitch() }
    single { ExpireSessionSwitch() }
    single(BUILD_TYPE_INTERCEPTORS) {
        listOf<Interceptor>(NoConnectionInterceptor(get()), ExpireSessionInterceptor(get()))
    }
}
