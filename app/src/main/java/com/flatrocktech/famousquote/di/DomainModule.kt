package com.flatrocktech.famousquote.di

import com.flatrocktech.famousquote.domain.event.AppEventBus
import com.flatrocktech.famousquote.domain.quiz.QuizEngine
import org.koin.dsl.module

// App event bus and quiz rules
val domainModule = module {
    single { AppEventBus() }
    single { QuizEngine(quoteRepo = get()) }
}
