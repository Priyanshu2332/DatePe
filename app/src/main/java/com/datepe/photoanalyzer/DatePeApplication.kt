package com.datepe.photoanalyzer

import android.app.Application
import android.content.pm.ApplicationInfo
import android.util.Log
import com.datepe.photoanalyzer.di.appModule
import com.google.firebase.Firebase
import com.google.firebase.appcheck.appCheck
import com.google.firebase.appcheck.debug.DebugAppCheckProviderFactory
import com.google.firebase.initialize
import org.koin.android.ext.koin.androidContext
import org.koin.core.context.startKoin

class DatePeApplication : Application() {

    override fun onCreate() {
        super.onCreate()

        Firebase.initialize(context = this)

        val isDebuggable = (applicationInfo.flags and ApplicationInfo.FLAG_DEBUGGABLE) != 0
        if (isDebuggable) {
            Log.d("DatePeAppCheck", "Installing DebugAppCheckProviderFactory for debug build...")
            Firebase.appCheck.installAppCheckProviderFactory(
                DebugAppCheckProviderFactory.getInstance()
            )
            Log.d("DatePeAppCheck", "DebugAppCheckProviderFactory installed successfully.")
        } else {
            Log.d("DatePeAppCheck", "Not a debug build. Skipping DebugAppCheckProviderFactory.")
        }

        startKoin {
            androidContext(this@DatePeApplication)
            modules(appModule)
        }
    }
}
