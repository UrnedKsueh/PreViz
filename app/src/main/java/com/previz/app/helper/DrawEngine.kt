package com.previz.app.helper

import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.BitmapShader
import android.graphics.BlurMaskFilter
import android.graphics.Canvas
import android.graphics.Paint
import android.graphics.Path
import android.graphics.Matrix
import android.graphics.PorterDuff
import android.graphics.PorterDuffColorFilter
import android.graphics.PorterDuffXfermode
import android.graphics.Shader
import android.graphics.Rect
import android.graphics.RectF
import android.graphics.LinearGradient
import android.graphics.RadialGradient
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.asImageBitmap
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import kotlin.math.abs
import kotlin.math.atan2
import kotlin.math.hypot
import kotlin.math.max
import kotlin.math.cos
import kotlin.math.min
import kotlin.math.sin
import com.previz.app.datasource.BrushLibrary
import com.previz.app.datasource.BrushPreset
import com.previz.app.datasource.DrawingPrefs
import com.previz.app.datamodel.Layer
import com.previz.app.datasource.ProjectStore
import com.previz.app.ui.theme.Style
import com.previz.app.datasource.TapAction
import com.previz.app.screens.components.compose

class DrawEngine(private val store: ProjectStore, val w: Int, val h: Int) {
    val bitmaps = mutableStateMapOf<String, Bitmap>()
    var version by mutableIntStateOf(0)
    val strokeBitmap: Bitmap = Bitmap.createBitmap(w, h, Bitmap.Config.ARGB_8888)
    private val strokeCanvas = Canvas(strokeBitmap)
    var stroking by mutableStateOf(false)
    val dirty = HashSet<String>()
    private val undoStack = ArrayDeque<Pair<String, Bitmap>>()
    private val redoStack = ArrayDeque<Pair<String, Bitmap>>()
    private var activeId = ""
    private var erasing = false

    /** Active selection: a bitmap whose alpha marks the selected pixels, or null when nothing is selected. */
    var selection by mutableStateOf<Bitmap?>(null)
        private set
    /** Marching-ants style outline of [selection], drawn on top of the canvas. */
    var selOutline by mutableStateOf<Bitmap?>(null)
        private set
    /** 0 off, 1 mirror left/right, 2 mirror up/down, 3 both. */
    var symmetry by mutableIntStateOf(0)

    // built once: these are used inside stroke and selection work, so a new Paint per use would churn the GC
    private val dstIn = Paint().apply { xfermode = PorterDuffXfermode(PorterDuff.Mode.DST_IN) }
    private val dstOut = Paint().apply { xfermode = PorterDuffXfermode(PorterDuff.Mode.DST_OUT) }

    // Compose wrappers for the layer bitmaps, so the canvas does not allocate one per layer per frame
    // (a wrapper holds its bitmap, so the cache is capped and simply emptied when it grows, never left to pile up)
    private val imageCache = java.util.IdentityHashMap<Bitmap, androidx.compose.ui.graphics.ImageBitmap>()
    fun imageOf(b: Bitmap): androidx.compose.ui.graphics.ImageBitmap {
        imageCache[b]?.let { return it }
        if (imageCache.size >= 32) imageCache.clear()
        val img = b.asImageBitmap()
        imageCache[b] = img
        return img
    }

    // the eraser draws straight into the layer: keep one Canvas for it instead of making one per touch move
    private var eraseTarget: Bitmap? = null
    private var eraseCanvas: Canvas? = null
    private fun canvasFor(b: Bitmap): Canvas {
        val cached = eraseCanvas
        if (eraseTarget !== b || cached == null) {
            eraseTarget = b
            return Canvas(b).also { eraseCanvas = it }
        }
        return cached
    }

    private fun mirrors(x: Float, y: Float): List<Pair<Float, Float>> = when (symmetry) {
        1 -> listOf((w - x) to y)
        2 -> listOf(x to (h - y))
        3 -> listOf((w - x) to y, x to (h - y), (w - x) to (h - y))
        else -> emptyList()
    }

    /** Keeps only the selected part of [b] (a copy; [b] is untouched). Returns [b] itself when nothing is selected. */
    private fun clipToSelection(b: Bitmap): Bitmap {
        val s = selection ?: return b
        val c = b.copy(Bitmap.Config.ARGB_8888, true)
        Canvas(c).drawBitmap(s, 0f, 0f, dstIn)
        return c
    }
    private var lx = 0f
    private var ly = 0f
    private val brushLine = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        style = Paint.Style.STROKE; strokeCap = Paint.Cap.ROUND; strokeJoin = Paint.Join.ROUND
    }
    private val brushFill = Paint(Paint.ANTI_ALIAS_FLAG).apply { style = Paint.Style.FILL }
    // DST_OUT (not CLEAR) so a soft edge, a flow below 1 and a grain texture take away only part of what is underneath
    private val eraseLine = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        style = Paint.Style.STROKE; strokeCap = Paint.Cap.ROUND; strokeJoin = Paint.Join.ROUND
        color = 0xFF000000.toInt()
        xfermode = PorterDuffXfermode(PorterDuff.Mode.DST_OUT)
    }
    private val eraseFill = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        style = Paint.Style.FILL
        color = 0xFF000000.toInt()
        xfermode = PorterDuffXfermode(PorterDuff.Mode.DST_OUT)
    }
    private val eraseGrain: Shader by lazy { BitmapShader(grainTile, Shader.TileMode.REPEAT, Shader.TileMode.REPEAT) }

    private fun readLayer(l: Layer): Bitmap {
        val f = l.file?.let { store.imageFile(it) }
        if (f != null && f.exists()) {
            val options = BitmapFactory.Options().apply {
                inMutable = true
                inPreferredConfig = Bitmap.Config.ARGB_8888
            }
            val d = BitmapFactory.decodeFile(f.path, options)
            if (d != null) {
                if (d.width == w && d.height == h) return d
                val out = Bitmap.createBitmap(w, h, Bitmap.Config.ARGB_8888)
                Canvas(out).drawBitmap(d, null, Rect(0, 0, w, h), null)
                return out
            }
        }
        return Bitmap.createBitmap(w, h, Bitmap.Config.ARGB_8888)
    }

    suspend fun load(layers: List<Layer>) {
        for (l in layers) {
            if (!bitmaps.containsKey(l.id)) {
                val b = withContext(Dispatchers.IO) { readLayer(l) }
                bitmaps[l.id] = b
            }
        }
        version++
    }


    fun putImage(layerId: String, frame: Bitmap) {
        bitmaps[layerId] = frame.copy(Bitmap.Config.ARGB_8888, true)
        dirty.add(layerId)
        version++
    }

    /** Told whenever an edit is recorded or taken back, so the app can keep one history across drawing and the timeline. */
    var onRecord: (() -> Unit)? = null
    var onDrop: (() -> Unit)? = null

    /** Off for throw-away engines (the Brush Studio preview), so they do not keep copies of the bitmap for undo. */
    var keepHistory = true

    /** Makes the random parts of a stroke (scatter, jitter) repeat exactly, so a preview does not shimmer between redraws. */
    fun reseed(seed: Long) { tipRandom.setSeed(seed) }

    private fun push(id: String, b: Bitmap) {
        if (!keepHistory) return
        undoStack.addLast(id to b.copy(Bitmap.Config.ARGB_8888, true))
        if (undoStack.size > 12) undoStack.removeFirst()
        onRecord?.invoke()
    }

    fun canUndo(): Boolean = undoStack.isNotEmpty()

    private val grainPaint = Paint().apply {
        xfermode = PorterDuffXfermode(PorterDuff.Mode.DST_IN)
        shader = BitmapShader(grainTile, Shader.TileMode.REPEAT, Shader.TileMode.REPEAT)
    }

    /** [hardness] below 1 feathers the stroke edge. The eraser ignores it. */
    private var baseSize = 1f
    private var tip: BrushPreset? = null
    private var tipBitmap: Bitmap? = null
    private var tipSource: TipMask? = null
    private var carry = 0f
    private val tipPaint = Paint(Paint.FILTER_BITMAP_FLAG)
    private val tipMatrix = Matrix()
    private val tipRandom = java.util.Random()
    // Brush Studio: read once per stroke from the brush, so the stamp loop does no map lookups
    private var spacingJitter = 0f
    private var opacityJitter = 0f
    private var taperLen = 0f
    private var travelled = 0f

    private fun tipBitmapFor(m: TipMask): Bitmap {
        val cached = tipBitmap
        if (cached != null && tipSource === m) return cached
        cached?.recycle()
        val px = IntArray(m.width * m.height) { ((m.alpha[it].toInt() and 255) shl 24) or 0xFFFFFF }
        val b = Bitmap.createBitmap(px, m.width, m.height, Bitmap.Config.ARGB_8888)
        tipBitmap = b
        tipSource = m
        return b
    }

    private fun stampAt(c: Canvas, px: Float, py: Float, d: Float, rot: Float, bmp: Bitmap) {
        val s = d.coerceAtLeast(1f) / max(bmp.width, bmp.height).toFloat()
        tipMatrix.reset()
        tipMatrix.postTranslate(-bmp.width / 2f, -bmp.height / 2f)
        tipMatrix.postScale(s, s)
        if (rot != 0f) tipMatrix.postRotate(rot)
        tipMatrix.postTranslate(px, py)
        c.drawBitmap(bmp, tipMatrix, tipPaint)
    }

    private fun stamp(c: Canvas, x: Float, y: Float, size: Float, dir: Float) {
        val t = tip ?: return
        val m = t.tipMask ?: return
        val bmp = tipBitmapFor(m)
        var d = size
        if (t.sizeJitter > 0f) d *= 1f - tipRandom.nextFloat() * t.sizeJitter
        var px = x
        var py = y
        if (t.scatter > 0f) {
            px += (tipRandom.nextFloat() - 0.5f) * 2f * t.scatter * size
            py += (tipRandom.nextFloat() - 0.5f) * 2f * t.scatter * size
        }
        val rot = t.angle + (if (t.rotateWithStroke) dir else 0f)
        if (opacityJitter > 0f) tipPaint.alpha = (t.flow * 255f * (1f - tipRandom.nextFloat() * opacityJitter)).toInt().coerceIn(1, 255)
        stampAt(c, px, py, d, rot, bmp)
        for ((mx, my) in mirrors(px, py)) stampAt(c, mx, my, d, rot, bmp)
    }

    private fun stampLine(c: Canvas, x0: Float, y0: Float, x1: Float, y1: Float, size: Float) {
        val t = tip ?: return
        val dx = x1 - x0
        val dy = y1 - y0
        val len = hypot(dx, dy)
        if (len <= 0f) return
        val step = (t.spacing * size).coerceAtLeast(1f)
        val dir = Math.toDegrees(atan2(dy, dx).toDouble()).toFloat()
        var next = carry
        while (next <= len) {
            val u = next / len
            stamp(c, x0 + dx * u, y0 + dy * u, size, dir)
            val gap = if (spacingJitter > 0f) 1f + (tipRandom.nextFloat() - 0.5f) * 2f * spacingJitter else 1f
            next += step * gap.coerceAtLeast(0.2f)
        }
        carry = next - len
    }

    fun begin(layerId: String, eraser: Boolean, color: Int, size: Float, x: Float, y: Float, hardness: Float = 1f, brush: BrushPreset? = null, eraseBrush: BrushPreset? = null) {
        val target = bitmaps[layerId] ?: return
        baseSize = size
        tip = if (!eraser && brush?.tipMask != null) brush else null
        carry = 0f
        travelled = 0f
        spacingJitter = if (eraser) 0f else (brush?.sv("spacing_jitter", 0f) ?: 0f)
        opacityJitter = if (eraser) 0f else (brush?.sv("opacity_jitter", 0f) ?: 0f)
        taperLen = if (eraser) 0f else (brush?.sv("taper_start", 0f) ?: 0f)
        tip?.let {
            tipPaint.colorFilter = PorterDuffColorFilter(color or 0xFF000000.toInt(), PorterDuff.Mode.SRC_IN)
            tipPaint.alpha = (it.flow * 255).toInt().coerceIn(1, 255)
        }
        activeId = layerId
        erasing = eraser
        stroking = true
        lx = x
        ly = y
        brushLine.color = color or 0xFF000000.toInt()
        brushLine.strokeWidth = size
        brushFill.color = color or 0xFF000000.toInt()
        val feather = if (eraser || hardness >= 0.98f) 0f else size * (1f - hardness) * 0.35f
        val blur = if (feather >= 0.5f) BlurMaskFilter(feather, BlurMaskFilter.Blur.NORMAL) else null
        brushLine.maskFilter = blur
        brushFill.maskFilter = blur
        // the eraser takes its softness, flow and texture from the Erase library preset
        val eHard = eraseBrush?.hardness ?: 1f
        val eFeather = if (eHard >= 0.98f) 0f else size * (1f - eHard) * 0.35f
        val eBlur = if (eFeather >= 0.5f) BlurMaskFilter(eFeather, BlurMaskFilter.Blur.NORMAL) else null
        eraseLine.maskFilter = eBlur
        eraseFill.maskFilter = eBlur
        val eAlpha = ((eraseBrush?.flow ?: 1f) * 255).toInt().coerceIn(13, 255)
        eraseLine.alpha = eAlpha
        eraseFill.alpha = eAlpha
        val eShader = if (eraseBrush?.texture == "grain") eraseGrain else null
        eraseLine.shader = eShader
        eraseFill.shader = eShader
        eraseLine.strokeWidth = size
        if (eraser) {
            push(layerId, target)
            val c = canvasFor(target)
            c.drawCircle(x, y, size / 2f, eraseFill)
            for ((mx, my) in mirrors(x, y)) c.drawCircle(mx, my, size / 2f, eraseFill)
        } else {
            strokeBitmap.eraseColor(0)
            val t = tip
            if (t != null) {
                stamp(strokeCanvas, x, y, size, 0f)
                carry = (t.spacing * size).coerceAtLeast(1f)
            } else {
                strokeCanvas.drawCircle(x, y, size / 2f, brushFill)
                for ((mx, my) in mirrors(x, y)) strokeCanvas.drawCircle(mx, my, size / 2f, brushFill)
            }
        }
        version++
    }

    /** [widthScale] thins or thickens this segment, which is how stylus pressure reaches the stroke. */
    fun move(x: Float, y: Float, widthScale: Float = 1f) {
        if (!stroking) return
        var scale = widthScale
        if (taperLen > 0f) {
            // the stroke starts thin and grows to full width over a few brush widths
            travelled += hypot(x - lx, y - ly)
            val reach = taperLen * 6f * baseSize
            scale *= (0.15f + 0.85f * (travelled / reach).coerceIn(0f, 1f))
        }
        if (scale != 1f || brushLine.strokeWidth != baseSize) {
            val w = (baseSize * scale).coerceAtLeast(1f)
            brushLine.strokeWidth = w
            eraseLine.strokeWidth = w
        }
        if (erasing) {
            val t = bitmaps[activeId] ?: return
            val c = canvasFor(t)
            c.drawLine(lx, ly, x, y, eraseLine)
            val m0 = mirrors(lx, ly)
            val m1 = mirrors(x, y)
            for (i in m0.indices) c.drawLine(m0[i].first, m0[i].second, m1[i].first, m1[i].second, eraseLine)
        } else {
            if (tip != null) {
                stampLine(strokeCanvas, lx, ly, x, y, brushLine.strokeWidth)
            } else {
                strokeCanvas.drawLine(lx, ly, x, y, brushLine)
                val m0 = mirrors(lx, ly)
                val m1 = mirrors(x, y)
                for (i in m0.indices) strokeCanvas.drawLine(m0[i].first, m0[i].second, m1[i].first, m1[i].second, brushLine)
            }
        }
        lx = x
        ly = y
        version++
    }

    /** [grain] roughens the finished stroke with a paper tooth pattern. */
    fun end(opacity: Float, alphaLock: Boolean, grain: Boolean = false) {
        if (!stroking) return
        stroking = false
        val t = bitmaps[activeId]
        if (t != null) {
            if (!erasing) {
                push(activeId, t)
                if (grain) strokeCanvas.drawRect(0f, 0f, w.toFloat(), h.toFloat(), grainPaint)
                selection?.let { strokeCanvas.drawBitmap(it, 0f, 0f, dstIn) }
                val p = Paint(Paint.FILTER_BITMAP_FLAG)
                p.alpha = (opacity * 255).toInt()
                if (alphaLock) p.xfermode = PorterDuffXfermode(PorterDuff.Mode.SRC_ATOP)
                Canvas(t).drawBitmap(strokeBitmap, 0f, 0f, p)
                strokeBitmap.eraseColor(0)
            } else {
                val sel = selection
                val orig = undoStack.lastOrNull()?.takeIf { it.first == activeId }?.second
                if (sel != null && orig != null) {
                    // the eraser only counts inside the selection: put the original back everywhere else
                    val cur = t.copy(Bitmap.Config.ARGB_8888, true)
                    Canvas(cur).drawBitmap(sel, 0f, 0f, dstIn)
                    val keep = orig.copy(Bitmap.Config.ARGB_8888, true)
                    Canvas(keep).drawBitmap(sel, 0f, 0f, dstOut)
                    t.eraseColor(0)
                    val c = Canvas(t)
                    c.drawBitmap(keep, 0f, 0f, null)
                    c.drawBitmap(cur, 0f, 0f, null)
                }
            }
            dirty.add(activeId)
        }
        redoStack.clear()
        version++
    }

    fun cancel() {
        if (!stroking) return
        stroking = false
        if (erasing) {
            val last = undoStack.removeLastOrNull()
            if (last != null) { bitmaps[last.first] = last.second; onDrop?.invoke() }
        } else {
            strokeBitmap.eraseColor(0)
        }
        version++
    }

    fun lasso(layerId: String, pts: List<Offset>, color: Int, opacity: Float, alphaLock: Boolean) {
        val t = bitmaps[layerId] ?: return
        if (pts.size < 3) return
        push(layerId, t)
        val path = Path()
        path.moveTo(pts[0].x, pts[0].y)
        for (i in 1 until pts.size) path.lineTo(pts[i].x, pts[i].y)
        path.close()
        val p = Paint(Paint.ANTI_ALIAS_FLAG)
        p.style = Paint.Style.FILL
        p.color = color or 0xFF000000.toInt()
        p.alpha = (opacity * 255).toInt()
        val sel = selection
        if (sel == null) {
            if (alphaLock) p.xfermode = PorterDuffXfermode(PorterDuff.Mode.SRC_ATOP)
            Canvas(t).drawPath(path, p)
        } else {
            val tmp = Bitmap.createBitmap(w, h, Bitmap.Config.ARGB_8888)
            Canvas(tmp).drawPath(path, p)
            Canvas(tmp).drawBitmap(sel, 0f, 0f, dstIn)
            val q = Paint()
            if (alphaLock) q.xfermode = PorterDuffXfermode(PorterDuff.Mode.SRC_ATOP)
            Canvas(t).drawBitmap(tmp, 0f, 0f, q)
        }
        dirty.add(layerId)
        redoStack.clear()
        version++
    }

    /** Lasso erase: rubs out everything inside the drawn shape. [opacity] sets how much is removed; a selection limits it. */
    fun lassoErase(layerId: String, pts: List<Offset>, opacity: Float) {
        val t = bitmaps[layerId] ?: return
        if (pts.size < 3) return
        push(layerId, t)
        val path = Path()
        path.moveTo(pts[0].x, pts[0].y)
        for (i in 1 until pts.size) path.lineTo(pts[i].x, pts[i].y)
        path.close()
        val p = Paint(Paint.ANTI_ALIAS_FLAG)
        p.style = Paint.Style.FILL
        p.color = 0xFF000000.toInt()
        p.alpha = (opacity.coerceIn(0f, 1f) * 255).toInt()
        // draw the shape as a mask first, so a selection can trim it before it is cut out of the layer
        val mask = Bitmap.createBitmap(w, h, Bitmap.Config.ARGB_8888)
        Canvas(mask).drawPath(path, p)
        val sel = selection
        if (sel != null) Canvas(mask).drawBitmap(sel, 0f, 0f, dstIn)
        Canvas(t).drawBitmap(mask, 0f, 0f, dstOut)
        mask.recycle()
        dirty.add(layerId)
        redoStack.clear()
        version++
    }

    fun undo(): Boolean {
        val last = undoStack.removeLastOrNull() ?: return false
        bitmaps[last.first]?.let { redoStack.addLast(last.first to it) }
        bitmaps[last.first] = last.second
        dirty.add(last.first)
        version++
        return true
    }

    fun redo(): Boolean {
        val last = redoStack.removeLastOrNull() ?: return false
        bitmaps[last.first]?.let { undoStack.addLast(last.first to it) }
        bitmaps[last.first] = last.second
        dirty.add(last.first)
        version++
        return true
    }

    fun takeDirty(): Map<String, Bitmap> {
        val out = HashMap<String, Bitmap>()
        val iter = dirty.iterator()
        while (iter.hasNext()) {
            val id = iter.next()
            if (id == holdId) continue
            bitmaps[id]?.let { out[id] = it.copy(Bitmap.Config.ARGB_8888, false) }
            iter.remove()
        }
        return out
    }

    // ---- v1.3: lift / place (transform and select), flood fill, smudge ----

    /** Layer whose pixels are lifted into a floating transform. It is not written to disk until the transform ends. */
    var holdId: String? = null
        private set

    class Lifted(val bitmap: Bitmap, val rect: Rect)

    private val clearPaint = Paint().apply { style = Paint.Style.FILL; xfermode = PorterDuffXfermode(PorterDuff.Mode.CLEAR) }

    private fun contentBounds(b: Bitmap, within: Rect): Rect? {
        if (within.width() <= 0 || within.height() <= 0) return null
        var minX = Int.MAX_VALUE
        var minY = Int.MAX_VALUE
        var maxX = -1
        var maxY = -1
        val row = IntArray(within.width())
        for (y in within.top until within.bottom) {
            b.getPixels(row, 0, within.width(), within.left, y, within.width(), 1)
            for (i in row.indices) {
                if ((row[i] ushr 24) != 0) {
                    val x = within.left + i
                    if (x < minX) minX = x
                    if (x > maxX) maxX = x
                    if (y < minY) minY = y
                    if (y > maxY) maxY = y
                }
            }
        }
        return if (maxX < 0) null else Rect(minX, minY, maxX + 1, maxY + 1)
    }

    /**
     * Cuts pixels out of a layer so they can float above it. With no region the whole drawing on the layer is lifted,
     * otherwise only the region. One undo step is recorded, so cancelLift or undo puts everything back.
     */
    fun lift(layerId: String, region: Rect?): Lifted? {
        val t = bitmaps[layerId] ?: return null
        val bounds = Rect(0, 0, w, h)
        val area = Rect(region ?: bounds)
        if (!area.intersect(bounds)) return null
        val content = contentBounds(t, area) ?: return null
        val r = if (region == null) content else area
        val piece = Bitmap.createBitmap(r.width(), r.height(), Bitmap.Config.ARGB_8888)
        Canvas(piece).drawBitmap(t, -r.left.toFloat(), -r.top.toFloat(), null)
        push(layerId, t)
        redoStack.clear()
        Canvas(t).drawRect(r, clearPaint)
        holdId = layerId
        version++
        return Lifted(piece, r)
    }

    fun cancelLift() {
        val last = undoStack.removeLastOrNull()
        if (last != null) { bitmaps[last.first] = last.second; onDrop?.invoke() }
        holdId = null
        version++
    }

    /** Draws the confirmed transform onto the layer it was lifted from. */
    fun place(layerId: String, draw: (Canvas) -> Unit) {
        val t = bitmaps[layerId] ?: return
        draw(Canvas(t))
        holdId = null
        dirty.add(layerId)
        redoStack.clear()
        version++
    }

    private fun near(a: Int, b: Int, tol: Int): Boolean {
        val aa = a ushr 24
        val ba = b ushr 24
        if (aa < 12 && ba < 12) return true
        return abs(aa - ba) <= tol &&
            abs(((a shr 16) and 255) - ((b shr 16) and 255)) <= tol &&
            abs(((a shr 8) and 255) - ((b shr 8) and 255)) <= tol &&
            abs((a and 255) - (b and 255)) <= tol
    }

    /** Region of pixels connected to (x, y) whose colour is within [tol] of the seed pixel. */
    private fun floodMask(px: IntArray, x: Int, y: Int, tol: Int): BooleanArray {
        val seed = px[y * w + x]
        val mask = BooleanArray(w * h)
        val stack = IntArray(w * h)
        var sp = 0
        val start = y * w + x
        mask[start] = true
        stack[sp++] = start
        while (sp > 0) {
            val p = stack[--sp]
            val cx = p % w
            if (cx > 0) { val q = p - 1; if (!mask[q] && near(px[q], seed, tol)) { mask[q] = true; stack[sp++] = q } }
            if (cx < w - 1) { val q = p + 1; if (!mask[q] && near(px[q], seed, tol)) { mask[q] = true; stack[sp++] = q } }
            if (p >= w) { val q = p - w; if (!mask[q] && near(px[q], seed, tol)) { mask[q] = true; stack[sp++] = q } }
            if (p < w * (h - 1)) { val q = p + w; if (!mask[q] && near(px[q], seed, tol)) { mask[q] = true; stack[sp++] = q } }
        }
        return mask
    }

    /**
     * Colours the closed area around (x, y), as seen across all visible layers (or just the target layer when
     * [sampleLayerOnly]), on the target layer behind its existing ink. [tolerance] is how different a colour may be,
     * [extend] grows the fill by that many pixels so soft line edges are covered.
     */
    suspend fun floodFill(
        layers: List<Layer>, targetId: String, x: Int, y: Int, color: Int, opacity: Float, alphaLock: Boolean,
        tolerance: Int = 48, extend: Int = 2, sampleLayerOnly: Boolean = false
    ) {
        if (bitmaps[targetId] == null || x !in 0 until w || y !in 0 until h) return
        val source = if (sampleLayerOnly) layers.filter { it.id == targetId } else layers
        val reference = Images.compositeFrom(source.filter { !it.draft || it.id == targetId }, bitmaps, w, h, false, false)
        val a = (opacity.coerceIn(0f, 1f) * 255).toInt()
        val fillColor = (color and 0x00FFFFFF) or (a shl 24)
        val fillBitmap = withContext(Dispatchers.Default) {
            val px = IntArray(w * h)
            reference.getPixels(px, 0, w, 0, 0, w, h)
            var mask = floodMask(px, x, y, tolerance.coerceIn(0, 255))
            repeat(extend.coerceIn(0, 24)) {
                val grown = mask.copyOf()
                for (i in mask.indices) {
                    if (mask[i]) continue
                    val cx = i % w
                    if ((cx > 0 && mask[i - 1]) || (cx < w - 1 && mask[i + 1]) || (i >= w && mask[i - w]) || (i < w * (h - 1) && mask[i + w])) grown[i] = true
                }
                mask = grown
            }
            val out = IntArray(w * h)
            for (i in out.indices) if (mask[i]) out[i] = fillColor
            Bitmap.createBitmap(out, w, h, Bitmap.Config.ARGB_8888)
        }
        val target = bitmaps[targetId] ?: return
        push(targetId, target)
        redoStack.clear()
        val paint = Paint(Paint.FILTER_BITMAP_FLAG)
        paint.xfermode = PorterDuffXfermode(if (alphaLock) PorterDuff.Mode.SRC_ATOP else PorterDuff.Mode.DST_OVER)
        Canvas(target).drawBitmap(clipToSelection(fillBitmap), 0f, 0f, paint)
        dirty.add(targetId)
        version++
    }

    // ---- selection -----------------------------------------------------------------------------

    private fun buildOutline(mask: Bitmap): Bitmap? {
        val px = IntArray(w * h)
        mask.getPixels(px, 0, w, 0, 0, w, h)
        val on = BooleanArray(w * h) { (px[it] ushr 24) > 127 }
        val out = IntArray(w * h)
        var any = false
        val d = 2
        for (y in 0 until h) {
            for (x in 0 until w) {
                val i = y * w + x
                if (!on[i]) continue
                any = true
                val edge = x < d || y < d || x >= w - d || y >= h - d ||
                    !on[i - d] || !on[i + d] || !on[i - d * w] || !on[i + d * w]
                if (edge) out[i] = if (((x + y) / 7) % 2 == 0) 0xFFFFFFFF.toInt() else 0xFF3F5CFF.toInt()
            }
        }
        if (!any) return null
        return Bitmap.createBitmap(out, w, h, Bitmap.Config.ARGB_8888)
    }

    private fun applySelection(b: Bitmap?) {
        val outline = b?.let { buildOutline(it) }
        selection = if (outline == null) null else b
        selOutline = outline
        version++
    }

    /** [op]: 0 replace, 1 add to the selection, 2 subtract from it. */
    fun setSelection(mask: Bitmap, op: Int) {
        val cur = selection
        val result: Bitmap? = when {
            op == 1 && cur != null -> cur.copy(Bitmap.Config.ARGB_8888, true).also { Canvas(it).drawBitmap(mask, 0f, 0f, null) }
            op == 2 -> if (cur == null) null else cur.copy(Bitmap.Config.ARGB_8888, true).also { Canvas(it).drawBitmap(mask, 0f, 0f, dstOut) }
            else -> mask
        }
        applySelection(result)
    }

    fun selectPath(path: Path, op: Int) {
        val b = Bitmap.createBitmap(w, h, Bitmap.Config.ARGB_8888)
        val p = Paint(Paint.ANTI_ALIAS_FLAG).apply { style = Paint.Style.FILL; color = 0xFF000000.toInt() }
        Canvas(b).drawPath(path, p)
        setSelection(b, op)
    }

    fun selectAll() {
        val b = Bitmap.createBitmap(w, h, Bitmap.Config.ARGB_8888)
        b.eraseColor(0xFF000000.toInt())
        applySelection(b)
    }

    fun clearSelection() = applySelection(null)

    fun invertSelection() {
        val cur = selection ?: return
        val b = Bitmap.createBitmap(w, h, Bitmap.Config.ARGB_8888)
        b.eraseColor(0xFF000000.toInt())
        Canvas(b).drawBitmap(cur, 0f, 0f, dstOut)
        applySelection(b)
    }

    /** Magic wand: selects the connected area of similar colour around (x, y). */
    suspend fun wandSelect(layers: List<Layer>, x: Int, y: Int, tolerance: Int, op: Int, layerOnly: String? = null) {
        if (x !in 0 until w || y !in 0 until h) return
        val source = if (layerOnly != null) layers.filter { it.id == layerOnly } else layers
        val ref = Images.compositeFrom(source.filter { !it.draft || it.id == layerOnly }, bitmaps, w, h, false, false)
        val mask = withContext(Dispatchers.Default) {
            val px = IntArray(w * h)
            ref.getPixels(px, 0, w, 0, 0, w, h)
            val m = floodMask(px, x, y, tolerance.coerceIn(0, 255))
            val out = IntArray(w * h)
            for (i in out.indices) if (m[i]) out[i] = 0xFF000000.toInt()
            Bitmap.createBitmap(out, w, h, Bitmap.Config.ARGB_8888)
        }
        setSelection(mask, op)
    }

    /** Selects everything that has been drawn on the layer. */
    fun selectLayerContent(layerId: String, op: Int) {
        val src = bitmaps[layerId] ?: return
        val b = Bitmap.createBitmap(w, h, Bitmap.Config.ARGB_8888)
        val p = Paint().apply { colorFilter = android.graphics.PorterDuffColorFilter(0xFF000000.toInt(), PorterDuff.Mode.SRC_IN) }
        Canvas(b).drawBitmap(src, 0f, 0f, p)
        setSelection(b, op)
    }

    // ---- filters, shapes and gradients ---------------------------------------------------------

    /** Replaces the layer with [result], limited to the selection, as one undoable step. */
    fun replaceLayer(layerId: String, result: Bitmap) {
        val t = bitmaps[layerId] ?: return
        push(layerId, t)
        val sel = selection
        val finalBmp = if (sel == null) result else {
            val keep = t.copy(Bitmap.Config.ARGB_8888, true)
            Canvas(keep).drawBitmap(sel, 0f, 0f, dstOut)
            val add = result.copy(Bitmap.Config.ARGB_8888, true)
            Canvas(add).drawBitmap(sel, 0f, 0f, dstIn)
            Canvas(keep).drawBitmap(add, 0f, 0f, null)
            keep
        }
        t.eraseColor(0)
        Canvas(t).drawBitmap(finalBmp, 0f, 0f, null)
        dirty.add(layerId)
        redoStack.clear()
        version++
    }

    fun layerCopy(layerId: String): Bitmap? = bitmaps[layerId]?.copy(Bitmap.Config.ARGB_8888, true)

    private fun compositeOnto(layerId: String, layerBits: Bitmap, alphaLock: Boolean) {
        val t = bitmaps[layerId] ?: return
        push(layerId, t)
        val p = Paint(Paint.FILTER_BITMAP_FLAG)
        if (alphaLock) p.xfermode = PorterDuffXfermode(PorterDuff.Mode.SRC_ATOP)
        Canvas(t).drawBitmap(clipToSelection(layerBits), 0f, 0f, p)
        dirty.add(layerId)
        redoStack.clear()
        version++
    }

    /** kind: 0 line, 1 rectangle, 2 ellipse, 3 triangle. */
    fun drawShape(
        layerId: String, kind: Int, a: Offset, b: Offset, color: Int, opacity: Float,
        filled: Boolean, strokeWidth: Float, alphaLock: Boolean
    ) {
        if (bitmaps[layerId] == null) return
        val bits = Bitmap.createBitmap(w, h, Bitmap.Config.ARGB_8888)
        val c = Canvas(bits)
        val p = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            this.color = (color and 0x00FFFFFF) or ((opacity.coerceIn(0f, 1f) * 255).toInt() shl 24)
            style = if (filled && kind != 0) Paint.Style.FILL else Paint.Style.STROKE
            this.strokeWidth = strokeWidth
            strokeCap = Paint.Cap.ROUND
            strokeJoin = Paint.Join.ROUND
        }
        val r = RectF(min(a.x, b.x), min(a.y, b.y), max(a.x, b.x), max(a.y, b.y))
        when (kind) {
            0 -> c.drawLine(a.x, a.y, b.x, b.y, p)
            1 -> c.drawRect(r, p)
            2 -> c.drawOval(r, p)
            else -> {
                val path = Path()
                path.moveTo((r.left + r.right) / 2f, r.top)
                path.lineTo(r.right, r.bottom)
                path.lineTo(r.left, r.bottom)
                path.close()
                c.drawPath(path, p)
            }
        }
        compositeOnto(layerId, bits, alphaLock)
    }

    /** Fills the layer (inside the selection if there is one) with a gradient from [from] to [to]. */
    fun drawGradient(layerId: String, a: Offset, b: Offset, from: Int, to: Int, radial: Boolean, opacity: Float, alphaLock: Boolean) {
        if (bitmaps[layerId] == null) return
        val bits = Bitmap.createBitmap(w, h, Bitmap.Config.ARGB_8888)
        val p = Paint(Paint.ANTI_ALIAS_FLAG)
        val dist = hypot(b.x - a.x, b.y - a.y).coerceAtLeast(1f)
        p.shader = if (radial) RadialGradient(a.x, a.y, dist, from, to, Shader.TileMode.CLAMP)
        else LinearGradient(a.x, a.y, b.x, b.y, from, to, Shader.TileMode.CLAMP)
        p.alpha = (opacity.coerceIn(0f, 1f) * 255).toInt()
        Canvas(bits).drawRect(0f, 0f, w.toFloat(), h.toFloat(), p)
        compositeOnto(layerId, bits, alphaLock)
    }

    private var smudging = false
    private var smudgeId = ""
    private var smudgeR = 6f
    private var smudgeX = 0f
    private var smudgeY = 0f
    private var smudgeCarry: Bitmap? = null
    private val smudgeIn = Paint(Paint.FILTER_BITMAP_FLAG).apply { xfermode = PorterDuffXfermode(PorterDuff.Mode.ADD) }

    private fun grab(t: Bitmap, x: Float, y: Float): Bitmap {
        val d = (smudgeR * 2f).toInt().coerceAtLeast(2)
        val out = Bitmap.createBitmap(d, d, Bitmap.Config.ARGB_8888)
        Canvas(out).drawBitmap(t, -(x - smudgeR), -(y - smudgeR), null)
        return out
    }

    private var smudgeStrength = 0.5f
    private var smudgeStep = 0.175f
    private var smudgeMaskIn: Paint? = null
    private var smudgeMaskOut: Paint? = null

    fun smudgeBegin(layerId: String, x: Float, y: Float, size: Float, brush: BrushPreset? = null) {
        val t = bitmaps[layerId] ?: return
        push(layerId, t)
        redoStack.clear()
        smudging = true
        smudgeId = layerId
        smudgeR = (size / 2f).coerceAtLeast(4f)
        smudgeStrength = (brush?.strength ?: 0.5f).coerceIn(0.05f, 1f)
        smudgeStep = (brush?.spacing ?: 0.175f).coerceIn(0.05f, 0.5f)
        // a radial mask: solid up to the brush's hardness, then fading to nothing at the rim
        val hard = (brush?.hardness ?: 1f).coerceIn(0f, 0.99f)
        val shader = RadialGradient(
            0f, 0f, smudgeR,
            intArrayOf(0xFF000000.toInt(), 0xFF000000.toInt(), 0x00000000),
            floatArrayOf(0f, hard, 1f), Shader.TileMode.CLAMP
        )
        smudgeMaskOut = Paint(Paint.ANTI_ALIAS_FLAG).apply { this.shader = shader; xfermode = PorterDuffXfermode(PorterDuff.Mode.DST_OUT) }
        smudgeMaskIn = Paint(Paint.ANTI_ALIAS_FLAG).apply { this.shader = shader; xfermode = PorterDuffXfermode(PorterDuff.Mode.DST_IN) }
        smudgeX = x
        smudgeY = y
        smudgeCarry = grab(t, x, y)
    }

    fun smudgeMove(x: Float, y: Float) {
        if (!smudging) return
        val t = bitmaps[smudgeId] ?: return
        val maskOut = smudgeMaskOut ?: return
        val maskIn = smudgeMaskIn ?: return
        val canvas = Canvas(t)
        val a = (smudgeStrength * 255).toInt().coerceIn(1, 255)
        smudgeIn.alpha = a
        maskOut.alpha = a
        val dist = hypot(x - smudgeX, y - smudgeY)
        val steps = max(1, (dist / (smudgeR * 2f * smudgeStep)).toInt())
        for (i in 1..steps) {
            val px = smudgeX + (x - smudgeX) * i / steps
            val py = smudgeY + (y - smudgeY) * i / steps
            val carry = smudgeCarry ?: return
            // the carried colour, faded toward the rim the same way the removal below is
            val dab = carry.copy(Bitmap.Config.ARGB_8888, true)
            val dc = Canvas(dab)
            dc.translate(smudgeR, smudgeR)
            // a rectangle, so the corners outside the circle (where the gradient is clear) are wiped too
            dc.drawRect(-smudgeR, -smudgeR, smudgeR, smudgeR, maskIn)
            canvas.save()
            canvas.translate(px, py)
            canvas.drawCircle(0f, 0f, smudgeR, maskOut)
            canvas.restore()
            canvas.drawBitmap(dab, px - smudgeR, py - smudgeR, smudgeIn)
            dab.recycle()
            smudgeCarry = grab(t, px, py)
            carry.recycle()
        }
        smudgeX = x
        smudgeY = y
        version++
    }

    fun smudgeEnd() {
        if (!smudging) return
        smudging = false
        smudgeCarry?.recycle()
        smudgeCarry = null
        dirty.add(smudgeId)
        version++
    }

    fun mergedVisible(layers: List<Layer>): Bitmap {
        return Images.compositeFrom(layers, bitmaps, w, h, false, false)
    }
}

class DrawSession(initial: DrawEngine) {
    var engine by mutableStateOf(initial)
    var scale by mutableFloatStateOf(1f)
    var rot by mutableFloatStateOf(0f)
    var offset by mutableStateOf(Offset.Zero)
    /** Fixed vertical shift of the picture inside the view (the Animatic portrait view is taller than the picture and hangs it near the top). */
    var baseY by mutableFloatStateOf(0f)
    var flip by mutableStateOf(false)
    var viewW by mutableFloatStateOf(1f)
    var viewH by mutableFloatStateOf(1f)
    var tool by mutableIntStateOf(0)
    var color by mutableIntStateOf(0xFF2B2A28.toInt())
    var sizeFrac by mutableFloatStateOf(0.25f)
    var opacity by mutableFloatStateOf(1f)
    var activeLayer by mutableStateOf("")
    var perspOn by mutableStateOf(false)
    var perspType by mutableIntStateOf(1)
    var snap by mutableStateOf(true)
    /** 0 = off. Higher values make the brush trail the finger on a longer, smoother "rope". */
    var stabilizer by mutableFloatStateOf(0f)
    // Drawing Settings
    var penMode by mutableStateOf(false)
    var fingerMode by mutableIntStateOf(0)
    /** Hand mode: one finger slides the canvas instead of drawing. */
    var panMode by mutableStateOf(false)
    var pressure by mutableStateOf(true)
    var curveTool by mutableStateOf(false)
    var shapeRecognition by mutableStateOf(false)
    var pauseMs by mutableIntStateOf(345)
    var curveTol by mutableIntStateOf(5)
    var twoTap by mutableIntStateOf(TapAction.UNDO)
    var threeTap by mutableIntStateOf(TapAction.REDO)
    var rotSnap by mutableStateOf(true)

    fun drawingPrefs() = DrawingPrefs(penMode, fingerMode, pressure, curveTool, shapeRecognition, pauseMs, curveTol, twoTap, threeTap, rotSnap)

    fun applyDrawingPrefs(p: DrawingPrefs) {
        penMode = p.penMode
        fingerMode = p.fingerMode
        pressure = p.pressure
        curveTool = p.curveTool
        shapeRecognition = p.shapeRecognition
        pauseMs = p.pauseMs
        curveTol = p.curveTol
        twoTap = p.twoTap
        threeTap = p.threeTap
        rotSnap = p.rotSnap
    }

    val vps = mutableStateListOf<Offset>()
    var pieCenter by mutableStateOf<Offset?>(null)
    var pieHover by mutableIntStateOf(-1)
    val lasso = mutableStateListOf<Offset>()
    /** Lasso tool mode: false paints the shape with the ink colour, true erases it. */
    var lassoErase by mutableStateOf(false)
    var onionOn by mutableStateOf(false)
    var onionAlpha by mutableFloatStateOf(0.35f)
    /** How many frames before and after the current one show in the onion skin: 0, 1 or 2. */
    var onionBefore by mutableIntStateOf(1)
    var onionAfter by mutableIntStateOf(1)
    /** Animation mode colours: past frames red, future frames green. The other modes keep blue and red. */
    var onionAnim by mutableStateOf(false)
    var selA by mutableStateOf<Offset?>(null)
    var selB by mutableStateOf<Offset?>(null)

    // selection tool: 0 wand, 1 lasso, 2 polygon, 3 rectangle, 4 ellipse, 5 layer content
    var selMode by mutableIntStateOf(3)
    // how the next selection combines with the current one: 0 replace, 1 add, 2 subtract
    var selOp by mutableIntStateOf(0)
    val polyPts = mutableStateListOf<Offset>()

    // fill settings
    var fillTol by mutableIntStateOf(48)
    var wandTol by mutableIntStateOf(32)
    var fillExtend by mutableIntStateOf(2)
    var fillOpacity by mutableFloatStateOf(1f)
    var fillLayerOnly by mutableStateOf(false)

    // shape tool: 0 line, 1 rectangle, 2 ellipse, 3 triangle
    var shapeKind by mutableIntStateOf(1)
    var shapeFilled by mutableStateOf(false)

    // gradient tool
    var gradRadial by mutableStateOf(false)
    // 0 transparent, 1 white, 2 black
    var gradEnd by mutableIntStateOf(0)

    // grid guides: 0 off, 1 grid, 2 thirds, 3 centre cross
    var gridKind by mutableIntStateOf(0)
    var gridSize by mutableFloatStateOf(80f)

    /** The brush picked in the Brushes panel. Eraser and smudge ignore it. */
    var brush by mutableStateOf(BrushLibrary.builtIn[1])
    var eraseBrush by mutableStateOf(BrushLibrary.erase[0])
    var smudgeBrush by mutableStateOf(BrushLibrary.smudge[0])

    /** The preset of the tool in use: its own library for the eraser and the smudge. */
    fun toolBrush(): BrushPreset = when (tool) { 1 -> eraseBrush; 5 -> smudgeBrush; else -> brush }

    /** The app's Stabilizer setting, or the current brush's own when that is stronger. */
    fun stabilizerFor(): Float = maxOf(stabilizer, toolBrush().sv("stabilizer", 0f).coerceIn(0f, 1f))

    fun brushPx(): Float = (2f + sizeFrac * sizeFrac * 90f) * (if (tool == 0 || tool == 1 || tool == 5) toolBrush().sizeMul else 1f)

    /** Opacity used for the live preview and the final stroke: the slider times the brush's own opacity. */
    fun strokeOpacity(): Float = if (tool == 0) (opacity * brush.opacity).coerceIn(0.05f, 1f) else opacity

    fun fit(): Float = min(viewW / engine.w, viewH / engine.h) * 0.97f

    fun toBitmap(p: Offset): Offset {
        val vx = p.x - viewW / 2f - offset.x
        val vy = p.y - viewH / 2f - offset.y - baseY
        val r = Math.toRadians(-rot.toDouble())
        val cs = cos(r).toFloat()
        val sn = sin(r).toFloat()
        val k = scale * fit()
        var wx = (vx * cs - vy * sn) / k
        val wy = (vx * sn + vy * cs) / k
        if (flip) wx = -wx
        return Offset(wx + engine.w / 2f, wy + engine.h / 2f)
    }

    fun toScreen(b: Offset): Offset {
        var qx = b.x - engine.w / 2f
        val qy = b.y - engine.h / 2f
        if (flip) qx = -qx
        val k = scale * fit()
        val r = Math.toRadians(rot.toDouble())
        val cs = cos(r).toFloat()
        val sn = sin(r).toFloat()
        val sx = qx * k
        val sy = qy * k
        return Offset(sx * cs - sy * sn + viewW / 2f + offset.x, sx * sn + sy * cs + viewH / 2f + offset.y + baseY)
    }

    /** True while a brush size or opacity slider is being dragged: the canvas shows a preview dot in the middle. */
    var adjustingBrush by mutableStateOf(false)

    /** True on the Shot and Editor pages: the picture stays fixed where the page puts it and cannot be moved, zoomed or turned. */
    var viewLocked by mutableStateOf(false)

    /** The Timeline page's own zoom, tilt and position, kept aside while the picture is locked on the other pages. */
    class SavedView(val scale: Float, val rot: Float, val raw: Float, val offset: Offset)

    fun saveView() = SavedView(scale, rot, rawRot, offset)

    fun restoreView(v: SavedView) {
        scale = v.scale
        rot = v.rot
        rawRot = v.raw
        offset = v.offset
    }

    fun transform(centroid: Offset, pan: Offset, zoom: Float, rotDeg: Float) {
        if (viewLocked) return
        val q = toBitmap(centroid)
        scale = (scale * zoom).coerceIn(0.2f, 14f)
        rawRot += if (flip) -rotDeg else rotDeg
        rot = snapAngle(rawRot)
        offset = Offset.Zero
        val s = toScreen(q)
        offset = centroid + pan - s
    }

    /** Mirrors the canvas top to bottom on screen. A vertical mirror is a horizontal mirror turned half a circle. */
    fun flipVertical() {
        flip = !flip
        applyRot(180f - rot)
        if (!viewLocked) offset = Offset(offset.x, -offset.y - 2f * baseY)
    }

    fun resetView() {
        scale = 1f
        rot = 0f
        rawRot = 0f
        offset = Offset.Zero
    }

    /** Pans the canvas so the picture point [b] (in bitmap pixels) sits in the middle of the screen. */
    fun centerOn(b: Offset) {
        if (viewLocked) return
        offset = Offset.Zero
        val s = toScreen(b)
        offset = Offset(viewW / 2f, viewH / 2f) - s
    }

    /** Sets the canvas tilt directly, keeping the raw gesture angle in step. */
    fun applyRot(deg: Float) {
        rawRot = deg
        rot = deg
    }

    // The raw two finger angle. The shown tilt snaps to the nearest quarter turn within 3 degrees, so a small accidental twist levels itself.
    private var rawRot = 0f

    private fun snapAngle(a: Float): Float {
        val n = Math.round(a / 90f) * 90f
        return if (rotSnap && kotlin.math.abs(a - n) < 3f) n else a
    }

    fun resetVps() {
        val w = engine.w.toFloat()
        val h = engine.h.toFloat()
        vps.clear()
        when (perspType) {
            0 -> vps.add(Offset(w / 2f, h / 2f))
            1 -> {
                vps.add(Offset(-w * 0.35f, h * 0.55f))
                vps.add(Offset(w * 1.35f, h * 0.55f))
            }
            2 -> {
                vps.add(Offset(-w * 0.35f, h * 0.6f))
                vps.add(Offset(w * 1.35f, h * 0.6f))
                vps.add(Offset(w / 2f, -h * 0.9f))
            }
            4 -> vps.add(Offset(w / 2f, h / 2f))
        }
    }

    fun snapGuide(start: Offset, dir: Offset): Offset? {
        if (!perspOn || !snap) return null
        val len = dir.getDistance()
        if (len < 1f) return null
        val d = Offset(dir.x / len, dir.y / len)
        val candidates: List<Offset> = if (perspType == 3) {
            listOf(30.0, 90.0, 150.0).map { a ->
                val r = Math.toRadians(a)
                Offset(cos(r).toFloat(), -sin(r).toFloat())
            }
        } else {
            vps.mapNotNull { vp ->
                val v = start - vp
                val l = v.getDistance()
                if (l < 1f) null else Offset(v.x / l, v.y / l)
            }
        }
        var best: Offset? = null
        var bestDot = 0f
        for (c in candidates) {
            val dot = abs(c.x * d.x + c.y * d.y)
            if (dot > bestDot) {
                bestDot = dot
                best = c
            }
        }
        return if (bestDot > 0.9f) best else null
    }
}


/** 128 px tile of random alpha, used as paper tooth by textured brushes. */
private val grainTile: Bitmap by lazy {
    val n = 128
    val rnd = java.util.Random(7)
    val px = IntArray(n * n) { val a = 110 + rnd.nextInt(146); (a shl 24) or 0x00FFFFFF }
    Bitmap.createBitmap(px, n, n, Bitmap.Config.ARGB_8888)
}
