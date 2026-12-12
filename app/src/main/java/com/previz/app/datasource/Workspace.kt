package com.previz.app.datasource

import android.content.Context
import org.json.JSONArray
import org.json.JSONObject
import com.previz.app.datamodel.AppMode

object Docker {
    const val TOOLS = "tools"
    const val TIMELINE = "timeline"
    const val LAYERS = "layers"
    const val CAMERA = "camera"
    const val CAPTIONS = "captions"
    const val AUDIO = "audio"
    const val PERSPECTIVE = "perspective"
    const val INSPECTOR = "inspector"
}

val QuickToggles = listOf(
    Docker.TOOLS to "Top toolbar",
    Docker.TIMELINE to "Panel strip",
    Docker.LAYERS to "Layer drawer",
    Docker.CAMERA to "Camera box controls",
    Docker.CAPTIONS to "Script / dialogue captions",
    Docker.AUDIO to "Audio recorder",
    Docker.PERSPECTIVE to "Perspective grid",
    Docker.INSPECTOR to "Shot metadata inspector"
)

data class WorkspaceConfig(val enabled: Set<String>, val pinned: Set<String>, val preset: String = "Animatic timing")


/** Maps the capitalised preset names saved by v1.2 onto the v1.3 sentence-case names. */
fun normalizePreset(name: String): String = when (name) {
    "Pure Sketch" -> "Pure sketch"
    "Animatic Timing" -> "Animatic timing"
    "Storyboard Notes" -> "Storyboard notes"
    "Director / Pitch" -> "Director / pitch"
    else -> name
}

fun presetConfig(name: String, custom: WorkspaceConfig?): WorkspaceConfig = when (normalizePreset(name)) {
    "Pure sketch" -> WorkspaceConfig(setOf(Docker.TOOLS), setOf(Docker.TOOLS), name)
    "Storyboard notes" -> WorkspaceConfig(
        setOf(Docker.TOOLS, Docker.TIMELINE, Docker.LAYERS, Docker.CAMERA, Docker.CAPTIONS, Docker.INSPECTOR),
        setOf(Docker.TOOLS, Docker.TIMELINE, Docker.INSPECTOR), name
    )
    "Director / pitch" -> WorkspaceConfig(setOf(Docker.TIMELINE, Docker.CAPTIONS), setOf(Docker.TIMELINE), name)
    "Custom" -> custom ?: presetConfig("Animatic timing", null)
    else -> WorkspaceConfig(
        setOf(Docker.TOOLS, Docker.TIMELINE, Docker.LAYERS, Docker.AUDIO, Docker.PERSPECTIVE, Docker.CAMERA),
        setOf(Docker.TOOLS, Docker.TIMELINE), "Animatic timing"
    )
}

class WorkspaceStore(context: Context) {
    private val prefs = context.getSharedPreferences("workspace", Context.MODE_PRIVATE)

    private fun toJson(c: WorkspaceConfig) = JSONObject()
        .put("enabled", JSONArray(c.enabled.toList())).put("pinned", JSONArray(c.pinned.toList())).put("preset", c.preset).toString()

    private fun fromJson(s: String): WorkspaceConfig {
        val o = JSONObject(s)
        val e = o.getJSONArray("enabled")
        val p = o.getJSONArray("pinned")
        return WorkspaceConfig((0 until e.length()).map { e.getString(it) }.toSet(), (0 until p.length()).map { p.getString(it) }.toSet(), normalizePreset(o.optString("preset", "Custom")))
    }

    fun load(): WorkspaceConfig {
        val s = prefs.getString("current", null) ?: return AppMode.ANIMATIC.workspace()
        return try { fromJson(s) } catch (e: Exception) { AppMode.ANIMATIC.workspace() }
    }

    fun save(c: WorkspaceConfig) {
        prefs.edit().putString("current", toJson(c)).apply()
    }

    fun loadCustom(): WorkspaceConfig? = prefs.getString("custom", null)?.let { try { fromJson(it) } catch (e: Exception) { null } }

    fun saveCustom(c: WorkspaceConfig) {
        prefs.edit().putString("custom", toJson(c.copy(preset = "Custom"))).apply()
    }
}
