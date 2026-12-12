package com.previz.app.screens.components

import androidx.compose.runtime.mutableStateOf
import androidx.compose.foundation.gestures.awaitEachGesture
import androidx.compose.foundation.gestures.awaitFirstDown
import androidx.compose.foundation.layout.offset
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.saveable.listSaver
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.input.pointer.PointerEventPass
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.input.pointer.positionChange
import androidx.compose.ui.unit.IntOffset
import kotlinx.coroutines.withTimeoutOrNull
import kotlin.math.roundToInt

class MoveState(x: Float = 0f, y: Float = 0f) {
    var x by mutableFloatStateOf(x)
    var y by mutableFloatStateOf(y)

    /** True while the bar or card is being held and dragged, so the editor can show a "Floating" indicator. */
    var dragging by androidx.compose.runtime.mutableStateOf(false)

    fun reset() {
        x = 0f
        y = 0f
    }
}





@Composable
fun rememberMove(): MoveState = rememberSaveable(
    saver = listSaver(save = { listOf(it.x, it.y) }, restore = { MoveState(it[0], it[1]) })
) { MoveState() }

fun Modifier.moved(s: MoveState): Modifier = offset { IntOffset(s.x.roundToInt(), s.y.roundToInt()) }

fun Modifier.holdToMove(s: MoveState): Modifier = pointerInput(s) {
    awaitEachGesture {
        val down = awaitFirstDown(requireUnconsumed = false, pass = PointerEventPass.Initial)
        val slop = viewConfiguration.touchSlop
        var travelled = Offset.Zero
        var cancelled = false
        val finished = withTimeoutOrNull(viewConfiguration.longPressTimeoutMillis) {
            while (!cancelled) {
                val ev = awaitPointerEvent(PointerEventPass.Initial)
                val c = ev.changes.firstOrNull { it.id == down.id }
                if (c == null || !c.pressed) {
                    cancelled = true
                } else {
                    travelled += c.positionChange()
                    if (travelled.getDistance() > slop) cancelled = true
                }
            }
            true
        }
        if (finished == null) {
            s.dragging = true
            try {
                while (true) {
                    val ev = awaitPointerEvent(PointerEventPass.Initial)
                    val c = ev.changes.firstOrNull { it.id == down.id } ?: break
                    val d = c.positionChange()
                    s.x += d.x
                    s.y += d.y
                    c.consume()
                    if (!c.pressed) break
                }
            } finally {
                s.dragging = false
            }
        }
    }
}


val ToolbarTools = listOf(
    "share" to "Share and export",
    "filters" to "Filters",
    "plus" to "More tools",
    "import" to "Import image",
    "fill" to "Fill",
    "guides" to "Perspective grid",
    "transform" to "Transform",
    "selection" to "Selection",
    "move" to "Move area",
    "lasso" to "Lasso fill and erase",
    "smudge" to "Smudge",
    "camera" to "Camera and shot"
)

