package com.flatrocktech.famousquote.di

import android.content.Context
import androidx.lifecycle.SavedStateHandle
import com.flatrocktech.famousquote.data.remote.mock.MockRoute
import io.ktor.client.engine.HttpClientEngine
import org.junit.Test
import org.koin.core.annotation.KoinExperimentalAPI
import org.koin.dsl.module
import org.koin.test.verify.verify

class KoinModulesTest {

    // Checks every definition can find its dependencies
    @OptIn(KoinExperimentalAPI::class)
    @Test
    fun `all app modules resolve`() {
        // Built inside their definitions, not resolved from Koin: HttpClient engine, mock routes
        module { includes(appModules) }.verify(
            extraTypes = listOf(
                Context::class, SavedStateHandle::class,
                HttpClientEngine::class, MockRoute::class,
            ),
        )
    }
}
