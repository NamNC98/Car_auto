package com.drivenova.auto

import android.app.Application

class DriveNovaApp : Application() {
    override fun onCreate() {
        super.onCreate()
        instance = this
    }

    companion object {
        lateinit var instance: DriveNovaApp
            private set
    }
}
