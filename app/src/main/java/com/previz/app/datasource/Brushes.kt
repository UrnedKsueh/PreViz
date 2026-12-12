package com.previz.app.datasource

import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.Color as AColor
import android.net.Uri
import com.google.zxing.BarcodeFormat
import com.google.zxing.EncodeHintType
import com.google.zxing.qrcode.QRCodeWriter
import org.json.JSONArray
import org.json.JSONObject
import java.io.File
import com.previz.app.screens.components.StudioKeys
import com.previz.app.helper.TipMask
import com.previz.app.helper.TipMasks
import com.previz.app.datamodel.newId
import com.previz.app.screens.components.write

/**
 * A brush is a small recipe the draw engine applies on top of the colour, size and opacity sliders.
 * [source] is "builtin", "qr" or "file". [texture] is "none" or "grain".
 */
data class BrushPreset(
    val id: String,
    val name: String,
    val source: String,
    val sizeMul: Float = 1f,
    val opacity: Float = 1f,
    val hardness: Float = 1f,
    val texture: String = "none",
    val tipMask: TipMask? = null,
    val spacing: Float = 0.12f,
    val angle: Float = 0f,
    val rotateWithStroke: Boolean = false,
    val scatter: Float = 0f,
    val sizeJitter: Float = 0f,
    val flow: Float = 1f,
    /** "brush", "erase" or "smudge": which tool's library the preset belongs to. */
    val kind: String = "brush",
    /** Smudge only: how much of the carried colour is laid down at each step (0.05 to 1). */
    val strength: Float = 0.5f,
    /** Brush Studio settings that have no field of their own, by key (see [StudioKeys]). Missing keys mean the default. */
    val studio: Map<String, Float> = emptyMap()
) {
    /** A Brush Studio setting, or [def] when this brush has not set it. */
    fun sv(key: String, def: Float): Float = studio[key] ?: def
}

object BrushLibrary {
    val builtIn = listOf(
        BrushPreset("builtin-pencil", "Pencil HB", "builtin", sizeMul = 0.6f, opacity = 0.85f, hardness = 0.9f, texture = "grain"),
        BrushPreset("builtin-ink", "Ink pen", "builtin", sizeMul = 1f, opacity = 1f, hardness = 1f),
        BrushPreset("builtin-marker", "Soft marker", "builtin", sizeMul = 1.7f, opacity = 0.8f, hardness = 0.45f),
        BrushPreset("builtin-2b", "Pencil 2B", "builtin", sizeMul = 0.9f, opacity = 0.9f, hardness = 0.8f, texture = "grain"),
        BrushPreset("builtin-charcoal", "Charcoal", "builtin", sizeMul = 2.2f, opacity = 0.75f, hardness = 0.55f, texture = "grain"),
        BrushPreset("builtin-brushpen", "Brush pen", "builtin", sizeMul = 1.5f, opacity = 1f, hardness = 0.85f),
        BrushPreset("builtin-felt", "Felt tip", "builtin", sizeMul = 1.2f, opacity = 0.9f, hardness = 0.7f)
    )

    /** Extra brushes on the Library tab. Adding one copies it into My brushes. */
    val library = listOf(
        BrushPreset("lib-fineliner", "Fineliner", "library", sizeMul = 0.35f, opacity = 1f, hardness = 1f),
        BrushPreset("lib-chalk", "Chalk", "library", sizeMul = 1.3f, opacity = 0.9f, hardness = 0.8f, texture = "grain"),
        BrushPreset("lib-highlighter", "Highlighter", "library", sizeMul = 2.4f, opacity = 0.45f, hardness = 0.9f),
        BrushPreset("lib-airbrush", "Airbrush", "library", sizeMul = 2.0f, opacity = 0.6f, hardness = 0.1f),
        BrushPreset("lib-technical", "Technical pen", "library", sizeMul = 0.25f, opacity = 1f, hardness = 1f),
        BrushPreset("lib-sketch", "Sketch pencil", "library", sizeMul = 0.5f, opacity = 0.6f, hardness = 0.85f, texture = "grain"),
        BrushPreset("lib-hardpencil", "Hard pencil 4H", "library", sizeMul = 0.4f, opacity = 0.5f, hardness = 0.95f, texture = "grain"),
        BrushPreset("lib-conte", "Conte crayon", "library", sizeMul = 1.6f, opacity = 0.85f, hardness = 0.7f, texture = "grain"),
        BrushPreset("lib-pastel", "Soft pastel", "library", sizeMul = 2.6f, opacity = 0.6f, hardness = 0.35f, texture = "grain"),
        BrushPreset("lib-crayon", "Wax crayon", "library", sizeMul = 1.4f, opacity = 0.95f, hardness = 0.75f, texture = "grain"),
        BrushPreset("lib-drybrush", "Dry brush", "library", sizeMul = 2.0f, opacity = 0.7f, hardness = 0.6f, texture = "grain"),
        BrushPreset("lib-wash", "Watercolor wash", "library", sizeMul = 3.2f, opacity = 0.3f, hardness = 0.15f),
        BrushPreset("lib-inkwash", "Ink wash", "library", sizeMul = 2.8f, opacity = 0.4f, hardness = 0.3f, texture = "grain"),
        BrushPreset("lib-spray", "Spray paint", "library", sizeMul = 3.0f, opacity = 0.5f, hardness = 0.05f, texture = "grain"),
        BrushPreset("lib-calligraphy", "Calligraphy", "library", sizeMul = 1.1f, opacity = 1f, hardness = 0.95f),
        BrushPreset("lib-gel", "Gel pen", "library", sizeMul = 0.5f, opacity = 1f, hardness = 0.9f),
        BrushPreset("lib-roller", "Rollerball", "library", sizeMul = 0.7f, opacity = 0.95f, hardness = 1f),
        BrushPreset("lib-bigmarker", "Chisel marker", "library", sizeMul = 3.4f, opacity = 0.7f, hardness = 0.6f),
        BrushPreset("lib-glow", "Soft glow", "library", sizeMul = 3.6f, opacity = 0.25f, hardness = 0.0f),
        BrushPreset("lib-shader", "Shading", "library", sizeMul = 2.4f, opacity = 0.35f, hardness = 0.4f, texture = "grain"),
        BrushPreset("lib-blocking", "Block-in", "library", sizeMul = 4.0f, opacity = 1f, hardness = 0.8f)
    )

    private fun er(id: String, name: String, size: Float, hardness: Float, flow: Float = 1f, grain: Boolean = false) =
        BrushPreset("er-$id", name, "library", sizeMul = size, hardness = hardness, flow = flow, texture = if (grain) "grain" else "none", kind = "erase")

    private fun sm(id: String, name: String, size: Float, hardness: Float, strength: Float, spacing: Float = 0.175f) =
        BrushPreset("sm-$id", name, "library", sizeMul = size, hardness = hardness, strength = strength, spacing = spacing, kind = "smudge")

    /** Erase library, in families like the brush library. The first one is the plain round eraser the app always had. */
    val eraseFamilies: List<Pair<String, List<BrushPreset>>> = listOf(
        "Sketching" to listOf(
            er("hard", "Hard Eraser", 1f, 1f),
            er("pencil", "Pencil Eraser", 0.6f, 0.9f, 0.9f, true),
            er("fine", "Fine Eraser", 0.35f, 1f)
        ),
        "Inking" to listOf(
            er("ink", "Ink Eraser", 0.8f, 1f),
            er("technical", "Technical Eraser", 0.3f, 1f)
        ),
        "Markers" to listOf(
            er("marker", "Marker Eraser", 1.6f, 0.7f, 0.9f),
            er("chisel", "Chisel Eraser", 3f, 0.6f, 0.9f)
        ),
        "Painting" to listOf(
            er("drybrush", "Dry Brush Eraser", 2f, 0.6f, 0.8f, true),
            er("wash", "Wash Eraser", 3f, 0.15f, 0.4f)
        ),
        "Airbrushing" to listOf(
            er("soft", "Soft Airbrush", 2f, 0f),
            er("hardair", "Hard Airbrush", 2f, 0.6f),
            er("medium", "Medium Airbrush", 2f, 0.3f),
            er("mist", "Fine Mist", 0.8f, 0.1f, 0.3f, true),
            er("grainy", "Grainy Airbrush", 2f, 0.3f, 0.8f, true),
            er("stipple", "Stipple Airbrush", 2f, 0.5f, 0.7f, true),
            er("feather", "Feather Airbrush", 2.4f, 0f, 0.5f)
        ),
        "Charcoals" to listOf(
            er("charcoal", "Charcoal Eraser", 2f, 0.55f, 0.8f, true),
            er("chalk", "Chalk Eraser", 1.3f, 0.8f, 0.9f, true),
            er("pastel", "Pastel Eraser", 2.6f, 0.35f, 0.6f, true)
        )
    )
    val erase: List<BrushPreset> = eraseFamilies.flatMap { it.second }

    /** Smudge library. The first one is the round smudge the app always had. */
    val smudgeFamilies: List<Pair<String, List<BrushPreset>>> = listOf(
        "Sketching" to listOf(
            sm("round", "Round Smudge", 1f, 1f, 0.5f),
            sm("pencil", "Pencil Blender", 0.7f, 0.6f, 0.35f),
            sm("tortillon", "Tortillon", 0.4f, 0.8f, 0.45f, 0.12f)
        ),
        "Inking" to listOf(
            sm("ink", "Ink Smear", 0.8f, 0.9f, 0.6f),
            sm("fineline", "Fine Smear", 0.3f, 1f, 0.55f, 0.12f)
        ),
        "Markers" to listOf(
            sm("marker", "Marker Blend", 1.6f, 0.6f, 0.4f),
            sm("chisel", "Chisel Blend", 3f, 0.7f, 0.45f)
        ),
        "Painting" to listOf(
            sm("roundbrush", "Round Brush", 1.4f, 0.8f, 0.6f),
            sm("flat", "Flat Brush", 2.2f, 0.9f, 0.55f),
            sm("bristle", "Bristle Brush", 2f, 0.7f, 0.5f),
            sm("dry", "Dry Brush", 2f, 0.6f, 0.3f),
            sm("gouache", "Gouache", 1.6f, 0.95f, 0.75f),
            sm("oil", "Oil Paint", 2.4f, 0.85f, 0.8f, 0.14f),
            sm("knife", "Palette Knife", 2.6f, 1f, 0.9f, 0.1f)
        ),
        "Airbrushing" to listOf(
            sm("soft", "Soft Blend", 3f, 0f, 0.4f),
            sm("medium", "Medium Blend", 2.4f, 0.4f, 0.45f),
            sm("mist", "Fine Mist", 1.2f, 0.1f, 0.2f)
        ),
        "Charcoals" to listOf(
            sm("charcoal", "Charcoal Smudge", 2.2f, 0.5f, 0.45f),
            sm("chalk", "Chalk Smudge", 1.5f, 0.7f, 0.5f),
            sm("pastel", "Pastel Blend", 2.8f, 0.3f, 0.4f)
        )
    )
    val smudge: List<BrushPreset> = smudgeFamilies.flatMap { it.second }

    fun forKind(kind: String): List<BrushPreset> = when (kind) { "erase" -> erase; "smudge" -> smudge; else -> builtIn }
    fun familiesFor(kind: String): List<Pair<String, List<BrushPreset>>> = when (kind) { "erase" -> eraseFamilies; "smudge" -> smudgeFamilies; else -> emptyList() }
}

class BrushStore(context: Context) {
    private val prefs = context.getSharedPreferences("brushes", Context.MODE_PRIVATE)
    private val tipDir = File(context.filesDir, "brush_tips")
    private val tipCache = HashMap<String, TipMask>()

    private fun tipFile(id: String) = File(tipDir, "$id.png")

    private fun saveTip(id: String, m: TipMask) {
        tipDir.mkdirs()
        val px = IntArray(m.width * m.height) { ((m.alpha[it].toInt() and 255) shl 24) or 0xFFFFFF }
        val bmp = Bitmap.createBitmap(px, m.width, m.height, Bitmap.Config.ARGB_8888)
        tipFile(id).outputStream().use { bmp.compress(Bitmap.CompressFormat.PNG, 100, it) }
        bmp.recycle()
        tipCache[id] = m
    }

    private fun loadTip(id: String): TipMask? {
        tipCache[id]?.let { return it }
        val f = tipFile(id)
        if (!f.exists()) return null
        val bmp = BitmapFactory.decodeFile(f.absolutePath) ?: return null
        val px = IntArray(bmp.width * bmp.height)
        bmp.getPixels(px, 0, bmp.width, 0, 0, bmp.width, bmp.height)
        val a = ByteArray(px.size) { (px[it] ushr 24).toByte() }
        val m = TipMask(bmp.width, bmp.height, a)
        bmp.recycle()
        tipCache[id] = m
        return m
    }

    private fun to(b: BrushPreset) = JSONObject()
        .put("id", b.id).put("name", b.name).put("source", b.source)
        .put("size", b.sizeMul.toDouble()).put("opacity", b.opacity.toDouble())
        .put("hardness", b.hardness.toDouble()).put("texture", b.texture)
        .put("tip", b.tipMask != null).put("spacing", b.spacing.toDouble()).put("angle", b.angle.toDouble())
        .put("rotate", b.rotateWithStroke).put("scatter", b.scatter.toDouble())
        .put("jitter", b.sizeJitter.toDouble()).put("flow", b.flow.toDouble())
        .put("kind", b.kind).put("strength", b.strength.toDouble())
        .put("studio", JSONObject().also { o -> b.studio.forEach { (k, v) -> o.put(k, v.toDouble()) } })

    private fun from(o: JSONObject) = BrushPreset(
        id = o.getString("id"), name = o.optString("name", "Brush"), source = o.optString("source", "file"),
        sizeMul = o.optDouble("size", 1.0).toFloat().coerceIn(0.1f, 4f),
        opacity = o.optDouble("opacity", 1.0).toFloat().coerceIn(0.05f, 1f),
        hardness = o.optDouble("hardness", 1.0).toFloat().coerceIn(0f, 1f),
        texture = o.optString("texture", "none").let { if (it == "grain") it else "none" },
        tipMask = if (o.optBoolean("tip", false)) loadTip(o.getString("id")) else null,
        spacing = TipMasks.clampSpacing(o.optDouble("spacing", 0.12).toFloat()),
        angle = o.optDouble("angle", 0.0).toFloat(),
        rotateWithStroke = o.optBoolean("rotate", false),
        scatter = o.optDouble("scatter", 0.0).toFloat().coerceIn(0f, 2f),
        sizeJitter = o.optDouble("jitter", 0.0).toFloat().coerceIn(0f, 1f),
        flow = o.optDouble("flow", 1.0).toFloat().coerceIn(0.05f, 1f),
        kind = o.optString("kind", "brush").let { if (it == "erase" || it == "smudge") it else "brush" },
        strength = o.optDouble("strength", 0.5).toFloat().coerceIn(0.05f, 1f),
        studio = readStudio(o.optJSONObject("studio"))
    )

    /** Only keys the Studio knows are read back, each held inside its range, so a damaged file cannot upset the engine. */
    private fun readStudio(o: JSONObject?): Map<String, Float> {
        if (o == null) return emptyMap()
        val out = HashMap<String, Float>()
        for (p in StudioKeys.extras) {
            if (!o.has(p.key)) continue
            val v = o.optDouble(p.key, Double.NaN).toFloat()
            if (!v.isNaN()) out[p.key] = v.coerceIn(p.min, p.max)
        }
        return out
    }

    /** Built-ins first, then everything the person added. */
    /** Everything the person saved, of every kind: brushes, and the Erase and Smudge presets made in the Studio. */
    private fun allCustom(): List<BrushPreset> = try {
        val arr = JSONArray(prefs.getString("custom", "[]") ?: "[]")
        (0 until arr.length()).map { from(arr.getJSONObject(it)) }
    } catch (e: Exception) {
        emptyList()
    }

    fun loadAll(): List<BrushPreset> = BrushLibrary.builtIn + allCustom().filter { it.kind == "brush" }

    /** The Erase and Smudge presets the person made in the Studio. */
    fun loadTools(): List<BrushPreset> = allCustom().filter { it.kind != "brush" }

    private fun saveCustom(list: List<BrushPreset>) {
        prefs.edit().putString("custom", JSONArray(list.map { to(it) }).toString()).apply()
    }

    fun add(b: BrushPreset): BrushPreset {
        val custom = allCustom()
        val made = b.copy(id = newId())
        made.tipMask?.let { saveTip(made.id, it) }
        saveCustom(custom + made)
        return made
    }

    /** Saves changes to one of the person's own brushes in place (built-in and library brushes are never rewritten). */
    fun update(b: BrushPreset) {
        val custom = allCustom()
        if (custom.none { it.id == b.id }) return
        b.tipMask?.let { saveTip(b.id, it) } ?: run { tipCache.remove(b.id); tipFile(b.id).delete() }
        saveCustom(custom.map { if (it.id == b.id) b else it })
    }

    fun addAll(list: List<BrushPreset>): List<BrushPreset> {
        val custom = allCustom()
        val made = list.map { b ->
            val m = b.copy(id = newId())
            m.tipMask?.let { saveTip(m.id, it) }
            m
        }
        saveCustom(custom + made)
        return made
    }

    fun remove(id: String) {
        tipCache.remove(id)
        tipFile(id).delete()
        saveCustom(allCustom().filter { it.id != id })
        if (selectedId() == id) select(BrushLibrary.builtIn[1].id)
    }

    fun selectedId(): String = prefs.getString("selected", BrushLibrary.builtIn[1].id) ?: BrushLibrary.builtIn[1].id

    fun select(id: String) {
        prefs.edit().putString("selected", id).apply()
    }

    fun selected(): BrushPreset = loadAll().firstOrNull { it.id == selectedId() } ?: BrushLibrary.builtIn[1]

    /** The remembered erase or smudge preset ("erase" or "smudge"). Falls back to the plain round one. */
    fun selectedTool(kind: String): BrushPreset {
        val list = BrushLibrary.forKind(kind) + loadTools().filter { it.kind == kind }
        val id = prefs.getString("selected_$kind", null)
        return list.firstOrNull { it.id == id } ?: list[0]
    }

    fun selectTool(kind: String, id: String) {
        prefs.edit().putString("selected_$kind", id).apply()
    }
}

/** QR and file text for a brush: previz://brush?v=1&n=Soft%20Ink&s=1.2&o=0.9&h=0.4&t=grain */
object BrushCodec {
    private const val PREFIX = "previz://brush"

    private fun fmt(v: Float) = "%.3f".format(java.util.Locale.US, v)

    /** Codes from older versions have no tool, and anything unknown is a plain brush. */
    private fun toKind(s: String?): String = if (s == "erase" || s == "smudge") s else "brush"

    fun encode(b: BrushPreset): String {
        val u = Uri.Builder()
            .scheme("previz").authority("brush")
            .appendQueryParameter("v", "1")
            .appendQueryParameter("n", b.name)
            .appendQueryParameter("s", "%.2f".format(java.util.Locale.US, b.sizeMul))
            .appendQueryParameter("o", "%.2f".format(java.util.Locale.US, b.opacity))
            .appendQueryParameter("h", "%.2f".format(java.util.Locale.US, b.hardness))
            .appendQueryParameter("t", b.texture)
        // Brush Studio settings travel too, but only those that differ from the default, so the code stays small.
        // A tip from a file cannot be carried: a brush with one arrives without its tip.
        if (b.spacing != 0.12f) u.appendQueryParameter("sp", fmt(b.spacing))
        if (b.angle != 0f) u.appendQueryParameter("an", fmt(b.angle))
        if (b.rotateWithStroke) u.appendQueryParameter("ro", "1")
        if (b.scatter != 0f) u.appendQueryParameter("sc", fmt(b.scatter))
        if (b.sizeJitter != 0f) u.appendQueryParameter("j", fmt(b.sizeJitter))
        if (b.flow != 1f) u.appendQueryParameter("f", fmt(b.flow))
        // Erase and Smudge presets say which tool they are for, and a smudge carries its strength
        if (b.kind != "brush") u.appendQueryParameter("k", b.kind)
        if (b.kind == "smudge" && b.strength != 0.5f) u.appendQueryParameter("st", fmt(b.strength))
        for (p in StudioKeys.extras) {
            val v = b.studio[p.key] ?: continue
            if (v != p.def) u.appendQueryParameter("x_${p.key}", fmt(v))
        }
        return u.build().toString()
    }

    /** Applies the Brush Studio settings a code carries, each held inside its range. [get] returns a setting by its short key. */
    private fun withStudio(b: BrushPreset, get: (String) -> Float?): BrushPreset {
        var out = b.copy(
            spacing = get("sp")?.let { TipMasks.clampSpacing(it) } ?: b.spacing,
            angle = get("an")?.takeIf { !it.isNaN() }?.coerceIn(-180f, 180f) ?: b.angle,
            rotateWithStroke = get("ro")?.let { it >= 0.5f } ?: b.rotateWithStroke,
            scatter = get("sc")?.takeIf { !it.isNaN() }?.coerceIn(0f, 2f) ?: b.scatter,
            sizeJitter = get("j")?.takeIf { !it.isNaN() }?.coerceIn(0f, 1f) ?: b.sizeJitter,
            flow = get("f")?.takeIf { !it.isNaN() }?.coerceIn(0.05f, 1f) ?: b.flow,
            strength = get("st")?.takeIf { !it.isNaN() }?.coerceIn(0.05f, 1f) ?: b.strength
        )
        for (p in StudioKeys.extras) {
            val v = get("x_${p.key}")?.takeIf { !it.isNaN() } ?: continue
            out = out.write(p.key, v)
        }
        return out
    }

    /** Reads a QR payload or the text of an imported brush file. Returns null when it is not a PreViz brush. */
    fun decode(text: String, source: String): BrushPreset? {
        val t = text.trim()
        return try {
            if (t.startsWith(PREFIX)) {
                val u = Uri.parse(t)
                withStudio(BrushPreset(
                    id = newId(), name = (u.getQueryParameter("n") ?: "Brush").take(40), source = source,
                    sizeMul = (u.getQueryParameter("s")?.toFloatOrNull() ?: 1f).coerceIn(0.1f, 4f),
                    opacity = (u.getQueryParameter("o")?.toFloatOrNull() ?: 1f).coerceIn(0.05f, 1f),
                    hardness = (u.getQueryParameter("h")?.toFloatOrNull() ?: 1f).coerceIn(0f, 1f),
                    texture = if (u.getQueryParameter("t") == "grain") "grain" else "none",
                    kind = toKind(u.getQueryParameter("k"))
                )) { k -> u.getQueryParameter(k)?.toFloatOrNull() }
            } else if (t.startsWith("{")) {
                val o = JSONObject(t)
                withStudio(BrushPreset(
                    id = newId(), name = o.optString("name", "Brush").take(40), source = source,
                    sizeMul = o.optDouble("size", 1.0).toFloat().coerceIn(0.1f, 4f),
                    opacity = o.optDouble("opacity", 1.0).toFloat().coerceIn(0.05f, 1f),
                    hardness = o.optDouble("hardness", 1.0).toFloat().coerceIn(0f, 1f),
                    texture = if (o.optString("texture") == "grain") "grain" else "none",
                    kind = toKind(o.optString("k").ifEmpty { o.optString("kind") })
                )) { k -> if (o.has(k)) o.optDouble(k).toFloat() else null }
            } else null
        } catch (e: Exception) {
            null
        }
    }

    fun qrBitmap(text: String, px: Int = 640): Bitmap {
        val hints = mapOf(EncodeHintType.MARGIN to 1)
        val m = QRCodeWriter().encode(text, BarcodeFormat.QR_CODE, px, px, hints)
        val pixels = IntArray(px * px) { i -> if (m.get(i % px, i / px)) AColor.BLACK else AColor.WHITE }
        return Bitmap.createBitmap(pixels, px, px, Bitmap.Config.ARGB_8888)
    }
}

/** Turns what a QR scan returned into a PreViz brush. */
object QrBrush {
    fun decode(text: String?): BrushPreset? = text?.let { BrushCodec.decode(it, "qr") }
}
