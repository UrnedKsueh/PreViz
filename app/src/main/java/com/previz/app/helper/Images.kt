package com.previz.app.helper

import com.previz.app.datamodel.clipBase
import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.Canvas
import android.graphics.ImageDecoder
import android.graphics.Paint
import android.graphics.PorterDuff
import android.graphics.PorterDuffColorFilter
import android.graphics.Rect
import android.net.Uri
import java.io.File
import com.previz.app.datamodel.Layer
import com.previz.app.datamodel.Panel
import com.previz.app.ui.theme.PaperArgb
import com.previz.app.datamodel.Project
import com.previz.app.datasource.ProjectStore

object Images {
    private fun decode(source: ImageDecoder.Source, maxDim: Int): Bitmap =
        ImageDecoder.decodeBitmap(source) { decoder, info, _ ->
            decoder.allocator = ImageDecoder.ALLOCATOR_SOFTWARE
            val w = info.size.width
            val h = info.size.height
            val longest = maxOf(w, h)
            if (longest > maxDim) {
                val f = maxDim.toFloat() / longest
                decoder.setTargetSize((w * f).toInt().coerceAtLeast(1), (h * f).toInt().coerceAtLeast(1))
            }
        }

    fun fromUri(context: Context, uri: Uri, maxDim: Int): Bitmap =
        decode(ImageDecoder.createSource(context.contentResolver, uri), maxDim)

    fun fromFile(file: File, maxDim: Int): Bitmap = decode(ImageDecoder.createSource(file), maxDim)

    fun load(file: File, targetWidth: Int): Bitmap? {
        if (!file.exists()) return null
        val bounds = BitmapFactory.Options().apply { inJustDecodeBounds = true }
        BitmapFactory.decodeFile(file.path, bounds)
        var sample = 1
        while (bounds.outWidth / (sample * 2) >= targetWidth) sample *= 2
        val options = BitmapFactory.Options().apply { inSampleSize = sample }
        return BitmapFactory.decodeFile(file.path, options)
    }

    fun toFrame(src: Bitmap, w: Int, h: Int): Bitmap {
        val out = Bitmap.createBitmap(w, h, Bitmap.Config.ARGB_8888)
        val canvas = Canvas(out)
        canvas.drawColor(PaperArgb)
        val scale = minOf(w.toFloat() / src.width, h.toFloat() / src.height)
        val dw = (src.width * scale).toInt()
        val dh = (src.height * scale).toInt()
        val left = (w - dw) / 2
        val top = (h - dh) / 2
        canvas.drawBitmap(src, null, Rect(left, top, left + dw, top + dh), Paint(Paint.FILTER_BITMAP_FLAG))
        return out
    }

    fun compositeFrom(layers: List<Layer>, bitmaps: Map<String, Bitmap>, w: Int, h: Int, includeDraft: Boolean, paper: Boolean = true): Bitmap {
        val out = Bitmap.createBitmap(w, h, Bitmap.Config.ARGB_8888)
        val canvas = Canvas(out)
        if (paper) canvas.drawColor(PaperArgb)
        val dst = Rect(0, 0, w, h)
        for (l in layers) {
            if (!l.visible || (l.draft && !includeDraft)) continue
            var bmp = bitmaps[l.id] ?: continue
            val base = clipBase(layers, l)
            if (base != null) {
                val mask = bitmaps[base.id]
                if (!base.visible || mask == null) continue
                bmp = bmp.copy(Bitmap.Config.ARGB_8888, true)
                Canvas(bmp).drawBitmap(mask, null, Rect(0, 0, bmp.width, bmp.height), Paint(Paint.FILTER_BITMAP_FLAG).apply { xfermode = android.graphics.PorterDuffXfermode(PorterDuff.Mode.DST_IN) })
            }
            val paint = Paint(Paint.FILTER_BITMAP_FLAG)
            val a = if (l.draft) minOf(l.opacity, 0.3f) else l.opacity
            paint.alpha = (255 * a).toInt()
            paint.blendMode = l.blend.android
            if (l.draft) paint.colorFilter = PorterDuffColorFilter(0xFF3F7CFF.toInt(), PorterDuff.Mode.SRC_IN)
            canvas.drawBitmap(bmp, null, dst, paint)
        }
        return out
    }

    fun layersFor(project: Project, panel: Panel): List<Layer> =
        project.globalLayers.filter { it.scene == panel.scene } + panel.layers

    fun composite(store: ProjectStore, project: Project, panel: Panel, w: Int, includeDraft: Boolean): Bitmap {
        val h = (w.toFloat() * project.frameH / project.frameW).toInt()
        val layers = layersFor(project, panel)
        val map = HashMap<String, Bitmap>()
        layers.forEach { l -> l.file?.let { f -> load(store.imageFile(f), w)?.let { map[l.id] = it } } }
        return compositeFrom(layers, map, w, h, includeDraft)
    }
}
