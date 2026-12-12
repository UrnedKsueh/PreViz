package com.previz.app.datasource

import org.json.JSONObject
import java.io.File
import java.net.HttpURLConnection
import java.net.URL
import com.previz.app.screens.components.write

/** One file in the hidden app folder. updatedAt is the project's own updatedAt, kept in the file's app properties. */
data class DriveFile(val id: String, val name: String, val updatedAt: Long)

/** Plain HTTP calls to the Drive REST API, so no big Google client library is needed. Call these off the main thread. */
object DriveApi {
    private const val FILES = "https://www.googleapis.com/drive/v3/files"
    private const val UPLOAD = "https://www.googleapis.com/upload/drive/v3/files"

    private fun open(url: String, token: String): HttpURLConnection {
        val conn = URL(url).openConnection() as HttpURLConnection
        conn.setRequestProperty("Authorization", "Bearer $token")
        conn.connectTimeout = 20000
        conn.readTimeout = 60000
        return conn
    }

    private fun check(conn: HttpURLConnection) {
        if (conn.responseCode !in 200..299) {
            val detail = runCatching { conn.errorStream?.bufferedReader()?.readText() }.getOrNull()?.take(200) ?: ""
            error("Drive answered ${conn.responseCode} $detail")
        }
    }

    fun listAppData(token: String): List<DriveFile> {
        val fields = java.net.URLEncoder.encode("files(id,name,appProperties)", "UTF-8")
        val conn = open("$FILES?spaces=appDataFolder&pageSize=1000&fields=$fields", token)
        try {
            check(conn)
            val arr = JSONObject(conn.inputStream.bufferedReader().readText()).optJSONArray("files") ?: return emptyList()
            return (0 until arr.length()).map {
                val o = arr.getJSONObject(it)
                val stamp = o.optJSONObject("appProperties")?.optString("updatedAt")?.toLongOrNull() ?: 0L
                DriveFile(o.getString("id"), o.getString("name"), stamp)
            }
        } finally {
            conn.disconnect()
        }
    }

    /** Creates the file when existingId is null, otherwise replaces the content of that file. */
    fun upload(token: String, existingId: String?, name: String, updatedAt: Long, file: File, mime: String = "application/zip") {
        val boundary = "previz" + System.nanoTime()
        val meta = JSONObject().put("appProperties", JSONObject().put("updatedAt", updatedAt.toString()))
        if (existingId == null) meta.put("name", name).put("parents", org.json.JSONArray().put("appDataFolder"))
        val url = if (existingId == null) "$UPLOAD?uploadType=multipart" else "$UPLOAD/$existingId?uploadType=multipart"
        val conn = open(url, token)
        try {
            conn.requestMethod = "POST"
            // HttpURLConnection has no PATCH, so ask Google to treat this POST as one
            if (existingId != null) conn.setRequestProperty("X-HTTP-Method-Override", "PATCH")
            conn.doOutput = true
            conn.setChunkedStreamingMode(0)
            conn.setRequestProperty("Content-Type", "multipart/related; boundary=$boundary")
            conn.outputStream.use { out ->
                out.write("--$boundary\r\nContent-Type: application/json; charset=UTF-8\r\n\r\n$meta\r\n".toByteArray())
                out.write("--$boundary\r\nContent-Type: $mime\r\n\r\n".toByteArray())
                file.inputStream().use { it.copyTo(out) }
                out.write("\r\n--$boundary--".toByteArray())
            }
            check(conn)
        } finally {
            conn.disconnect()
        }
    }

    fun createMarker(token: String, name: String, updatedAt: Long) {
        val meta = JSONObject().put("name", name)
            .put("parents", org.json.JSONArray().put("appDataFolder"))
            .put("appProperties", JSONObject().put("updatedAt", updatedAt.toString()))
        val conn = open(FILES, token)
        try {
            conn.requestMethod = "POST"
            conn.doOutput = true
            conn.setRequestProperty("Content-Type", "application/json; charset=UTF-8")
            conn.outputStream.use { it.write(meta.toString().toByteArray()) }
            check(conn)
        } finally {
            conn.disconnect()
        }
    }

    fun delete(token: String, id: String) {
        val conn = open("$FILES/$id", token)
        try {
            conn.requestMethod = "DELETE"
            if (conn.responseCode != 404) check(conn)
        } finally {
            conn.disconnect()
        }
    }

    fun download(token: String, id: String, dest: File) {
        val conn = open("$FILES/$id?alt=media", token)
        try {
            check(conn)
            dest.outputStream().use { out -> conn.inputStream.use { it.copyTo(out) } }
        } finally {
            conn.disconnect()
        }
    }
}
