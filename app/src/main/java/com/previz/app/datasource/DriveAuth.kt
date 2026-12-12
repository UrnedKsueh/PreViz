package com.previz.app.datasource

import android.content.Context
import android.content.Intent
import android.content.IntentSender
import com.google.android.gms.auth.api.identity.AuthorizationRequest
import com.google.android.gms.auth.api.identity.Identity
import com.google.android.gms.common.api.Scope

/** Asks Google for permission to use this app's hidden folder in the user's Drive. */
object DriveAuth {
    const val SCOPE = "https://www.googleapis.com/auth/drive.appdata"

    sealed class Result {
        data class Token(val value: String) : Result()
        data class NeedsConsent(val sender: IntentSender) : Result()
        data class Failed(val message: String) : Result()
    }

    /** Tokens are short lived, so ask every time. Google skips the screen once the user has agreed. */
    fun authorize(context: Context, onResult: (Result) -> Unit) {
        val request = AuthorizationRequest.builder().setRequestedScopes(listOf(Scope(SCOPE))).build()
        Identity.getAuthorizationClient(context).authorize(request)
            .addOnSuccessListener { r ->
                if (r.hasResolution()) {
                    val sender = r.pendingIntent?.intentSender
                    onResult(if (sender != null) Result.NeedsConsent(sender) else Result.Failed("Google could not show the sign in screen"))
                } else {
                    val token = r.accessToken
                    onResult(if (token != null) Result.Token(token) else Result.Failed("Google did not give access"))
                }
            }
            .addOnFailureListener { onResult(Result.Failed(it.message ?: "Sign in failed")) }
    }

    /** Reads the token after the user finished the Google consent screen, or explains what went wrong. */
    fun resultFrom(context: Context, resultCode: Int, data: Intent?): Result {
        return try {
            val token = Identity.getAuthorizationClient(context).getAuthorizationResultFromIntent(data).accessToken
            if (token != null) Result.Token(token) else Result.Failed("Google gave no token (code $resultCode)")
        } catch (e: Exception) {
            Result.Failed("Google said no (code $resultCode). ${e.message ?: e.javaClass.simpleName}")
        }
    }

    /** Forgets the Google account. Storyboards stay on this device. */
    fun signOut(context: Context, onDone: () -> Unit) {
        val app = context.applicationContext
        val main = android.os.Handler(android.os.Looper.getMainLooper())
        fun finish() {
            setConnected(app, false)
            setLastSync(app, 0L)
            prefs(app).edit().remove("synced_stamps").remove("pending_deletes").apply()
            onDone()
        }
        authorize(app) { r ->
            if (r is Result.Token) Thread {
                runCatching { com.google.android.gms.auth.GoogleAuthUtil.clearToken(app, r.value) }
                runCatching {
                    val c = java.net.URL("https://oauth2.googleapis.com/revoke?token=" + r.value).openConnection() as java.net.HttpURLConnection
                    c.requestMethod = "POST"
                    c.doOutput = true
                    c.setRequestProperty("Content-Type", "application/x-www-form-urlencoded")
                    c.outputStream.close()
                    c.responseCode
                    c.disconnect()
                }
                main.post { finish() }
            }.start() else finish()
        }
    }

    private fun prefs(context: Context) = context.getSharedPreferences("sync", Context.MODE_PRIVATE)
    /** Bumped on every change below. Reading a value reads this too, so screens showing the connection or last sync update by themselves. */
    private val changes = androidx.compose.runtime.mutableIntStateOf(0)
    private fun touch() { changes.intValue++ }
    private fun seen(): Int = changes.intValue
    fun wasConnected(context: Context): Boolean { seen(); return prefs(context).getBoolean("drive_connected", false) }
    fun setConnected(context: Context, on: Boolean) { prefs(context).edit().putBoolean("drive_connected", on).apply(); touch() }
    fun includeAudio(context: Context): Boolean = prefs(context).getBoolean("include_audio", true)
    fun setIncludeAudio(context: Context, on: Boolean) = prefs(context).edit().putBoolean("include_audio", on).apply()
    fun autoSync(context: Context): Boolean = prefs(context).getBoolean("auto_sync", true)
    fun setAutoSync(context: Context, on: Boolean) = prefs(context).edit().putBoolean("auto_sync", on).apply()
    fun lastSync(context: Context): Long { seen(); return prefs(context).getLong("last_sync", 0L) }
    fun setLastSync(context: Context, time: Long) { prefs(context).edit().putLong("last_sync", time).apply(); touch() }

    fun pendingDeletes(context: Context): Map<String, Long> =
        (prefs(context).getStringSet("pending_deletes", emptySet()) ?: emptySet()).mapNotNull {
            val parts = it.split("|")
            val time = parts.getOrNull(1)?.toLongOrNull()
            if (parts.size == 2 && time != null) parts[0] to time else null
        }.toMap()

    private fun savePending(context: Context, map: Map<String, Long>) =
        prefs(context).edit().putStringSet("pending_deletes", map.map { it.key + "|" + it.value }.toSet()).apply()

    fun markDeleted(context: Context, id: String) {
        if (wasConnected(context)) savePending(context, pendingDeletes(context) + (id to System.currentTimeMillis()))
    }

    fun clearDeleted(context: Context, ids: Collection<String>) = savePending(context, pendingDeletes(context) - ids.toSet())

    fun syncedStamps(context: Context): Map<String, Long> =
        (prefs(context).getStringSet("synced_stamps", emptySet()) ?: emptySet()).mapNotNull {
            val parts = it.split("|")
            val time = parts.getOrNull(1)?.toLongOrNull()
            if (parts.size == 2 && time != null) parts[0] to time else null
        }.toMap()

    fun saveSyncedStamps(context: Context, map: Map<String, Long>) =
        prefs(context).edit().putStringSet("synced_stamps", map.map { it.key + "|" + it.value }.toSet()).apply()
}
