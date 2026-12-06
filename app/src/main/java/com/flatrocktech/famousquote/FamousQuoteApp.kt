package com.flatrocktech.famousquote

import android.app.Application
import com.flatrocktech.famousquote.di.appModules
import com.flatrocktech.famousquote.domain.event.SessionEndListener
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import org.koin.android.ext.koin.androidContext
import org.koin.android.ext.koin.androidLogger
import org.koin.android.ext.android.get
import org.koin.core.context.startKoin
import org.koin.core.logger.Level

class FamousQuoteApp : Application() {

    // Lives as long as the process, for listeners that must outlive every screen
    private val appScope = CoroutineScope(SupervisorJob() + Dispatchers.Default)

    // Starts Koin with all app modules, then the app wide listeners
    override fun onCreate() {
        super.onCreate()
        startKoin {
            androidLogger(if (BuildConfig.DEBUG) Level.INFO else Level.NONE)
            androidContext(this@FamousQuoteApp)
            modules(appModules)
        }
        get<SessionEndListener>().start(appScope)
    }
}
