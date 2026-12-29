package com.ensar.qmimisot

import android.app.Application
import com.ensar.qmimisot.di.AppContainer

class QmimiSotApplication: Application() {
    lateinit var container: AppContainer
        private set

    override fun onCreate() {
        super.onCreate()
        container = AppContainer(this)
    }
}