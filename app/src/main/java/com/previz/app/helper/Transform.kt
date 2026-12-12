package com.previz.app.helper

import android.graphics.Bitmap
import android.graphics.Matrix
import android.graphics.Paint
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.awaitEachGesture
import androidx.compose.foundation.gestures.awaitFirstDown
import androidx.compose.foundation.gestures.calculateCentroid
import androidx.compose.foundation.gestures.calculatePan
import androidx.compose.foundation.gestures.calculateRotation
import androidx.compose.foundation.gestures.calculateZoom
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Replay
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.drawIntoCanvas
import androidx.compose.ui.graphics.nativeCanvas
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlin.math.abs
import kotlin.math.cos
import kotlin.math.max
import kotlin.math.roundToInt
import kotlin.math.sin
import com.previz.app.ui.theme.Blue
import com.previz.app.screens.components.compose
import com.previz.app.ui.theme.mono
import com.previz.app.ui.theme.panelSurface

/**
 * Transform modes.
 * Free keeps the shape a rectangle or parallelogram, so it moves, scales, skews and rotates.
 * Distort moves corners independently, which gives a perspective warp.
 * Warp also moves the four edge handles, which bends the edges into curves.
 */
enum class TransformMode(val label: String) { Free("Free"), Distort("Distort"), Warp("Warp") }

/**
 * Eight handles, clockwise from the top left: 0 TL, 1 T, 2 TR, 3 R, 4 BR, 5 B, 6 BL, 7 L.
 * Even indexes are corners, odd indexes are edge handles. Positions are in frame bitmap coordinates.
 */
class TransformState(val source: Bitmap, rect: android.graphics.Rect, val layerId: String?) {
    private val initial: List<Offset> = run {
        val l = rect.left.toFloat()
        val t = rect.top.toFloat()
        val r = rect.right.toFloat()
        val b = rect.bottom.toFloat()
        listOf(
            Offset(l, t), Offset((l + r) / 2f, t), Offset(r, t), Offset(r, (t + b) / 2f),
            Offset(r, b), Offset((l + r) / 2f, b), Offset(l, b), Offset(l, (t + b) / 2f)
        )
    }
    var pts: List<Offset> by mutableStateOf(initial)
    var mode: TransformMode by mutableStateOf(TransformMode.Free)

    fun reset() {
        pts = initial
        mode = TransformMode.Free
    }

    fun switchTo(next: TransformMode) {
        if (next == mode) return
        pts = when (next) {
            TransformMode.Free -> toParallelogram(pts)
            TransformMode.Distort -> withMids(pts)
            TransformMode.Warp -> pts
        }
        mode = next
    }
}

private val HX = floatArrayOf(0f, 0.5f, 1f, 1f, 1f, 0.5f, 0f, 0f)
private val HY = floatArrayOf(0f, 0f, 0f, 0.5f, 1f, 1f, 1f, 0.5f)

private fun mid(a: Offset, b: Offset) = Offset((a.x + b.x) / 2f, (a.y + b.y) / 2f)

/** Rebuilds the four edge handles as the midpoints of the corners. */
private fun withMids(p: List<Offset>): List<Offset> = listOf(
    p[0], mid(p[0], p[2]), p[2], mid(p[2], p[4]), p[4], mid(p[4], p[6]), p[6], mid(p[6], p[0])
)

private fun toParallelogram(p: List<Offset>): List<Offset> {
    val tl = p[0]
    val tr = p[2]
    val bl = p[6]
    return withMids(listOf(tl, tl, tr, tr, tr + bl - tl, tr, bl, bl)) // only corners 0, 2, 4, 6 are read
}

/** Solves w = a * e1 + b * e2, or returns null when the axes are parallel. */
private fun solve(w: Offset, e1: Offset, e2: Offset): Pair<Float, Float>? {
    val det = e1.x * e2.y - e1.y * e2.x
    if (abs(det) < 1e-3f) return null
    val a = (w.x * e2.y - w.y * e2.x) / det
    val b = (e1.x * w.y - e1.y * w.x) / det
    return a to b
}

/** Free mode: scales about the opposite handle along the shape's own axes. [base] is the shape when the touch began. */
private fun freeDrag(base: List<Offset>, i: Int, p: Offset): List<Offset> {
    val tl = base[0]
    val u = base[2] - base[0]
    val v = base[6] - base[0]
    val hx = HX[i]
    val hy = HY[i]
    val ax = 1f - hx
    val ay = 1f - hy
    val anchor = tl + u * ax + v * ay
    val w = p - anchor
    val cx = 2f * hx - 1f
    val cy = 2f * hy - 1f
    var alpha = 1f
    var beta = 1f
    if (cx != 0f && cy != 0f) {
        val s = solve(w, u * cx, v * cy) ?: return base
        alpha = s.first
        beta = s.second
    } else if (cy == 0f) {
        val s = solve(w, u * cx, v) ?: return base
        alpha = s.first
    } else {
        val s = solve(w, u, v * cy) ?: return base
        beta = s.second
    }
    val minA = 12f / max(u.getDistance(), 1f)
    val minB = 12f / max(v.getDistance(), 1f)
    alpha = max(alpha, minA)
    beta = max(beta, minB)
    val nu = u * alpha
    val nv = v * beta
    val ntl = anchor - nu * ax - nv * ay
    return withMids(listOf(ntl, ntl, ntl + nu, ntl, ntl + nu + nv, ntl, ntl + nv, ntl))
}

private fun distortDrag(base: List<Offset>, i: Int, p: Offset): List<Offset> {
    val out = base.toMutableList()
    if (i % 2 == 0) {
        out[i] = p
    } else {
        val d = p - base[i]
        val a = (i + 7) % 8
        val b = (i + 1) % 8
        out[a] = base[a] + d
        out[b] = base[b] + d
    }
    return withMids(out)
}

private fun warpDrag(base: List<Offset>, i: Int, p: Offset): List<Offset> {
    val out = base.toMutableList()
    out[i] = p
    if (i % 2 == 0) {
        val d = (p - base[i]) * 0.5f
        val a = (i + 7) % 8
        val b = (i + 1) % 8
        out[a] = base[a] + d
        out[b] = base[b] + d
    }
    return out
}

private fun applyDrag(mode: TransformMode, base: List<Offset>, i: Int, p: Offset): List<Offset> = when (mode) {
    TransformMode.Free -> freeDrag(base, i, p)
    TransformMode.Distort -> distortDrag(base, i, p)
    TransformMode.Warp -> warpDrag(base, i, p)
}

private fun moveAll(base: List<Offset>, d: Offset): List<Offset> = base.map { it + d }

/** Result of snapping: the shifted points plus the frame lines (in bitmap coordinates) that were hit, or null. */
private class SnapResult(val pts: List<Offset>, val x: Float?, val y: Float?)

/**
 * Snaps a moved shape so its left edge, right edge or middle lands on the frame's left edge, right edge or vertical
 * centre, and its top edge, bottom edge or middle lands on the frame's top edge, bottom edge or horizontal centre.
 * [tol] is the pull distance in bitmap pixels.
 */
private fun snapMove(p: List<Offset>, w: Float, h: Float, tol: Float): SnapResult {
    val minX = p.minOf { it.x }; val maxX = p.maxOf { it.x }
    val minY = p.minOf { it.y }; val maxY = p.maxOf { it.y }
    fun pick(vals: FloatArray, targets: FloatArray): Pair<Float, Float>? {
        var best: Pair<Float, Float>? = null
        for (v in vals) for (t in targets) {
            val d = t - v
            if (abs(d) <= tol && (best == null || abs(d) < abs(best.first))) best = d to t
        }
        return best
    }
    val sx = pick(floatArrayOf(minX, (minX + maxX) / 2f, maxX), floatArrayOf(0f, w / 2f, w))
    val sy = pick(floatArrayOf(minY, (minY + maxY) / 2f, maxY), floatArrayOf(0f, h / 2f, h))
    val d = Offset(sx?.first ?: 0f, sy?.first ?: 0f)
    return SnapResult(if (d == Offset.Zero) p else p.map { it + d }, sx?.second, sy?.second)
}

/** Snaps one dragged handle to the frame edges and centre lines. */
private fun snapPoint(q: Offset, w: Float, h: Float, tol: Float): SnapResult {
    fun one(v: Float, a: FloatArray): Float? = a.filter { abs(it - v) <= tol }.minByOrNull { abs(it - v) }
    val tx = one(q.x, floatArrayOf(0f, w / 2f, w))
    val ty = one(q.y, floatArrayOf(0f, h / 2f, h))
    return SnapResult(listOf(Offset(tx ?: q.x, ty ?: q.y)), tx, ty)
}

/** Two finger pinch and twist: scales and rotates every point about the old centroid and moves it to the new one. */
private fun similarity(p: List<Offset>, oldC: Offset, newC: Offset, zoom: Float, degrees: Float): List<Offset> {
    val r = Math.toRadians(degrees.toDouble())
    val cs = cos(r).toFloat()
    val sn = sin(r).toFloat()
    return p.map { q ->
        val v = (q - oldC) * zoom
        newC + Offset(v.x * cs - v.y * sn, v.x * sn + v.y * cs)
    }
}

private fun hitHandle(screen: List<Offset>, p: Offset, radius: Float): Int {
    var best = -1
    var bestD = radius
    for (i in screen.indices) {
        val d = (screen[i] - p).getDistance()
        if (d <= bestD) {
            bestD = d
            best = i
        }
    }
    return best
}

private fun insideQuad(screen: List<Offset>, p: Offset): Boolean {
    val c = listOf(screen[0], screen[2], screen[4], screen[6])
    var pos = false
    var neg = false
    for (i in 0 until 4) {
        val a = c[i]
        val b = c[(i + 1) % 4]
        val cross = (b.x - a.x) * (p.y - a.y) - (b.y - a.y) * (p.x - a.x)
        if (cross > 0f) pos = true
        if (cross < 0f) neg = true
    }
    return !(pos && neg)
}

private fun quad(t: Float, a: Offset, m: Offset, b: Offset): Offset {
    val c = m * 2f - (a + b) * 0.5f
    val s = 1f - t
    return a * (s * s) + c * (2f * s * t) + b * (t * t)
}

/** Coons patch through the four corners and four edge handles, as a vertex grid for drawBitmapMesh. */
private fun warpMesh(p: List<Offset>, n: Int): FloatArray {
    val out = FloatArray((n + 1) * (n + 1) * 2)
    var k = 0
    for (j in 0..n) {
        val v = j.toFloat() / n
        for (i in 0..n) {
            val u = i.toFloat() / n
            val top = quad(u, p[0], p[1], p[2])
            val bottom = quad(u, p[6], p[5], p[4])
            val left = quad(v, p[0], p[7], p[6])
            val right = quad(v, p[2], p[3], p[4])
            val bilinear = p[0] * ((1f - u) * (1f - v)) + p[2] * (u * (1f - v)) + p[6] * ((1f - u) * v) + p[4] * (u * v)
            val pt = top * (1f - v) + bottom * v + left * (1f - u) + right * u - bilinear
            out[k++] = pt.x
            out[k++] = pt.y
        }
    }
    return out
}

/** Draws [src] deformed onto [target] by the eight handle positions. Used for the live preview and for the final commit. */
fun renderTransformed(target: android.graphics.Canvas, src: Bitmap, p: List<Offset>, mode: TransformMode) {
    val paint = Paint(Paint.ANTI_ALIAS_FLAG or Paint.FILTER_BITMAP_FLAG)
    if (mode == TransformMode.Warp) {
        val n = 16
        target.drawBitmapMesh(src, n, n, warpMesh(p, n), 0, null, 0, paint)
    } else {
        val w = src.width.toFloat()
        val h = src.height.toFloat()
        val m = Matrix()
        val s = floatArrayOf(0f, 0f, w, 0f, w, h, 0f, h)
        val d = floatArrayOf(p[0].x, p[0].y, p[2].x, p[2].y, p[4].x, p[4].y, p[6].x, p[6].y)
        m.setPolyToPoly(s, 0, d, 0, 4)
        target.drawBitmap(src, m, paint)
    }
}

/**
 * Floating transform above the canvas. It shows the live preview, eight handles, a reset button above the shape
 * and a confirm button below it. Dragging inside moves the shape, and two fingers pinch and twist it.
 */
@Composable
fun TransformOverlay(
    state: TransformState,
    session: DrawSession,
    onConfirm: () -> Unit,
    modifier: Modifier = Modifier
) {
    val density = LocalDensity.current
    val handleBlue = mono(Color(0xFF5B7CFF))
    val screen = state.pts.map { session.toScreen(it) }
    val dash = PathEffect.dashPathEffect(floatArrayOf(14f, 10f))
    // the frame lines the shape is currently snapped to (bitmap coordinates), shown while dragging
    var guideX by remember { mutableStateOf<Float?>(null) }
    var guideY by remember { mutableStateOf<Float?>(null) }

    Box(modifier.fillMaxSize()) {
        Canvas(
            Modifier
                .fillMaxSize()
                .pointerInput(state) {
                    val hitRadius = 30.dp.toPx()
                    awaitEachGesture {
                        val down = awaitFirstDown(requireUnconsumed = false)
                        val start = state.pts
                        val handles = start.map { session.toScreen(it) }
                        val h = hitHandle(handles, down.position, hitRadius)
                        val inside = h < 0 && insideQuad(handles, down.position)
                        val startB = session.toBitmap(down.position)
                        val grab = if (h >= 0) start[h] - startB else Offset.Zero
                        var multi = false
                        while (true) {
                            val ev = awaitPointerEvent()
                            val pressed = ev.changes.count { it.pressed }
                            if (pressed == 0) break
                            if (pressed >= 2) {
                                multi = true
                                val z = ev.calculateZoom()
                                val r = ev.calculateRotation()
                                val pan = ev.calculatePan()
                                val cen = ev.calculateCentroid()
                                val oldC = session.toBitmap(cen)
                                val newC = session.toBitmap(cen + pan)
                                state.pts = similarity(state.pts, oldC, newC, z, if (session.flip) -r else r)
                                guideX = null; guideY = null
                                ev.changes.forEach { it.consume() }
                            } else if (!multi) {
                                val c = ev.changes.firstOrNull { it.id == down.id } ?: break
                                if (!c.pressed) break
                                val cur = session.toBitmap(c.position)
                                val fw = session.engine.w.toFloat()
                                val fh = session.engine.h.toFloat()
                                val tol = 8.dp.toPx() / (session.scale * session.fit()).coerceAtLeast(0.01f)
                                when {
                                    h >= 0 -> {
                                        val sn = snapPoint(cur + grab, fw, fh, tol)
                                        guideX = sn.x; guideY = sn.y
                                        state.pts = applyDrag(state.mode, start, h, sn.pts[0])
                                    }
                                    inside -> {
                                        val sn = snapMove(moveAll(start, cur - startB), fw, fh, tol)
                                        guideX = sn.x; guideY = sn.y
                                        state.pts = sn.pts
                                    }
                                }
                                c.consume()
                            }
                        }
                        guideX = null; guideY = null
                    }
                }
        ) {
            drawIntoCanvas { c -> renderTransformed(c.nativeCanvas, state.source, screen, state.mode) }
            // snap guides: a line along the frame edge or centre the shape has snapped to
            val fw = session.engine.w.toFloat()
            val fh = session.engine.h.toFloat()
            val guide = Color(0xFFFF4DA6)
            guideX?.let { gx ->
                drawLine(guide, session.toScreen(Offset(gx, 0f)), session.toScreen(Offset(gx, fh)), strokeWidth = 1.5.dp.toPx(), pathEffect = dash)
            }
            guideY?.let { gy ->
                drawLine(guide, session.toScreen(Offset(0f, gy)), session.toScreen(Offset(fw, gy)), strokeWidth = 1.5.dp.toPx(), pathEffect = dash)
            }
            val outline = androidx.compose.ui.graphics.Path()
            if (state.mode == TransformMode.Warp) {
                val mesh = warpMesh(screen, 24)
                val n = 24
                fun at(i: Int, j: Int) = Offset(mesh[(j * (n + 1) + i) * 2], mesh[(j * (n + 1) + i) * 2 + 1])
                outline.moveTo(at(0, 0).x, at(0, 0).y)
                for (i in 1..n) outline.lineTo(at(i, 0).x, at(i, 0).y)
                for (j in 1..n) outline.lineTo(at(n, j).x, at(n, j).y)
                for (i in n - 1 downTo 0) outline.lineTo(at(i, n).x, at(i, n).y)
                for (j in n - 1 downTo 0) outline.lineTo(at(0, j).x, at(0, j).y)
            } else {
                outline.moveTo(screen[0].x, screen[0].y)
                outline.lineTo(screen[2].x, screen[2].y)
                outline.lineTo(screen[4].x, screen[4].y)
                outline.lineTo(screen[6].x, screen[6].y)
            }
            outline.close()
            drawPath(outline, handleBlue, style = Stroke(1.5.dp.toPx(), pathEffect = dash))
            val centre = mid(screen[0], screen[4])
            drawCircle(handleBlue.copy(alpha = 0.55f), 7.dp.toPx(), centre, style = Stroke(1.dp.toPx()))
            for (pt in screen) {
                drawCircle(Color.White, 8.dp.toPx(), pt)
                drawCircle(handleBlue, 8.dp.toPx(), pt, style = Stroke(2.dp.toPx()))
            }
        }

        // reset and confirm sit above the top edge, or below the bottom edge when there is no room above
        val btn = 40.dp
        val btnPx = with(density) { btn.toPx() }
        val gapPx = with(density) { 12.dp.toPx() }
        val above = screen[1].y > btnPx * 2f + gapPx * 3f
        val anchor = if (above) screen[1] else screen[5]
        val dir = if (above) -1f else 1f
        val cx = anchor.x.coerceIn(btnPx, (session.viewW - btnPx).coerceAtLeast(btnPx))
        val confirmY = anchor.y + dir * (btnPx / 2f + gapPx)
        val resetY = confirmY + dir * (btnPx + gapPx * 0.6f)
        Box(
            Modifier
                .offset { IntOffset((cx - btnPx / 2f).roundToInt(), (resetY - btnPx / 2f).roundToInt()) }
                .size(btn).clip(CircleShape).background(mono(Color(0xFF5B7CFF)))
                .clickable { state.reset() },
            contentAlignment = Alignment.Center
        ) { Icon(Icons.Filled.Replay, "Reset transform", tint = Color.White) }
        Box(
            Modifier
                .offset { IntOffset((cx - btnPx / 2f).roundToInt(), (confirmY - btnPx / 2f).roundToInt()) }
                .size(btn).clip(CircleShape).background(Blue)
                .clickable(onClick = onConfirm),
            contentAlignment = Alignment.Center
        ) { Icon(Icons.Filled.Check, "Apply transform", tint = Color.White) }

        Row(
            Modifier
                .align(Alignment.BottomCenter)
                .padding(bottom = 12.dp)
                .panelSurface(RoundedCornerShape(22.dp))
                .padding(4.dp),
            horizontalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            TransformMode.values().forEach { m ->
                val on = state.mode == m
                Box(
                    Modifier
                        .clip(RoundedCornerShape(18.dp))
                        .background(if (on) Blue else Color.Transparent)
                        .clickable { state.switchTo(m) }
                        .padding(horizontal = 14.dp, vertical = 7.dp)
                ) {
                    Text(m.label, fontSize = 13.sp, color = Color.White, fontWeight = if (on) FontWeight.Bold else FontWeight.Normal)
                }
            }
        }
    }
}
