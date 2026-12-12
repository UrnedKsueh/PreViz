package com.previz.app.screens.components

import android.graphics.Bitmap
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Colorize
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.produceState
import androidx.compose.runtime.remember
import androidx.compose.ui.layout.positionInRoot
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.IntSize
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import com.previz.app.ui.theme.Blue
import com.previz.app.helper.DrawSession
import com.previz.app.helper.Images
import com.previz.app.datamodel.Layer
import com.previz.app.ui.theme.Muted
import com.previz.app.ui.theme.Surface1
import com.previz.app.ui.theme.Surface2
import com.previz.app.ui.theme.Surface3
import com.previz.app.ui.theme.panelSurface

/** The colors you used last, newest first. They live as long as the app does. */
object RecentColors {
    val list = mutableStateListOf<Int>()

    fun add(argb: Int) {
        val c = argb or 0xFF000000.toInt()
        list.remove(c)
        list.add(0, c)
        while (list.size > 10) list.removeAt(list.size - 1)
    }
}

/**
 * The color picker. A card in the middle of the screen with:
 *  - a saturation and brightness square with a hue ribbon under it,
 *  - the shade ladder of the color, from light tints to dark shades,
 *  - harmony: the complement, the two neighbours and the two triad colors,
 *  - your swatches and the colors you used last,
 *  - a hex field, and a button that lets you pick a color from the picture itself.
 * [onColor] is called live, so the brush follows the picker. Tap outside the card to close it.
 */
@Composable
fun ColorStudioOverlay(
    initial: Int,
    swatches: List<Int>,
    onColor: (Int) -> Unit,
    onPickFromCanvas: () -> Unit,
    docked: Boolean = false,
    onClose: () -> Unit
) {
    val cb by rememberUpdatedState(onColor)
    val start = remember { FloatArray(3).also { android.graphics.Color.colorToHSV(initial, it) } }
    var hue by remember { mutableFloatStateOf(start[0].coerceIn(0f, 359.9f)) }
    var sat by remember { mutableFloatStateOf(start[1]) }
    var value by remember { mutableFloatStateOf(start[2]) }
    val current = Color.hsv(hue, sat, value)
    val hex = "#%06X".format(current.toArgb() and 0xFFFFFF)
    var hexText by remember { mutableStateOf(hex) }
    var svSize by remember { mutableStateOf(IntSize.Zero) }
    var hueSize by remember { mutableStateOf(IntSize.Zero) }
    val maxH = (LocalConfiguration.current.screenHeightDp - 40).dp

    fun apply(h: Float, s: Float, v: Float) {
        hue = h.coerceIn(0f, 359.9f)
        sat = s.coerceIn(0f, 1f)
        value = v.coerceIn(0f, 1f)
        val c = Color.hsv(hue, sat, value)
        hexText = "#%06X".format(c.toArgb() and 0xFFFFFF)
        cb(c.toArgb())
    }

    fun setArgb(argb: Int) {
        val a = FloatArray(3)
        android.graphics.Color.colorToHSV(argb, a)
        apply(a[0], a[1], a[2])
    }

    fun finish() {
        RecentColors.add(Color.hsv(hue, sat, value).toArgb())
        onClose()
    }

    // docked: no dimmed screen, the picker sits low on the screen above the play row
    val screenW = LocalConfiguration.current.screenWidthDp.dp
    var rootTop by remember { mutableFloatStateOf(0f) }
    Box(
        if (docked) Modifier.fillMaxSize().onGloballyPositioned { rootTop = it.positionInRoot().y } else Modifier.fillMaxSize().background(Color(0x99000000))
            .clickable(interactionSource = remember { MutableInteractionSource() }, indication = null) { finish() },
        contentAlignment = if (docked) Alignment.TopStart else Alignment.Center
    ) {
        val shape = RoundedCornerShape(if (docked) 14.dp else 24.dp)
        // docked: the same place, edges and corners as the More tools popover: just under the top tool bar, 12dp from the left
        // and clear of the Layers and menu buttons on the right. Phones in landscape put it at the left like the popover does.
        val dockMaxH = (LocalConfiguration.current.screenHeightDp * 0.6f).dp
        // phone: the same spot and width as the Fill panel and the other docked tool cards
        val dockPlace = if (screenW < 600.dp) phoneDockPlaceUnder("Color", 340.dp)
            else Modifier.align(Alignment.TopStart).padding(start = 84.dp).besideTool("Color", rootTop).width(ToolCardWidth)
        val frame = if (docked) dockPlace.heightIn(max = dockMaxH)
            else Modifier.widthIn(max = 340.dp).fillMaxWidth().padding(horizontal = 16.dp).heightIn(max = maxH)
        Column(
            frame
                .then(if (docked) Modifier.panelSurface(shape, base = AtcPill) else Modifier.clip(shape).background(Surface1).border(1.dp, Surface3, shape))
                .pointerInput(Unit) { detectTapGestures { } }
                .verticalScroll(rememberScrollState()).padding(if (docked) 10.dp else 16.dp)
        ) {
            if (!docked) Row(verticalAlignment = Alignment.CenterVertically) {
                Text("Color", fontSize = 18.sp, fontWeight = FontWeight.Bold, color = Color.White, modifier = Modifier.weight(1f))
                Box(
                    Modifier.size(36.dp).clip(CircleShape).background(Surface2).clickable { finish() },
                    contentAlignment = Alignment.Center
                ) { Icon(Icons.Filled.Close, "Close", tint = Color.White, modifier = Modifier.size(18.dp)) }
            }
            Row(Modifier.padding(top = if (docked) 0.dp else 12.dp), verticalAlignment = Alignment.CenterVertically) {
                // before on the left, now on the right
                Row(Modifier.size(width = if (docked) 48.dp else 64.dp, height = if (docked) 38.dp else 44.dp).clip(RoundedCornerShape(12.dp)).border(1.dp, Surface3, RoundedCornerShape(12.dp))) {
                    Box(Modifier.weight(1f).fillMaxSize().background(Color(initial or 0xFF000000.toInt())))
                    Box(Modifier.weight(1f).fillMaxSize().background(current))
                }
                SmallField(
                    hexText,
                    { t ->
                        hexText = t
                        val h = t.trim().removePrefix("#")
                        if (h.length == 6) h.toLongOrNull(16)?.let { setArgb(0xFF000000.toInt() or it.toInt()) }
                    },
                    "Hex", Modifier.weight(1f).padding(start = 12.dp)
                )
                if (docked) {
                    // docked: Pick from canvas is a round button beside the hex field, which saves a whole row
                    Box(
                        Modifier.padding(start = 8.dp).size(38.dp).clip(RoundedCornerShape(12.dp)).background(Blue)
                            .clickable { RecentColors.add(current.toArgb()); onPickFromCanvas() },
                        contentAlignment = Alignment.Center
                    ) { Icon(Icons.Filled.Colorize, "Pick from canvas", tint = Color.White, modifier = Modifier.size(20.dp)) }
                    // no close button here: like the other tool cards, tap the Color button again to close it
                }
            }
            if (!docked) Row(
                Modifier.padding(top = 10.dp).fillMaxWidth().height(if (docked) 38.dp else 44.dp).clip(RoundedCornerShape(14.dp)).background(Blue)
                    .clickable { RecentColors.add(current.toArgb()); onPickFromCanvas() },
                horizontalArrangement = Arrangement.Center, verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(Icons.Filled.Colorize, null, tint = Color.White, modifier = Modifier.size(20.dp))
                Text("Pick from canvas", color = Color.White, fontSize = 14.sp, fontWeight = FontWeight.SemiBold, modifier = Modifier.padding(start = 8.dp))
            }

            // saturation (across) and brightness (up and down)
            Box(
                Modifier.padding(top = if (docked) 8.dp else 12.dp).fillMaxWidth().height(if (docked) 104.dp else 180.dp).clip(RoundedCornerShape(14.dp))
                    .onSizeChanged { svSize = it }
                    .pointerInput(Unit) {
                        detectTapGestures { o ->
                            if (svSize.width > 0) apply(hue, o.x / svSize.width, 1f - o.y / svSize.height)
                        }
                    }
                    .pointerInput(Unit) {
                        detectDragGestures(
                            onDragStart = { o -> if (svSize.width > 0) apply(hue, o.x / svSize.width, 1f - o.y / svSize.height) }
                        ) { ch, _ ->
                            ch.consume()
                            if (svSize.width > 0) apply(hue, ch.position.x / svSize.width, 1f - ch.position.y / svSize.height)
                        }
                    }
            ) {
                Canvas(Modifier.fillMaxSize()) {
                    drawRect(Color.hsv(hue, 1f, 1f))
                    drawRect(Brush.horizontalGradient(listOf(Color.White, Color.Transparent)))
                    drawRect(Brush.verticalGradient(listOf(Color.Transparent, Color.Black)))
                    val p = Offset(sat * size.width, (1f - value) * size.height)
                    drawCircle(Color.Black.copy(alpha = 0.4f), 12.dp.toPx(), p, style = Stroke(1.dp.toPx()))
                    drawCircle(Color.White, 10.dp.toPx(), p, style = Stroke(3.dp.toPx()))
                }
            }

            // the hue ribbon
            Box(
                Modifier.padding(top = if (docked) 8.dp else 12.dp).fillMaxWidth().height(if (docked) 24.dp else 28.dp).clip(RoundedCornerShape(14.dp))
                    .onSizeChanged { hueSize = it }
                    .pointerInput(Unit) {
                        detectTapGestures { o -> if (hueSize.width > 0) apply(o.x / hueSize.width * 360f, sat, value) }
                    }
                    .pointerInput(Unit) {
                        detectDragGestures(
                            onDragStart = { o -> if (hueSize.width > 0) apply(o.x / hueSize.width * 360f, sat, value) }
                        ) { ch, _ ->
                            ch.consume()
                            if (hueSize.width > 0) apply(ch.position.x / hueSize.width * 360f, sat, value)
                        }
                    }
            ) {
                Canvas(Modifier.fillMaxSize()) {
                    drawRect(Brush.horizontalGradient((0..6).map { Color.hsv(it * 60f, 1f, 1f) }))
                    val x = hue / 360f * size.width
                    drawCircle(Color.White, 11.dp.toPx(), Offset(x, size.height / 2f), style = Stroke(3.dp.toPx()))
                    drawCircle(Color.hsv(hue, 1f, 1f), 8.dp.toPx(), Offset(x, size.height / 2f))
                }
            }

            if (docked) Spacer(Modifier.height(8.dp)) else Caption("SHADES")
            Row(Modifier.fillMaxWidth().clip(RoundedCornerShape(12.dp))) {
                for (i in 0..8) {
                    val c = when {
                        i < 4 -> lerp(current, Color.White, (4 - i) / 5f)
                        i > 4 -> lerp(current, Color.Black, (i - 4) / 5f)
                        else -> current
                    }
                    Box(
                        Modifier.weight(1f).height(if (docked) 22.dp else 36.dp).background(c).clickable { setArgb(c.toArgb()) },
                        contentAlignment = Alignment.Center
                    ) { if (i == 4) Box(Modifier.size(8.dp).clip(CircleShape).background(if (value > 0.6f) Color.Black else Color.White)) }
                }
            }

            if (docked) {
                // one tight row: the label, then the five harmony colors without their names
                Row(Modifier.padding(top = 8.dp), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text("HARMONY", fontSize = 10.sp, letterSpacing = 0.6.sp, color = Muted, fontWeight = FontWeight.Medium, modifier = Modifier.weight(1f), maxLines = 1)
                    listOf(180f, -30f, 30f, 120f, 240f).forEach { shift ->
                        val c = Color.hsv(((hue + shift) % 360f + 360f) % 360f, sat, value)
                        Box(Modifier.size(26.dp).clip(CircleShape).background(c).border(1.dp, Surface3, CircleShape).clickable { setArgb(c.toArgb()) })
                    }
                }
            } else {
                Caption("HARMONY")
                Row(horizontalArrangement = Arrangement.spacedBy(if (docked) 6.dp else 10.dp)) {
                    listOf("Opposite" to 180f, "Near" to -30f, "Near" to 30f, "Triad" to 120f, "Triad" to 240f).forEach { (name, shift) ->
                        val c = Color.hsv(((hue + shift) % 360f + 360f) % 360f, sat, value)
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Box(
                                Modifier.size(if (docked) 30.dp else 40.dp).clip(CircleShape).background(c).border(1.dp, Surface3, CircleShape)
                                    .clickable { setArgb(c.toArgb()) }
                            )
                            Text(name, fontSize = 10.sp, color = Muted, modifier = Modifier.padding(top = 3.dp), maxLines = 1)
                        }
                    }
                }


            }
            if (docked) {
                // swatches and recent colors share one scrolling row
                Spacer(Modifier.height(8.dp))
                SwatchRow((swatches + RecentColors.list.toList()).distinct(), current, 28.dp) { setArgb(it) }
            } else {
                Caption("SWATCHES")
                SwatchRow(swatches, current) { setArgb(it) }
                if (RecentColors.list.isNotEmpty()) {
                    Caption("RECENT")
                    SwatchRow(RecentColors.list.toList(), current) { setArgb(it) }
                }
            }
            if (!docked) Spacer(Modifier.height(4.dp))
        }
    }
}

@Composable
private fun Caption(text: String) {
    Text(text, fontSize = 10.sp, letterSpacing = 0.6.sp, color = Muted, fontWeight = FontWeight.Medium, modifier = Modifier.padding(top = 16.dp, bottom = 8.dp))
}

@Composable
private fun SwatchRow(colors: List<Int>, current: Color, size: androidx.compose.ui.unit.Dp = 32.dp, onPick: (Int) -> Unit) {
    Row(Modifier.horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        colors.forEach { argb ->
            val c = Color(argb or 0xFF000000.toInt())
            val on = c.toArgb() == current.toArgb()
            Box(
                Modifier.size(size).clip(CircleShape).background(c)
                    .border(if (on) 3.dp else 1.dp, if (on) Blue else Surface3, CircleShape)
                    .clickable { onPick(argb) }
            )
        }
    }
}

/**
 * Pick a color from the picture. A copy of the picture is taken as the overlay opens; touch and drag over the canvas to see
 * the color under your finger in a ring, lift to take it. Cancel closes it without changing the color.
 */
@Composable
fun EyedropperOverlay(
    session: DrawSession,
    layers: List<Layer>,
    onPicked: (Int) -> Unit,
    onCancel: () -> Unit,
    modifier: Modifier = Modifier
) {
    val snap by produceState<Bitmap?>(null) {
        value = withContext(Dispatchers.Default) {
            runCatching {
                Images.compositeFrom(layers, session.engine.bitmaps, session.engine.w, session.engine.h, false)
            }.getOrNull()
        }
    }
    val snapNow by rememberUpdatedState(snap)
    var pos by remember { mutableStateOf<Offset?>(null) }

    fun sample(p: Offset): Int? {
        val b = snapNow ?: return null
        val q = session.toBitmap(p)
        val x = q.x.toInt()
        val y = q.y.toInt()
        if (x < 0 || y < 0 || x >= b.width || y >= b.height) return null
        return b.getPixel(x, y) or 0xFF000000.toInt()
    }

    val live = pos?.let { sample(it) }
    Box(
        modifier.fillMaxSize().pointerInput(Unit) {
            awaitPointerEventScope {
                while (true) {
                    val e = awaitPointerEvent()
                    val ch = e.changes.firstOrNull() ?: continue
                    if (ch.pressed) {
                        pos = ch.position
                        ch.consume()
                    } else {
                        val p = pos
                        if (p != null) {
                            pos = null
                            val c = sample(p)
                            ch.consume()
                            if (c != null) onPicked(c)
                        }
                    }
                }
            }
        }
    ) {
        val p = pos
        if (p != null && live != null) {
            Canvas(Modifier.fillMaxSize()) {
                val center = Offset(p.x, (p.y - 90.dp.toPx()).coerceAtLeast(40.dp.toPx()))
                drawCircle(Color.Black.copy(alpha = 0.5f), 34.dp.toPx(), center)
                drawCircle(Color(live), 30.dp.toPx(), center)
                drawCircle(Color.White, 30.dp.toPx(), center, style = Stroke(3.dp.toPx()))
                drawCircle(Color.White, 6.dp.toPx(), p, style = Stroke(2.dp.toPx()))
            }
        }
        Row(
            Modifier.align(Alignment.TopCenter).padding(top = 12.dp).clip(RoundedCornerShape(14.dp))
                .background(Color(0xE60B0B10)).padding(start = 16.dp, end = 6.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(if (snap == null) "Getting the picture ready..." else "Touch the picture to pick a color", color = Color.White, fontSize = 13.sp)
            Box(
                Modifier.padding(start = 10.dp).size(40.dp).clip(CircleShape).clickable(onClick = onCancel),
                contentAlignment = Alignment.Center
            ) { Icon(Icons.Filled.Close, "Cancel", tint = Color.White, modifier = Modifier.size(18.dp)) }
        }
    }
}
