package com.flatrocktech.famousquote.di

import org.koin.core.module.Module

// :data brings its own module (network, storage, debug tools); :app adds domain and presentation
val appModules: List<Module> = listOf(
    dataModule,
    domainModule,
    presentationModule,
)
