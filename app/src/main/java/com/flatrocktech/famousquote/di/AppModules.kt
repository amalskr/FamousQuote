package com.flatrocktech.famousquote.di

import org.koin.core.module.Module

val appModules: List<Module> = listOf(
    networkModule,
    dataModule,
    domainModule,
    presentationModule,
)
