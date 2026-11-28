package com.previz.app

import android.app.Application

class PreVizApplication : Application() {
    override fun onCreate() {
        super.onCreate()
        CrashLog.install(this)
    }
}
