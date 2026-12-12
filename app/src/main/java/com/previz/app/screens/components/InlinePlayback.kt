package com.previz.app.screens.components

import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.MutableFloatState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.withFrameNanos
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.launch
import kotlinx.coroutines.sync.Semaphore
import kotlinx.coroutines.sync.withPermit
import kotlinx.coroutines.yield
import kotlinx.coroutines.withContext
import com.previz.app.datamodel.CamBox
import com.previz.app.screens.CamFrame
import com.previz.app.helper.ClipPlayer
import com.previz.app.helper.Images
import com.previz.app.ui.theme.LocalStore
import com.previz.app.datamodel.Panel
import com.previz.app.ui.theme.Paper
import com.previz.app.datamodel.Project
import com.previz.app.datasource.ProjectStore
import com.previz.app.ui.theme.Workspace0
import com.previz.app.datamodel.camBoxAt

/**
 * Plays the whole timeline inside the editor, over the drawing canvas.
 * It starts from the first frame, honours camera moves, dissolves and audio, and never changes the selected panel
 * while it runs. [pos] is the playhead in frames, so the timeline can follow it. Tap anywhere to stop.
 */
@Composable
fun InlinePlayer(
    project: Project,
    loop: Boolean,
    pos: MutableFloatState,
    onFinished: () -> Unit,
    onStop: () -> Unit,
    modifier: Modifier = Modifier
) {
    val store = LocalStore.current
    val player = remember { ClipPlayer(store) }
    DisposableEffect(Unit) { onDispose { player.stopAll() } }
    val projectNow by rememberUpdatedState(project)
    val loopNow by rememberUpdatedState(loop)
    val finished by rememberUpdatedState(onFinished)

    // starts, totalFrames and the signature are built from the panel list; the clock below reads them every frame,
    // so they are made once per panel list instead of once per frame
    val startsNow by rememberUpdatedState(remember(project.panels) { project.starts })
    val totalNow by rememberUpdatedState(remember(project.panels) { project.totalFrames })
    val signature = remember(project.panels) { project.panels.joinToString(",") { p -> p.id + (p.layers.joinToString("") { it.file ?: "" }) } }
    // The picture of each panel. Pictures made before (see PlaybackCache) are in place at once, the rest are made
    // three at a time, and a panel that changed keeps its old picture until the new one is ready.
    val images = remember { mutableStateMapOf<String, ImageBitmap>() }
    LaunchedEffect(signature) {
        val now = project
        now.panels.forEach { p -> PlaybackCache.peek(now, p)?.let { images[p.id] = it } }
        val missing = now.panels.filter { PlaybackCache.peek(now, it) == null }
        val gate = Semaphore(3)
        coroutineScope {
            missing.forEach { p -> launch { gate.withPermit { images[p.id] = PlaybackCache.load(store, now, p) } } }
        }
    }

    LaunchedEffect(Unit) {
        fun startAudioAt(frame: Float) {
            val p = projectNow
            player.stopAll()
            p.audio.forEach { c ->
                if (frame >= c.startFrame && frame < c.startFrame + c.frames) {
                    player.start(c, ((frame - c.startFrame + c.trim) / p.fps * 1000).toInt())
                }
            }
        }
        pos.floatValue = 0f
        startAudioAt(0f)
        var last = withFrameNanos { it }
        while (true) {
            val now = withFrameNanos { it }
            val p = projectNow
            val total = totalNow
            if (total <= 0) {
                finished()
                return@LaunchedEffect
            }
            val starts = startsNow
            val idx = starts.indexOfLast { it <= pos.floatValue }.coerceIn(0, p.panels.lastIndex)
            // hold the clock until the picture for this panel has been drawn, so nothing plays as a blank frame
            if (images[p.panels[idx].id] == null) {
                last = now
                continue
            }
            val before = pos.floatValue
            var next = before + ((now - last) / 1_000_000_000f).coerceAtMost(0.1f) * p.fps
            last = now
            p.audio.forEach { c ->
                if (before < c.startFrame && next >= c.startFrame) player.start(c, (c.trim.toFloat() / p.fps * 1000).toInt())
                if (next >= c.startFrame + c.frames && player.isActive(c.id)) player.stop(c.id)
            }
            if (next >= total) {
                if (loopNow) {
                    next = 0f
                    startAudioAt(0f)
                } else {
                    pos.floatValue = (total - 1).toFloat()
                    player.stopAll()
                    finished()
                    return@LaunchedEffect
                }
            }
            pos.floatValue = next
        }
    }

    val panels = project.panels
    val fps = project.fps
    val starts = startsNow
    // the playhead is read here, in the composition, so the picture changes as it moves
    val frame = pos.floatValue
    val idx = if (panels.isEmpty()) 0 else starts.indexOfLast { it <= frame }.coerceIn(0, panels.lastIndex)
    val panel = panels.getOrNull(idx)
    val local = if (panel == null) 0f else frame - starts[idx]
    val box = if (panel == null) CamBox() else camBoxAt(panel, fps, local)
    val dissolve = panel != null && idx > 0 && panel.transition == "Dissolve" && local < 12f
    val prev = if (dissolve) panels[idx - 1] else null

    Box(
        modifier
            .background(Workspace0)
            .pointerInput(Unit) { detectTapGestures { onStop() } },
        contentAlignment = Alignment.Center
    ) {
        Box(Modifier.aspectRatio(project.aspect).clipToBounds().background(Paper)) {
            if (prev != null) CamFrame(images[prev.id], camBoxAt(prev, fps, prev.frames.toFloat()), 1f, Modifier.fillMaxSize())
            if (panel != null) CamFrame(images[panel.id], box, if (dissolve) (local / 12f).coerceIn(0f, 1f) else 1f, Modifier.fillMaxSize())
        }
        if (panel != null && panel.showCaption && panel.dialogue.isNotBlank()) {
            Text(
                (if (panel.character.isBlank()) "" else panel.character.uppercase() + "  ") + panel.dialogue,
                fontSize = 14.sp, color = Color.White,
                modifier = Modifier.align(Alignment.BottomCenter).padding(bottom = 16.dp)
                    .clip(RoundedCornerShape(8.dp)).background(Color(0xB8000000)).padding(horizontal = 12.dp, vertical = 5.dp)
            )
        }
        Text(
            if (loop) "Looping  \u00B7  tap to stop" else "Playing  \u00B7  tap to stop", fontSize = 11.sp, color = Color(0xFFCFCFD6),
            modifier = Modifier.align(Alignment.TopCenter).padding(top = 8.dp)
                .clip(RoundedCornerShape(12.dp)).background(Color(0xCC1E1E24)).padding(horizontal = 10.dp, vertical = 4.dp)
        )
    }
}

/**
 * The pictures playback shows, kept between plays so pressing play starts at once. A picture is remembered for as long as
 * its panel's layers stay the same, and [warm] makes them in the background while you work.
 */
object PlaybackCache {
    private const val WIDTH = 800

    private val cache = object : android.util.LruCache<String, ImageBitmap>(80 * 1024) {
        override fun sizeOf(key: String, value: ImageBitmap): Int = value.width * value.height * 4 / 1024
    }

    private fun key(project: Project, p: Panel): String =
        project.id + ":" + p.id + ":" + project.frameW + "x" + project.frameH + ":" +
            Images.layersFor(project, p).joinToString("|") { l -> "${l.id}/${l.file}/${l.visible}/${l.opacity}/${l.blend.name}/${l.draft}" }

    fun peek(project: Project, p: Panel): ImageBitmap? = cache.get(key(project, p))

    suspend fun load(store: ProjectStore, project: Project, p: Panel): ImageBitmap {
        peek(project, p)?.let { return it }
        val b = withContext(Dispatchers.IO) { Images.composite(store, project, p, WIDTH, false).asImageBitmap() }
        cache.put(key(project, p), b)
        return b
    }

    /** Makes the picture of every panel that has none yet, one at a time so drawing is not slowed down. */
    suspend fun warm(store: ProjectStore, project: Project) {
        for (p in project.panels) {
            if (peek(project, p) == null) load(store, project, p)
            yield()
        }
    }
}
