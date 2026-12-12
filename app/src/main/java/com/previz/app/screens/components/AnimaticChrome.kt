package com.previz.app.screens.components

import com.previz.app.datamodel.seconds
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.ui.semantics.Role
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.BoxScope
import androidx.activity.compose.BackHandler
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.gestures.detectVerticalDragGestures
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Lightbulb
import androidx.compose.material.icons.filled.Movie
import androidx.compose.material.icons.filled.Tune
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Contrast
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Menu
import androidx.compose.material.icons.filled.UnfoldLess
import androidx.compose.material.icons.filled.UnfoldMore
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.material.icons.filled.ClosedCaption
import androidx.compose.material.icons.filled.CropFree
import androidx.compose.material.icons.filled.Pause
import androidx.compose.material.icons.filled.LibraryMusic
import androidx.compose.material.icons.filled.FastForward
import androidx.compose.material.icons.filled.Straighten
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.DisposableEffect
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.togetherWith
import androidx.compose.animation.core.tween
import androidx.compose.animation.core.animateFloat
import androidx.compose.runtime.MutableState
import androidx.compose.runtime.compositionLocalOf
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.spring
import kotlinx.coroutines.delay
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.input.pointer.PointerEventPass
import androidx.compose.ui.input.pointer.changedToDown
import androidx.compose.ui.layout.positionInRoot
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.graphics.vector.PathParser
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.boundsInRoot
import androidx.compose.ui.layout.boundsInParent
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlin.math.roundToInt
import com.previz.app.datamodel.AppMode
import com.previz.app.ui.theme.Blue
import com.previz.app.datamodel.CamBox
import com.previz.app.helper.DrawSession
import com.previz.app.ui.theme.OutlineLine
import com.previz.app.datamodel.Panel
import com.previz.app.datamodel.Project
import com.previz.app.ui.theme.SliderTrack
import com.previz.app.ui.theme.Surface3
import com.previz.app.datamodel.Transitions
import com.previz.app.ui.theme.mono
import com.previz.app.ui.theme.panelSurface

internal val AtcAc: Color get() = Blue
internal val AtcAc2: Color get() = mono(Color(0xFF1B2352))
internal val AtcRed = Color(0xFFE5484D)
internal val AtcDash: Color get() = mono(Color(0xFF8C95FF))
internal val AtcPill = Color(0xFF15151B)
internal val AtcMuted = Color(0xFF9A9AA8)
internal val AtcDock = Color(0xFF101016)
internal val AtcLine: Color get() = SliderTrack
internal val AtcChip = Color(0xFF1A1A21)
internal val AtcChipText = Color(0xFFC9C9D4)
internal val AtcCard = Color(0xFF17171D)
internal val AtcOn = Color.White
internal val AtcAcText: Color get() = mono(Color(0xFF8C95FF))
internal val AtcHandle = Color(0xFF3A3A46)

private fun strokeIcon(d: String): ImageVector =
    ImageVector.Builder(defaultWidth = 24.dp, defaultHeight = 24.dp, viewportWidth = 24f, viewportHeight = 24f).addPath(
        PathParser().parsePathString(d).toNodes(),
        stroke = SolidColor(Color.White),
        strokeLineWidth = 2.4f,
        strokeLineCap = StrokeCap.Round,
        strokeLineJoin = StrokeJoin.Round
    ).build()

private fun fillIcon(d: String): ImageVector =
    ImageVector.Builder(defaultWidth = 24.dp, defaultHeight = 24.dp, viewportWidth = 24f, viewportHeight = 24f).addPath(
        PathParser().parsePathString(d).toNodes(),
        fill = SolidColor(Color.White)
    ).build()

private object AtcIcons {
    val Back = strokeIcon("M19 12H5M12 5l-7 7 7 7")
    val Undo = strokeIcon("M9 14L4 9l5-5M4 9h9a6 6 0 0 1 0 12h-3")
    val Redo = strokeIcon("M15 14l5-5-5-5M20 9h-9a6 6 0 0 0 0 12h3")
    val Export = strokeIcon("M12 3v12M7 8l5-5 5 5M5 14v6h14v-6")
    val Mic = strokeIcon("M12 3a3 3 0 0 0-3 3v6a3 3 0 0 0 6 0V6a3 3 0 0 0-3-3zM5 11a7 7 0 0 0 14 0M12 18v3")
    val Prev = strokeIcon("M6 5v14M19 5l-10 7 10 7z")
    val Next = strokeIcon("M18 5v14M5 5l10 7-10 7z")
    val Loop = strokeIcon("M17 3l3 3-3 3M4 11V9a3 3 0 0 1 3-3h13M7 21l-3-3 3-3M20 13v2a3 3 0 0 1-3 3H4")
    val Plus = strokeIcon("M12 5v14M5 12h14")
    val Brush = strokeIcon("M4 20c3 0 4-1 4-3l9-9-3-3-9 9c-2 0-1 4-1 6z")
    val Eraser = strokeIcon("M4 16l8-9 7 6-5 6H8z")
    val Lasso = strokeIcon("M4 10a8 6 0 1 0 16 0a8 6 0 1 0-16 0zM8 15c-1 3 0 5 3 5")
    val Fill = strokeIcon("M5 11l7-7 7 7-7 7zM19 15c1 2 2 3 2 4a2 2 0 0 1-4 0c0-1 1-2 2-4z")
    val Shots = strokeIcon("M4 6h16M4 12h16M4 18h16")
    val Inspector = strokeIcon("M4 6h10M18 6h2M4 12h4M12 12h8M4 18h12M20 18h0M16 4v4M10 10v4M18 16v4")
    val Timeline = strokeIcon("M3 5h18v14H3zM3 15h18M8 15v4")
    val Play = fillIcon("M7 4l13 8-13 8z")
    val Pause = fillIcon("M6 4h4v16H6zM14 4h4v16h-4z")
    val Clip = strokeIcon("M3 7h18v10H3zM8 7v10M16 7v10")
    val Cam = strokeIcon("M3 8h12v8H3zM15 11l6-3v8l-6-3")
    val Type = strokeIcon("M5 6h14M12 6v13M9 19h6")
    val Close = strokeIcon("M6 6l12 12M18 6L6 18")
    val View = strokeIcon("M2 12s4-7 10-7 10 7 10 7-4 7-10 7S2 12 2 12zM12 9a3 3 0 1 0 0 6 3 3 0 0 0 0-6z")
    val Check = strokeIcon("M5 12l5 5 9-10")
    val Layers = strokeIcon("M12 3l9 5-9 5-9-5zM3 13l9 5 9-5")
    val Cut = strokeIcon("M3 6h7v12H3zM14 6h7v12h-7z")
    val Dissolve = strokeIcon("M3 4h12v12H3zM9 8h12v12H9z")
    val Static = strokeIcon("M4 4h16v16H4zM12 10a2 2 0 1 0 0 4 2 2 0 0 0 0-4z")
    val Pan = strokeIcon("M3 12h18M7 8l-4 4 4 4M17 8l4 4-4 4")
    val Tilt = strokeIcon("M12 3v18M8 7l4-4 4 4M8 17l4 4 4-4")
    val ZoomIn = strokeIcon("M11 4a7 7 0 1 0 0 14 7 7 0 0 0 0-14zM21 21l-5-5M11 8v6M8 11h6")
    val Grid = strokeIcon("M4 4h6v6H4zM14 4h6v6h-6zM4 14h6v6H4zM14 14h6v6h-6z")
}

class AtcTool(val icon: ImageVector, val label: String, val selected: Boolean, val onClick: () -> Unit)

class AtcActions(
    val onBack: () -> Unit,
    val onUndo: () -> Unit,
    val onRedo: () -> Unit,
    val onExport: () -> Unit,
    val onModeOpen: () -> Unit,
    val onModeDismiss: () -> Unit,
    val onPickMode: (AppMode) -> Unit,
    val onMore: () -> Unit,
    val rec: RecState,
    val onPrevShot: () -> Unit,
    val onNextShot: () -> Unit,
    val onPlay: () -> Unit,
    val onLoop: () -> Unit,
    val onSelectShot: (Int) -> Unit,
    val onShotMenu: () -> Unit,
    /** Replaces the current shot with this edited copy. */
    val onChange: (Panel) -> Unit,
    /** True opens camera editing on the preview, false goes back to the picture. */
    val onCameraMode: (Boolean) -> Unit,
    val onEditing: (Int) -> Unit,
    val onPerform: () -> Unit,
    val onAddShot: () -> Unit,
    val onDeleteClip: () -> Unit,
    val onAddTrack: () -> Unit,
    /** Trims the shot by this many frames, following the Ripple setting. */
    val onTrim: (Int) -> Unit,
    val onDuplicateShot: () -> Unit,
    val onMarker: (String) -> Unit,
    val onRipple: (Boolean) -> Unit,
    val onSnap: (Boolean) -> Unit,
    val onTool: (Int) -> Unit,
    val onColorOpen: () -> Unit,
    val onColorAnchor: (Offset) -> Unit,
    val onLayers: () -> Unit,
    val onDeleteShot: () -> Unit = {}
)

private class AtcCtx(
    val session: DrawSession,
    val project: Project,
    val index: Int,
    val appMode: AppMode,
    val modeOpen: Boolean,
    val playing: Boolean,
    val playFrame: () -> Float,
    val loop: Boolean,
    val ripple: Boolean,
    val snap: Boolean,
    val layoutMode: Boolean,
    val editing: Int,
    val recording: Boolean,
    val clipSelected: Boolean,
    val tourId: String,
    val actions: AtcActions,
    val exportMenu: @Composable () -> Unit,
    val timeline: @Composable (Modifier) -> Unit,
    val safe: Boolean,
    val captions: Boolean,
    val drawOn: Boolean,
    val onSafe: () -> Unit,
    val onCaptions: () -> Unit,
    val showDock: Boolean,
    val dockCollapsed: Boolean,
    val dockDelta: Float,
    val onDockToggle: () -> Unit,
    val onDockDrag: (Float) -> Unit,
    val showShotsPanel: Boolean,
    val showInspectorPanel: Boolean,
    val onToggleShots: () -> Unit,
    val onToggleInspector: () -> Unit,
    val onToggleTimeline: () -> Unit,
    val moreTools: List<AtcTool>,
    val layersOn: Boolean,
    val tab: Int,
    val onTab: (Int) -> Unit,
    val strip: @Composable (Modifier, () -> Unit, @Composable (Modifier) -> Unit) -> Unit,
    val tlExpanded: Boolean,
    val onToggleExpanded: () -> Unit,
    val toolsOpen: Boolean,
    val onToolsOpen: (Boolean) -> Unit,
    val quickMenu: List<ActionTile>? = null,
    val onQuickMenuClose: () -> Unit = {},
    /** Wide layout: the shot actions (add, duplicate, move, merge, select, times, delete) shown straight in the right rail. */
    val shotTools: List<ActionTile> = emptyList(),
    /** True while select mode owns the wide layout's bottom action row: its tiles replace the whole row until Done. */
    val shotToolsReplace: Boolean = false,
    /** True while a card that came from the More tools list (Shapes and more, Filters...) is open. Tapping More tools then closes it. */
    val moreCardOpen: Boolean = false,
    val onMoreCardClose: () -> Unit = {}
) {
    val panel: Panel get() = project.panels[index]
    val fps: Int get() = project.fps
}

private fun Modifier.tourRing(on: Boolean, shape: Shape): Modifier = if (on) this.border(2.dp, Blue, shape) else this

/** 00:04.2 for a frame count. */
private fun clockTenths(frames: Float, fps: Int): String {
    val sec = (frames.coerceAtLeast(0f) / fps.coerceAtLeast(1))
    val whole = sec.toInt()
    return "%02d:%04.1f".format(whole / 60, (whole % 60) + (sec - whole))
}

@Composable
fun AnimaticChrome(
    session: DrawSession,
    project: Project,
    index: Int,
    appMode: AppMode,
    modeOpen: Boolean,
    playing: Boolean,
    playFrame: () -> Float,
    loop: Boolean,
    ripple: Boolean,
    snap: Boolean,
    layoutMode: Boolean,
    editing: Int,
    recording: Boolean,
    clipSelected: Boolean,
    tourId: String,
    actions: AtcActions,
    exportMenu: @Composable () -> Unit,
    timeline: @Composable (Modifier) -> Unit,
    strip: @Composable (Modifier, () -> Unit, @Composable (Modifier) -> Unit) -> Unit,
    canvas: @Composable (Modifier) -> Unit,
    modifier: Modifier = Modifier,
    showDock: Boolean = true,
    showShotsPanel: Boolean = true,
    showInspectorPanel: Boolean = true,
    onToggleShots: () -> Unit = {},
    onToggleInspector: () -> Unit = {},
    onToggleTimeline: () -> Unit = {},
    moreTools: List<AtcTool> = emptyList(),
    layersOn: Boolean = false,
    quickMenu: List<ActionTile>? = null,
    onQuickMenuClose: () -> Unit = {},
    shotTools: List<ActionTile> = emptyList(),
    shotToolsReplace: Boolean = false,
    /** The More tools list can be owned by the caller, so a card opened from it can come back to the list with its Back arrow. */
    toolsOpenState: Boolean? = null,
    onToolsOpenChange: ((Boolean) -> Unit)? = null,
    moreCardOpen: Boolean = false,
    onMoreCardClose: () -> Unit = {}
) {
    var dockDelta by rememberSaveable { mutableStateOf(0f) }
    var dockCollapsed by rememberSaveable { mutableStateOf(false) }
    var safe by remember { mutableStateOf(true) }
    var captions by remember { mutableStateOf(true) }
    var tab by rememberSaveable { mutableStateOf(0) }
    var tlExpanded by rememberSaveable { mutableStateOf(false) }
    var toolsOpenLocal by rememberSaveable { mutableStateOf(false) }
    val toolsOpen = toolsOpenState ?: toolsOpenLocal
    val setToolsOpen = { v: Boolean -> if (onToolsOpenChange != null) onToolsOpenChange(v) else toolsOpenLocal = v }
    val onTab = { t: Int ->
        val next = if (t == tab) 0 else t
        if (layoutMode && next != 1) actions.onCameraMode(false)
        tab = next
    }
    // Timeline page: the picture is free (draw anywhere, move, zoom and turn it). Shot and Editor pages: the picture is fixed.
    // The Timeline page's own view is kept aside while it is locked and comes back when you return to the Timeline.
    val locked = tab == 1 || tlExpanded
    var savedView by remember { mutableStateOf<DrawSession.SavedView?>(null) }
    LaunchedEffect(locked) {
        if (locked) {
            if (savedView == null) savedView = session.saveView()
            session.resetView()
            session.viewLocked = true
        } else {
            session.viewLocked = false
            savedView?.let { session.restoreView(it) }
            savedView = null
        }
    }
    DisposableEffect(Unit) { onDispose { session.viewLocked = false } }
    val c = AtcCtx(
        session, project, index, appMode, modeOpen, playing, playFrame, loop, ripple, snap, layoutMode, editing, recording,
        clipSelected, tourId, actions, exportMenu, timeline, safe, captions, !layoutMode,
        { safe = !safe }, { captions = !captions },
        showDock, dockCollapsed, dockDelta, { dockCollapsed = !dockCollapsed },
        { d -> dockCollapsed = false; dockDelta = (dockDelta + d).coerceIn(-130f, 300f) },
        showShotsPanel, showInspectorPanel, onToggleShots, onToggleInspector, onToggleTimeline, moreTools, layersOn,
        tab, onTab, strip, tlExpanded, { tlExpanded = !tlExpanded }, toolsOpen, setToolsOpen,
        quickMenu, onQuickMenuClose, shotTools, shotToolsReplace, moreCardOpen, onMoreCardClose
    )
    val optionsRow = remember { mutableStateOf(false) }
    val popoverBounds = remember { mutableStateOf(Rect.Zero) }
    val moreSlotBounds = remember { mutableStateOf(Rect.Zero) }
    val chromeOrigin = remember { mutableStateOf(Offset.Zero) }
    androidx.compose.runtime.CompositionLocalProvider(
        LocalOptionsRow provides optionsRow, LocalPopoverBounds provides popoverBounds, LocalMoreSlotBounds provides moreSlotBounds
    ) {
        BoxWithConstraints(
            modifier.fillMaxSize().imePadding()
                .then(
                    if (!toolsOpen) Modifier else Modifier.pointerInput(Unit) {
                        // The More tools popover closes on any tap outside it, but the tap is not used up: whatever was
                        // tapped (a tool, the color, a tab...) works straight away, with no second tap.
                        awaitPointerEventScope {
                            while (true) {
                                val ch = awaitPointerEvent(PointerEventPass.Initial).changes.firstOrNull() ?: continue
                                // the More tools button itself is left to toggle the popover, otherwise it would close on the press and reopen on the lift
                                if (ch.changedToDown() && !popoverBounds.value.contains(ch.position) && !moreSlotBounds.value.contains(ch.position + chromeOrigin.value)) setToolsOpen(false)
                            }
                        }
                    }
                )
                .onGloballyPositioned { chromeOrigin.value = it.positionInRoot() }
        ) {
            if (maxWidth < 600.dp) {
                PortraitLayout(c, maxHeight, canvas)
            } else {
                LandscapeLayout(c, maxWidth, maxHeight, canvas)
            }
            if (toolsOpen) MoreToolsPopover(c, maxWidth < 600.dp)
        }
    }
}

/** True while the timeline options row has taken the place of the action row. The options button toggles it. */
private val LocalOptionsRow = compositionLocalOf<MutableState<Boolean>> { mutableStateOf(false) }

/** Where the More tools popover is, in the chrome's own coordinates, so a tap on the popover itself is not a tap outside it. */
private val LocalMoreSlotBounds = compositionLocalOf<MutableState<Rect>> { mutableStateOf(Rect.Zero) }

private val LocalPopoverBounds = compositionLocalOf<MutableState<Rect>> { mutableStateOf(Rect.Zero) }

@Composable
private fun PortraitLayout(c: AtcCtx, maxHeight: Dp, canvas: @Composable (Modifier) -> Unit) {
    val a = c.actions
    val shape = RoundedCornerShape(topStart = 14.dp, topEnd = 14.dp)
    val full = c.tab == 0 && c.tlExpanded
    // Shot and Editor share one height, so the canvas sits in exactly the same place on both pages
    val tall = full || c.tab == 1
    val bottomH = if (tall) maxHeight * 0.62f else (maxHeight * 0.4f).coerceIn(300.dp, 380.dp)
    val menuBounds = androidx.compose.runtime.remember { androidx.compose.runtime.mutableStateOf(Rect.Zero) }
    val stripBounds = androidx.compose.runtime.remember { androidx.compose.runtime.mutableStateOf(Rect.Zero) }
    val timelineBounds = androidx.compose.runtime.remember { androidx.compose.runtime.mutableStateOf(Rect.Zero) }
    var rootOrigin by remember { mutableStateOf(Offset.Zero) }
    val menuOpen = c.quickMenu != null
    // the timeline options row (circled in the Editor) also closes when you tap anywhere outside it
    val optionsRow = LocalOptionsRow.current
    val optionsOpen = optionsRow.value
    // Timeline page: the canvas view is the whole screen, behind the bars, so the picture can be slid anywhere without
    // being cut off at the edge of the panel below. Shot and Editor keep the picture fixed in the space above the panel.
    val free = c.tab != 1 && !c.tlExpanded
    val rootH = maxHeight
    var slotTop by remember { mutableStateOf(0f) }
    androidx.compose.runtime.CompositionLocalProvider(LocalQuickMenuBounds provides menuBounds) {
    Box(
        Modifier.fillMaxSize()
            .onGloballyPositioned { rootOrigin = it.positionInRoot() }
            .then(
                if (!menuOpen && !optionsOpen) Modifier else Modifier.pointerInput(menuOpen, optionsOpen, c.clipSelected) {
                    // watch first, consume nothing: the tap still reaches whatever was tapped. The shot strip is left
                    // alone because tapping the current shot there toggles the menu itself.
                    awaitPointerEventScope {
                        while (true) {
                            val ch = awaitPointerEvent(PointerEventPass.Initial).changes.firstOrNull() ?: continue
                            if (!ch.changedToDown()) continue
                            val at = ch.position + rootOrigin
                            // with an audio clip selected, taps in the timeline are the clip's own (drag, trim handles, pick another)
                            val inTimeline = c.clipSelected && timelineBounds.value.contains(at)
                            if (!menuBounds.value.contains(at) && !stripBounds.value.contains(at) && !inTimeline) {
                                if (menuOpen) c.onQuickMenuClose()
                                if (optionsOpen) optionsRow.value = false
                            }
                        }
                    }
                }
            )
    ) {
    if (free) Preview(c, canvas, Modifier.fillMaxSize().padding(start = 12.dp, end = 12.dp), showView = false)
    // While the More tools popover is open a tap on the drawing area only closes it (no stray dot). The scrim sits under the
    // bars, so every button around it is tapped normally.
    if (free && c.toolsOpen) Box(Modifier.fillMaxSize().pointerInput(Unit) { detectTapGestures { c.onToolsOpen(false) } })
    Column(Modifier.fillMaxSize()) {
        // back, shot title, the drawing tools right here at the top, and the menu
        Row(
            Modifier.fillMaxWidth().padding(horizontal = 12.dp).padding(top = 8.dp, bottom = 8.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            CircleButton(AtcIcons.Back, "Back", a.onBack)
            Column(Modifier.widthIn(max = 78.dp)) {
                Text("Shot ${c.index + 1} of ${c.project.panels.size}", fontSize = 13.sp, fontWeight = FontWeight.SemiBold, maxLines = 1, softWrap = false, color = Color.White)
                Text("${c.panel.scene} \u00B7 ${seconds(c.project.totalFrames, c.fps)}s total", fontSize = 10.sp, color = AtcMuted, maxLines = 1, overflow = TextOverflow.Ellipsis)
            }
            Row(
                Modifier.weight(1f).height(48.dp)
                    .panelSurface(CircleShape, c.tourId == "atools", base = AtcPill).padding(horizontal = 4.dp),
                verticalAlignment = Alignment.CenterVertically
            ) { ToolItems(c, false, false, Modifier.weight(1f), divider = true) }
            CircleButton(Icons.Filled.Menu, "Menu", a.onMore)
        }
        // the canvas view fills all the free space, so the picture can be slid around inside it
        // The picture hangs just under the floating layers button. When there is more room than the picture
        // needs, the canvas view shrinks to the picture and the spare space goes below it instead of above.
        BoxWithConstraints(
            Modifier.weight(1f).fillMaxWidth().padding(start = 12.dp, end = 12.dp, top = 46.dp, bottom = 8.dp)
                .onGloballyPositioned { slotTop = it.positionInRoot().y - rootOrigin.y }
        ) {
            val wanted = maxWidth / c.project.aspect / 0.97f + 12.dp
            val top = slotTop
            val density = LocalDensity.current
            if (free) {
                // The picture starts exactly where it always hung (just under the layers button); baseY shifts it there from the
                // middle of the full screen view.
                val slotH = with(density) { maxHeight.toPx() }
                val picH = with(density) { wanted.toPx() }
                val viewH = with(density) { rootH.toPx() }
                SideEffect { c.session.baseY = top + minOf(picH, slotH) / 2f - viewH / 2f }
            } else {
                // Shot and Editor pages: the canvas view is exactly as tall as the picture needs (or the free space, if less)
                // and hangs at the top of the slot. No baseY shift is used here, so the picture can never be pushed out of
                // its view by a stale offset left over from the free Timeline page.
                SideEffect { c.session.baseY = 0f }
                Preview(c, canvas, Modifier.fillMaxWidth().height(minOf(wanted, maxHeight)), showView = false)
            }
            DisposableEffect(Unit) { onDispose { c.session.baseY = 0f } }
        }
        Column(Modifier.height(bottomH).fillMaxWidth()) {
            if (c.tab == 0 && !c.tlExpanded) {
                Spacer(Modifier.weight(1f))
                TransportRow(c, Modifier.padding(horizontal = 16.dp, vertical = 4.dp), mic = false)
                TimelineChips(c)
                c.strip(Modifier.fillMaxWidth().onGloballyPositioned { stripBounds.value = it.boundsInRoot() }.tourRing(c.tourId == "ttime" || c.tourId == "tshots", shape), c.onToggleExpanded) { m -> TimelineGear(c, m) }
                TabBar(c)
            } else {
                TransportRow(c, Modifier.padding(horizontal = 16.dp, vertical = 8.dp), mic = c.tab == 0 && c.tlExpanded)
                Box(Modifier.weight(1f).fillMaxWidth()) {
                    when (c.tab) {
                        1 -> Column(Modifier.fillMaxSize()) {
                            Box(Modifier.weight(1f)) { PaneScroll { ShotPane(c, false) } }
                            ShotChips(c)
                        }
                        else -> Column(Modifier.fillMaxSize().tourRing(c.tourId == "ttime" || c.tourId == "tshots", shape)) {
                            // taps inside the timeline never close the action row: clips and panels handle those themselves
                            c.timeline(Modifier.weight(1f).fillMaxWidth().onGloballyPositioned { timelineBounds.value = it.boundsInRoot() })
                            TimelineChips(c)
                        }
                    }
                }
                TabBar(c)
            }
        }
    }
    // layers button under the top toolbar strip (view options moved into the timeline gear menu)
    Row(
        Modifier.align(Alignment.TopEnd).padding(top = 62.dp, end = 12.dp).tourRing(c.tourId == "ttop", CircleShape),
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        CircleButton(AtcIcons.Layers, "Layers", a.onLayers, c.layersOn)
    }
    // brush size / opacity: horizontal, in the empty strip left of the layers button
    if (c.drawOn && !full && usesSize(c.session.tool)) {
        HSizeOpacityPill(c.session, Modifier.align(Alignment.TopEnd).padding(top = 67.dp, end = 64.dp), c.tourId == "asize")
    }
    }
    }
}

@Composable
private fun PaneScroll(content: @Composable () -> Unit) {
    Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(16.dp)) { content() }
}

@Composable
private fun TransportRow(c: AtcCtx, modifier: Modifier, mic: Boolean = false) {
    val a = c.actions
    Box(modifier.fillMaxWidth().tourRing(c.tourId == "tprev", RoundedCornerShape(28.dp))) {
        Column(Modifier.align(Alignment.CenterStart).padding(start = 6.dp)) {
            TimeText(c, 20.sp)
            Text("of ${clockTenths(c.project.totalFrames.toFloat(), c.fps)}", fontSize = 11.sp, color = AtcMuted)
        }
        Row(Modifier.align(Alignment.Center), verticalAlignment = Alignment.CenterVertically) {
            IconSlot(AtcIcons.Prev, "Previous shot", false, 20.dp, a.onPrevShot)
            PlayButton(c, 48.dp)
            IconSlot(AtcIcons.Next, "Next shot", false, 20.dp, a.onNextShot)
        }
        // loop sits on the right edge so previous, play and next stay exactly in the middle
        Row(Modifier.align(Alignment.CenterEnd), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
            IconSlot(AtcIcons.Loop, "Loop", c.loop, 20.dp, a.onLoop)
            if (mic) MicButton(a.rec)
        }
    }
}

@Composable
private fun TabBar(c: AtcCtx) {
    // The screen shows exactly one page, so exactly one tab is lit. The page is derived the same way
    // PortraitLayout picks its content: Shot wins, then the full timeline editor, otherwise the timeline.
    val page = when {
        c.tab == 1 -> 1
        c.tlExpanded -> 2
        else -> 0
    }
    // Each tap moves both pieces of state to a known combination, so tabs can never end up half-selected.
    fun go(target: Int) {
        if (target == page) return
        val wantTab = if (target == 1) 1 else 0
        if (c.tab != wantTab) c.onTab(if (wantTab == 1) 1 else c.tab) // onTab toggles: asking for the open tab closes it
        if (c.tlExpanded != (target == 2)) c.onToggleExpanded()
    }
    // floating outlined pill, no bar or divider behind it
    Row(
        Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 10.dp).height(72.dp)
            .panelSurface(CircleShape, c.tourId == "tinspect", base = AtcPill).padding(6.dp),
        horizontalArrangement = Arrangement.spacedBy(4.dp)
    ) {
        TabSegment("Timeline", AtcIcons.Timeline, page == 0, Modifier.weight(1f)) { go(0) }
        TabSegment("Shot", AtcIcons.Clip, page == 1, Modifier.weight(1f)) { go(1) }
        TabSegment("Editor", AtcIcons.Inspector, page == 2, Modifier.weight(1f)) { go(2) }
    }
}

/** One floating tab: icon over a label, blue when chosen, grey otherwise. */
@Composable
private fun TabSegment(label: String, icon: ImageVector, selected: Boolean, modifier: Modifier, onClick: () -> Unit) {
    val tint = if (selected) AtcAc else AtcIdle
    Column(
        modifier.fillMaxHeight().clip(CircleShape)
            .background(if (selected) AtcAc.copy(alpha = 0.14f) else Color.Transparent)
            .clickable(role = Role.Tab, onClick = onClick),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Icon(icon, null, tint = tint, modifier = Modifier.size(28.dp))
        Spacer(Modifier.height(4.dp))
        Text(
            label, fontSize = 13.sp, fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
            color = tint, maxLines = 1, softWrap = false
        )
    }
}

/**
 * The Shot page's pinned action row: the same tiles, spacing and position as the Editor's. The Shot menu button swaps it for the
 * panel actions (add, duplicate, move, merge, select, times, delete): they slide in from the right, where the button is, and the
 * action row slides out to the left. Tapping outside the row slides them back.
 */
@Composable
private fun ShotChips(c: AtcCtx) {
    val a = c.actions
    val tiles = c.quickMenu
    // keep the last tiles around so the panel actions can slide out instead of vanishing the moment the menu closes
    var lastTiles by remember { mutableStateOf<List<ActionTile>?>(null) }
    if (tiles != null) lastTiles = tiles
    AnimatedContent(
        targetState = tiles != null,
        transitionSpec = {
            val dir = if (targetState) 1 else -1
            (slideInHorizontally(tween(260)) { dir * it / 2 } + fadeIn(tween(200)))
                .togetherWith(slideOutHorizontally(tween(220)) { -dir * it / 2 } + fadeOut(tween(140)))
        },
        label = "shotActionRow"
    ) { showMenu ->
        val shown = lastTiles
        // 1 while this content is the one on screen, 0 while it slides out: the tiles shrink and fade with it
        val presence = transition.animateFloat(label = "shotPresence", transitionSpec = { tween(200) }) { if (it == androidx.compose.animation.EnterExitState.Visible) 1f else 0f }
        if (showMenu && shown != null) {
            QuickMenuRow(c, shown) { presence.value }
        } else {
            Row(
                Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 8.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp, Alignment.CenterHorizontally),
                verticalAlignment = Alignment.CenterVertically
            ) {
                SquareButton(AtcIcons.Undo, "Undo", a.onUndo)
                SquareButton(AtcIcons.Redo, "Redo", a.onRedo)
                SquareButton(Icons.Filled.Add, "Add shot", a.onAddShot)
                SquareButton(Icons.Filled.ContentCopy, "Duplicate shot", a.onDuplicateShot)
                SquareButton(Icons.Filled.Movie, "Shot menu", a.onShotMenu)
            }
        }
    }
}

@Composable
private fun TimelineChips(c: AtcCtx) {
    val optionsOpen = LocalOptionsRow.current.value
    val tiles = c.quickMenu
    // keep the last tiles so the panel (or select mode) actions can slide out instead of vanishing
    var lastTiles by remember { mutableStateOf<List<ActionTile>?>(null) }
    if (tiles != null) lastTiles = tiles
    // 0 = the action row, 1 = the timeline options, 2 = the panel / select mode actions
    val page = if (tiles != null) 2 else if (optionsOpen) 1 else 0
    // the options come in from the left, where their button is; the panel actions come in from the right, like the Shot page.
    // Whatever leaves slides out the opposite way, and its tiles shrink and fade as it goes.
    AnimatedContent(
        targetState = page,
        transitionSpec = {
            val fromLeft = targetState == 1 || (targetState == 0 && initialState == 2)
            val dir = if (fromLeft) -1 else 1
            (slideInHorizontally(tween(260)) { dir * it / 2 } + fadeIn(tween(200)))
                .togetherWith(slideOutHorizontally(tween(220)) { -dir * it / 2 } + fadeOut(tween(140)))
        },
        label = "timelineRows"
    ) { shown ->
        val presence = transition.animateFloat(label = "timelinePresence", transitionSpec = { tween(200) }) { if (it == androidx.compose.animation.EnterExitState.Visible) 1f else 0f }
        val shownTiles = lastTiles
        when {
            shown == 2 && shownTiles != null -> QuickMenuRow(c, shownTiles) { presence.value }
            shown == 1 -> OptionsRow(c) { presence.value }
            else -> Row(
                Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 8.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp, Alignment.CenterHorizontally),
                verticalAlignment = Alignment.CenterVertically
            ) {
                SquareButton(AtcIcons.Undo, "Undo", c.actions.onUndo)
                SquareButton(AtcIcons.Redo, "Redo", c.actions.onRedo)
                TimelineActions(c, showCollapse = false)
            }
        }
    }
}

/**
 * The timeline options as one row of icon tiles, built the same way as the Shot page's panel actions: equal tiles that fill the
 * row (no sideways scrolling), each popping in with a small bounce one after the other, and a press dips the tile. Lit tiles are
 * on. Hold a tile for its name.
 */
@Composable
private fun OptionsRow(c: AtcCtx, fixed: Boolean = false, presence: () -> Float = { 1f }) {
    val a = c.actions
    val row = LocalOptionsRow.current
    val close = { row.value = false }
    val bounds = LocalQuickMenuBounds.current
    Row(
        (if (fixed) Modifier else Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 8.dp))
            .onGloballyPositioned { bounds?.value = it.boundsInRoot() },
        horizontalArrangement = Arrangement.spacedBy(if (fixed) 8.dp else 4.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        // landscape dock: equal 54dp tiles in a row that scrolls, plus a close tile (the gear is not always on screen)
        val tm = if (fixed) Modifier.width(54.dp) else Modifier.weight(1f)
        if (fixed) PopTile(0, Icons.Filled.Close, "Close options", false, tm, presence) { close() }
        PopTile(0, Icons.Filled.Straighten, "Snap to markers", c.snap, tm, presence) { a.onSnap(!c.snap) }
        PopTile(1, Icons.Filled.FastForward, "Move later shots", c.ripple, tm, presence) { a.onRipple(!c.ripple) }
        PopTile(2, Icons.Filled.LibraryMusic, "Add audio track", false, tm, presence) { close(); a.onAddTrack() }
        PopTile(3, Icons.Filled.CropFree, "Safe areas", c.safe, tm, presence, c.onSafe)
        PopTile(4, Icons.Filled.ClosedCaption, "Captions", c.captions, tm, presence, c.onCaptions)
        PopTile(5, Icons.Filled.Lightbulb, "Onion skin", c.session.onionOn, tm, presence) { c.session.onionOn = !c.session.onionOn }
    }
}

/** One tile of the options row: pops in with a bounce after [n] * 35 ms, dips when pressed, lit when [on]. */
@Composable
private fun PopTile(n: Int, icon: ImageVector, description: String, on: Boolean, modifier: Modifier, presence: () -> Float, onClick: () -> Unit) {
    val shape = RoundedCornerShape(14.dp)
    val enter = remember { Animatable(0f) }
    LaunchedEffect(Unit) {
        delay(n * 35L)
        enter.animateTo(1f, spring(dampingRatio = 0.5f, stiffness = 380f))
    }
    val source = remember { androidx.compose.foundation.interaction.MutableInteractionSource() }
    val pressed by source.collectIsPressedAsState()
    val dip by androidx.compose.animation.core.animateFloatAsState(if (pressed) 0.92f else 1f, tween(90), label = "tileDip")
    HoldBox(description,
        modifier.height(46.dp)
            .graphicsLayer {
                val e = enter.value
                val x = presence()
                scaleX = (0.5f + 0.5f * e) * dip * (0.6f + 0.4f * x)
                scaleY = (0.5f + 0.5f * e) * dip * (0.6f + 0.4f * x)
                alpha = e.coerceIn(0f, 1f) * x
                translationY = (1f - e) * 14.dp.toPx()
            }
            .clickable(interactionSource = source, indication = null, onClick = onClick)
            .panelSurface(shape, base = if (on) AtcAc else AtcPill)
            .clip(shape),
        contentAlignment = Alignment.Center
    ) { Icon(icon, description, tint = if (on) AtcOn else Color.White, modifier = Modifier.size(20.dp)) }
}

/** Where the quick menu row is on screen, so a tap on the row itself is not treated as a tap outside it. */
private val LocalQuickMenuBounds = androidx.compose.runtime.compositionLocalOf<androidx.compose.runtime.MutableState<Rect>?> { null }

/** The panel actions as one small row of icon buttons that takes the place of the timeline controls. Tapping anywhere outside it closes it. */
@Composable
private fun QuickMenuRow(c: AtcCtx, tiles: List<ActionTile>, presence: () -> Float = { 1f }) {
    val bounds = LocalQuickMenuBounds.current
    Row(
        Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 8.dp)
            .onGloballyPositioned { bounds?.value = it.boundsInRoot() },
        horizontalArrangement = Arrangement.spacedBy(4.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        tiles.forEachIndexed { n, t ->
            val shape = RoundedCornerShape(14.dp)
            // each tile pops in with a small bounce, one after the other, when a panel is tapped; a press dips it like a panel
            val enter = remember { Animatable(0f) }
            LaunchedEffect(Unit) {
                delay(n * 35L)
                enter.animateTo(1f, spring(dampingRatio = 0.5f, stiffness = 380f))
            }
            Box(
                Modifier.weight(1f).height(46.dp)
                    .graphicsLayer {
                        val e = enter.value
                        val x = presence()
                        scaleX = (0.5f + 0.5f * e) * (0.6f + 0.4f * x)
                        scaleY = (0.5f + 0.5f * e) * (0.6f + 0.4f * x)
                        alpha = e.coerceIn(0f, 1f) * x
                        translationY = (1f - e) * 14.dp.toPx()
                    }
                    .panelTap(false, t.onClick)
                    .panelSurface(shape, base = if (t.danger) Color(0xFF3A1D22) else if (t.on) AtcAc else AtcPill)
                    .clip(shape),
                contentAlignment = Alignment.Center
            ) {
                Icon(t.icon, t.label, tint = if (t.danger) AtcRed else if (t.on) AtcOn else Color.White, modifier = Modifier.size(20.dp))
                // a small count in the corner, for example how many panels are selected
                t.badge?.let {
                    Text(it, fontSize = 10.sp, fontWeight = FontWeight.Bold, color = AtcAcText,
                        modifier = Modifier.align(Alignment.TopEnd).padding(top = 3.dp, end = 6.dp))
                }
            }
        }
    }
}

@Composable
private fun TimelineActions(c: AtcCtx, showCollapse: Boolean = true) {
    val a = c.actions
    var open by remember { mutableStateOf(false) }
    if (showCollapse) {
        // wide layout dock row, left to right: options, the shot actions, the full timeline toggle, and record last (easiest to hold)
        // select mode: its actions take the whole row's place until Done, like the phone's bottom action row
        if (c.shotToolsReplace && c.shotTools.isNotEmpty()) {
            c.shotTools.forEach { ShotToolChip(it) }
            return
        }
        val row = LocalOptionsRow.current
        IconChip(Icons.Filled.Tune, "Timeline options", on = row.value) { row.value = !row.value }
        if (row.value) {
            // the options swap the shot actions for the timeline options
            OptionsRow(c, fixed = true)
        } else {
            if (c.clipSelected) IconChip(Icons.Filled.Delete, "Delete clip", on = true, color = AtcRed, onClick = a.onDeleteClip)
            if (c.shotTools.isNotEmpty()) {
                c.shotTools.forEach { ShotToolChip(it) }
            } else {
                IconChip(Icons.Filled.Add, "Add shot", onClick = a.onAddShot)
                IconChip(Icons.Filled.ContentCopy, "Duplicate shot", onClick = a.onDuplicateShot)
                IconChip(Icons.Filled.Delete, "Delete shot", tint = if (c.project.panels.size > 1) AtcRed else AtcMuted) {
                    if (c.project.panels.size > 1) a.onDeleteShot()
                }
            }
        }
        IconChip(if (c.tlExpanded) Icons.Filled.UnfoldLess else Icons.Filled.UnfoldMore, if (c.tlExpanded) "Collapse timeline" else "Full timeline editor", on = c.tlExpanded) { c.onToggleExpanded() }
        MicButton(a.rec)
        return
    }
    if (c.clipSelected) IconChip(Icons.Filled.Delete, "Delete clip", on = true, color = AtcRed, onClick = a.onDeleteClip)
    IconChip(Icons.Filled.Add, "Add shot", onClick = a.onAddShot)
    if (c.tlExpanded) {
        // the full timeline has no shot strip, so duplicate and the options stay here
        IconChip(Icons.Filled.ContentCopy, "Duplicate shot", onClick = a.onDuplicateShot)
        val row = LocalOptionsRow.current
        IconChip(Icons.Filled.Tune, "Timeline options", on = row.value) { row.value = !row.value }
    } else {
        // with the shot strip showing: duplicate here (same row as the Shot and Editor pages), options live in the strip
        // (onion skin is in them), and the last button deletes the shot
        IconChip(Icons.Filled.ContentCopy, "Duplicate shot", onClick = a.onDuplicateShot)
        IconChip(Icons.Filled.Delete, "Delete shot", tint = if (c.project.panels.size > 1) AtcRed else AtcMuted) {
            if (c.project.panels.size > 1) a.onDeleteShot()
        }
    }
}


/** One shot action as a dock tile: danger ones are red, lit ones are on, and a count (picked shots) shows in the corner. */
@Composable
private fun ShotToolChip(t: ActionTile) {
    Box {
        IconChip(t.icon, t.label, on = t.on, tint = if (t.danger) AtcRed else Color.White, onClick = t.onClick)
        t.badge?.let {
            Text(it, fontSize = 10.sp, fontWeight = FontWeight.Bold, color = Color.White,
                modifier = Modifier.align(Alignment.TopEnd).padding(top = 2.dp, end = 3.dp).clip(CircleShape).background(AtcAc).padding(horizontal = 5.dp, vertical = 1.dp))
        }
    }
}

/** The options button at the top of the shot strip's left column. It swaps the action row for the options row and back. */
@Composable
private fun TimelineGear(c: AtcCtx, modifier: Modifier) {
    val row = LocalOptionsRow.current
    Box(
        modifier.clip(RoundedCornerShape(8.dp)).background(if (row.value) Blue else Surface3).clickable { row.value = !row.value },
        contentAlignment = Alignment.Center
    ) { Icon(Icons.Filled.Tune, "Timeline options", tint = Color.White, modifier = Modifier.size(17.dp)) }
}

private val SquareShape = RoundedCornerShape(10.dp)

/** Rounded-square action button, the same tile shape as the Liquify buttons. */
@Composable
private fun SquareButton(icon: ImageVector, description: String, onClick: () -> Unit) {
    HoldBox(description,
        Modifier.size(width = 54.dp, height = 46.dp).panelSurface(SquareShape, base = AtcPill).clip(SquareShape).clickable(onClick = onClick),
        contentAlignment = Alignment.Center
    ) { Icon(icon, description, tint = Color.White, modifier = Modifier.size(20.dp)) }
}

@Composable
private fun IconChip(icon: ImageVector, description: String, on: Boolean = false, color: Color = AtcAc, tint: Color = Color.White, onClick: () -> Unit) {
    HoldBox(description,
        Modifier.size(width = 54.dp, height = 46.dp).panelSurface(SquareShape, base = if (on) color else AtcPill).clip(SquareShape).clickable(onClick = onClick),
        contentAlignment = Alignment.Center
    ) { Icon(icon, description, tint = if (on) AtcOn else tint, modifier = Modifier.size(20.dp)) }
}



@Composable
private fun MicButton(rec: RecState) {
    val grow by androidx.compose.animation.core.animateFloatAsState(if (rec.active) 1.18f + rec.level / 400f else 1f, label = "mic")
    Box(
        Modifier
            .size(44.dp)
            .graphicsLayer { scaleX = grow; scaleY = grow }
            .clip(CircleShape)
            .background(if (rec.active) Color(0xFFB3282D) else AtcRed)
            .pointerInput(rec) {
                detectTapGestures(onPress = {
                    rec.press()
                    tryAwaitRelease()
                    rec.release()
                })
            },
        contentAlignment = Alignment.Center
    ) { Icon(AtcIcons.Mic, "Hold to record", tint = Color.White, modifier = Modifier.size(20.dp)) }
}

@Composable
private fun LandscapeLayout(c: AtcCtx, maxWidth: Dp, maxHeight: Dp, canvas: @Composable (Modifier) -> Unit) {
    val a = c.actions
    val panelOpen = c.tab == 1
    val dockBase = if (c.tlExpanded) (maxHeight * 0.34f).coerceIn(150.dp, 280.dp) else 170.dp
    // the timeline toggle folds the dock down to its transport and action row; the row itself always stays
    val dockH = dockHeightOf(dockBase, c.dockDelta, c.dockCollapsed || !c.showDock, 84.dp, maxHeight * 0.7f)
    Column(Modifier.fillMaxSize()) {
        Box(Modifier.fillMaxWidth().padding(horizontal = 16.dp).padding(top = 8.dp, bottom = 4.dp).height(48.dp)) {
            Row(Modifier.align(Alignment.CenterStart), verticalAlignment = Alignment.CenterVertically) {
                CircleButton(AtcIcons.Back, "Back", a.onBack)
                Spacer(Modifier.width(14.dp))
                Column {
                    Text("Shot ${c.index + 1} of ${c.project.panels.size}", fontSize = 17.sp, fontWeight = FontWeight.SemiBold, maxLines = 1, softWrap = false, color = Color.White)
                    Text(
                        "${c.panel.scene} \u00B7 ${clockTenths(c.project.totalFrames.toFloat(), c.fps)} total", fontSize = 12.sp, color = AtcMuted,
                        maxLines = 1, overflow = TextOverflow.Ellipsis
                    )
                }
            }
            Row(Modifier.align(Alignment.CenterEnd), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                // the Shot panel and the timeline show / hide buttons sit in the top bar, just left of undo / redo
                Row(
                    Modifier.panelSurface(RoundedCornerShape(26.dp), base = AtcPill).padding(3.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    IconSlot(AtcIcons.Clip, "Shot", c.tab == 1, 20.dp) { c.onTab(1) }
                    IconSlot(AtcIcons.Timeline, "Show or hide the timeline", c.showDock, 20.dp, c.onToggleTimeline)
                }
                Row(
                    Modifier.panelSurface(RoundedCornerShape(26.dp), c.tourId == "ttop", base = AtcPill).padding(3.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    if (c.drawOn) {
                        IconSlot(AtcIcons.Undo, "Undo", false, 20.dp, a.onUndo)
                        IconSlot(AtcIcons.Redo, "Redo", false, 20.dp, a.onRedo)
                    }
                    // layers sit here, where the export button was (export and sharing now live in the Menu)
                    IconSlot(AtcIcons.Layers, "Layers", c.layersOn, 20.dp, a.onLayers)
                    IconSlot(Icons.Filled.Menu, "Menu", false, 20.dp, a.onMore)
                }
            }
        }
        Row(Modifier.weight(1f).fillMaxWidth().padding(horizontal = 12.dp, vertical = 4.dp), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            if (c.drawOn) DrawRail(c)
            Box(Modifier.weight(1f).fillMaxHeight()) {
                SideEffect { c.session.baseY = 0f }
                Preview(c, canvas, Modifier.fillMaxSize(), showView = false)
            }
            // brush size and opacity: one upright pill, top aligned. Just left of the Shot panel while it is open,
            // and at the far right edge of the screen when the panel is closed.
            if (c.drawOn && usesSize(c.session.tool)) VSizeOpacityPill(c.session, Modifier.align(Alignment.Top), c.tourId == "asize")
            if (panelOpen) SidePanel(c)
        }
        Dock(c, Modifier.fillMaxWidth().height(dockH))
    }
}

@Composable
private fun SidePanel(c: AtcCtx) {
    val shape = RoundedCornerShape(18.dp)
    Column(
        Modifier.width(264.dp).fillMaxHeight().clip(shape).background(AtcDock).border(1.dp, AtcLine, shape)
            .tourRing(c.tourId == "tinspect", shape)
    ) {
        Row(Modifier.fillMaxWidth().padding(start = 16.dp, end = 4.dp, top = 4.dp), verticalAlignment = Alignment.CenterVertically) {
            Text("Shot", fontSize = 14.sp, fontWeight = FontWeight.SemiBold, color = Color.White, modifier = Modifier.weight(1f))
            IconSlot(AtcIcons.Close, "Close panel", false, 18.dp) { c.onTab(c.tab) }
        }
        Column(Modifier.weight(1f).verticalScroll(rememberScrollState()).padding(horizontal = 16.dp).padding(bottom = 16.dp)) {
            ShotPane(c, true, stripOnTop = true)
        }
    }
}

@Composable
private fun DrawRail(c: AtcCtx) {
    val s = c.session
    BoxWithConstraints(Modifier.fillMaxHeight()) {
        Row(Modifier.fillMaxHeight(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            Column(
                Modifier.width(56.dp).fillMaxHeight().panelSurface(RoundedCornerShape(28.dp), c.tourId == "atools", base = AtcPill)
                    .verticalScroll(rememberScrollState()).padding(vertical = 6.dp),
                verticalArrangement = Arrangement.spacedBy(2.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) { ToolItems(c, false, false, Modifier.fillMaxWidth(), expandMore = true) }
        }
    }
}

private fun usesSize(tool: Int): Boolean = tool == 0 || tool == 1 || tool == 5

@Composable
private fun ToolItems(c: AtcCtx, labels: Boolean, withLayers: Boolean, modifier: Modifier, divider: Boolean = false, expandMore: Boolean = false) {
    val a = c.actions
    val t = c.session.tool
    ToolSlot(AtcIcons.Brush, "Brush", t == 0, modifier, labels) { a.onTool(0) }
    ToolSlot(AtcIcons.Eraser, "Eraser", t == 1, modifier, labels) { a.onTool(1) }
    ToolSlot(AtcIcons.Lasso, "Lasso", t == 2, modifier, labels) { a.onTool(2) }
    ToolSlot(AtcIcons.Fill, "Fill", t == 3, modifier, labels) { a.onTool(3) }
    ColorSlot(c, modifier, labels)
    if (withLayers) ToolSlot(AtcIcons.Layers, "Layers", c.layersOn, modifier, labels, a.onLayers)
    if (divider) Box(Modifier.padding(horizontal = 2.dp).width(1.dp).height(24.dp).background(OutlineLine))
    if (expandMore) {
        // landscape: the extra tools sit in the toolbar itself (no More tools popover)
        Box(Modifier.fillMaxWidth().padding(vertical = 4.dp), contentAlignment = Alignment.Center) {
            Box(Modifier.size(width = 24.dp, height = 1.dp).background(AtcLine))
        }
        c.moreTools.forEach { m -> ToolSlot(m.icon, m.label, m.selected, modifier, labels) { m.onClick() } }
    } else MoreSlot(c, modifier, labels)
}

private val AtcLime: Color get() = Blue
private val AtcIdle = Color(0xFFA9A9B3)

@Composable
private fun ToolSlot(icon: ImageVector, label: String, selected: Boolean, modifier: Modifier, showLabel: Boolean, onClick: () -> Unit) {
    val tint = if (selected) AtcLime else AtcIdle
    val hold = rememberHoldLabel()
    Column(
        modifier.onGloballyPositioned { ToolAnchors.bounds[label] = it.boundsInRoot() }
            .clip(RoundedCornerShape(14.dp)).clickable(onClick = onClick).holdLabel(hold).padding(vertical = 6.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(3.dp)
    ) {
        Box(Modifier.fillMaxWidth().height(28.dp), contentAlignment = Alignment.Center) {
            Icon(icon, label, tint = tint, modifier = Modifier.size(24.dp))
        }
        if (showLabel) Text(label, fontSize = 11.sp, fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium, color = tint, maxLines = 1, softWrap = false)
        if (!showLabel) HoldLabelPopup(hold, label)
    }
}

@Composable
private fun ColorSlot(c: AtcCtx, modifier: Modifier, showLabel: Boolean) {
    val hold = rememberHoldLabel()
    Column(
        modifier.onGloballyPositioned { ToolAnchors.bounds["Color"] = it.boundsInRoot() }
            .clip(RoundedCornerShape(14.dp)).clickable(onClick = c.actions.onColorOpen).holdLabel(hold).padding(vertical = 4.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Box(Modifier.fillMaxWidth().height(28.dp), contentAlignment = Alignment.Center) {
            Box(
                Modifier.size(24.dp).clip(CircleShape).background(Color(c.session.color)).border(2.dp, AtcIdle, CircleShape)
                    .onGloballyPositioned { c.actions.onColorAnchor(it.boundsInRoot().center) }
            )
        }
        if (showLabel) Text("Color", fontSize = 11.sp, fontWeight = FontWeight.Medium, color = AtcIdle, maxLines = 1, softWrap = false)
        if (!showLabel) HoldLabelPopup(hold, "Color")
    }
}

@Composable
private fun MoreSlot(c: AtcCtx, modifier: Modifier, showLabel: Boolean) {
    val slot = LocalMoreSlotBounds.current
    Box(modifier.onGloballyPositioned { slot.value = it.boundsInRoot() }) {
        ToolSlot(AtcIcons.Grid, "More tools", c.toolsOpen || c.moreCardOpen || c.moreTools.any { it.selected }, Modifier.fillMaxWidth(), showLabel) {
            // a card from the list is open: the button closes it (like the tablet rail's toggle) instead of stacking the list on top of it
            if (c.moreCardOpen && !c.toolsOpen) c.onMoreCardClose() else c.onToolsOpen(!c.toolsOpen)
        }
    }
}

/**
 * The extra tools as a floating grid, like a toolbox popover: icon over label tiles in a rounded card that sits
 * just above the tool bar. Tapping outside the card or the back button closes it.
 */
@Composable
private fun BoxScope.MoreToolsPopover(c: AtcCtx, portrait: Boolean) {
    val close = { c.onToolsOpen(false) }
    val bounds = LocalPopoverBounds.current
    BackHandler(onBack = close)
    // wide screens keep the full-screen backdrop; phones use the scrim under the bars (see PortraitLayout)
    if (!portrait) Box(
        Modifier.fillMaxSize()
            .pointerInput(Unit) { detectTapGestures { close() } }
    )
    // phone: hangs under the More tools button, with the same card look and width as the Fill and Lasso panels
    val place = if (portrait) phoneDockPlaceUnder("More tools", ToolCardWidth)
    else Modifier.align(Alignment.CenterStart).padding(start = 84.dp)
    FloatingCard(
        "More tools", close,
        place.onGloballyPositioned { bounds.value = it.boundsInParent() }.width(ToolCardWidth),
        maxHeight = 420.dp
    ) {
        // the same one-column list as Shapes and more: one 38dp row per tool, hairlines between, the picked tool highlighted
        ListGroup {
            c.moreTools.forEachIndexed { i, t ->
                if (i > 0) ListDivider()
                ListRow(t.label, on = t.selected, leading = { IconLead(t.icon) }) { close(); t.onClick() }
            }
        }
    }
}

// ---------------------------------------------------------------- shared parts

/** The preview: the canvas, then the safe area frame and the caption on top. Touches are blocked unless drawing or editing the camera. */
@Composable
private fun Preview(c: AtcCtx, canvas: @Composable (Modifier) -> Unit, modifier: Modifier, showView: Boolean = true) {
    // clipToBounds: the safe area frame follows a tilted or zoomed picture and must not be drawn over the timeline or the panels below
    Box(modifier.clipToBounds()) {
        canvas(Modifier.fillMaxSize())
        if (!c.layoutMode && !c.drawOn) Box(Modifier.fillMaxSize().pointerInput(Unit) {})
        if (!c.layoutMode) {
            BoxWithConstraints(Modifier.fillMaxSize()) {
                val aspect = c.project.aspect
                val fitW = if (maxWidth / maxHeight > aspect) maxHeight * aspect else maxWidth
                val fitH = fitW / aspect
                Box(
                    Modifier.align(Alignment.Center).size(fitW * 0.97f, fitH * 0.97f).graphicsLayer {
                        // the guides follow the picture when it is moved, zoomed or turned
                        translationX = c.session.offset.x
                        translationY = c.session.offset.y + c.session.baseY
                        scaleX = c.session.scale
                        scaleY = c.session.scale
                        rotationZ = c.session.rot
                    }
                ) {
                    if (c.safe) {
                        Canvas(Modifier.fillMaxSize()) {
                            val ix = size.width * 0.05f
                            val iy = size.height * 0.05f
                            drawRect(
                                AtcDash, Offset(ix, iy), Size(size.width - 2 * ix, size.height - 2 * iy),
                                style = Stroke(1.5.dp.toPx(), pathEffect = PathEffect.dashPathEffect(floatArrayOf(10.dp.toPx(), 6.dp.toPx())))
                            )
                        }
                    }
                    if (c.captions && c.panel.dialogue.isNotBlank()) {
                        Text(
                            "\u201C${c.panel.dialogue}\u201D", fontSize = 13.sp, color = Color(0xFFF2F2F6), maxLines = 2,
                            modifier = Modifier.align(Alignment.BottomCenter).padding(bottom = 16.dp)
                                .clip(RoundedCornerShape(6.dp)).background(Color(0xD90B0B10)).padding(horizontal = 10.dp, vertical = 4.dp)
                        )
                    }
                }
            }
        }
    }
}


@Composable
private fun HSizeOpacityPill(s: DrawSession, modifier: Modifier, ring: Boolean = false) {
    Row(
        modifier.panelSurface(RoundedCornerShape(24.dp), ring, base = AtcPill).padding(horizontal = 8.dp, vertical = 6.dp),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        HPillSlider(s.sizeFrac, { s.sizeFrac = it }, Icons.Filled.Edit, "Brush size", 110.dp, valueLabel = { "${s.brushPx().roundToInt()} px" }, onActive = { s.adjustingBrush = it })
        HPillSlider(s.opacity, { s.opacity = it.coerceAtLeast(0.05f) }, Icons.Filled.Contrast, "Opacity", 110.dp, valueLabel = { "${(s.opacity * 100).roundToInt()}%" }, onActive = { s.adjustingBrush = it })
    }
}

/**
 * Brush size and opacity as one slim upright pill: the horizontal pill turned a quarter turn. Opacity is the top
 * track and size the bottom one, each filling upward from its bottom end, with the value written inside the track.
 * The tracks share the height that is free beside the canvas, so the pill never runs off a small screen.
 */
@Composable
private fun VSizeOpacityPill(s: DrawSession, modifier: Modifier, ring: Boolean = false) {
    BoxWithConstraints(modifier.fillMaxHeight()) {
        val h = ((maxHeight - 40.dp) / 2).coerceIn(80.dp, 150.dp)
        Column(
            Modifier.panelSurface(RoundedCornerShape(24.dp), ring, base = AtcPill).padding(horizontal = 6.dp, vertical = 6.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            VPillSlider(s.opacity, { s.opacity = it.coerceAtLeast(0.05f) }, Icons.Filled.Contrast, "Opacity", h, valueLabel = { "${(s.opacity * 100).roundToInt()}%" }, onActive = { s.adjustingBrush = it })
            VPillSlider(s.sizeFrac, { s.sizeFrac = it }, Icons.Filled.Edit, "Brush size", h, valueLabel = { "${s.brushPx().roundToInt()} px" }, onActive = { s.adjustingBrush = it })
        }
    }
}

/** Thumbnails of every shot for quick viewing and switching, with an add tile at the end. */
@Composable
private fun PanelStrip(c: AtcCtx) {
    val a = c.actions
    val listState = rememberLazyListState()
    LaunchedEffect(c.index) { listState.animateScrollToItem((c.index - 1).coerceAtLeast(0)) }
    Row(Modifier.fillMaxWidth().padding(bottom = 6.dp), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
        Label("SHOTS \u00B7 ${c.project.panels.size}")
        // the duration of the selected shot, in the same badge look as the time on each shot
        Text(
            "${seconds(c.panel.frames, c.fps)}s", fontSize = 10.sp, color = Color.White, maxLines = 1,
            modifier = Modifier.clip(RoundedCornerShape(5.dp)).background(Color(0xB3000000)).padding(horizontal = 5.dp, vertical = 1.dp)
        )
    }
    LazyRow(state = listState, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        itemsIndexed(c.project.panels) { i, p ->
            val sel = i == c.index
            val shape = RoundedCornerShape(10.dp)
            Box(
                Modifier.panelTap(sel) { a.onSelectShot(i) }.size(width = 96.dp, height = 60.dp).clip(shape).background(AtcCard)
                    .border(if (sel) 2.dp else 1.dp, if (sel) AtcAc else AtcLine, shape)
            ) {
                PanelImage(p.thumb, Modifier.fillMaxSize(), 160)
                Text(
                    "${i + 1}", fontSize = 11.sp, fontWeight = FontWeight.Bold, color = Color.White,
                    modifier = Modifier.align(Alignment.BottomStart).padding(4.dp).clip(RoundedCornerShape(5.dp))
                        .background(Color(0xB3000000)).padding(horizontal = 6.dp, vertical = 1.dp)
                )
                Text(
                    "${seconds(p.frames, c.fps)}s", fontSize = 10.sp, color = Color.White,
                    modifier = Modifier.align(Alignment.BottomEnd).padding(4.dp).clip(RoundedCornerShape(5.dp))
                        .background(Color(0xB3000000)).padding(horizontal = 5.dp, vertical = 1.dp)
                )
            }
        }
        item {
            HoldBox("Add shot",
                Modifier.size(width = 60.dp, height = 60.dp).clip(RoundedCornerShape(10.dp)).background(AtcChip).clickable(onClick = a.onAddShot),
                contentAlignment = Alignment.Center
            ) { Icon(Icons.Filled.Add, "Add shot", tint = AtcChipText, modifier = Modifier.size(24.dp)) }
        }
    }
}

@Composable
private fun ShotPane(c: AtcCtx, compact: Boolean, stripOnTop: Boolean = !compact) {
    val a = c.actions
    val p = c.panel
    if (stripOnTop) {
        // the shots list is not a column of its own: it lives at the top of the Shot page (portrait and landscape)
        Column(if (compact) Modifier.tourRing(c.tourId == "tshots", RoundedCornerShape(12.dp)) else Modifier) { PanelStrip(c) }
        Spacer(Modifier.height(16.dp))
    }
    CameraPane(c, compact)
    Spacer(Modifier.height(20.dp))
    TextPane(c)
    Label("NOTES", Modifier.padding(top = 16.dp, bottom = 6.dp))
    SmallField(p.notes, { a.onChange(p.copy(notes = it)) }, "Action and notes", Modifier.fillMaxWidth())
    if (compact && c.shotTools.isEmpty()) ChipButton("Shot menu", small = true, modifier = Modifier.padding(top = 16.dp), onClick = a.onShotMenu)
}

/** Transition and camera move share one row: two small labelled groups side by side, split by a divider. */
@Composable
private fun CameraPane(c: AtcCtx, compact: Boolean) {
    val a = c.actions
    val p = c.panel
    val gap = if (compact) 6.dp else 8.dp
    Row(
        Modifier.padding(top = 16.dp).horizontalScroll(rememberScrollState()),
        verticalAlignment = Alignment.Bottom
    ) {
        Column {
            Label("TRANSITION", Modifier.padding(bottom = 6.dp))
            IconChoiceRow(Transitions.map { it to (if (it == "Cut") AtcIcons.Cut else AtcIcons.Dissolve) }, p.transition, compact, scrollable = false) { a.onChange(p.copy(transition = it)) }
        }
        Box(
            Modifier.padding(horizontal = 10.dp).width(1.dp).height(if (compact) CHOICE_H_COMPACT else CHOICE_H).background(AtcLine)
        )
        Column {
            Label("CAMERA MOVE", Modifier.padding(bottom = 6.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(gap)) {
                IconChoiceRow(listOf("Static" to AtcIcons.Static, "Pan" to AtcIcons.Pan, "Zoom" to AtcIcons.ZoomIn, "Tilt" to AtcIcons.Tilt), if (p.camMove == "None") "Static" else p.camMove, compact, scrollable = false) { name ->
                    val move = if (name == "Static") "None" else name
                    a.onChange(
                        when (move) {
                            "Zoom" -> p.copy(camMove = move, camStart = CamBox(0.5f, 0.5f, 1f), camEnd = CamBox(0.5f, 0.5f, 0.6f), camKeys = emptyList())
                            "Pan" -> p.copy(camMove = move, camStart = CamBox(0.35f, 0.5f, 0.7f), camEnd = CamBox(0.65f, 0.5f, 0.7f), camKeys = emptyList())
                            "Tilt" -> p.copy(camMove = move, camStart = CamBox(0.5f, 0.35f, 0.7f), camEnd = CamBox(0.5f, 0.65f, 0.7f), camKeys = emptyList())
                            else -> p.copy(camMove = move, camKeys = emptyList())
                        }
                    )
                }
                ChoiceIcon(AtcIcons.Cam, "Edit camera", on = c.layoutMode, small = compact, caption = "Frame") { a.onCameraMode(!c.layoutMode) }
            }
        }
    }
    if (c.layoutMode) {
        Row(Modifier.padding(top = 10.dp).horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
            ChipButton("Start", on = c.editing == 0, small = compact) { a.onEditing(0) }
            ChipButton("End", on = c.editing == 1, small = compact) { a.onEditing(1) }
            ChipButton(if (c.recording) "Stop" else "Perform", on = c.recording, small = compact, color = AtcRed, onClick = a.onPerform)
        }
        Text("Drag the box on the preview to frame the shot", fontSize = 11.sp, color = AtcMuted, modifier = Modifier.padding(top = 10.dp))
    }
}

@Composable
private fun TextPane(c: AtcCtx) {
    val a = c.actions
    val p = c.panel
    Label("CHARACTER", Modifier.padding(bottom = 6.dp))
    SmallField(p.character, { a.onChange(p.copy(character = it)) }, "Character", Modifier.fillMaxWidth(), singleLine = true)
    Label("LINE", Modifier.padding(top = 16.dp, bottom = 6.dp))
    SmallField(p.dialogue, { a.onChange(p.copy(dialogue = it)) }, "Line", Modifier.fillMaxWidth())
}

/**
 * A chip with the icon on top and its name written underneath, so the choice is readable without press and hold.
 * [label] stays the content description (and the hold popup); [caption] is the short text shown on the chip.
 */
@Composable
private fun ChoiceIcon(icon: ImageVector, label: String, on: Boolean = false, small: Boolean = false, caption: String = label, onClick: () -> Unit) {
    val height = if (small) CHOICE_H_COMPACT else CHOICE_H
    HoldBox(label,
        Modifier.height(height).widthIn(min = height).clip(RoundedCornerShape(if (small) 12.dp else 14.dp))
            .background(if (on) AtcAc else AtcChip).clickable(onClick = onClick).padding(horizontal = 8.dp),
        contentAlignment = Alignment.Center
    ) {
        Column(horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(3.dp, Alignment.CenterVertically)) {
            Icon(icon, label, tint = if (on) AtcOn else AtcChipText, modifier = Modifier.size(20.dp))
            Text(
                caption, fontSize = 10.sp, maxLines = 1, softWrap = false,
                fontWeight = if (on) FontWeight.SemiBold else FontWeight.Medium,
                color = if (on) AtcOn else AtcChipText
            )
        }
    }
}

private val CHOICE_H = 58.dp
private val CHOICE_H_COMPACT = 54.dp

/** Like [ChoiceRow], but each choice is an icon. */
@Composable
private fun IconChoiceRow(items: List<Pair<String, ImageVector>>, picked: String, small: Boolean, scrollable: Boolean = true, onPick: (String) -> Unit) {
    Row(if (scrollable) Modifier.horizontalScroll(rememberScrollState()) else Modifier, horizontalArrangement = Arrangement.spacedBy(if (small) 6.dp else 8.dp)) {
        items.forEach { (name, icon) -> ChoiceIcon(icon, name, on = name == picked, small = small) { onPick(name) } }
    }
}

/** A row of choices where the picked one is blue. */
@Composable
private fun ChoiceRow(items: List<String>, picked: String, small: Boolean, onPick: (String) -> Unit) {
    Row(Modifier.horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(if (small) 6.dp else 8.dp)) {
        items.forEach { ChipButton(it, on = it == picked, small = small) { onPick(it) } }
    }
}

@Composable
private fun Dock(c: AtcCtx, modifier: Modifier) {
    val a = c.actions
    val shape = RoundedCornerShape(topStart = 14.dp, topEnd = 14.dp)
    Column(modifier.clip(shape).background(AtcDock).border(1.dp, AtcLine, shape).tourRing(c.tourId == "ttime", shape)) {
        DockHandle(c.onDockToggle, c.onDockDrag, AtcHandle)
        Box(Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 6.dp)) {
            Row(Modifier.align(Alignment.CenterStart), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                IconSlot(AtcIcons.Prev, "Previous shot", false, 20.dp, a.onPrevShot)
                PlayButton(c, 48.dp)
                IconSlot(AtcIcons.Next, "Next shot", false, 20.dp, a.onNextShot)
                IconSlot(AtcIcons.Loop, "Loop", c.loop, 20.dp, a.onLoop)
                Box(Modifier.padding(start = 12.dp)) { TimeText(c, 22.sp) }
                Text("/ ${clockTenths(c.project.totalFrames.toFloat(), c.fps)}", fontSize = 12.sp, color = AtcMuted, maxLines = 1, softWrap = false)
            }
            Box(Modifier.align(Alignment.CenterEnd).padding(start = 420.dp).fillMaxWidth(), contentAlignment = Alignment.CenterEnd) {
                Row(Modifier.horizontalScroll(rememberScrollState()), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    TimelineActions(c)
                }
            }
        }
        if (!c.dockCollapsed && c.showDock) {
            if (c.tlExpanded) c.timeline(Modifier.weight(1f).fillMaxWidth()) else c.strip(Modifier.fillMaxWidth().padding(horizontal = 12.dp), c.onToggleExpanded) { m -> TimelineGear(c, m) }
        }
    }
}

/** The grip at the top of a dock: drag it up or down to change the dock height, tap it to fold the dock down to its transport. */
@Composable
private fun DockHandle(onToggle: () -> Unit, onDrag: (Float) -> Unit, barColor: Color) {
    Box(
        Modifier.fillMaxWidth().height(24.dp)
            .pointerInput(Unit) { detectTapGestures { onToggle() } }
            .pointerInput(Unit) {
                detectVerticalDragGestures { change, dy ->
                    change.consume()
                    onDrag(-dy / density)
                }
            },
        contentAlignment = Alignment.Center
    ) { Box(Modifier.size(width = 80.dp, height = 4.dp).clip(RoundedCornerShape(2.dp)).background(barColor)) }
}

/** Dock height from its default, the drag so far and the folded state. */
private fun dockHeightOf(base: Dp, delta: Float, collapsed: Boolean, collapsedH: Dp, maxH: Dp): Dp {
    if (collapsed) return collapsedH
    val lo = if (base < 170.dp) base else 170.dp
    val hi = if (maxH > base) maxH else base
    return (base + delta.dp).coerceIn(lo, hi)
}

/** The running timecode. It is its own function so only this text redraws while the timeline plays. */
@Composable
private fun TimeText(c: AtcCtx, size: androidx.compose.ui.unit.TextUnit) {
    val f = if (c.playing) c.playFrame() else -1f
    Text(
        clockTenths(if (f >= 0f) f else c.project.starts[c.index].toFloat(), c.fps),
        fontSize = size, fontWeight = FontWeight.Bold, color = Color.White, maxLines = 1, softWrap = false
    )
}

@Composable
private fun PlayButton(c: AtcCtx, size: Dp) {
    HoldBox(if (c.playing) "Stop" else "Play",
        Modifier.size(size).clip(CircleShape).background(AtcAc).clickable(onClick = c.actions.onPlay),
        contentAlignment = Alignment.Center
    ) { Icon(if (c.playing) AtcIcons.Pause else AtcIcons.Play, if (c.playing) "Stop" else "Play", tint = AtcOn, modifier = Modifier.size(24.dp)) }
}

// ---------------------------------------------------------------- small parts

@Composable
private fun Label(text: String, modifier: Modifier = Modifier) {
    Text(text, fontSize = 10.sp, letterSpacing = 0.6.sp, color = AtcMuted, fontWeight = FontWeight.Medium, modifier = modifier)
}

@Composable
private fun CircleButton(icon: ImageVector, description: String, onClick: () -> Unit, on: Boolean = false) {
    HoldBox(description,
        Modifier.size(44.dp).panelSurface(CircleShape, base = AtcPill).clickable(onClick = onClick),
        contentAlignment = Alignment.Center
    ) { Icon(icon, description, tint = if (on) AtcAcText else Color.White, modifier = Modifier.size(20.dp)) }
}

@Composable
private fun IconSlot(icon: ImageVector, description: String, selected: Boolean, iconSize: Dp, onClick: () -> Unit) =
    IconSlotTinted(icon, description, selected, iconSize, Color.White, onClick)

@Composable
private fun IconSlotTinted(icon: ImageVector, description: String, selected: Boolean, iconSize: Dp, tint: Color, onClick: () -> Unit) {
    HoldBox(description,
        Modifier.size(44.dp).clip(CircleShape).background(if (selected) AtcAc2 else Color.Transparent).clickable(onClick = onClick),
        contentAlignment = Alignment.Center
    ) { Icon(icon, description, tint = if (selected) AtcAcText else tint, modifier = Modifier.size(iconSize)) }
}


/** A rounded text button. With no [onClick] it is just a label. [small] is the 36dp size used inside panels. */
@Composable
private fun ChipButton(
    text: String,
    on: Boolean = false,
    small: Boolean = false,
    color: Color = AtcAc,
    modifier: Modifier = Modifier,
    onClick: (() -> Unit)? = null
) {
    Box(
        modifier.height(if (small) 38.dp else 44.dp).clip(RoundedCornerShape(if (small) 12.dp else 14.dp)).background(if (on) color else AtcChip)
            .then(if (onClick != null) Modifier.clickable(onClick = onClick) else Modifier)
            .padding(horizontal = if (small) 12.dp else 14.dp),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text, fontSize = 13.sp, fontWeight = FontWeight.Medium, color = if (on) AtcOn else AtcChipText,
            maxLines = 1, softWrap = false
        )
    }
}
