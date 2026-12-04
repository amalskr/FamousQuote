package com.flatrocktech.famousquote.di

import com.flatrocktech.famousquote.domain.event.AppEventBus
import com.flatrocktech.famousquote.domain.usecase.IsLoggedInUseCase
import com.flatrocktech.famousquote.domain.usecase.LoginUseCase
import com.flatrocktech.famousquote.domain.usecase.LogoutUseCase
import org.koin.core.module.dsl.factoryOf
import org.koin.dsl.module

// Use cases and app event bus
val domainModule = module {
    single { AppEventBus() }
    factoryOf(::LoginUseCase)
    factoryOf(::IsLoggedInUseCase)
    factoryOf(::LogoutUseCase)
}
