package com.flatrocktech.famousquote.di

import org.koin.core.module.Module

val appModules: List<Module> = listOf(
    buildTypeModule,
    networkModule,
    dataModule,
    domainModule,
    presentationModule,
)
