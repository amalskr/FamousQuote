package com.flatrocktech.famousquote.di

import com.flatrocktech.famousquote.domain.event.AppEventBus
import org.koin.dsl.module

// App event bus
val domainModule = module {
    single { AppEventBus() }
}
