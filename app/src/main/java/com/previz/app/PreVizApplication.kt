package com.previz.app

import android.app.Application
import com.previz.app.helper.CrashLog

class PreVizApplication : Application() {
    override fun onCreate() {
        super.onCreate()
        CrashLog.install(this)
    }
}
