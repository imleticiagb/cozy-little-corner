package com.diariojaque

import android.app.Application
import com.diariojaque.di.AppContainer

class DiarioJaqueApp : Application() {

    lateinit var container: AppContainer
        private set

    override fun onCreate() {
        super.onCreate()
        container = AppContainer(this)
    }
}
