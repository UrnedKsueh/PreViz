package com.previz.app.helper

import com.previz.app.datamodel.seconds
import android.content.ContentValues
import android.content.Context
import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import android.graphics.RectF
import android.graphics.pdf.PdfDocument
import android.net.Uri
import android.os.Environment
import android.provider.MediaStore
import android.text.StaticLayout
import android.text.TextPaint
import android.text.TextUtils
import java.io.ByteArrayOutputStream
import java.io.File
import java.io.FileOutputStream
import java.io.OutputStream
import java.util.zip.ZipEntry
import java.util.zip.ZipOutputStream
import kotlin.math.ceil
import kotlin.math.max
import com.previz.app.datasource.PackageIO
import com.previz.app.datamodel.Panel
import com.previz.app.datamodel.Project
import com.previz.app.datasource.ProjectStore
import com.previz.app.ui.theme.Style
import com.previz.app.datamodel.camBoxAt
import com.previz.app.screens.components.write

object Saver {
    fun toDownloads(context: Context, file: File, mime: String): Uri? {
        val values = ContentValues().apply {
            put(MediaStore.Downloads.DISPLAY_NAME, file.name)
            put(MediaStore.Downloads.MIME_TYPE, mime)
            put(MediaStore.Downloads.RELATIVE_PATH, Environment.DIRECTORY_DOWNLOADS + "/PreViz")
        }
        val uri = context.contentResolver.insert(MediaStore.Downloads.EXTERNAL_CONTENT_URI, values) ?: return null
        context.contentResolver.openOutputStream(uri)?.use { out -> file.inputStream().use { it.copyTo(out) } }
        return uri
    }

    fun toMovies(context: Context, file: File): Uri? {
        val values = ContentValues().apply {
            put(MediaStore.Video.Media.DISPLAY_NAME, file.name)
            put(MediaStore.Video.Media.MIME_TYPE, "video/mp4")
            put(MediaStore.Video.Media.RELATIVE_PATH, Environment.DIRECTORY_MOVIES + "/PreViz")
        }
        val uri = context.contentResolver.insert(MediaStore.Video.Media.EXTERNAL_CONTENT_URI, values) ?: return null
        context.contentResolver.openOutputStream(uri)?.use { out -> file.inputStream().use { it.copyTo(out) } }
        return uri
    }

    fun toGallery(context: Context, file: File): Uri? {
        val values = ContentValues().apply {
            put(MediaStore.Images.Media.DISPLAY_NAME, file.name)
            put(MediaStore.Images.Media.MIME_TYPE, "image/gif")
            put(MediaStore.Images.Media.RELATIVE_PATH, Environment.DIRECTORY_PICTURES + "/PreViz")
        }
        val uri = context.contentResolver.insert(MediaStore.Images.Media.EXTERNAL_CONTENT_URI, values) ?: return null
        context.contentResolver.openOutputStream(uri)?.use { out -> file.inputStream().use { it.copyTo(out) } }
        return uri
    }
}

object PdfExporter {
    private fun drawFrame(canvas: Canvas, store: ProjectStore, project: Project, panel: Panel, x: Float, y: Float, w: Float, h: Float) {
        val rect = RectF(x, y, x + w, y + h)
        val bmp = Images.composite(store, project, panel, 1000, false)
        canvas.drawBitmap(bmp, null, rect, Paint(Paint.FILTER_BITMAP_FLAG))
        val border = Paint().apply {
            color = 0xFF2B2A28.toInt()
            style = Paint.Style.STROKE
            strokeWidth = 1f
        }
        canvas.drawRect(rect, border)
        bmp.recycle()
    }

    private fun drawNotes(canvas: Canvas, text: String, x: Float, y: Float, width: Int, paint: TextPaint, maxLines: Int) {
        if (text.isBlank()) return
        val layout = StaticLayout.Builder.obtain(text, 0, text.length, paint, width)
            .setMaxLines(maxLines).setEllipsize(TextUtils.TruncateAt.END).build()
        canvas.save()
        canvas.translate(x, y)
        layout.draw(canvas)
        canvas.restore()
    }

    fun grid(context: Context, store: ProjectStore, project: Project, panels: List<Panel>): File {
        val pageW = 595
        val pageH = 842
        val margin = 40
        val gap = 20
        val cellW = (pageW - 2 * margin - gap) / 2f
        val imgH = (cellW / project.aspect).coerceAtMost(200f)
        val imgW = imgH * project.aspect
        val rowStep = imgH + 84f
        val perPage = max(2, ((pageH - 140f) / rowStep).toInt() * 2)
        val pages = max(1, ceil(panels.size / perPage.toDouble()).toInt())
        val title = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = Color.BLACK; textSize = 20f; isFakeBoldText = true }
        val small = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = 0xFF666666.toInt(); textSize = 9f }
        val label = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = Color.BLACK; textSize = 9.5f; isFakeBoldText = true }
        val body = TextPaint(Paint.ANTI_ALIAS_FLAG).apply { color = 0xFF333333.toInt(); textSize = 9f }
        val doc = PdfDocument()
        for (pi in 0 until pages) {
            val page = doc.startPage(PdfDocument.PageInfo.Builder(pageW, pageH, pi + 1).create())
            val canvas = page.canvas
            canvas.drawText(project.name, margin.toFloat(), 56f, title)
            canvas.drawText("Page ${pi + 1} of $pages", margin.toFloat(), 70f, small)
            for (k in 0 until perPage) {
                val idx = pi * perPage + k
                if (idx >= panels.size) break
                val panel = panels[idx]
                val x = margin + (k % 2) * (cellW + gap)
                val y = 92f + (k / 2) * rowStep
                drawFrame(canvas, store, project, panel, x, y, imgW, imgH)
                val number = project.panels.indexOfFirst { it.id == panel.id } + 1
                canvas.drawText("$number   ${panel.shotType}, ${panel.angle}, ${seconds(panel.frames, project.fps)} s", x, y + imgH + 13f, label)
                val text = (if (panel.dialogue.isBlank()) "" else (panel.character + " ").trim() + ": " + panel.dialogue + "\n") + panel.notes
                drawNotes(canvas, text, x, y + imgH + 18f, cellW.toInt(), body, 4)
            }
            doc.finishPage(page)
        }
        val out = File(PackageIO.exportDir(context), PackageIO.safeName(project.name) + "_storyboard.pdf")
        FileOutputStream(out).use { doc.writeTo(it) }
        doc.close()
        return out
    }

    fun slides(context: Context, store: ProjectStore, project: Project, panels: List<Panel>): File {
        val pageW = 842
        val pageH = 595
        val frameH = 360f
        val frameW = (frameH * project.aspect).coerceAtMost(760f)
        val head = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = Color.BLACK; textSize = 16f; isFakeBoldText = true }
        val detail = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = 0xFF555555.toInt(); textSize = 12f }
        val body = TextPaint(Paint.ANTI_ALIAS_FLAG).apply { color = 0xFF222222.toInt(); textSize = 14f }
        val footer = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = 0xFF888888.toInt(); textSize = 9f }
        val doc = PdfDocument()
        val list = if (panels.isEmpty()) listOf<Panel?>(null) else panels
        list.forEachIndexed { i, panel ->
            val page = doc.startPage(PdfDocument.PageInfo.Builder(pageW, pageH, i + 1).create())
            val canvas = page.canvas
            val x = (pageW - frameW) / 2f
            if (panel != null) {
                drawFrame(canvas, store, project, panel, x, 30f, frameW, frameH)
                val ty = 30f + frameH + 26f
                canvas.drawText("Panel ${i + 1} of ${panels.size}", x, ty, head)
                canvas.drawText("${panel.shotType}, ${panel.angle}, ${seconds(panel.frames, project.fps)} s", x, ty + 17f, detail)
                val text = (if (panel.dialogue.isBlank()) "" else (panel.character + " ").trim() + ": " + panel.dialogue + "\n") + panel.notes
                drawNotes(canvas, text, x, ty + 26f, frameW.toInt(), body, 4)
            }
            canvas.drawText(project.name, x, pageH - 18f, footer)
            doc.finishPage(page)
        }
        val out = File(PackageIO.exportDir(context), PackageIO.safeName(project.name) + "_slides.pdf")
        FileOutputStream(out).use { doc.writeTo(it) }
        doc.close()
        return out
    }
}

object GifEncoder {
    private val palette: ByteArray = ByteArray(768).also {
        for (i in 0 until 216) {
            it[i * 3] = ((i / 36) * 51).toByte()
            it[i * 3 + 1] = (((i / 6) % 6) * 51).toByte()
            it[i * 3 + 2] = ((i % 6) * 51).toByte()
        }
    }

    private fun lzw(indices: ByteArray, out: OutputStream) {
        out.write(8)
        val raw = ByteArrayOutputStream()
        var cur = 0
        var curBits = 0
        fun emit(code: Int, size: Int) {
            cur = cur or (code shl curBits)
            curBits += size
            while (curBits >= 8) {
                raw.write(cur and 0xFF)
                cur = cur ushr 8
                curBits -= 8
            }
        }
        val clear = 256
        val eoi = 257
        var codeSize = 9
        var next = 258
        val dict = HashMap<Int, Int>()
        emit(clear, codeSize)
        var prefix = indices[0].toInt() and 0xFF
        for (i in 1 until indices.size) {
            val k = indices[i].toInt() and 0xFF
            val key = (prefix shl 8) or k
            val found = dict[key]
            if (found != null) {
                prefix = found
            } else {
                emit(prefix, codeSize)
                if (next > (1 shl codeSize) - 1 && codeSize < 12) codeSize++
                if (next < 4096) {
                    dict[key] = next
                    next++
                } else {
                    emit(clear, codeSize)
                    dict.clear()
                    codeSize = 9
                    next = 258
                }
                prefix = k
            }
        }
        emit(prefix, codeSize)
        if (next > (1 shl codeSize) - 1 && codeSize < 12) codeSize++
        emit(eoi, codeSize)
        if (curBits > 0) raw.write(cur and 0xFF)
        val data = raw.toByteArray()
        var p = 0
        while (p < data.size) {
            val n = minOf(255, data.size - p)
            out.write(n)
            out.write(data, p, n)
            p += n
        }
        out.write(0)
    }

    class Writer(private val out: OutputStream, private val w: Int, private val h: Int) {
        init {
            out.write("GIF89a".toByteArray())
            out.write(byteArrayOf((w and 0xFF).toByte(), (w shr 8).toByte(), (h and 0xFF).toByte(), (h shr 8).toByte(), 0xF7.toByte(), 0, 0))
            out.write(palette)
            out.write(byteArrayOf(0x21, 0xFF.toByte(), 0x0B))
            out.write("NETSCAPE2.0".toByteArray())
            out.write(byteArrayOf(3, 1, 0, 0, 0))
        }

        fun add(bitmap: Bitmap, delayCs: Int) {
            val px = IntArray(w * h)
            bitmap.getPixels(px, 0, w, 0, 0, w, h)
            val idx = ByteArray(px.size)
            for (i in px.indices) {
                val c = px[i]
                val r = (((c shr 16) and 0xFF) * 5 + 127) / 255
                val g = (((c shr 8) and 0xFF) * 5 + 127) / 255
                val b = ((c and 0xFF) * 5 + 127) / 255
                idx[i] = (r * 36 + g * 6 + b).toByte()
            }
            out.write(byteArrayOf(0x21, 0xF9.toByte(), 4, 0, (delayCs and 0xFF).toByte(), (delayCs shr 8).toByte(), 0, 0))
            out.write(byteArrayOf(0x2C, 0, 0, 0, 0, (w and 0xFF).toByte(), (w shr 8).toByte(), (h and 0xFF).toByte(), (h shr 8).toByte(), 0))
            lzw(idx, out)
        }

        fun finish() {
            out.write(0x3B)
            out.flush()
        }
    }

    fun encode(context: Context, store: ProjectStore, project: Project, panels: List<Panel>, width: Int, onProgress: (Float) -> Unit): File {
        val w = width
        val h = (width / project.aspect).toInt().coerceAtLeast(2)
        val file = File(PackageIO.exportDir(context), PackageIO.safeName(project.name) + ".gif")
        FileOutputStream(file).use { stream ->
            val writer = Writer(stream.buffered(), w, h)
            panels.forEachIndexed { pi, panel ->
                val base = Images.composite(store, project, panel, w, false)
                val moving = panel.camMove != "None" || panel.camKeys.size > 1
                val step = max(1, project.fps / 12)
                if (!moving) {
                    writer.add(base, max(2, panel.frames * 100 / project.fps))
                } else {
                    var f = 0
                    while (f < panel.frames) {
                        val box = camBoxAt(panel, project.fps, f.toFloat())
                        val frame = Bitmap.createBitmap(w, h, Bitmap.Config.ARGB_8888)
                        val c = Canvas(frame)
                        val z = 1f / box.scale.coerceAtLeast(0.1f)
                        c.translate(w / 2f, h / 2f)
                        c.scale(z, z)
                        c.translate(-box.cx * w, -box.cy * h)
                        c.drawBitmap(base, 0f, 0f, null)
                        writer.add(frame, max(2, step * 100 / project.fps))
                        frame.recycle()
                        f += step
                    }
                }
                base.recycle()
                onProgress((pi + 1f) / panels.size)
            }
            writer.finish()
        }
        return file
    }
}

object EditExport {
    private fun tc(frame: Int, fps: Int): String {
        val f = frame.coerceAtLeast(0)
        val s = f / fps
        return "%02d:%02d:%02d:%02d".format(s / 3600, (s / 60) % 60, s % 60, f % fps)
    }

    fun bundle(context: Context, store: ProjectStore, project: Project, panels: List<Panel>, onProgress: (Float) -> Unit): File {
        val name = PackageIO.safeName(project.name)
        val fps = project.fps
        val out = File(PackageIO.exportDir(context), name + "_edit.zip")
        val sb = StringBuilder()
        sb.append("TITLE: ${project.name}\nFCM: NON-DROP FRAME\n\n")
        var t = 0
        panels.forEachIndexed { i, p ->
            val n = "%03d".format(i + 1)
            sb.append("$n  AX       V     C        ${tc(0, fps)} ${tc(p.frames, fps)} ${tc(t, fps)} ${tc(t + p.frames, fps)}\n")
            sb.append("* FROM CLIP NAME: panel_$n.png\n")
            if (p.dialogue.isNotBlank()) sb.append("* COMMENT: ${p.character} ${p.dialogue}\n")
            sb.append("\n")
            t += p.frames
        }
        var ev = panels.size
        project.audio.forEach { c ->
            ev++
            sb.append("%03d  AX       A     C        ${tc(0, fps)} ${tc(c.frames, fps)} ${tc(c.startFrame, fps)} ${tc(c.startFrame + c.frames, fps)}\n".format(ev))
            sb.append("* FROM CLIP NAME: ${c.file}\n\n")
        }
        val xml = StringBuilder()
        val total = panels.sumOf { it.frames }
        xml.append("<?xml version=\"1.0\" encoding=\"UTF-8\"?>\n<fcpxml version=\"1.9\">\n<resources>\n")
        xml.append("<format id=\"r1\" name=\"PreViz\" frameDuration=\"1/${fps}s\" width=\"${project.frameW}\" height=\"${project.frameH}\"/>\n")
        panels.forEachIndexed { i, p ->
            xml.append("<asset id=\"a${i + 1}\" name=\"panel_%03d\" start=\"0s\" duration=\"${p.frames}/${fps}s\" hasVideo=\"1\" format=\"r1\"><media-rep kind=\"original-media\" src=\"media/panel_%03d.png\"/></asset>\n".format(i + 1, i + 1))
        }
        project.audio.forEachIndexed { i, c ->
            xml.append("<asset id=\"s${i + 1}\" name=\"${c.label}\" start=\"0s\" duration=\"${c.frames}/${fps}s\" hasAudio=\"1\"><media-rep kind=\"original-media\" src=\"audio/${c.file}\"/></asset>\n")
        }
        xml.append("</resources>\n<library><event name=\"PreViz\"><project name=\"${project.name}\"><sequence format=\"r1\" duration=\"${total}/${fps}s\"><spine>\n")
        var offset = 0
        panels.forEachIndexed { i, p ->
            xml.append("<asset-clip ref=\"a${i + 1}\" name=\"Panel ${i + 1}\" offset=\"${offset}/${fps}s\" duration=\"${p.frames}/${fps}s\" start=\"0s\"")
            if (i == 0 && project.audio.isNotEmpty()) {
                xml.append(">\n")
                project.audio.forEachIndexed { k, c ->
                    xml.append("<asset-clip ref=\"s${k + 1}\" lane=\"-${c.track + 1}\" name=\"${c.label}\" offset=\"${c.startFrame}/${fps}s\" duration=\"${c.frames}/${fps}s\" start=\"0s\"/>\n")
                }
                xml.append("</asset-clip>\n")
            } else {
                xml.append("/>\n")
            }
            offset += p.frames
        }
        xml.append("</spine></sequence></project></event></library>\n</fcpxml>\n")
        ZipOutputStream(FileOutputStream(out)).use { zip ->
            zip.putNextEntry(ZipEntry("$name.edl")); zip.write(sb.toString().toByteArray()); zip.closeEntry()
            zip.putNextEntry(ZipEntry("$name.fcpxml")); zip.write(xml.toString().toByteArray()); zip.closeEntry()
            panels.forEachIndexed { i, p ->
                val bmp = Images.composite(store, project, p, project.frameW, false)
                zip.putNextEntry(ZipEntry("media/panel_%03d.png".format(i + 1)))
                bmp.compress(Bitmap.CompressFormat.PNG, 100, zip)
                zip.closeEntry()
                bmp.recycle()
                onProgress((i + 1f) / panels.size)
            }
            project.audio.forEach { c ->
                val f = store.audioFile(c.file)
                if (f.exists()) {
                    zip.putNextEntry(ZipEntry("audio/${c.file}"))
                    f.inputStream().use { it.copyTo(zip) }
                    zip.closeEntry()
                }
            }
        }
        return out
    }
}
