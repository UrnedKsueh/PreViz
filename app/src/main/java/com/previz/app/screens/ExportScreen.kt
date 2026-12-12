package com.previz.app.screens

import android.content.Intent
import android.widget.Toast
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Share
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.content.FileProvider
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.io.File
import com.previz.app.ui.theme.Blue
import com.previz.app.screens.components.ChoiceChip
import com.previz.app.helper.EditExport
import com.previz.app.screens.components.ForceOrientation
import com.previz.app.helper.GifEncoder
import com.previz.app.ui.theme.LocalStore
import com.previz.app.helper.Mp4Exporter
import com.previz.app.ui.theme.Muted
import com.previz.app.ui.theme.OutlineLine
import com.previz.app.datasource.PackageIO
import com.previz.app.helper.PdfExporter
import com.previz.app.helper.Saver
import com.previz.app.ui.theme.Surface0
import com.previz.app.screens.components.appSwitchColors
import com.previz.app.screens.components.compose

private val Formats = listOf(
    "pdf" to ("PDF storyboard" to "Grid with panel, shot info, dialogue and notes"),
    "slides" to ("Slideshow PDF" to "One panel per landscape page for pitching"),
    "gif" to ("Looping GIF" to "Animated loop with camera moves, saved to your gallery"),
    "mp4" to ("MP4 video" to "H.264 video with camera moves, dissolves, captions and your audio, saved to Movies"),
    "edit" to ("Timeline files" to "Cut list (EDL) and timeline XML with panel stills and audio takes"),
    "pvf" to ("PreViz File (.PVF)" to "Native PreViz project with layers and audio")
)

@Composable
fun ExportScreen(projectId: String, vm: AppViewModel, onBack: () -> Unit) {
    ForceOrientation(false)
    val projects by vm.projects.collectAsState()
    val project = projects.firstOrNull { it.id == projectId }
    if (project == null) {
        LaunchedEffect(Unit) { onBack() }
        return
    }
    val context = LocalContext.current
    val store = LocalStore.current
    val scope = rememberCoroutineScope()
    var format by remember { mutableStateOf("pdf") }
    var range by remember { mutableStateOf("All") }
    var gifWidth by remember { mutableStateOf(480) }
    var mp4Width by remember { mutableStateOf(720) }
    var includeAudio by remember { mutableStateOf(true) }
    var progress by remember { mutableFloatStateOf(-1f) }
    val scenes = project.panels.map { it.scene }.distinct()
    val selected = if (range == "All") project.panels else project.panels.filter { it.scene == range }

    fun build(): File = when (format) {
        "pdf" -> PdfExporter.grid(context, store, project, selected)
        "slides" -> PdfExporter.slides(context, store, project, selected)
        "gif" -> GifEncoder.encode(context, store, project, selected, gifWidth) { progress = it }
        "mp4" -> Mp4Exporter.encode(context, store, project, selected, mp4Width, includeAudio) { progress = it }
        "edit" -> EditExport.bundle(context, store, project, selected) { progress = it }
        else -> PackageIO.export(context, store, project, includeAudio)
    }

    fun mime(): String = when (format) {
        "pdf", "slides" -> "application/pdf"
        "gif" -> "image/gif"
        "mp4" -> "video/mp4"
        "edit" -> "application/zip"
        else -> "application/octet-stream"
    }

    fun export() {
        if (progress >= 0f) return
        progress = 0f
        scope.launch {
            val message = try {
                withContext(Dispatchers.IO) {
                    val file = build()
                    val uri = when (format) {
                        "gif" -> Saver.toGallery(context, file)
                        "mp4" -> Saver.toMovies(context, file)
                        else -> Saver.toDownloads(context, file, mime())
                    }
                    if (uri == null) "Could not save the file" else when (format) {
                        "gif" -> "Saved to Pictures/PreViz"
                        "mp4" -> "Saved to Movies/PreViz"
                        else -> "Saved to Downloads/PreViz/${file.name}"
                    }
                }
            } catch (e: Exception) {
                "Export failed"
            }
            progress = -1f
            Toast.makeText(context, message, Toast.LENGTH_LONG).show()
        }
    }

    fun share() {
        if (progress >= 0f) return
        progress = 0f
        scope.launch {
            try {
                val file = withContext(Dispatchers.IO) { build() }
                val uri = FileProvider.getUriForFile(context, context.packageName + ".fileprovider", file)
                val intent = Intent(Intent.ACTION_SEND).apply {
                    type = mime()
                    putExtra(Intent.EXTRA_STREAM, uri)
                    addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
                }
                context.startActivity(Intent.createChooser(intent, "Share"))
            } catch (e: Exception) {
                Toast.makeText(context, "Share failed", Toast.LENGTH_LONG).show()
            }
            progress = -1f
        }
    }

    Column(Modifier.fillMaxSize().background(Color.Black).statusBarsPadding().navigationBarsPadding()) {
        Row(Modifier.fillMaxWidth().padding(start = 6.dp, end = 16.dp, top = 6.dp), verticalAlignment = Alignment.CenterVertically) {
            IconButton(onClick = onBack) { Icon(Icons.AutoMirrored.Filled.ArrowBack, "Back", tint = Color.White) }
            Column(Modifier.weight(1f)) {
                Text("Export", fontSize = 21.sp, fontWeight = FontWeight.Bold)
                Text("${project.name}, ${project.panels.size} panels at ${project.fps}fps", color = Muted, fontSize = 13.sp)
            }
        }
        Column(Modifier.weight(1f).verticalScroll(rememberScrollState())) {
            Column(Modifier.padding(horizontal = 14.dp, vertical = 8.dp).clip(RoundedCornerShape(16.dp)).background(Surface0)) {
                Formats.forEach { (key, info) ->
                    Row(
                        Modifier.fillMaxWidth().clickable { format = key }.padding(14.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Box(
                            Modifier.size(22.dp).clip(RoundedCornerShape(11.dp)).border(2.dp, if (format == key) Blue else Color(0xFF4A4A54), RoundedCornerShape(11.dp)),
                            contentAlignment = Alignment.Center
                        ) { if (format == key) Box(Modifier.size(10.dp).clip(RoundedCornerShape(5.dp)).background(Blue)) }
                        Column(Modifier.padding(start = 12.dp)) {
                            Text(info.first, fontSize = 16.sp, fontWeight = FontWeight.Bold)
                            Text(info.second, fontSize = 12.sp, color = Muted)
                        }
                    }
                }
            }
            if (format != "pvf") {
                Text("Range", fontSize = 13.sp, color = Color(0xFFB0B0BA), fontWeight = FontWeight.Bold, modifier = Modifier.padding(start = 16.dp, top = 8.dp, bottom = 6.dp))
                Row(Modifier.padding(horizontal = 14.dp), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    ChoiceChip("All", range == "All") { range = "All" }
                    scenes.take(3).forEach { s -> ChoiceChip(s, range == s) { range = s } }
                }
            }
            if (format == "gif") {
                Text("Width", fontSize = 13.sp, color = Color(0xFFB0B0BA), fontWeight = FontWeight.Bold, modifier = Modifier.padding(start = 16.dp, top = 12.dp, bottom = 6.dp))
                Row(Modifier.padding(horizontal = 14.dp), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    listOf(320, 480, 640).forEach { ChoiceChip("$it px", gifWidth == it) { gifWidth = it } }
                }
            }
            if (format == "mp4") {
                Text("Width", fontSize = 13.sp, color = Color(0xFFB0B0BA), fontWeight = FontWeight.Bold, modifier = Modifier.padding(start = 16.dp, top = 12.dp, bottom = 6.dp))
                Row(Modifier.padding(horizontal = 14.dp), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    listOf(480, 720, 1080).forEach { ChoiceChip("$it px", mp4Width == it) { mp4Width = it } }
                }
            }
            if (format == "pvf" || format == "mp4") {
                Row(Modifier.padding(16.dp), verticalAlignment = Alignment.CenterVertically) {
                    Text(if (format == "mp4") "Include audio" else "Include audio takes", modifier = Modifier.weight(1f), fontSize = 15.sp)
                    androidx.compose.material3.Switch(checked = includeAudio, onCheckedChange = { includeAudio = it }, colors = appSwitchColors())
                }
            }
            Text(
                "Draft and blue pencil layers are left out of exports.",
                fontSize = 12.sp, color = Muted, modifier = Modifier.padding(horizontal = 18.dp, vertical = 14.dp)
            )
        }
        if (progress >= 0f) {
            LinearProgressIndicator(
                progress = { progress.coerceIn(0f, 1f) }, color = Blue,
                modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp)
            )
        }
        Row(Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 12.dp), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            Row(
                Modifier.weight(1f).height(52.dp).clip(RoundedCornerShape(16.dp)).background(Blue).clickable { export() },
                verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.Center
            ) { Text(if (progress >= 0f) "Working" else "Export", color = Color.White, fontWeight = FontWeight.Bold, fontSize = 17.sp) }
            Row(
                Modifier.width(120.dp).height(52.dp).clip(RoundedCornerShape(16.dp)).border(1.dp, OutlineLine, RoundedCornerShape(16.dp)).clickable { share() },
                verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.Center
            ) {
                Icon(Icons.Filled.Share, null, tint = Color.White, modifier = Modifier.size(20.dp))
                Spacer(Modifier.width(8.dp))
                Text("Share", fontWeight = FontWeight.Bold, fontSize = 17.sp)
            }
        }
    }
}
