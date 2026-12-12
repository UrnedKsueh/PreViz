package com.previz.app.screens.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.gestures.detectTransformGestures
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.inset
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.drawText
import androidx.compose.ui.text.rememberTextMeasurer
import androidx.compose.ui.unit.IntSize
import androidx.compose.ui.unit.sp
import kotlin.math.min
import com.previz.app.datamodel.CamBox
import com.previz.app.helper.DrawEngine
import com.previz.app.datamodel.Layer

private fun DrawScope.camRect(b: CamBox, aspect: Float): Pair<Offset, Size> {
    val bw = b.scale * size.width
    val bh = bw / aspect
    return Offset(b.cx * size.width - bw / 2f, b.cy * size.height - bh / 2f) to Size(bw, bh)
}

@Composable
fun LayoutCanvas(
    engine: DrawEngine,
    layers: List<Layer>,
    aspect: Float,
    start: CamBox,
    end: CamBox,
    editing: Int,
    live: CamBox?,
    onBox: (Int, CamBox) -> Unit,
    onLive: (CamBox) -> Unit,
    modifier: Modifier = Modifier
) {
    var viewSize by remember { mutableStateOf(IntSize(1, 1)) }
    val measurer = rememberTextMeasurer()
    val startNow by rememberUpdatedState(start)
    val endNow by rememberUpdatedState(end)
    val liveNow by rememberUpdatedState(live)
    val editingNow by rememberUpdatedState(editing)
    val vw = viewSize.width.toFloat()
    val vh = viewSize.height.toFloat()
    val cw = min(vw, vh * aspect) * 0.97f
    val ch = cw / aspect
    Box(
        modifier
            .clipToBounds()
            .onSizeChanged { viewSize = it }
            .pointerInput(Unit) {
                detectTransformGestures { _, pan, zoom, _ ->
                    val l = liveNow
                    val cur = l ?: if (editingNow == 0) startNow else endNow
                    val nb = CamBox(
                        (cur.cx + pan.x / cw).coerceIn(0f, 1f),
                        (cur.cy + pan.y / ch).coerceIn(0f, 1f),
                        (cur.scale * zoom).coerceIn(0.15f, 1f)
                    )
                    if (l != null) onLive(nb) else onBox(editingNow, nb)
                }
            }
    ) {
        Canvas(Modifier.fillMaxSize()) {
            val left = (size.width - cw) / 2f
            val top = (size.height - ch) / 2f
            inset(left, top, size.width - left - cw, size.height - top - ch) {
                drawLayerStack(engine, layers, "", 1f, false)
                val (sp, ss) = camRect(start, aspect)
                val (ep, es) = camRect(end, aspect)
                val green = Color(0xFF3DDC84)
                val red = Color(0xFFFF4D4D)
                if (live == null) {
                    drawRect(green.copy(alpha = 0.12f), sp, ss)
                    drawRect(green, sp, ss, style = Stroke(if (editing == 0) 4f else 2f))
                    drawRect(red.copy(alpha = 0.12f), ep, es)
                    drawRect(red, ep, es, style = Stroke(if (editing == 1) 4f else 2f))
                    drawLine(Color.White, sp + Offset(ss.width / 2f, ss.height / 2f), ep + Offset(es.width / 2f, es.height / 2f), 2f)
                    val t1 = measurer.measure("START", TextStyle(color = green, fontSize = 11.sp))
                    drawText(t1, topLeft = sp + Offset(6f, 4f))
                    val t2 = measurer.measure("END", TextStyle(color = red, fontSize = 11.sp))
                    drawText(t2, topLeft = ep + Offset(6f, 4f))
                } else {
                    val (lp, ls) = camRect(live, aspect)
                    drawRect(red, lp, ls, style = Stroke(5f))
                    val t = measurer.measure("REC", TextStyle(color = red, fontSize = 12.sp))
                    drawText(t, topLeft = lp + Offset(8f, 6f))
                }
            }
        }
    }
}
