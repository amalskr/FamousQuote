package com.flatrocktech.famousquote.di

import com.flatrocktech.famousquote.presentation.home.HomeViewModel
import com.flatrocktech.famousquote.presentation.login.LoginViewModel
import com.flatrocktech.famousquote.presentation.profile.ProfileViewModel
import com.flatrocktech.famousquote.presentation.quiz.QuizViewModel
import com.flatrocktech.famousquote.presentation.settings.SettingsViewModel
import com.flatrocktech.famousquote.presentation.splash.SplashViewModel
import org.koin.core.module.dsl.viewModelOf
import org.koin.dsl.module

// ViewModels
val presentationModule = module {
    viewModelOf(::SplashViewModel)
    viewModelOf(::HomeViewModel)
    viewModelOf(::LoginViewModel)
    viewModelOf(::ProfileViewModel)
    viewModelOf(::QuizViewModel)
    viewModelOf(::SettingsViewModel)
}
