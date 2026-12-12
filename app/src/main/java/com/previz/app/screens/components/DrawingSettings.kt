package com.previz.app.screens.components

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.HelpOutline
import androidx.compose.material.icons.filled.Brush
import androidx.compose.material.icons.filled.PanTool
import androidx.compose.material.icons.filled.HorizontalRule
import androidx.compose.material.icons.filled.Adjust
import androidx.compose.material.icons.filled.LooksTwo
import androidx.compose.material.icons.filled.Looks3
import androidx.compose.material.icons.filled.Waves
import androidx.compose.material.icons.filled.RestartAlt
import androidx.compose.material.icons.filled.CenterFocusStrong
import androidx.compose.material.icons.filled.Category
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Create
import androidx.compose.material.icons.filled.ExpandMore
import androidx.compose.material.icons.filled.Fullscreen
import androidx.compose.material.icons.filled.Gesture
import androidx.compose.material.icons.filled.Layers
import androidx.compose.material.icons.filled.LineWeight
import androidx.compose.material.icons.filled.Opacity
import androidx.compose.material.icons.filled.RemoveRedEye
import androidx.compose.material.icons.filled.ScreenRotation
import androidx.compose.material.icons.filled.Timer
import androidx.compose.material.icons.filled.TouchApp
import androidx.compose.material3.Icon
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.compositionLocalOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlin.math.roundToInt
import com.previz.app.ui.theme.Blue
import com.previz.app.helper.DrawSession
import com.previz.app.datasource.DrawingPrefs
import com.previz.app.ui.theme.Muted
import com.previz.app.ui.theme.Surface2
import com.previz.app.ui.theme.Surface3
import com.previz.app.datasource.TapAction

/** True while the ? button is on: rows then show what they do. Otherwise every row is a single clean line. */
private val LocalHelp = compositionLocalOf { false }

private val RowText = Color(0xFFD6D6DE)

/**
 * Drawing Settings in the same look as the Shapes and more card: a compact tool card, one rounded list block per
 * section with an icon and a label on every row, hairlines between rows, and one section open at a time.
 * Descriptions only show while the ? is on, and options that only matter in some cases appear only then.
 */
@Composable
fun DrawingSettingsPanel(
    session: DrawSession,
    onZen: () -> Unit,
    onBack: () -> Unit,
    onClose: () -> Unit
) {
    var open by rememberSaveable { mutableStateOf("Stylus") }
    var helpOn by rememberSaveable { mutableStateOf(false) }
    fun toggle(name: String) { open = if (open == name) "" else name }
    BackHandler(onBack = onBack)
    val cfg = LocalConfiguration.current
    Box(Modifier.fillMaxSize()) {
        Box(Modifier.align(Alignment.TopEnd).padding(top = 8.dp, end = 12.dp).width(ToolCardWidth + 40.dp)) {
            FloatingCard(
                "Drawing Settings", onClose, onBack = onBack,
                maxHeight = (cfg.screenHeightDp - 96).dp.coerceAtLeast(240.dp),
                actions = {
                    Box(
                        Modifier.size(34.dp).clip(RoundedCornerShape(8.dp)).background(Surface3).clickable { helpOn = !helpOn },
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(Icons.AutoMirrored.Filled.HelpOutline, if (helpOn) "Hide help" else "Show help", tint = if (helpOn) Blue else Color.White, modifier = Modifier.size(18.dp))
                    }
                    Box(
                        Modifier.size(34.dp).clip(RoundedCornerShape(8.dp)).background(Surface3).clickable(onClick = onClose),
                        contentAlignment = Alignment.Center
                    ) { Icon(Icons.Filled.Close, "Close", tint = Color.White, modifier = Modifier.size(18.dp)) }
                }
            ) {
                CompositionLocalProvider(LocalHelp provides helpOn) {
                    Section("Stylus", Icons.Filled.Brush, open == "Stylus", { toggle("Stylus") }) {
                        SwitchRow(Icons.Filled.Create, "Pen Mode", "Finger touch will not be able to draw", session.penMode) { session.penMode = it }
                        // a finger only has a job here while Pen Mode keeps it from drawing
                        if (session.penMode) {
                            ListDivider()
                            DropdownRow(Icons.Filled.PanTool, "Finger touch", "What one finger does while Pen Mode is on", listOf("None", "Move canvas"), session.fingerMode) { session.fingerMode = it }
                        }
                        ListDivider()
                        SwitchRow(Icons.Filled.LineWeight, "Stylus pressure", "Harder presses draw a thicker line (needs a pressure sensitive stylus)", session.pressure) { session.pressure = it }
                    }
                    Section("Curve Tool", Icons.Filled.Gesture, open == "Curve Tool", { toggle("Curve Tool") }) {
                        SwitchRow(Icons.Filled.HorizontalRule, "Straight line", "Pause at the end of a brush stroke to snap it into a straight line", session.curveTool) { session.curveTool = it }
                        ListDivider()
                        SwitchRow(Icons.Filled.Category, "Shape recognition", "Pause to snap a stroke into a line, rectangle, square, circle or ellipse. Keep holding to adjust, lift to confirm", session.shapeRecognition) { session.shapeRecognition = it }
                        // the timing only matters while one of the two snaps is on
                        if (session.curveTool || session.shapeRecognition) {
                            ListDivider()
                            SliderRow(Icons.Filled.Timer, "Pause time", "How long you hold before it snaps", "${session.pauseMs}ms", session.pauseMs.toFloat(), 150f..1200f) { session.pauseMs = it.roundToInt() }
                            ListDivider()
                            SliderRow(Icons.Filled.Adjust, "Tolerance", "How far the pen may wobble while you hold still", "${session.curveTol}", session.curveTol.toFloat(), 1f..20f) { session.curveTol = it.roundToInt() }
                        }
                    }
                    Section("Gesture", Icons.Filled.TouchApp, open == "Gesture", { toggle("Gesture") }) {
                        DropdownRow(Icons.Filled.LooksTwo, "Two-finger tap", "What a two-finger tap does", TapAction.labels, session.twoTap) { session.twoTap = it }
                        ListDivider()
                        DropdownRow(Icons.Filled.Looks3, "Three-finger tap", "What a three-finger tap does", TapAction.labels, session.threeTap) { session.threeTap = it }
                        ListDivider()
                        SwitchRow(Icons.Filled.ScreenRotation, "Rotation auto-snap", "Snaps the canvas to level when you rotate it close to horizontal or vertical", session.rotSnap) { session.rotSnap = it }
                        if (helpOn) Text(
                            "Pinch to zoom and rotate. Press and hold for the pie menu. Three-finger double tap for Zen mode.",
                            fontSize = 11.sp, color = Muted, lineHeight = 15.sp, modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)
                        )
                    }
                    Section("View", Icons.Filled.RemoveRedEye, open == "View", { toggle("View") }) {
                        SliderRow(
                            Icons.Filled.Waves, "Stabilizer", "Smooths wobbly lines for brush, eraser and smudge. Higher is steadier but lags a little",
                            if (session.stabilizer <= 0.01f) "Off" else "${(session.stabilizer * 100).roundToInt()}%",
                            session.stabilizer, 0f..1f
                        ) { session.stabilizer = it }
                        ListDivider()
                        SwitchRow(Icons.Filled.Layers, "Onion skin", "Blue is the previous panel, red is the next panel", session.onionOn) { session.onionOn = it }
                        if (session.onionOn) {
                            ListDivider()
                            SliderRow(Icons.Filled.Opacity, "Overlay opacity", "How strong the onion skin looks", "${(session.onionAlpha * 100).roundToInt()}%", session.onionAlpha, 0.1f..0.8f) { session.onionAlpha = it }
                        }
                        ListDivider()
                        ListRow("Reset view", leading = { IconLead(Icons.Filled.CenterFocusStrong) }) { session.resetView() }
                        ListDivider()
                        ListRow("Zen mode", leading = { IconLead(Icons.Filled.Fullscreen) }, onClick = onZen)
                    }
                    ListGroup {
                        ListRow("Reset drawing settings", leading = { IconLead(Icons.Filled.RestartAlt) }) { session.applyDrawingPrefs(DrawingPrefs()) }
                    }
                }
            }
        }
    }
}

/** One rounded list block: a header row that opens and closes it, then its rows. */
@Composable
private fun Section(title: String, icon: ImageVector, open: Boolean, onToggle: () -> Unit, content: @Composable () -> Unit) {
    ListGroup {
        Row(
            Modifier.fillMaxWidth().heightIn(min = 38.dp).clickable(onClick = onToggle).padding(horizontal = 12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            IconLead(icon)
            Text(title, fontSize = 13.sp, fontWeight = FontWeight.Bold, color = Color.White, maxLines = 1, modifier = Modifier.weight(1f))
            Icon(
                Icons.Filled.ExpandMore, if (open) "Collapse $title" else "Expand $title", tint = Color.White,
                modifier = Modifier.size(20.dp).graphicsLayer { rotationZ = if (open) 0f else -90f }
            )
        }
        if (open) {
            ListDivider()
            content()
        }
    }
}

/** The option's name, and under it what it does, but only while help is on. */
@Composable
private fun RowTitle(title: String, desc: String, modifier: Modifier = Modifier) {
    Column(modifier) {
        Text(title, fontSize = 13.sp, color = RowText, maxLines = 1)
        if (LocalHelp.current) Text(desc, fontSize = 11.sp, color = Muted, lineHeight = 15.sp, modifier = Modifier.padding(top = 1.dp))
    }
}

@Composable
private fun SwitchRow(icon: ImageVector, title: String, desc: String, checked: Boolean, onChange: (Boolean) -> Unit) {
    Row(
        Modifier.fillMaxWidth().heightIn(min = 38.dp).padding(start = 12.dp, end = 6.dp, top = if (LocalHelp.current) 5.dp else 0.dp, bottom = if (LocalHelp.current) 5.dp else 0.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        IconLead(icon)
        RowTitle(title, desc, Modifier.weight(1f))
        Switch(
            checked = checked, onCheckedChange = onChange, colors = appSwitchColors(),
            modifier = Modifier.graphicsLayer { scaleX = 0.8f; scaleY = 0.8f }
        )
    }
}

@Composable
private fun DropdownRow(icon: ImageVector, title: String, desc: String, options: List<String>, selected: Int, onPick: (Int) -> Unit) {
    var open by remember { mutableStateOf(false) }
    Row(
        Modifier.fillMaxWidth().heightIn(min = 38.dp).padding(start = 12.dp, end = 8.dp, top = if (LocalHelp.current) 5.dp else 0.dp, bottom = if (LocalHelp.current) 5.dp else 0.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        IconLead(icon)
        RowTitle(title, desc, Modifier.weight(1f))
        Box {
            Row(
                Modifier.clip(RoundedCornerShape(8.dp)).background(Surface2).clickable { open = true }.padding(start = 10.dp, end = 4.dp, top = 4.dp, bottom = 4.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(options.getOrElse(selected) { options.first() }, fontSize = 12.sp, color = Color.White, maxLines = 1)
                Icon(Icons.Filled.ExpandMore, null, tint = Color.White, modifier = Modifier.size(18.dp))
            }
            ListPopup(open, { open = false }, title, width = 200.dp) {
                options.forEachIndexed { i, label ->
                    if (i > 0) ListDivider()
                    ListRow(label, on = i == selected, leading = { }) { open = false; onPick(i) }
                }
            }
        }
    }
}

/** Icon, name and value on one line, a slim slider under it. */
@Composable
private fun SliderRow(icon: ImageVector, title: String, desc: String, valueText: String, value: Float, range: ClosedFloatingPointRange<Float>, onChange: (Float) -> Unit) {
    Column(Modifier.fillMaxWidth().padding(horizontal = 12.dp, vertical = 6.dp)) {
        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            IconLead(icon)
            RowTitle(title, desc, Modifier.weight(1f))
            Text(
                valueText, fontSize = 11.sp, fontWeight = FontWeight.Bold, color = Color.White,
                modifier = Modifier.clip(RoundedCornerShape(8.dp)).background(Surface2).padding(horizontal = 8.dp, vertical = 2.dp)
            )
        }
        val span = (range.endInclusive - range.start).coerceAtLeast(0.0001f)
        HPillSlider(
            value = ((value - range.start) / span).coerceIn(0f, 1f), onChange = { onChange(range.start + it * span) },
            icon = null, description = title, modifier = Modifier.padding(top = 6.dp), thickness = 22.dp, knob = 22.dp
        )
    }
}
