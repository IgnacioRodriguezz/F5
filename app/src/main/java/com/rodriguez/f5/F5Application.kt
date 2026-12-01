package com.rodriguez.f5

import android.app.Application
import com.rodriguez.f5.di.AppContainer

class F5Application : Application() {
    lateinit var container: AppContainer
        private set

    override fun onCreate() {
        super.onCreate()
        container = AppContainer(this)
    }
}
