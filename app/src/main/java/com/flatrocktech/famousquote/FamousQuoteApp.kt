package com.flatrocktech.famousquote

import android.app.Application
import com.flatrocktech.famousquote.di.appModules
import org.koin.android.ext.koin.androidContext
import org.koin.android.ext.koin.androidLogger
import org.koin.core.context.startKoin
import org.koin.core.logger.Level

class FamousQuoteApp : Application() {

    // Starts Koin with all app modules
    override fun onCreate() {
        super.onCreate()
        startKoin {
            androidLogger(if (BuildConfig.DEBUG) Level.INFO else Level.NONE)
            androidContext(this@FamousQuoteApp)
            modules(appModules)
        }
    }
}
