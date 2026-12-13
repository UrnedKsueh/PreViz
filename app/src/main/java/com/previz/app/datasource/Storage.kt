package com.previz.app.datasource

import android.content.Context
import android.graphics.Bitmap
import org.json.JSONArray
import org.json.JSONObject
import java.io.File
import java.io.FileOutputStream
import com.previz.app.datamodel.AudioAsset
import com.previz.app.datamodel.AudioClip
import com.previz.app.datamodel.CamBox
import com.previz.app.datamodel.CamKey
import com.previz.app.datamodel.Layer
import com.previz.app.datamodel.LayerBlend
import com.previz.app.datamodel.Marker
import com.previz.app.datamodel.Panel
import com.previz.app.datamodel.Project
import com.previz.app.datamodel.newId
import com.previz.app.datamodel.seconds

class ProjectStore(context: Context) {
    private val file = File(context.filesDir, "projects.json")
    val imageDir = File(context.filesDir, "images").apply { mkdirs() }
    val audioDir = File(context.filesDir, "audio").apply { mkdirs() }

    fun load(): List<Project> {
        if (!file.exists()) return emptyList()
        return try {
            val arr = JSONArray(file.readText())
            (0 until arr.length()).map { projectFromJson(arr.getJSONObject(it)) }
        } catch (e: Exception) {
            emptyList()
        }
    }

    fun save(projects: List<Project>) {
        val arr = JSONArray()
        projects.forEach { arr.put(projectToJson(it)) }
        file.writeText(arr.toString())
    }

    fun imageFile(name: String): File = File(imageDir, name)
    fun audioFile(name: String): File = File(audioDir, name)
    fun newAudioFile(): File = File(audioDir, newId() + ".m4a")

    fun saveBitmap(bitmap: Bitmap): String {
        val name = newId() + ".png"
        FileOutputStream(imageFile(name)).use { bitmap.compress(Bitmap.CompressFormat.PNG, 100, it) }
        return name
    }

    fun copyImage(name: String): String {
        val copy = newId() + ".png"
        val source = imageFile(name)
        if (source.exists()) source.copyTo(imageFile(copy), overwrite = true)
        return copy
    }

    fun cleanup(projects: List<Project>) {
        val images = HashSet<String>()
        val audio = HashSet<String>()
        projects.forEach { p ->
            p.globalLayers.forEach { l -> l.file?.let { images.add(it) } }
            p.audio.forEach { audio.add(it.file) }
            p.library.forEach { audio.add(it.file) }
            p.panels.forEach { panel ->
                panel.thumb?.let { images.add(it) }
                panel.layers.forEach { l -> l.file?.let { images.add(it) } }
            }
        }
        imageDir.listFiles()?.forEach { if (it.name !in images) it.delete() }
        audioDir.listFiles()?.forEach { if (it.name !in audio) it.delete() }
    }

    private fun str(o: JSONObject, key: String): String? = if (o.has(key) && !o.isNull(key)) o.getString(key) else null

    private fun layerTo(l: Layer) = JSONObject()
        .put("id", l.id).put("name", l.name).put("file", l.file ?: JSONObject.NULL)
        .put("visible", l.visible).put("opacity", l.opacity.toDouble()).put("blend", l.blend.name)
        .put("alphaLock", l.alphaLock).put("draft", l.draft).put("scene", l.scene).put("clip", l.clip)

    private fun layerFrom(o: JSONObject) = Layer(
        id = o.getString("id"), name = o.optString("name", "Layer"), file = str(o, "file"),
        visible = o.optBoolean("visible", true), opacity = o.optDouble("opacity", 1.0).toFloat(),
        blend = if (o.has("blend")) LayerBlend.from(o.optString("blend")) else if (o.optBoolean("multiply", false)) LayerBlend.Multiply else LayerBlend.Normal,
        alphaLock = o.optBoolean("alphaLock", false),
        clip = o.optBoolean("clip", false),
        draft = o.optBoolean("draft", false), scene = o.optString("scene", "")
    )

    private fun boxTo(b: CamBox) = JSONObject().put("cx", b.cx.toDouble()).put("cy", b.cy.toDouble()).put("s", b.scale.toDouble())

    private fun boxFrom(o: JSONObject?) =
        if (o == null) CamBox() else CamBox(o.optDouble("cx", 0.5).toFloat(), o.optDouble("cy", 0.5).toFloat(), o.optDouble("s", 1.0).toFloat())

    private fun panelTo(p: Panel): JSONObject {
        val layers = JSONArray()
        p.layers.forEach { layers.put(layerTo(it)) }
        val keys = JSONArray()
        p.camKeys.forEach { keys.put(JSONObject().put("t", it.t.toDouble()).put("box", boxTo(it.box))) }
        return JSONObject()
            .put("id", p.id).put("thumb", p.thumb ?: JSONObject.NULL).put("layers", layers)
            .put("act", p.act).put("scene", p.scene).put("shot", p.shot).put("colorIndex", p.colorIndex)
            .put("shotType", p.shotType).put("angle", p.angle).put("frames", p.frames).put("notes", p.notes)
            .put("character", p.character).put("dialogue", p.dialogue).put("showCaption", p.showCaption)
            .put("transition", p.transition).put("camMove", p.camMove)
            .put("camStart", boxTo(p.camStart)).put("camEnd", boxTo(p.camEnd)).put("camKeys", keys)
    }

    private fun panelFrom(o: JSONObject, fps: Int): Panel {
        val layers: List<Layer>
        var thumb = str(o, "thumb")
        if (o.has("layers")) {
            val arr = o.getJSONArray("layers")
            layers = (0 until arr.length()).map { layerFrom(arr.getJSONObject(it)) }
        } else {
            val old = str(o, "image")
            layers = listOf(Layer(file = old))
            if (thumb == null) thumb = old
        }
        val keysArr = o.optJSONArray("camKeys")
        val keys = if (keysArr == null) emptyList() else (0 until keysArr.length()).map {
            val k = keysArr.getJSONObject(it)
            CamKey(k.getDouble("t").toFloat(), boxFrom(k.optJSONObject("box")))
        }
        val frames = if (o.has("frames")) o.getInt("frames") else (o.optDouble("duration", 3.0) * fps).toInt()
        return Panel(
            id = o.getString("id"), thumb = thumb, layers = layers.ifEmpty { listOf(Layer()) },
            act = o.optString("act", "Act 1"), scene = o.optString("scene", "Scene 1"), shot = o.optString("shot", "Shot 01"),
            colorIndex = o.optInt("colorIndex", 0), shotType = o.optString("shotType", "Wide"),
            angle = o.optString("angle", "Eye level"), frames = frames.coerceAtLeast(1), notes = o.optString("notes", ""),
            character = o.optString("character", ""), dialogue = o.optString("dialogue", ""),
            showCaption = o.optBoolean("showCaption", true), transition = o.optString("transition", "Cut"),
            camMove = o.optString("camMove", "None"), camStart = boxFrom(o.optJSONObject("camStart")),
            camEnd = boxFrom(o.optJSONObject("camEnd")), camKeys = keys
        )
    }

    fun projectToJson(p: Project): JSONObject {
        val panels = JSONArray()
        p.panels.forEach { panels.put(panelTo(it)) }
        val globals = JSONArray()
        p.globalLayers.forEach { globals.put(layerTo(it)) }
        val audio = JSONArray()
        p.audio.forEach {
            audio.put(
                JSONObject().put("id", it.id).put("file", it.file).put("track", it.track).put("start", it.startFrame)
                    .put("frames", it.frames).put("label", it.label).put("kind", it.kind).put("amps", it.amps.joinToString(","))
                    .put("trim", it.trim).put("src", it.srcFrames)
            )
        }
        val library = JSONArray()
        p.library.forEach {
            library.put(JSONObject().put("id", it.id).put("file", it.file).put("label", it.label).put("seconds", it.seconds.toDouble()).put("amps", it.amps.joinToString(",")))
        }
        val markers = JSONArray()
        p.markers.forEach { markers.put(JSONObject().put("id", it.id).put("frame", it.frame).put("kind", it.kind).put("label", it.label)) }
        return JSONObject()
            .put("id", p.id).put("name", p.name).put("updatedAt", p.updatedAt).put("fps", p.fps)
            .put("aspect", p.aspect.toDouble()).put("panels", panels).put("globals", globals)
            .put("audio", audio).put("library", library).put("markers", markers).put("audioTracks", p.audioTracks)
    }

    fun projectFromJson(o: JSONObject): Project {
        val fps = o.optInt("fps", 24)
        val pa = o.getJSONArray("panels")
        val ga = o.optJSONArray("globals")
        val aa = o.optJSONArray("audio")
        val ma = o.optJSONArray("markers")
        val la = o.optJSONArray("library")
        return Project(
            id = o.getString("id"), name = o.getString("name"), updatedAt = o.optLong("updatedAt", System.currentTimeMillis()),
            fps = fps, aspect = o.optDouble("aspect", 16.0 / 9.0).toFloat(),
            panels = (0 until pa.length()).map { panelFrom(pa.getJSONObject(it), fps) },
            globalLayers = if (ga == null) emptyList() else (0 until ga.length()).map { layerFrom(ga.getJSONObject(it)) },
            audio = if (aa == null) emptyList() else (0 until aa.length()).map {
                val a = aa.getJSONObject(it)
                val raw = a.optString("amps", "")
                AudioClip(
                    a.getString("id"), a.getString("file"), a.getInt("track"), a.getInt("start"), a.getInt("frames"),
                    a.optString("label", "Audio"), a.optString("kind", "Dialogue"),
                    if (raw.isBlank()) emptyList() else raw.split(",").mapNotNull { s -> s.toIntOrNull() },
                    a.optInt("trim", 0), a.optInt("src", 0)
                )
            },
            markers = if (ma == null) emptyList() else (0 until ma.length()).map {
                val m = ma.getJSONObject(it)
                Marker(m.getString("id"), m.getInt("frame"), m.getString("kind"), m.optString("label", ""))
            },
            audioTracks = o.optInt("audioTracks", 2),
            library = if (la == null) emptyList() else (0 until la.length()).map {
                val a = la.getJSONObject(it)
                val raw = a.optString("amps", "")
                AudioAsset(
                    a.getString("id"), a.getString("file"), a.optString("label", "Audio"), a.optDouble("seconds", 1.0).toFloat(),
                    if (raw.isBlank()) emptyList() else raw.split(",").mapNotNull { s -> s.toIntOrNull() }
                )
            }
        )
    }
}
