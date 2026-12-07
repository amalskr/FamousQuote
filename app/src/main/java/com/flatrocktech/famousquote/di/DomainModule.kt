package com.flatrocktech.famousquote.di

import com.flatrocktech.famousquote.domain.event.AppEventBus
import com.flatrocktech.famousquote.domain.event.SessionEndListener
import com.flatrocktech.famousquote.domain.quiz.QuizEngine
import org.koin.dsl.module

// App event bus, app wide listeners and quiz rules
val domainModule = module {
    single { AppEventBus() }
    single { SessionEndListener(eventBus = get(), badgeRepo = get()) }
    single { QuizEngine(quoteRepo = get()) }
}
