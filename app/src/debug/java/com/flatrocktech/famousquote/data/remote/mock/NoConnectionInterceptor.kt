package com.flatrocktech.famousquote.data.remote.mock

import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import okhttp3.Interceptor
import okhttp3.Response
import java.net.UnknownHostException

// Debug builds only: simulates no connection, toggled from Login and Settings; in memory, off after a restart
class NoConnectionSwitch {
    private val _enabled = MutableStateFlow(false)
    val enabled: StateFlow<Boolean> = _enabled.asStateFlow()

    fun set(enabled: Boolean) {
        _enabled.value = enabled
    }
}

// Fails every call while the switch is on, like a device without network (maps to DomainError.NoConnection)
class NoConnectionInterceptor(private val switch: NoConnectionSwitch) : Interceptor {

    override fun intercept(chain: Interceptor.Chain): Response {
        if (switch.enabled.value) throw UnknownHostException("No connection (debug switch)")
        return chain.proceed(chain.request())
    }
}
