package com.flatrocktech.famousquote.data.remote.mock

import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import okhttp3.Interceptor
import okhttp3.Response
import java.io.IOException

// Debug switch to simulate no connection, toggled from Settings
class NoConnectionSwitch {
    private val _enabled = MutableStateFlow(false)
    val enabled: StateFlow<Boolean> = _enabled.asStateFlow()

    fun set(enabled: Boolean) {
        _enabled.value = enabled
    }
}

// Throws IOException for every call while the switch is on, like a device without network
class NoConnectionInterceptor(private val switch: NoConnectionSwitch) : Interceptor {

    override fun intercept(chain: Interceptor.Chain): Response {
        if (switch.enabled.value) throw IOException("No connection (debug switch)")
        return chain.proceed(chain.request())
    }
}
