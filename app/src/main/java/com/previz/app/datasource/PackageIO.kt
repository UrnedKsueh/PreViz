package com.previz.app.datasource

import android.content.Context
import android.net.Uri
import org.json.JSONObject
import java.io.File
import java.io.FileOutputStream
import java.util.zip.ZipEntry
import java.util.zip.ZipInputStream
import java.util.zip.ZipOutputStream
import com.previz.app.datamodel.Project
import com.previz.app.screens.components.write

private val NON_ALNUM = Regex("[^A-Za-z0-9]+")

object PackageIO {
    fun exportDir(context: Context): File = File(context.cacheDir, "exports").apply { mkdirs() }

    fun safeName(name: String): String = name.replace(NON_ALNUM, "_").trim('_').ifEmpty { "storyboard" }

    fun export(context: Context, store: ProjectStore, project: Project, includeAudio: Boolean): File {
        val out = File(exportDir(context), safeName(project.name) + ".PVF")
        ZipOutputStream(FileOutputStream(out)).use { zip ->
            val p = if (includeAudio) project else project.copy(audio = emptyList(), library = emptyList())
            zip.putNextEntry(ZipEntry("project.json"))
            zip.write(store.projectToJson(p).toString().toByteArray())
            zip.closeEntry()
            val images = HashSet<String>()
            p.globalLayers.forEach { l -> l.file?.let { images.add(it) } }
            p.panels.forEach { panel ->
                panel.thumb?.let { images.add(it) }
                panel.layers.forEach { l -> l.file?.let { images.add(it) } }
            }
            images.forEach { name ->
                val f = store.imageFile(name)
                if (f.exists()) {
                    zip.putNextEntry(ZipEntry("images/$name"))
                    f.inputStream().use { it.copyTo(zip) }
                    zip.closeEntry()
                }
            }
            (p.audio.map { it.file } + p.library.map { it.file }).toSet().forEach { name ->
                val f = store.audioFile(name)
                if (f.exists()) {
                    zip.putNextEntry(ZipEntry("audio/$name"))
                    f.inputStream().use { it.copyTo(zip) }
                    zip.closeEntry()
                }
            }
        }
        return out
    }

    fun import(context: Context, store: ProjectStore, uri: Uri): Project {
        var json: String? = null
        (context.contentResolver.openInputStream(uri) ?: throw java.io.FileNotFoundException("Can't open the file")).use { input ->
            ZipInputStream(input).use { zip ->
                var e = zip.nextEntry
                while (e != null) {
                    val name = e.name
                    if (name == "project.json") {
                        json = zip.readBytes().toString(Charsets.UTF_8)
                    } else if (name.startsWith("images/")) {
                        FileOutputStream(store.imageFile(File(name).name)).use { zip.copyTo(it) }
                    } else if (name.startsWith("audio/")) {
                        FileOutputStream(store.audioFile(File(name).name)).use { zip.copyTo(it) }
                    }
                    e = zip.nextEntry
                }
            }
        }
        return store.projectFromJson(JSONObject(json ?: throw IllegalArgumentException("This is not a PreViz project file")))
    }
}
