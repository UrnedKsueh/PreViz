package com.previz.app.screens.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectTransformGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Flip
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.RotateLeft
import androidx.compose.material.icons.filled.RotateRight
import androidx.compose.material3.Icon
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.graphics.ColorMatrix
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathFillType
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.IntSize
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import kotlin.math.max
import kotlin.math.min
import kotlin.math.roundToInt
import com.previz.app.ui.theme.Blue
import com.previz.app.datasource.ProfileStore

/** Full screen photo editor shown after a picture is picked: drag and pinch to frame it, rotate, flip and tune the look. */
@Composable
fun ProfilePhotoEditor(source: android.graphics.Bitmap, onCancel: () -> Unit, onDone: (android.graphics.Bitmap) -> Unit) {
    var turns by remember { mutableIntStateOf(0) }
    var flip by remember { mutableStateOf(false) }
    var zoom by remember { mutableFloatStateOf(1f) }
    var offset by remember { mutableStateOf(Offset.Zero) }
    var bright by remember { mutableFloatStateOf(0f) }
    var contrast by remember { mutableFloatStateOf(1f) }
    var sat by remember { mutableFloatStateOf(1f) }
    val base = remember(source, turns, flip) { oriented(source, turns, flip) }
    val image = remember(base) { base.asImageBitmap() }
    // centre x, centre y and radius of the round frame in pixels, filled in by the layout below
    val geo = remember { FloatArray(3) }

    fun reframe() { zoom = 1f; offset = Offset.Zero }

    Dialog(onDismissRequest = onCancel, properties = DialogProperties(usePlatformDefaultWidth = false, decorFitsSystemWindows = false)) {
        Column(Modifier.fillMaxSize().background(Color(0xFF07070A)).statusBarsPadding().navigationBarsPadding()) {
            Row(Modifier.fillMaxWidth().height(52.dp).padding(horizontal = 8.dp), verticalAlignment = Alignment.CenterVertically) {
                ToolButton(Icons.Filled.Close, "Cancel", onCancel)
                Text("Edit photo", color = Color.White, fontSize = 16.sp, fontWeight = FontWeight.Bold, modifier = Modifier.weight(1f).padding(start = 8.dp))
                Box(
                    Modifier.height(36.dp).clip(RoundedCornerShape(10.dp)).background(Blue)
                        .clickable {
                            val s = geo[2].let { r -> 2f * r / min(base.width, base.height) * zoom }
                            val o = clampOffset(offset, base.width, base.height, s, geo[2])
                            onDone(renderPhoto(base, s, o, geo[0], geo[1], geo[2], bright, contrast, sat))
                        }
                        .padding(horizontal = 16.dp),
                    contentAlignment = Alignment.Center
                ) { Text("Use photo", color = Color.White, fontSize = 13.sp, fontWeight = FontWeight.Bold) }
            }

            BoxWithConstraints(Modifier.weight(1f).fillMaxWidth()) {
                val density = LocalDensity.current
                val wPx = with(density) { maxWidth.toPx() }
                val hPx = with(density) { maxHeight.toPx() }
                val r = max(10f, min(wPx, hPx) / 2f - with(density) { 16.dp.toPx() })
                val s = 2f * r / min(base.width, base.height) * zoom
                val off = clampOffset(offset, base.width, base.height, s, r)
                SideEffect { geo[0] = wPx / 2f; geo[1] = hPx / 2f; geo[2] = r }
                val filter = ColorFilter.colorMatrix(ColorMatrix(photoMatrix(bright, contrast, sat)))
                Canvas(
                    Modifier.fillMaxSize().clipToBounds().pointerInput(base, r) {
                        detectTransformGestures { _, pan, z, _ ->
                            val nz = (zoom * z).coerceIn(1f, 5f)
                            val ns = 2f * r / min(base.width, base.height) * nz
                            zoom = nz
                            offset = clampOffset(clampOffset(offset, base.width, base.height, ns, r) + pan, base.width, base.height, ns, r)
                        }
                    }
                ) {
                    val iw = (base.width * s).roundToInt()
                    val ih = (base.height * s).roundToInt()
                    drawImage(
                        image,
                        dstOffset = IntOffset((size.width / 2f + off.x - iw / 2f).roundToInt(), (size.height / 2f + off.y - ih / 2f).roundToInt()),
                        dstSize = IntSize(iw, ih),
                        colorFilter = filter
                    )
                    val c = Offset(size.width / 2f, size.height / 2f)
                    val shade = Path().apply {
                        fillType = PathFillType.EvenOdd
                        addRect(Rect(0f, 0f, size.width, size.height))
                        addOval(Rect(c, r))
                    }
                    drawPath(shade, Color.Black.copy(alpha = 0.68f))
                    drawCircle(Color.White, r, c, style = Stroke(2.dp.toPx()))
                }
            }

            Row(Modifier.fillMaxWidth().padding(vertical = 6.dp), horizontalArrangement = Arrangement.SpaceEvenly) {
                ToolButton(Icons.Filled.RotateLeft, "Rotate left") { turns = (turns + 3) % 4; reframe() }
                ToolButton(Icons.Filled.RotateRight, "Rotate right") { turns = (turns + 1) % 4; reframe() }
                ToolButton(Icons.Filled.Flip, "Flip") { flip = !flip; reframe() }
                ToolButton(Icons.Filled.Refresh, "Reset") { turns = 0; flip = false; reframe(); bright = 0f; contrast = 1f; sat = 1f }
            }
            Column(Modifier.fillMaxWidth().padding(horizontal = 16.dp).padding(bottom = 8.dp)) {
                AdjustRow("Zoom", zoom, 1f..5f) { zoom = it; offset = clampOffset(offset, base.width, base.height, 2f * geo[2] / min(base.width, base.height) * it, geo[2]) }
                AdjustRow("Brightness", bright, -1f..1f) { bright = it }
                AdjustRow("Contrast", contrast, 0.6f..1.6f) { contrast = it }
                AdjustRow("Saturation", sat, 0f..2f) { sat = it }
            }
        }
    }
}

@Composable
private fun ToolButton(icon: ImageVector, label: String, onClick: () -> Unit) {
    Box(
        Modifier.size(44.dp).clip(RoundedCornerShape(12.dp)).background(Color(0xFF1B1B22)).clickable(onClick = onClick),
        contentAlignment = Alignment.Center
    ) { Icon(icon, label, tint = Color.White, modifier = Modifier.size(22.dp)) }
}

@Composable
private fun AdjustRow(label: String, value: Float, range: ClosedFloatingPointRange<Float>, onChange: (Float) -> Unit) {
    Row(Modifier.fillMaxWidth().height(34.dp), verticalAlignment = Alignment.CenterVertically) {
        Text(label, color = Color(0xFF9A9AA8), fontSize = 12.sp, modifier = Modifier.width(84.dp))
        Slider(
            value = value, onValueChange = onChange, valueRange = range, modifier = Modifier.weight(1f),
            colors = SliderDefaults.colors(thumbColor = Blue, activeTrackColor = Blue, inactiveTrackColor = Color(0xFF2A2A33))
        )
    }
}

/** Keeps the round frame fully covered by the picture. */
private fun clampOffset(o: Offset, bw: Int, bh: Int, s: Float, r: Float): Offset {
    val mx = max(0f, bw * s / 2f - r)
    val my = max(0f, bh * s / 2f - r)
    return Offset(o.x.coerceIn(-mx, mx), o.y.coerceIn(-my, my))
}

private fun oriented(src: android.graphics.Bitmap, turns: Int, flip: Boolean): android.graphics.Bitmap {
    if (turns == 0 && !flip) return src
    val m = android.graphics.Matrix()
    if (flip) m.postScale(-1f, 1f)
    m.postRotate(turns * 90f)
    return android.graphics.Bitmap.createBitmap(src, 0, 0, src.width, src.height, m, true)
}

/** Brightness (-1..1), contrast (1 is normal) and saturation (1 is normal) as one 4x5 colour matrix. */
private fun photoMatrix(b: Float, c: Float, s: Float): FloatArray {
    val m = android.graphics.ColorMatrix()
    m.setSaturation(s)
    val t = (-0.5f * c + 0.5f) * 255f + b * 80f
    m.postConcat(android.graphics.ColorMatrix(floatArrayOf(
        c, 0f, 0f, 0f, t,
        0f, c, 0f, 0f, t,
        0f, 0f, c, 0f, t,
        0f, 0f, 0f, 1f, 0f
    )))
    return m.array.copyOf()
}

private fun renderPhoto(
    base: android.graphics.Bitmap, s: Float, off: Offset, cx: Float, cy: Float, r: Float, b: Float, c: Float, sat: Float
): android.graphics.Bitmap {
    val side = ProfileStore.SIDE
    val out = android.graphics.Bitmap.createBitmap(side, side, android.graphics.Bitmap.Config.ARGB_8888)
    val k = side / (2f * r)
    val m = android.graphics.Matrix()
    m.postScale(s, s)
    m.postTranslate(off.x - base.width * s / 2f + r, off.y - base.height * s / 2f + r)
    m.postScale(k, k)
    val paint = android.graphics.Paint(android.graphics.Paint.FILTER_BITMAP_FLAG or android.graphics.Paint.ANTI_ALIAS_FLAG)
    paint.colorFilter = android.graphics.ColorMatrixColorFilter(android.graphics.ColorMatrix(photoMatrix(b, c, sat)))
    android.graphics.Canvas(out).drawBitmap(base, m, paint)
    return out
}
