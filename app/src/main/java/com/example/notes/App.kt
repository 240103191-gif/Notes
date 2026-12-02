package com.example.notes

import android.app.Application
import com.example.notes.di.appModule
import com.example.notes.domain.repository.RecycleBinCleanupRepository
import org.koin.android.ext.android.get
import org.koin.android.ext.koin.androidContext
import org.koin.core.context.startKoin

class App : Application() {

    override fun onCreate() {
        super.onCreate()

        startKoin {
            androidContext(this@App)
            modules(appModule)
        }

        get<RecycleBinCleanupRepository>().schedulePeriodicCleanup()
    }
}
