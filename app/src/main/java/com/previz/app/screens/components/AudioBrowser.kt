package com.previz.app.screens.components

import android.content.Context
import android.net.Uri
import android.provider.DocumentsContract
import android.widget.Toast
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectDragGesturesAfterLongPress
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.CreateNewFolder
import androidx.compose.material.icons.filled.FileUpload
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Stop
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.Stable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.layout.positionInRoot
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import kotlin.math.ceil
import com.previz.app.screens.AppViewModel
import com.previz.app.datamodel.AudioAsset
import com.previz.app.datamodel.AudioClip
import com.previz.app.helper.AudioRecorder
import com.previz.app.ui.theme.Blue
import com.previz.app.helper.ClipPlayer
import com.previz.app.ui.theme.LocalStore
import com.previz.app.helper.MIC_PERMISSION
import com.previz.app.ui.theme.Muted
import com.previz.app.datamodel.Project
import com.previz.app.helper.hasPermission
import com.previz.app.helper.importAudio
import com.previz.app.helper.rememberPermissionAsk
import com.previz.app.datamodel.seconds

@Composable
fun Waveform(amps: List<Int>, color: Color, modifier: Modifier) {
    Canvas(modifier) {
        if (amps.isEmpty()) {
            drawLine(color.copy(alpha = 0.5f), Offset(0f, size.height / 2f), Offset(size.width, size.height / 2f), 1.5f)
        } else {
            val n = amps.size
            val step = size.width / n
            for (i in 0 until n) {
                val h = (amps[i] / 100f).coerceIn(0.04f, 1f) * size.height
                val x = i * step + step / 2f
                drawLine(color, Offset(x, size.height / 2f - h / 2f), Offset(x, size.height / 2f + h / 2f), (step * 0.7f).coerceIn(1f, 6f), StrokeCap.Round)
            }
        }
    }
}

@Stable
class RecState(val recorder: AudioRecorder) {
    var active by mutableStateOf(false)
    var track by mutableIntStateOf(0)
    var startFrame by mutableIntStateOf(0)
    var elapsed by mutableFloatStateOf(0f)
    var level by mutableIntStateOf(0)
    var live by mutableStateOf(listOf<Int>())
    var startedAt = 0L
    var press: () -> Unit = {}
    var release: () -> Unit = {}
}

@Composable
fun rememberRecState(project: Project, index: Int, vm: AppViewModel): RecState {
    val context = LocalContext.current
    val store = LocalStore.current
    val state = remember { RecState(AudioRecorder(store)) }
    val latestProject by rememberUpdatedState(project)
    val latestIndex by rememberUpdatedState(index)
    val askMic = rememberPermissionAsk(
        MIC_PERMISSION,
        "Allow microphone access?",
        "PreViz needs the microphone to record dialogue and sound effects onto your timeline. Recordings stay on your device."
    ) { Toast.makeText(context, "Microphone allowed. Hold the record button to record.", Toast.LENGTH_SHORT).show() }

    SideEffect {
        state.press = {
            if (!hasPermission(context, MIC_PERMISSION)) {
                askMic()
            } else if (!state.active && state.recorder.start()) {
                val p = latestProject
                state.startFrame = p.starts[latestIndex.coerceIn(0, p.panels.lastIndex)]
                state.track = state.track.coerceIn(0, (p.audioTracks - 1).coerceAtLeast(0))
                state.startedAt = System.currentTimeMillis()
                state.elapsed = 0f
                state.level = 0
                state.live = emptyList()
                state.active = true
            }
        }
        state.release = {
            if (state.active) {
                state.active = false
                state.level = 0
                val p = latestProject
                val r = state.recorder.stop()
                if (r == null) {
                    Toast.makeText(context, "Hold the record button a little longer", Toast.LENGTH_SHORT).show()
                } else {
                    val frames = ceil(r.second * p.fps).toInt().coerceAtLeast(1)
                    val track = state.track.coerceIn(0, (p.audioTracks - 1).coerceAtLeast(0))
                    val kind = if (track == 0) "Dialogue" else "SFX"
                    val clip = AudioClip(
                        file = r.first.name, track = track, startFrame = state.startFrame, frames = frames,
                        label = kind, kind = kind, amps = r.third
                    )
                    vm.mutate(p.id) { it.copy(audio = it.audio + clip) }
                }
                state.live = emptyList()
                state.elapsed = 0f
            }
        }
    }

    LaunchedEffect(state.active) {
        while (state.active) {
            state.level = state.recorder.sample()
            state.live = state.recorder.amps.toList()
            state.elapsed = (System.currentTimeMillis() - state.startedAt) / 1000f
            delay(50)
        }
    }

    DisposableEffect(Unit) { onDispose { state.release() } }
    return state
}

@Stable
class DragState {
    var asset by mutableStateOf<AudioAsset?>(null)
    var pos by mutableStateOf(Offset.Zero)
}

private val AudioExtensions = setOf("mp3", "m4a", "aac", "wav", "ogg", "oga", "opus", "flac", "amr", "3gp", "mka")

private fun looksLikeAudio(mime: String, name: String): Boolean =
    mime.startsWith("audio/") || name.substringAfterLast('.', "").lowercase() in AudioExtensions

private fun listFolderAudio(context: Context, tree: Uri, limit: Int): List<Uri> {
    val out = ArrayList<Uri>()
    fun walk(docId: String, depth: Int) {
        if (out.size >= limit) return
        val kids = DocumentsContract.buildChildDocumentsUriUsingTree(tree, docId)
        val rows = ArrayList<Triple<String, String, String>>()
        try {
            context.contentResolver.query(
                kids,
                arrayOf(DocumentsContract.Document.COLUMN_DOCUMENT_ID, DocumentsContract.Document.COLUMN_MIME_TYPE, DocumentsContract.Document.COLUMN_DISPLAY_NAME),
                null, null, null
            )?.use { c ->
                while (c.moveToNext()) rows.add(Triple(c.getString(0), c.getString(1) ?: "", c.getString(2) ?: ""))
            }
        } catch (e: Exception) {
        }
        rows.sortedBy { it.third.lowercase() }.forEach { (id, mime, name) ->
            if (out.size >= limit) return@forEach
            if (mime == DocumentsContract.Document.MIME_TYPE_DIR) {
                if (depth < 3) walk(id, depth + 1)
            } else if (looksLikeAudio(mime, name)) {
                out.add(DocumentsContract.buildDocumentUriUsingTree(tree, id))
            }
        }
    }
    walk(DocumentsContract.getTreeDocumentId(tree), 0)
    return out
}

@Composable
fun AudioBrowser(
    project: Project,
    vm: AppViewModel,
    drag: DragState,
    onDrop: (AudioAsset, Offset) -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val store = LocalStore.current
    val scope = rememberCoroutineScope()
    val player = remember { ClipPlayer(store) }
    var playingId by remember { mutableStateOf<String?>(null) }
    var status by remember { mutableStateOf("") }
    val projectId = project.id

    DisposableEffect(Unit) { onDispose { player.stopAll() } }

    LaunchedEffect(playingId) {
        val id = playingId
        if (id != null) {
            while (player.isActive(id)) delay(200)
            playingId = null
        }
    }

    fun importAll(uris: List<Uri>) {
        if (uris.isEmpty()) {
            Toast.makeText(context, "No audio files found", Toast.LENGTH_SHORT).show()
            return
        }
        scope.launch {
            var ok = 0
            uris.forEachIndexed { i, uri ->
                status = "Importing ${i + 1} of ${uris.size}"
                val made = withContext(Dispatchers.IO) { importAudio(context, store, uri) }
                if (made != null) {
                    val asset = AudioAsset(file = made.file.name, label = made.name, seconds = made.seconds, amps = made.amps)
                    vm.mutate(projectId) { it.copy(library = it.library + asset) }
                    ok++
                }
            }
            status = ""
            if (ok < uris.size) {
                Toast.makeText(context, "Imported $ok of ${uris.size} files", Toast.LENGTH_SHORT).show()
            }
        }
    }

    val filePicker = rememberLauncherForActivityResult(ActivityResultContracts.OpenMultipleDocuments()) { uris ->
        importAll(uris)
    }
    val folderPicker = rememberLauncherForActivityResult(ActivityResultContracts.OpenDocumentTree()) { tree ->
        if (tree != null) {
            scope.launch {
                status = "Reading folder"
                val found = withContext(Dispatchers.IO) { listFolderAudio(context, tree, 150) }
                status = ""
                importAll(found)
            }
        }
    }

    Column(modifier.fillMaxWidth().padding(horizontal = 10.dp)) {
        Row(Modifier.fillMaxWidth().height(34.dp), verticalAlignment = Alignment.CenterVertically) {
            Text(
                if (status.isNotEmpty()) status else "Audio browser", fontSize = 12.sp,
                fontWeight = FontWeight.Bold, color = if (status.isNotEmpty()) Blue else Color.White, modifier = Modifier.weight(1f)
            )
            BrowserAction(Icons.Filled.FileUpload, "Import audio") { filePicker.launch(arrayOf("audio/*")) }
            Spacer(Modifier.width(14.dp))
            BrowserAction(Icons.Filled.CreateNewFolder, "Import folder") { folderPicker.launch(null) }
        }
        Column(Modifier.weight(1f).fillMaxWidth().verticalScroll(rememberScrollState())) {
            if (project.library.isEmpty()) {
                Text(
                    "Import an audio file or a whole folder, then press and hold a file and drag it onto a track.",
                    fontSize = 11.sp, color = Muted, modifier = Modifier.padding(top = 6.dp)
                )
            }
            project.library.forEach { asset ->
                BrowserRow(
                    asset = asset, fps = project.fps, drag = drag, playing = playingId == asset.id,
                    onPlay = {
                        if (playingId == asset.id) {
                            player.stop(asset.id)
                            playingId = null
                        } else {
                            player.stopAll()
                            player.start(AudioClip(id = asset.id, file = asset.file, track = 0, startFrame = 0, frames = 1, label = asset.label, kind = "Dialogue"))
                            playingId = asset.id
                        }
                    },
                    onRemove = {
                        player.stop(asset.id)
                        vm.mutate(projectId) { p -> p.copy(library = p.library.filter { it.id != asset.id }) }
                    },
                    onDrop = onDrop
                )
            }
        }
    }
}

@Composable
private fun BrowserAction(icon: androidx.compose.ui.graphics.vector.ImageVector, label: String, onClick: () -> Unit) {
    Row(Modifier.clickable(onClick = onClick).padding(vertical = 6.dp), verticalAlignment = Alignment.CenterVertically) {
        Icon(icon, label, tint = Blue, modifier = Modifier.size(16.dp))
        Spacer(Modifier.width(5.dp))
        Text(label, fontSize = 12.sp, color = Blue, fontWeight = FontWeight.Medium, maxLines = 1)
    }
}

@Composable
private fun BrowserRow(
    asset: AudioAsset,
    fps: Int,
    drag: DragState,
    playing: Boolean,
    onPlay: () -> Unit,
    onRemove: () -> Unit,
    onDrop: (AudioAsset, Offset) -> Unit
) {
    val haptic = LocalHapticFeedback.current
    var origin by remember { mutableStateOf(Offset.Zero) }
    val latestDrop by rememberUpdatedState(onDrop)
    val dragging = drag.asset?.id == asset.id
    Row(
        Modifier
            .fillMaxWidth()
            .height(38.dp)
            .onGloballyPositioned { origin = it.positionInRoot() }
            .pointerInput(asset.id) {
                detectDragGesturesAfterLongPress(
                    onDragStart = { at ->
                        haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                        drag.pos = origin + at
                        drag.asset = asset
                    },
                    onDrag = { change, amount ->
                        change.consume()
                        drag.pos = drag.pos + amount
                    },
                    onDragEnd = {
                        val a = drag.asset
                        val at = drag.pos
                        drag.asset = null
                        if (a != null) latestDrop(a, at)
                    },
                    onDragCancel = { drag.asset = null }
                )
            },
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(Modifier.size(32.dp).clickable(onClick = onPlay), contentAlignment = Alignment.Center) {
            Icon(if (playing) Icons.Filled.Stop else Icons.Filled.PlayArrow, if (playing) "Stop" else "Play", tint = Color.White, modifier = Modifier.size(20.dp))
        }
        Column(Modifier.weight(1f).padding(horizontal = 6.dp)) {
            Text(asset.label, fontSize = 12.sp, color = if (dragging) Blue else Color.White, maxLines = 1, overflow = TextOverflow.Ellipsis)
            Waveform(asset.amps, Color(0xFF7CF3C0), Modifier.fillMaxWidth().height(12.dp))
        }
        Text("${seconds(ceil(asset.seconds * fps).toInt(), fps)} s", fontSize = 11.sp, color = Muted)
        Box(Modifier.size(32.dp).clickable(onClick = onRemove), contentAlignment = Alignment.Center) {
            Icon(Icons.Filled.Close, "Remove from browser", tint = Muted, modifier = Modifier.size(16.dp))
        }
    }
}
