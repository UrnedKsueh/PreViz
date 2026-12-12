package com.previz.app.datasource

import android.content.Context
import com.previz.app.datamodel.AppMode
import com.previz.app.ui.theme.UiStyle

enum class ThemeMode(val key: String) {
    DARK("dark"), LIGHT("light"), SYSTEM("system");

    companion object {
        fun from(key: String?): ThemeMode = values().firstOrNull { it.key == key } ?: DARK
    }
}

data class LastSession(val projectId: String, val panelId: String)

/** What a two or three finger tap does. */
object TapAction {
    const val NONE = 0
    const val UNDO = 1
    const val REDO = 2
    val labels = listOf("None", "Undo", "Redo")
}

/** The options in Drawing Settings. They are remembered between sessions. */
data class DrawingPrefs(
    /** Finger touch cannot draw; only a stylus can. */
    val penMode: Boolean = false,
    /** What one finger does while Pen Mode is on: 0 nothing, 1 moves the canvas. */
    val fingerMode: Int = 0,
    /** Stylus pressure changes the stroke width. */
    val pressure: Boolean = true,
    /** Pausing at the end of a stroke snaps it straight. */
    val curveTool: Boolean = false,
    /** Pausing snaps a stroke to a line, rectangle or ellipse. */
    val shapeRecognition: Boolean = false,
    val pauseMs: Int = 345,
    val curveTol: Int = 5,
    val twoTap: Int = TapAction.UNDO,
    val threeTap: Int = TapAction.REDO,
    val rotSnap: Boolean = true
)

class SettingsStore(context: Context) {
    private val prefs = context.getSharedPreferences("settings", Context.MODE_PRIVATE)

    fun loadTheme(): ThemeMode = ThemeMode.from(prefs.getString("theme", null))

    fun loadStyle(): UiStyle = UiStyle.from(prefs.getString("ui_style", null))

    fun loadMode(): AppMode = AppMode.from(prefs.getString("app_mode", null))


    fun saveStyle(style: UiStyle) {
        prefs.edit().putString("ui_style", style.key).apply()
    }

    fun saveTheme(mode: ThemeMode) {
        prefs.edit().putString("theme", mode.key).apply()
    }

    fun loadSession(): LastSession? {
        val p = prefs.getString("session_project", null) ?: return null
        return LastSession(p, prefs.getString("session_panel", "") ?: "")
    }

    fun saveSession(s: LastSession) {
        prefs.edit().putString("session_project", s.projectId).putString("session_panel", s.panelId).apply()
    }

    fun hiddenTools(): Set<String> = prefs.getStringSet("hidden_tools", emptySet())?.toSet() ?: emptySet()

    fun setHiddenTools(tools: Set<String>) {
        prefs.edit().putStringSet("hidden_tools", tools).apply()
    }

    /** True once the first-time editor tour has been finished or skipped. */
    fun editorTourSeen(): Boolean = prefs.getBoolean("editor_tour_seen_v16", false)

    fun setEditorTourSeen(seen: Boolean) {
        prefs.edit().putBoolean("editor_tour_seen_v16", seen).apply()
    }

    fun loadStabilizer(): Float = prefs.getFloat("stabilizer", 0.3f).coerceIn(0f, 1f)

    fun saveStabilizer(v: Float) {
        prefs.edit().putFloat("stabilizer", v).apply()
    }

    fun loadDrawing(): DrawingPrefs {
        val d = DrawingPrefs()
        return DrawingPrefs(
            penMode = prefs.getBoolean("dr_pen", d.penMode),
            fingerMode = prefs.getInt("dr_finger", d.fingerMode).coerceIn(0, 1),
            pressure = prefs.getBoolean("dr_pressure", d.pressure),
            curveTool = prefs.getBoolean("dr_curve", d.curveTool),
            shapeRecognition = prefs.getBoolean("dr_shape2", d.shapeRecognition),
            pauseMs = prefs.getInt("dr_pause", d.pauseMs).coerceIn(150, 1200),
            curveTol = prefs.getInt("dr_tol", d.curveTol).coerceIn(1, 20),
            twoTap = prefs.getInt("dr_two", d.twoTap).coerceIn(0, 2),
            threeTap = prefs.getInt("dr_three", d.threeTap).coerceIn(0, 2),
            rotSnap = prefs.getBoolean("dr_rotsnap", d.rotSnap)
        )
    }

    fun saveDrawing(p: DrawingPrefs) {
        prefs.edit()
            .putBoolean("dr_pen", p.penMode).putInt("dr_finger", p.fingerMode).putBoolean("dr_pressure", p.pressure)
            .putBoolean("dr_curve", p.curveTool).putBoolean("dr_shape2", p.shapeRecognition)
            .putInt("dr_pause", p.pauseMs).putInt("dr_tol", p.curveTol)
            .putInt("dr_two", p.twoTap).putInt("dr_three", p.threeTap).putBoolean("dr_rotsnap", p.rotSnap)
            .apply()
    }

    fun clearSession() {
        prefs.edit().remove("session_project").remove("session_panel").apply()
    }
}
