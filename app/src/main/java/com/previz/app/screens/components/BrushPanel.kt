package com.previz.app.screens.components

import android.Manifest
import android.content.pm.PackageManager
import android.graphics.Bitmap
import android.widget.Toast
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.camera.core.Camera
import androidx.camera.core.CameraSelector
import androidx.camera.core.ImageAnalysis
import androidx.camera.core.ImageProxy
import androidx.camera.core.Preview
import androidx.camera.lifecycle.ProcessCameraProvider
import androidx.camera.view.PreviewView
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.activity.compose.BackHandler
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.lazy.items as columnItems
import androidx.compose.runtime.produceState
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.FlashOn
import androidx.compose.material.icons.filled.Image as ImageIcon
import androidx.compose.material.icons.filled.QrCodeScanner
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.core.content.ContextCompat
import androidx.lifecycle.LifecycleOwner
import com.google.zxing.BarcodeFormat
import com.google.zxing.BinaryBitmap
import com.google.zxing.DecodeHintType
import com.google.zxing.LuminanceSource
import com.google.zxing.MultiFormatReader
import com.google.zxing.multi.qrcode.QRCodeMultiReader
import com.google.zxing.PlanarYUVLuminanceSource
import com.google.zxing.RGBLuminanceSource
import com.google.zxing.common.HybridBinarizer
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.io.File
import java.util.concurrent.Executors
import java.util.concurrent.atomic.AtomicBoolean
import com.previz.app.ui.theme.Blue
import com.previz.app.datasource.BrushCodec
import com.previz.app.helper.BrushFileImport
import com.previz.app.datasource.BrushLibrary
import com.previz.app.datasource.BrushPreset
import com.previz.app.helper.CAMERA_PERMISSION
import com.previz.app.helper.DrawSession
import com.previz.app.helper.Images
import com.previz.app.ui.theme.Muted
import com.previz.app.ui.theme.Palette
import com.previz.app.ui.theme.Paper
import com.previz.app.ui.theme.PillBase
import com.previz.app.datasource.QrBrush
import com.previz.app.ui.theme.SliderTrack
import com.previz.app.datasource.StickFigures
import com.previz.app.ui.theme.Surface1
import com.previz.app.ui.theme.Surface2
import com.previz.app.ui.theme.Surface3
import com.previz.app.helper.rememberPermissionAsk

private val RowFill: Color get() = PillBase
private val RowEdge: Color get() = Surface3
private val IconTile: Color get() = SliderTrack

/** Reads a QR code out of any ZXing luminance source. Returns the text, or null when no code is found. */
/** What a QR scan found: its text. */
private class QrHit(val text: String) {
    fun isBrush(): Boolean = text.trim().startsWith("previz://brush") || text.trim().startsWith("{")
}

private object QrReader {
    private val hints = mapOf(
        DecodeHintType.POSSIBLE_FORMATS to listOf(BarcodeFormat.QR_CODE),
        DecodeHintType.TRY_HARDER to true
    )

    private fun hitOf(r: com.google.zxing.Result): QrHit {
        return QrHit(r.text ?: "")
    }

    fun read(source: LuminanceSource): QrHit? {
        val bitmap = BinaryBitmap(HybridBinarizer(source))
        val reader = MultiFormatReader().apply { setHints(hints) }
        try {
            return hitOf(reader.decodeWithState(bitmap))
        } catch (e: Exception) {
            // nothing found, or several codes in the picture: try them all and keep the first
        } finally {
            reader.reset()
        }
        return try {
            val all = QRCodeMultiReader().decodeMultiple(BinaryBitmap(HybridBinarizer(source)), hints)
            all.map { hitOf(it) }.let { hits -> hits.firstOrNull { it.isBrush() } ?: hits.firstOrNull() }
        } catch (e: Exception) {
            null
        }
    }

    fun read(bitmap: Bitmap): QrHit? {
        val px = IntArray(bitmap.width * bitmap.height)
        bitmap.getPixels(px, 0, bitmap.width, 0, 0, bitmap.width, bitmap.height)
        return read(RGBLuminanceSource(bitmap.width, bitmap.height, px))
    }
}

@Composable
private fun StrokePreview(b: BrushPreset, modifier: Modifier = Modifier, color: Color = Color.White) {
    Canvas(modifier) {
        val w = size.width
        val h = size.height
        val path = Path().apply {
            moveTo(w * 0.04f, h * 0.62f)
            cubicTo(w * 0.28f, h * 0.2f, w * 0.42f, h * 0.9f, w * 0.62f, h * 0.45f)
            cubicTo(w * 0.74f, h * 0.2f, w * 0.88f, h * 0.35f, w * 0.96f, h * 0.55f)
        }
        val width = (1.6f + b.sizeMul * 2.6f).dp.toPx().coerceAtMost(h * 0.4f)
        drawPath(
            path, color.copy(alpha = (0.35f + b.opacity * 0.65f).coerceAtMost(1f)),
            style = Stroke(width = width, cap = StrokeCap.Round, join = StrokeJoin.Round)
        )
    }
}

@Composable
private fun RoundIcon(icon: androidx.compose.ui.graphics.vector.ImageVector, description: String, size: Dp = 44.dp, onClick: () -> Unit) {
    HoldBox(description,
        Modifier.size(size).clip(CircleShape).background(IconTile).clickable(onClick = onClick),
        contentAlignment = Alignment.Center
    ) { Icon(icon, description, tint = Color.White, modifier = Modifier.size(22.dp)) }
}

@Composable
private fun rememberBrushFileImporter(onImportedAll: (List<BrushPreset>) -> Unit): () -> Unit {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val importer = rememberLauncherForActivityResult(ActivityResultContracts.OpenDocument()) { uri ->
        if (uri != null) scope.launch {
            val text = withContext(Dispatchers.IO) {
                try {
                    context.contentResolver.openInputStream(uri)?.use { input ->
                        val buf = ByteArray(64 * 1024)
                        val n = input.read(buf)
                        if (n > 0) String(buf, 0, n, Charsets.UTF_8) else null
                    }
                } catch (e: Exception) {
                    null
                }
            }
            val outcome = withContext(Dispatchers.IO) {
                val brush = text?.let { BrushCodec.decode(it, "file") }
                if (brush != null) BrushFileImport.Outcome(listOf(brush), null) else BrushFileImport.read(context, uri)
            }
            if (outcome.brushes.isNotEmpty()) onImportedAll(outcome.brushes)
            else Toast.makeText(context, outcome.error ?: "That file is not a brush", Toast.LENGTH_SHORT).show()
        }
    }
    return { importer.launch(arrayOf("*/*")) }
}

/** Which family a brush belongs to in the library, by name. Brushes it does not know (imported ones) fall under Other. */
private val BrushFamilies = listOf(
    "Sketching" to listOf("Pencil HB", "Pencil 2B", "Sketch pencil", "Hard pencil 4H", "Conte crayon"),
    "Inking" to listOf("Ink pen", "Fineliner", "Technical pen", "Gel pen", "Rollerball", "Brush pen", "Calligraphy"),
    "Markers" to listOf("Soft marker", "Felt tip", "Highlighter", "Chisel marker"),
    "Painting" to listOf("Dry brush", "Watercolor wash", "Ink wash", "Block-in"),
    "Airbrushing" to listOf("Airbrush", "Spray paint", "Soft glow", "Shading"),
    "Charcoals" to listOf("Charcoal", "Chalk", "Soft pastel", "Wax crayon")
)
private const val MineFamily = "My brushes"
private const val OtherFamily = "Other"

private fun familyOf(b: BrushPreset): String = BrushFamilies.firstOrNull { b.name in it.second }?.first ?: OtherFamily

private fun familyIcon(name: String) = when (name) {
    MineFamily -> Icons.Filled.Star
    "Sketching" -> Icons.Filled.Edit
    "Inking" -> Icons.Filled.Create
    "Markers" -> Icons.Filled.Brush
    "Painting" -> Icons.Filled.Palette
    "Airbrushing" -> Icons.Filled.BlurOn
    "Charcoals" -> Icons.Filled.Gesture
    else -> Icons.Filled.Collections
}

/** A stroke sample for the brush list. Soft brushes get a feathered edge: the stroke is drawn a few times, wider and fainter. */
@Composable
private fun BrushStrokeArt(b: BrushPreset, modifier: Modifier, color: Color) {
    Canvas(modifier) {
        val w = size.width
        val h = size.height
        val path = Path().apply {
            moveTo(w * 0.05f, h * 0.7f)
            cubicTo(w * 0.3f, h * 0.2f, w * 0.5f, h * 0.95f, w * 0.7f, h * 0.45f)
            cubicTo(w * 0.8f, h * 0.25f, w * 0.9f, h * 0.35f, w * 0.96f, h * 0.4f)
        }
        val core = (1.5f + b.sizeMul * 2.2f).dp.toPx().coerceAtMost(h * 0.55f)
        val base = (0.3f + b.opacity * 0.7f).coerceAtMost(1f)
        val soft = ((1f - b.hardness) * 4f).toInt().coerceIn(0, 4)
        for (i in soft downTo 1) {
            drawPath(path, color.copy(alpha = base * 0.16f), style = Stroke(width = core * (1f + i * 0.35f), cap = StrokeCap.Round, join = StrokeJoin.Round))
        }
        drawPath(path, color.copy(alpha = base), style = Stroke(width = core, cap = StrokeCap.Round, join = StrokeJoin.Round))
    }
}

/**
 * The brush library as one compact floating card: families down the left, the brushes of the family on the right, each with a
 * stroke sample. Size and opacity live in the top bar, so they are not repeated here. Library brushes that are not yours yet
 * are added when tapped. The plus button imports (scan a QR code, open a brush file).
 */
@Composable
fun BrushCard(
    session: DrawSession,
    brushes: List<BrushPreset>,
    selectedId: String,
    onSelect: (BrushPreset) -> Unit,
    onAddFromLibrary: (BrushPreset) -> Unit,
    onImportedAll: (List<BrushPreset>) -> Unit,
    onDelete: (BrushPreset) -> Unit,
    onScan: () -> Unit,
    onClose: () -> Unit,
    /** "brush", "erase" or "smudge": the Erase and Smudge libraries list their own presets and need no import or share actions. */
    kind: String = "brush",
    /** Opens Brush Studio on the brush, eraser or smudge. */
    onStudio: (BrushPreset) -> Unit = {},
    /** Erase or Smudge presets the person made in the Studio (empty for the brush library). */
    toolMine: List<BrushPreset> = emptyList()
) {
    val isBrush = kind == "brush"
    val toolFamilies = BrushLibrary.familiesFor(kind)
    var family by remember(kind) {
        mutableStateOf(
            if (isBrush || toolMine.any { it.id == selectedId }) MineFamily
            else toolFamilies.firstOrNull { f -> f.second.any { it.id == selectedId } }?.first ?: toolFamilies.first().first
        )
    }
    var sharing by remember { mutableStateOf<BrushPreset?>(null) }
    var addMenu by remember { mutableStateOf(false) }
    val pickFile = rememberBrushFileImporter(onImportedAll)
    // Save as file writes the same text a QR code holds, which Import brush file reads back
    val saveContext = LocalContext.current
    val saveScope = rememberCoroutineScope()
    var saving by remember { mutableStateOf<BrushPreset?>(null) }
    val saveFile = rememberLauncherForActivityResult(ActivityResultContracts.CreateDocument("text/plain")) { uri ->
        val b = saving
        if (uri != null && b != null) saveScope.launch {
            val ok = withContext(Dispatchers.IO) {
                try {
                    saveContext.contentResolver.openOutputStream(uri)?.use { it.write(BrushCodec.encode(b).toByteArray(Charsets.UTF_8)) } != null
                } catch (e: Exception) {
                    false
                }
            }
            Toast.makeText(saveContext, if (ok) "Saved ${b.name}" else "Could not save the file", Toast.LENGTH_SHORT).show()
        }
    }
    val current = if (isBrush) brushes.firstOrNull { it.id == selectedId }
        else (toolMine + BrushLibrary.forKind(kind)).firstOrNull { it.id == selectedId }
    val families = if (!isBrush) listOf(MineFamily) + toolFamilies.map { it.first } else buildList {
        add(MineFamily)
        BrushFamilies.forEach { add(it.first) }
        if (brushes.any { familyOf(it) == OtherFamily }) add(OtherFamily)
    }
    val title = when (kind) { "erase" -> "Erase library"; "smudge" -> "Smudge library"; else -> "Brush library" }

    FloatingCard(title, onClose, scroll = false, maxHeight = 360.dp, actions = {
        if (current != null) {
            RoundIcon(Icons.Filled.Tune, "Brush Studio", 34.dp) { onStudio(current) }
            RoundIcon(Icons.Filled.QrCode, "Share as QR", 34.dp) { sharing = current }
            val canRemove = if (isBrush) current.source != "builtin" else current.source != "library"
            if (canRemove) RoundIcon(Icons.Filled.Delete, "Remove brush", 34.dp) { onDelete(current) }
        }
        Box {
            RoundIcon(Icons.Filled.Add, "Add brushes", 34.dp) { addMenu = true }
            ListPopup(addMenu, { addMenu = false }, "Add brushes") {
                ListRow("Scan QR code", leading = { IconLead(Icons.Filled.QrCodeScanner) }) { addMenu = false; onScan() }
                ListDivider()
                ListRow("Import brush file", leading = { IconLead(Icons.Filled.FolderOpen) }) { addMenu = false; pickFile() }
            }
        }
    }) {
        Row(Modifier.fillMaxWidth().height(272.dp), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            Column(Modifier.width(118.dp).fillMaxHeight().verticalScroll(rememberScrollState()), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                families.forEach { f ->
                    val on = f == family
                    Row(
                        Modifier.fillMaxWidth().height(38.dp).clip(RoundedCornerShape(10.dp))
                            .background(if (on) Blue else RowFill).clickable { family = f }.padding(horizontal = 10.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Icon(familyIcon(f), null, tint = if (on) Color.White else Muted, modifier = Modifier.size(16.dp))
                        val label = if (f == MineFamily && !isBrush) (if (kind == "erase") "My erasers" else "My smudges") else f
                        Text(label, fontSize = 12.sp, fontWeight = FontWeight.SemiBold, color = if (on) Color.White else Color(0xFFD0D0D8), maxLines = 1)
                    }
                }
            }
            Column(Modifier.weight(1f).fillMaxHeight().verticalScroll(rememberScrollState()), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                // what the family offers: your brushes in it, then library brushes you have not added yet
                val mine = if (!isBrush) (if (family == MineFamily) toolMine else toolFamilies.firstOrNull { it.first == family }?.second.orEmpty())
                else if (family == MineFamily) brushes else brushes.filter { familyOf(it) == family }
                val more = if (!isBrush || family == MineFamily) emptyList()
                else BrushLibrary.library.filter { lib -> familyOf(lib) == family && brushes.none { it.name == lib.name && it.source == "library" } }
                if (mine.isEmpty() && more.isEmpty()) {
                    Text(
                        if (isBrush) "No brushes here yet. Tap + to scan or import some."
                        else if (family == MineFamily) "Nothing here yet. Pick a preset, tap the sliders icon, then Done to save your own."
                        else "Nothing in this family yet.",
                        fontSize = 12.sp, color = Muted, modifier = Modifier.padding(8.dp))
                }
                (mine.map { it to true } + more.map { it to false }).forEach { (b, owned) ->
                    val selected = owned && b.id == selectedId
                    Box(
                        Modifier.fillMaxWidth().height(52.dp).clip(RoundedCornerShape(10.dp))
                            .background(if (selected) Blue else RowFill)
                            .clickable { if (owned) onSelect(b) else onAddFromLibrary(b) }
                    ) {
                        BrushStrokeArt(b, Modifier.fillMaxSize().padding(start = 10.dp, end = 10.dp, top = 14.dp, bottom = 4.dp),
                            if (selected) Color.White else Color(0xFFC8C8D0))
                        Text(b.name, fontSize = 11.sp, fontWeight = FontWeight.SemiBold, color = if (owned) Color.White else Muted,
                            maxLines = 1, modifier = Modifier.align(Alignment.TopStart).padding(start = 10.dp, top = 5.dp))
                        if (!owned) Icon(Icons.Filled.Add, "Add ${b.name}", tint = Blue, modifier = Modifier.align(Alignment.TopEnd).padding(5.dp).size(16.dp))
                    }
                }
            }
        }
    }

    val target = sharing
    if (target != null) {
        val qr = remember(target.id) { BrushCodec.qrBitmap(BrushCodec.encode(target)) }
        AlertDialog(
            onDismissRequest = { sharing = null },
            containerColor = Surface2,
            title = { Text(target.name) },
            text = {
                Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = Modifier.fillMaxWidth()) {
                    Image(
                        qr.asImageBitmap(), "QR code for ${target.name}",
                        Modifier.size(220.dp).clip(RoundedCornerShape(12.dp)).background(Color.White)
                    )
                    if (target.tipMask != null && target.sv("round_tip", 0f) < 0.5f) {
                        Text("A brush tip from a file can't travel, so the brush arrives without its tip.", fontSize = 12.sp, color = Muted, modifier = Modifier.padding(top = 8.dp))
                    }
                    Text(
                        if (isBrush) "On the other device open the brush panel, tap Scan QR and point the camera here."
                        else "On the other device open the same library, tap +, then Scan QR code and point the camera here.",
                        fontSize = 13.sp, color = Muted, modifier = Modifier.padding(top = 12.dp)
                    )
                }
            },
            confirmButton = { TextButton(onClick = { sharing = null }) { Text("Done", color = Blue) } },
            dismissButton = {
                TextButton(onClick = {
                    saving = target
                    saveFile.launch(target.name.replace(Regex("[^A-Za-z0-9 _-]"), "").trim().ifEmpty { "brush" } + ".txt")
                }) { Text("Save as file", color = Blue) }
            }
        )
    }
}


/** The assets as a card that sits where the Filters card sits, under the top tool bar. */
@Composable
fun AssetsCard(
    inkColor: Int,
    assets: List<File>,
    onPlacePose: (Bitmap) -> Unit,
    onPlaceAsset: (File) -> Unit,
    onDeleteAsset: (File) -> Unit,
    onClose: () -> Unit,
    onBack: (() -> Unit)? = null
) {
    FloatingCard("Assets", onClose, Modifier.width(ToolCardWidth), scroll = false, maxHeight = 400.dp, onBack = onBack) {
        AssetsSection(inkColor, assets, onPlacePose, onPlaceAsset, onDeleteAsset)
    }
}

@Composable
fun BrushScanner(onAdd: (BrushPreset) -> Unit, onClose: () -> Unit) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val lifecycleOwner = remember(context) {
        generateSequence(context) { (it as? android.content.ContextWrapper)?.baseContext }.firstOrNull { it is LifecycleOwner } as LifecycleOwner
    }
    var granted by remember { mutableStateOf(ContextCompat.checkSelfPermission(context, Manifest.permission.CAMERA) == PackageManager.PERMISSION_GRANTED) }
    var denied by remember { mutableStateOf(false) }
    var found by remember { mutableStateOf<BrushPreset?>(null) }
    var flash by remember { mutableStateOf(false) }
    var hasFlash by remember { mutableStateOf(false) }
    var camera by remember { mutableStateOf<Camera?>(null) }
    val scanning = remember { AtomicBoolean(true) }

    val askCamera = rememberPermissionAsk(
        CAMERA_PERMISSION,
        "Allow camera access?",
        "PreViz needs the camera to scan a brush QR code. Nothing is recorded or saved."
    ) { granted = true; denied = false }
    LaunchedEffect(Unit) { if (!granted) askCamera() }
    LaunchedEffect(flash, camera) { camera?.cameraControl?.enableTorch(flash) }

    val gallery = rememberLauncherForActivityResult(ActivityResultContracts.PickVisualMedia()) { uri ->
        if (uri != null) scope.launch {
            val hit = withContext(Dispatchers.IO) {
                try { QrReader.read(Images.fromUri(context, uri, 1600)) } catch (e: Exception) { null }
            }
            val brush = hit?.let { QrBrush.decode(it.text) }
            if (brush != null) {
                scanning.set(false)
                found = brush
            } else {
                Toast.makeText(context, "No PreViz brush QR code found in that image", Toast.LENGTH_SHORT).show()
            }
        }
    }

    Box(Modifier.fillMaxSize()) {
        BackHandler(onBack = onClose)
        Box(Modifier.fillMaxSize().background(Color(0xFF05060C))) {
            if (granted) {
                val executor = remember { Executors.newSingleThreadExecutor() }
                AndroidView(
                    modifier = Modifier.fillMaxSize(),
                    factory = { ctx ->
                        PreviewView(ctx).apply {
                            implementationMode = PreviewView.ImplementationMode.COMPATIBLE
                            scaleType = PreviewView.ScaleType.FILL_CENTER
                            val future = ProcessCameraProvider.getInstance(ctx)
                            future.addListener({
                                val provider = future.get()
                                val preview = Preview.Builder().build().also { it.setSurfaceProvider(surfaceProvider) }
                                val analysis = ImageAnalysis.Builder()
                                    .setBackpressureStrategy(ImageAnalysis.STRATEGY_KEEP_ONLY_LATEST)
                                    .build()
                                analysis.setAnalyzer(executor) { image: ImageProxy ->
                                    try {
                                        if (scanning.get()) {
                                            val plane = image.planes[0]
                                            val buf = plane.buffer
                                            val data = ByteArray(buf.remaining())
                                            buf.get(data)
                                            val source = PlanarYUVLuminanceSource(data, plane.rowStride, image.height, 0, 0, image.width, image.height, false)
                                            val hit = QrReader.read(source)
                                            val brush = hit?.let { QrBrush.decode(it.text) }
                                            if (brush != null && scanning.compareAndSet(true, false)) post { found = brush }
                                        }
                                    } finally {
                                        image.close()
                                    }
                                }
                                try {
                                    provider.unbindAll()
                                    val cam = provider.bindToLifecycle(lifecycleOwner, CameraSelector.DEFAULT_BACK_CAMERA, preview, analysis)
                                    hasFlash = cam.cameraInfo.hasFlashUnit()
                                    camera = cam
                                } catch (e: Exception) {
                                    Toast.makeText(ctx, "Camera not available", Toast.LENGTH_SHORT).show()
                                }
                            }, ContextCompat.getMainExecutor(ctx))
                        }
                    }
                )
                DisposableEffect(Unit) {
                    onDispose {
                        try { ProcessCameraProvider.getInstance(context).get().unbindAll() } catch (e: Exception) { }
                        executor.shutdown()
                    }
                }
            } else if (denied) {
                Text(
                    "Camera access is needed to scan. You can still pick a QR image from the gallery.",
                    color = Muted, fontSize = 14.sp, modifier = Modifier.align(Alignment.Center).padding(horizontal = 48.dp)
                )
            }

            Box(Modifier.fillMaxSize().safeDrawingPadding()) {
                Box(Modifier.align(Alignment.TopStart).padding(12.dp)) { RoundIcon(Icons.Filled.Close, "Close scanner", size = 48.dp, onClick = onClose) }
                Text(
                    "Scan brush QR code", fontSize = 17.sp, fontWeight = FontWeight.Bold, color = Color.White,
                    modifier = Modifier.align(Alignment.TopCenter).padding(top = 24.dp)
                )
                BoxWithConstraints(Modifier.align(Alignment.Center).fillMaxSize()) {
                    val side = if (maxHeight * 0.58f < 300.dp) maxHeight * 0.58f else 300.dp
                    Canvas(Modifier.align(Alignment.Center).size(side)) {
                        val len = size.width * 0.18f
                        val sw = 5.dp.toPx()
                        val c = Blue
                        val s = size.width
                        fun corner(x: Float, y: Float, dx: Float, dy: Float) {
                            drawLine(c, Offset(x, y), Offset(x + dx * len, y), sw, StrokeCap.Round)
                            drawLine(c, Offset(x, y), Offset(x, y + dy * len), sw, StrokeCap.Round)
                        }
                        corner(0f, 0f, 1f, 1f); corner(s, 0f, -1f, 1f); corner(0f, s, 1f, -1f); corner(s, s, -1f, -1f)
                    }
                    Column(Modifier.align(Alignment.CenterStart).padding(start = 24.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                        RoundIcon(Icons.Filled.ImageIcon, "Gallery", size = 56.dp) {
                            gallery.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly))
                        }
                        Text("Gallery", fontSize = 12.sp, color = Muted, modifier = Modifier.padding(top = 6.dp))
                    }
                    if (hasFlash) {
                        Column(Modifier.align(Alignment.CenterEnd).padding(end = 24.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                            Box(
                                Modifier.size(56.dp).clip(CircleShape).background(if (flash) Blue else IconTile).clickable { flash = !flash },
                                contentAlignment = Alignment.Center
                            ) { Icon(Icons.Filled.FlashOn, "Flash", tint = Color.White, modifier = Modifier.size(24.dp)) }
                            Text("Flash", fontSize = 12.sp, color = Muted, modifier = Modifier.padding(top = 6.dp))
                        }
                    }
                }
                val b = found
                if (b != null) {
                    Column(
                        Modifier.align(Alignment.BottomCenter).padding(bottom = 16.dp).fillMaxWidth(0.62f)
                            .clip(RoundedCornerShape(14.dp)).background(Surface1.copy(alpha = 0.95f)).border(1.dp, RowEdge, RoundedCornerShape(14.dp)).padding(14.dp)
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Box(Modifier.size(width = 76.dp, height = 56.dp).clip(RoundedCornerShape(12.dp)).background(Color(0xFF1E1E24)), contentAlignment = Alignment.Center) {
                                StrokePreview(b, Modifier.fillMaxSize().padding(8.dp), Color(0xFFD8D8DE))
                            }
                            Column(Modifier.padding(start = 12.dp)) {
                                Text(b.name, fontSize = 18.sp, fontWeight = FontWeight.Bold, color = Color.White, maxLines = 1)
                                Text("Brush found. Size, opacity and texture included.", fontSize = 12.sp, color = Muted)
                            }
                        }
                        Row(Modifier.padding(top = 12.dp), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                            Box(
                                Modifier.weight(0.8f).clip(RoundedCornerShape(10.dp)).background(SliderTrack)
                                    .clickable { found = null; scanning.set(true) }.padding(vertical = 13.dp),
                                contentAlignment = Alignment.Center
                            ) { Text("Cancel", color = Color.White, fontWeight = FontWeight.Bold, fontSize = 14.sp) }
                            Box(
                                Modifier.weight(1.4f).clip(RoundedCornerShape(10.dp)).background(Blue)
                                    .clickable { onAdd(b) }.padding(vertical = 13.dp),
                                contentAlignment = Alignment.Center
                            ) { Text("Add to my brushes", color = Color.White, fontWeight = FontWeight.Bold, fontSize = 14.sp) }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun AssetsSection(
    inkColor: Int,
    assets: List<File>,
    onPlacePose: (Bitmap) -> Unit,
    onPlaceAsset: (File) -> Unit,
    onDeleteAsset: (File) -> Unit
) {
    // a dark silhouette sits on a light tile, a light one on a dark tile
    val r = ((inkColor shr 16) and 0xFF) / 255f
    val g = ((inkColor shr 8) and 0xFF) / 255f
    val b = (inkColor and 0xFF) / 255f
    val darkTile = (0.299f * r + 0.587f * g + 0.114f * b) > 0.6f
    // the same compact list look as the Shapes and more card: one 44dp row per asset with a small thumbnail
    androidx.compose.foundation.lazy.LazyColumn(
        modifier = Modifier.fillMaxWidth().heightIn(max = 330.dp).clip(RoundedCornerShape(10.dp)).background(Surface3)
    ) {
        columnItems(StickFigures.poses, key = { it.id }) { pose ->
            val thumb = remember(pose.id, inkColor) { StickFigures.render(pose, inkColor, 96).asImageBitmap() }
            AssetRow(thumb, pose.label, darkTile, onClick = { onPlacePose(StickFigures.render(pose, inkColor, 720)) })
        }
        item {
            Text(
                "My assets", fontSize = 11.sp, fontWeight = FontWeight.Bold, color = Muted, letterSpacing = 1.sp,
                modifier = Modifier.fillMaxWidth().background(Color.White.copy(alpha = 0.04f)).padding(horizontal = 12.dp, vertical = 8.dp)
            )
        }
        if (assets.isEmpty()) {
            item {
                Text("Pictures you import are kept here so you can place them again.", fontSize = 12.sp, color = Muted, modifier = Modifier.padding(12.dp))
            }
        }
        columnItems(assets, key = { it.path }) { file ->
            val thumb by produceState<ImageBitmap?>(null, file.path) {
                value = withContext(Dispatchers.IO) { Images.load(file, 96)?.asImageBitmap() }
            }
            AssetRow(thumb, "Picture", false, onClick = { onPlaceAsset(file) }, onDelete = { onDeleteAsset(file) })
        }
    }
}

/** One compact asset row: a small thumbnail, the name and, for imported pictures, a remove button. */
@Composable
private fun AssetRow(image: ImageBitmap?, label: String, darkBackdrop: Boolean, onClick: () -> Unit, onDelete: (() -> Unit)? = null) {
    Column {
        Box(Modifier.fillMaxWidth().height(1.dp).background(Color.White.copy(alpha = 0.06f)))
        Row(
            Modifier.fillMaxWidth().height(46.dp).clickable(onClick = onClick).padding(horizontal = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Box(
                Modifier.size(34.dp).clip(RoundedCornerShape(8.dp)).background(if (darkBackdrop) Color(0xFF2A2A32) else Paper),
                contentAlignment = Alignment.Center
            ) {
                if (image != null) Image(image, label, Modifier.fillMaxSize().padding(3.dp), contentScale = ContentScale.Fit)
            }
            Text(label, fontSize = 13.sp, color = Color(0xFFD6D6DE), maxLines = 1, modifier = Modifier.weight(1f))
            if (onDelete != null) {
                Box(
                    Modifier.size(30.dp).clip(CircleShape).clickable(onClick = onDelete),
                    contentAlignment = Alignment.Center
                ) { Icon(Icons.Filled.Close, "Remove $label", tint = Muted, modifier = Modifier.size(16.dp)) }
            }
        }
    }
}
