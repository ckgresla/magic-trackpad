package io.github.ckgresla.magictrackpad

import android.app.Application
import io.github.ckgresla.magictrackpad.common.injections.appModules
import org.koin.android.ext.koin.androidContext
import org.koin.core.context.startKoin

class MagicTrackpadApplication: Application() {
    override fun onCreate() {
        super.onCreate()
        startKoin {
            androidContext(this@MagicTrackpadApplication)
            modules(appModules)
        }
    }
}