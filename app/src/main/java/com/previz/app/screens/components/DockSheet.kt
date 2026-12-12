package com.previz.app.screens.components

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.layout
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.layout.positionInRoot
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.previz.app.ui.theme.PillBase
import com.previz.app.ui.theme.Surface3
import com.previz.app.ui.theme.panelSurface

val DockBottomClear = 144.dp
val DockEndClear = 76.dp

@Composable
fun DockClose(onClick: () -> Unit, size: Dp = 44.dp) {
    Box(
        Modifier.size(size).clip(RoundedCornerShape(8.dp)).background(Surface3).clickable(onClick = onClick),
        contentAlignment = Alignment.Center
    ) { Icon(Icons.Filled.Close, "Close", tint = Color.White, modifier = Modifier.size(size * 0.5f)) }
}

@Composable
fun DockHeader(title: String, onClose: () -> Unit, big: Boolean, actions: @Composable RowScope.() -> Unit = {}, closeSize: Dp? = null, compact: Boolean = false) {
    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        Text(
            title, fontSize = if (compact) 16.sp else if (big) 24.sp else 20.sp, fontWeight = FontWeight.Bold, color = Color.White,
            maxLines = 1, modifier = Modifier.weight(1f)
        )
        actions()
        DockClose(onClose, closeSize ?: if (big) 44.dp else 40.dp)
    }
}

@Composable
fun DockSheet(
    title: String,
    onClose: () -> Unit,
    modifier: Modifier = Modifier,
    dim: Boolean = true,
    half: Boolean = false,
    corner: Boolean = false,
    fit: Boolean = false,
    /** Wide Animatic layout: the card opens on the Layers button in the top-right pill, so its close X lands on that button. */
    onRail: Boolean = false,
    onBack: () -> Unit = onClose,
    /** Tool-card look: the same 16sp title the Shapes and more card uses. */
    compact: Boolean = false,
    actions: @Composable RowScope.() -> Unit = {},
    content: @Composable ColumnScope.() -> Unit
) {
    BackHandler(onBack = onBack)
    Box(Modifier.fillMaxSize()) {
        if (dim) {
            Box(
                Modifier.fillMaxSize().background(Color(0x99000000))
                    .clickable(interactionSource = remember { MutableInteractionSource() }, indication = null, onClick = onClose)
            )
        }
        BoxWithConstraints(Modifier.fillMaxSize()) {
            val narrow = maxWidth < 600.dp
            // There is no big full-height side panel any more: every sheet is a compact card that wraps its content.
            // Layers (corner) and Shot and camera (half) keep their own phone spots; everything else opens like Settings.
            val cornerPhone = corner && narrow
            val halfPhone = half && narrow && !corner
            val panelModifier = if (cornerPhone) {
                // opens exactly where the Layers button sits (top 92dp, end 12dp), so its close X lands on that same spot
                Modifier.align(Alignment.TopEnd).padding(top = 62.dp, end = 12.dp)
                    .width((maxWidth * 0.6f).coerceAtLeast(240.dp)).heightIn(max = (maxHeight - 62.dp - 16.dp) * 0.62f)
            } else if (corner && onRail) {
                // landscape: the Layers button is the third button of the top-right pill, one 44dp slot left of the Menu button
                // (which sits at top 8dp, end 12dp), so the 44dp close X opens exactly on it
                val w = if (maxWidth * 0.92f < 380.dp) maxWidth * 0.92f else 380.dp
                Modifier.align(Alignment.TopEnd).padding(top = 8.dp, end = 56.dp).width(w)
                    .heightIn(max = (maxHeight - 8.dp - 16.dp).coerceAtLeast(200.dp))
            } else if (halfPhone) {
                Modifier.align(Alignment.BottomCenter).padding(horizontal = 8.dp).fillMaxWidth().height(maxHeight * 0.58f)
            } else {
                // opens on the top-right Menu button that opened it (top 8dp, end 12dp), so the close X lands exactly on that button
                val w = if (maxWidth * 0.92f < 380.dp) maxWidth * 0.92f else 380.dp
                Modifier.align(Alignment.TopEnd).padding(top = 8.dp, end = 12.dp).width(w)
                    .heightIn(max = (maxHeight - 8.dp - 16.dp).coerceAtLeast(200.dp))
            }
            val anchored = !halfPhone
            Column(
                modifier.then(panelModifier).panelSurface(RoundedCornerShape(14.dp), base = PillBase)
                    .then(if (anchored) Modifier.padding(start = 12.dp, bottom = 12.dp) else Modifier.padding(16.dp))
                    .clickable(interactionSource = remember { MutableInteractionSource() }, indication = null) { }
            ) {
                DockHeader(title, onClose, false, actions, closeSize = if (anchored) 44.dp else null, compact = compact)
                Column(Modifier.weight(1f, fill = halfPhone).fillMaxWidth().padding(top = 8.dp, end = if (anchored) 12.dp else 0.dp)) { content() }
            }
        }
    }
}


/** Where each tool button on the left rail sits on screen (root coordinates), keyed by its label. Filled in by the rail itself. */
object ToolAnchors {
    val bounds = androidx.compose.runtime.mutableStateMapOf<String, androidx.compose.ui.geometry.Rect>()
}

/**
 * Places a card beside the rail button it belongs to: its top lines up with that button (a little above, to take in the
 * title row), and it is kept fully on screen. With no known button it is centred as before. [rootTop] is the y of the
 * container this card sits in, in root coordinates.
 */
fun Modifier.besideTool(label: String?, rootTop: Float): Modifier = this.layout { measurable, constraints ->
    val p = measurable.measure(constraints.copy(minHeight = 0))
    val h = if (constraints.hasBoundedHeight) constraints.maxHeight else p.height
    val room = (h - p.height).coerceAtLeast(0)
    val anchor = label?.let { ToolAnchors.bounds[it] }
    val y = if (anchor == null) room / 2 else ((anchor.top - rootTop).toInt() - 10.dp.roundToPx()).coerceIn(0, room)
    layout(p.width, h) { p.place(0, y) }
}

@Composable
fun DockSlot(bottomClear: Dp, endClear: Dp, topClear: Dp? = null, besideToolbar: Boolean = false, anchor: String? = null, content: @Composable () -> Unit) {
    var rootTop by remember { androidx.compose.runtime.mutableFloatStateOf(0f) }
    BoxWithConstraints(Modifier.fillMaxSize().onGloballyPositioned { rootTop = it.positionInRoot().y }) {
        if (maxWidth >= 600.dp) {
            val w = if (maxWidth * 0.45f < 380.dp) maxWidth * 0.45f else 380.dp
            if (besideToolbar) {
                // wide Animatic layout: the tool card opens right beside the tool rail, where the color picker opens
                Box(Modifier.align(Alignment.TopStart).padding(start = 84.dp).besideTool(anchor, rootTop).width(w)) { content() }
            } else Column(
                Modifier.align(Alignment.BottomEnd).padding(end = endClear, bottom = 12.dp, top = 64.dp).width(w).fillMaxHeight(),
                verticalArrangement = Arrangement.Bottom
            ) { content() }
        } else {
            if (topClear != null) {
                // phone: the panel drops down just under the top tool bar, and leaves the right edge for the Layers button
                // sits right under the top bar, tucked against the Layers button, and no wider than it needs to be
                // the card hangs under the tool-bar button it belongs to, like the tablet puts it beside its rail button
                if (besideToolbar) Box(phoneDockPlaceUnder(anchor, ToolCardWidth)) { content() }
                else Box(
                    Modifier.align(Alignment.TopEnd)
                        .padding(start = 12.dp, end = (endClear - 12.dp).coerceAtLeast(0.dp), top = (topClear - 22.dp).coerceAtLeast(0.dp))
                        .widthIn(max = 360.dp).fillMaxWidth()
                ) { content() }
            } else {
                Box(Modifier.align(Alignment.BottomCenter).padding(start = 8.dp, end = 8.dp, bottom = bottomClear).fillMaxWidth()) { content() }
            }
        }
    }
}

/**
 * Where the docked tool cards (Fill, Lasso and so on) sit on a phone: just under the top tool bar, tucked against the
 * Layers button. The color picker and the More tools card use this too so all of them open in the exact same spot.
 */
fun BoxScope.phoneDockPlace(): Modifier =
    Modifier.align(Alignment.TopEnd)
        .padding(start = 12.dp, end = (DockEndClear - 12.dp).coerceAtLeast(0.dp), top = (84.dp - 22.dp).coerceAtLeast(0.dp))
        .widthIn(max = 360.dp).fillMaxWidth()


/**
 * Phone version of "beside its tool": the card hangs just under the top tool bar button it belongs to, centred on that
 * button, kept 12dp from the left edge and clear of the Layers button on the right. A tool that has no button of its own
 * (the ones opened from the grid) hangs under the More tools button; with no known button it falls back to the plain dock spot.
 */
@Composable
fun BoxScope.phoneDockPlaceUnder(label: String?, cardWidth: Dp): Modifier {
    val cfg = androidx.compose.ui.platform.LocalConfiguration.current
    val density = androidx.compose.ui.platform.LocalDensity.current
    val anchor = (label?.let { ToolAnchors.bounds[it] }) ?: ToolAnchors.bounds["More tools"]
    if (anchor == null) return phoneDockPlace()
    val screenW = cfg.screenWidthDp.dp
    val maxW = screenW - 12.dp - (DockEndClear - 12.dp).coerceAtLeast(0.dp)
    val w = if (cardWidth < maxW) cardWidth else maxW
    val centre = with(density) { anchor.center.x.toDp() }
    val left = (centre - w / 2).coerceIn(12.dp, (screenW - DockEndClear - w).coerceAtLeast(12.dp))
    return Modifier.align(Alignment.TopStart).padding(start = left, top = (84.dp - 22.dp)).width(w)
}
