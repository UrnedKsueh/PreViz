package com.previz.app.screens.components

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.gestures.awaitEachGesture
import androidx.compose.foundation.gestures.awaitFirstDown
import androidx.compose.foundation.gestures.waitForUpOrCancellation
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.Stable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.hapticfeedback.HapticFeedback
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.input.pointer.PointerEventPass
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.IntRect
import androidx.compose.ui.unit.IntSize
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Popup
import androidx.compose.ui.window.PopupPositionProvider
import androidx.compose.ui.window.PopupProperties
import kotlinx.coroutines.delay

/**
 * Hold-to-name for icon buttons. Press and hold an icon and its name pops up above it; let go and it fades away.
 * A hold only shows the name: the button's own action does not run when you release after a hold. A normal tap still runs its
 * action and also flashes the name for a moment, so you can see which tool you just picked.
 */
@Stable
class HoldLabelState(val haptic: HapticFeedback) {
    var shown by mutableStateOf(false)
    /** Goes up by one on every quick tap; the popup flashes the name each time it changes. */
    var tapTick by mutableStateOf(0)
}

/** How long the name stays after a tap. */
private const val TapFlashMs = 1000L

@Composable
fun rememberHoldLabel(): HoldLabelState {
    val haptic = LocalHapticFeedback.current
    return remember { HoldLabelState(haptic) }
}

/** Watches the touch on the first pass without taking it, so taps, ripples and scrolling still work until the hold is reached. */
fun Modifier.holdLabel(state: HoldLabelState): Modifier = pointerInput(state) {
    awaitEachGesture {
        val down = awaitFirstDown(requireUnconsumed = false, pass = PointerEventPass.Initial)
        var ended = false
        withTimeoutOrNull(viewConfiguration.longPressTimeoutMillis) {
            val up = waitForUpOrCancellation(PointerEventPass.Initial)
            ended = true
            // a quick tap that stayed put (not a drag or a slider) flashes the name
            if (up != null && (up.position - down.position).getDistance() < viewConfiguration.touchSlop) state.tapTick++
        }
        if (!ended) {
            state.shown = true
            state.haptic.performHapticFeedback(HapticFeedbackType.LongPress)
            try {
                while (true) {
                    val event = awaitPointerEvent(PointerEventPass.Initial)
                    // taking the touch makes the button treat the release as a cancel, so holding never fires the action
                    event.changes.forEach { it.consume() }
                    if (event.changes.none { it.pressed }) break
                }
            } finally {
                state.shown = false
            }
        }
    }
}

private object AboveAnchor : PopupPositionProvider {
    override fun calculatePosition(anchorBounds: IntRect, windowSize: IntSize, layoutDirection: LayoutDirection, popupContentSize: IntSize): IntOffset {
        val edge = 8
        val gap = 10
        val x = (anchorBounds.center.x - popupContentSize.width / 2)
            .coerceIn(edge, (windowSize.width - popupContentSize.width - edge).coerceAtLeast(edge))
        val above = anchorBounds.top - popupContentSize.height - gap
        // above the icon so the finger never covers it; below only when there is no room at the top of the screen
        val y = if (above >= edge) above else anchorBounds.bottom + gap
        return IntOffset(x, y)
    }
}

/** The name bubble. Put it inside the button's content; it draws while the button is held, and for a second after a tap. */
@Composable
fun HoldLabelPopup(state: HoldLabelState, text: String) {
    var flashing by remember { mutableStateOf(false) }
    LaunchedEffect(state.tapTick) {
        if (state.tapTick > 0) {
            flashing = true
            delay(TapFlashMs)
            flashing = false
        }
    }
    if (!state.shown && !flashing) return
    Popup(popupPositionProvider = AboveAnchor, properties = PopupProperties(focusable = false, clippingEnabled = false)) {
        val t = remember { Animatable(0f) }
        LaunchedEffect(Unit) { t.animateTo(1f, tween(120)) }
        val shape = RoundedCornerShape(12.dp)
        Box(
            Modifier.alpha(t.value).graphicsLayer { translationY = (1f - t.value) * 6.dp.toPx() }
                .clip(shape).background(Color(0xFF1B1B22)).border(1.dp, Color(0xFF3A3A46), shape)
                .padding(horizontal = 12.dp, vertical = 7.dp)
        ) {
            Text(text, fontSize = 13.sp, fontWeight = FontWeight.Medium, color = Color.White, maxLines = 1, softWrap = false)
        }
    }
}

/** A [Box] that names itself when held. Use it for any icon-only button: pass the same words as the content description. */
@Composable
fun HoldBox(
    label: String,
    modifier: Modifier = Modifier,
    contentAlignment: Alignment = Alignment.TopStart,
    content: @Composable BoxScope.() -> Unit
) {
    val hold = rememberHoldLabel()
    Box(modifier.holdLabel(hold), contentAlignment = contentAlignment) {
        content()
        HoldLabelPopup(hold, label)
    }
}
