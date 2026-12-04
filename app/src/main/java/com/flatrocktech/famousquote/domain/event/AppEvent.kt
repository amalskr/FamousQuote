package com.flatrocktech.famousquote.domain.event

// App wide events that independent parts react to, instead of calling each other
sealed interface AppEvent {
    data object Logout : AppEvent
    data object SessionExpired : AppEvent
    data object QuizRestarted : AppEvent
    data object QuizCompleted : AppEvent
}
