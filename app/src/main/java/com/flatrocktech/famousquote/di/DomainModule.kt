package com.flatrocktech.famousquote.di

import com.flatrocktech.famousquote.domain.usecase.LoginUseCase
import com.flatrocktech.famousquote.domain.usecase.LogoutUseCase
import org.koin.core.module.dsl.factoryOf
import org.koin.dsl.module

// Use cases
val domainModule = module {
    factoryOf(::LoginUseCase)
    factoryOf(::LogoutUseCase)
}
