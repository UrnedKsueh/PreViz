package com.previz.app.helper

import android.app.Application
import android.content.Context
import android.os.Build
import android.util.Log
import java.io.File
import com.previz.app.screens.components.read

object CrashLog {
    private fun file(context: Context) = File(context.filesDir, "last_crash.txt")

    fun install(app: Application) {
        val previous = Thread.getDefaultUncaughtExceptionHandler()
        Thread.setDefaultUncaughtExceptionHandler { thread, error ->
            runCatching {
                val text = "PreViz 1.5 on " + Build.MODEL + ", Android " + Build.VERSION.RELEASE + " (API " + Build.VERSION.SDK_INT + ")\n" +
                    "Thread " + thread.name + "\n\n" + Log.getStackTraceString(error)
                file(app).writeText(text)
                app.getExternalFilesDir(null)?.let { File(it, "last_crash.txt").writeText(text) }
            }
            previous?.uncaughtException(thread, error)
        }
    }

    fun read(context: Context): String? =
        runCatching { file(context).takeIf { it.exists() }?.readText() }.getOrNull()?.takeIf { it.isNotBlank() }

    fun clear(context: Context) {
        file(context).delete()
        runCatching { context.getExternalFilesDir(null)?.let { File(it, "last_crash.txt").delete() } }
    }
}
