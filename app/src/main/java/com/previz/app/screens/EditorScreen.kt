package com.previz.app.screens

import android.net.Uri
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.animation.core.Animatable
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.verticalScroll
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.layout.boundsInRoot
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.graphics.TransformOrigin
import androidx.compose.foundation.gestures.awaitEachGesture
import androidx.compose.foundation.gestures.awaitFirstDown
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.material.icons.automirrored.filled.RotateRight
import android.graphics.Bitmap
import android.widget.Toast
import androidx.activity.compose.BackHandler
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.material.icons.filled.AccountTree
import androidx.compose.material.icons.filled.Build
import androidx.compose.material.icons.filled.CenterFocusStrong
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material.icons.filled.Dashboard
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Fullscreen
import androidx.compose.material.icons.filled.IosShare
import androidx.compose.material.icons.automirrored.filled.MergeType
import androidx.compose.material.icons.filled.Movie
import androidx.compose.material.icons.filled.PlayCircleOutline
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.SwapVert
import androidx.compose.material.icons.filled.Tune
import androidx.compose.material.icons.filled.Add
import androidx.compose.ui.draw.alpha
import androidx.compose.material.icons.filled.AutoFixHigh
import androidx.compose.material.icons.filled.AddCircleOutline
import androidx.compose.material.icons.filled.OpenWith
import androidx.compose.material.icons.filled.ChevronLeft
import androidx.compose.material.icons.filled.DragIndicator
import androidx.compose.material.icons.filled.ChevronRight
import androidx.compose.material.icons.filled.Contrast
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.FormatColorFill
import androidx.compose.material.icons.filled.Save
import androidx.compose.material.icons.filled.SelectAll
import androidx.compose.material.icons.filled.Deselect
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Share
import androidx.compose.material.icons.filled.Transform
import androidx.compose.material.icons.filled.Tv
import androidx.compose.material.icons.filled.WaterDrop
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Menu
import androidx.compose.material.icons.automirrored.filled.Redo
import androidx.compose.material.icons.automirrored.filled.Undo
import androidx.compose.material.icons.filled.Brush as BrushIcon
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Layers
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Videocam
import androidx.compose.material.icons.filled.Flip
import androidx.compose.material.icons.filled.Gesture
import androidx.compose.material.icons.filled.GridOn
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Image as ImageIcon
import androidx.compose.material.icons.filled.Lightbulb
import androidx.compose.material.icons.filled.Mic
import androidx.compose.material.icons.filled.Opacity
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.Switch
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.produceState
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.runtime.snapshotFlow
import kotlinx.coroutines.flow.collectLatest
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.graphics.vector.PathParser
import androidx.compose.material.icons.filled.PhotoCamera
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalContext
import android.content.res.Configuration
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.content.FileProvider
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.io.File
import kotlin.math.roundToInt
import com.previz.app.screens.components.ActionTile
import com.previz.app.screens.components.ActionTiles
import com.previz.app.screens.components.AnimaticChrome
import com.previz.app.datamodel.AppMode
import com.previz.app.datasource.AssetStore
import com.previz.app.screens.components.AssetsCard
import com.previz.app.screens.components.AtcActions
import com.previz.app.screens.components.AtcMenuItem
import com.previz.app.screens.components.AtcMenuSwitch
import com.previz.app.screens.components.AtcMoreCard
import com.previz.app.screens.components.AtcTool
import com.previz.app.screens.components.AtcTour
import com.previz.app.ui.theme.Blue
import com.previz.app.screens.components.BrushCard
import com.previz.app.datasource.BrushPreset
import com.previz.app.screens.components.BrushScanner
import com.previz.app.screens.components.BrushStudio
import com.previz.app.helper.CAMERA_PERMISSION
import com.previz.app.datamodel.CamBox
import com.previz.app.datamodel.CamKey
import com.previz.app.screens.components.ChoiceChip
import com.previz.app.screens.components.ColorDot
import com.previz.app.screens.components.ColorStudioOverlay
import com.previz.app.ui.theme.Danger
import com.previz.app.screens.components.DockBottomClear
import com.previz.app.screens.components.DockEndClear
import com.previz.app.screens.components.DockSheet
import com.previz.app.screens.components.DockSlot
import com.previz.app.datasource.Docker
import com.previz.app.screens.components.DrawCanvas
import com.previz.app.helper.DrawEngine
import com.previz.app.helper.DrawSession
import com.previz.app.screens.components.DrawingSettingsPanel
import com.previz.app.screens.components.EditorTour
import com.previz.app.screens.components.ExpandedTimeline
import com.previz.app.screens.components.EyedropperOverlay
import com.previz.app.screens.components.FillPanel
import com.previz.app.helper.FilterSpec
import com.previz.app.helper.Filters
import com.previz.app.screens.components.FiltersPanel
import com.previz.app.ui.theme.FloatChip
import com.previz.app.screens.components.FloatingCard
import com.previz.app.screens.components.FrameStrip
import com.previz.app.screens.components.FreeOrientation
import com.previz.app.screens.components.GradientPanel
import com.previz.app.screens.components.GridPanel
import com.previz.app.screens.components.HPillSlider
import com.previz.app.screens.components.IconChoice
import com.previz.app.helper.Images
import com.previz.app.screens.components.InlinePlayer
import com.previz.app.screens.components.InspectorPanel
import com.previz.app.screens.components.LassoPanel
import com.previz.app.datamodel.Layer
import com.previz.app.screens.components.LayersTab
import com.previz.app.screens.components.LayoutCanvas
import com.previz.app.screens.components.LightTablePanel
import com.previz.app.ui.theme.LocalStore
import com.previz.app.datamodel.Marker
import com.previz.app.screens.components.MenuDivider
import com.previz.app.screens.components.MenuHandleBar
import com.previz.app.screens.components.MenuItem
import com.previz.app.screens.components.MenuPageHeader
import com.previz.app.ui.theme.MenuRow
import com.previz.app.datamodel.ModeDropdown
import com.previz.app.ui.theme.Muted
import com.previz.app.screens.components.NavigatorCard
import com.previz.app.datasource.PackageIO
import com.previz.app.datamodel.Panel
import com.previz.app.helper.PanelExport
import com.previz.app.screens.components.PerspectivePanel
import com.previz.app.ui.theme.PillBase
import com.previz.app.screens.components.PillRow
import com.previz.app.screens.components.PlaybackCache
import com.previz.app.screens.components.PlusMenu
import com.previz.app.datamodel.Project
import com.previz.app.datasource.ProjectStore
import com.previz.app.datasource.QuickToggles
import com.previz.app.screens.components.RecentColors
import com.previz.app.screens.components.ReferenceCard
import com.previz.app.screens.components.RoundButton
import com.previz.app.ui.theme.ScaleToDevice
import com.previz.app.screens.components.SelectionPanel
import com.previz.app.screens.components.ShapePanel
import com.previz.app.screens.components.SmallButton
import com.previz.app.ui.theme.Surface1
import com.previz.app.screens.components.SymmetryPanel
import com.previz.app.screens.components.TextToolDialog
import com.previz.app.screens.components.ToolButton
import com.previz.app.screens.components.ToolbarTools
import com.previz.app.screens.components.TourCard
import com.previz.app.screens.components.TourSpot
import com.previz.app.helper.TransformOverlay
import com.previz.app.helper.TransformState
import com.previz.app.ui.theme.Workspace0
import com.previz.app.screens.components.appSwitchColors
import com.previz.app.screens.components.compose
import com.previz.app.ui.theme.deviceScale
import com.previz.app.ui.theme.fdp
import com.previz.app.ui.theme.floatLook
import com.previz.app.screens.components.holdToMove
import com.previz.app.ui.theme.mono
import com.previz.app.screens.components.moved
import com.previz.app.datamodel.newId
import com.previz.app.ui.theme.panelSurface
import com.previz.app.screens.components.rememberMove
import com.previz.app.helper.rememberPermissionAsk
import com.previz.app.screens.components.rememberRecState
import com.previz.app.helper.renderTransformed
import com.previz.app.ui.theme.riseIn
import com.previz.app.datamodel.timecode

internal val EraserIcon: ImageVector = ImageVector.Builder(defaultWidth = 24.dp, defaultHeight = 24.dp, viewportWidth = 24f, viewportHeight = 24f).addPath(
    PathParser().parsePathString("M16.24 3.56l4.95 4.94c.78.79.78 2.05 0 2.84L12 20.53a4.008 4.008 0 01-5.66 0L2.81 17c-.78-.79-.78-2.05 0-2.84l10.6-10.6c.79-.78 2.05-.78 2.83 0zM4.22 15.58l3.54 3.53c.78.79 2.04.79 2.83 0l3.53-3.53-4.95-4.95-4.95 4.95z").toNodes(),
    fill = SolidColor(Color.Black)
).build()

private val Swatches = listOf(0xFF2B2A28, 0xFF3F5CFF, 0xFFD64545, 0xFF19B5A5, 0xFFF2B03D, 0xFF9B6DFF, 0xFFFFFFFF, 0xFF000000)

fun flushEngine(vm: AppViewModel, store: ProjectStore, project: Project, panel: Panel, engine: DrawEngine) {
    val dirty = engine.takeDirty()
    if (dirty.isEmpty()) return
    val layers = Images.layersFor(project, panel)
    val tw = 480
    val th = tw * project.frameH / project.frameW
    val thumb = Images.compositeFrom(layers, engine.bitmaps, tw, th, false)
    val projectId = project.id
    val panelId = panel.id
    vm.viewModelScope.launch(Dispatchers.IO) {
        val files = dirty.mapValues { store.saveBitmap(it.value) }
        val name = store.saveBitmap(thumb)
        withContext(Dispatchers.Main) { vm.applyLayerFiles(projectId, panelId, files, name) }
    }
}

/** The settings card grows with the screen only a little, so it stays a compact card on a tablet. */
private const val MoreCardMaxScale = 1.08f

@Composable
fun EditorScreen(
    projectId: String,
    initialPanel: String,
    vm: AppViewModel,
    onHome: () -> Unit,
    onExport: () -> Unit,
    onAnimatic: (Boolean) -> Unit,
    onStructure: () -> Unit
) {
    val projects by vm.projects.collectAsState()
    val ws by vm.workspace.collectAsState()
    val appMode by vm.appMode.collectAsState()
    val atc = appMode == AppMode.ANIMATIC
    val tourSteps = if (atc) AtcTour else EditorTour
    val project = projects.firstOrNull { it.id == projectId }
    if (project == null) {
        LaunchedEffect(Unit) { onHome() }
        return
    }
    FreeOrientation()
    if (project.panels.isEmpty()) {
        LaunchedEffect(project.id) { vm.addPanel(project.id) }
        Box(Modifier.fillMaxSize().background(Workspace0))
        return
    }
    val context = LocalContext.current
    val store = LocalStore.current
    val scope = rememberCoroutineScope()
    var panelId by rememberSaveable { mutableStateOf(initialPanel) }
    val index = project.panels.indexOfFirst { it.id == panelId }.let { if (it < 0) 0 else it }
    val panel = project.panels[index]
    LaunchedEffect(project.id, panel.id) { vm.recordSession(project.id, panel.id) }
    val engine = remember(panel.id, project.frameW, project.frameH) {
        DrawEngine(store, project.frameW, project.frameH).also { it.onRecord = { vm.noteDraw() }; it.onDrop = { vm.dropDraw() } }
    }
    val session = remember {
        DrawSession(engine).also {
            it.brush = vm.brushStore.selected()
            it.eraseBrush = vm.brushStore.selectedTool("erase")
            it.smudgeBrush = vm.brushStore.selectedTool("smudge")
            it.stabilizer = vm.settingsStore.loadStabilizer()
            it.applyDrawingPrefs(vm.settingsStore.loadDrawing())
        }
    }
    LaunchedEffect(session) { snapshotFlow { session.stabilizer }.collect { vm.settingsStore.saveStabilizer(it) } }
    LaunchedEffect(session) { snapshotFlow { session.drawingPrefs() }.collect { vm.settingsStore.saveDrawing(it) } }
    SideEffect {
        if (session.engine !== engine) {
            session.engine = engine
            session.resetView()
            session.resetVps()
        }
    }
    val layers = Images.layersFor(project, panel)
    val layerKey = layers.joinToString(",") { it.id }
    LaunchedEffect(panel.id, layerKey) {
        engine.load(layers)
        if (layers.none { it.id == session.activeLayer }) session.activeLayer = panel.layers.first().id
    }
    val latestProject by rememberUpdatedState(project)
    val latestPanel by rememberUpdatedState(panel)
    val latestEngine by rememberUpdatedState(engine)
    LaunchedEffect(engine) {
        snapshotFlow { engine.version }.collectLatest {
            delay(1500)
            flushEngine(vm, store, latestProject, latestPanel, latestEngine)
        }
    }
    DisposableEffect(engine) {
        onDispose { flushEngine(vm, store, latestProject, latestPanel, engine) }
    }


    var mode by rememberSaveable { mutableStateOf("Draw") }
    var expanded by rememberSaveable { mutableStateOf(false) }
    var timelineDp by rememberSaveable { mutableStateOf(320f) }
    var ripple by rememberSaveable { mutableStateOf(true) }
    var snap by rememberSaveable { mutableStateOf(true) }
    var zen by remember { mutableStateOf(false) }
    var sheetOpen by remember { mutableStateOf(ws.pinned.contains(Docker.LAYERS)) }
    val rec = rememberRecState(project, index, vm)
    var moreOpen by remember { mutableStateOf(false) }
    // phone Animatic: the More tools list. Cards opened from it get a Back arrow that returns to it.
    var atcToolsOpen by rememberSaveable { mutableStateOf(false) }
    var modeOpen by remember { mutableStateOf(false) }
    var importOpen by remember { mutableStateOf(false) }
    var colorOpen by remember { mutableStateOf(false) }
    // where the colour dot sits on screen: the colour picker grows out of it and folds back into it
    var colorAnchor by remember { mutableStateOf(androidx.compose.ui.geometry.Offset.Zero) }
    var editing by remember { mutableStateOf(0) }
    var recording by remember { mutableStateOf(false) }
    var live by remember { mutableStateOf(CamBox()) }
    val keys = remember { mutableStateListOf<CamKey>() }
    var transform by remember { mutableStateOf<TransformState?>(null) }
    var tourStep by remember { mutableStateOf(if (vm.settingsStore.editorTourSeen()) -1 else 0) }
    val tourId = tourSteps.getOrNull(tourStep)?.id ?: ""
    var reordering by remember { mutableStateOf(false) }
    var brushesOpen by remember { mutableStateOf(false) }
    var scanOpen by remember { mutableStateOf(false) }
    /** The brush open in Brush Studio, if any. */
    var studioBrush by remember { mutableStateOf<BrushPreset?>(null) }
    var brushList by remember { mutableStateOf(vm.brushStore.loadAll()) }
    /** The Erase and Smudge presets made in Brush Studio. */
    var toolList by remember { mutableStateOf(vm.brushStore.loadTools()) }
    var brushId by remember { mutableStateOf(vm.brushStore.selectedId()) }
    var panelKind by remember { mutableStateOf("") }
    var shareOpen by remember { mutableStateOf(false) }
    var textOpen by remember { mutableStateOf(false) }
    // the small size and opacity card that opens when the brush is tapped again in Animation mode
    var brushQuick by remember { mutableStateOf(false) }
    // picking a color from the picture
    var eyedrop by remember { mutableStateOf(false) }
    // the audio clip picked on the Animatic timeline, so Delete clip can find it
    var audioSel by remember { mutableStateOf<String?>(null) }
    var filterBusy by remember { mutableStateOf(false) }
    var refImage by remember { mutableStateOf<ImageBitmap?>(null) }
    var hidden by remember { mutableStateOf(vm.settingsStore.hiddenTools()) }
    var navigatorOpen by remember { mutableStateOf(false) }
    val navMove = rememberMove()
    val refMove = rememberMove()
    val assetStore = remember { AssetStore(context) }
    var assetList by remember { mutableStateOf(assetStore.list()) }
    val moveLeft = rememberMove()
    val moveRight = rememberMove()
    val moveRail = rememberMove()
    val moveMic = rememberMove()
    var assetsOpen by remember { mutableStateOf(false) }
    var drawingOpen by remember { mutableStateOf(false) }
    // pages of the settings menu: "main", "workspace" or "panel"
    var menuPage by remember { mutableStateOf("main") }
    /** True while the open tool card was reached from the Shapes and more list, so it shows a Back arrow. */
    var fromPlus by remember { mutableStateOf(false) }
    // "" is closed. "main" lists the panel actions.
    var panelMenu by remember { mutableStateOf("") }
    var loopPlay by rememberSaveable { mutableStateOf(false) }
    // inline playback of the whole timeline, and the select mode that edits several panels at once
    var playing by remember { mutableStateOf(false) }
    val playPos = remember { mutableFloatStateOf(0f) }
    var multi by remember { mutableStateOf(false) }
    var picked by remember { mutableStateOf(setOf<String>()) }
    fun show(id: String) = id !in hidden

    fun resetFloating() {
        moveLeft.reset()
        moveRight.reset()
        moveRail.reset()
        moveMic.reset()
    }

    fun toast(message: String) = Toast.makeText(context, message, Toast.LENGTH_SHORT).show()

    /** Runs [block] unless a transform is open. Only Apply, Reset, the mode chips and Back work during a transform. */
    fun act(block: () -> Unit) {
        if (transform == null) block()
    }

    // Applies the editor defaults of the current mode whenever it changes (and once when the editor opens)
    LaunchedEffect(appMode) {
        hidden = vm.settingsStore.hiddenTools()
        appMode.onion?.let { session.onionOn = it }
        appMode.loop?.let { loopPlay = it }
        appMode.expandTimeline?.let { expanded = it }
        session.onionAnim = false
        session.onionBefore = 1
        session.onionAfter = 1
        brushQuick = false
    }

    /** Adds a panel after [after] and returns its id. */
    fun addPanelInMode(after: Int?): String = vm.addPanel(project.id, null, after)

    fun endTour() {
        tourStep = -1
        vm.settingsStore.setEditorTourSeen(true)
    }

    fun select(i: Int) {
        if (transform != null || i < 0 || i > project.panels.lastIndex || i == index) return
        flushEngine(vm, store, project, panel, engine)
        panelId = project.panels[i].id
    }

    /** Stops inline playback and selects the panel the playhead stopped on. */
    fun stopPlay() {
        if (!playing) return
        playing = false
        val i = project.starts.indexOfLast { it <= playPos.floatValue }.coerceIn(0, project.panels.lastIndex)
        select(i)
    }

    /** Plays the whole timeline from the first frame, right here over the canvas. */
    fun togglePlay() {
        if (playing) {
            stopPlay()
            return
        }
        act {
            flushEngine(vm, store, project, panel, engine)
            playPos.floatValue = 0f
            playing = true
        }
    }

    fun toggleMulti(first: String? = null) {
        if (multi) {
            multi = false
            picked = emptySet()
        } else {
            act {
                val at = if (playing) project.panels[project.starts.indexOfLast { it <= playPos.floatValue }.coerceIn(0, project.panels.lastIndex)].id else panel.id
                stopPlay()
                multi = true
                picked = setOf(first ?: at)
            }
        }
    }

    fun togglePick(i: Int) {
        val id = project.panels.getOrNull(i)?.id ?: return
        picked = if (id in picked) picked - id else picked + id
    }

    /** Lifts the drawing on the active layer (or just a selected region) into a floating transform. */
    fun beginTransform(region: android.graphics.Rect?) {
        if (transform != null) return
        val layer = Images.layersFor(project, panel).firstOrNull { it.id == session.activeLayer }
        if (layer == null || !layer.visible) {
            toast("Pick a visible layer first")
            return
        }
        val lifted = engine.lift(layer.id, region)
        if (lifted == null) {
            toast(if (region == null) "Nothing to transform on this layer" else "Nothing selected on this layer")
            return
        }
        mode = "Draw"
        transform = TransformState(lifted.bitmap, lifted.rect, layer.id)
    }

    /** Starts a transform for an imported picture, centred in the frame at about 70 percent of its size. */
    fun beginImport(bmp: Bitmap) {
        val fw = engine.w.toFloat()
        val fh = engine.h.toFloat()
        val s = minOf(fw * 0.7f / bmp.width, fh * 0.7f / bmp.height)
        val dw = (bmp.width * s).toInt().coerceAtLeast(8)
        val dh = (bmp.height * s).toInt().coerceAtLeast(8)
        val left = ((fw - dw) / 2f).toInt()
        val top = ((fh - dh) / 2f).toInt()
        mode = "Draw"
        transform = TransformState(bmp, android.graphics.Rect(left, top, left + dw, top + dh), null)
    }

    fun confirmTransform() {
        val t = transform ?: return
        transform = null
        if (t.layerId != null) {
            engine.place(t.layerId) { c -> renderTransformed(c, t.source, t.pts, t.mode) }
        } else {
            val layer = Layer(name = "Photo")
            val out = Bitmap.createBitmap(engine.w, engine.h, Bitmap.Config.ARGB_8888)
            renderTransformed(android.graphics.Canvas(out), t.source, t.pts, t.mode)
            engine.putImage(layer.id, out)
            vm.mutatePanel(project.id, panel.id) { it.copy(layers = it.layers + layer) }
            session.activeLayer = layer.id
        }
    }

    fun cancelTransform() {
        val t = transform ?: return
        transform = null
        if (t.layerId != null) engine.cancelLift()
    }

    /**
     * Like [act], but for choosing a tool: an open transform is applied first and the tool then switches in the same tap,
     * instead of the tap being ignored until Apply is pressed.
     */
    fun actTool(block: () -> Unit) {
        if (transform != null) confirmTransform()
        block()
    }

    BackHandler(enabled = transform != null) { cancelTransform() }
    BackHandler(enabled = moreOpen) { if (menuPage != "main") menuPage = "main" else moreOpen = false }
    BackHandler(enabled = drawingOpen && !moreOpen) { drawingOpen = false }

    val picker = rememberLauncherForActivityResult(ActivityResultContracts.PickVisualMedia()) { uri: Uri? ->
        if (uri != null) scope.launch {
            val b = withContext(Dispatchers.IO) { Images.fromUri(context, uri, 1600) }
            beginImport(b)
        }
    }
    // kept as a saved path so the capture survives the app being recreated while the camera app is open
    var cameraPath by rememberSaveable { mutableStateOf<String?>(null) }
    val camera = rememberLauncherForActivityResult(ActivityResultContracts.TakePicture()) { ok: Boolean ->
        val f = cameraPath?.let { File(it) }
        if (ok && f != null && f.exists() && f.length() > 0) scope.launch {
            val b = try { withContext(Dispatchers.IO) { Images.fromFile(f, 1600) } } catch (e: Throwable) { null }
            if (b != null) beginImport(b) else toast("Couldn't read the photo")
        }
    }

    fun launchCamera() {
        try {
            val dir = File(context.cacheDir, "camera").apply { mkdirs() }
            val f = File(dir, newId() + ".jpg")
            cameraPath = f.absolutePath
            camera.launch(FileProvider.getUriForFile(context, context.packageName + ".fileprovider", f))
        } catch (e: Exception) {
            toast("No camera app available")
        }
    }

    val askCamera = rememberPermissionAsk(
        CAMERA_PERMISSION,
        "Allow camera access?",
        "PreViz needs the camera to take a photo and bring it into your panel. The photo stays on your device."
    ) { launchCamera() }

    val refPicker = rememberLauncherForActivityResult(ActivityResultContracts.PickVisualMedia()) { uri: Uri? ->
        if (uri != null) scope.launch {
            val b = try { withContext(Dispatchers.IO) { Images.fromUri(context, uri, 1200) } } catch (e: Throwable) { null }
            if (b != null) refImage = b.asImageBitmap() else toast("Couldn't open that picture")
        }
    }

    /**
     * The docked color picker gives way to whatever tool is tapped, so the tool's own card shows straight away instead of
     * hiding behind the picker until the button is pressed a second time. Returns true when the picker was open.
     */
    fun closeColor(): Boolean {
        if (!colorOpen) return false
        RecentColors.add(session.color)
        colorOpen = false
        return true
    }

    /** Clears every card that shares the dock slot, so the one about to open is never hidden behind (or drawn over) another. */
    fun clearDockCards() {
        fromPlus = false
        panelKind = ""
        brushesOpen = false
        brushQuick = false
        assetsOpen = false
    }

    /** The color picker takes the dock slot, so any tool card gives way to it. */
    fun openColor() {
        clearDockCards()
        moreOpen = false
        atcToolsOpen = false
        colorOpen = true
    }

    /** Like every tool button: tap Color to open its card, tap it again to close it (the picked color is kept in Recents). */
    fun toggleColor() {
        if (!closeColor()) openColor()
    }

    /** Selects [tool] (when not null) and opens or closes its settings panel. */
    fun openPanelTool(tool: Int?, kind: String) = actTool {
        fromPlus = false
        val hadColor = closeColor()
        if (hadColor) panelKind = ""
        moreOpen = false
        atcToolsOpen = false
        brushesOpen = false
        assetsOpen = false
        if (mode == "Layout") {
            mode = "Draw"
            sheetOpen = false
        }
        if (tool != null) {
            val same = session.tool == tool
            session.tool = tool
            session.polyPts.clear()
            panelKind = if (same && panelKind == kind) "" else kind
        } else {
            panelKind = if (panelKind == kind) "" else kind
        }
    }

    fun plusPick(id: String) {
        closeColor()
        // Navigator and Reference float on their own, so they leave the open tool card alone
        if (id != "navigator" && id != "reference") clearDockCards()
        when (id) {
            "assets" -> act { assetsOpen = true }
            "reference" -> refPicker.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly))
            "navigator" -> act { mode = "Draw"; navigatorOpen = !navigatorOpen }
            "shape" -> openPanelTool(7, "shape")
            "symmetry" -> openPanelTool(null, "symmetry")
            "grid" -> openPanelTool(null, "grid")
            "text" -> act { textOpen = true }
            "gradient" -> openPanelTool(8, "gradient")
            "light" -> openPanelTool(null, "light")
        }
        // tools opened from the Shapes and more list get a Back arrow that returns to that list
        fromPlus = id in setOf("shape", "symmetry", "grid", "gradient", "light", "assets")
    }

    /** Back from a tool that was opened out of Shapes and more: closes it and shows the list again. */
    fun backToPlus() {
        clearDockCards()
        panelKind = "plus"
    }

    /** Phone Animatic: Back from a card opened out of the More tools list closes the card and shows that list again. */
    fun backToMore() {
        clearDockCards()
        atcToolsOpen = true
    }

    /** Opens or closes the More tools list. Opening it clears any open card and the color picker, so the two never sit on top of each other. */
    fun setMoreTools(open: Boolean) {
        if (open) {
            closeColor()
            clearDockCards()
        }
        atcToolsOpen = open
    }

    fun runFilter(spec: FilterSpec, a: Float, b: Float) {
        val layer = Images.layersFor(project, panel).firstOrNull { it.id == session.activeLayer }
        if (layer == null || !layer.visible) {
            toast("Pick a visible layer first")
            return
        }
        val eng = engine
        val src = eng.layerCopy(layer.id) ?: return
        filterBusy = true
        scope.launch {
            val out = try { withContext(Dispatchers.Default) { Filters.apply(spec, src, a, b) } } catch (e: Throwable) { null }
            filterBusy = false
            if (out != null) eng.replaceLayer(layer.id, out) else toast("That filter couldn't run")
        }
    }

    fun exportPanel(format: String, share: Boolean) = act {
        flushEngine(vm, store, project, panel, engine)
        val merged = Images.compositeFrom(layers.filter { !it.draft }, engine.bitmaps, engine.w, engine.h, false)
        val number = index + 1
        val jpeg = format == "jpg"
        val mime = if (jpeg) "image/jpeg" else "image/png"
        scope.launch {
            try {
                val file = withContext(Dispatchers.IO) {
                    val dir = File(context.cacheDir, "share").apply { mkdirs() }
                    File(dir, "previz-panel-$number.$format").also { PanelExport.writeFlat(it, merged, jpeg) }
                }
                if (share) {
                    PanelExport.share(context, file, mime, "Share panel")
                } else {
                    val uri = withContext(Dispatchers.IO) { PanelExport.saveToPictures(context, file, mime) }
                    toast(if (uri != null) "Saved to Pictures/PreViz" else "Couldn't save the image")
                }
            } catch (e: Exception) {
                toast("Export failed")
            }
        }
    }

    fun sharePdf() = act {
        flushEngine(vm, store, project, panel, engine)
        val list = layers.filter { !it.draft }
        if (list.isEmpty()) {
            toast("Nothing to export")
        } else {
            val flat = Images.compositeFrom(list, engine.bitmaps, engine.w, engine.h, false)
            val number = index + 1
            scope.launch {
                try {
                    val file = withContext(Dispatchers.IO) {
                        val dir = File(context.cacheDir, "share").apply { mkdirs() }
                        File(dir, "previz-panel-$number.pdf").also { PanelExport.writePdf(it, flat) }
                    }
                    PanelExport.share(context, file, "application/pdf", "Share PDF")
                } catch (e: Throwable) {
                    toast("PDF export failed")
                }
            }
        }
    }

    fun shareProjectFile() = act {
        flushEngine(vm, store, project, panel, engine)
        val id = project.id
        scope.launch {
            try {
                kotlinx.coroutines.delay(800) // let the save finish so the package has your latest drawing
                val file = withContext(Dispatchers.IO) {
                    val latest = vm.projects.value.firstOrNull { it.id == id } ?: project
                    PackageIO.export(context, store, latest, true)
                }
                PanelExport.share(context, file, "application/octet-stream", "Share project")
            } catch (e: Throwable) {
                toast("Project export failed")
            }
        }
    }


    fun pickTool(tool: Int) = actTool {
        closeColor()
        moreOpen = false
        // changing tool closes the library; picking the brush while on the brush keeps it as it was
        if (tool != 0 || session.tool != 0) brushesOpen = false
        session.tool = tool
        session.panMode = false
        session.polyPts.clear()
        // whatever tool card was open gives way to the tool just chosen, so there is nothing to close first
        panelKind = ""
        assetsOpen = false
        brushQuick = false
        if (mode == "Layout") {
            mode = "Draw"
            sheetOpen = false
        }
    }

    /** Eraser and Smudge work like the brush: the first tap picks the tool, tapping it again opens its own library. */
    fun tapTool(tool: Int) {
        if (mode == "Draw" && session.tool == tool && transform == null) {
            actTool {
                val hadColor = closeColor()
                panelKind = ""
                brushQuick = false
                brushesOpen = hadColor || !brushesOpen
            }
        } else pickTool(tool)
    }

    fun mergeToNext() {
        flushEngine(vm, store, project, panel, engine)
        val merged = engine.mergedVisible(layers.filter { !it.draft })
        val sourceId = panel.id
        val targetId = project.panels.getOrNull(index + 1)?.id ?: vm.addPanel(project.id, null, index)
        scope.launch {
            val file = withContext(Dispatchers.IO) { store.saveBitmap(merged) }
            vm.mutatePanel(project.id, targetId) { it.copy(layers = it.layers + Layer(name = "Merged", file = file)) }
            panelId = targetId
            // the two frames become one: the frame that was merged is removed
            if (sourceId != targetId) vm.deletePanel(project.id, sourceId)
        }
    }

    LaunchedEffect(recording) {
        if (recording) {
            val t0 = System.currentTimeMillis()
            val limit = panel.frames.toFloat() / project.fps
            keys.clear()
            while (recording) {
                val t = (System.currentTimeMillis() - t0) / 1000f
                keys.add(CamKey(t, live))
                if (t >= limit) recording = false
                delay(50)
            }
            val saved = keys.toList()
            vm.mutatePanel(project.id, panel.id) { it.copy(camKeys = saved, camMove = if (it.camMove == "None") "Pan" else it.camMove) }
        }
    }

    val prevImg by produceState<ImageBitmap?>(null, project.panels.getOrNull(index - 1)?.thumb) {
        val n = project.panels.getOrNull(index - 1)?.thumb
        value = if (n == null) null else withContext(Dispatchers.IO) { Images.load(store.imageFile(n), 480)?.asImageBitmap() }
    }
    val nextImg by produceState<ImageBitmap?>(null, project.panels.getOrNull(index + 1)?.thumb) {
        val n = project.panels.getOrNull(index + 1)?.thumb
        value = if (n == null) null else withContext(Dispatchers.IO) { Images.load(store.imageFile(n), 480)?.asImageBitmap() }
    }

    // Two-frames-away onion pictures belonged to Animation mode, which is not reachable; the panels still take them.
    val prev2Img: ImageBitmap? = null
    val next2Img: ImageBitmap? = null

    // Get the playback pictures ready while you work, so Play starts at once.
    val warmKey = project.panels.joinToString(",") { p -> p.id + p.layers.joinToString("") { l -> l.file ?: "" } }
    LaunchedEffect(warmKey, project.id) {
        kotlinx.coroutines.delay(1200)
        PlaybackCache.warm(store, project)
    }

    val toolsOn = ws.enabled.contains(Docker.TOOLS)
    val atcOn = atc && !zen && toolsOn
    // Animatic mode draws its own chrome, so the old toolbar, sliders and strip stay away
    val ownChrome = atcOn
    val stripOn = ws.enabled.contains(Docker.TIMELINE)
    val showSheetTabs = ws.enabled.contains(Docker.LAYERS)
    val showSheet = !zen && sheetOpen && (if (atcOn) mode == "Draw" && showSheetTabs else (mode == "Layout" || showSheetTabs) && !ownChrome)
    val anyFloating = moveLeft.dragging || moveRight.dragging || moveRail.dragging || moveMic.dragging

    val portrait = LocalConfiguration.current.orientation == Configuration.ORIENTATION_PORTRAIT
    // phones that are narrow in landscape get the same two row top bar as portrait, so the ten tool buttons are never squeezed
    val twoRows = portrait || LocalConfiguration.current.screenWidthDp < 720

    @Composable
    fun ShareMenu() {
        DropdownMenu(expanded = shareOpen, onDismissRequest = { shareOpen = false }) {
            DropdownMenuItem(text = { Text("Export JPEG") }, onClick = { shareOpen = false; exportPanel("jpg", false) })
            DropdownMenuItem(text = { Text("Export PNG") }, onClick = { shareOpen = false; exportPanel("png", false) })
            DropdownMenuItem(text = { Text("Share JPEG") }, onClick = { shareOpen = false; exportPanel("jpg", true) })
            DropdownMenuItem(text = { Text("Share PNG") }, onClick = { shareOpen = false; exportPanel("png", true) })
            DropdownMenuItem(text = { Text("Share PDF") }, onClick = { shareOpen = false; sharePdf() })
            DropdownMenuItem(text = { Text("Share project (.PVF)") }, onClick = { shareOpen = false; shareProjectFile() })
        }
    }

    /** Switches one of the panels of Animation or Animatic mode on or off. They are remembered like the hidden tools. */
    fun toggleUi(id: String) {
        val h = if (id in hidden) hidden - id else hidden + id
        hidden = h
        vm.settingsStore.setHiddenTools(h)
    }

    /** The same switch as Workspace, Panel strip. */
    fun toggleTimeline() {
        val e = if (ws.enabled.contains(Docker.TIMELINE)) ws.enabled - Docker.TIMELINE else ws.enabled + Docker.TIMELINE
        vm.setWorkspace(ws.copy(enabled = e, pinned = ws.pinned.intersect(e), preset = "Custom"))
    }

    @Composable
    fun LeftPill(modifier: Modifier = Modifier, docked: Boolean = false) {
        PillRow(
            if (docked) modifier else modifier.moved(moveLeft).floatLook(moveLeft).holdToMove(moveLeft),
            ring = tourId == "toolbar", scroll = twoRows && !docked, float = if (docked) null else moveLeft
        ) {
            ToolButton(Icons.Filled.Save, "Save") {
                act {
                    flushEngine(vm, store, project, panel, engine)
                    toast("Saved")
                }
            }
            if (show("share") && !docked) {
                Box {
                    ToolButton(Icons.Filled.Share, "Share and export", shareOpen) { act { shareOpen = true } }
                    ShareMenu()
                }
            }
            if (show("filters")) ToolButton(Icons.Filled.AutoFixHigh, "Filters", panelKind == "filters") { openPanelTool(null, "filters") }
            if (show("plus")) ToolButton(Icons.Filled.AddCircleOutline, "More tools", panelKind == "plus") { openPanelTool(null, "plus") }
            if (show("import")) {
                Box {
                    ToolButton(Icons.Filled.ImageIcon, "Import image") { act { importOpen = true } }
                    DropdownMenu(expanded = importOpen, onDismissRequest = { importOpen = false }) {
                        DropdownMenuItem(text = { Text("From gallery") }, onClick = {
                            importOpen = false
                            picker.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly))
                        })
                        DropdownMenuItem(text = { Text("Take photo") }, onClick = { importOpen = false; askCamera() })
                    }
                }
            }
            if (show("fill")) ToolButton(Icons.Filled.FormatColorFill, "Fill", mode == "Draw" && session.tool == 3) { openPanelTool(3, "fill") }
            if (ws.enabled.contains(Docker.PERSPECTIVE) && show("guides")) {
                // opens the perspective grid in its own floating panel; tap again to close it
                ToolButton(Icons.Filled.GridOn, "Perspective grid", panelKind == "persp" || session.perspOn) {
                    openPanelTool(null, "persp")
                }
            }
            if (show("transform")) ToolButton(Icons.Filled.Transform, "Transform", transform != null) {
                if (transform != null) confirmTransform() else beginTransform(null)
            }
            if (show("selection")) ToolButton(Icons.Filled.SelectAll, "Selection", mode == "Draw" && session.tool == 6) { openPanelTool(6, "selection") }
            if (show("move")) ToolButton(Icons.Filled.OpenWith, "Move area", mode == "Draw" && session.tool == 4) { pickTool(4) }
            if (show("lasso")) ToolButton(Icons.Filled.Gesture, "Lasso fill and erase", mode == "Draw" && session.tool == 2) { openPanelTool(2, "lasso") }
            if (show("smudge")) ToolButton(Icons.Filled.WaterDrop, "Smudge", mode == "Draw" && session.tool == 5) { tapTool(5) }
            if (show("camera") && !docked) ToolButton(Icons.Filled.Videocam, "Camera and shot", mode == "Layout") {
                act {
                    mode = if (mode == "Draw") "Layout" else "Draw"
                    sheetOpen = mode == "Layout"
                }
            }
        }
    }

    @Composable
    fun RightPill(modifier: Modifier = Modifier, docked: Boolean = false) {
        PillRow(
            if (docked) modifier else modifier.moved(moveRight).floatLook(moveRight).holdToMove(moveRight),
            float = if (docked) null else moveRight
        ) {
            ToolButton(Icons.Filled.BrushIcon, "Brush", mode == "Draw" && session.tool == 0, ring = tourId == "brush") {
                // first tap picks the brush, tapping it again opens the Brushes panel
                if (mode == "Draw" && session.tool == 0 && transform == null) { panelKind = ""; brushesOpen = true } else pickTool(0)
            }
            ToolButton(EraserIcon, "Eraser", mode == "Draw" && session.tool == 1, ring = tourId == "eraser") { tapTool(1) }
            ToolButton(Icons.Filled.Layers, "Layers", sheetOpen && mode == "Draw", ring = tourId == "layers") {
                act {
                    mode = "Draw"
                    sheetOpen = !sheetOpen
                }
            }
            Box {
                ColorDot(
                    session.color, ring = tourId == "color",
                    modifier = Modifier.onGloballyPositioned { colorAnchor = it.boundsInRoot().center }
                ) { act { toggleColor() } }
            }
        }
    }

    @Composable
    fun TitleBlock(modifier: Modifier, align: Alignment.Horizontal) {
        Column(modifier.padding(horizontal = 6.dp), horizontalAlignment = align) {
            Text("Panel ${index + 1} of ${project.panels.size}", fontSize = 13.sp, fontWeight = FontWeight.Bold, maxLines = 1)
            Text(
                timecode(project.starts[index], project.fps) + " · " + panel.scene + " / " + panel.shot,
                fontSize = 10.sp, color = Muted, maxLines = 1
            )
        }
    }

    @Composable
    fun ModeMenuButton() {
        Box {
            RoundButton(appMode.icon, "Mode: ${appMode.label}", highlighted = modeOpen) { act { modeOpen = true } }
            ModeDropdown(appMode, modeOpen, { modeOpen = false }) { m ->
                modeOpen = false
                if (m != appMode) {
                    vm.setMode(m)
                    toast("${m.label} mode")
                }
            }
        }
    }

    @Composable
    fun MoreMenu() {
        RoundButton(Icons.Filled.Menu, "More", highlighted = moreOpen) { act { moreOpen = !moreOpen } }
    }

    /**
     * The settings menu as a floating card: a clean list of icon rows. Workspace and panel actions open as sub pages.
     * It is capped to the screen height and scrolls, so nothing is cut off.
     */
    @Composable
    fun MoreCard(modifier: Modifier = Modifier) {
        val shape = RoundedCornerShape(24.dp)
        val cfg = LocalConfiguration.current
        // MoreCard is drawn inside ScaleToDevice, so its sizes are in device scaled dp
        val sc = deviceScale().coerceAtMost(MoreCardMaxScale)
        val maxH = ((cfg.screenHeightDp - 70) / sc).dp
        val cardW = minOf(290f, (cfg.screenWidthDp - 16) / sc).dp
        fun close(action: () -> Unit) {
            moreOpen = false
            menuPage = "main"
            action()
        }
        if (atc) {
            AtcMoreCard(
                page = menuPage,
                onPage = { menuPage = it },
                onClose = { moreOpen = false; menuPage = "main" },
                viewTiles = listOf(
                    AtcMenuItem(Icons.Filled.Flip, "Flip H") { close { session.flip = !session.flip } },
                    AtcMenuItem(Icons.Filled.SwapVert, "Flip V") { close { session.flipVertical() } },
                    AtcMenuItem(Icons.Filled.CenterFocusStrong, "Reset") { close { session.resetView() } },
                    AtcMenuItem(Icons.Filled.Fullscreen, "Zen") { close { zen = true } }
                ),
                onionOn = session.onionOn,
                onOnion = { session.onionOn = !session.onionOn },
                pressureOn = session.pressure,
                onPressure = { session.pressure = !session.pressure },
                onDrawingSettings = { close { drawingOpen = true } },
                projectItems = listOf(
                    AtcMenuItem(Icons.Filled.Save, "Save") {
                        close {
                            flushEngine(vm, store, project, panel, engine)
                            toast("Saved")
                        }
                    },
                    AtcMenuItem(Icons.Filled.AccountTree, "Project structure") {
                        close {
                            flushEngine(vm, store, project, panel, engine)
                            onStructure()
                        }
                    },
                    AtcMenuItem(Icons.Filled.Movie, "Artwork playback") {
                        close {
                            flushEngine(vm, store, project, panel, engine)
                            onAnimatic(loopPlay)
                        }
                    }
                ),
                exportItems = listOf(
                    AtcMenuItem(Icons.Filled.IosShare, "Export") {
                        close {
                            flushEngine(vm, store, project, panel, engine)
                            onExport()
                        }
                    },
                    AtcMenuItem(Icons.Filled.ImageIcon, "Export JPEG") { close { exportPanel("jpg", false) } },
                    AtcMenuItem(Icons.Filled.ImageIcon, "Export PNG") { close { exportPanel("png", false) } }
                ),
                shareItems = listOf(
                    AtcMenuItem(Icons.Filled.Share, "Share JPEG") { close { exportPanel("jpg", true) } },
                    AtcMenuItem(Icons.Filled.Share, "Share PNG") { close { exportPanel("png", true) } },
                    AtcMenuItem(Icons.Filled.Share, "Share PDF") { close { sharePdf() } },
                    AtcMenuItem(Icons.Filled.Share, "Share project (.PVF)") { close { shareProjectFile() } }
                ),
                helpItems = listOf(
                    AtcMenuItem(Icons.Filled.Lightbulb, "Show tour") { close { tourStep = 0 } }
                ),
                onHome = {
                    close {
                        flushEngine(vm, store, project, panel, engine)
                        onHome()
                    }
                },
                workspace = listOf(
                    AtcMenuSwitch("Shot list", "ui_atc_shots" !in hidden) { toggleUi("ui_atc_shots") },
                    AtcMenuSwitch("Shot inspector panel", "ui_atc_inspector" !in hidden) { toggleUi("ui_atc_inspector") }
                ),
                toolSwitches = ToolbarTools.map { (id, label) ->
                    AtcMenuSwitch(label, id !in hidden) {
                        val h = if (id !in hidden) hidden + id else hidden - id
                        hidden = h
                        vm.settingsStore.setHiddenTools(h)
                    }
                },
                onShowAllTools = {
                    hidden = emptySet()
                    vm.settingsStore.setHiddenTools(emptySet())
                },
                modifier = modifier
            )
            return
        }
        Column(
            modifier
                .width(cardW)
                .heightIn(max = maxH)
                .panelSurface(shape, base = Surface1)
                .background(
                    androidx.compose.ui.graphics.Brush.linearGradient(
                        listOf(mono(Color(0x401B2A5A)), Color(0x00000000), Color(0x55401818))
                    )
                )
                .pointerInput(Unit) { detectTapGestures { } }
                .padding(top = 10.dp)
        ) {
            Box(Modifier.fillMaxWidth().padding(bottom = 6.dp), contentAlignment = Alignment.Center) { MenuHandleBar() }
            Column(Modifier.weight(1f, fill = false).verticalScroll(rememberScrollState()).padding(bottom = 8.dp)) {
                when (menuPage) {
                    "workspace" -> {
                        MenuPageHeader("Workspace") { menuPage = "main" }
                        QuickToggles.forEach { (key, label) ->
                            val on = ws.enabled.contains(key)
                            MenuRow(
                                label,
                                trailing = {
                                    Switch(
                                        checked = on, onCheckedChange = null,
                                        colors = appSwitchColors()
                                    )
                                }
                            ) {
                                val e = if (on) ws.enabled - key else ws.enabled + key
                                vm.setWorkspace(ws.copy(enabled = e, pinned = ws.pinned.intersect(e), preset = "Custom"))
                            }
                        }
                        val modeRows = when (appMode) {
                            AppMode.ANIMATION -> listOf("ui_anim_layers" to "Layers panel")
                            AppMode.ANIMATIC -> listOf("ui_atc_shots" to "Shot list", "ui_atc_inspector" to "Shot inspector panel")
                            else -> emptyList()
                        }
                        modeRows.forEach { (id, label) ->
                            MenuRow(
                                label,
                                trailing = {
                                    Switch(
                                        checked = id !in hidden, onCheckedChange = null,
                                        colors = appSwitchColors()
                                    )
                                }
                            ) { toggleUi(id) }
                        }
                        Text("Presets", fontSize = 12.sp, color = Muted, modifier = Modifier.padding(start = 20.dp, top = 8.dp, bottom = 6.dp))
                        Row(Modifier.padding(horizontal = 16.dp), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            ChoiceChip("Pure sketch", ws.preset == "Pure sketch") { vm.applyPreset("Pure sketch") }
                            ChoiceChip("Animatic timing", ws.preset == "Animatic timing") { vm.applyPreset("Animatic timing") }
                        }
                        Row(Modifier.padding(horizontal = 16.dp, vertical = 6.dp), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            ChoiceChip("Storyboard notes", ws.preset == "Storyboard notes") { vm.applyPreset("Storyboard notes") }
                            ChoiceChip("Director / pitch", ws.preset == "Director / pitch") { vm.applyPreset("Director / pitch") }
                        }
                        Row(Modifier.padding(horizontal = 16.dp), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            if (vm.workspaceStore.loadCustom() != null) ChoiceChip("Custom", ws.preset == "Custom") { vm.applyPreset("Custom") }
                            ChoiceChip("+ Save custom", false) { vm.saveCustomPreset() }
                        }
                    }
                    "tools" -> {
                        MenuPageHeader("Toolbar tools") { menuPage = "main" }
                        Text(
                            "Switch a tool off to hide it from the top toolbar. Hold and drag a toolbar or a tool panel to move it.",
                            fontSize = 12.sp, color = Muted, modifier = Modifier.padding(start = 20.dp, end = 20.dp, bottom = 4.dp)
                        )
                        ToolbarTools.forEach { (id, label) ->
                            val on = id !in hidden
                            MenuRow(
                                label,
                                trailing = {
                                    Switch(
                                        checked = on, onCheckedChange = null,
                                        colors = appSwitchColors()
                                    )
                                }
                            ) {
                                val h = if (on) hidden + id else hidden - id
                                hidden = h
                                vm.settingsStore.setHiddenTools(h)
                            }
                        }
                        Row(Modifier.padding(horizontal = 16.dp, vertical = 10.dp), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            ChoiceChip("Show all", false) {
                                hidden = emptySet()
                                vm.settingsStore.setHiddenTools(emptySet())
                            }
                            ChoiceChip("Reset positions", false) { resetFloating() }
                        }
                    }
                    else -> {
                        MenuItem(Icons.Filled.Dashboard, "Workspace", arrow = true) { menuPage = "workspace" }
                        MenuItem(Icons.Filled.Build, "Toolbar tools", arrow = true) { menuPage = "tools" }
                        MenuDivider()
                        MenuItem(Icons.Filled.Flip, "Horizontal Flip") { close { session.flip = !session.flip } }
                        MenuItem(Icons.Filled.SwapVert, "Vertical Flip") { close { session.flipVertical() } }
                        MenuItem(Icons.Filled.CenterFocusStrong, "Reset view") { close { session.resetView() } }
                        MenuItem(Icons.Filled.Fullscreen, "Zen mode") { close { zen = true } }
                        MenuDivider()
                        MenuItem(Icons.Filled.Movie, "Artwork Playback") {
                            close {
                                flushEngine(vm, store, project, panel, engine)
                                onAnimatic(loopPlay)
                            }
                        }
                        MenuItem(
                            Icons.Filled.PlayCircleOutline, "Animation Assist",
                            trailing = {
                                Switch(
                                    checked = session.onionOn, onCheckedChange = null,
                                    colors = appSwitchColors()
                                )
                            }
                        ) { session.onionOn = !session.onionOn }
                        MenuItem(Icons.Filled.Gesture, "Stabilizer") { close { drawingOpen = true } }
                        MenuItem(
                            Icons.Filled.Tune, "Global pressure",
                            trailing = {
                                Switch(
                                    checked = session.pressure, onCheckedChange = null,
                                    colors = appSwitchColors()
                                )
                            }
                        ) { session.pressure = !session.pressure }
                        MenuDivider()
                        MenuItem(Icons.Filled.Tune, "Drawing Settings") { close { drawingOpen = true } }
                        MenuItem(Icons.Filled.Refresh, "Reset floating positions") { close { resetFloating() } }
                        MenuItem(Icons.Filled.Lightbulb, "Show tour") { close { tourStep = 0 } }
                        MenuDivider()
                        MenuItem(Icons.Filled.AccountTree, "Project structure") {
                            close {
                                flushEngine(vm, store, project, panel, engine)
                                onStructure()
                            }
                        }
                        MenuItem(Icons.Filled.IosShare, "Export") {
                            close {
                                flushEngine(vm, store, project, panel, engine)
                                onExport()
                            }
                        }
                        MenuItem(Icons.Filled.Save, "Save") {
                            close {
                                flushEngine(vm, store, project, panel, engine)
                                toast("Saved")
                            }
                        }
                        MenuItem(Icons.Filled.Home, "Back to home") {
                            close {
                                flushEngine(vm, store, project, panel, engine)
                                onHome()
                            }
                        }
                    }
                }
            }
        }
    }

    @Composable
    fun TopBar() {
        val back = {
            if (transform != null) {
                cancelTransform()
            } else {
                flushEngine(vm, store, project, panel, engine)
                onHome()
            }
        }
        if (twoRows) {
            Column(Modifier.fillMaxWidth().padding(horizontal = 8.dp, vertical = 6.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    RoundButton(Icons.AutoMirrored.Filled.ArrowBack, "Back") { back() }
                    if (toolsOn) LeftPill(Modifier.weight(1f, fill = false)) else Spacer(Modifier.weight(1f))
                    ModeMenuButton()
                    MoreMenu()
                }
                Row(verticalAlignment = Alignment.CenterVertically) {
                    TitleBlock(Modifier.weight(1f), Alignment.Start)
                    if (toolsOn) RightPill()
                }
            }
        } else {
            Row(Modifier.fillMaxWidth().padding(horizontal = 8.dp, vertical = 6.dp), verticalAlignment = Alignment.CenterVertically) {
                RoundButton(Icons.AutoMirrored.Filled.ArrowBack, "Back") { back() }
                if (toolsOn) {
                    Spacer(Modifier.width(8.dp))
                    LeftPill()
                }
                TitleBlock(Modifier.weight(1f), Alignment.CenterHorizontally)
                if (toolsOn) {
                    RightPill()
                    Spacer(Modifier.width(8.dp))
                }
                ModeMenuButton()
                Spacer(Modifier.width(8.dp))
                MoreMenu()
            }
        }
    }

    // the panel actions, shared by the big card (wide screens) and the compact row (phones)
    /** The select mode actions as tiles for the shared bottom action row (phones in Animatic mode). */
    fun multiTiles(): List<ActionTile> = buildList {
        val all = picked.size == project.panels.size
        add(ActionTile(if (all) Icons.Filled.Deselect else Icons.Filled.SelectAll, if (all) "Select none" else "Select all", badge = "${picked.size}") {
            picked = if (all) emptySet() else project.panels.map { it.id }.toSet()
        })
        add(ActionTile(Icons.Filled.ContentCopy, "Duplicate selected") {
            if (picked.isEmpty()) toast("Pick some panels first") else {
                flushEngine(vm, store, project, panel, engine)
                val ids = project.panels.filter { it.id in picked }.map { it.id }
                ids.forEach { vm.duplicatePanel(project.id, it) }
                toast("Duplicated ${ids.size} panels")
            }
        })
        add(ActionTile(Icons.Filled.Delete, "Delete selected", danger = true) {
            val ids = picked
            when {
                ids.isEmpty() -> toast("Pick some panels first")
                ids.size >= project.panels.size -> toast("Keep at least one panel")
                else -> {
                    if (panel.id in ids) {
                        panelId = project.panels.drop(index).firstOrNull { it.id !in ids }?.id
                            ?: project.panels.take(index).last { it.id !in ids }.id
                    }
                    vm.mutate(project.id) { p -> p.copy(panels = p.panels.filter { it.id !in ids }) }
                    picked = emptySet()
                    multi = false
                    toast("Deleted ${ids.size} panels")
                }
            }
        })
        add(ActionTile(Icons.Filled.Check, "Done selecting", on = true) { toggleMulti() })
    }

    /** The actions for the audio clip picked in the timeline, for the shared bottom action row. */
    fun audioTiles(): List<ActionTile> = buildList {
        add(ActionTile(Icons.Filled.Delete, "Delete clip", danger = true) {
            val id = audioSel
            if (id != null) {
                vm.mutate(project.id) { p -> p.copy(audio = p.audio.filter { it.id != id }) }
                audioSel = null
            }
        })
        add(ActionTile(Icons.Filled.Check, "Done", on = true) { audioSel = null })
    }

    fun panelTiles(closeMenu: () -> Unit): List<ActionTile> = buildList {
        add(ActionTile(Icons.Filled.Add, "Add after") {
            closeMenu()
            flushEngine(vm, store, project, panel, engine)
            panelId = vm.addPanel(project.id, null, index)
        })
        add(ActionTile(Icons.Filled.ContentCopy, "Duplicate") {
            closeMenu()
            flushEngine(vm, store, project, panel, engine)
            vm.duplicatePanel(project.id, panel.id)
        })
        add(ActionTile(Icons.Filled.ChevronLeft, "Move earlier") { closeMenu(); vm.movePanel(project.id, panel.id, -1) })
        add(ActionTile(Icons.Filled.ChevronRight, "Move later") { closeMenu(); vm.movePanel(project.id, panel.id, 1) })
        add(ActionTile(Icons.AutoMirrored.Filled.MergeType, "Merge to next frame") { closeMenu(); mergeToNext() })
        add(ActionTile(Icons.Filled.SelectAll, "Select several") { closeMenu(); toggleMulti(panel.id) })
        if (project.panels.size > 1) add(ActionTile(Icons.Filled.Delete, "Delete", danger = true) {
            closeMenu()
            val next = project.panels.getOrNull(if (index > 0) index - 1 else 1)?.id ?: panel.id
            panelId = next
            vm.deletePanel(project.id, panel.id)
        })
    }

    @Composable
    fun Sheet(modifier: Modifier) {
        Column(modifier) {
            if (mode == "Draw") {
                LayersTab(
                    project = project, panel = panel, session = session,
                    onLayers = { list -> vm.mutatePanel(project.id, panel.id) { it.copy(layers = list) } },
                    onGlobals = { list -> vm.mutate(project.id) { it.copy(globalLayers = list) } },
                    onMerge = { mergeToNext() },
                    onDuplicate = {
                        flushEngine(vm, store, project, panel, engine)
                        vm.duplicatePanel(project.id, panel.id)
                    }
                )
            } else {
                Row(Modifier.padding(bottom = 4.dp), verticalAlignment = Alignment.CenterVertically) {
                    Text("Shot and camera", fontSize = 12.sp, fontWeight = FontWeight.Bold, modifier = Modifier.weight(1f))
                    SmallButton("Back to drawing") { mode = "Draw"; sheetOpen = false }
                }
                InspectorPanel(
                    project = project, panel = panel, showCamera = ws.enabled.contains(Docker.CAMERA),
                    editing = editing, recording = recording,
                    onEditing = { editing = it },
                    onPerform = {
                        if (recording) {
                            recording = false
                        } else {
                            live = if (panel.camMove == "None") CamBox() else panel.camStart
                            recording = true
                        }
                    },
                    onChange = { updated -> vm.updatePanel(project.id, updated) }
                )
            }
        }
    }

    @Composable
    fun BoxScope.FloatingPanels() {
    if (!zen && mode == "Draw") {
        val close = { panelKind = "" }
        val ref = refImage
        // the card opens level with the rail button it belongs to
        val anchor = when {
            panelKind.isNotEmpty() -> when (panelKind) {
                "plus", "shape", "gradient", "symmetry", "grid", "light" -> "Shapes and more"
                "filters" -> "Filters"
                "persp" -> "Perspective grid"
                "selection" -> "Selection"
                "lasso" -> "Lasso"
                "fill" -> "Fill"
                else -> null
            }
            assetsOpen -> "Shapes and more"
            // the library opens level with the tool it belongs to: Eraser and Smudge have their own libraries
            brushesOpen -> when (session.tool) { 1 -> "Eraser"; 5 -> "Smudge"; else -> "Brush" }
            brushQuick -> "Brush"
            else -> null
        }
        DockSlot(if (atcOn) DockBottomClear else 64.dp, if (atcOn) DockEndClear else 8.dp, if (atcOn) 84.dp else null, besideToolbar = atcOn, anchor = anchor) {
            when {
                panelKind.isNotEmpty() -> when (panelKind) {
                    "plus" -> PlusMenu(onPick = { plusPick(it) }, onClose = close, onBack = (if (atcOn && LocalConfiguration.current.screenWidthDp < 600) ({ backToMore() }) else null))
                    "filters" -> FiltersPanel(filterBusy, engine.selection != null, { spec, a, b -> runFilter(spec, a, b) }, close, onBack = (if (atcOn && LocalConfiguration.current.screenWidthDp < 600) ({ backToMore() }) else null))
                    "selection" -> SelectionPanel(session, close, onBack = (if (atcOn && LocalConfiguration.current.screenWidthDp < 600) ({ backToMore() }) else null))
                    "fill" -> FillPanel(session, close, onBack = if (fromPlus) ({ backToPlus() }) else null)
                    "shape" -> ShapePanel(session, close, onBack = if (fromPlus) ({ backToPlus() }) else null)
                    "gradient" -> GradientPanel(session, close, onBack = if (fromPlus) ({ backToPlus() }) else null)
                    "grid" -> GridPanel(session, close, onBack = if (fromPlus) ({ backToPlus() }) else null)
                    "persp" -> PerspectivePanel(session, close, onBack = (if (atcOn && LocalConfiguration.current.screenWidthDp < 600) ({ backToMore() }) else null))
                    "symmetry" -> SymmetryPanel(engine, close, onBack = if (fromPlus) ({ backToPlus() }) else null)
                    "light" -> LightTablePanel(session, close, onBack = if (fromPlus) ({ backToPlus() }) else null)
                    "lasso" -> LassoPanel(session, close)
                    else -> Unit
                }
                assetsOpen -> AssetsCard(
                        inkColor = session.color,
                        assets = assetList,
                        onPlacePose = { bmp ->
                            act {
                                assetsOpen = false
                                beginImport(bmp)
                            }
                        },
                        onPlaceAsset = { file ->
                            act {
                                scope.launch {
                                    val b = try { withContext(Dispatchers.IO) { Images.fromFile(file, 1600) } } catch (e: Throwable) { null }
                                    if (b != null) {
                                        assetsOpen = false
                                        beginImport(b)
                                    } else {
                                        toast("Couldn't open that picture")
                                    }
                                }
                            }
                        },
                        onDeleteAsset = { file ->
                            assetStore.remove(file)
                            assetList = assetStore.list()
                        },
                        onClose = { assetsOpen = false },
                        onBack = if (fromPlus) ({ backToPlus() }) else null
                    )
                brushesOpen -> BrushCard(
                            session = session,
                            brushes = brushList,
                            toolMine = toolList.filter { it.kind == (if (session.tool == 1) "erase" else "smudge") },
                            kind = when (session.tool) { 1 -> "erase"; 5 -> "smudge"; else -> "brush" },
                            selectedId = when (session.tool) { 1 -> session.eraseBrush.id; 5 -> session.smudgeBrush.id; else -> brushId },
                            onSelect = { b ->
                                when (session.tool) {
                                    1 -> { vm.brushStore.selectTool("erase", b.id); session.eraseBrush = b }
                                    5 -> { vm.brushStore.selectTool("smudge", b.id); session.smudgeBrush = b }
                                    else -> {
                                        vm.brushStore.select(b.id)
                                        brushId = b.id
                                        session.brush = b
                                    }
                                }
                            },
                            onAddFromLibrary = { b ->
                                val made = vm.brushStore.add(b)
                                brushList = vm.brushStore.loadAll()
                                // a brush added from the library is picked straight away
                                vm.brushStore.select(made.id)
                                brushId = made.id
                                session.brush = brushList.firstOrNull { it.id == made.id } ?: made
                                toast("Added ${made.name}")
                            },
                            onImportedAll = { list ->
                                val made = vm.brushStore.addAll(list)
                                brushList = vm.brushStore.loadAll()
                                toolList = vm.brushStore.loadTools()
                                val last = made.lastOrNull { it.kind == "brush" }
                                if (last != null) {
                                    vm.brushStore.select(last.id)
                                    brushId = last.id
                                    session.brush = brushList.firstOrNull { it.id == last.id } ?: last
                                }
                                // erasers and smudges go to their own libraries
                                made.lastOrNull { it.kind == "erase" }?.let { vm.brushStore.selectTool("erase", it.id); session.eraseBrush = it }
                                made.lastOrNull { it.kind == "smudge" }?.let { vm.brushStore.selectTool("smudge", it.id); session.smudgeBrush = it }
                                toast(if (made.size == 1) "Added ${made[0].name}" else "Added ${made.size} brushes")
                            },
                            onDelete = { b ->
                                vm.brushStore.remove(b.id)
                                brushList = vm.brushStore.loadAll()
                                toolList = vm.brushStore.loadTools()
                                when (b.kind) {
                                    "erase" -> session.eraseBrush = vm.brushStore.selectedTool("erase")
                                    "smudge" -> session.smudgeBrush = vm.brushStore.selectedTool("smudge")
                                    else -> {
                                        brushId = vm.brushStore.selectedId()
                                        session.brush = vm.brushStore.selected()
                                    }
                                }
                            },
                            onScan = { brushesOpen = false; scanOpen = true },
                            onStudio = { b ->
                                brushesOpen = false
                                // a built-in or library brush is never rewritten: the studio works on a copy of it
                                studioBrush = if (b.source == "builtin" || b.source == "library") b.copy(name = b.name + " copy") else b
                            },
                            onClose = { brushesOpen = false }
                        )
                else -> Unit
            }
        }
        // Navigator and Reference are free-floating windows: they sit above the canvas, never share the dock slot with a
        // tool card, and are moved by dragging their title row. Closing one puts it back at its starting place.
        val wide = LocalConfiguration.current.screenWidthDp >= 600
        if (navigatorOpen) {
            Box(Modifier.align(Alignment.TopStart).padding(start = if (wide) 96.dp else 12.dp, top = 76.dp).moved(navMove)) {
                NavigatorCard(
                    session = session, layers = layers, activeLayer = session.activeLayer,
                    onClose = { navigatorOpen = false; navMove.reset() },
                    dragState = navMove
                )
            }
        }
        if (ref != null) {
            Box(Modifier.align(Alignment.TopEnd).padding(end = if (wide) 96.dp else 12.dp, top = 76.dp).moved(refMove)) {
                ReferenceCard(ref, onClose = { refImage = null; refMove.reset() }, dragState = refMove)
            }
        }
        if (drawingOpen) {
            DrawingSettingsPanel(
                session = session,
                onZen = { drawingOpen = false; zen = true },
                onBack = { drawingOpen = false; menuPage = "main"; moreOpen = true },
                onClose = { drawingOpen = false }
            )
        }
        studioBrush?.let { opened ->
            BrushStudio(
                brush = opened,
                onCancel = { studioBrush = null },
                onDone = { made ->
                    val editable = opened.source != "builtin" && opened.source != "library"
                    val saved = if (editable) { vm.brushStore.update(made); made } else vm.brushStore.add(made.copy(source = "studio"))
                    brushList = vm.brushStore.loadAll()
                    toolList = vm.brushStore.loadTools()
                    when (saved.kind) {
                        "erase" -> { vm.brushStore.selectTool("erase", saved.id); session.eraseBrush = saved }
                        "smudge" -> { vm.brushStore.selectTool("smudge", saved.id); session.smudgeBrush = saved }
                        else -> {
                            vm.brushStore.select(saved.id)
                            brushId = saved.id
                            session.brush = brushList.firstOrNull { it.id == saved.id } ?: saved
                        }
                    }
                    studioBrush = null
                    toast(if (editable) "Saved ${saved.name}" else "Saved as ${saved.name}")
                }
            )
        }
    }
    }

    @Composable
    fun BoxScope.PanelMenus() {
    if (!zen && multi && panelMenu.isEmpty() && transform == null && !atcOn) {
        Row(
            Modifier.align(Alignment.BottomCenter).padding(start = 8.dp, end = 8.dp, bottom = if (atcOn && LocalConfiguration.current.screenWidthDp < 600) 176.dp else 54.dp)
                .clip(RoundedCornerShape(12.dp)).background(Color(0xF01E1E24))
                .horizontalScroll(androidx.compose.foundation.rememberScrollState())
                .padding(horizontal = 10.dp, vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            Text("${picked.size} selected", fontSize = 12.sp, fontWeight = FontWeight.Bold, modifier = Modifier.padding(end = 4.dp))
            IconChoice(
                if (picked.size == project.panels.size) Icons.Filled.Deselect else Icons.Filled.SelectAll,
                if (picked.size == project.panels.size) "Select none" else "Select all"
            ) {
                picked = if (picked.size == project.panels.size) emptySet() else project.panels.map { it.id }.toSet()
            }
            IconChoice(Icons.Filled.ContentCopy, "Duplicate selected") {
                if (picked.isEmpty()) toast("Pick some panels first") else {
                    flushEngine(vm, store, project, panel, engine)
                    val ids = project.panels.filter { it.id in picked }.map { it.id }
                    ids.forEach { vm.duplicatePanel(project.id, it) }
                    toast("Duplicated ${ids.size} panels")
                }
            }
            IconChoice(Icons.Filled.Delete, "Delete selected", tint = Danger) {
                val ids = picked
                when {
                    ids.isEmpty() -> toast("Pick some panels first")
                    ids.size >= project.panels.size -> toast("Keep at least one panel")
                    else -> {
                        if (panel.id in ids) {
                            panelId = project.panels.drop(index).firstOrNull { it.id !in ids }?.id
                                ?: project.panels.take(index).last { it.id !in ids }.id
                        }
                        vm.mutate(project.id) { p -> p.copy(panels = p.panels.filter { it.id !in ids }) }
                        picked = emptySet()
                        multi = false
                        toast("Deleted ${ids.size} panels")
                    }
                }
            }
            IconChoice(Icons.Filled.Check, "Done selecting", on = true) { toggleMulti() }
        }
    }
    if (!zen && panelMenu.isNotEmpty() && transform == null) {
        val closeMenu = { panelMenu = "" }
        Box(Modifier.align(Alignment.BottomCenter).padding(start = 8.dp, end = 8.dp, bottom = if (atcOn) DockBottomClear else 10.dp).widthIn(max = 560.dp)) {
            if (!atcOn) {
                // on phones in the Animatic layout the actions show as one small row in the timeline controls instead
                FloatingCard("Panel ${index + 1} of ${project.panels.size}", closeMenu) {
                    ActionTiles(panelTiles(closeMenu))
                }
            }
        }
    }
    }

    @Composable
    fun SheetHost() {
        if (showSheet) {
            DockSheet(if (mode == "Draw") "Layers" else "Shot and camera", { sheetOpen = false }, dim = false, half = true, corner = mode == "Draw", onRail = atcOn, compact = mode == "Draw") {
                // the Draw layers card wraps its content; the other sheet keeps the full height
                Sheet(if (mode == "Draw") Modifier.fillMaxWidth() else Modifier.fillMaxSize())
            }
        }
    }

    @Composable
    fun CanvasArea(modifier: Modifier) {
        // clipToBounds keeps a transform or a zoomed canvas from drawing over the top toolbar
        Box(modifier.clipToBounds()) {
            if (mode == "Draw") {
                DrawCanvas(
                    session = session, layers = layers, prev = prevImg, next = nextImg, prev2 = prev2Img, next2 = next2Img,
                    activeLayer = { Images.layersFor(latestProject, latestPanel).firstOrNull { it.id == session.activeLayer } },
                    onUndo = { if (transform == null) vm.undoAny(latestEngine) },
                    onRedo = { if (transform == null) vm.redoAny(latestEngine) },
                    onZen = { zen = !zen },
                    onPie = { i ->
                        when (i) {
                            0 -> vm.undoAny(latestEngine)
                            1 -> vm.redoAny(latestEngine)
                            2 -> session.tool = if (session.tool == 1) 0 else 1
                            3 -> session.flip = !session.flip
                            4 -> session.tool = 2
                        }
                    },
                    onFill = { p ->
                        val target = Images.layersFor(latestProject, latestPanel).firstOrNull { it.id == session.activeLayer }
                        if (target != null) scope.launch {
                            latestEngine.floodFill(
                                Images.layersFor(latestProject, latestPanel), target.id,
                                p.x.toInt(), p.y.toInt(), session.color, session.opacity * session.fillOpacity, target.alphaLock,
                                session.fillTol, session.fillExtend, session.fillLayerOnly
                            )
                        }
                    },
                    onSelect = { a, b ->
                        val r = android.graphics.Rect(minOf(a.x, b.x).toInt(), minOf(a.y, b.y).toInt(), maxOf(a.x, b.x).toInt(), maxOf(a.y, b.y).toInt())
                        if (r.width() >= 6 && r.height() >= 6) beginTransform(r)
                    },
                    modifier = Modifier.fillMaxSize()
                )
            } else {
                LayoutCanvas(
                    engine = engine, layers = layers, aspect = project.aspect,
                    start = panel.camStart, end = panel.camEnd, editing = editing,
                    live = if (recording) live else null,
                    onBox = { which, box ->
                        vm.mutatePanel(project.id, panel.id, false) { if (which == 0) it.copy(camStart = box) else it.copy(camEnd = box) }
                    },
                    onLive = { live = it },
                    modifier = Modifier.fillMaxSize()
                )
            }
            val tf = transform
            if (tf != null && mode == "Draw") {
                TransformOverlay(tf, session, onConfirm = { confirmTransform() }, modifier = Modifier.fillMaxSize())
            }
            if (!zen && mode == "Draw" && !ownChrome) {
                // brush size and opacity: horizontal sliders along the top-left; hold the grip to move them
                Box(Modifier.fillMaxSize()) {
                    Column(Modifier.align(Alignment.TopStart).padding(start = 10.dp, top = 8.dp).moved(moveRail).floatLook(moveRail).holdToMove(moveRail)) {
                        PillRow(ring = tourId == "sliders", float = moveRail) {
                            Spacer(Modifier.width(4.dp))
                            HPillSlider(session.sizeFrac, { session.sizeFrac = it }, Icons.Filled.Edit, "Brush size", 110.dp, valueLabel = { "${session.brushPx().roundToInt()} px" }, onActive = { session.adjustingBrush = it })
                            Spacer(Modifier.width(8.dp))
                            HPillSlider(session.opacity, { session.opacity = it.coerceAtLeast(0.05f) }, Icons.Filled.Contrast, "Opacity", 110.dp, valueLabel = { "${(session.opacity * 100).roundToInt()}%" }, onActive = { session.adjustingBrush = it })
                            Spacer(Modifier.width(4.dp))
                        }
                    }
                }
                // Panel strip toggle, undo and redo. They stay on the top edge of the timeline: the canvas ends where the
                // timeline starts, so this follows the timeline when it grows, shrinks or is hidden.
                PillRow(Modifier.align(Alignment.BottomStart).padding(start = 10.dp, bottom = 8.dp), ring = tourId == "strip") {
                    ToolButton(Icons.Filled.Tv, "Panel strip", stripOn, size = 36.dp) {
                        val e = if (stripOn) ws.enabled - Docker.TIMELINE else ws.enabled + Docker.TIMELINE
                        vm.setWorkspace(ws.copy(enabled = e, pinned = ws.pinned.intersect(e), preset = "Custom"))
                    }
                    ToolButton(Icons.AutoMirrored.Filled.Undo, "Undo", size = 36.dp) { act { vm.undoAny(engine) } }
                    ToolButton(Icons.AutoMirrored.Filled.Redo, "Redo", size = 36.dp) { act { vm.redoAny(engine) } }
                }
            }
            if (!zen && !toolsOn) {
                // the top toolbar is off, so this small menu button is the way back to the settings
                Box(Modifier.align(Alignment.TopEnd).padding(top = 6.dp, end = 6.dp).alpha(0.6f)) { MoreMenu() }
            }
            if (!atcOn) FloatingPanels()
            if (!zen && mode == "Draw" && eyedrop) {
                EyedropperOverlay(session, layers, onPicked = { session.color = it; RecentColors.add(it); eyedrop = false }, onCancel = { eyedrop = false })
            }
            if (!atcOn) PanelMenus()
            if (!zen && !atcOn && ws.enabled.contains(Docker.CAPTIONS) && panel.dialogue.isNotBlank()) {
                Box(Modifier.align(Alignment.BottomCenter).padding(bottom = if (toolsOn) 58.dp else 10.dp)) {
                    Text(
                        (if (panel.character.isBlank()) "" else panel.character.uppercase() + "  ") + panel.dialogue,
                        fontSize = 14.sp,
                        modifier = Modifier.clip(RoundedCornerShape(8.dp)).background(Color(0xB8000000)).padding(horizontal = 12.dp, vertical = 5.dp)
                    )
                }
            }
            if (!zen && !stripOn && !ownChrome && transform == null) {
                PillRow(
                    if (portrait) Modifier.align(Alignment.BottomEnd).padding(end = 76.dp, bottom = 10.dp)
                    else Modifier.align(Alignment.BottomCenter).padding(bottom = 10.dp)
                ) {
                    ToolButton(Icons.Filled.ChevronLeft, "Previous panel", size = 36.dp) { select(index - 1) }
                    Text(
                        "${index + 1} / ${project.panels.size}", fontSize = 13.sp, fontWeight = FontWeight.Bold,
                        modifier = Modifier.padding(horizontal = 10.dp)
                    )
                    ToolButton(Icons.Filled.ChevronRight, "Next panel", size = 36.dp) { select(index + 1) }
                }
                Box(
                    Modifier.align(Alignment.BottomEnd).padding(end = 14.dp, bottom = 12.dp).size(52.dp).clip(CircleShape).background(Blue)
                        .clickable {
                            flushEngine(vm, store, project, panel, engine)
                            onAnimatic(loopPlay)
                        },
                    contentAlignment = Alignment.Center
                ) { Icon(Icons.Filled.PlayArrow, "Play", tint = Color.White, modifier = Modifier.size(28.dp)) }
            }
            if (!zen && !atcOn && ws.enabled.contains(Docker.AUDIO)) {
                Box(
                    Modifier.align(Alignment.BottomEnd).padding(end = 14.dp, bottom = if (stripOn) 12.dp else 76.dp)
                        .moved(moveMic).floatLook(moveMic).size(fdp(48f)).clip(CircleShape).background(if (rec.active) Color(0xFFB3282D) else Danger)
                        .pointerInput(rec) { detectTapGestures(onPress = { rec.press(); tryAwaitRelease(); rec.release() }) },
                    contentAlignment = Alignment.Center
                ) { Icon(Icons.Filled.Mic, "Hold to record", tint = Color.White, modifier = Modifier.size(fdp(24f))) }
            }
            if (!atcOn) SheetHost()
            val tilt = ((session.rot % 360f) + 540f) % 360f - 180f
            AnimatedVisibility(
                visible = !zen && mode == "Draw" && transform == null && kotlin.math.abs(tilt) > 0.4f,
                modifier = Modifier.align(Alignment.BottomStart).padding(start = if (toolsOn) fdp(150f) else 14.dp, bottom = 12.dp),
                enter = fadeIn(tween(160)) + scaleIn(tween(220), initialScale = 0.85f, transformOrigin = TransformOrigin(0f, 1f)),
                exit = fadeOut(tween(120)) + scaleOut(tween(140), targetScale = 0.9f, transformOrigin = TransformOrigin(0f, 1f))
            ) {
                Row(
                    Modifier
                        .panelSurface(RoundedCornerShape(20.dp))
                        .clickable {
                            scope.launch {
                                val a = Animatable(session.rot)
                                a.animateTo(0f, tween(260)) { session.applyRot(value) }
                            }
                        }
                        .padding(horizontal = 12.dp, vertical = 8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(Icons.AutoMirrored.Filled.RotateRight, null, tint = Color.White, modifier = Modifier.size(16.dp))
                    Spacer(Modifier.width(6.dp))
                    Text("Canvas tilted ${tilt.roundToInt()}\u00B0", fontSize = 12.sp, fontWeight = FontWeight.Bold, color = Color.White)
                    Text("  tap to level", fontSize = 11.sp, color = Color(0xB3FFFFFF))
                }
            }
            if (reordering) {
                Row(
                    Modifier.align(Alignment.BottomCenter).padding(bottom = 10.dp).clip(RoundedCornerShape(20.dp)).background(Color(0xE61E1E24))
                        .padding(horizontal = 14.dp, vertical = 8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(Icons.Filled.DragIndicator, null, tint = Color(0xFFCFCFD6), modifier = Modifier.size(16.dp))
                    Spacer(Modifier.width(8.dp))
                    Text("Drag to reorder panels", fontSize = 13.sp, color = Color.White)
                }
            }
            if (zen) {
                Text(
                    "Three-finger double tap, or tap here, to exit Zen mode", fontSize = 11.sp, color = Color(0xFFCFCFD6),
                    modifier = Modifier.align(Alignment.BottomCenter).padding(bottom = 8.dp).clip(RoundedCornerShape(12.dp))
                        .background(Color(0xCC1E1E24)).clickable { zen = false }.padding(horizontal = 12.dp, vertical = 5.dp)
                )
            }
            if (playing) {
                InlinePlayer(
                    project = project, loop = loopPlay, pos = playPos,
                    onFinished = { stopPlay() }, onStop = { stopPlay() },
                    modifier = Modifier.fillMaxSize()
                )
            }
        }
    }

    @Composable
    fun BottomArea() {
        if (zen || !stripOn) return
        if (expanded) {
            ExpandedTimeline(
                project = project, index = index, vm = vm, ripple = ripple, snap = snap,
                onRipple = { ripple = it }, onSnap = { snap = it },
                onSelect = { select(it) }, onCollapse = { expanded = false },
                loop = loopPlay, onLoop = { loopPlay = !loopPlay },
                onPanelMenu = { i -> act { select(i); panelMenu = if (panelMenu == "main") "" else "main" } },
                onPlay = { togglePlay() },
                playing = playing, playFrame = { if (playing) playPos.floatValue else -1f },
                multi = multi, picked = picked, onToggle = { togglePick(it) }, onMulti = { toggleMulti() },
                onCamera = { i ->
                    act {
                        select(i)
                        mode = "Layout"
                        sheetOpen = true
                    }
                },
                onAddPanel = {
                    act {
                        flushEngine(vm, store, project, panel, engine)
                        panelId = addPanelInMode(project.panels.lastIndex)
                    }
                },
                onResize = { dy -> timelineDp = (timelineDp - dy).coerceIn(220f, 560f) },
                modifier = Modifier.height(timelineDp.dp),
                rec = rec
            )
        } else {
            FrameStrip(
                project = project, index = index, onionOn = session.onionOn,
                onOnion = { session.onionOn = !session.onionOn },
                onSelect = { select(it) },
                onAdd = {
                    act {
                        flushEngine(vm, store, project, panel, engine)
                        panelId = addPanelInMode(index)
                    }
                },
                onExpand = { expanded = true },
                loop = loopPlay, onLoop = { loopPlay = !loopPlay },
                onPanelMenu = { i -> act { select(i); panelMenu = if (panelMenu == "main") "" else "main" } },
                onPlay = { togglePlay() },
                playing = playing, playFrame = { if (playing) playPos.floatValue else -1f },
                multi = multi, picked = picked, onToggle = { togglePick(it) }, onMulti = { toggleMulti() },
                onMove = { from, to ->
                    act {
                        flushEngine(vm, store, project, panel, engine)
                        vm.movePanelTo(project.id, from, to)
                    }
                },
                onReordering = { reordering = it }
            )
        }
        if (portrait && mode == "Layout") {
            Row(Modifier.fillMaxWidth().background(PillBase).padding(10.dp), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                SmallButton("Back to drawing", Modifier.weight(1f)) { mode = "Draw"; sheetOpen = false }
                SmallButton(if (sheetOpen) "\u2715  Close inspector" else "Show inspector", Modifier.weight(1f), sheetOpen) { sheetOpen = !sheetOpen }
            }
        }
    }

    Box(
        Modifier.fillMaxSize().background(Workspace0).safeDrawingPadding()
            // tap on empty space outside an open tool card closes it. Only taps nothing else handled count, so drawing
            // on the canvas, the toolbar buttons and the card itself work as before.
            .pointerInput(Unit) {
                awaitEachGesture {
                    val down = awaitFirstDown(requireUnconsumed = false, pass = androidx.compose.ui.input.pointer.PointerEventPass.Final)
                    if (down.isConsumed || !(panelKind.isNotEmpty() || assetsOpen)) return@awaitEachGesture
                    while (true) {
                        val ev = awaitPointerEvent(androidx.compose.ui.input.pointer.PointerEventPass.Final)
                        val c = ev.changes.firstOrNull { it.id == down.id } ?: return@awaitEachGesture
                        if (c.isConsumed || (c.position - down.position).getDistance() > viewConfiguration.touchSlop) return@awaitEachGesture
                        if (!c.pressed) {
                            panelKind = ""
                            assetsOpen = false
                            return@awaitEachGesture
                        }
                    }
                }
            }
    ) {
        if (atcOn) {
            val atcMore = buildList<AtcTool> {
                if (show("filters")) add(AtcTool(Icons.Filled.AutoFixHigh, "Filters", panelKind == "filters") { openPanelTool(null, "filters") })
                if (show("plus")) add(AtcTool(Icons.Filled.AddCircleOutline, "Shapes and more", panelKind == "plus") { openPanelTool(null, "plus") })
                if (ws.enabled.contains(Docker.PERSPECTIVE) && show("guides")) add(AtcTool(Icons.Filled.GridOn, "Perspective grid", panelKind == "persp" || session.perspOn) { openPanelTool(null, "persp") })
                if (show("transform")) add(AtcTool(Icons.Filled.Transform, "Transform", transform != null) { if (transform != null) confirmTransform() else beginTransform(null) })
                if (show("selection")) add(AtcTool(Icons.Filled.SelectAll, "Selection", session.tool == 6) { openPanelTool(6, "selection") })
                // bring a picture into the panel: from the gallery, or straight from the camera
                if (show("import")) {
                    add(AtcTool(Icons.Filled.ImageIcon, "Gallery", false) { picker.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)) })
                    add(AtcTool(Icons.Filled.PhotoCamera, "Take photo", false) { askCamera() })
                }
                if (show("smudge")) add(AtcTool(Icons.Filled.WaterDrop, "Smudge", session.tool == 5) { tapTool(5) })
            }
            AnimaticChrome(
                // phones: the panel actions and the select mode actions both use the shared bottom action row
                quickMenu = when {
                    zen || transform != null || LocalConfiguration.current.screenWidthDp >= 600 -> null
                    panelMenu == "main" -> panelTiles { panelMenu = "" }
                    multi && panelMenu.isEmpty() -> multiTiles()
                    // an audio clip picked in the timeline gets its own action row, like a panel does
                    audioSel != null -> audioTiles()
                    else -> null
                },
                // select mode stays open when you tap elsewhere: panels are picked by tapping them, Done ends it
                onQuickMenuClose = { if (audioSel != null) audioSel = null; if (!multi) panelMenu = "" },
                // wide screens: the shot actions live in the right rail, no Shot menu card
                shotTools = when {
                    zen || transform != null || LocalConfiguration.current.screenWidthDp < 600 -> emptyList()
                    // select several: its actions take the rail's place until Done
                    multi && panelMenu.isEmpty() -> multiTiles()
                    else -> panelTiles { }
                },
                shotToolsReplace = multi && panelMenu.isEmpty() && transform == null && !zen,
                moreTools = atcMore,
                toolsOpenState = atcToolsOpen,
                onToolsOpenChange = { setMoreTools(it) },
                moreCardOpen = LocalConfiguration.current.screenWidthDp < 600 && (assetsOpen || panelKind in setOf("plus", "filters", "persp", "selection", "shape", "gradient", "symmetry", "grid", "light")),
                onMoreCardClose = { clearDockCards() },
                layersOn = sheetOpen && mode == "Draw",
                session = session, project = project, index = index, appMode = appMode,
                modeOpen = modeOpen, playing = playing, playFrame = { if (playing) playPos.floatValue else -1f },
                loop = loopPlay, ripple = ripple, snap = snap, layoutMode = mode == "Layout",
                editing = editing, recording = recording, clipSelected = audioSel != null, tourId = tourId,
                exportMenu = { ShareMenu() },
                canvas = { m -> CanvasArea(m) },
                showDock = stripOn,
                showShotsPanel = "ui_atc_shots" !in hidden,
                showInspectorPanel = "ui_atc_inspector" !in hidden,
                onToggleShots = { toggleUi("ui_atc_shots") },
                onToggleInspector = { toggleUi("ui_atc_inspector") },
                onToggleTimeline = { toggleTimeline() },
                timeline = { m ->
                    ExpandedTimeline(
                        project = project, index = index, vm = vm, ripple = ripple, snap = snap,
                        onRipple = { ripple = it }, onSnap = { snap = it },
                        onSelect = { audioSel = null; select(it) }, onCollapse = {},
                        loop = loopPlay, onLoop = { loopPlay = !loopPlay },
                        onPanelMenu = { i -> act { audioSel = null; select(i); panelMenu = if (panelMenu == "main") "" else "main" } },
                        onPlay = { togglePlay() },
                        playing = playing, playFrame = { if (playing) playPos.floatValue else -1f },
                        multi = multi, picked = picked, onToggle = { togglePick(it) }, onMulti = { toggleMulti() },
                        onCamera = { i -> act { select(i); mode = "Layout" } },
                        onAddPanel = {
                            act {
                                flushEngine(vm, store, project, panel, engine)
                                panelId = addPanelInMode(project.panels.lastIndex)
                            }
                        },
                        modifier = m,
                        showChrome = false,
                        audioSel = audioSel, onAudioSel = { audioSel = it },
                        rec = rec, showBrowser = true
                    )
                },
                strip = { m, onExpand, gear ->
                    FrameStrip(
                        leftTop = gear,
                        project = project, index = index, onionOn = session.onionOn,
                        onOnion = { session.onionOn = !session.onionOn },
                        onSelect = { select(it) },
                        onAdd = {
                            act {
                                flushEngine(vm, store, project, panel, engine)
                                panelId = addPanelInMode(index)
                            }
                        },
                        onExpand = onExpand, onPlay = { togglePlay() },
                        onMove = { from, to ->
                            act {
                                flushEngine(vm, store, project, panel, engine)
                                vm.movePanelTo(project.id, from, to)
                            }
                        },
                        onReordering = { reordering = it },
                        onPanelMenu = { i -> act { select(i); panelMenu = if (panelMenu == "main") "" else "main" } },
                        playing = playing, playFrame = { if (playing) playPos.floatValue else -1f },
                        multi = multi, picked = picked, onToggle = { togglePick(it) }, onMulti = { toggleMulti() },
                        modifier = m, showControls = false, showLeft = LocalConfiguration.current.screenWidthDp < 600, accent = Blue, background = Color.Transparent
                    )
                },
                actions = AtcActions(
                    onBack = {
                        if (transform != null) {
                            cancelTransform()
                        } else {
                            flushEngine(vm, store, project, panel, engine)
                            onHome()
                        }
                    },
                    onUndo = { act { vm.undoAny(engine) } },
                    onRedo = { act { vm.redoAny(engine) } },
                    onExport = { act { shareOpen = true } },
                    onModeOpen = { act { modeOpen = true } },
                    onModeDismiss = { modeOpen = false },
                    onPickMode = { m ->
                        modeOpen = false
                        if (m != appMode) {
                            vm.setMode(m)
                            toast("${m.label} mode")
                        }
                    },
                    onMore = { act { moreOpen = !moreOpen } },
                    rec = rec,
                    onPrevShot = { select(index - 1) },
                    onNextShot = { select(index + 1) },
                    onPlay = { togglePlay() },
                    onLoop = { loopPlay = !loopPlay },
                    onSelectShot = { select(it) },
                    onShotMenu = { act { panelMenu = "main" } },
                    onDeleteShot = {
                        act {
                            if (project.panels.size > 1) {
                                val next = project.panels.getOrNull(if (index > 0) index - 1 else 1)?.id ?: panel.id
                                panelId = next
                                vm.deletePanel(project.id, panel.id)
                            }
                        }
                    },
                    onChange = { updated -> vm.updatePanel(project.id, updated) },
                    onCameraMode = { on -> act { mode = if (on) "Layout" else "Draw" } },
                    onEditing = { editing = it },
                    onPerform = {
                        if (recording) {
                            recording = false
                        } else {
                            live = if (panel.camMove == "None") CamBox() else panel.camStart
                            recording = true
                        }
                    },
                    onAddShot = {
                        act {
                            flushEngine(vm, store, project, panel, engine)
                            panelId = addPanelInMode(index)
                        }
                    },
                    onDuplicateShot = {
                        act {
                            flushEngine(vm, store, project, panel, engine)
                            vm.duplicatePanel(project.id, panel.id)
                        }
                    },
                    onDeleteClip = {
                        val id = audioSel
                        if (id != null) {
                            vm.mutate(project.id) { p -> p.copy(audio = p.audio.filter { it.id != id }) }
                            audioSel = null
                        }
                    },
                    onAddTrack = { vm.mutate(project.id) { p -> p.copy(audioTracks = p.audioTracks + 1) } },
                    onTrim = { d -> vm.trim(project.id, panel.id, d, ripple) },
                    onMarker = { kind ->
                        val at = if (playing) playPos.floatValue.toInt() else project.starts[index]
                        vm.mutate(project.id) { p -> p.copy(markers = p.markers + Marker(frame = at, kind = kind, label = kind)) }
                    },
                    onRipple = { ripple = it },
                    onSnap = { snap = it },
                    onTool = { t ->
                        when (t) {
                            0 -> actTool {
                                val hadColor = closeColor()
                                if (mode == "Draw" && session.tool == 0) {
                                    panelKind = ""
                                    brushesOpen = hadColor || !brushesOpen
                                } else {
                                    pickTool(0)
                                    panelKind = ""
                                    brushesOpen = true
                                }
                            }
                            2 -> openPanelTool(2, "lasso")
                            3 -> openPanelTool(3, "fill")
                            1, 5 -> tapTool(t)
                            else -> pickTool(t)
                        }
                    },
                    onColorOpen = { act { toggleColor() } },
                    onColorAnchor = { colorAnchor = it },
                    onLayers = {
                        act {
                            mode = "Draw"
                            sheetOpen = !sheetOpen
                        }
                    }
                )
            )
        } else {
        Column(Modifier.fillMaxSize()) {
            // with the top toolbar switched off the whole top strip goes, so the canvas can use the full screen
            if (!zen && toolsOn) Box(Modifier.fillMaxWidth().riseIn(rise = -16f)) { TopBar() }
            Box(Modifier.weight(1f).fillMaxWidth()) {
                CanvasArea(Modifier.fillMaxSize())
            }
            BottomArea()
        }
        }
        if (atcOn) {
            // Animatic mode: the Studio tool panels, layers and menus float over the whole screen, not just the small preview
            Box(Modifier.fillMaxSize()) {
                FloatingPanels()
                PanelMenus()
            }
            SheetHost()
        }
        if (atc) {
            if (moreOpen) MoreCard()
        } else {
            AnimatedVisibility(visible = moreOpen, enter = fadeIn(tween(120)), exit = fadeOut(tween(100))) {
                Box(
                    Modifier.fillMaxSize().clickable(interactionSource = remember { MutableInteractionSource() }, indication = null) { moreOpen = false }
                )
            }
            AnimatedVisibility(
                visible = moreOpen,
                modifier = Modifier.align(Alignment.TopEnd).padding(top = if (ownChrome) 66.dp else if (toolsOn) fdp(52f) else fdp(50f), end = if (ownChrome) 16.dp else 8.dp),
                enter = fadeIn(tween(140)) + scaleIn(tween(200), initialScale = 0.88f, transformOrigin = TransformOrigin(1f, 0f)),
                exit = fadeOut(tween(100)) + scaleOut(tween(120), targetScale = 0.9f, transformOrigin = TransformOrigin(1f, 0f))
            ) { ScaleToDevice(MoreCardMaxScale) { MoreCard() } }
        }
        FloatChip(anyFloating, Modifier.align(Alignment.TopCenter).padding(top = fdp(64f)))
        if (tourStep >= 0 && !zen && toolsOn && mode == "Draw" && transform == null) {
            val step = tourSteps[tourStep]
            val fromLeft = step.fromLeft
            val portraitScreen = LocalConfiguration.current.screenWidthDp < 600
            // a step that knows where its highlight is puts the card on the other side of the screen from it
            val placed: Modifier = when (step.spotFor(portraitScreen).takeIf { step.placed }) {
                TourSpot.Top -> Modifier.align(Alignment.TopEnd).padding(top = fdp(if (portraitScreen) 150f else 72f), end = 12.dp)
                TourSpot.Bottom -> Modifier.align(Alignment.TopCenter).padding(top = fdp(if (portraitScreen) 110f else 72f))
                TourSpot.Left -> Modifier.align(Alignment.CenterStart).padding(start = 84.dp)
                TourSpot.Right -> Modifier.align(Alignment.CenterEnd).padding(end = 96.dp)
                TourSpot.Center -> Modifier.align(Alignment.Center)
                null -> Modifier
                    .align(if (fromLeft) Alignment.TopStart else Alignment.TopEnd)
                    .padding(top = if (ownChrome) fdp(72f) else if (twoRows) fdp(104f) else fdp(62f), start = if (fromLeft) fdp(62f) else 0.dp, end = if (fromLeft) 0.dp else 12.dp)
            }
            TourCard(
                steps = tourSteps,
                step = tourStep,
                onNext = { if (tourStep >= tourSteps.lastIndex) endTour() else tourStep += 1 },
                onSkip = { endTour() },
                modifier = placed
            )
        }
        if (scanOpen) {
            BrushScanner(
                onAdd = { b ->
                    val made = vm.brushStore.add(b)
                    brushList = vm.brushStore.loadAll()
                    toolList = vm.brushStore.loadTools()
                    when (made.kind) {
                        "erase" -> { vm.brushStore.selectTool("erase", made.id); session.eraseBrush = made; toast("Added ${made.name} to My erasers") }
                        "smudge" -> { vm.brushStore.selectTool("smudge", made.id); session.smudgeBrush = made; toast("Added ${made.name} to My smudges") }
                        else -> {
                            vm.brushStore.select(made.id)
                            brushId = made.id
                            session.brush = made
                        }
                    }
                    scanOpen = false
                    brushesOpen = true
                },
                onClose = { scanOpen = false; brushesOpen = true }
            )
        }
        if (colorOpen) {
            ColorStudioOverlay(
                session.color, Swatches.map { it.toInt() }, { session.color = it },
                onPickFromCanvas = { colorOpen = false; mode = "Draw"; eyedrop = true },
                docked = atc
            ) { colorOpen = false }
        }
    }

    if (textOpen) {
        TextToolDialog(
            color = session.color,
            onCreate = { bmp -> textOpen = false; beginImport(bmp) },
            onDismiss = { textOpen = false }
        )
    }
}
