package com.previz.app.screens.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.gestures.detectHorizontalDragGestures
import androidx.compose.foundation.gestures.detectVerticalDragGestures
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Lightbulb
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.ExpandMore
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Repeat
import androidx.compose.foundation.gestures.awaitEachGesture
import androidx.compose.foundation.gestures.awaitFirstDown
import androidx.compose.ui.input.pointer.PointerEventPass
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.coerceAtLeast
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlin.math.roundToInt
import androidx.compose.foundation.gestures.detectDragGesturesAfterLongPress
import androidx.compose.foundation.gestures.scrollBy
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.zIndex
import androidx.compose.ui.unit.IntOffset
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Pause
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.snapshotFlow
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.layout.positionInRoot
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.ui.geometry.CornerRadius
import kotlinx.coroutines.delay
import androidx.compose.ui.text.TextStyle
import com.previz.app.screens.AppViewModel
import com.previz.app.datamodel.AudioAsset
import com.previz.app.datamodel.AudioClip
import com.previz.app.ui.theme.Blue
import com.previz.app.datamodel.Marker
import com.previz.app.ui.theme.Muted
import com.previz.app.ui.theme.NoteGreen
import com.previz.app.ui.theme.NoteGreenEdge
import com.previz.app.datamodel.Panel
import com.previz.app.ui.theme.PillBase
import com.previz.app.datamodel.Project
import com.previz.app.ui.theme.SceneColors
import com.previz.app.ui.theme.Surface2
import com.previz.app.ui.theme.Surface3
import com.previz.app.ui.theme.mono
import com.previz.app.datamodel.seconds
import com.previz.app.datamodel.timecode


@Composable
fun ExpandedTimeline(
    project: Project,
    index: Int,
    vm: AppViewModel,
    ripple: Boolean,
    snap: Boolean,
    onRipple: (Boolean) -> Unit,
    onSnap: (Boolean) -> Unit,
    onSelect: (Int) -> Unit,
    onCollapse: () -> Unit,
    onPlay: () -> Unit,
    onCamera: (Int) -> Unit,
    onAddPanel: () -> Unit = {},
    onResize: (Float) -> Unit = {},
    loop: Boolean = false,
    onLoop: () -> Unit = {},
    onPanelMenu: (Int) -> Unit = {},
    playing: Boolean = false,
    playFrame: () -> Float = { -1f },
    multi: Boolean = false,
    picked: Set<String> = emptySet(),
    onToggle: (Int) -> Unit = {},
    onMulti: () -> Unit = {},
    modifier: Modifier = Modifier,
    showChrome: Boolean = true,
    audioSel: String? = null,
    onAudioSel: ((String?) -> Unit)? = null,
    rec: RecState? = null,
    showBrowser: Boolean = false
) {
    val fps = project.fps
    val starts = project.starts
    val density = LocalDensity.current.density
    var viewW by remember { mutableIntStateOf(0) }
    var viewH by remember { mutableIntStateOf(0) }
    var zoom by remember { mutableFloatStateOf(2.6f) }
    var localAudio by remember { mutableStateOf<String?>(null) }
    val selectedAudio = if (onAudioSel != null) audioSel else localAudio
    val setAudio: (String?) -> Unit = { if (onAudioSel != null) onAudioSel(it) else localAudio = it }
    val hs = rememberScrollState()
    val totalDp = (project.totalFrames.coerceAtLeast(fps) * zoom + 80f).dp
    val rowCount = project.audioTracks
    val vs = rememberScrollState()
    val rulerH = 22.dp
    val camH = 28.dp
    val shotH = 64.dp
    val audH = 34.dp
    val bodyH = camH + 4.dp + shotH + (audH + 4.dp) * rowCount + 12.dp
    val drag = remember { DragState() }
    var rootOrigin by remember { mutableStateOf(Offset.Zero) }
    var viewport by remember { mutableStateOf(Offset.Zero) }
    val recActive = rec != null && rec.active

    fun liveFrame(): Float = if (rec != null && rec.active) rec.startFrame + rec.elapsed * fps else playFrame()

    fun headPx(): Int {
        val f = liveFrame()
        return ((if (f >= 0f) f else starts[index].toFloat()) * zoom * density).roundToInt()
    }
    LaunchedEffect(playing, recActive, zoom) {
        if (playing || recActive) snapshotFlow { liveFrame() }.collect { f ->
            val x = f * zoom * density
            if (f >= 0f && viewW > 0 && (x < hs.value || x > hs.value + viewW - 48f * density)) {
                hs.scrollTo((x - viewW * 0.2f).toInt().coerceAtLeast(0))
            }
        }
    }

    fun dropTarget(root: Offset): Pair<Int, Int>? {
        val x = root.x - viewport.x
        val y = root.y - viewport.y
        if (x < 0f || y < 0f || x > viewW || y > viewH) return null
        val perFrame = zoom * density
        var frame = ((x + hs.value) / perFrame).roundToInt().coerceAtLeast(0)
        if (snap) {
            val reach = (12f * density / perFrame).roundToInt().coerceAtLeast(1)
            val near = starts.minByOrNull { kotlin.math.abs(it - frame) }
            if (near != null && kotlin.math.abs(near - frame) <= reach) frame = near
        }
        val pitchPx = (audH + 4.dp).value * density
        val topPx = (rulerH + camH + 4.dp + shotH).value * density - vs.value
        val lane = kotlin.math.floor((y - topPx) / pitchPx).toInt().coerceIn(0, (rowCount - 1).coerceAtLeast(0))
        return frame to lane
    }

    fun dropAsset(asset: AudioAsset, at: Offset) {
        val t = dropTarget(at) ?: return
        val frames = kotlin.math.ceil(asset.seconds * fps).toInt().coerceAtLeast(1)
        val clip = AudioClip(
            file = asset.file, track = t.second, startFrame = t.first, frames = frames, label = asset.label,
            kind = if (t.second == 0) "Dialogue" else "SFX", amps = asset.amps
        )
        vm.mutate(project.id) { it.copy(audio = it.audio + clip) }
        setAudio(clip.id)
    }

    LaunchedEffect(drag.asset != null) {
        while (drag.asset != null) {
            val x = drag.pos.x - viewport.x
            val y = drag.pos.y - viewport.y
            val edge = 36f * density
            if (y >= 0f && y <= viewH) {
                if (x < edge) hs.scrollBy(-8f * density)
                else if (x > viewW - edge) hs.scrollBy(8f * density)
            }
            delay(16)
        }
    }

    val dragging = drag.asset
    val target = if (dragging != null) dropTarget(drag.pos) else null
    val ghostFrames = if (dragging != null) kotlin.math.ceil(dragging.seconds * fps).toInt().coerceAtLeast(1) else 0

    Box(modifier.fillMaxWidth().onGloballyPositioned { rootOrigin = it.positionInRoot() }) {
        BoxWithConstraints(Modifier.fillMaxSize()) {
            val trackH = if (showBrowser) minOf(rulerH + bodyH, (maxHeight - 112.dp).coerceAtLeast(96.dp)) else maxHeight
            Column(Modifier.fillMaxSize()) {
                if (showChrome) {
                    TimelineGrip(onResize)
                    TimelineHeader(project, index, vm, ripple, snap, onRipple, onSnap, onCollapse, onPlay, loop, onLoop, selectedAudio, playing, playFrame, multi, onMulti) { setAudio(null) }
                }
                Row(if (showBrowser) Modifier.fillMaxWidth().height(trackH) else Modifier.fillMaxWidth().weight(1f)) {
                    TimelineLabels(rowCount, vs, rulerH, camH, shotH, audH, if (rec != null) rec.track else -1) { if (rec != null) rec.track = it }
                    Box(
                        Modifier.weight(1f)
                            .onSizeChanged { viewW = it.width; viewH = it.height }
                            .onGloballyPositioned { viewport = it.positionInRoot() }
                            .pinchZoom { zoom = (zoom * it).coerceIn(0.6f, 14f) }
                            .horizontalScroll(hs)
                    ) {
                        Column(Modifier.width(totalDp).fillMaxHeight()) {
                            TimelineRuler(project, zoom, rulerH, vm)
                            Box(Modifier.weight(1f).verticalScroll(vs)) {
                                Column {
                                    TimelineCamRow(project, zoom, camH, onCamera)
                                    TimelineShotRow(project, index, zoom, shotH, ripple, snap, vm, onSelect, onAddPanel, onPanelMenu, multi, picked, onToggle)
                                    TimelineAudioRows(
                                        project, rowCount, zoom, audH, selectedAudio, vm, rec,
                                        if (playing) -1 else starts[index],
                                        target?.second ?: -1, target?.first ?: 0, ghostFrames
                                    ) { setAudio(it) }
                                    Spacer(Modifier.height(12.dp))
                                }
                                Box(
                                    Modifier
                                        .offset { IntOffset(headPx(), 0) }
                                        .width(2.dp)
                                        .height(bodyH)
                                        .background(Color.White)
                                )
                            }
                        }
                        Box(
                            Modifier
                                .offset { IntOffset(headPx(), 0) }
                                .width(2.dp)
                                .height(rulerH)
                                .background(Color.White)
                        )
                    }
                }
                if (showChrome) TimelineFooter(project, index, vm, ripple)
                if (showBrowser) AudioBrowser(project, vm, drag, { a, at -> dropAsset(a, at) }, Modifier.weight(1f).fillMaxWidth())
            }
            if (dragging != null) {
                val chipW = 124.dp
                val chipH = 30.dp
                Box(
                    Modifier
                        .offset {
                            IntOffset(
                                (drag.pos.x - rootOrigin.x - chipW.toPx() / 2f).roundToInt(),
                                (drag.pos.y - rootOrigin.y - chipH.toPx() - 22.dp.toPx()).roundToInt()
                            )
                        }
                        .zIndex(10f)
                        .width(chipW)
                        .height(chipH)
                        .clip(RoundedCornerShape(6.dp))
                        .background(mono(Color(0xE6145A63)))
                        .border(1.dp, Color(0xFF7CF3C0), RoundedCornerShape(6.dp))
                ) {
                    Waveform(dragging.amps, Color(0xFF7CF3C0), Modifier.fillMaxSize().padding(horizontal = 4.dp, vertical = 3.dp))
                    Text(dragging.label, fontSize = 9.sp, color = Color.White, maxLines = 1, overflow = TextOverflow.Ellipsis, modifier = Modifier.padding(start = 5.dp, top = 2.dp, end = 5.dp))
                }
            }
        }
    }
}

@Composable
private fun TimelineGrip(onResize: (Float) -> Unit) {
    val dens = LocalDensity.current.density
    Box(
        Modifier
            .fillMaxWidth()
            .height(16.dp)
            .pointerInput(Unit) {
                detectVerticalDragGestures { change, dy ->
                    change.consume()
                    onResize(dy / dens)
                }
            },
        contentAlignment = Alignment.Center
    ) { Box(Modifier.width(44.dp).height(4.dp).clip(RoundedCornerShape(2.dp)).background(Color(0xFF4A4A54))) }
}

@Composable
private fun TimelineHeader(
    project: Project,
    index: Int,
    vm: AppViewModel,
    ripple: Boolean,
    snap: Boolean,
    onRipple: (Boolean) -> Unit,
    onSnap: (Boolean) -> Unit,
    onCollapse: () -> Unit,
    onPlay: () -> Unit,
    loop: Boolean,
    onLoop: () -> Unit,
    selectedAudio: String?,
    playing: Boolean,
    playFrame: () -> Float,
    multi: Boolean,
    onMulti: () -> Unit,
    onClearAudio: () -> Unit
) {
    val fps = project.fps
    val starts = project.starts
    // markers go where the playhead is, which is the selected panel unless the timeline is playing
    fun headFrame(): Int = playFrame().let { if (it >= 0f) it.toInt() else starts[index] }
    Row(
        Modifier.fillMaxWidth().padding(horizontal = 8.dp, vertical = 3.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(5.dp)
    ) {
        Icon(Icons.Filled.ExpandMore, "Collapse", tint = Color.White, modifier = Modifier.size(22.dp).clickable(onClick = onCollapse))
        Box(
            Modifier.size(34.dp).clip(RoundedCornerShape(17.dp)).background(Blue).clickable(onClick = onPlay),
            contentAlignment = Alignment.Center
        ) { Icon(if (playing) Icons.Filled.Pause else Icons.Filled.PlayArrow, if (playing) "Pause" else "Play", tint = Color.White, modifier = Modifier.size(22.dp)) }
        Box(
            Modifier.size(34.dp).clip(RoundedCornerShape(17.dp)).background(if (loop) Blue else Surface3).clickable(onClick = onLoop),
            contentAlignment = Alignment.Center
        ) { Icon(Icons.Filled.Repeat, if (loop) "Loop on" else "Loop off", tint = Color.White, modifier = Modifier.size(19.dp)) }
        TimecodeText(project, index, playFrame, TextStyle(fontSize = 15.sp, fontWeight = FontWeight.Bold), Modifier.padding(start = 4.dp))
        Text("@ ${fps}fps", fontSize = 9.sp, color = Muted)
        Spacer(Modifier.weight(1f))
        SmallButton(if (multi) "Done" else "Select", on = multi) { onMulti() }
        SmallButton(if (ripple) "Ripple on" else "Ripple off", on = ripple) { onRipple(!ripple) }
        SmallButton(if (snap) "Snap on" else "Snap off", on = snap) { onSnap(!snap) }
        SmallButton("Beat") {
            vm.mutate(project.id) { it.copy(markers = it.markers + Marker(frame = headFrame(), kind = "Beat", label = "Beat")) }
        }
        SmallButton("Hold") {
            vm.mutate(project.id) { it.copy(markers = it.markers + Marker(frame = headFrame(), kind = "Hold", label = "Hold")) }
        }
        if (selectedAudio != null) {
            SmallButton("Delete clip") {
                vm.mutate(project.id) { p -> p.copy(audio = p.audio.filter { it.id != selectedAudio }) }
                onClearAudio()
            }
        }
    }
}

/** The timecode of the playhead. Only this small text recomposes while the timeline plays. */
@Composable
private fun TimecodeText(project: Project, index: Int, playFrame: () -> Float, style: TextStyle, modifier: Modifier = Modifier, short: Boolean = false) {
    val shown by remember(project, index) {
        derivedStateOf { val f = playFrame(); if (f >= 0f) f.toInt() else project.starts[index] }
    }
    val t = timecode(shown, project.fps)
    Text(if (short) t.substring(3) else t, style = style, modifier = modifier)
}

/** The tick on a panel picked in select mode. */
@Composable
private fun BoxScope.PickBadge() {
    Box(
        Modifier.align(Alignment.TopEnd).padding(3.dp).size(18.dp).clip(RoundedCornerShape(9.dp)).background(Blue),
        contentAlignment = Alignment.Center
    ) { Icon(Icons.Filled.Check, null, tint = Color.White, modifier = Modifier.size(13.dp)) }
}

@Composable
private fun TimelineLabels(
    rowCount: Int,
    vs: androidx.compose.foundation.ScrollState,
    rulerH: androidx.compose.ui.unit.Dp,
    camH: androidx.compose.ui.unit.Dp,
    shotH: androidx.compose.ui.unit.Dp,
    audH: androidx.compose.ui.unit.Dp,
    armed: Int,
    onArm: (Int) -> Unit
) {
    Column(Modifier.width(56.dp)) {
        Spacer(Modifier.height(rulerH))
        Column(Modifier.weight(1f).verticalScroll(vs, enabled = false)) {
            Text("CAM FX", fontSize = 9.sp, color = Muted, fontWeight = FontWeight.Bold, modifier = Modifier.height(camH).padding(start = 6.dp, top = 9.dp))
            Text("SHOT", fontSize = 9.sp, color = Muted, fontWeight = FontWeight.Bold, modifier = Modifier.padding(top = 4.dp).height(shotH).padding(start = 6.dp, top = 24.dp))
            for (t in 0 until rowCount) {
                Row(
                    Modifier.padding(top = 4.dp).height(audH)
                        .clickable(interactionSource = remember { androidx.compose.foundation.interaction.MutableInteractionSource() }, indication = null) { onArm(t) }
                        .padding(start = 6.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Box(Modifier.size(6.dp).clip(CircleShape).background(if (t == armed) Color(0xFFE5484D) else Color.Transparent))
                    Spacer(Modifier.width(3.dp))
                    Text("AUDIO ${t + 1}", fontSize = 9.sp, color = if (t == armed) Color.White else Muted, fontWeight = FontWeight.Bold)
                }
            }
            Spacer(Modifier.height(12.dp))
        }
    }
}

@Composable
private fun TimelineRuler(
    project: Project,
    zoom: Float,
    rulerH: androidx.compose.ui.unit.Dp,
    vm: AppViewModel
) {
    val fps = project.fps
    val starts = project.starts
    Box(
        Modifier
            .fillMaxWidth()
            .height(rulerH)
    ) {
        val stepSec = if (fps * zoom < 30f) 4 else if (fps * zoom < 60f) 2 else 1
        val secs = project.totalFrames / fps + 1
        for (s in 0..secs step stepSec) {
            Text("%d:%02d".format(s / 60, s % 60), fontSize = 9.sp, color = Muted, modifier = Modifier.offset(x = (s * fps * zoom).dp + 2.dp))
        }
        project.markers.forEach { m ->
            Box(
                Modifier
                    .offset(x = (m.frame * zoom).dp - 4.dp, y = 6.dp)
                    .size(8.dp)
                    .background(if (m.kind == "Hold") Color(0xFFE5484D) else Blue)
                    .clickable { vm.mutate(project.id) { p -> p.copy(markers = p.markers.filter { it.id != m.id }) } }
            )
        }
        project.panels.forEachIndexed { i, p ->
            if (i == 0 || project.panels[i - 1].scene != p.scene) {
                Text(
                    p.scene, fontSize = 8.sp, color = Color.Black, fontWeight = FontWeight.Bold,
                    modifier = Modifier
                        .offset(x = (starts[i] * zoom).dp + 30.dp)
                        .clip(RoundedCornerShape(4.dp))
                        .background(SceneColors[p.colorIndex % SceneColors.size])
                        .padding(horizontal = 4.dp)
                )
            }
        }
    }
}

@Composable
private fun TimelineCamRow(
    project: Project,
    zoom: Float,
    camH: androidx.compose.ui.unit.Dp,
    onCamera: (Int) -> Unit
) {
    val fps = project.fps
    val starts = project.starts
    Box(Modifier.height(camH).fillMaxWidth()) {
        project.panels.forEachIndexed { i, p ->
            if (p.camMove != "None" || (p.transition == "Dissolve" && i > 0)) {
                val label = if (p.camMove != "None") "${p.camMove} ${seconds(p.frames, fps)}s" else p.transition
                Box(
                    Modifier
                        .offset(x = (starts[i] * zoom).dp)
                        .width((p.frames * zoom).dp - 2.dp)
                        .fillMaxHeight()
                        .clip(RoundedCornerShape(5.dp))
                        .background(mono(Color(0xFF2B2F55)))
                        .clickable { onCamera(i) }
                        .padding(horizontal = 5.dp),
                    contentAlignment = Alignment.CenterStart
                ) { Text(label, fontSize = 9.sp, color = mono(Color(0xFFCBD3FF)), maxLines = 1, overflow = TextOverflow.Clip) }
            }
        }
    }
}

@Composable
private fun TimelineShotRow(
    project: Project,
    index: Int,
    zoom: Float,
    shotH: androidx.compose.ui.unit.Dp,
    ripple: Boolean,
    snap: Boolean,
    vm: AppViewModel,
    onSelect: (Int) -> Unit,
    onAdd: () -> Unit,
    onPanelMenu: (Int) -> Unit,
    multi: Boolean,
    picked: Set<String>,
    onToggle: (Int) -> Unit
) {
    val fps = project.fps
    val starts = project.starts
    Box(Modifier.padding(top = 4.dp).height(shotH).fillMaxWidth()) {
        project.panels.forEachIndexed { i, p ->
            val isPicked = multi && p.id in picked
            val sel = if (multi) isPicked else i == index
            val widthDp = (p.frames * zoom).dp - 2.dp
            var dragPx by remember(p.id) { mutableFloatStateOf(0f) }
            Box(
                Modifier
                    // the offsets come first: a tap area placed before an offset stays at the left edge instead of on the drawn panel
                    .offset(x = (starts[i] * zoom).dp)
                    .offset { IntOffset(dragPx.roundToInt(), 0) }
                    .zIndex(if (dragPx != 0f) 2f else 0f)
                    .panelTap(sel) { if (multi) onToggle(i) else if (sel) onPanelMenu(i) else onSelect(i) }
                    .width(widthDp)
                    .fillMaxHeight()
                    .clip(RoundedCornerShape(6.dp))
                    .background(Surface2)
                    .border(if (sel) 2.dp else 1.dp, if (isPicked) Blue else if (sel) Color.White else Surface3, RoundedCornerShape(6.dp))
                    .pointerInput(p.id, zoom, i, project.panels.size, multi) {
                        // in select mode a tap picks the panel, so reordering and the hold menu are switched off
                        if (multi) return@pointerInput
                        detectDragGesturesAfterLongPress(
                            onDrag = { change, d ->
                                change.consume()
                                dragPx += d.x
                            },
                            onDragEnd = {
                                if (kotlin.math.abs(dragPx) < 10f * density) {
                                    // held without moving: nothing to reorder
                                    dragPx = 0f
                                } else {
                                    val centre = starts[i] + p.frames / 2f + dragPx / density / zoom
                                    var target = 0
                                    for (j in project.panels.indices) {
                                        if (j != i && starts[j] + project.panels[j].frames / 2f < centre) target++
                                    }
                                    dragPx = 0f
                                    if (target != i) vm.movePanelTo(project.id, i, target)
                                }
                            },
                            onDragCancel = { dragPx = 0f }
                        )
                    }
            ) {
                ShotCell(p, i, widthDp, fps, sel && !multi)
                if (isPicked) PickBadge()
                if (sel && !multi) {
                    TrimHandle(true, p.id, zoom, ripple, snap, project.id, vm)
                    TrimHandle(false, p.id, zoom, ripple, snap, project.id, vm)
                }
            }
        }
        Box(
            Modifier
                .offset(x = (project.totalFrames * zoom).dp + 6.dp)
                .width(44.dp)
                .fillMaxHeight()
                .clip(RoundedCornerShape(6.dp))
                .background(Surface2)
                .clickable { onAdd() },
            contentAlignment = Alignment.Center
        ) { Icon(Icons.Filled.Add, "Add panel", tint = Color.White) }
    }
}

@Composable
private fun ShotCell(p: Panel, i: Int, widthDp: androidx.compose.ui.unit.Dp, fps: Int, sel: Boolean) {
    if (widthDp > 140.dp) {
        Row(Modifier.fillMaxSize().padding(3.dp), verticalAlignment = Alignment.CenterVertically) {
            PanelImage(p.thumb, Modifier.fillMaxHeight().width(84.dp).clip(RoundedCornerShape(4.dp)), 200)
            Column(Modifier.padding(start = 5.dp)) {
                Text("Panel ${i + 1}", fontSize = 10.sp, fontWeight = FontWeight.Bold, maxLines = 1)
                Text("${seconds(p.frames, fps)}s", fontSize = 9.sp, color = Muted)
            }
        }
    } else {
        // a short shot has no room beside the picture, so the picture fills it and the number and time sit on top of it.
        // A selected shot keeps clear of its two trim handles, so the label stays readable while you drag them.
        val edge = if (sel) 14.dp else 3.dp
        Box(Modifier.fillMaxSize().padding(start = edge, end = edge, top = 3.dp, bottom = 3.dp)) {
            PanelImage(p.thumb, Modifier.fillMaxSize().clip(RoundedCornerShape(4.dp)), 200)
            Text(
                "${i + 1} \u00B7 ${seconds(p.frames, fps)}s",
                fontSize = 9.sp, fontWeight = FontWeight.Bold, color = Color.White, maxLines = 1, softWrap = false,
                modifier = Modifier
                    .align(Alignment.BottomStart)
                    .padding(3.dp)
                    .clip(RoundedCornerShape(4.dp))
                    .background(Color(0xB3000000))
                    .padding(horizontal = 4.dp, vertical = 1.dp)
            )
        }
    }
}

@Composable
private fun BoxScope.TrimHandle(
    left: Boolean,
    panelId: String,
    zoom: Float,
    ripple: Boolean,
    snap: Boolean,
    projectId: String,
    vm: AppViewModel
) {
    var acc by remember { mutableFloatStateOf(0f) }
    Box(
        Modifier
            .align(if (left) Alignment.CenterStart else Alignment.CenterEnd)
            .width(14.dp)
            .fillMaxHeight()
            .background(Color.White)
            .pointerInput(panelId, zoom, ripple) {
                detectHorizontalDragGestures(
                    onDragEnd = { if (snap) vm.snapEnd(projectId, panelId, 3) }
                ) { change, dx ->
                    change.consume()
                    acc += dx
                    val perFrame = zoom * density
                    val df = (acc / perFrame).toInt()
                    if (df != 0) {
                        acc -= df * perFrame
                        vm.trim(projectId, panelId, if (left) -df else df, ripple)
                    }
                }
            }
    ) { Box(Modifier.align(Alignment.Center).width(2.dp).height(16.dp).background(Blue)) }
}

@Composable
private fun TimelineAudioRows(
    project: Project,
    rowCount: Int,
    zoom: Float,
    audH: androidx.compose.ui.unit.Dp,
    selectedAudio: String?,
    vm: AppViewModel,
    rec: RecState?,
    armFrame: Int,
    ghostLane: Int,
    ghostFrame: Int,
    ghostFrames: Int,
    onSelectAudio: (String?) -> Unit
) {
    val pitch = audH + 4.dp
    val armed = rec?.track ?: -1
    val recording = rec != null && rec.active
    Box(
        Modifier.fillMaxWidth().height(pitch * rowCount)
            .clickable(interactionSource = remember { androidx.compose.foundation.interaction.MutableInteractionSource() }, indication = null) { onSelectAudio(null) }
    ) {
        for (t in 0 until rowCount) {
            val hot = rec != null && t == armed
            Box(
                Modifier
                    .offset(y = pitch * t + 4.dp)
                    .fillMaxWidth()
                    .height(audH)
                    .clip(RoundedCornerShape(5.dp))
                    .background(if (hot) Color(if (recording) 0x33E5484D else 0x1AE5484D) else Color(0x14FFFFFF))
                    .clickable(interactionSource = remember { androidx.compose.foundation.interaction.MutableInteractionSource() }, indication = null) {
                        if (rec != null) rec.track = t
                        onSelectAudio(null)
                    }
            )
        }
        project.audio.forEach { c ->
            if (c.track in 0 until rowCount) {
                AudioClipBox(c, project.id, zoom, c.id == selectedAudio, audH, rowCount, vm) { onSelectAudio(c.id) }
            }
        }
        if (rec != null && !recording && armFrame >= 0 && armed in 0 until rowCount) {
            RecTarget(armFrame, armed, zoom, audH, project.fps)
        }
        if (rec != null && recording && rec.track in 0 until rowCount) {
            RecGrowing(rec, zoom, audH, project.fps)
        }
        if (ghostLane in 0 until rowCount) {
            Box(
                Modifier
                    .offset(x = (ghostFrame * zoom).dp, y = pitch * ghostLane + 4.dp)
                    .width((ghostFrames * zoom).dp.coerceAtLeast(18.dp))
                    .height(audH)
                    .clip(RoundedCornerShape(5.dp))
                    .background(Color(0x667CF3C0))
                    .border(1.5.dp, Color(0xFF7CF3C0), RoundedCornerShape(5.dp))
            )
        }
    }
}

@Composable
private fun RecTarget(frame: Int, lane: Int, zoom: Float, audH: androidx.compose.ui.unit.Dp, fps: Int) {
    val pitch = audH + 4.dp
    val red = Color(0xFFE5484D)
    Row(
        Modifier
            .offset(x = (frame * zoom).dp, y = pitch * lane + 4.dp)
            .width((fps * zoom).dp.coerceAtLeast(64.dp))
            .height(audH)
            .drawBehind {
                drawRoundRect(
                    red, cornerRadius = CornerRadius(5.dp.toPx()),
                    style = Stroke(1.5.dp.toPx(), pathEffect = PathEffect.dashPathEffect(floatArrayOf(10f, 8f)))
                )
            }
            .padding(horizontal = 7.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(Modifier.size(7.dp).clip(CircleShape).background(red))
        Spacer(Modifier.width(4.dp))
        Text("REC here", fontSize = 9.sp, fontWeight = FontWeight.Bold, color = red, maxLines = 1)
    }
}

@Composable
private fun RecGrowing(rec: RecState, zoom: Float, audH: androidx.compose.ui.unit.Dp, fps: Int) {
    val pitch = audH + 4.dp
    val frames = (rec.elapsed * fps).toInt().coerceAtLeast(1)
    Box(
        Modifier
            .offset(x = (rec.startFrame * zoom).dp, y = pitch * rec.track + 4.dp)
            .width((frames * zoom).dp.coerceAtLeast(16.dp))
            .height(audH)
            .clip(RoundedCornerShape(5.dp))
            .background(Color(0x66E5484D))
            .border(1.5.dp, Color(0xFFE5484D), RoundedCornerShape(5.dp))
    ) {
        Waveform(rec.live, Color(0xFFFFB3B6), Modifier.fillMaxSize().padding(horizontal = 2.dp, vertical = 3.dp))
        Text("REC %.1f s".format(rec.elapsed), fontSize = 8.sp, fontWeight = FontWeight.Bold, color = Color.White, modifier = Modifier.padding(start = 4.dp, top = 1.dp), maxLines = 1)
    }
}

/**
 * One audio clip. Drag the body to move it in time and across tracks, drag either edge of a selected clip to trim it.
 * The edit is committed when the finger lifts, so the clip follows the finger smoothly while it moves.
 */
@Composable
private fun AudioClipBox(
    c: AudioClip,
    projectId: String,
    zoom: Float,
    sel: Boolean,
    audH: androidx.compose.ui.unit.Dp,
    rowCount: Int,
    vm: AppViewModel,
    onPick: () -> Unit
) {
    val density = LocalDensity.current
    val pitchPx = with(density) { (audH + 4.dp).toPx() }
    val perFrame = zoom * density.density
    var moveX by remember(c.id) { mutableFloatStateOf(0f) }
    var moveY by remember(c.id) { mutableFloatStateOf(0f) }
    var trimL by remember(c.id) { mutableFloatStateOf(0f) }
    var trimR by remember(c.id) { mutableFloatStateOf(0f) }
    val latest by rememberUpdatedState(c)

    val src = c.sourceFrames
    // frames the edges would move by right now, limited by the recording itself and by the start of the timeline
    fun limitLeft(raw: Float, cur: AudioClip): Int =
        (raw / perFrame).roundToInt().coerceIn(-minOf(cur.trim, cur.startFrame), cur.frames - 1)
    fun limitRight(raw: Float, cur: AudioClip, left: Int): Int =
        (raw / perFrame).roundToInt().coerceIn(1 - cur.frames + left, cur.sourceFrames - cur.trim - cur.frames)
    val dl = limitLeft(trimL, c)
    val dr = limitRight(trimR, c, dl)
    val shownStart = c.startFrame + dl
    val shownFrames = (c.frames - dl + dr).coerceAtLeast(1)
    val widthDp = (shownFrames * zoom).dp.coerceAtLeast(if (sel) 40.dp else 18.dp)
    val dragging = moveX != 0f || moveY != 0f || trimL != 0f || trimR != 0f

    fun commit(startDelta: Int, trimLeft: Int, trimRight: Int, trackDelta: Int) {
        val cur = latest
        val source = cur.sourceFrames
        val newTrim = (cur.trim + trimLeft).coerceIn(0, source - 1)
        val newFrames = (cur.frames - trimLeft + trimRight).coerceIn(1, (source - newTrim).coerceAtLeast(1))
        val newStart = (cur.startFrame + startDelta + trimLeft).coerceAtLeast(0)
        val newTrack = (cur.track + trackDelta).coerceIn(0, rowCount - 1)
        vm.mutate(projectId) { p ->
            p.copy(audio = p.audio.map {
                if (it.id == cur.id) it.copy(startFrame = newStart, frames = newFrames, trim = newTrim, srcFrames = source, track = newTrack) else it
            })
        }
    }

    val visibleAmps = remember(c.amps, c.trim, c.frames, src, dl, dr) {
        if (c.amps.isEmpty()) c.amps else {
            val n = c.amps.size
            val from = (((c.trim + dl).toFloat() / src) * n).toInt().coerceIn(0, n - 1)
            val to = (((c.trim + dl + shownFrames).toFloat() / src) * n).toInt().coerceIn(from + 1, n)
            c.amps.subList(from, to)
        }
    }

    Box(
        Modifier
            .offset {
                IntOffset(
                    ((shownStart * zoom).dp.toPx() + moveX).roundToInt(),
                    (((audH + 4.dp).toPx() * c.track) + 4.dp.toPx() + moveY).roundToInt()
                )
            }
            .zIndex(if (dragging) 3f else if (sel) 1f else 0f)
            .width(widthDp)
            .height(audH)
            .clip(RoundedCornerShape(5.dp))
            .background(if (c.kind == "SFX") mono(Color(0xFF145A63)) else NoteGreen)
            .border(if (sel) 2.dp else 1.dp, if (sel) Color.White else NoteGreenEdge, RoundedCornerShape(5.dp))
            .clickable { onPick() }
            .pointerInput(c.id, zoom, rowCount, pitchPx) {
                detectDragGestures(
                    onDragStart = { onPick() },
                    onDragEnd = {
                        val df = (moveX / perFrame).roundToInt()
                        val dt = (moveY / pitchPx).roundToInt()
                        moveX = 0f
                        moveY = 0f
                        commit(df, 0, 0, dt)
                    },
                    onDragCancel = { moveX = 0f; moveY = 0f }
                ) { change, drag ->
                    change.consume()
                    moveX += drag.x
                    moveY += drag.y
                }
            }
    ) {
        Waveform(visibleAmps, Color(0xFF7CF3C0), Modifier.fillMaxSize().padding(horizontal = if (sel) 12.dp else 2.dp, vertical = 3.dp))
        Text(c.label, fontSize = 8.sp, color = Color.White, modifier = Modifier.padding(start = if (sel) 14.dp else 4.dp))
        if (sel) {
            AudioTrimHandle(left = true, onDelta = { trimL += it }, onEnd = {
                val d = limitLeft(trimL, latest)
                trimL = 0f
                commit(0, d, 0, 0)
            })
            AudioTrimHandle(left = false, onDelta = { trimR += it }, onEnd = {
                val d = limitRight(trimR, latest, 0)
                trimR = 0f
                commit(0, 0, d, 0)
            })
        }
    }
}

@Composable
private fun BoxScope.AudioTrimHandle(left: Boolean, onDelta: (Float) -> Unit, onEnd: () -> Unit) {
    val deltaCb by rememberUpdatedState(onDelta)
    val endCb by rememberUpdatedState(onEnd)
    Box(
        Modifier
            .align(if (left) Alignment.CenterStart else Alignment.CenterEnd)
            .width(12.dp)
            .fillMaxHeight()
            .background(Color.White)
            .pointerInput(left) {
                detectHorizontalDragGestures(onDragEnd = { endCb() }, onDragCancel = { endCb() }) { change, dx ->
                    change.consume()
                    deltaCb(dx)
                }
            }
    ) { Box(Modifier.align(Alignment.Center).width(2.dp).height(14.dp).background(Blue)) }
}

@Composable
private fun TimelineFooter(
    project: Project,
    index: Int,
    vm: AppViewModel,
    ripple: Boolean
) {
    val panel = project.panels[index]
    Row(
        Modifier.fillMaxWidth().padding(horizontal = 8.dp, vertical = 3.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(5.dp)
    ) {
        SmallButton("+ Add Track") { vm.mutate(project.id) { it.copy(audioTracks = it.audioTracks + 1) } }
        SmallButton("-1f") { vm.trim(project.id, panel.id, -1, ripple) }
        SmallButton("+1f") { vm.trim(project.id, panel.id, 1, ripple) }
    }
}

/**
 * Pinch with two fingers anywhere on the timeline to zoom it. One finger is left alone, so scrolling, trimming
 * and moving clips keep working underneath.
 */
fun Modifier.pinchZoom(onZoomBy: (Float) -> Unit): Modifier = pointerInput(Unit) {
    awaitEachGesture {
        awaitFirstDown(requireUnconsumed = false, pass = PointerEventPass.Initial)
        do {
            val ev = awaitPointerEvent(PointerEventPass.Initial)
            val down = ev.changes.filter { it.pressed }
            if (down.size >= 2) {
                val now = (down[0].position - down[1].position).getDistance()
                val before = (down[0].previousPosition - down[1].previousPosition).getDistance()
                if (now > 0f && before > 0f) onZoomBy(now / before)
                ev.changes.forEach { it.consume() }
            }
        } while (ev.changes.any { it.pressed })
    }
}

@Composable
fun FrameStrip(
    project: Project,
    index: Int,
    onionOn: Boolean,
    onOnion: () -> Unit,
    onSelect: (Int) -> Unit,
    onAdd: () -> Unit,
    onExpand: () -> Unit,
    onPlay: () -> Unit,
    onMove: (from: Int, to: Int) -> Unit,
    onReordering: (Boolean) -> Unit,
    loop: Boolean = false,
    onLoop: () -> Unit = {},
    onPanelMenu: (Int) -> Unit = {},
    playing: Boolean = false,
    playFrame: () -> Float = { -1f },
    multi: Boolean = false,
    picked: Set<String> = emptySet(),
    onToggle: (Int) -> Unit = {},
    onMulti: () -> Unit = {},
    /** When given, replaces the onion skin button at the top of the left column. It is handed the size it should fill. */
    leftTop: (@Composable (Modifier) -> Unit)? = null,
    modifier: Modifier = Modifier,
    /** Animation mode shows only the thumbnails, with its own transport around them. */
    showControls: Boolean = true,
    accent: Color = Blue,
    background: Color = PillBase,
    showLeft: Boolean = showControls,
    showRight: Boolean = showControls
) {
    val listState = androidx.compose.foundation.lazy.rememberLazyListState()
    val density = LocalDensity.current
    val haptics = LocalHapticFeedback.current
    val ratio = project.aspect.coerceIn(0.6f, 2.4f)
    val itemH = 58.dp
    val itemWpx = with(density) { (itemH * ratio).toPx() }
    val stridePx = itemWpx + with(density) { 6.dp.toPx() }
    val lastIndex = project.panels.lastIndex

    // reorder state: the lifted panel keeps its slot in the list (hidden) so its gesture stays alive
    var dragFrom by remember { mutableIntStateOf(-1) }
    var dragX by remember { mutableFloatStateOf(0f) }
    var dragStartX by remember { mutableFloatStateOf(0f) }

    fun scrollPx(): Float = listState.firstVisibleItemIndex * stridePx + listState.firstVisibleItemScrollOffset
    fun target(): Int = if (dragFrom < 0) -1 else ((dragX + scrollPx() + itemWpx / 2f) / stridePx).toInt().coerceIn(0, lastIndex)
    fun finishDrag() {
        val from = dragFrom
        val to = target()
        val moved = kotlin.math.abs(dragX - dragStartX)
        dragFrom = -1
        onReordering(false)
        // dragging reorders; a tap on the current panel opens its menu
        if (from >= 0 && moved >= with(density) { 10.dp.toPx() } && to >= 0 && from != to) onMove(from, to)
    }
    fun cancelDrag() {
        dragFrom = -1
        onReordering(false)
    }

    // the panel under the playhead while the timeline plays, -1 otherwise
    val playIdx by remember(project) {
        derivedStateOf {
            val f = playFrame()
            if (f < 0f || project.panels.isEmpty()) -1 else project.starts.indexOfLast { it <= f }.coerceIn(0, project.panels.lastIndex)
        }
    }
    androidx.compose.runtime.LaunchedEffect(index) { if (dragFrom < 0) listState.animateScrollToItem(index.coerceAtLeast(0)) }
    androidx.compose.runtime.LaunchedEffect(playIdx) { if (playIdx >= 0 && dragFrom < 0) listState.animateScrollToItem(playIdx) }
    // scroll the strip when the lifted panel is held near either edge
    androidx.compose.runtime.LaunchedEffect(dragFrom) {
        while (dragFrom >= 0) {
            val viewW = listState.layoutInfo.viewportSize.width
            val centre = dragX + itemWpx / 2f
            val edge = itemWpx * 0.6f
            val dx = if (centre < edge) -14f else if (centre > viewW - edge) 14f else 0f
            if (dx != 0f) listState.scrollBy(dx)
            kotlinx.coroutines.delay(16)
        }
    }

    Row(
        modifier.fillMaxWidth().background(background).padding(vertical = 6.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        if (showLeft) {
            // two square buttons stacked to exactly the height of the thumbnails next to them
            val btn = (itemH - 2.dp) / 2
            val sq = RoundedCornerShape(8.dp)
            Column(Modifier.padding(horizontal = 6.dp), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                if (leftTop != null) leftTop(Modifier.size(btn)) else Box(
                    Modifier.size(btn).clip(sq).background(if (onionOn) Blue else Surface3).clickable(onClick = onOnion),
                    contentAlignment = Alignment.Center
                ) { Icon(Icons.Filled.Lightbulb, "Onion skin", tint = Color.White, modifier = Modifier.size(17.dp)) }
                Box(
                    Modifier.size(btn).clip(sq).background(if (multi) Blue else Surface3).clickable(onClick = onMulti),
                    contentAlignment = Alignment.Center
                ) { Icon(Icons.Filled.CheckCircle, if (multi) "Done selecting" else "Select panels", tint = Color.White, modifier = Modifier.size(17.dp)) }
            }
        }
        Box(Modifier.weight(1f)) {
            LazyRow(Modifier.fillMaxWidth(), state = listState, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                itemsIndexed(project.panels, key = { _, p -> p.id }) { i, p ->
                    val isPicked = multi && project.panels[i].id in picked
                    val sel = if (multi) isPicked else i == (if (playIdx >= 0) playIdx else index)
                    val dragTo = target()
                    val shift = when {
                        dragFrom < 0 || i == dragFrom -> 0f
                        dragFrom < dragTo && i in (dragFrom + 1)..dragTo -> -stridePx
                        dragFrom > dragTo && i in dragTo until dragFrom -> stridePx
                        else -> 0f
                    }
                    val animShift by androidx.compose.animation.core.animateFloatAsState(shift, label = "panelShift")
                    androidx.compose.runtime.DisposableEffect(p.id, i) {
                        onDispose { if (dragFrom == i) finishDrag() }
                    }
                    Box(
                        Modifier
                            .panelTap(sel) { if (multi) onToggle(i) else if (i == index) onPanelMenu(i) else onSelect(i) }
                            .height(itemH)
                            .aspectRatio(ratio)
                            .graphicsLayer {
                                translationX = animShift
                                alpha = if (i == dragFrom) 0f else 1f
                            }
                            .clip(RoundedCornerShape(8.dp))
                            .border(if (sel) 2.5.dp else 1.dp, if (sel) accent else Surface3, RoundedCornerShape(8.dp))
                            .pointerInput(i, stridePx, lastIndex, multi) {
                                // in select mode a tap picks the panel, so lifting to reorder is switched off
                                if (multi) return@pointerInput
                                detectDragGesturesAfterLongPress(
                                    onDragStart = {
                                        dragFrom = i
                                        dragX = i * stridePx - scrollPx()
                                        dragStartX = dragX
                                        haptics.performHapticFeedback(HapticFeedbackType.LongPress)
                                        onReordering(true)
                                    },
                                    onDrag = { change, amount ->
                                        change.consume()
                                        dragX += amount.x
                                    },
                                    onDragEnd = { finishDrag() },
                                    onDragCancel = { cancelDrag() }
                                )
                            }
                    ) {
                        PanelImage(p.thumb, Modifier.fillMaxSize(), 240)
                        if (isPicked) PickBadge()
                        Text(
                            "${i + 1}", fontSize = 10.sp, fontWeight = FontWeight.Bold,
                            modifier = Modifier.align(Alignment.BottomStart).padding(2.dp).clip(RoundedCornerShape(4.dp)).background(Color(0xB3000000)).padding(horizontal = 4.dp)
                        )
                        Text(
                            "${seconds(p.frames, project.fps)}s", fontSize = 9.sp, color = Color.White,
                            modifier = Modifier.align(Alignment.BottomEnd).padding(2.dp).clip(RoundedCornerShape(4.dp)).background(Color(0xB3000000)).padding(horizontal = 3.dp)
                        )
                    }
                }
                item {
                    Box(
                        Modifier.height(58.dp).width(46.dp).clip(RoundedCornerShape(8.dp)).background(Surface3).clickable(onClick = onAdd),
                        contentAlignment = Alignment.Center
                    ) { Icon(Icons.Filled.Add, "Add frame", tint = Color.White) }
                }
            }
            if (dragFrom in 0..lastIndex) {
                val lifted = project.panels[dragFrom]
                val slotX = target() * stridePx - scrollPx()
                // dashed drop slot
                Box(
                    Modifier
                        .align(Alignment.CenterStart)
                        .offset { IntOffset(slotX.roundToInt(), 0) }
                        .height(itemH)
                        .aspectRatio(ratio)
                        .clip(RoundedCornerShape(8.dp))
                        .background(mono(Color(0xFF12163A)))
                        .drawBehind {
                            drawRoundRect(
                                color = accent,
                                cornerRadius = androidx.compose.ui.geometry.CornerRadius(8.dp.toPx()),
                                style = Stroke(width = 2.dp.toPx(), pathEffect = PathEffect.dashPathEffect(floatArrayOf(14f, 10f)))
                            )
                        }
                )
                // the lifted panel follows the finger, tilted and raised above the strip
                Box(
                    Modifier
                        .align(Alignment.CenterStart)
                        .offset { IntOffset(dragX.roundToInt(), with(density) { (-14).dp.roundToPx() }) }
                        .graphicsLayer { rotationZ = -4f; scaleX = 1.06f; scaleY = 1.06f }
                        .shadow(10.dp, RoundedCornerShape(8.dp))
                        .height(itemH)
                        .aspectRatio(ratio)
                        .clip(RoundedCornerShape(8.dp))
                        .border(2.5.dp, accent, RoundedCornerShape(8.dp))
                ) {
                    PanelImage(lifted.thumb, Modifier.fillMaxSize(), 240)
                    Text(
                        "${dragFrom + 1}", fontSize = 10.sp, fontWeight = FontWeight.Bold,
                        modifier = Modifier.align(Alignment.BottomStart).padding(2.dp).clip(RoundedCornerShape(4.dp)).background(Color(0xB3000000)).padding(horizontal = 4.dp)
                    )
                    Text(
                        "${seconds(lifted.frames, project.fps)}s", fontSize = 9.sp, color = Color.White,
                        modifier = Modifier.align(Alignment.BottomEnd).padding(2.dp).clip(RoundedCornerShape(4.dp)).background(Color(0xB3000000)).padding(horizontal = 3.dp)
                    )
                }
            }
        }
        if (showRight) Column(Modifier.width(60.dp), horizontalAlignment = Alignment.CenterHorizontally) {
            Box(
                Modifier.size(40.dp).clip(RoundedCornerShape(20.dp)).background(Blue).clickable(onClick = onPlay),
                contentAlignment = Alignment.Center
            ) { Icon(if (playing) Icons.Filled.Pause else Icons.Filled.PlayArrow, if (playing) "Pause" else "Play", tint = Color.White) }
            Box(
                Modifier.padding(top = 4.dp).size(30.dp).clip(RoundedCornerShape(15.dp)).background(if (loop) Blue else Surface3).clickable(onClick = onLoop),
                contentAlignment = Alignment.Center
            ) { Icon(Icons.Filled.Repeat, if (loop) "Loop on" else "Loop off", tint = Color.White, modifier = Modifier.size(17.dp)) }
            TimecodeText(project, index, playFrame, TextStyle(fontSize = 10.sp, color = Muted), Modifier.padding(top = 3.dp), short = true)
        }
    }
}
