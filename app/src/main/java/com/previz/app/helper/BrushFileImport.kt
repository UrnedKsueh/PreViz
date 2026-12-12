package com.previz.app.helper

import android.content.Context
import android.graphics.BitmapFactory
import android.net.Uri
import android.provider.OpenableColumns
import com.previz.app.datasource.BrushPreset
import com.previz.app.screens.components.read

object BrushFileImport {
    class Outcome(val brushes: List<BrushPreset>, val error: String?)

    val decoder: PngDecoder = { bytes ->
        val bmp = BitmapFactory.decodeByteArray(bytes, 0, bytes.size)
        if (bmp == null) {
            null
        } else {
            val px = IntArray(bmp.width * bmp.height)
            bmp.getPixels(px, 0, bmp.width, 0, 0, bmp.width, bmp.height)
            val raw = RawImage(bmp.width, bmp.height, px)
            bmp.recycle()
            raw
        }
    }

    fun toPreset(p: ParsedBrush): BrushPreset = BrushPreset(
        id = "",
        name = p.name.take(40),
        source = "tip",
        tipMask = p.tip,
        spacing = TipMasks.clampSpacing(p.spacing),
        angle = p.angle,
        rotateWithStroke = p.rotateWithStroke,
        scatter = p.scatter.coerceIn(0f, 2f),
        sizeJitter = p.sizeJitter.coerceIn(0f, 1f),
        flow = p.flow.coerceIn(0.05f, 1f)
    )

    private fun nameOf(context: Context, uri: Uri): String {
        val fromProvider = try {
            context.contentResolver.query(uri, arrayOf(OpenableColumns.DISPLAY_NAME), null, null, null)?.use { c ->
                if (c.moveToFirst()) c.getString(0) else null
            }
        } catch (e: Exception) {
            null
        }
        return fromProvider ?: (uri.lastPathSegment ?: "brush")
    }

    fun read(context: Context, uri: Uri): Outcome {
        val name = nameOf(context, uri)
        val data = try {
            context.contentResolver.openInputStream(uri)?.use { it.readBytes() }
        } catch (e: Exception) {
            null
        } ?: return Outcome(emptyList(), "Could not open that file")
        val result = BrushImporter.parse(name, data, decoder)
        if (result.brushes.isEmpty()) return Outcome(emptyList(), result.error ?: "No usable brush tips were found in this file.")
        return Outcome(result.brushes.map { toPreset(it) }, null)
    }
}
