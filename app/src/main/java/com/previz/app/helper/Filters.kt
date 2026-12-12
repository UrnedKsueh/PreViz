package com.previz.app.helper

import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.ColorMatrix
import android.graphics.ColorMatrixColorFilter
import android.graphics.Paint
import kotlin.math.cos
import kotlin.math.max
import kotlin.math.min
import kotlin.math.sin
import kotlin.math.sqrt
import kotlin.random.Random

/** One entry of the Filters panel. [param] is the label of its main slider (null when it has none). */
data class FilterSpec(
    val id: String,
    val label: String,
    val param: String?,
    val min: Float = 0f,
    val max: Float = 1f,
    val def: Float = 0.5f,
    val param2: String? = null,
    val min2: Float = 0f,
    val max2: Float = 180f,
    val def2: Float = 0f
)

object Filters {
    val all = listOf(
        FilterSpec("gauss", "Gaussian Blur", "Radius", 1f, 40f, 8f),
        FilterSpec("motion", "Motion Blur", "Distance", 2f, 60f, 24f, "Angle", 0f, 180f, 0f),
        FilterSpec("sharpen", "Sharpen", "Amount", 0.1f, 3f, 1f),
        FilterSpec("noise", "Noise", "Amount", 0.05f, 1f, 0.3f),
        FilterSpec("bw", "Black & White", null),
        FilterSpec("sepia", "Sepia", "Amount", 0f, 1f, 1f),
        FilterSpec("coolwarm", "Cool / Warm", "Cool to warm", -1f, 1f, 0.4f),
        FilterSpec("edge", "Edge Outline", "Strength", 0.2f, 3f, 1f),
        FilterSpec("bloom", "Bloom", "Amount", 0.1f, 2f, 0.8f),
        FilterSpec("invert", "Invert", null)
    )

    /** Runs a filter over [src] and returns a new bitmap. Call from a background thread. */
    fun apply(spec: FilterSpec, src: Bitmap, a: Float, b: Float): Bitmap = when (spec.id) {
        "gauss" -> gaussian(src, a.toInt().coerceAtLeast(1))
        "motion" -> motion(src, a.toInt().coerceAtLeast(2), b)
        "sharpen" -> sharpen(src, a)
        "noise" -> noise(src, a)
        "bw" -> matrix(src, ColorMatrix().apply { setSaturation(0f) })
        "sepia" -> matrix(src, ColorMatrix(sepiaBlend(a.coerceIn(0f, 1f))))
        "coolwarm" -> matrix(src, coolWarm(a.coerceIn(-1f, 1f)))
        "edge" -> edge(src, a)
        "bloom" -> bloom(src, a)
        "invert" -> matrix(src, ColorMatrix(floatArrayOf(
            -1f, 0f, 0f, 0f, 255f,
            0f, -1f, 0f, 0f, 255f,
            0f, 0f, -1f, 0f, 255f,
            0f, 0f, 0f, 1f, 0f
        )))
        else -> src.copy(Bitmap.Config.ARGB_8888, true)
    }

    private fun matrix(src: Bitmap, m: ColorMatrix): Bitmap {
        val out = Bitmap.createBitmap(src.width, src.height, Bitmap.Config.ARGB_8888)
        val p = Paint().apply { colorFilter = ColorMatrixColorFilter(m) }
        Canvas(out).drawBitmap(src, 0f, 0f, p)
        return out
    }

    private fun sepiaBlend(t: Float): FloatArray {
        val id = floatArrayOf(1f, 0f, 0f, 0f, 0f, 0f, 1f, 0f, 0f, 0f, 0f, 0f, 1f, 0f, 0f, 0f, 0f, 0f, 1f, 0f)
        val sepia = floatArrayOf(0.393f, 0.769f, 0.189f, 0f, 0f, 0.349f, 0.686f, 0.168f, 0f, 0f, 0.272f, 0.534f, 0.131f, 0f, 0f, 0f, 0f, 0f, 1f, 0f)
        return FloatArray(20) { id[it] * (1f - t) + sepia[it] * t }
    }

    private fun coolWarm(t: Float): ColorMatrix = ColorMatrix(floatArrayOf(
        1f, 0f, 0f, 0f, 34f * t,
        0f, 1f, 0f, 0f, 6f * t,
        0f, 0f, 1f, 0f, -34f * t,
        0f, 0f, 0f, 1f, 0f
    ))

    // ---- premultiplied channel helpers -------------------------------------------------------

    private class Chans(val w: Int, val h: Int) {
        val a = IntArray(w * h)
        val r = IntArray(w * h)
        val g = IntArray(w * h)
        val b = IntArray(w * h)
    }

    private fun split(src: Bitmap): Chans {
        val w = src.width
        val h = src.height
        val px = IntArray(w * h)
        src.getPixels(px, 0, w, 0, 0, w, h)
        val c = Chans(w, h)
        for (i in px.indices) {
            val p = px[i]
            val a = p ushr 24
            c.a[i] = a
            c.r[i] = ((p shr 16) and 255) * a / 255
            c.g[i] = ((p shr 8) and 255) * a / 255
            c.b[i] = (p and 255) * a / 255
        }
        return c
    }

    private fun join(c: Chans): Bitmap {
        val px = IntArray(c.w * c.h)
        for (i in px.indices) {
            val a = c.a[i].coerceIn(0, 255)
            if (a == 0) continue
            val r = (c.r[i] * 255 / a).coerceIn(0, 255)
            val g = (c.g[i] * 255 / a).coerceIn(0, 255)
            val b = (c.b[i] * 255 / a).coerceIn(0, 255)
            px[i] = (a shl 24) or (r shl 16) or (g shl 8) or b
        }
        return Bitmap.createBitmap(px, c.w, c.h, Bitmap.Config.ARGB_8888)
    }

    private fun boxPass(src: IntArray, dst: IntArray, w: Int, h: Int, r: Int, horizontal: Boolean) {
        val d = r * 2 + 1
        val lines = if (horizontal) h else w
        val len = if (horizontal) w else h
        for (line in 0 until lines) {
            fun at(i: Int): Int {
                val k = i.coerceIn(0, len - 1)
                return if (horizontal) src[line * w + k] else src[k * w + line]
            }
            var sum = 0
            for (i in -r..r) sum += at(i)
            for (i in 0 until len) {
                val v = sum / d
                if (horizontal) dst[line * w + i] = v else dst[i * w + line] = v
                sum += at(i + r + 1) - at(i - r)
            }
        }
    }

    private fun blurChannel(ch: IntArray, w: Int, h: Int, radius: Int): IntArray {
        val r = max(1, (radius * 0.6f).toInt())
        val cur = ch.copyOf()
        val tmp = IntArray(ch.size)
        repeat(3) {
            boxPass(cur, tmp, w, h, r, true)
            boxPass(tmp, cur, w, h, r, false)
        }
        return cur
    }

    private fun gaussian(src: Bitmap, radius: Int): Bitmap {
        val c = split(src)
        val out = Chans(c.w, c.h)
        System.arraycopy(blurChannel(c.a, c.w, c.h, radius), 0, out.a, 0, out.a.size)
        System.arraycopy(blurChannel(c.r, c.w, c.h, radius), 0, out.r, 0, out.r.size)
        System.arraycopy(blurChannel(c.g, c.w, c.h, radius), 0, out.g, 0, out.g.size)
        System.arraycopy(blurChannel(c.b, c.w, c.h, radius), 0, out.b, 0, out.b.size)
        return join(out)
    }

    private fun motion(src: Bitmap, distance: Int, angleDeg: Float): Bitmap {
        val c = split(src)
        val w = c.w
        val h = c.h
        val out = Chans(w, h)
        val rad = Math.toRadians(angleDeg.toDouble())
        val dx = cos(rad)
        val dy = -sin(rad)
        val n = distance
        val ox = IntArray(n) { ((it - n / 2) * dx).toInt() }
        val oy = IntArray(n) { ((it - n / 2) * dy).toInt() }
        for (y in 0 until h) {
            for (x in 0 until w) {
                var sa = 0; var sr = 0; var sg = 0; var sb = 0
                for (k in 0 until n) {
                    val xx = (x + ox[k]).coerceIn(0, w - 1)
                    val yy = (y + oy[k]).coerceIn(0, h - 1)
                    val i = yy * w + xx
                    sa += c.a[i]; sr += c.r[i]; sg += c.g[i]; sb += c.b[i]
                }
                val o = y * w + x
                out.a[o] = sa / n; out.r[o] = sr / n; out.g[o] = sg / n; out.b[o] = sb / n
            }
        }
        return join(out)
    }

    private fun sharpen(src: Bitmap, amount: Float): Bitmap {
        val c = split(src)
        val br = blurChannel(c.r, c.w, c.h, 3)
        val bg = blurChannel(c.g, c.w, c.h, 3)
        val bb = blurChannel(c.b, c.w, c.h, 3)
        for (i in c.a.indices) {
            if (c.a[i] == 0) continue
            c.r[i] = (c.r[i] + amount * (c.r[i] - br[i])).toInt().coerceIn(0, c.a[i])
            c.g[i] = (c.g[i] + amount * (c.g[i] - bg[i])).toInt().coerceIn(0, c.a[i])
            c.b[i] = (c.b[i] + amount * (c.b[i] - bb[i])).toInt().coerceIn(0, c.a[i])
        }
        return join(c)
    }

    private fun noise(src: Bitmap, amount: Float): Bitmap {
        val w = src.width
        val h = src.height
        val px = IntArray(w * h)
        src.getPixels(px, 0, w, 0, 0, w, h)
        val rnd = Random(System.nanoTime())
        val range = amount * 120f
        for (i in px.indices) {
            val p = px[i]
            val a = p ushr 24
            if (a == 0) continue
            val n = ((rnd.nextFloat() - 0.5f) * range).toInt()
            val r = (((p shr 16) and 255) + n).coerceIn(0, 255)
            val g = (((p shr 8) and 255) + n).coerceIn(0, 255)
            val b = ((p and 255) + n).coerceIn(0, 255)
            px[i] = (a shl 24) or (r shl 16) or (g shl 8) or b
        }
        return Bitmap.createBitmap(px, w, h, Bitmap.Config.ARGB_8888)
    }

    private fun edge(src: Bitmap, strength: Float): Bitmap {
        val w = src.width
        val h = src.height
        val px = IntArray(w * h)
        src.getPixels(px, 0, w, 0, 0, w, h)
        // luminance of the layer laid over white, so the outline follows what you can see
        val lum = IntArray(w * h)
        for (i in px.indices) {
            val p = px[i]
            val a = p ushr 24
            val l = (0.299f * ((p shr 16) and 255) + 0.587f * ((p shr 8) and 255) + 0.114f * (p and 255)).toInt()
            lum[i] = (l * a + 255 * (255 - a)) / 255
        }
        val out = IntArray(w * h)
        for (y in 1 until h - 1) {
            for (x in 1 until w - 1) {
                val i = y * w + x
                val gx = -lum[i - w - 1] - 2 * lum[i - 1] - lum[i + w - 1] + lum[i - w + 1] + 2 * lum[i + 1] + lum[i + w + 1]
                val gy = -lum[i - w - 1] - 2 * lum[i - w] - lum[i - w + 1] + lum[i + w - 1] + 2 * lum[i + w] + lum[i + w + 1]
                val mag = sqrt((gx * gx + gy * gy).toFloat()) / 3f * strength
                val a = min(255f, mag).toInt()
                if (a > 6) out[i] = a shl 24
            }
        }
        return Bitmap.createBitmap(out, w, h, Bitmap.Config.ARGB_8888)
    }

    private fun bloom(src: Bitmap, amount: Float): Bitmap {
        val c = split(src)
        val bright = Chans(c.w, c.h)
        for (i in c.a.indices) {
            val a = c.a[i]
            if (a == 0) continue
            val lum = (0.299f * c.r[i] + 0.587f * c.g[i] + 0.114f * c.b[i]) * 255f / a
            val wgt = ((lum - 120f) / 135f).coerceIn(0f, 1f)
            bright.a[i] = (a * wgt).toInt()
            bright.r[i] = (c.r[i] * wgt).toInt()
            bright.g[i] = (c.g[i] * wgt).toInt()
            bright.b[i] = (c.b[i] * wgt).toInt()
        }
        val ba = blurChannel(bright.a, c.w, c.h, 22)
        val br = blurChannel(bright.r, c.w, c.h, 22)
        val bg = blurChannel(bright.g, c.w, c.h, 22)
        val bb = blurChannel(bright.b, c.w, c.h, 22)
        for (i in c.a.indices) {
            val na = min(255, c.a[i] + (ba[i] * amount).toInt())
            c.a[i] = na
            c.r[i] = min(na, c.r[i] + (br[i] * amount).toInt())
            c.g[i] = min(na, c.g[i] + (bg[i] * amount).toInt())
            c.b[i] = min(na, c.b[i] + (bb[i] * amount).toInt())
        }
        return join(c)
    }
}
