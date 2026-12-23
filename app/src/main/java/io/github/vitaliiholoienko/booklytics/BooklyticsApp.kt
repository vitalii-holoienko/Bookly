package io.github.vitaliiholoienko.booklytics

import android.app.Application
import io.github.vitaliiholoienko.booklytics.di.appModule
import org.koin.android.ext.koin.androidContext
import org.koin.android.ext.koin.androidLogger
import org.koin.core.context.startKoin

/**
 * Entry point of the process. Android creates it before any Activity,
 * so this is where the dependency graph (Koin) is started, exactly once.
 */
class BooklyticsApp : Application() {
    override fun onCreate() {
        super.onCreate()
        startKoin {
            androidLogger()
            androidContext(this@BooklyticsApp)
            modules(appModule)
        }
    }
}
