package com.previz.app.screens.components

import android.graphics.Bitmap
import android.graphics.Canvas as AndroidCanvas
import android.graphics.Paint as AndroidPaint
import androidx.compose.foundation.Image
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.gestures.awaitEachGesture
import androidx.compose.foundation.gestures.awaitFirstDown
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Undo
import androidx.compose.material.icons.filled.*
import androidx.compose.material.icons.filled.Category
import androidx.compose.material.icons.filled.Collections
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Explore
import androidx.compose.material.icons.filled.Flip
import androidx.compose.material.icons.filled.FormatColorFill
import androidx.compose.material.icons.filled.Gradient
import androidx.compose.material.icons.filled.Grid4x4
import androidx.compose.material.icons.filled.Lightbulb
import androidx.compose.material.icons.filled.PhotoLibrary
import androidx.compose.material.icons.filled.TextFields
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TextField
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.unit.dp
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.sp
import kotlin.math.roundToInt
import com.previz.app.ui.theme.Blue
import com.previz.app.helper.DrawEngine
import com.previz.app.helper.DrawSession
import com.previz.app.screens.EraserIcon
import com.previz.app.helper.FilterSpec
import com.previz.app.helper.Filters
import com.previz.app.datamodel.Layer
import com.previz.app.ui.theme.Muted
import com.previz.app.ui.theme.PillBase
import com.previz.app.ui.theme.Surface3
import com.previz.app.ui.theme.mono
import com.previz.app.ui.theme.panelSurface



/** One width for every tool card (Shapes and more, Filters, Selection, Fill, Lasso, Shape, Gradient, Guidelines, Symmetry, Light table...). */
val ToolCardWidth = 280.dp

@Composable
fun FloatingCard(
    title: String,
    onClose: () -> Unit,
    modifier: Modifier = Modifier,
    actions: @Composable RowScope.() -> Unit = {},
    /** A card whose content scrolls by itself (a grid, say) turns the card's own scrolling off. */
    scroll: Boolean = true,
    maxHeight: Dp = 300.dp,
    /** Give a card a MoveState and its title row becomes a handle: drag it to move the card (see [FloatingWindow]). */
    dragState: MoveState? = null,
    /** When set, a Back arrow shows at the left of the title (a tool opened from Shapes and more goes back to that list). */
    onBack: (() -> Unit)? = null,
    content: @Composable ColumnScope.() -> Unit
) {
    val shape = RoundedCornerShape(14.dp)
    // compact card: smaller title row and tighter spacing so it takes less of the canvas
    Column(
        modifier
            .fillMaxWidth()
            .heightIn(max = maxHeight)
            .panelSurface(shape, base = PillBase)
            .pointerInput(Unit) { detectTapGestures { } }
            .padding(start = 12.dp, end = 12.dp, top = 8.dp, bottom = 10.dp)
    ) {
        Row(
            Modifier.then(
                if (dragState == null) Modifier else Modifier.pointerInput(dragState) {
                    detectDragGestures(
                        onDragStart = { dragState.dragging = true },
                        onDragEnd = { dragState.dragging = false },
                        onDragCancel = { dragState.dragging = false }
                    ) { ch, d ->
                        ch.consume()
                        dragState.x += d.x
                        dragState.y += d.y
                    }
                }
            ),
            verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            if (onBack != null) {
                Box(
                    Modifier.size(34.dp).clip(RoundedCornerShape(8.dp)).background(Surface3).clickable(onClick = onBack),
                    contentAlignment = Alignment.Center
                ) { Icon(Icons.AutoMirrored.Filled.ArrowBack, "Back", tint = Color.White, modifier = Modifier.size(18.dp)) }
            }
            Text(title, fontSize = 16.sp, fontWeight = androidx.compose.ui.text.font.FontWeight.Bold, color = Color.White, maxLines = 1, modifier = Modifier.weight(1f))
            actions()
        }
        Spacer(Modifier.height(6.dp))
        Column(
            Modifier.weight(1f, fill = false).then(if (scroll) Modifier.verticalScroll(rememberScrollState()) else Modifier),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) { content() }
    }
}

@Composable
private fun ChipRow(content: @Composable () -> Unit) {
    Row(
        Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()).padding(vertical = 3.dp),
        horizontalArrangement = Arrangement.spacedBy(5.dp)
    ) { content() }
}

@Composable
private fun Hint(text: String) {
    Text(text, fontSize = 12.sp, lineHeight = 17.sp, color = Muted)
}


// ---- list look shared by the tool cards (the same look as the Shapes and more card) ----

/** A rounded block whose rows are separated by hairlines. */
@Composable
fun ListGroup(content: @Composable ColumnScope.() -> Unit) {
    Column(Modifier.fillMaxWidth().clip(RoundedCornerShape(10.dp)).background(Surface3)) { content() }
}

@Composable
fun ListDivider() {
    Box(Modifier.fillMaxWidth().height(1.dp).background(Color.White.copy(alpha = 0.06f)))
}

/** One compact 38dp row: a leading icon, a label and, when [on], a highlight. */
@Composable
fun ListRow(label: String, on: Boolean = false, hint: String? = null, chevron: Boolean = false, leading: @Composable () -> Unit, onClick: () -> Unit) {
    Row(
        Modifier.fillMaxWidth().height(38.dp)
            .background(if (on) Blue.copy(alpha = 0.28f) else Color.Transparent)
            .clickable(role = androidx.compose.ui.semantics.Role.Button, onClickLabel = label, onClick = onClick)
            .padding(horizontal = 12.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        leading()
        Text(label, fontSize = 13.sp, color = if (on) Color.White else Color(0xFFD6D6DE), fontWeight = if (on) FontWeight.Bold else FontWeight.Normal, maxLines = 1, modifier = Modifier.weight(1f))
        if (hint != null) Text(hint, fontSize = 12.sp, color = Muted, maxLines = 1)
        if (on) Icon(Icons.Filled.Check, null, tint = Color.White, modifier = Modifier.size(16.dp))
        if (chevron) Icon(Icons.Filled.ChevronRight, null, tint = Muted, modifier = Modifier.size(18.dp))
    }
}

@Composable
fun IconLead(icon: ImageVector, rotate: Float = 0f) {
    Icon(icon, null, tint = Color.White, modifier = Modifier.size(20.dp).graphicsLayer { rotationZ = rotate })
}

class ListOpt(val icon: ImageVector, val label: String, val rotate: Float = 0f)

/** Exclusive choices, one row each. */
@Composable
private fun ChoiceList(items: List<ListOpt>, selected: Int, onSelect: (Int) -> Unit) {
    ListGroup {
        items.forEachIndexed { i, o ->
            if (i > 0) ListDivider()
            ListRow(o.label, on = i == selected, leading = { IconLead(o.icon, o.rotate) }) { onSelect(i) }
        }
    }
}

/** Plain actions, one row each. */
@Composable
private fun ActionList(items: List<Triple<ImageVector, String, () -> Unit>>) {
    ListGroup {
        items.forEachIndexed { i, (icon, label, act) ->
            if (i > 0) ListDivider()
            ListRow(label, leading = { IconLead(icon) }, onClick = act)
        }
    }
}

@Composable
private fun ListSwitch(label: String, checked: Boolean, onChange: (Boolean) -> Unit) {
    Row(
        Modifier.fillMaxWidth().height(38.dp).padding(start = 12.dp, end = 6.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(label, fontSize = 13.sp, color = Color(0xFFD6D6DE), maxLines = 1, modifier = Modifier.weight(1f))
        androidx.compose.material3.Switch(
            checked = checked, onCheckedChange = onChange, colors = appSwitchColors(),
            modifier = Modifier.graphicsLayer { scaleX = 0.8f; scaleY = 0.8f }
        )
    }
}

@Composable
private fun ListSliderBox(content: @Composable () -> Unit) {
    ListGroup { Box(Modifier.padding(horizontal = 12.dp, vertical = 6.dp)) { content() } }
}

private class PlusItem(val id: String, val label: String, val icon: ImageVector)

private val plusItems = listOf(
    PlusItem("shape", "Shape tool", Icons.Filled.Category),
    PlusItem("gradient", "Gradient tool", Icons.Filled.Gradient),
    PlusItem("symmetry", "Symmetry tool", Icons.Filled.Flip),
    PlusItem("grid", "Guidelines", Icons.Filled.Grid4x4),
    PlusItem("text", "Text tool", Icons.Filled.TextFields),
    PlusItem("assets", "Assets", Icons.Filled.Collections),
    PlusItem("reference", "Reference", Icons.Filled.PhotoLibrary),
    PlusItem("navigator", "Navigator", Icons.Filled.Explore),
    PlusItem("light", "Light table", Icons.Filled.Lightbulb)
)

class ActionTile(val icon: ImageVector, val label: String, val danger: Boolean = false, val badge: String? = null, val on: Boolean = false, val onClick: () -> Unit)

/** Actions as rounded tiles, [columns] to a row: icon on top, a short name underneath. */
@Composable
fun ActionTiles(items: List<ActionTile>, columns: Int = 3) {
    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        items.chunked(columns).forEach { rowItems ->
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                rowItems.forEach { item ->
                    val tint = if (item.danger) Color(0xFFFF6B6B) else Color.White
                    Column(
                        Modifier.weight(1f).height(84.dp).clip(RoundedCornerShape(10.dp))
                            .background(if (item.danger) Color(0xFF3A1D22) else Surface3)
                            .clickable(onClick = item.onClick).padding(horizontal = 6.dp, vertical = 10.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.Center
                    ) {
                        Icon(item.icon, null, tint = tint, modifier = Modifier.size(26.dp))
                        Text(
                            item.label, fontSize = 12.sp, color = if (item.danger) tint else Color(0xFFD6D6DE), lineHeight = 14.sp,
                            textAlign = androidx.compose.ui.text.style.TextAlign.Center, maxLines = 2,
                            modifier = Modifier.padding(top = 6.dp)
                        )
                    }
                }
                repeat(columns - rowItems.size) { Spacer(Modifier.weight(1f)) }
            }
        }
    }
}

@Composable
fun PlusMenu(onPick: (String) -> Unit, onClose: () -> Unit, modifier: Modifier = Modifier, onBack: (() -> Unit)? = null) {
    // same 280dp width as the Filters card; every tool is one compact row in a single vertical list
    FloatingCard("Shapes and more", onClose, modifier.width(ToolCardWidth), onBack = onBack) {
        val shape = RoundedCornerShape(10.dp)
        Column(Modifier.fillMaxWidth().clip(shape).background(Surface3)) {
            plusItems.forEachIndexed { i, item ->
                if (i > 0) Box(Modifier.fillMaxWidth().height(1.dp).background(Color.White.copy(alpha = 0.06f)))
                Row(
                    Modifier.fillMaxWidth().height(40.dp)
                        .clickable(role = androidx.compose.ui.semantics.Role.Button, onClickLabel = item.label) { onPick(item.id) }
                        .padding(horizontal = 12.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Icon(item.icon, null, tint = Color.White, modifier = Modifier.size(20.dp))
                    Text(item.label, fontSize = 13.sp, color = Color(0xFFD6D6DE), maxLines = 1)
                }
            }
        }
    }
}

private fun filterIcon(id: String): ImageVector = when (id) {
    "gauss" -> Icons.Filled.BlurOn
    "motion" -> Icons.Filled.BlurLinear
    "sharpen" -> Icons.Filled.Details
    "noise" -> Icons.Filled.Grain
    "bw" -> Icons.Filled.Contrast
    "sepia" -> Icons.Filled.FilterVintage
    "coolwarm" -> Icons.Filled.Thermostat
    "edge" -> Icons.Filled.BorderOuter
    "bloom" -> Icons.Filled.Flare
    else -> Icons.Filled.InvertColors
}

@Composable
fun FiltersPanel(busy: Boolean, hasSelection: Boolean, onApply: (FilterSpec, Float, Float) -> Unit, onClose: () -> Unit, modifier: Modifier = Modifier, onBack: (() -> Unit)? = null) {
    var picked by remember { mutableStateOf<FilterSpec?>(null) }
    var a by remember { mutableFloatStateOf(0f) }
    var b by remember { mutableFloatStateOf(0f) }
    val spec = picked
    // The Apply tick lives in the title row, always in the same place for every filter. The picked filter's own
    // sliders open right under its row, so the setting sits next to the filter it belongs to.
    FloatingCard(
        "Filters", onClose, modifier.width(ToolCardWidth), maxHeight = 400.dp, onBack = onBack,
        actions = {
            Box(
                Modifier.size(width = 56.dp, height = 34.dp).clip(RoundedCornerShape(10.dp))
                    .background(if (spec != null) Blue else Blue.copy(alpha = 0.3f))
                    .clickable(enabled = spec != null && !busy) { if (spec != null) onApply(spec, a, b) },
                contentAlignment = Alignment.Center
            ) {
                if (busy) CircularProgressIndicator(Modifier.size(18.dp), strokeWidth = 2.dp, color = Color.White)
                else Icon(
                    Icons.Filled.Check, if (spec != null) "Apply ${spec.label}" else "Pick a filter first",
                    tint = Color.White.copy(alpha = if (spec != null) 1f else 0.5f), modifier = Modifier.size(22.dp)
                )
            }
        }
    ) {
        Hint(if (hasSelection) "Selected area only" else "Whole layer")
        val all = Filters.all
        val at = all.indexOfFirst { it.id == spec?.id }
        // rows up to and including the picked one, then its sliders, then the rest
        val firstCount = if (at >= 0) at + 1 else all.size
        @Composable
        fun rows(range: IntRange) {
            ListGroup {
                range.forEachIndexed { n, i ->
                    val f = all[i]
                    if (n > 0) ListDivider()
                    ListRow(f.label, on = i == at, leading = { IconLead(filterIcon(f.id)) }) { picked = f; a = f.def; b = f.def2 }
                }
            }
        }
        rows(0 until firstCount)
        if (spec != null) {
            if (spec.param != null) ListSliderBox { MiniSlider("${spec.param}: ${"%.1f".format(a)}", a, spec.min..spec.max) { a = it } }
            if (spec.param2 != null) ListSliderBox { MiniSlider("${spec.param2}: ${b.roundToInt()}\u00B0", b, spec.min2..spec.max2) { b = it } }
            if (firstCount < all.size) rows(firstCount until all.size)
        }
    }
}

@Composable
fun SelectionPanel(session: DrawSession, onClose: () -> Unit, modifier: Modifier = Modifier, onBack: (() -> Unit)? = null) {
    val engine = session.engine
    FloatingCard("Selection", onClose, modifier.width(ToolCardWidth), maxHeight = 360.dp, onBack = onBack) {
        ChoiceList(
            listOf(
                ListOpt(Icons.Filled.AutoFixHigh, "Wand"), ListOpt(Icons.Filled.Gesture, "Lasso"), ListOpt(Icons.Filled.Timeline, "Polygon"),
                ListOpt(Icons.Filled.CropSquare, "Rectangle"), ListOpt(Icons.Filled.RadioButtonUnchecked, "Ellipse"), ListOpt(Icons.Filled.Layers, "Layer")
            ),
            session.selMode
        ) { i ->
            session.selMode = i
            if (i != 2) session.polyPts.clear()
        }
        ChoiceList(
            listOf(ListOpt(Icons.Filled.Crop, "New selection"), ListOpt(Icons.Filled.Add, "Add to selection"), ListOpt(Icons.Filled.Remove, "Subtract")),
            session.selOp
        ) { session.selOp = it }
        ActionList(
            listOf(
                Triple(Icons.Filled.SelectAll, "Select all", { engine.selectAll() }),
                Triple(Icons.Filled.InvertColors, "Invert selection", { engine.invertSelection() }),
                Triple(Icons.Filled.Deselect, "Clear selection", { session.polyPts.clear(); engine.clearSelection() })
            )
        )
        if (session.selMode == 0) ListSliderBox { MiniSlider("Wand tolerance: ${session.wandTol}", session.wandTol.toFloat(), 0f..200f) { session.wandTol = it.roundToInt() } }
        if (session.selMode == 2) {
            ActionList(
                listOf(
                    Triple(Icons.Filled.Check, "Close shape", { closePolygon(session) }),
                    Triple(Icons.AutoMirrored.Filled.Undo, "Undo point", { if (session.polyPts.isNotEmpty()) session.polyPts.removeAt(session.polyPts.size - 1) })
                )
            )
        }
        Hint(
            when (session.selMode) {
                0 -> "Tap an area to select similar colours."
                1 -> "Draw around what you want to select."
                2 -> "Tap to place corners, then tap the first point or Close shape."
                3 -> "Drag out a rectangle."
                4 -> "Drag out an ellipse."
                else -> "Tap to select everything on the active layer."
            }
        )
        if (engine.selection != null) Hint("Selection active: drawing, fills and filters stay inside it.")
    }
}

@Composable
fun FillPanel(session: DrawSession, onClose: () -> Unit, modifier: Modifier = Modifier, onBack: (() -> Unit)? = null) {
    FloatingCard("Fill", onClose, modifier.width(ToolCardWidth), maxHeight = 260.dp, onBack = onBack) {
        // the layer switch on top, then three horizontal pill sliders stacked, each with its name written inside the track
        Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
            Text("Layer only", fontSize = 12.sp, lineHeight = 14.sp, color = Color(0xFFD6D6DE), modifier = Modifier.weight(1f))
            androidx.compose.material3.Switch(
                checked = session.fillLayerOnly, onCheckedChange = { session.fillLayerOnly = it }, colors = appSwitchColors(),
                modifier = Modifier.graphicsLayer { scaleX = 0.75f; scaleY = 0.75f }
            )
        }
        HPillSlider(session.fillTol / 200f, { session.fillTol = (it * 200f).roundToInt() }, Icons.Filled.Tune, "Tolerance", valueLabel = { "Tolerance  ${session.fillTol}" }, thickness = 32.dp, knob = 26.dp)
        HPillSlider(session.fillExtend / 16f, { session.fillExtend = (it * 16f).roundToInt() }, Icons.Filled.OpenInFull, "Extend edges", valueLabel = { "Extend  ${session.fillExtend}px" }, thickness = 32.dp, knob = 26.dp)
        HPillSlider(session.fillOpacity, { session.fillOpacity = it.coerceAtLeast(0.05f) }, Icons.Filled.Contrast, "Fill opacity", valueLabel = { "Opacity  ${(session.fillOpacity * 100).roundToInt()}" }, thickness = 32.dp, knob = 26.dp)
    }
}

@Composable
fun LassoPanel(session: DrawSession, onClose: () -> Unit, modifier: Modifier = Modifier) {
    FloatingCard("Lasso", onClose, modifier.width(ToolCardWidth), maxHeight = 220.dp) {
        // Fill / Erase side by side as one segmented pill, then one horizontal pill slider under it
        Row(
            Modifier.fillMaxWidth().height(44.dp).clip(RoundedCornerShape(22.dp)).background(Surface3).padding(3.dp),
            horizontalArrangement = Arrangement.spacedBy(3.dp)
        ) {
            // Erase uses the same eraser drawing as the Eraser tool, so the two read as one family
            listOf(Icons.Filled.FormatColorFill to "Fill", EraserIcon to "Erase").forEachIndexed { i, (icon, name) ->
                val on = (if (session.lassoErase) 1 else 0) == i
                Row(
                    Modifier.weight(1f).fillMaxHeight().clip(RoundedCornerShape(19.dp))
                        .background(if (on) Blue else Color.Transparent)
                        .clickable(role = androidx.compose.ui.semantics.Role.Tab, onClickLabel = name) { session.lassoErase = i == 1 },
                    horizontalArrangement = Arrangement.Center, verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(icon, name, tint = Color.White, modifier = Modifier.size(20.dp))
                    Spacer(Modifier.width(6.dp))
                    Text(name, fontSize = 13.sp, fontWeight = androidx.compose.ui.text.font.FontWeight.Bold, color = if (on) Color.White else Color(0xFFB4B7CC), maxLines = 1)
                }
            }
        }
        HPillSlider(
            session.opacity, { session.opacity = it.coerceAtLeast(0.05f) }, Icons.Filled.Contrast,
            if (session.lassoErase) "Erase strength" else "Fill opacity",
            valueLabel = { (if (session.lassoErase) "Strength  " else "Opacity  ") + "${(session.opacity * 100).roundToInt()}" },
            thickness = 32.dp, knob = 26.dp
        )
    }
}

@Composable
fun ShapePanel(session: DrawSession, onClose: () -> Unit, modifier: Modifier = Modifier, onBack: (() -> Unit)? = null) {
    FloatingCard("Shape", onClose, modifier.width(ToolCardWidth), maxHeight = 340.dp, onBack = onBack) {
        ChoiceList(
            listOf(
                ListOpt(Icons.Filled.HorizontalRule, "Line", -45f), ListOpt(Icons.Filled.CropSquare, "Rectangle"),
                ListOpt(Icons.Filled.RadioButtonUnchecked, "Ellipse"), ListOpt(Icons.Filled.ChangeHistory, "Triangle")
            ),
            session.shapeKind
        ) { session.shapeKind = it }
        ChoiceList(listOf(ListOpt(Icons.Filled.CheckBoxOutlineBlank, "Outline"), ListOpt(Icons.Filled.Stop, "Filled")), if (session.shapeFilled) 1 else 0) { session.shapeFilled = it == 1 }
        Hint("Drag on the canvas to draw. Brush size sets the line width.")
    }
}

@Composable
fun GradientPanel(session: DrawSession, onClose: () -> Unit, modifier: Modifier = Modifier, onBack: (() -> Unit)? = null) {
    FloatingCard("Gradient", onClose, modifier.width(ToolCardWidth), maxHeight = 340.dp, onBack = onBack) {
        ChoiceList(listOf(ListOpt(Icons.Filled.Gradient, "Linear"), ListOpt(Icons.Filled.BlurCircular, "Radial")), if (session.gradRadial) 1 else 0) { session.gradRadial = it == 1 }
        ChoiceList(
            listOf(ListOpt(Icons.Filled.Opacity, "Fade out"), ListOpt(Icons.Filled.LightMode, "To white"), ListOpt(Icons.Filled.DarkMode, "To black")),
            session.gradEnd
        ) { session.gradEnd = it }
        Hint("Drag from where the colour starts to where it ends.")
    }
}

@Composable
fun GridPanel(session: DrawSession, onClose: () -> Unit, modifier: Modifier = Modifier, onBack: (() -> Unit)? = null) {
    FloatingCard("Guidelines", onClose, modifier.width(ToolCardWidth), maxHeight = 340.dp, onBack = onBack) {
        ChoiceList(
            listOf(ListOpt(Icons.Filled.GridOff, "Off"), ListOpt(Icons.Filled.Grid4x4, "Grid"), ListOpt(Icons.Filled.GridOn, "Thirds"), ListOpt(Icons.Filled.FilterCenterFocus, "Centre")),
            session.gridKind
        ) { session.gridKind = it }
        if (session.gridKind == 1) ListSliderBox { MiniSlider("Grid size: ${session.gridSize.roundToInt()}px", session.gridSize, 20f..300f) { session.gridSize = it } }
        Hint("Guides are only a drawing aid. They are not saved or exported.")
    }
}

/** The perspective grid has its own floating panel now, separate from the layer drawer. */
@Composable
fun PerspectivePanel(session: DrawSession, onClose: () -> Unit, modifier: Modifier = Modifier, onBack: (() -> Unit)? = null) {
    val names = listOf("1-point", "2-point", "3-point", "Isometric", "Fisheye")
    FloatingCard("Perspective grid", onClose, modifier.width(ToolCardWidth), maxHeight = 360.dp, onBack = onBack) {
        ListGroup {
            ListSwitch("Show grid", session.perspOn) { v ->
                session.perspOn = v
                if (v && session.vps.isEmpty() && session.perspType != 3) session.resetVps()
            }
            ListDivider()
            ListSwitch("Smart brush snapping", session.snap) { session.snap = it }
        }
        ListGroup {
            names.forEachIndexed { i, n ->
                if (i > 0) ListDivider()
                ListRow(n, on = session.perspOn && session.perspType == i, leading = {
                    androidx.compose.foundation.Canvas(Modifier.size(20.dp)) { drawPerspIcon(i, Color.White) }
                }) {
                    session.perspType = i
                    session.resetVps()
                    session.perspOn = true
                }
            }
        }
        Hint("Drag the vanishing points; zoom out to move them off the canvas.")
    }
}

@Composable
fun SymmetryPanel(engine: DrawEngine, onClose: () -> Unit, modifier: Modifier = Modifier, onBack: (() -> Unit)? = null) {
    FloatingCard("Symmetry", onClose, modifier.width(ToolCardWidth), maxHeight = 340.dp, onBack = onBack) {
        ChoiceList(
            listOf(ListOpt(Icons.Filled.Block, "Off"), ListOpt(Icons.Filled.Flip, "Left / right"), ListOpt(Icons.Filled.Flip, "Up / down", 90f), ListOpt(Icons.Filled.GridView, "Both")),
            engine.symmetry
        ) { engine.symmetry = it }
        Hint("Brush and eraser strokes are mirrored across the centre lines.")
    }
}

@Composable
fun LightTablePanel(session: DrawSession, onClose: () -> Unit, modifier: Modifier = Modifier, onBack: (() -> Unit)? = null) {
    FloatingCard("Light table", onClose, modifier.width(ToolCardWidth), maxHeight = 300.dp, onBack = onBack) {
        ListGroup { ListSwitch("Show neighbouring panels", session.onionOn) { session.onionOn = it } }
        ListSliderBox { MiniSlider("Strength: ${(session.onionAlpha * 100).roundToInt()}%", session.onionAlpha, 0.05f..0.9f) { session.onionAlpha = it } }
        Hint(if (session.onionAnim) "Past frames show in red, future frames in green." else "Previous panel shows in blue, next panel in red.")
    }
}

/** Asks for some text, renders it to a bitmap and hands it back so it can be moved and sized like an imported picture. */
@Composable
fun TextToolDialog(color: Int, onCreate: (Bitmap) -> Unit, onDismiss: () -> Unit) {
    var text by remember { mutableStateOf("") }
    var size by remember { mutableFloatStateOf(72f) }
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Text") },
        text = {
            Column {
                TextField(value = text, onValueChange = { text = it }, placeholder = { Text("Type here") })
                Spacer(Modifier.height(8.dp))
                MiniSlider("Size: ${size.roundToInt()}", size, 24f..240f) { size = it }
            }
        },
        confirmButton = {
            TextButton(onClick = { if (text.isNotBlank()) onCreate(renderText(text, color, size)) else onDismiss() }) { Text("Place") }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text("Cancel") } }
    )
}

fun renderText(text: String, color: Int, sizePx: Float): Bitmap {
    val paint = AndroidPaint(AndroidPaint.ANTI_ALIAS_FLAG).apply {
        this.color = color or 0xFF000000.toInt()
        textSize = sizePx
        typeface = android.graphics.Typeface.DEFAULT_BOLD
    }
    val lines = text.lines()
    val lineH = paint.fontSpacing
    val pad = (sizePx * 0.2f).toInt()
    val width = (lines.maxOf { paint.measureText(it) } + pad * 2).toInt().coerceAtLeast(16)
    val height = (lineH * lines.size + pad * 2).toInt().coerceAtLeast(16)
    val bmp = Bitmap.createBitmap(width, height, Bitmap.Config.ARGB_8888)
    val c = AndroidCanvas(bmp)
    lines.forEachIndexed { i, line -> c.drawText(line, pad.toFloat(), pad - paint.ascent() + i * lineH, paint) }
    return bmp
}

/** The X at the right of a floating window's title row. */
@Composable
private fun CloseX(label: String, onClose: () -> Unit) {
    Box(
        Modifier.size(34.dp).clip(RoundedCornerShape(8.dp)).background(Surface3).clickable(onClick = onClose),
        contentAlignment = Alignment.Center
    ) { Icon(Icons.Filled.Close, label, tint = Color.White, modifier = Modifier.size(18.dp)) }
}

@Composable
fun ReferenceCard(image: ImageBitmap, onClose: () -> Unit, modifier: Modifier = Modifier, dragState: MoveState? = null) {
    FloatingCard("Reference", onClose, modifier.width(ToolCardWidth), dragState = dragState, actions = { CloseX("Close Reference", onClose) }) {
        Image(image, "Reference", Modifier.fillMaxWidth().heightIn(max = 260.dp).clip(RoundedCornerShape(12.dp)), contentScale = ContentScale.Fit)
    }
}

/**
 * A floating overview of the whole drawing, like a reference window. The blue outline shows the part of the
 * canvas that is on screen. Tap or drag inside the overview to move the main view there. Drag the title to
 * move the window, use − and + to resize it and Fit to bring the canvas back to the whole frame.
 */
@Composable
fun NavigatorCard(
    session: DrawSession,
    layers: List<Layer>,
    activeLayer: String,
    onClose: () -> Unit,
    modifier: Modifier = Modifier,
    dragState: MoveState? = null
) {
    val engine = session.engine
    val aspect = engine.w.toFloat() / engine.h.toFloat()
    FloatingCard(
        "Navigator  ${(session.scale * 100).roundToInt()}%", onClose, modifier.width(ToolCardWidth), dragState = dragState,
        actions = {
            Text(
                "Fit", fontSize = 14.sp, color = Color.White,
                modifier = Modifier.clip(RoundedCornerShape(14.dp)).background(Surface3).clickable { session.resetView() }.padding(horizontal = 14.dp, vertical = 10.dp)
            )
            CloseX("Close Navigator", onClose)
        }
    ) {
        Box(
            Modifier
                .fillMaxWidth()
                .aspectRatio(aspect)
                .clip(RoundedCornerShape(12.dp))
                    .pointerInput(engine) {
                        // tap or drag to centre the main view on that spot
                        awaitEachGesture {
                            val down = awaitFirstDown(requireUnconsumed = false)
                            val k = engine.w.toFloat() / size.width
                            session.centerOn(Offset(down.position.x * k, down.position.y * k))
                            down.consume()
                            while (true) {
                                val ev = awaitPointerEvent()
                                val c = ev.changes.firstOrNull { it.id == down.id } ?: break
                                if (!c.pressed) break
                                session.centerOn(Offset(c.position.x * k, c.position.y * k))
                                c.consume()
                            }
                        }
                    }
            ) {
                Canvas(Modifier.fillMaxSize()) {
                    drawLayerStack(engine, layers, activeLayer, 1f, false)
                    // the part of the canvas that is on screen right now
                    val sx = size.width / engine.w
                    val corners = listOf(
                        Offset(0f, 0f), Offset(session.viewW, 0f), Offset(session.viewW, session.viewH), Offset(0f, session.viewH)
                    ).map { session.toBitmap(it) * sx }
                    val path = Path().apply {
                        moveTo(corners[0].x, corners[0].y)
                        for (i in 1 until corners.size) lineTo(corners[i].x, corners[i].y)
                        close()
                    }
                    drawPath(path, mono(Color(0x223F5CFF)))
                    drawPath(path, mono(Color(0xFF3F5CFF)), style = Stroke(2.5f))
                }
            }
    }
}
