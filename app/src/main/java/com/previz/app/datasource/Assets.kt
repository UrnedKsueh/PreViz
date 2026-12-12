package com.previz.app.datasource

import android.content.Context
import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.Paint
import java.io.File
import java.io.FileOutputStream
import kotlin.math.max
import kotlin.math.min
import com.previz.app.ui.theme.Style
import com.previz.app.datamodel.newId

/**
 * One stickman pose. Every point is in "body heights": the figure stands about 1.0 tall, x is 0 at the hips,
 * y grows downwards. [l] and [r] are the figure's left and right limbs as seen on screen.
 */
class StickPose(
    val id: String,
    val label: String,
    val head: Pair<Float, Float>,
    val neck: Pair<Float, Float>,
    val hip: Pair<Float, Float>,
    val lElbow: Pair<Float, Float>, val lHand: Pair<Float, Float>,
    val rElbow: Pair<Float, Float>, val rHand: Pair<Float, Float>,
    val lKnee: Pair<Float, Float>, val lFoot: Pair<Float, Float>,
    val rKnee: Pair<Float, Float>, val rFoot: Pair<Float, Float>
)

object StickFigures {
    private fun p(x: Float, y: Float) = Pair(x, y)

    val poses: List<StickPose> = listOf(
        StickPose(
            "stand", "Standing", p(0f, 0.07f), p(0f, 0.15f), p(0f, 0.55f),
            p(-0.10f, 0.33f), p(-0.12f, 0.52f), p(0.10f, 0.33f), p(0.12f, 0.52f),
            p(-0.05f, 0.78f), p(-0.07f, 1.0f), p(0.05f, 0.78f), p(0.07f, 1.0f)
        ),
        StickPose(
            "walk", "Walking", p(0.01f, 0.07f), p(0f, 0.15f), p(0f, 0.55f),
            p(-0.09f, 0.34f), p(-0.19f, 0.50f), p(0.08f, 0.34f), p(0.16f, 0.50f),
            p(-0.14f, 0.77f), p(-0.26f, 0.98f), p(0.12f, 0.76f), p(0.10f, 1.0f)
        ),
        StickPose(
            "run", "Running", p(0.10f, 0.09f), p(0.06f, 0.17f), p(-0.04f, 0.55f),
            p(-0.12f, 0.30f), p(-0.22f, 0.40f), p(0.17f, 0.32f), p(0.27f, 0.22f),
            p(-0.16f, 0.78f), p(-0.36f, 0.86f), p(0.20f, 0.68f), p(0.15f, 0.92f)
        ),
        StickPose(
            "sit", "Sitting", p(0.02f, 0.07f), p(0.02f, 0.15f), p(0f, 0.52f),
            p(0.08f, 0.38f), p(0.20f, 0.48f), p(0.11f, 0.36f), p(0.23f, 0.46f),
            p(0.26f, 0.53f), p(0.26f, 0.88f), p(0.30f, 0.51f), p(0.31f, 0.86f)
        ),
        StickPose(
            "jump", "Jumping", p(0f, 0.10f), p(0f, 0.18f), p(0f, 0.55f),
            p(-0.15f, 0.10f), p(-0.20f, -0.06f), p(0.15f, 0.10f), p(0.20f, -0.06f),
            p(-0.15f, 0.72f), p(-0.10f, 0.92f), p(0.15f, 0.72f), p(0.10f, 0.92f)
        ),
        StickPose(
            "wave", "Waving", p(0f, 0.07f), p(0f, 0.15f), p(0f, 0.55f),
            p(-0.10f, 0.33f), p(-0.12f, 0.52f), p(0.17f, 0.26f), p(0.21f, 0.06f),
            p(-0.05f, 0.78f), p(-0.07f, 1.0f), p(0.05f, 0.78f), p(0.07f, 1.0f)
        ),
        StickPose(
            "point", "Pointing", p(0.01f, 0.07f), p(0f, 0.15f), p(0f, 0.55f),
            p(-0.10f, 0.33f), p(-0.12f, 0.52f), p(0.17f, 0.25f), p(0.36f, 0.24f),
            p(-0.05f, 0.78f), p(-0.08f, 1.0f), p(0.07f, 0.78f), p(0.10f, 1.0f)
        ),
        StickPose(
            "hips", "Hands on hips", p(0f, 0.07f), p(0f, 0.15f), p(0f, 0.55f),
            p(-0.17f, 0.38f), p(-0.06f, 0.52f), p(0.17f, 0.38f), p(0.06f, 0.52f),
            p(-0.07f, 0.78f), p(-0.10f, 1.0f), p(0.07f, 0.78f), p(0.10f, 1.0f)
        ),
        StickPose(
            "crouch", "Crouching", p(0.06f, 0.28f), p(0.04f, 0.37f), p(-0.08f, 0.65f),
            p(0.10f, 0.55f), p(0.22f, 0.64f), p(0.14f, 0.52f), p(0.25f, 0.60f),
            p(0.14f, 0.70f), p(0.02f, 1.0f), p(0.20f, 0.68f), p(0.12f, 1.0f)
        ),
        StickPose(
            "kick", "Kicking", p(-0.04f, 0.08f), p(-0.02f, 0.16f), p(0f, 0.55f),
            p(0.09f, 0.28f), p(0.17f, 0.20f), p(-0.13f, 0.30f), p(-0.20f, 0.20f),
            p(-0.04f, 0.78f), p(-0.06f, 1.0f), p(0.22f, 0.55f), p(0.46f, 0.52f)
        ),
        StickPose(
            "reach", "Reaching up", p(0.02f, 0.10f), p(0.02f, 0.18f), p(0f, 0.55f),
            p(0.08f, 0.02f), p(0.12f, -0.14f), p(-0.12f, 0.36f), p(-0.15f, 0.54f),
            p(-0.05f, 0.78f), p(-0.07f, 1.0f), p(0.07f, 0.78f), p(0.10f, 1.0f)
        ),
        StickPose(
            "handsup", "Hands up", p(0f, 0.08f), p(0f, 0.16f), p(0f, 0.55f),
            p(-0.17f, 0.14f), p(-0.20f, -0.04f), p(0.17f, 0.14f), p(0.20f, -0.04f),
            p(-0.05f, 0.78f), p(-0.08f, 1.0f), p(0.05f, 0.78f), p(0.08f, 1.0f)
        ),
        StickPose(
            "lie", "Lying down", p(-0.52f, 0.0f), p(-0.42f, 0.0f), p(0f, 0.0f),
            p(-0.25f, 0.07f), p(-0.05f, 0.10f), p(-0.25f, -0.07f), p(-0.02f, -0.10f),
            p(0.26f, -0.05f), p(0.50f, 0.02f), p(0.27f, 0.05f), p(0.50f, 0.07f)
        )
    )

    /**
     * Draws [pose] as a solid silhouette in [color] on a transparent bitmap whose longest side is [maxSide] pixels.
     * The bitmap is cropped tightly to the figure so it can be placed and scaled like any imported picture.
     */
    fun render(pose: StickPose, color: Int, maxSide: Int = 720): Bitmap {
        val limb = 0.050f
        val torso = 0.115f
        val headR = 0.065f
        val pts = listOf(
            pose.head, pose.neck, pose.hip, pose.lElbow, pose.lHand, pose.rElbow, pose.rHand,
            pose.lKnee, pose.lFoot, pose.rKnee, pose.rFoot
        )
        val pad = torso / 2f + 0.02f
        var minX = pts.minOf { it.first } - pad
        var maxX = pts.maxOf { it.first } + pad
        var minY = pts.minOf { it.second } - pad
        var maxY = pts.maxOf { it.second } + pad
        minX = min(minX, pose.head.first - headR - 0.02f)
        maxX = max(maxX, pose.head.first + headR + 0.02f)
        minY = min(minY, pose.head.second - headR - 0.02f)
        maxY = max(maxY, pose.head.second + headR + 0.02f)
        val spanX = maxX - minX
        val spanY = maxY - minY
        val k = maxSide / max(spanX, spanY)
        val bmp = Bitmap.createBitmap((spanX * k).toInt().coerceAtLeast(8), (spanY * k).toInt().coerceAtLeast(8), Bitmap.Config.ARGB_8888)
        val c = Canvas(bmp)
        val paint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            this.color = color or 0xFF000000.toInt()
            strokeCap = Paint.Cap.ROUND
            strokeJoin = Paint.Join.ROUND
            style = Paint.Style.STROKE
        }
        fun x(v: Pair<Float, Float>) = (v.first - minX) * k
        fun y(v: Pair<Float, Float>) = (v.second - minY) * k
        fun seg(a: Pair<Float, Float>, b: Pair<Float, Float>, w: Float) {
            paint.strokeWidth = w * k
            c.drawLine(x(a), y(a), x(b), y(b), paint)
        }
        // legs and arms first, then the torso on top so the joints look like one solid shape
        seg(pose.hip, pose.lKnee, limb * 1.15f); seg(pose.lKnee, pose.lFoot, limb)
        seg(pose.hip, pose.rKnee, limb * 1.15f); seg(pose.rKnee, pose.rFoot, limb)
        seg(pose.neck, pose.lElbow, limb); seg(pose.lElbow, pose.lHand, limb * 0.9f)
        seg(pose.neck, pose.rElbow, limb); seg(pose.rElbow, pose.rHand, limb * 0.9f)
        seg(pose.neck, pose.hip, torso)
        seg(pose.head, pose.neck, limb * 0.8f)
        paint.style = Paint.Style.FILL
        c.drawCircle(x(pose.head), y(pose.head), headR * k, paint)
        return bmp
    }
}

/** Pictures the user brought in from the gallery, kept so they can be placed again later. */
class AssetStore(context: Context) {
    private val dir = File(context.filesDir, "assets").apply { mkdirs() }

    /** Newest first. */
    fun list(): List<File> =
        (dir.listFiles { f -> f.extension == "png" } ?: emptyArray()).sortedByDescending { it.lastModified() }

    fun add(bitmap: Bitmap): File {
        val f = File(dir, newId() + ".png")
        FileOutputStream(f).use { bitmap.compress(Bitmap.CompressFormat.PNG, 100, it) }
        return f
    }

    fun remove(file: File) {
        file.delete()
    }
}
