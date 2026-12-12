package com.previz.app.screens.components

import android.graphics.Bitmap
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.awaitEachGesture
import androidx.compose.foundation.gestures.awaitFirstDown
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.snapshotFlow
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.drawscope.drawIntoCanvas
import androidx.compose.ui.graphics.nativeCanvas
import androidx.compose.ui.input.pointer.PointerType
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.conflate
import kotlinx.coroutines.withContext
import kotlin.math.PI
import kotlin.math.hypot
import kotlin.math.min
import kotlin.math.pow
import kotlin.math.roundToInt
import kotlin.math.sin
import com.previz.app.datasource.BrushPreset
import com.previz.app.helper.DrawEngine
import com.previz.app.ui.theme.LocalStore
import com.previz.app.ui.theme.Muted
import com.previz.app.ui.theme.Surface0
import com.previz.app.ui.theme.Surface2
import com.previz.app.helper.TipMasks

/*
 * Brush Studio for PreViz: one screen to tune a brush, with a live preview drawn by the app's own stroke engine.
 *
 * This file is original PreViz code. Its layout (tabs for Stroke, Tip, Paint and Pen over a preview), its setting
 * names and its value ranges were designed for PreViz's engine.
 */

enum class StudioKind { SLIDER, TOGGLE }

/**
 * One setting. [extra] settings have no field on [BrushPreset] and are kept in its `studio` map; the others
 * are read from and written to the brush's own fields (see [read] and [write]). [needsStamp] settings only
 * act on brushes that stamp a tip, so they are locked until the brush has one.
 */
class StudioParam(
    val key: String,
    val label: String,
    val min: Float = 0f,
    val max: Float = 1f,
    val def: Float = 0f,
    val kind: StudioKind = StudioKind.SLIDER,
    val needsStamp: Boolean = false,
    val extra: Boolean = false,
    val unit: String = "%"
) {
    fun shown(v: Float): String = when (unit) {
        "deg" -> "${v.roundToInt()}°"
        "x" -> "%.1f×".format(java.util.Locale.US, v)
        "plain" -> "%.1f".format(java.util.Locale.US, v)
        else -> "${(v * 100).roundToInt()}%"
    }
}

class StudioTab(val name: String, val note: String, val params: List<StudioParam>)

object StudioKeys {
    private const val PEN_NOTE = "How a stylus changes the stroke. Fingers are not affected."

    private val penParams = listOf(
        StudioParam("pressure_size", "Pressure changes size", def = 1f, extra = true),
        StudioParam("pressure_curve", "Pressure curve", 0.4f, 2.5f, def = 1f, unit = "plain", extra = true)
    )

    /** A brush's own stabilizer. On the canvas the stronger of this and the app's Stabilizer setting is used. */
    private val stabilizerParam = StudioParam("stabilizer", "Stabilizer", extra = true)

    val tabs: List<StudioTab> = listOf(
        StudioTab("Stroke", "How the stroke is laid down along the path.", listOf(
            StudioParam("spacing", "Spacing", 0.02f, 2f, def = 0.12f, needsStamp = true),
            StudioParam("spacing_jitter", "Spacing variation", extra = true, needsStamp = true),
            StudioParam("scatter", "Scatter", 0f, 2f, needsStamp = true),
            StudioParam("taper_start", "Start taper", extra = true),
            stabilizerParam
        )),
        StudioTab("Tip", "The shape that is stamped along the stroke.", listOf(
            StudioParam("round_tip", "Stamped round tip", kind = StudioKind.TOGGLE, extra = true),
            StudioParam("hardness", "Edge hardness", def = 1f),
            StudioParam("size_jitter", "Size variation", needsStamp = true),
            StudioParam("angle", "Angle", -180f, 180f, unit = "deg", needsStamp = true),
            StudioParam("follow", "Turn with the stroke", kind = StudioKind.TOGGLE, needsStamp = true),
            StudioParam("grain", "Paper grain", kind = StudioKind.TOGGLE)
        )),
        StudioTab("Paint", "How much colour goes down.", listOf(
            StudioParam("size", "Size", 0.1f, 4f, def = 1f, unit = "x"),
            StudioParam("opacity", "Opacity", 0.05f, 1f, def = 1f),
            StudioParam("flow", "Flow", 0.05f, 1f, def = 1f, needsStamp = true),
            StudioParam("opacity_jitter", "Opacity variation", extra = true, needsStamp = true)
        )),
        StudioTab("Pen", PEN_NOTE, penParams)
    )

    private val toolSize = StudioParam("size", "Size", 0.1f, 4f, def = 1f, unit = "x")
    private val toolHardness = StudioParam("hardness", "Edge hardness", def = 1f)

    /** Eraser settings: the ones the eraser engine reads. */
    val eraseTabs: List<StudioTab> = listOf(
        StudioTab("Eraser", "How the eraser takes paint away.", listOf(
            toolSize,
            toolHardness,
            StudioParam("flow", "Erase strength", 0.05f, 1f, def = 1f),
            stabilizerParam,
            StudioParam("grain", "Paper grain", kind = StudioKind.TOGGLE)
        )),
        StudioTab("Pen", PEN_NOTE, penParams)
    )

    /** Smudge settings. Smudging does not read stylus pressure, so there is no Pen tab. */
    val smudgeTabs: List<StudioTab> = listOf(
        StudioTab("Smudge", "How colour is dragged along the stroke.", listOf(
            toolSize,
            toolHardness,
            StudioParam("strength", "Strength", 0.05f, 1f, def = 0.5f),
            StudioParam("spacing", "Spacing", 0.05f, 0.5f, def = 0.175f),
            stabilizerParam
        ))
    )

    fun tabsFor(kind: String): List<StudioTab> = when (kind) { "erase" -> eraseTabs; "smudge" -> smudgeTabs; else -> tabs }

    /** The settings kept in [BrushPreset.studio]. */
    val extras: List<StudioParam> = tabs.flatMap { it.params }.filter { it.extra }
}

internal fun BrushPreset.read(p: StudioParam): Float = when (p.key) {
    "size" -> sizeMul
    "opacity" -> opacity
    "hardness" -> hardness
    "flow" -> flow
    "strength" -> strength
    "spacing" -> spacing
    "scatter" -> scatter
    "size_jitter" -> sizeJitter
    "angle" -> angle
    "follow" -> if (rotateWithStroke) 1f else 0f
    "grain" -> if (texture == "grain") 1f else 0f
    else -> sv(p.key, p.def)
}

internal fun BrushPreset.write(key: String, v: Float): BrushPreset = when (key) {
    "size" -> copy(sizeMul = v.coerceIn(0.1f, 4f))
    "opacity" -> copy(opacity = v.coerceIn(0.05f, 1f))
    "hardness" -> {
        val h = v.coerceIn(0f, 1f)
        // a tip the studio made follows the hardness; a tip from a file is left alone
        if (sv("round_tip", 0f) >= 0.5f) copy(hardness = h, tipMask = TipMasks.round(h)) else copy(hardness = h)
    }
    "flow" -> copy(flow = v.coerceIn(0.05f, 1f))
    "strength" -> copy(strength = v.coerceIn(0.05f, 1f))
    "spacing" -> copy(spacing = TipMasks.clampSpacing(v))
    "scatter" -> copy(scatter = v.coerceIn(0f, 2f))
    "size_jitter" -> copy(sizeJitter = v.coerceIn(0f, 1f))
    "angle" -> copy(angle = v.coerceIn(-180f, 180f))
    "follow" -> copy(rotateWithStroke = v >= 0.5f)
    "grain" -> copy(texture = if (v >= 0.5f) "grain" else "none")
    "round_tip" -> {
        val on = v >= 0.5f
        copy(studio = studio + (key to if (on) 1f else 0f), tipMask = if (on) TipMasks.round(hardness) else null)
    }
    else -> {
        val p = StudioKeys.extras.firstOrNull { it.key == key }
        if (p == null) this else copy(studio = studio + (key to v.coerceIn(p.min, p.max)))
    }
}

/**
 * How much a stylus press scales the stroke width for [b]. With the Pen settings left alone this is the same
 * 0.3 to 1.4 range the app has always used, so existing brushes feel the same.
 */
fun pressureScale(b: BrushPreset, pressure: Float): Float {
    val amount = b.sv("pressure_size", 1f).coerceIn(0f, 1f)
    val curved = pressure.coerceIn(0f, 1f).pow(b.sv("pressure_curve", 1f).coerceIn(0.4f, 2.5f))
    val base = (0.35f + 1.3f * curved).coerceIn(0.3f, 1.4f)
    return 1f + (base - 1f) * amount
}

private const val PAD_W = 960
private const val PAD_H = 320

private fun padInk(dark: Boolean): Int = if (dark) 0xFFF2F2F5.toInt() else 0xFF1B1B20.toInt()

/** Brush size on the pad, in pad pixels. */
private fun padSize(b: BrushPreset): Float {
    val base = when (b.kind) { "smudge" -> 0.13f; "erase" -> 0.12f; else -> 0.09f }
    return (PAD_H * base * b.sizeMul).coerceIn(3f, PAD_H * 0.4f)
}

/** What the Erase and Smudge pads start with: four bands of colour for the tool to work on. */
private fun drawBase(eng: DrawEngine) {
    val bmp = eng.bitmaps["pad"] ?: return
    bmp.eraseColor(0)
    val c = android.graphics.Canvas(bmp)
    val p = android.graphics.Paint()
    val colors = intArrayOf(0xFFE5484D.toInt(), 0xFFF5A524.toInt(), 0xFF3E9BFF.toInt(), 0xFF46C37B.toInt())
    val top = PAD_H * 0.1f
    val band = PAD_H * 0.8f / colors.size
    for (i in colors.indices) {
        p.color = colors[i]
        c.drawRect(PAD_W * 0.04f, top + band * i, PAD_W * 0.96f, top + band * (i + 1), p)
    }
    eng.version++
}

/**
 * Resets the pad and draws a sample through the real engine. A brush gets a wave with a light, firm, light pen
 * press. An eraser rubs out the same wave from the colour bands. A smudge is dragged up and down across them.
 */
private fun drawSample(eng: DrawEngine, b: BrushPreset, ink: Int) {
    if (b.kind == "brush") eng.bitmaps["pad"]?.eraseColor(0) else drawBase(eng)
    val steps = 180
    fun px(t: Float) = PAD_W * (0.07f + 0.86f * t)
    fun py(t: Float) = PAD_H * (0.5f + 0.2f * sin(t * 2f * PI.toFloat() * 1.5f))
    fun zig(t: Float) = PAD_H * (0.5f + 0.36f * sin(t * 2f * PI.toFloat() * 3f))
    when (b.kind) {
        "smudge" -> {
            eng.smudgeBegin("pad", px(0f), zig(0f), padSize(b), b)
            for (i in 1..steps) {
                val t = i / steps.toFloat()
                eng.smudgeMove(px(t), zig(t))
            }
            eng.smudgeEnd()
        }
        "erase" -> {
            eng.begin("pad", true, ink, padSize(b), px(0f), py(0f), b.hardness, null, b)
            for (i in 1..steps) {
                val t = i / steps.toFloat()
                val press = 0.15f + 0.85f * sin(PI.toFloat() * t)
                eng.move(px(t), py(t), pressureScale(b, press))
            }
            eng.end(1f, false, false)
        }
        else -> {
            eng.begin("pad", false, ink, padSize(b), px(0f), py(0f), b.hardness, b)
            for (i in 1..steps) {
                val t = i / steps.toFloat()
                val press = 0.15f + 0.85f * sin(PI.toFloat() * t)
                eng.move(px(t), py(t), pressureScale(b, press))
            }
            eng.end(b.opacity, false, b.texture == "grain")
        }
    }
}

/** One stroke the person drew on the pad, kept as raw points so it can be drawn again with whatever the sliders say now. */
private class PadStroke(val scale: Float) {
    /** x, y in pad pixels and the stylus pressure, or -1 for a finger. */
    val pts = ArrayList<FloatArray>()
}

private fun resetPad(eng: DrawEngine, kind: String) {
    if (kind == "brush") eng.bitmaps["pad"]?.eraseColor(0) else drawBase(eng)
}

/** Draws [s] through the engine with brush [b], with the same lazy rope the live pad uses. */
private fun replayStroke(eng: DrawEngine, b: BrushPreset, ink: Int, s: PadStroke) {
    val pts = s.pts
    if (pts.isEmpty()) return
    val kind = b.kind
    val first = pts[0]
    when (kind) {
        "smudge" -> eng.smudgeBegin("pad", first[0], first[1], padSize(b), b)
        "erase" -> eng.begin("pad", true, ink, padSize(b), first[0], first[1], b.hardness, null, b)
        else -> eng.begin("pad", false, ink, padSize(b), first[0], first[1], b.hardness, b)
    }
    val stab = b.sv("stabilizer", 0f).coerceIn(0f, 1f)
    val ropeLen = stab * 70f / s.scale.coerceAtLeast(0.01f)
    var rx = first[0]
    var ry = first[1]
    var rawX = rx
    var rawY = ry
    for (i in 1 until pts.size) {
        val p = pts[i]
        var mx = p[0]
        var my = p[1]
        rawX = mx
        rawY = my
        if (stab > 0.01f) {
            val len = hypot(mx - rx, my - ry)
            if (len <= ropeLen) continue
            rx += (mx - rx) * ((len - ropeLen) / len)
            ry += (my - ry) * ((len - ropeLen) / len)
            mx = rx
            my = ry
        }
        if (kind == "smudge") eng.smudgeMove(mx, my) else eng.move(mx, my, if (p[2] >= 0f) pressureScale(b, p[2]) else 1f)
    }
    if (stab > 0.01f) { if (kind == "smudge") eng.smudgeMove(rawX, rawY) else eng.move(rawX, rawY) }
    when (kind) {
        "smudge" -> eng.smudgeEnd()
        "erase" -> eng.end(1f, false, false)
        else -> eng.end(b.opacity, false, b.texture == "grain")
    }
}

/** Everything the pad shows: the sample until the person draws, then a clean pad with their strokes drawn again. */
private fun renderPad(eng: DrawEngine, b: BrushPreset, ink: Int, handDrawn: Boolean, strokes: List<PadStroke>) {
    eng.reseed(7L)
    if (!handDrawn) {
        drawSample(eng, b, ink)
    } else {
        resetPad(eng, b.kind)
        for (s in strokes) replayStroke(eng, b, ink, s)
    }
}

/**
 * The studio: edits a copy of [brush] and hands it to [onDone] when the person taps Done. Cancel and the back
 * button leave the brush as it was.
 */
@Composable
fun BrushStudio(brush: BrushPreset, onCancel: () -> Unit, onDone: (BrushPreset) -> Unit) {
    val store = LocalStore.current
    var draft by remember { mutableStateOf(brush) }
    var tab by remember { mutableStateOf(StudioKeys.tabsFor(brush.kind).first().name) }
    var darkPad by remember { mutableStateOf(true) }
    // the pad is one engine kept for the whole visit; the person's own strokes stay on it until Clear or Sample
    val pad = remember {
        DrawEngine(store, PAD_W, PAD_H).also { it.bitmaps["pad"] = Bitmap.createBitmap(PAD_W, PAD_H, Bitmap.Config.ARGB_8888) }
    }
    var drew by remember { mutableStateOf(false) }
    // any change here asks for a fresh preview
    var sampleTick by remember { mutableStateOf(0) }
    // what the person has drawn by hand, kept as points so every slider change can redraw it
    val strokes = remember { ArrayList<PadStroke>() }
    var skipped by remember { mutableStateOf(false) }
    // a second engine does the drawing off the main thread; a finished frame is copied onto the visible pad in one go
    val renderEng = remember {
        DrawEngine(store, PAD_W, PAD_H).also {
            it.bitmaps["pad"] = Bitmap.createBitmap(PAD_W, PAD_H, Bitmap.Config.ARGB_8888)
            it.keepHistory = false
        }
    }
    // Erase and Smudge pads start from colour bands, so the first touch and Reset bring those back instead of emptying the pad
    val isTool = brush.kind != "brush"
    val onFirstTouch: () -> Unit = {
        if (!drew) { if (isTool) drawBase(pad) else pad.bitmaps["pad"]?.eraseColor(0) }
        drew = true
    }
    val onClearPad: () -> Unit = {
        strokes.clear()
        if (isTool) drawBase(pad) else pad.bitmaps["pad"]?.eraseColor(0)
        drew = true
        pad.version++
        sampleTick++
    }
    val onStroke: (PadStroke) -> Unit = {
        strokes.add(it)
        // a change that came in while the finger was down is drawn now
        if (skipped) { skipped = false; sampleTick++ }
    }

    // The preview follows the sliders live: every change is drawn on a background thread, and while one frame is being
    // drawn only the newest change is kept, so dragging a slider never queues up or stutters.
    LaunchedEffect(Unit) {
        snapshotFlow { Triple(draft, darkPad, sampleTick) }.conflate().collect { (b, dark, _) ->
            val hand = drew
            val list = strokes.toList()
            withContext(Dispatchers.Default) { renderPad(renderEng, b, padInk(dark), hand, list) }
            val target = pad.bitmaps["pad"]
            when {
                target == null -> Unit
                pad.stroking || strokes.size != list.size || drew != hand -> {
                    // the person drew while this frame was being made, so it is stale: draw again once the finger is up
                    if (pad.stroking) skipped = true else sampleTick++
                }
                else -> {
                    val src = renderEng.bitmaps["pad"] ?: return@collect
                    val paint = android.graphics.Paint().apply { xfermode = android.graphics.PorterDuffXfermode(android.graphics.PorterDuff.Mode.SRC) }
                    android.graphics.Canvas(target).drawBitmap(src, 0f, 0f, paint)
                    pad.version++
                }
            }
        }
    }

    Dialog(
        onDismissRequest = onCancel,
        properties = DialogProperties(dismissOnClickOutside = false, usePlatformDefaultWidth = false)
    ) {
        BoxWithConstraints(Modifier.fillMaxSize().background(Surface0)) {
            val wide = maxWidth >= 700.dp
            Column(Modifier.fillMaxSize().navigationBarsPadding().padding(start = 12.dp, end = 12.dp, top = 12.dp, bottom = 20.dp)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    SmallButton("Cancel") { onCancel() }
                    BasicTextField(
                        value = draft.name,
                        onValueChange = { draft = draft.copy(name = it.take(40)) },
                        singleLine = true,
                        textStyle = TextStyle(color = Color.White, fontSize = 18.sp, fontWeight = FontWeight.Bold),
                        cursorBrush = SolidColor(Color.White),
                        modifier = Modifier.weight(1f).padding(horizontal = 12.dp)
                    )
                    SmallButton("Revert") { draft = brush }
                    Spacer(Modifier.width(6.dp))
                    SmallButton("Done", on = true) { onDone(draft.copy(name = draft.name.trim().ifEmpty { "Brush" })) }
                }
                Spacer(Modifier.height(10.dp))
                if (wide) {
                    Row(Modifier.weight(1f)) {
                        StudioSettings(draft, tab, { tab = it }, { k, v -> draft = draft.write(k, v) }, Modifier.width(380.dp).fillMaxHeight())
                        Spacer(Modifier.width(12.dp))
                        StudioPad(pad, draft, darkPad, { darkPad = !darkPad }, onFirstTouch, onStroke, { drew = false; strokes.clear(); sampleTick++ }, onClearPad, Modifier.weight(1f).fillMaxHeight())
                    }
                } else {
                    Column(Modifier.weight(1f)) {
                        StudioPad(pad, draft, darkPad, { darkPad = !darkPad }, onFirstTouch, onStroke, { drew = false; strokes.clear(); sampleTick++ }, onClearPad, Modifier.fillMaxWidth().height(190.dp))
                        Spacer(Modifier.height(10.dp))
                        StudioSettings(draft, tab, { tab = it }, { k, v -> draft = draft.write(k, v) }, Modifier.weight(1f).fillMaxWidth())
                    }
                }
            }
        }
    }
}

/** The preview and a pad to try the brush on by hand: finger or stylus, with the same engine the canvas uses. */
@Composable
private fun StudioPad(
    pad: DrawEngine,
    draft: BrushPreset,
    dark: Boolean,
    onToggleDark: () -> Unit,
    onDrew: () -> Unit,
    onStroke: (PadStroke) -> Unit,
    onSample: () -> Unit,
    onClear: () -> Unit,
    modifier: Modifier
) {
    val brushNow by rememberUpdatedState(draft)
    val darkNow by rememberUpdatedState(dark)
    Column(modifier) {
        Canvas(
            Modifier.fillMaxWidth().weight(1f).clip(RoundedCornerShape(14.dp))
                .background(if (dark) Color(0xFF1B1B20) else Color(0xFFF2F2EC))
                .pointerInput(pad) {
                    awaitEachGesture {
                        val down = awaitFirstDown(requireUnconsumed = false)
                        val scale = min(size.width / PAD_W.toFloat(), size.height / PAD_H.toFloat())
                        val ox = (size.width - PAD_W * scale) / 2f
                        val oy = (size.height - PAD_H * scale) / 2f
                        val b = brushNow
                        val kind = b.kind
                        onDrew()
                        val x0 = (down.position.x - ox) / scale
                        val y0 = (down.position.y - oy) / scale
                        val rec = PadStroke(scale)
                        rec.pts.add(floatArrayOf(x0, y0, -1f))
                        when (kind) {
                            "smudge" -> pad.smudgeBegin("pad", x0, y0, padSize(b), b)
                            "erase" -> pad.begin("pad", true, padInk(darkNow), padSize(b), x0, y0, b.hardness, null, b)
                            else -> pad.begin("pad", false, padInk(darkNow), padSize(b), x0, y0, b.hardness, b)
                        }
                        down.consume()
                        var id = down.id
                        // the same lazy rope as the canvas: the tool only follows once the finger is further than the rope away
                        val stab = b.sv("stabilizer", 0f).coerceIn(0f, 1f)
                        val ropeLen = stab * 70f / scale.coerceAtLeast(0.01f)
                        var rx = x0
                        var ry = y0
                        var rawX = x0
                        var rawY = y0
                        while (true) {
                            val ev = awaitPointerEvent()
                            val ch = ev.changes.firstOrNull { it.id == id } ?: ev.changes.firstOrNull() ?: break
                            id = ch.id
                            if (!ch.pressed) { ch.consume(); break }
                            var mx = (ch.position.x - ox) / scale
                            var my = (ch.position.y - oy) / scale
                            rawX = mx
                            rawY = my
                            rec.pts.add(floatArrayOf(mx, my, if (ch.type == PointerType.Stylus) ch.pressure else -1f))
                            if (stab > 0.01f) {
                                val len = hypot(mx - rx, my - ry)
                                if (len <= ropeLen) { ch.consume(); continue }
                                rx += (mx - rx) * ((len - ropeLen) / len)
                                ry += (my - ry) * ((len - ropeLen) / len)
                                mx = rx
                                my = ry
                            }
                            if (kind == "smudge") {
                                pad.smudgeMove(mx, my)
                            } else {
                                val ws = if (ch.type == PointerType.Stylus) pressureScale(b, ch.pressure) else 1f
                                pad.move(mx, my, ws)
                            }
                            ch.consume()
                        }
                        if (stab > 0.01f) {
                            // let the tool catch up with where the finger lifted
                            if (kind == "smudge") pad.smudgeMove(rawX, rawY) else pad.move(rawX, rawY)
                        }
                        when (kind) {
                            "smudge" -> pad.smudgeEnd()
                            "erase" -> pad.end(1f, false, false)
                            else -> pad.end(b.opacity, false, b.texture == "grain")
                        }
                        onStroke(rec)
                    }
                }
        ) {
            // reading the version makes the pad redraw as the stroke grows
            @Suppress("UNUSED_VARIABLE") val v = pad.version
            val layer = pad.bitmaps["pad"]
            val scale = min(size.width / PAD_W, size.height / PAD_H)
            val ox = (size.width - PAD_W * scale) / 2f
            val oy = (size.height - PAD_H * scale) / 2f
            drawIntoCanvas { c ->
                val nc = c.nativeCanvas
                nc.save()
                nc.translate(ox, oy)
                nc.scale(scale, scale)
                if (layer != null) nc.drawBitmap(layer, 0f, 0f, null)
                if (pad.stroking && brushNow.kind == "brush") {
                    val paint = android.graphics.Paint(android.graphics.Paint.FILTER_BITMAP_FLAG)
                    paint.alpha = (brushNow.opacity * 255).toInt().coerceIn(1, 255)
                    nc.drawBitmap(pad.strokeBitmap, 0f, 0f, paint)
                }
                nc.restore()
            }
        }
        Row(Modifier.padding(top = 8.dp), verticalAlignment = Alignment.CenterVertically) {
            SmallButton(if (dark) "Light pad" else "Dark pad") { onToggleDark() }
            Spacer(Modifier.width(6.dp))
            SmallButton("Sample") { onSample() }
            Spacer(Modifier.width(6.dp))
            SmallButton(if (draft.kind == "brush") "Clear" else "Reset") { onClear() }
        }
        Text(
            when (draft.kind) {
                "erase" -> "Rub here to try the eraser. Sample shows a pen press: light, firm, light. Reset brings the paint back."
                "smudge" -> "Drag across the colours to try the smudge. Reset brings the colours back."
                else -> "Draw here to try the brush. Sample shows a pen press: light, firm, light."
            },
            fontSize = 11.sp, color = Muted, modifier = Modifier.padding(top = 6.dp)
        )
    }
}

@Composable
private fun StudioSettings(
    draft: BrushPreset,
    tab: String,
    onTab: (String) -> Unit,
    onChange: (String, Float) -> Unit,
    modifier: Modifier
) {
    val tabs = StudioKeys.tabsFor(draft.kind)
    val current = tabs.firstOrNull { it.name == tab } ?: tabs.first()
    Column(modifier) {
        ChipRow(tabs.map { it.name }, current.name, onTab)
        Text(current.note, fontSize = 12.sp, color = Muted, modifier = Modifier.padding(top = 8.dp, bottom = 8.dp))
        // the settings that need a stamped tip are explained once here, with a button to turn the tip on
        val waiting = if (draft.tipMask == null) current.params.filter { it.needsStamp } else emptyList()
        if (waiting.isNotEmpty()) {
            val canTurnOn = tabs.any { t -> t.params.any { it.key == "round_tip" } }
            val names = if (waiting.size > 3) "Some settings" else waiting.joinToString(", ") { it.label }
            Row(
                Modifier.fillMaxWidth().padding(bottom = 8.dp).clip(RoundedCornerShape(12.dp)).background(Surface2).padding(start = 12.dp, top = 6.dp, bottom = 6.dp, end = 6.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    if (canTurnOn) "$names need a stamped tip." else "$names are not available for this tool.",
                    fontSize = 12.sp, color = Muted, modifier = Modifier.weight(1f).padding(end = 8.dp)
                )
                if (canTurnOn) SmallButton("Turn on", on = true) { onChange("round_tip", 1f) }
            }
        }
        Column(
            Modifier.weight(1f).fillMaxWidth().verticalScroll(rememberScrollState()),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            for (p in current.params) ParamRow(p, draft, onChange)
        }
    }
}

@Composable
private fun ParamRow(p: StudioParam, draft: BrushPreset, onChange: (String, Float) -> Unit) {
    val stamped = draft.tipMask != null
    val customTip = stamped && draft.sv("round_tip", 0f) < 0.5f
    val locked = (p.needsStamp && !stamped) || (p.key == "round_tip" && customTip)
    val v = draft.read(p)
    Box(Modifier.fillMaxWidth()) {
        Column(Modifier.fillMaxWidth().alpha(if (locked) 0.35f else 1f)) {
            when (p.kind) {
                StudioKind.TOGGLE -> ToggleRow(p.label, v >= 0.5f) { onChange(p.key, if (it) 1f else 0f) }
                StudioKind.SLIDER -> MiniSlider("${p.label}: ${p.shown(v)}", v, p.min..p.max) { onChange(p.key, it) }
            }
            if (p.key == "round_tip" && customTip) {
                Text("This brush has its own tip from a file.", fontSize = 11.sp, color = Muted)
            }
        }
        // a locked row swallows touches, so its slider cannot be dragged
        if (locked) Box(Modifier.matchParentSize().pointerInput(Unit) { detectTapGestures { } })
    }
}
