// MainApplication.kt
package com.padi.web2apk

import android.app.Application
import com.padi.web2apk.ui.di.addAppModule
import com.padi.web2apk.ui.di.mainModule
import org.koin.android.ext.koin.androidContext
import org.koin.core.context.startKoin

class MainApplication : Application() {
    override fun onCreate() {
        super.onCreate()
        startKoin {
            androidContext(this@MainApplication)
            modules(
                addAppModule, mainModule
            )
        }
    }
}