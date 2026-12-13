package com.previz.app.datamodel

import java.util.UUID
import kotlin.math.roundToInt

fun newId(): String = UUID.randomUUID().toString()

data class Layer(
    val id: String = newId(),
    val name: String = "Ink",
    val file: String? = null,
    val visible: Boolean = true,
    val opacity: Float = 1f,
    val blend: LayerBlend = LayerBlend.Normal,
    val alphaLock: Boolean = false,
    val draft: Boolean = false,
    val scene: String = "",
    val clip: Boolean = false
)

fun clipBase(layers: List<Layer>, layer: Layer): Layer? =
    if (!layer.clip) null else layers.take(layers.indexOf(layer)).lastOrNull { !it.clip }

data class CamBox(val cx: Float = 0.5f, val cy: Float = 0.5f, val scale: Float = 1f)

data class CamKey(val t: Float, val box: CamBox)

data class Panel(
    val id: String = newId(),
    val thumb: String? = null,
    val layers: List<Layer> = listOf(Layer()),
    val act: String = "Act 1",
    val scene: String = "Scene 1",
    val shot: String = "Shot 01",
    val colorIndex: Int = 0,
    val shotType: String = "Wide",
    val angle: String = "Eye level",
    val frames: Int = 72,
    val notes: String = "",
    val character: String = "",
    val dialogue: String = "",
    val showCaption: Boolean = true,
    val transition: String = "Cut",
    val camMove: String = "None",
    val camStart: CamBox = CamBox(),
    val camEnd: CamBox = CamBox(),
    val camKeys: List<CamKey> = emptyList()
)

data class AudioClip(
    val id: String = newId(),
    val file: String,
    val track: Int,
    val startFrame: Int,
    val frames: Int,
    val label: String,
    val kind: String,
    val amps: List<Int> = emptyList(),
    /** Frames cut off the start of the recording. Dragging the left edge of a clip changes this. */
    val trim: Int = 0,
    /** Full length of the recording in frames, 0 until the clip is first resized. */
    val srcFrames: Int = 0
) {
    /** How long the whole recording is, however much of it is currently trimmed away. */
    val sourceFrames: Int get() = if (srcFrames > 0) srcFrames else frames + trim
}

data class AudioAsset(
    val id: String = newId(),
    val file: String,
    val label: String,
    val seconds: Float,
    val amps: List<Int> = emptyList()
)

data class Marker(
    val id: String = newId(),
    val frame: Int,
    val kind: String,
    val label: String = ""
)

data class Project(
    val id: String = newId(),
    val name: String,
    val updatedAt: Long = System.currentTimeMillis(),
    val fps: Int = 24,
    val aspect: Float = 16f / 9f,
    val panels: List<Panel> = emptyList(),
    val globalLayers: List<Layer> = emptyList(),
    val audio: List<AudioClip> = emptyList(),
    val markers: List<Marker> = emptyList(),
    val audioTracks: Int = 2,
    val library: List<AudioAsset> = emptyList()
) {
    val totalFrames: Int get() = panels.sumOf { it.frames }
    val frameW: Int get() = if (aspect >= 1f) 1280 else (1280 * aspect).roundToInt()
    val frameH: Int get() = if (aspect >= 1f) (1280 / aspect).roundToInt() else 1280
    val starts: List<Int> get() = panels.runningFold(0) { acc, p -> acc + p.frames }
}

val ShotTypes = listOf("Wide", "Medium", "Close-up", "Over the shoulder", "Establishing", "Insert")
val CameraAngles = listOf("Eye level", "Low", "High", "Dutch", "Bird's eye")
val CamMoves = listOf("None", "Pan", "Tilt", "Zoom")
val Transitions = listOf("Cut", "Dissolve")
val AspectOptions = listOf("16:9" to 16f / 9f, "9:16" to 9f / 16f, "2.39:1" to 2.39f, "1:1" to 1f)
val FpsOptions = listOf(12, 24, 30)

fun timecode(frame: Int, fps: Int): String {
    val f = frame.coerceAtLeast(0)
    val sec = f / fps
    return "%02d:%02d:%02d".format(sec / 60, sec % 60, f % fps)
}

fun clock(frames: Int, fps: Int): String {
    val total = Math.round(frames.toFloat() / fps.coerceAtLeast(1))
    return "%d:%02d".format(total / 60, total % 60)
}

fun seconds(frames: Int, fps: Int): String = "%.1f".format(frames.toFloat() / fps)

fun lerp(a: Float, b: Float, t: Float): Float = a + (b - a) * t

fun camBoxAt(panel: Panel, fps: Int, frame: Float): CamBox {
    val seconds = frame / fps
    if (panel.camKeys.size > 1) {
        val keys = panel.camKeys
        if (seconds <= keys.first().t) return keys.first().box
        if (seconds >= keys.last().t) return keys.last().box
        val i = keys.indexOfLast { it.t <= seconds }
        val a = keys[i]
        val b = keys[i + 1]
        val u = ((seconds - a.t) / (b.t - a.t).coerceAtLeast(0.001f)).coerceIn(0f, 1f)
        return CamBox(lerp(a.box.cx, b.box.cx, u), lerp(a.box.cy, b.box.cy, u), lerp(a.box.scale, b.box.scale, u))
    }
    if (panel.camMove == "None") return CamBox()
    val u = (frame / panel.frames.coerceAtLeast(1)).coerceIn(0f, 1f)
    val e = u * u * (3f - 2f * u)
    return CamBox(
        lerp(panel.camStart.cx, panel.camEnd.cx, e),
        lerp(panel.camStart.cy, panel.camEnd.cy, e),
        lerp(panel.camStart.scale, panel.camEnd.scale, e)
    )
}
