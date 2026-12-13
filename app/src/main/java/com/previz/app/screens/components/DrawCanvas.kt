package com.previz.app.screens.components

import androidx.compose.ui.graphics.drawscope.drawIntoCanvas
import com.previz.app.datamodel.clipBase
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.gestures.awaitEachGesture
import androidx.compose.foundation.gestures.awaitFirstDown
import androidx.compose.foundation.gestures.calculateCentroid
import androidx.compose.foundation.gestures.calculatePan
import androidx.compose.foundation.gestures.calculateRotation
import androidx.compose.foundation.gestures.calculateZoom
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.BlendMode
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.graphics.ColorMatrix
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.clipRect
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.pointer.PointerType
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.input.pointer.positionChange
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.drawText
import androidx.compose.ui.text.rememberTextMeasurer
import androidx.compose.ui.unit.IntSize
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlinx.coroutines.withTimeoutOrNull
import kotlin.math.abs
import kotlin.math.atan2
import kotlin.math.cos
import kotlin.math.roundToInt
import kotlin.math.sin
import com.previz.app.helper.DrawEngine
import com.previz.app.helper.DrawSession
import com.previz.app.datamodel.Layer
import com.previz.app.ui.theme.Paper
import com.previz.app.datasource.TapAction
import com.previz.app.ui.theme.mono

/** Two three-finger taps closer together than this (release to release) toggle Zen mode. */
private const val ZEN_DOUBLE_TAP_MS = 600L

fun DrawScope.drawLayerStack(
    engine: DrawEngine,
    layers: List<Layer>,
    activeId: String,
    brushOpacity: Float,
    showStroke: Boolean
) {
    if (engine.version < 0) return
    drawRect(Paper)
    val dst = IntSize(size.width.roundToInt(), size.height.roundToInt())
    for (l in layers) {
        if (!l.visible) continue
        val bmp = engine.bitmaps[l.id] ?: continue
        val a = if (l.draft) minOf(l.opacity, 0.3f) else l.opacity
        val filter = if (l.draft) ColorFilter.tint(mono(Color(0xFF3F7CFF)), BlendMode.SrcIn) else null
        val stroking = showStroke && engine.stroking && l.id == activeId
        val base = clipBase(layers, l)
        if (base == null) {
            drawImage(engine.imageOf(bmp), dstSize = dst, alpha = a, colorFilter = filter, blendMode = l.blend.compose)
            if (stroking) drawImage(engine.imageOf(engine.strokeBitmap), dstSize = dst, alpha = brushOpacity)
        } else {
            val mask = engine.bitmaps[base.id]
            if (!base.visible || mask == null) continue
            val group = androidx.compose.ui.graphics.Paint().apply { alpha = a; blendMode = l.blend.compose; colorFilter = filter }
            drawIntoCanvas { canvas ->
                canvas.saveLayer(androidx.compose.ui.geometry.Rect(0f, 0f, size.width, size.height), group)
                drawImage(engine.imageOf(bmp), dstSize = dst)
                if (stroking) drawImage(engine.imageOf(engine.strokeBitmap), dstSize = dst, alpha = brushOpacity)
                drawImage(engine.imageOf(mask), dstSize = dst, blendMode = BlendMode.DstIn)
                canvas.restore()
            }
        }
    }
}

private fun pieIndex(d: Offset): Int {
    val a = Math.toDegrees(atan2(d.y.toDouble(), d.x.toDouble()))
    val shifted = ((a + 126.0) % 360.0 + 360.0) % 360.0
    return (shifted / 72.0).toInt().coerceIn(0, 4)
}

private fun DrawScope.drawGuides(session: DrawSession) {
    val sx = size.width / session.engine.w
    val guide = mono(Color(0x883F5CFF))
    clipRect(0f, 0f, size.width, size.height) {
        when (session.perspType) {
            3 -> {
                val spacing = 80f * sx
                val cx = size.width / 2f
                val cy = size.height / 2f
                for (ang in listOf(30.0, 150.0, 90.0)) {
                    val r = Math.toRadians(ang)
                    val d = Offset(cos(r).toFloat(), -sin(r).toFloat())
                    val n = Offset(-d.y, d.x)
                    for (k in -40..40) {
                        val p = Offset(cx + n.x * k * spacing, cy + n.y * k * spacing)
                        drawLine(guide, p - d * 4000f, p + d * 4000f, 1.2f)
                    }
                }
            }
            else -> {
                for (vp in session.vps) {
                    val c = Offset(vp.x * sx, vp.y * sx)
                    for (i in 0 until 36) {
                        val r = Math.toRadians(i * 10.0)
                        val d = Offset(cos(r).toFloat(), sin(r).toFloat())
                        drawLine(guide, c, c + d * 6000f, 1.2f)
                    }
                    if (session.perspType == 4) {
                        for (k in 1..8) drawCircle(guide, k * 120f * sx, c, style = Stroke(1.2f))
                    }
                }
                if (session.perspType == 1 || session.perspType == 2) {
                    val y = (session.vps.firstOrNull()?.y ?: 0f) * sx
                    drawLine(Color(0xAAFFFFFF), Offset(0f, y), Offset(size.width, y), 1.5f)
                }
            }
        }
    }
    if (session.perspType != 3) {
        session.vps.forEachIndexed { i, vp ->
            val c = Offset(vp.x * sx, vp.y * sx)
            val col = if (i == 0) Color(0xFF5B7CFF) else if (i == 1) Color(0xFFFF7A59) else Color(0xFF3DDC84)
            drawCircle(Color(0xFF0B0B0E), 11f, c)
            drawCircle(col, 11f, c, style = Stroke(3f))
            drawCircle(col, 3f, c)
        }
    }
}

@OptIn(androidx.compose.ui.ExperimentalComposeUiApi::class)
@Composable
fun DrawCanvas(
    session: DrawSession,
    layers: List<Layer>,
    prev: ImageBitmap?,
    next: ImageBitmap?,
    prev2: ImageBitmap? = null,
    next2: ImageBitmap? = null,
    activeLayer: () -> Layer?,
    onUndo: () -> Unit,
    onRedo: () -> Unit,
    onZen: () -> Unit,
    onPie: (Int) -> Unit,
    onFill: (Offset) -> Unit,
    onSelect: (Offset, Offset) -> Unit,
    modifier: Modifier = Modifier
) {
    val engine = session.engine
    val scope = rememberCoroutineScope()
    val density = LocalDensity.current
    val activeCb by rememberUpdatedState(activeLayer)
    val undoCb by rememberUpdatedState(onUndo)
    val redoCb by rememberUpdatedState(onRedo)
    val zenCb by rememberUpdatedState(onZen)
    val pieCb by rememberUpdatedState(onPie)
    val fillCb by rememberUpdatedState(onFill)
    val selectCb by rememberUpdatedState(onSelect)
    val textMeasurer = rememberTextMeasurer()
    val dash = remember { androidx.compose.ui.graphics.PathEffect.dashPathEffect(floatArrayOf(14f, 10f)) }
    val blueTint = remember { ColorFilter.colorMatrix(ColorMatrix(floatArrayOf(0.35f, 0f, 0f, 0f, 0f, 0f, 0.55f, 0f, 0f, 0f, 0f, 0f, 1f, 0f, 0f, 0f, 0f, 0f, 1f, 0f))) }
    val greenTint = remember { ColorFilter.colorMatrix(ColorMatrix(floatArrayOf(0.4f, 0f, 0f, 0f, 0f, 0f, 1f, 0f, 0f, 0f, 0f, 0f, 0.45f, 0f, 0f, 0f, 0f, 0f, 1f, 0f))) }
    val redTint = remember { ColorFilter.colorMatrix(ColorMatrix(floatArrayOf(1f, 0f, 0f, 0f, 0f, 0f, 0.4f, 0f, 0f, 0f, 0f, 0f, 0.4f, 0f, 0f, 0f, 0f, 0f, 1f, 0f))) }

    Box(
        modifier
            .clipToBounds()
            .onSizeChanged {
                session.viewW = it.width.toFloat()
                session.viewH = it.height.toFloat()
            }
            .pointerInput(Unit) {
                val slop = viewConfiguration.touchSlop
                var lastThree = 0L
                var pendingRedo: Job? = null
                fun tapAction(code: Int) {
                    when (code) {
                        TapAction.UNDO -> undoCb()
                        TapAction.REDO -> redoCb()
                    }
                }
                awaitEachGesture {
                    val down = awaitFirstDown(requireUnconsumed = false)
                    val t0 = System.currentTimeMillis()
                    // Pen Mode: a finger can move the canvas or do nothing, but it never draws
                    val fingerBlocked = session.panMode || (session.penMode && down.type == PointerType.Touch)
                    val hit = if (session.perspOn && session.perspType != 3) {
                        session.vps.indexOfFirst { (session.toScreen(it) - down.position).getDistance() < 44f }
                    } else -1
                    if (hit >= 0) {
                        while (true) {
                            val ev = awaitPointerEvent()
                            val c = ev.changes.firstOrNull { it.id == down.id }
                            if (c == null || !c.pressed) break
                            session.vps[hit] = session.toBitmap(c.position)
                            c.consume()
                        }
                        return@awaitEachGesture
                    }
                    var decided = 0
                    val finished = withTimeoutOrNull(520L) {
                        while (decided == 0) {
                            val ev = awaitPointerEvent()
                            if (ev.changes.count { it.pressed } > 1) {
                                decided = 2
                            } else {
                                val c = ev.changes.firstOrNull { it.id == down.id }
                                if (c == null || !c.pressed) decided = 3
                                else if ((c.position - down.position).getDistance() > slop) decided = 1
                            }
                        }
                        true
                    }
                    if (finished == null) decided = 4

                    if (decided == 1 && fingerBlocked) {
                        while (true) {
                            val ev = awaitPointerEvent()
                            if (ev.changes.count { it.pressed } > 1) {
                                decided = 2
                                break
                            }
                            val c = ev.changes.firstOrNull { it.id == down.id }
                            if (c == null || !c.pressed) break
                            if (session.panMode || session.fingerMode == 1) {
                                session.transform(c.position, c.positionChange(), 1f, 0f)
                                c.consume()
                            }
                        }
                        if (decided == 1) decided = 0
                    }

                    if (decided == 3 && !fingerBlocked) {
                        val layer = activeCb()
                        if (layer != null && layer.visible) {
                            val b = session.toBitmap(down.position)
                            when (session.tool) {
                                0, 1 -> {
                                    session.engine.begin(layer.id, session.tool == 1, session.color, session.brushPx(), b.x, b.y, session.toolBrush().hardness, session.brush.takeIf { session.tool == 0 }, session.eraseBrush.takeIf { session.tool == 1 })
                                    session.engine.end(session.strokeOpacity(), layer.alphaLock, session.tool == 0 && session.brush.texture == "grain")
                                }
                                3 -> fillCb(b)
                                6 -> {
                                    val ids = layers
                                    when (session.selMode) {
                                        0 -> scope.launch {
                                            session.engine.wandSelect(ids, b.x.toInt(), b.y.toInt(), session.wandTol, session.selOp)
                                        }
                                        2 -> {
                                            val first = session.polyPts.firstOrNull()
                                            val closeDist = 28f / (session.scale * session.fit()).coerceAtLeast(0.01f)
                                            if (first != null && session.polyPts.size >= 3 && (b - first).getDistance() < closeDist) {
                                                closePolygon(session)
                                            } else session.polyPts.add(b)
                                        }
                                        5 -> session.engine.selectLayerContent(layer.id, session.selOp)
                                    }
                                }
                            }
                        }
                    }

                    if (decided == 1) {
                        val layer = activeCb()
                        val startB = session.toBitmap(down.position)
                        var guide: Offset? = null
                        var started = false
                        val tool = session.tool
                        if (layer != null && layer.visible) {
                            when (tool) {
                                2 -> {
                                    session.lasso.clear()
                                    session.lasso.add(startB)
                                }
                                3 -> Unit
                                4 -> {
                                    session.selA = startB
                                    session.selB = startB
                                }
                                5 -> session.engine.smudgeBegin(layer.id, startB.x, startB.y, session.brushPx(), session.smudgeBrush)
                                6 -> when (session.selMode) {
                                    1 -> {
                                        session.lasso.clear()
                                        session.lasso.add(startB)
                                    }
                                    3, 4 -> {
                                        session.selA = startB
                                        session.selB = startB
                                    }
                                }
                                7, 8 -> {
                                    session.selA = startB
                                    session.selB = startB
                                }
                                else -> session.engine.begin(layer.id, tool == 1, session.color, session.brushPx(), startB.x, startB.y, session.toolBrush().hardness, session.brush.takeIf { session.tool == 0 }, session.eraseBrush.takeIf { session.tool == 1 })
                            }
                        }
                        var cancelled = false
                        val stabAmount = session.stabilizerFor()
                        val stabOn = stabAmount > 0.01f && (tool == 0 || tool == 1 || tool == 5)
                        // rope length is measured in screen pixels so it feels the same at any zoom
                        val ropeLen = stabAmount * 70f / (session.scale * session.fit()).coerceAtLeast(0.01f)
                        var rope = startB
                        var lastRaw = startB
                        // Curve tool: rest the pen for a moment and the stroke snaps to a straight line, or an ellipse if it closed on itself
                        val strokePts = ArrayList<Offset>()
                        strokePts.add(startB)
                        // 0 none, 1 straight line, 2 ellipse or circle, 3 rectangle or square
                        var snapKind = 0
                        var snapCx = 0f
                        var snapCy = 0f
                        var snapRx = 0f
                        var snapRy = 0f
                        var snapRef = 1f
                        var snapScale = 1f
                        var restAnchor = down.position
                        var restSince = System.currentTimeMillis()
                        var holdChecked = false
                        val restTol = slop * session.curveTol / 5f
                        fun redrawSnapped() {
                            val lay = layer ?: return
                            val pts: List<Offset> = when (snapKind) {
                                2 -> List(65) { i ->
                                    val a = i / 64.0 * 2.0 * Math.PI
                                    Offset(snapCx + snapRx * snapScale * cos(a).toFloat(), snapCy + snapRy * snapScale * sin(a).toFloat())
                                }
                                3 -> {
                                    val rx = snapRx * snapScale
                                    val ry = snapRy * snapScale
                                    listOf(
                                        Offset(snapCx - rx, snapCy - ry), Offset(snapCx + rx, snapCy - ry),
                                        Offset(snapCx + rx, snapCy + ry), Offset(snapCx - rx, snapCy + ry),
                                        Offset(snapCx - rx, snapCy - ry)
                                    )
                                }
                                else -> {
                                    val first = strokePts.first()
                                    var end = lastRaw
                                    // a line that is almost level or plumb snaps exactly level or plumb
                                    val dx = end.x - first.x
                                    val dy = end.y - first.y
                                    val len = Math.hypot(dx.toDouble(), dy.toDouble()).toFloat()
                                    if (len > 1f) {
                                        if (abs(dy) < len * 0.04f) end = Offset(end.x, first.y)
                                        else if (abs(dx) < len * 0.04f) end = Offset(first.x, end.y)
                                    }
                                    listOf(first, end)
                                }
                            }
                            session.engine.cancel()
                            session.engine.begin(lay.id, false, session.color, session.brushPx(), pts[0].x, pts[0].y, session.brush.hardness, session.brush.takeIf { session.tool == 0 })
                            for (i in 1 until pts.size) session.engine.move(pts[i].x, pts[i].y)
                        }
                        while (true) {
                            val holdWatch = (session.curveTool || session.shapeRecognition) && tool == 0 && snapKind == 0 && guide == null &&
                                layer != null && layer.visible && strokePts.size >= 2 && !holdChecked
                            val ev = if (holdWatch) withTimeoutOrNull(40L) { awaitPointerEvent() } else awaitPointerEvent()
                            if (ev == null) {
                                if (System.currentTimeMillis() - restSince >= session.pauseMs) {
                                    val fit = recognizeShape(strokePts, session.shapeRecognition)
                                    if (fit != null) {
                                        snapKind = fit.kind
                                        snapCx = fit.cx
                                        snapCy = fit.cy
                                        snapRx = fit.rx
                                        snapRy = fit.ry
                                        snapScale = 1f
                                        snapRef = (lastRaw - Offset(fit.cx, fit.cy)).getDistance().coerceAtLeast(1f)
                                        redrawSnapped()
                                    } else {
                                        // nothing to snap to, so stop watching until the pen moves again
                                        holdChecked = true
                                    }
                                }
                                continue
                            }
                            val extra = ev.changes.count { it.pressed } > 1
                            if (extra && guide == null) {
                                cancelled = true
                                break
                            }
                            if (extra) ev.changes.forEach { it.consume() }
                            val c = ev.changes.firstOrNull { it.id == down.id }
                            if (c == null || !c.pressed) break
                            if (!started) {
                                val b0 = session.toBitmap(c.position)
                                guide = if (tool <= 2) session.snapGuide(startB, b0 - startB) else null
                                started = true
                            }
                            val g = if (extra) null else guide
                            if ((c.position - restAnchor).getDistance() > restTol) {
                                restAnchor = c.position
                                restSince = System.currentTimeMillis()
                                holdChecked = false
                            }
                            val widthScale = if (session.pressure && c.type == PointerType.Stylus) pressureScale(session.toolBrush(), c.pressure) else 1f
                            val pts = c.historical.map { it.position } + c.position
                            for (p in pts) {
                                var b = session.toBitmap(p)
                                lastRaw = b
                                if (g != null) {
                                    val v = b - startB
                                    val dist = v.x * g.x + v.y * g.y
                                    b = Offset(startB.x + g.x * dist, startB.y + g.y * dist)
                                }
                                if (stabOn) {
                                    // Lazy rope: the brush only moves once the finger is further than the rope length away.
                                    val d = b - rope
                                    val len = d.getDistance()
                                    if (len <= ropeLen) continue
                                    rope += d * ((len - ropeLen) / len)
                                    b = rope
                                }
                                if (layer != null && layer.visible) {
                                    when (tool) {
                                        2 -> session.lasso.add(b)
                                        3 -> Unit
                                        4 -> session.selB = b
                                        5 -> session.engine.smudgeMove(b.x, b.y)
                                        6 -> when (session.selMode) {
                                            1 -> session.lasso.add(b)
                                            3, 4 -> session.selB = b
                                        }
                                        7, 8 -> session.selB = b
                                        else -> {
                                            strokePts.add(b)
                                            if (snapKind == 0) session.engine.move(b.x, b.y, widthScale)
                                        }
                                    }
                                }
                            }
                            // after the snap the shape can still be adjusted: a line follows the finger, a rectangle or
                            // ellipse grows and shrinks with its distance from the centre. Lifting the pen confirms it.
                            if (snapKind == 1) {
                                redrawSnapped()
                            } else if (snapKind >= 2) {
                                val d = (lastRaw - Offset(snapCx, snapCy)).getDistance()
                                snapScale = (d / snapRef).coerceIn(0.2f, 6f)
                                redrawSnapped()
                            }
                            c.consume()
                        }
                        if (stabOn && !cancelled && layer != null && layer.visible && snapKind == 0) {
                            // let the brush catch up with where the finger lifted
                            var fin = lastRaw
                            val gg = guide
                            if (gg != null) {
                                val v = fin - startB
                                val dist = v.x * gg.x + v.y * gg.y
                                fin = Offset(startB.x + gg.x * dist, startB.y + gg.y * dist)
                            }
                            if (tool == 5) session.engine.smudgeMove(fin.x, fin.y) else session.engine.move(fin.x, fin.y)
                        }
                        if (layer != null && layer.visible) {
                            if (cancelled) {
                                session.engine.cancel()
                                session.engine.smudgeEnd()
                                session.lasso.clear()
                                session.selA = null
                                session.selB = null
                            } else when (tool) {
                                2 -> {
                                    if (session.lassoErase) session.engine.lassoErase(layer.id, session.lasso.toList(), session.opacity)
                                    else session.engine.lasso(layer.id, session.lasso.toList(), session.color, session.opacity, layer.alphaLock)
                                    session.lasso.clear()
                                }
                                3 -> Unit
                                4 -> {
                                    val a = session.selA
                                    val bb = session.selB
                                    session.selA = null
                                    session.selB = null
                                    if (a != null && bb != null) selectCb(a, bb)
                                }
                                5 -> session.engine.smudgeEnd()
                                6 -> {
                                    val a = session.selA
                                    val bb = session.selB
                                    session.selA = null
                                    session.selB = null
                                    when (session.selMode) {
                                        1 -> {
                                            if (session.lasso.size >= 3) {
                                                val path = android.graphics.Path()
                                                path.moveTo(session.lasso[0].x, session.lasso[0].y)
                                                for (i in 1 until session.lasso.size) path.lineTo(session.lasso[i].x, session.lasso[i].y)
                                                path.close()
                                                session.engine.selectPath(path, session.selOp)
                                            }
                                            session.lasso.clear()
                                        }
                                        3, 4 -> if (a != null && bb != null && abs(a.x - bb.x) > 3f && abs(a.y - bb.y) > 3f) {
                                            val path = android.graphics.Path()
                                            val rf = android.graphics.RectF(minOf(a.x, bb.x), minOf(a.y, bb.y), maxOf(a.x, bb.x), maxOf(a.y, bb.y))
                                            if (session.selMode == 3) path.addRect(rf, android.graphics.Path.Direction.CW)
                                            else path.addOval(rf, android.graphics.Path.Direction.CW)
                                            session.engine.selectPath(path, session.selOp)
                                        }
                                    }
                                }
                                7 -> {
                                    val a = session.selA
                                    val bb = session.selB
                                    session.selA = null
                                    session.selB = null
                                    if (a != null && bb != null && (a - bb).getDistance() > 3f) {
                                        session.engine.drawShape(
                                            layer.id, session.shapeKind, a, bb, session.color, session.opacity,
                                            session.shapeFilled, session.brushPx().coerceAtLeast(2f), layer.alphaLock
                                        )
                                    }
                                }
                                8 -> {
                                    val a = session.selA
                                    val bb = session.selB
                                    session.selA = null
                                    session.selB = null
                                    if (a != null && bb != null && (a - bb).getDistance() > 3f) {
                                        val end = when (session.gradEnd) {
                                            1 -> 0xFFFFFFFF.toInt()
                                            2 -> 0xFF000000.toInt()
                                            else -> (session.color and 0x00FFFFFF)
                                        }
                                        session.engine.drawGradient(
                                            layer.id, a, bb, session.color or 0xFF000000.toInt(), end,
                                            session.gradRadial, session.opacity, layer.alphaLock
                                        )
                                    }
                                }
                                else -> session.engine.end(session.strokeOpacity(), layer.alphaLock, session.tool == 0 && session.brush.texture == "grain")
                            }
                        }
                        if (cancelled) decided = 2
                    }

                    if (decided == 2) {
                        var maxPtr = 2
                        var moveAcc = 0f
                        var threeTravel = 0f
                        var transformed = false
                        var go = true
                        while (go) {
                            val e = awaitPointerEvent()
                            val pressed = e.changes.count { it.pressed }
                            if (pressed == 0) {
                                go = false
                            } else {
                                if (pressed > maxPtr) maxPtr = pressed
                                if (pressed >= 3) threeTravel += e.calculatePan().getDistance()
                                if (pressed >= 2) {
                                    val z = e.calculateZoom()
                                    val r = e.calculateRotation()
                                    val pan = e.calculatePan()
                                    val cen = e.calculateCentroid()
                                    moveAcc += pan.getDistance() + abs(z - 1f) * 300f + abs(r) * 4f
                                    if (maxPtr == 2 && moveAcc > slop * 2.5f) {
                                        transformed = true
                                        session.transform(cen, pan, z, r)
                                        e.changes.forEach { it.consume() }
                                    }
                                }
                            }
                        }
                        val held = System.currentTimeMillis() - t0
                        if (maxPtr >= 3) {
                            // A three finger tap. Fingers rarely land together, so two fingers may already have jittered the canvas
                            // a little; that must not stop the tap from counting. Only a real three finger drag cancels it.
                            if (held < 700L && threeTravel < slop * 8f) {
                                val now = System.currentTimeMillis()
                                if (now - lastThree < ZEN_DOUBLE_TAP_MS) {
                                    pendingRedo?.cancel()
                                    lastThree = 0L
                                    zenCb()
                                } else {
                                    lastThree = now
                                    pendingRedo?.cancel()
                                    pendingRedo = scope.launch {
                                        delay(ZEN_DOUBLE_TAP_MS)
                                        tapAction(session.threeTap)
                                    }
                                }
                            }
                        } else if (!transformed && held < 450L && maxPtr == 2) {
                            tapAction(session.twoTap)
                        }
                    }

                    if (decided == 4) {
                        session.pieCenter = down.position
                        session.pieHover = -1
                        while (true) {
                            val e = awaitPointerEvent()
                            val c = e.changes.firstOrNull { it.id == down.id }
                            if (c == null || !c.pressed) break
                            val d = c.position - down.position
                            session.pieHover = if (d.getDistance() < 30f) -1 else pieIndex(d)
                            c.consume()
                        }
                        val chosen = session.pieHover
                        session.pieCenter = null
                        session.pieHover = -1
                        if (chosen >= 0) pieCb(chosen)
                    }
                }
            }
    ) {
        val fitPx = session.fit()
        val wDp = with(density) { (engine.w * fitPx).toDp() }
        val hDp = with(density) { (engine.h * fitPx).toDp() }
        Box(
            Modifier
                .size(wDp, hDp)
                .align(Alignment.Center)
                .graphicsLayer {
                    scaleX = session.scale * (if (session.flip) -1f else 1f)
                    scaleY = session.scale
                    rotationZ = session.rot
                    translationX = session.offset.x
                    translationY = session.offset.y + session.baseY
                }
        ) {
            Canvas(Modifier.fillMaxSize()) {
                drawRect(Paper)
                val dst = IntSize(size.width.roundToInt(), size.height.roundToInt())
                if (session.onionOn) {
                    val pastTint = if (session.onionAnim) redTint else blueTint
                    val futureTint = if (session.onionAnim) greenTint else redTint
                    val oa = session.onionAlpha
                    if (session.onionBefore >= 2 && prev2 != null) drawImage(prev2, dstSize = dst, alpha = oa * 0.5f, colorFilter = pastTint, blendMode = BlendMode.Multiply)
                    if (session.onionAfter >= 2 && next2 != null) drawImage(next2, dstSize = dst, alpha = oa * 0.5f, colorFilter = futureTint, blendMode = BlendMode.Multiply)
                    if (session.onionBefore >= 1 && prev != null) drawImage(prev, dstSize = dst, alpha = oa, colorFilter = pastTint, blendMode = BlendMode.Multiply)
                    if (session.onionAfter >= 1 && next != null) drawImage(next, dstSize = dst, alpha = oa, colorFilter = futureTint, blendMode = BlendMode.Multiply)
                }
                val l = activeCb()
                drawLayerStackNoPaper(engine, layers, l?.id ?: "", session.strokeOpacity(), session.tool == 0)
                if (session.lasso.size > 1) {
                    val sx = size.width / engine.w
                    val path = Path()
                    path.moveTo(session.lasso[0].x * sx, session.lasso[0].y * sx)
                    for (i in 1 until session.lasso.size) path.lineTo(session.lasso[i].x * sx, session.lasso[i].y * sx)
                    drawPath(path, if (session.tool == 2 && session.lassoErase) Color(0xFFFF5A5F) else mono(Color(0xFF3F5CFF)), style = Stroke(2.5f, cap = StrokeCap.Round))
                }
                val sa = session.selA
                val sb = session.selB
                if (sa != null && sb != null) {
                    val sx = size.width / engine.w
                    val tl = Offset(minOf(sa.x, sb.x) * sx, minOf(sa.y, sb.y) * sx)
                    val sz = Size(abs(sa.x - sb.x) * sx, abs(sa.y - sb.y) * sx)
                    when {
                        session.tool == 7 && session.shapeKind == 0 || session.tool == 8 ->
                            drawLine(mono(Color(0xFF3F5CFF)), sa * sx, sb * sx, 3f, cap = StrokeCap.Round)
                        (session.tool == 7 && session.shapeKind == 2) || (session.tool == 6 && session.selMode == 4) -> {
                            drawOval(mono(Color(0x223F5CFF)), tl, sz)
                            drawOval(mono(Color(0xFF3F5CFF)), tl, sz, style = Stroke(2.5f, pathEffect = dash))
                        }
                        session.tool == 7 && session.shapeKind == 3 -> {
                            val tri = Path()
                            tri.moveTo(tl.x + sz.width / 2f, tl.y)
                            tri.lineTo(tl.x + sz.width, tl.y + sz.height)
                            tri.lineTo(tl.x, tl.y + sz.height)
                            tri.close()
                            drawPath(tri, mono(Color(0xFF3F5CFF)), style = Stroke(2.5f, pathEffect = dash))
                        }
                        else -> {
                            drawRect(mono(Color(0x223F5CFF)), tl, sz)
                            drawRect(mono(Color(0xFF3F5CFF)), tl, sz, style = Stroke(2.5f, pathEffect = dash))
                        }
                    }
                }
                if (session.tool == 6 && session.polyPts.isNotEmpty()) {
                    val sx = size.width / engine.w
                    val pp = session.polyPts
                    for (i in 1 until pp.size) drawLine(mono(Color(0xFF3F5CFF)), pp[i - 1] * sx, pp[i] * sx, 2.5f)
                    pp.forEachIndexed { i, o -> drawCircle(if (i == 0) Color(0xFFFFFFFF) else mono(Color(0xFF3F5CFF)), if (i == 0) 9f else 5f, o * sx) }
                }
                engine.selection?.let { sel ->
                    drawImage(engine.imageOf(sel), dstSize = dst, alpha = 0.16f, colorFilter = ColorFilter.tint(mono(Color(0xFF3F5CFF)), BlendMode.SrcIn))
                }
                engine.selOutline?.let { drawImage(engine.imageOf(it), dstSize = dst) }
                if (session.gridKind != 0) drawGridGuides(session, engine.w)
                if (engine.symmetry != 0) {
                    val axis = mono(Color(0xCC3F5CFF))
                    if (engine.symmetry == 1 || engine.symmetry == 3) drawLine(axis, Offset(size.width / 2f, 0f), Offset(size.width / 2f, size.height), 2f)
                    if (engine.symmetry == 2 || engine.symmetry == 3) drawLine(axis, Offset(0f, size.height / 2f), Offset(size.width, size.height / 2f), 2f)
                }
                if (session.perspOn) drawGuides(session)
            }
        }
        if (session.adjustingBrush) {
            // brush preview while a size or opacity slider is dragged: just the dot in the middle, no backing disc.
            // It grows with the size and fades with the opacity; a thin light ring keeps a dark dot readable on any canvas.
            Canvas(Modifier.fillMaxSize()) {
                val mid = Offset(size.width / 2f, size.height / 2f)
                val maxR = size.minDimension * 0.4f
                val r = (session.brushPx() * session.scale * session.fit() / 2f).coerceIn(0.75f, maxR)
                val ink = if (session.tool == 1) Color(0xFF8A8A94) else Color(session.color)
                drawCircle(ink.copy(alpha = ink.alpha * session.strokeOpacity()), r, mid)
                drawCircle(Color(0x99FFFFFF), r, mid, style = Stroke(1.dp.toPx()))
            }
        }
        val pc = session.pieCenter
        if (pc != null) {
            Canvas(Modifier.fillMaxSize()) {
                val labels = listOf("Undo", "Redo", "Eraser", "Flip", "Lasso fill")
                val outerR = 118f
                val innerR = 36f
                for (i in 0 until 5) {
                    val start = -126f + 72f * i + 1.5f
                    val path = Path()
                    path.arcTo(Rect(pc - Offset(outerR, outerR), Size(outerR * 2, outerR * 2)), start, 69f, true)
                    path.arcTo(Rect(pc - Offset(innerR, innerR), Size(innerR * 2, innerR * 2)), start + 69f, -69f, false)
                    path.close()
                    drawPath(path, if (i == session.pieHover) mono(Color(0xFF3F5CFF)) else Color(0xF21B1B20))
                    val mid = Math.toRadians((start + 34.5f).toDouble())
                    val lp = pc + Offset(cos(mid).toFloat(), sin(mid).toFloat()) * ((outerR + innerR) / 2f)
                    val layout = textMeasurer.measure(labels[i], TextStyle(color = Color.White, fontSize = 12.sp))
                    drawText(layout, topLeft = lp - Offset(layout.size.width / 2f, layout.size.height / 2f))
                }
                drawCircle(Color.White, 8f, pc)
            }
        }
    }
}

private fun DrawScope.drawLayerStackNoPaper(engine: DrawEngine, layers: List<Layer>, activeId: String, opacity: Float, showStroke: Boolean) {
    if (engine.version < 0) return
    val dst = IntSize(size.width.roundToInt(), size.height.roundToInt())
    for (l in layers) {
        if (!l.visible) continue
        val bmp = engine.bitmaps[l.id] ?: continue
        val a = if (l.draft) minOf(l.opacity, 0.3f) else l.opacity
        val filter = if (l.draft) ColorFilter.tint(mono(Color(0xFF3F7CFF)), BlendMode.SrcIn) else null
        val stroking = showStroke && engine.stroking && l.id == activeId
        val base = clipBase(layers, l)
        if (base == null) {
            drawImage(engine.imageOf(bmp), dstSize = dst, alpha = a, colorFilter = filter, blendMode = l.blend.compose)
            if (stroking) drawImage(engine.imageOf(engine.strokeBitmap), dstSize = dst, alpha = opacity)
        } else {
            val mask = engine.bitmaps[base.id]
            if (!base.visible || mask == null) continue
            val group = androidx.compose.ui.graphics.Paint().apply { alpha = a; blendMode = l.blend.compose; colorFilter = filter }
            drawIntoCanvas { canvas ->
                canvas.saveLayer(androidx.compose.ui.geometry.Rect(0f, 0f, size.width, size.height), group)
                drawImage(engine.imageOf(bmp), dstSize = dst)
                if (stroking) drawImage(engine.imageOf(engine.strokeBitmap), dstSize = dst, alpha = opacity)
                drawImage(engine.imageOf(mask), dstSize = dst, blendMode = BlendMode.DstIn)
                canvas.restore()
            }
        }
    }
}



fun closePolygon(session: DrawSession) {
    if (session.polyPts.size >= 3) {
        val path = android.graphics.Path()
        path.moveTo(session.polyPts[0].x, session.polyPts[0].y)
        for (i in 1 until session.polyPts.size) path.lineTo(session.polyPts[i].x, session.polyPts[i].y)
        path.close()
        session.engine.selectPath(path, session.selOp)
    }
    session.polyPts.clear()
}

private fun DrawScope.drawGridGuides(session: DrawSession, bitmapW: Int) {
    val line = mono(Color(0x883F5CFF))
    when (session.gridKind) {
        1 -> {
            val step = (session.gridSize * size.width / bitmapW).coerceAtLeast(12f)
            var x = step
            while (x < size.width) { drawLine(line, Offset(x, 0f), Offset(x, size.height), 1f); x += step }
            var y = step
            while (y < size.height) { drawLine(line, Offset(0f, y), Offset(size.width, y), 1f); y += step }
        }
        2 -> {
            for (k in 1..2) {
                drawLine(line, Offset(size.width * k / 3f, 0f), Offset(size.width * k / 3f, size.height), 1.5f)
                drawLine(line, Offset(0f, size.height * k / 3f), Offset(size.width, size.height * k / 3f), 1.5f)
            }
        }
        3 -> {
            drawLine(line, Offset(size.width / 2f, 0f), Offset(size.width / 2f, size.height), 1.5f)
            drawLine(line, Offset(0f, size.height / 2f), Offset(size.width, size.height / 2f), 1.5f)
            drawCircle(line, size.height * 0.04f, Offset(size.width / 2f, size.height / 2f), style = Stroke(1.5f))
        }
    }
}


private class ShapeFit(val kind: Int, val cx: Float, val cy: Float, val rx: Float, val ry: Float)

/** Spreads [n] points evenly along the stroke, so fast and slow parts of the stroke count the same. */
private fun resampleStroke(pts: List<Offset>, n: Int): List<Offset> {
    val cum = FloatArray(pts.size)
    for (i in 1 until pts.size) cum[i] = cum[i - 1] + (pts[i] - pts[i - 1]).getDistance()
    val total = cum.last()
    if (total <= 0f) return pts
    val out = ArrayList<Offset>(n)
    var j = 1
    for (k in 0 until n) {
        val target = total * k / (n - 1)
        while (j < pts.size - 1 && cum[j] < target) j++
        val seg = cum[j] - cum[j - 1]
        val t = if (seg <= 0f) 0f else ((target - cum[j - 1]) / seg).coerceIn(0f, 1f)
        out.add(pts[j - 1] + (pts[j] - pts[j - 1]) * t)
    }
    return out
}

/**
 * Decides what a paused stroke was meant to be. An open stroke is a straight line. A closed stroke is a rectangle
 * or an ellipse, whichever the stroke hugs more closely, and becomes a square or circle when it is nearly equal sided.
 * When [shapes] is off, only open strokes are snapped (to a line).
 */
private fun recognizeShape(pts: List<Offset>, shapes: Boolean): ShapeFit? {
    if (pts.size < 3) return null
    var x0 = Float.MAX_VALUE; var x1 = -Float.MAX_VALUE; var y0 = Float.MAX_VALUE; var y1 = -Float.MAX_VALUE
    for (p in pts) { x0 = minOf(x0, p.x); x1 = maxOf(x1, p.x); y0 = minOf(y0, p.y); y1 = maxOf(y1, p.y) }
    val w = x1 - x0
    val h = y1 - y0
    val diag = Math.hypot(w.toDouble(), h.toDouble()).toFloat()
    if (diag < 24f) return null
    val closed = pts.size > 12 && (pts.first() - pts.last()).getDistance() < diag * 0.3f
    if (!closed) return ShapeFit(1, 0f, 0f, 0f, 0f)
    if (!shapes) return null
    // a closed stroke that is hardly wider than the pen is a line that went out and came back
    if (w < 12f || h < 12f) return ShapeFit(1, 0f, 0f, 0f, 0f)
    val cx = (x0 + x1) / 2f
    val cy = (y0 + y1) / 2f
    var rx = w / 2f
    var ry = h / 2f
    val rs = resampleStroke(pts, 72)
    var ellErr = 0f
    var rectErr = 0f
    val half = minOf(rx, ry)
    for (p in rs) {
        val nx = (p.x - cx) / rx
        val ny = (p.y - cy) / ry
        ellErr += abs(Math.sqrt((nx * nx + ny * ny).toDouble()).toFloat() - 1f)
        val d = minOf(minOf(p.x - x0, x1 - p.x), minOf(p.y - y0, y1 - p.y)).coerceAtLeast(0f)
        rectErr += d / half
    }
    ellErr /= rs.size
    rectErr /= rs.size
    if (minOf(ellErr, rectErr) > 0.3f) return null
    if (abs(w - h) < 0.18f * maxOf(w, h)) {
        val r = (rx + ry) / 2f
        rx = r
        ry = r
    }
    return ShapeFit(if (rectErr < ellErr) 3 else 2, cx, cy, rx, ry)
}
