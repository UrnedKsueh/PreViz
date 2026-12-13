package com.previz.app.screens.components

import androidx.compose.material.icons.filled.SubdirectoryArrowRight
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.MergeType
import androidx.compose.material.icons.filled.ArrowDropDown
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Contrast
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Layers
import androidx.compose.material.icons.filled.LibraryAdd
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.LockOpen
import androidx.compose.material.icons.filled.Public
import androidx.compose.material.icons.filled.Tonality
import androidx.compose.material.icons.filled.Wallpaper
import androidx.compose.material.icons.filled.Visibility
import androidx.compose.material.icons.filled.VisibilityOff
import androidx.compose.ui.semantics.Role
import androidx.compose.material3.Icon
import androidx.compose.material3.Slider
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.previz.app.ui.theme.Blue
import com.previz.app.ui.theme.Danger
import com.previz.app.helper.DrawSession
import com.previz.app.datamodel.Layer
import com.previz.app.datamodel.LayerBlend
import com.previz.app.ui.theme.Muted
import com.previz.app.ui.theme.LocalPalette
import com.previz.app.ui.theme.OutlineLine
import com.previz.app.datamodel.Panel
import com.previz.app.ui.theme.PillBase
import com.previz.app.datamodel.Project
import com.previz.app.ui.theme.Surface2
import com.previz.app.ui.theme.Surface3
import com.previz.app.ui.theme.mono
import com.previz.app.ui.theme.panelSurface

@Composable
fun SmallButton(text: String, modifier: Modifier = Modifier, on: Boolean = false, onClick: () -> Unit) {
    Box(
        modifier
            .clip(RoundedCornerShape(8.dp))
            .background(if (on) Blue else Surface3)
            .clickable(onClick = onClick)
            .padding(horizontal = 14.dp, vertical = 9.dp),
        contentAlignment = Alignment.Center
    ) {
        Text(text, fontSize = 13.sp, color = Color.White, fontWeight = if (on) FontWeight.Bold else FontWeight.Medium, maxLines = 1)
    }
}

/** A square-ish icon choice for tool panels. Swaps the old text chips; the name stays as the accessibility label. */
@Composable
fun IconChoice(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    description: String,
    modifier: Modifier = Modifier,
    on: Boolean = false,
    tint: Color = Color.White,
    rotate: Float = 0f,
    onClick: () -> Unit
) {
    val shape = RoundedCornerShape(8.dp)
    HoldBox(description,
        modifier.height(42.dp).widthIn(min = 42.dp).clip(shape)
            .background(if (on) Blue else Surface3)
            .clickable(role = Role.Button, onClickLabel = description, onClick = onClick),
        contentAlignment = Alignment.Center
    ) { Icon(icon, description, tint = tint, modifier = Modifier.size(22.dp).rotate(rotate)) }
}

/** The one slider look used everywhere: the thick rounded pill track with a blue fill and a round knob (see [HPillSlider]). */
@Composable
fun AppSlider(value: Float, onChange: (Float) -> Unit, range: ClosedFloatingPointRange<Float> = 0f..1f, modifier: Modifier = Modifier) {
    val span = (range.endInclusive - range.start).coerceAtLeast(0.0001f)
    val frac = ((value - range.start) / span).coerceIn(0f, 1f)
    HPillSlider(
        value = frac, onChange = { onChange(range.start + it * span) }, icon = null, description = "Slider",
        modifier = modifier.padding(vertical = 4.dp), thickness = 30.dp, knob = 30.dp
    )
}

/** The one switch look used everywhere. */
@Composable
fun appSwitchColors(): androidx.compose.material3.SwitchColors {
    // the off state gets its own visible track and outline, so the switch never looks like a lone dot on the card
    val dark = LocalPalette.current.dark
    return SwitchDefaults.colors(
        checkedThumbColor = Color.White, checkedTrackColor = Blue, checkedBorderColor = Color.Transparent,
        uncheckedThumbColor = if (dark) Color(0xFFB4B6C4) else Color(0xFF7C7F92),
        uncheckedTrackColor = if (dark) Color(0xFF2E2F38) else Color(0xFFDADCEA),
        uncheckedBorderColor = if (dark) Color(0xFF55576A) else Color(0xFFA9ACBF)
    )
}

/** Label on the left, the current value in a small chip on the right, the slider below. */
@Composable
fun MiniSlider(label: String, value: Float, range: ClosedFloatingPointRange<Float> = 0f..1f, onChange: (Float) -> Unit) {
    var cut = label.lastIndexOf(": ")
    var skip = 2
    if (cut < 0) { cut = label.lastIndexOf(' '); skip = 1 }
    val hasValue = cut > 0 && label.substring(cut + skip).any { it.isDigit() }
    val name = if (hasValue) label.substring(0, cut) else label
    val shown = if (hasValue) label.substring(cut + skip) else ""
    Column(Modifier.fillMaxWidth()) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Text(name, fontSize = 13.sp, color = Color(0xFFD6D6DE), modifier = Modifier.weight(1f))
            if (shown.isNotEmpty()) {
                Text(
                    shown, fontSize = 12.sp, fontWeight = FontWeight.Bold, color = Color.White,
                    modifier = Modifier.clip(RoundedCornerShape(8.dp)).background(Surface3).padding(horizontal = 9.dp, vertical = 3.dp)
                )
            }
        }
        AppSlider(value, onChange, range)
    }
}

@Composable
fun ToggleRow(label: String, checked: Boolean, onChange: (Boolean) -> Unit) {
    Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
        Text(label, fontSize = 14.sp, color = Color.White, modifier = Modifier.weight(1f).padding(end = 12.dp))
        Switch(
            checked = checked, onCheckedChange = onChange,
            colors = appSwitchColors()
        )
    }
}

/** Pops the popup just under its anchor, kept on screen; flips above the anchor when there is no room below. */
private object BelowAnchorEnd : androidx.compose.ui.window.PopupPositionProvider {
    override fun calculatePosition(
        anchorBounds: androidx.compose.ui.unit.IntRect, windowSize: androidx.compose.ui.unit.IntSize,
        layoutDirection: androidx.compose.ui.unit.LayoutDirection, popupContentSize: androidx.compose.ui.unit.IntSize
    ): androidx.compose.ui.unit.IntOffset {
        val edge = 8
        val x = (anchorBounds.right - popupContentSize.width).coerceIn(edge, (windowSize.width - popupContentSize.width - edge).coerceAtLeast(edge))
        val below = anchorBounds.bottom + 6
        val y = if (below + popupContentSize.height <= windowSize.height - edge) below
        else (anchorBounds.top - popupContentSize.height - 6).coerceAtLeast(edge)
        return androidx.compose.ui.unit.IntOffset(x, y)
    }
}

/**
 * Anchor plus a small blend mode card: a tool-card look with the modes in a three-column grid (ordered Normal, darkening,
 * lightening, contrast, inversion, colour), the current one highlighted. [anchor] receives a function that opens it.
 */
@Composable
private fun BlendMenu(current: LayerBlend, onPick: (LayerBlend) -> Unit, anchor: @Composable (open: () -> Unit) -> Unit) {
    var open by remember { mutableStateOf(false) }
    // darkening, then lightening, then contrast, then inversion, then colour modes
    val order = listOf(
        LayerBlend.Normal, LayerBlend.Darken, LayerBlend.Multiply,
        LayerBlend.ColorBurn, LayerBlend.Lighten, LayerBlend.Screen,
        LayerBlend.ColorDodge, LayerBlend.Add, LayerBlend.Overlay,
        LayerBlend.SoftLight, LayerBlend.HardLight, LayerBlend.Difference,
        LayerBlend.Exclusion, LayerBlend.Color, LayerBlend.Luminosity
    )
    Box {
        anchor { open = true }
        if (open) androidx.compose.ui.window.Popup(
            popupPositionProvider = BelowAnchorEnd,
            onDismissRequest = { open = false },
            properties = androidx.compose.ui.window.PopupProperties(focusable = true)
        ) {
            val shape = RoundedCornerShape(14.dp)
            Column(
                Modifier.width(300.dp).panelSurface(shape, base = PillBase).padding(start = 12.dp, end = 12.dp, top = 10.dp, bottom = 12.dp)
            ) {
                Text("Blend mode", fontSize = 16.sp, fontWeight = FontWeight.Bold, color = Color.White, modifier = Modifier.padding(bottom = 8.dp))
                ListGroup {
                    order.chunked(3).forEachIndexed { r, rowItems ->
                        if (r > 0) ListDivider()
                        Row(Modifier.fillMaxWidth()) {
                            rowItems.forEach { b ->
                                val sel = b == current
                                Box(
                                    Modifier.weight(1f).height(40.dp)
                                        .background(if (sel) Blue.copy(alpha = 0.28f) else Color.Transparent)
                                        .clickable { onPick(b); open = false },
                                    contentAlignment = Alignment.Center
                                ) {
                                    Text(
                                        b.label, fontSize = 12.sp, maxLines = 1, softWrap = false,
                                        fontWeight = if (sel) FontWeight.Bold else FontWeight.Normal,
                                        color = if (sel) Color.White else Color(0xFFD6D6DE)
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun LayersTab(
    project: Project,
    panel: Panel,
    session: DrawSession,
    onLayers: (List<Layer>) -> Unit,
    onGlobals: (List<Layer>) -> Unit,
    onMerge: () -> Unit,
    onDuplicate: () -> Unit
) {
    val globals = project.globalLayers.filter { it.scene == panel.scene }
    val all = globals + panel.layers
    val selected = all.firstOrNull { it.id == session.activeLayer }

    fun update(updated: Layer) {
        if (project.globalLayers.any { it.id == updated.id }) {
            onGlobals(project.globalLayers.map { if (it.id == updated.id) updated else it })
        } else {
            onLayers(panel.layers.map { if (it.id == updated.id) updated else it })
        }
    }

    /** One compact 38dp row in the tool-card list look: eye, name, blend chip, opacity. The active layer is highlighted. */
    @Composable
    fun row(l: Layer) {
        val sel = l.id == session.activeLayer
        Row(
            Modifier
                .fillMaxWidth()
                .height(38.dp)
                .background(if (sel) Blue.copy(alpha = 0.28f) else Color.Transparent)
                .clickable { session.activeLayer = l.id }
                .padding(horizontal = 12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Icon(
                if (l.visible) Icons.Filled.Visibility else Icons.Filled.VisibilityOff, if (l.visible) "Hide layer" else "Show layer",
                tint = if (l.visible) Color.White else Muted,
                modifier = Modifier.size(20.dp).clickable { update(l.copy(visible = !l.visible)) }
            )
            Text(
                l.name, fontSize = 13.sp, modifier = Modifier.weight(1f),
                fontWeight = if (sel) FontWeight.Bold else FontWeight.Normal,
                color = if (l.draft) mono(Color(0xFF9DB0FF)) else if (sel) Color.White else Color(0xFFD6D6DE), maxLines = 1
            )
            BlendMenu(l.blend, { update(l.copy(blend = it)) }) { open ->
                Box(
                    Modifier
                        .clip(RoundedCornerShape(5.dp))
                        .background(if (l.blend != LayerBlend.Normal) mono(Color(0x553F5CFF)) else Surface2)
                        .clickable { open() }
                        .padding(horizontal = 6.dp, vertical = 2.dp)
                ) { Text(l.blend.short, fontSize = 10.sp, fontWeight = FontWeight.Bold) }
            }
            Text("${(l.opacity * 100).toInt()}%", fontSize = 12.sp, color = Muted)
        }
    }

    /** A rounded block of layer rows separated by hairlines, with a small icon label above it. */
    @Composable
    fun group(icon: androidx.compose.ui.graphics.vector.ImageVector, label: String, items: List<Layer>) {
        Row(Modifier.padding(start = 4.dp, bottom = 4.dp), verticalAlignment = Alignment.CenterVertically) {
            Icon(icon, null, tint = Muted, modifier = Modifier.size(14.dp))
            Text(label, fontSize = 11.sp, fontWeight = FontWeight.Bold, color = Muted, modifier = Modifier.padding(start = 6.dp))
        }
        ListGroup {
            items.forEachIndexed { i, l ->
                if (i > 0) ListDivider()
                row(l)
            }
        }
    }

    // the card wraps the layer list, so the action row sits right under it instead of far down an empty panel
    Column(Modifier.fillMaxWidth()) {
    Column(Modifier.weight(1f, fill = false).verticalScroll(rememberScrollState()), verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Column {
            if (globals.isNotEmpty()) {
                group(Icons.Filled.Public, "Scene layers", globals)
                Spacer(Modifier.height(8.dp))
            }
            group(Icons.Filled.Layers, "Panel layers", panel.layers.reversed())
        }
        if (selected != null) {
            ListGroup {
                // opacity: icon, slider, value
                Row(Modifier.fillMaxWidth().heightIn(min = 38.dp).padding(horizontal = 12.dp), verticalAlignment = Alignment.CenterVertically) {
                    IconLead(Icons.Filled.Contrast)
                    AppSlider(selected.opacity, { update(selected.copy(opacity = it)) }, modifier = Modifier.weight(1f).padding(horizontal = 10.dp))
                    Text("${(selected.opacity * 100).toInt()}%", fontSize = 12.sp, fontWeight = FontWeight.Bold, color = Color.White)
                }
                ListDivider()
                // blend mode: icon, current mode, chevron
                BlendMenu(selected.blend, { update(selected.copy(blend = it)) }) { open ->
                    Row(
                        Modifier.fillMaxWidth().height(38.dp).clickable { open() }.padding(horizontal = 12.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        IconLead(Icons.Filled.Tonality)
                        Text(selected.blend.label, fontSize = 13.sp, color = Color(0xFFD6D6DE), maxLines = 1, modifier = Modifier.weight(1f))
                        Icon(Icons.Filled.ArrowDropDown, "Choose blend mode", tint = Color.White, modifier = Modifier.size(20.dp))
                    }
                }
            }
        }
    }
    // actions pinned to the bottom, grouped by purpose: create | arrange | toggles | delete
    Box(Modifier.fillMaxWidth().padding(top = 8.dp).height(1.dp).background(OutlineLine))
    Row(
        Modifier.fillMaxWidth().padding(top = 8.dp),
        horizontalArrangement = Arrangement.spacedBy(6.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        ActionGroup(Modifier.weight(2f)) {
            LayerIcon(Icons.Filled.LibraryAdd, "Add layer", false, tint = Blue, modifier = Modifier.weight(1f)) {
                val l = Layer(name = "Layer ${panel.layers.size + 1}")
                onLayers(panel.layers + l)
                session.activeLayer = l.id
            }
            LayerIcon(Icons.Filled.Wallpaper, "Add global scene layer", false, modifier = Modifier.weight(1f)) {
                val l = Layer(name = "Scene BG", scene = panel.scene)
                onGlobals(project.globalLayers + l)
                session.activeLayer = l.id
            }
        }
        ActionGroup(Modifier.weight(2f)) {
            LayerIcon(Icons.Filled.ContentCopy, "Duplicate panel", false, modifier = Modifier.weight(1f), onClick = onDuplicate)
            LayerIcon(Icons.AutoMirrored.Filled.MergeType, "Merge to next frame", false, modifier = Modifier.weight(1f), onClick = onMerge)
        }
        ActionGroup(Modifier.weight(3f)) {
            LayerIcon(Icons.Filled.SubdirectoryArrowRight, "Clipping mask", selected?.clip == true, enabled = selected != null, modifier = Modifier.weight(1f)) {
                selected?.let { update(it.copy(clip = !it.clip)) }
            }
            LayerIcon(Icons.Filled.Edit, "Blue pencil", selected?.draft == true, enabled = selected != null, modifier = Modifier.weight(1f)) {
                selected?.let { update(it.copy(draft = !it.draft)) }
            }
            val locked = selected?.alphaLock == true
            LayerIcon(
                if (locked) Icons.Filled.Lock else Icons.Filled.LockOpen,
                if (locked) "Alpha lock on" else "Alpha lock off",
                locked, enabled = selected != null, modifier = Modifier.weight(1f)
            ) {
                selected?.let { update(it.copy(alphaLock = !it.alphaLock)) }
            }
        }
        val canDelete = selected != null && (panel.layers.size > 1 || globals.any { it.id == selected.id })
        ActionGroup(Modifier.weight(1f), danger = canDelete) {
            LayerIcon(Icons.Filled.Delete, "Delete layer", false, Danger, enabled = canDelete, modifier = Modifier.weight(1f)) {
                val sel = selected ?: return@LayerIcon
                if (globals.any { it.id == sel.id }) {
                    onGlobals(project.globalLayers.filter { it.id != sel.id })
                } else {
                    onLayers(panel.layers.filter { it.id != sel.id })
                }
                session.activeLayer = panel.layers.first { it.id != sel.id }.id
            }
        }
    }
    }
}

/** One pill that holds a few related actions, so the row reads as groups instead of seven loose squares. */
@Composable
private fun ActionGroup(modifier: Modifier = Modifier, danger: Boolean = false, content: @Composable RowScope.() -> Unit) {
    val shape = RoundedCornerShape(10.dp)
    Row(
        modifier.height(44.dp).clip(shape).background(Surface3)
            .border(1.dp, if (danger) Danger.copy(alpha = 0.45f) else OutlineLine, shape)
            .padding(3.dp),
        horizontalArrangement = Arrangement.spacedBy(2.dp),
        verticalAlignment = Alignment.CenterVertically,
        content = content
    )
}

/** Borderless icon button that lives inside an ActionGroup. Filled blue when switched on, dimmed when unusable. */
@Composable
private fun RowScope.LayerIcon(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    description: String,
    on: Boolean,
    tint: Color = Color.White,
    enabled: Boolean = true,
    modifier: Modifier = Modifier,
    onClick: () -> Unit
) {
    val shape = RoundedCornerShape(8.dp)
    val hold = rememberHoldLabel()
    Box(
        modifier.fillMaxHeight().clip(shape).background(if (on) Blue else Color.Transparent)
            .then(if (enabled) Modifier.clickable(role = Role.Button, onClickLabel = description, onClick = onClick) else Modifier)
            .holdLabel(hold),
        contentAlignment = Alignment.Center
    ) {
        Icon(icon, description, tint = if (!enabled) Muted.copy(alpha = 0.4f) else tint, modifier = Modifier.size(21.dp))
        HoldLabelPopup(hold, description)
    }
}

internal fun androidx.compose.ui.graphics.drawscope.DrawScope.drawPerspIcon(kind: Int, c: Color) {
    val w = size.width
    val h = size.height
    val sw = 1.6.dp.toPx()
    fun line(x1: Float, y1: Float, x2: Float, y2: Float) =
        drawLine(c, androidx.compose.ui.geometry.Offset(x1, y1), androidx.compose.ui.geometry.Offset(x2, y2), strokeWidth = sw, cap = androidx.compose.ui.graphics.StrokeCap.Round)
    when (kind) {
        0 -> {
            line(0f, 0f, w / 2, h / 2); line(w, 0f, w / 2, h / 2); line(0f, h, w / 2, h / 2); line(w, h, w / 2, h / 2)
            drawCircle(c, sw * 1.2f, androidx.compose.ui.geometry.Offset(w / 2, h / 2))
        }
        1 -> {
            val hy = h * 0.45f
            line(0f, hy, w, hy)
            line(w * 0.5f, h * 0.1f, w * 0.5f, h * 0.9f)
            line(w * 0.5f, h * 0.1f, 0f, hy); line(w * 0.5f, h * 0.1f, w, hy)
            line(w * 0.5f, h * 0.9f, 0f, hy); line(w * 0.5f, h * 0.9f, w, hy)
        }
        2 -> {
            line(w / 2, 0f, w / 2, h * 0.6f); line(0f, h, w / 2, h * 0.6f); line(w, h, w / 2, h * 0.6f)
            line(w / 2, 0f, 0f, h); line(w / 2, 0f, w, h); line(0f, h, w, h)
        }
        3 -> {
            val cx = w / 2; val cy = h / 2; val r = w * 0.46f
            val pts = (0 until 6).map { i ->
                val ang = Math.toRadians((60.0 * i) - 90.0)
                androidx.compose.ui.geometry.Offset(cx + r * Math.cos(ang).toFloat(), cy + r * Math.sin(ang).toFloat())
            }
            for (i in 0 until 6) line(pts[i].x, pts[i].y, pts[(i + 1) % 6].x, pts[(i + 1) % 6].y)
            line(cx, cy, pts[0].x, pts[0].y); line(cx, cy, pts[2].x, pts[2].y); line(cx, cy, pts[4].x, pts[4].y)
        }
        else -> {
            val r = w * 0.46f
            drawCircle(c, r, androidx.compose.ui.geometry.Offset(w / 2, h / 2), style = androidx.compose.ui.graphics.drawscope.Stroke(sw))
            drawOval(c, androidx.compose.ui.geometry.Offset(w / 2 - r * 0.5f, h / 2 - r), androidx.compose.ui.geometry.Size(r, r * 2), style = androidx.compose.ui.graphics.drawscope.Stroke(sw))
            line(w / 2 - r, h / 2, w / 2 + r, h / 2)
        }
    }
}
