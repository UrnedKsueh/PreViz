package com.previz.app.helper

import android.content.Context
import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import android.graphics.RectF
import java.io.File
import com.previz.app.datamodel.CamBox
import com.previz.app.datasource.PackageIO
import com.previz.app.datamodel.Panel
import com.previz.app.ui.theme.PaperArgb
import com.previz.app.datamodel.Project
import com.previz.app.datasource.ProjectStore
import com.previz.app.datamodel.camBoxAt

object Mp4Exporter {
    fun encode(
        context: Context,
        store: ProjectStore,
        project: Project,
        panels: List<Panel>,
        width: Int,
        includeAudio: Boolean,
        onProgress: (Float) -> Unit
    ): File {
        val w = (width / 2) * 2
        val h = (((w / project.aspect).toInt()) / 2 * 2).coerceAtLeast(2)
        val fps = project.fps.coerceAtLeast(1)
        val total = panels.sumOf { it.frames }
        val starts = panels.runningFold(0) { acc, p -> acc + p.frames }
        val out = File(PackageIO.exportDir(context), PackageIO.safeName(project.name) + ".mp4")
        if (out.exists()) out.delete()

        val audio = if (includeAudio && project.audio.isNotEmpty()) {
            val firstIndex = project.panels.indexOfFirst { it.id == panels.firstOrNull()?.id }.coerceAtLeast(0)
            val clips = AudioMixer.clipsFor(store, project, project.starts[firstIndex])
            AudioMixer.mixAndEncode(clips, total.toLong() * 1_000_000L / fps)
        } else null

        val frame = Bitmap.createBitmap(w, h, Bitmap.Config.ARGB_8888)
        val canvas = Canvas(frame)
        val paint = Paint(Paint.FILTER_BITMAP_FLAG)
        val captionBack = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = 0xB8000000.toInt() }
        val captionText = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.WHITE
            textSize = h * 0.05f
            textAlign = Paint.Align.CENTER
        }
        val dst = RectF(0f, 0f, w.toFloat(), h.toFloat())
        val cache = HashMap<Int, Bitmap>()

        fun baseOf(i: Int): Bitmap = cache.getOrPut(i) { Images.composite(store, project, panels[i], w, false) }

        fun draw(base: Bitmap, box: CamBox, alpha: Int) {
            canvas.save()
            val z = 1f / box.scale.coerceAtLeast(0.1f)
            canvas.translate(w / 2f, h / 2f)
            canvas.scale(z, z)
            canvas.translate(-box.cx * w, -box.cy * h)
            paint.alpha = alpha
            canvas.drawBitmap(base, null, dst, paint)
            canvas.restore()
        }

        val ok = try {
            Mp4Encoder.encodeStreaming(out, w, h, fps, total, frameAt = { n ->
                val idx = starts.indexOfLast { it <= n }.coerceIn(0, panels.lastIndex)
                val panel = panels[idx]
                val local = n - starts[idx]
                cache.keys.filter { it < idx - 1 }.forEach { cache.remove(it)?.recycle() }
                canvas.drawColor(PaperArgb)
                val dissolve = idx > 0 && panel.transition == "Dissolve" && local < 12
                if (dissolve) {
                    val prev = panels[idx - 1]
                    draw(baseOf(idx - 1), camBoxAt(prev, fps, prev.frames.toFloat()), 255)
                }
                val alpha = if (dissolve) (local / 12f * 255f).toInt().coerceIn(0, 255) else 255
                draw(baseOf(idx), camBoxAt(panel, fps, local.toFloat()), alpha)
                if (panel.showCaption && panel.dialogue.isNotBlank()) {
                    val line = (if (panel.character.isBlank()) "" else panel.character.uppercase() + "  ") + panel.dialogue
                    val tw = captionText.measureText(line).coerceAtMost(w * 0.9f)
                    val pad = h * 0.02f
                    val bottom = h - h * 0.06f
                    canvas.drawRoundRect(
                        RectF(w / 2f - tw / 2f - pad, bottom - captionText.textSize - pad / 2f, w / 2f + tw / 2f + pad, bottom + pad),
                        pad, pad, captionBack
                    )
                    canvas.drawText(line, w / 2f, bottom - captionText.descent() / 2f, captionText)
                }
                frame
            }, audio = audio, onProgress = onProgress)
        } finally {
            cache.values.forEach { it.recycle() }
            cache.clear()
            frame.recycle()
        }
        if (!ok) throw IllegalStateException("MP4 encoding failed")
        return out
    }
}
