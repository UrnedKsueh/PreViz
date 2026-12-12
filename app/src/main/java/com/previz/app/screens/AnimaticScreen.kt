package com.previz.app.screens

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Pause
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Repeat
import androidx.compose.material.icons.filled.SkipNext
import androidx.compose.material.icons.filled.SkipPrevious
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.produceState
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.runtime.withFrameNanos
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import com.previz.app.ui.theme.Blue
import com.previz.app.datamodel.CamBox
import com.previz.app.helper.ClipPlayer
import com.previz.app.ui.theme.DeepBlue
import com.previz.app.screens.components.ForceOrientation
import com.previz.app.helper.Images
import com.previz.app.ui.theme.LocalStore
import com.previz.app.ui.theme.Muted
import com.previz.app.ui.theme.Paper
import com.previz.app.ui.theme.Surface3
import com.previz.app.datamodel.camBoxAt
import com.previz.app.datamodel.timecode

@Composable
internal fun CamFrame(image: ImageBitmap?, box: CamBox, alpha: Float, modifier: Modifier) {
    var w by remember { mutableFloatStateOf(1f) }
    var h by remember { mutableFloatStateOf(1f) }
    Box(modifier.onSizeChanged { w = it.width.toFloat(); h = it.height.toFloat() }) {
        if (image != null) {
            val z = 1f / box.scale.coerceAtLeast(0.1f)
            Image(
                bitmap = image, contentDescription = null, contentScale = ContentScale.FillBounds,
                modifier = Modifier.fillMaxSize().graphicsLayer {
                    scaleX = z
                    scaleY = z
                    translationX = -(box.cx - 0.5f) * w * z
                    translationY = -(box.cy - 0.5f) * h * z
                    this.alpha = alpha
                }
            )
        }
    }
}

@Composable
fun AnimaticScreen(projectId: String, vm: AppViewModel, startLoop: Boolean = false, onClose: () -> Unit) {
    val projects by vm.projects.collectAsState()
    val project = projects.firstOrNull { it.id == projectId }
    if (project == null) {
        LaunchedEffect(Unit) { onClose() }
        return
    }
    ForceOrientation(true)
    val store = LocalStore.current
    val panels = project.panels
    val fps = project.fps
    val starts = project.starts
    val total = project.totalFrames
    var pos by remember { mutableFloatStateOf(0f) }
    var playing by remember { mutableStateOf(panels.isNotEmpty()) }
    var loop by remember { mutableStateOf(startLoop) }
    var speed by remember { mutableFloatStateOf(1f) }
    var controls by remember { mutableStateOf(true) }
    val player = remember { ClipPlayer(store) }
    DisposableEffect(Unit) { onDispose { player.stopAll() } }

    val signature = remember(panels) { panels.joinToString(",") { p -> p.id + (p.layers.joinToString("") { it.file ?: "" }) } }
    val images by produceState<Map<String, ImageBitmap>>(emptyMap(), signature) {
        val out = HashMap<String, ImageBitmap>()
        for (p in panels) {
            val b = withContext(Dispatchers.IO) { Images.composite(store, project, p, 960, false) }
            out[p.id] = b.asImageBitmap()
            value = HashMap(out)
        }
    }

    fun startAudioAt(frame: Float) {
        player.stopAll()
        project.audio.forEach { c ->
            if (frame >= c.startFrame && frame < c.startFrame + c.frames) {
                player.start(c, ((frame - c.startFrame + c.trim) / fps * 1000).toInt())
            }
        }
    }

    LaunchedEffect(playing, speed, loop, total) {
        if (playing && total > 0) {
            if (pos >= total - 1) pos = 0f
            startAudioAt(pos)
            var last = withFrameNanos { it }
            while (playing) {
                val now = withFrameNanos { it }
                val before = pos
                pos += (now - last) / 1_000_000_000f * fps * speed
                last = now
                project.audio.forEach { c ->
                    if (before < c.startFrame && pos >= c.startFrame) player.start(c, (c.trim.toFloat() / fps * 1000).toInt())
                    // a shortened clip must stop where its right edge is, not play on to the end of the recording
                    if (pos >= c.startFrame + c.frames && player.isActive(c.id)) player.stop(c.id)
                }
                if (pos >= total) {
                    if (loop) {
                        pos = 0f
                        startAudioAt(0f)
                    } else {
                        pos = (total - 1).toFloat()
                        playing = false
                    }
                }
            }
            player.stopAll()
        }
    }

    val idx = if (panels.isEmpty()) 0 else (starts.indexOfLast { it <= pos }).coerceIn(0, panels.lastIndex)
    val panel = panels.getOrNull(idx)
    val local = if (panel == null) 0f else pos - starts[idx]
    val box = if (panel == null) CamBox() else camBoxAt(panel, fps, local)
    val dissolve = panel != null && idx > 0 && panel.transition == "Dissolve" && local < 12f
    val prevPanel = if (dissolve) panels[idx - 1] else null

    fun seek(frame: Float) {
        pos = frame.coerceIn(0f, (total - 1).coerceAtLeast(0).toFloat())
        if (playing) startAudioAt(pos) else player.stopAll()
    }

    Box(Modifier.fillMaxSize().background(Color.Black).safeDrawingPadding().clickable { controls = !controls }) {
        Box(Modifier.align(Alignment.Center).fillMaxHeight().aspectRatio(project.aspect).clipToBounds().background(Paper)) {
            if (prevPanel != null) CamFrame(images[prevPanel.id], camBoxAt(prevPanel, fps, prevPanel.frames.toFloat()), 1f, Modifier.fillMaxSize())
            if (panel != null) CamFrame(images[panel.id], box, if (dissolve) (local / 12f).coerceIn(0f, 1f) else 1f, Modifier.fillMaxSize())
        }
        if (panel != null && panel.showCaption && panel.dialogue.isNotBlank()) {
            Box(Modifier.align(Alignment.BottomCenter).padding(bottom = if (controls) 64.dp else 20.dp)) {
                Text(
                    (if (panel.character.isBlank()) "" else panel.character.uppercase() + "  ") + panel.dialogue,
                    fontSize = 17.sp, color = Color.White,
                    modifier = Modifier.clip(RoundedCornerShape(8.dp)).background(Color(0xB8000000)).padding(horizontal = 14.dp, vertical = 6.dp)
                )
            }
        }
        if (controls) {
            Row(Modifier.align(Alignment.TopStart).fillMaxWidth().padding(8.dp), verticalAlignment = Alignment.CenterVertically) {
                IconButton(onClick = onClose) { Icon(Icons.Filled.Close, "Close", tint = Color.White) }
                Text("Director / Pitch", fontSize = 12.sp, color = Color(0xFFCFCFD6), modifier = Modifier.weight(1f))
                if (panel != null) Text("${panel.scene} / ${panel.shot}", fontSize = 11.sp, color = Muted, modifier = Modifier.padding(end = 10.dp))
                Box(
                    Modifier.clip(RoundedCornerShape(10.dp)).background(Color(0x99000000)).clickable {
                        speed = when (speed) { 1f -> 1.5f; 1.5f -> 2f; 2f -> 0.5f; else -> 1f }
                    }.padding(horizontal = 12.dp, vertical = 6.dp)
                ) { Text("${speed}x", fontWeight = FontWeight.Bold, fontSize = 13.sp) }
            }
            Column(Modifier.align(Alignment.BottomCenter).fillMaxWidth().background(Color(0x88000000)).padding(horizontal = 16.dp, vertical = 6.dp)) {
                Row(Modifier.fillMaxWidth().height(14.dp)) {
                    panels.forEachIndexed { i, p ->
                        Box(
                            Modifier.weight(p.frames.toFloat()).fillMaxHeight().padding(horizontal = 1.5.dp).clip(RoundedCornerShape(4.dp))
                                .background(if (i < idx) DeepBlue else Surface3)
                                .clickable { seek(starts[i].toFloat()) }
                        ) {
                            if (i == idx) Box(Modifier.fillMaxHeight().fillMaxWidth((local / p.frames).coerceIn(0f, 1f)).background(Blue))
                        }
                    }
                }
                Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.Center) {
                    Text(timecode(pos.toInt(), fps), fontSize = 12.sp, fontWeight = FontWeight.Bold, modifier = Modifier.width(90.dp))
                    IconButton(onClick = { loop = !loop }, modifier = Modifier.size(36.dp)) { Icon(Icons.Filled.Repeat, "Loop", tint = if (loop) Blue else Muted) }
                    IconButton(onClick = { if (idx > 0) seek(starts[idx - 1].toFloat()) }, modifier = Modifier.size(36.dp)) { Icon(Icons.Filled.SkipPrevious, "Previous", tint = Color.White) }
                    IconButton(onClick = { playing = !playing }, modifier = Modifier.size(44.dp)) {
                        Icon(if (playing) Icons.Filled.Pause else Icons.Filled.PlayArrow, "Play", tint = Color.White, modifier = Modifier.size(30.dp))
                    }
                    IconButton(onClick = { if (idx < panels.lastIndex) seek(starts[idx + 1].toFloat()) }, modifier = Modifier.size(36.dp)) { Icon(Icons.Filled.SkipNext, "Next", tint = Color.White) }
                    Text(timecode(total, fps), fontSize = 12.sp, color = Muted, modifier = Modifier.width(90.dp).padding(start = 12.dp))
                }
            }
        }
    }
}
