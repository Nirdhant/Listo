package com.example.listo

import android.app.Application
import com.example.listo.di.appModule
import com.example.listo.di.databaseModule
import com.example.listo.di.networkModule
import org.koin.android.ext.koin.androidContext
import org.koin.core.context.startKoin

class Listo: Application() {
    override fun onCreate() {
        super.onCreate()

        startKoin {
            androidContext(this@Listo)
            modules(databaseModule, networkModule, appModule)
        }
    }
}
