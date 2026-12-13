package com.previz.app.screens.components

import com.previz.app.screens.TileDivider
import com.previz.app.screens.TileGroup
import androidx.compose.animation.animateContentSize
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Redo
import androidx.compose.material.icons.automirrored.filled.Undo
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Adjust
import androidx.compose.material.icons.filled.Brush
import androidx.compose.material.icons.filled.Category
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.ExpandMore
import androidx.compose.material.icons.filled.Explore
import androidx.compose.material.icons.filled.Flag
import androidx.compose.material.icons.filled.Fullscreen
import androidx.compose.material.icons.filled.GraphicEq
import androidx.compose.material.icons.filled.IosShare
import androidx.compose.material.icons.filled.Layers
import androidx.compose.material.icons.filled.Mic
import androidx.compose.material.icons.filled.Movie
import androidx.compose.material.icons.filled.OpenWith
import androidx.compose.material.icons.filled.Palette
import androidx.compose.material.icons.filled.PauseCircle
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Repeat
import androidx.compose.material.icons.filled.Restore
import androidx.compose.material.icons.filled.SkipNext
import androidx.compose.material.icons.filled.Storage
import androidx.compose.material.icons.filled.SwapHoriz
import androidx.compose.material.icons.filled.Timer
import androidx.compose.material.icons.filled.TouchApp
import androidx.compose.material.icons.filled.Tune
import androidx.compose.material.icons.filled.ViewTimeline
import androidx.compose.material.icons.filled.Videocam
import androidx.compose.material.icons.filled.Visibility
import androidx.compose.material.icons.filled.ZoomOutMap
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.previz.app.ui.theme.Blue
import com.previz.app.ui.theme.LocalPalette

@Composable
private fun helpCardColor(): Color {
    val pal = LocalPalette.current
    return pal.cardAlt
}

@Composable
private fun SectionLabel(text: String) {
    PalNote(text)
}

/** One list row that opens to show its text, in the same look as the Create storyboard rows: a 20dp icon, a 13sp label, hairlines between rows. */
@Composable
private fun Accordion(icon: ImageVector, title: String, open0: Boolean = false, divider: Boolean = true, body: @Composable ColumnScope.() -> Unit) {
    val pal = LocalPalette.current
    var open by remember { mutableStateOf(open0) }
    val rot by animateFloatAsState(if (open) 180f else 0f, spring(dampingRatio = 0.6f, stiffness = Spring.StiffnessMediumLow), label = "chevron")
    if (divider) TileDivider()
    Column(Modifier.fillMaxWidth().animateContentSize(spring(dampingRatio = 0.7f, stiffness = Spring.StiffnessMediumLow))) {
        Row(
            Modifier.fillMaxWidth().clickable { open = !open }.padding(horizontal = 12.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Box(Modifier.size(36.dp).clip(RoundedCornerShape(10.dp)).background(pal.iconTile), contentAlignment = Alignment.Center) {
                Icon(icon, null, tint = pal.icon, modifier = Modifier.size(19.dp))
            }
            Text(title, color = pal.text, fontSize = 13.sp, fontWeight = if (open) FontWeight.Bold else FontWeight.Normal, modifier = Modifier.weight(1f))
            Icon(Icons.Filled.ExpandMore, null, tint = pal.muted, modifier = Modifier.size(18.dp).rotate(rot))
        }
        if (open) Column(Modifier.padding(start = 60.dp, end = 12.dp, bottom = 10.dp), content = body)
    }
}

@Composable
private fun BodyText(text: String) {
    val pal = LocalPalette.current
    Text(text, color = pal.muted, fontSize = 12.sp, lineHeight = 17.sp)
}

/** One line with a small icon, used inside an opened row. */
@Composable
private fun MiniRow(icon: ImageVector, name: String, text: String) {
    val pal = LocalPalette.current
    Row(Modifier.fillMaxWidth().padding(top = 8.dp), verticalAlignment = Alignment.Top, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
        Icon(icon, null, tint = pal.text, modifier = Modifier.size(18.dp).padding(top = 1.dp))
        Column {
            Text(name, color = pal.text, fontSize = 13.sp)
            Text(text, color = pal.muted, fontSize = 12.sp, lineHeight = 16.sp)
        }
    }
}

@Composable
private fun CardBox(content: @Composable ColumnScope.() -> Unit) {
    val pal = LocalPalette.current
    Column(
        Modifier.fillMaxWidth().clip(RoundedCornerShape(10.dp)).background(pal.cardAlt).padding(12.dp),
        content = content
    )
}

/** Four steps drawn as a path: New, Draw, Next shot, Play. */
@Composable
private fun QuickStartCard() {
    val pal = LocalPalette.current
    val steps = listOf(
        Triple(Icons.Filled.Add, "New", "Tap New on Home"),
        Triple(Icons.Filled.Brush, "Draw", "Sketch your picture"),
        Triple(Icons.Filled.SkipNext, "Next", "Add the next shot"),
        Triple(Icons.Filled.PlayArrow, "Play", "Watch it, then export")
    )
    var picked by remember { mutableStateOf(0) }
    val line = pal.outline
    CardBox {
        Text("Quick start", color = pal.text, fontSize = 13.sp, fontWeight = FontWeight.Bold)
        Text("Four steps from a blank page to a playing animatic.", color = pal.muted, fontSize = 12.sp, modifier = Modifier.padding(top = 2.dp, bottom = 14.dp))
        Box(
            Modifier.fillMaxWidth().drawBehind {
                val y = 22.dp.toPx()
                drawLine(line, Offset(size.width / 10f, y), Offset(size.width * 0.9f, y), strokeWidth = 2.dp.toPx())
            }
        ) {
            Row(Modifier.fillMaxWidth()) {
                steps.forEachIndexed { i, st ->
                    val on = i == picked
                    Column(Modifier.weight(1f).clickable { picked = i }, horizontalAlignment = Alignment.CenterHorizontally) {
                        Box(
                            Modifier.size(44.dp).clip(CircleShape)
                                .background(if (on) Blue else helpCardColor())
                                .border(2.dp, if (on) Blue else line, CircleShape),
                            contentAlignment = Alignment.Center
                        ) { Icon(st.first, null, tint = if (on) Color.White else Blue, modifier = Modifier.size(22.dp)) }
                        Text("${i + 1}. ${st.second}", color = if (on) pal.text else pal.muted, fontSize = 12.sp, fontWeight = FontWeight.Bold, modifier = Modifier.padding(top = 6.dp))
                    }
                }
            }
        }
        Text(steps[picked].third, color = pal.text, fontSize = 13.sp, textAlign = TextAlign.Center, modifier = Modifier.fillMaxWidth().padding(top = 14.dp))
        Text("Use \u22EE, Export to share it.", color = pal.muted, fontSize = 12.sp, textAlign = TextAlign.Center, modifier = Modifier.fillMaxWidth().padding(top = 2.dp))
    }
}

@Composable
private fun GestureTile(icon: ImageVector, title: String, sub: String, modifier: Modifier) {
    val pal = LocalPalette.current
    val shape = RoundedCornerShape(10.dp)
    Column(
        modifier.height(96.dp).clip(shape).background(pal.card).padding(8.dp),
        horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.Center
    ) {
        Icon(icon, null, tint = Blue, modifier = Modifier.size(28.dp))
        Text(title, color = pal.text, fontSize = 12.sp, fontWeight = FontWeight.Bold, textAlign = TextAlign.Center, lineHeight = 14.sp, modifier = Modifier.padding(top = 8.dp))
        Text(sub, color = pal.muted, fontSize = 11.sp, textAlign = TextAlign.Center, lineHeight = 13.sp, modifier = Modifier.padding(top = 2.dp))
    }
}

@Composable
private fun GesturesCard() {
    val pal = LocalPalette.current
    CardBox {
        Text("Gestures", color = pal.text, fontSize = 13.sp, fontWeight = FontWeight.Bold)
        Text("Do these anywhere on the canvas.", color = pal.muted, fontSize = 12.sp, modifier = Modifier.padding(top = 2.dp, bottom = 10.dp))
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            GestureTile(Icons.Filled.ZoomOutMap, "Pinch", "Zoom and rotate", Modifier.weight(1f))
            GestureTile(Icons.AutoMirrored.Filled.Undo, "Two finger tap", "Undo", Modifier.weight(1f))
            GestureTile(Icons.AutoMirrored.Filled.Redo, "Three finger tap", "Redo", Modifier.weight(1f))
        }
        Row(Modifier.fillMaxWidth().padding(top = 8.dp), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            GestureTile(Icons.Filled.TouchApp, "Press and hold", "Pie menu", Modifier.weight(1f))
            GestureTile(Icons.Filled.Fullscreen, "Three finger double tap", "Zen mode", Modifier.weight(1f))
            Spacer(Modifier.weight(1f))
        }
        Text("The pie menu has undo, redo, eraser, flip and lasso fill.", color = pal.muted, fontSize = 12.sp, modifier = Modifier.padding(top = 10.dp))
    }
}

@Composable
fun TipsContent() {
  Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
    QuickStartCard()
    GesturesCard()
    SectionLabel("Tap a topic to read more")
    TileGroup {
    Accordion(Icons.Filled.Explore, "First open", divider = false) { BodyText("The first time you open a canvas a short tour walks through the tools. Replay it any time from the \u22EE menu with Show tour.") }
    Accordion(Icons.Filled.Brush, "Drawing") { BodyText("Sketch on the canvas with your finger or a stylus. The toolbar along the top has the brush, eraser, lasso, fill, color and more tools. Tap the brush again to open the Brushes panel.") }
    Accordion(Icons.Filled.Tune, "Size and opacity") { BodyText("The two sliders on the left set brush size and opacity, with the value shown inside each slider and a preview dot in the middle of the canvas while you drag. Undo and redo sit on top of the timeline beside the panel strip button.") }
    Accordion(Icons.Filled.Edit, "Pen Mode") { BodyText("Drawing with a stylus? Open \u22EE, Drawing Settings and turn on Pen Mode so your palm cannot draw. Tap the ? in that card for help on every option.") }
    Accordion(Icons.Filled.Category, "Shapes and lines") { BodyText("Hold still at the end of a stroke to snap it to a line, or a circle, rectangle or ellipse with Shape Recognition. The Stabilizer smooths shaky lines.") }
    Accordion(Icons.Filled.Layers, "Layers") { BodyText("Open the layer drawer to add, hide, lock and blend layers. Put sketch, ink and color on separate layers so you can fix one without touching the others.") }
    Accordion(Icons.Filled.Palette, "Brushes") { BodyText("The Brushes panel has your brushes and a library, stickman pose assets, and import from gallery, a brush file or a brush QR code. Any brush can be shared as a QR code.") }
    Accordion(Icons.Filled.Movie, "Animatic and Studio tools") { BodyText("Open a shot and tap Draw. Brush, eraser, lasso, fill, color and layers are right there with Size and Opacity, and the grid button holds filters, shapes, import, perspective grid, transform, selection, move and smudge. Timing, camera moves, captions and audio work from the shot inspector and the timeline.") }
    Accordion(Icons.Filled.OpenWith, "Floating bars and panels") { BodyText("Hold a bar or panel for a moment, then drag to move it. Drag the corner grip to resize cards. They scale to your device size. \u22EE, Reset floating positions puts everything back.") }
    Accordion(Icons.Filled.ViewTimeline, "Timeline") { BodyText("Use the panel strip along the bottom to add, reorder and time your panels. Tap the selected panel to open its menu. Press play to preview the whole timeline over the canvas. Select lets you change several panels at once. The screen button hides or shows the strip.") }
    Accordion(Icons.Filled.Videocam, "Camera") { BodyText("Switch to the camera view to set start and end camera boxes for pans, tilts and zooms.") }
    Accordion(Icons.Filled.Mic, "Audio") { BodyText("Hold the red mic button to record straight onto the timeline. A red REC marker shows where it will land, and you can tap an AUDIO label or lane to choose the track. In the Editor tab the audio browser under the tracks lets you import an audio file or a whole folder, then press, hold and drag a file onto any track. Clips can be trimmed and moved between tracks.") }
    Accordion(Icons.Filled.IosShare, "Export") { BodyText("Open the \u22EE menu in the editor and choose Export for PDF, slideshow PDF, GIF, edit bundles or a .PVF backup.") }
    }
  }
}

@Composable
fun FaqContent() {
  Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
    TileGroup {
    Accordion(Icons.Filled.Movie, "What is a shot?", open0 = true, divider = false) { BodyText("One picture in your animatic. Each shot has a length, an optional camera move, dialogue and notes.") }
    Accordion(Icons.Filled.Timer, "What do the timeline buttons do?") {
        BodyText("Find these under the gear button, Options:")
        MiniRow(Icons.Filled.SwapHoriz, "Move later shots", "When you change a shot's length, the shots after it move too.")
        MiniRow(Icons.Filled.Adjust, "Snap", "Edges stick to markers and sound.")
        MiniRow(Icons.Filled.Flag, "Beat marker", "Drops a marker at the playhead to line things up.")
        MiniRow(Icons.Filled.PauseCircle, "Hold marker", "Marks a pause.")
        MiniRow(Icons.Filled.Repeat, "Loop", "Replays when it reaches the end.")
    }
    Accordion(Icons.Filled.Storage, "Where are my storyboards kept?") { BodyText("On this device, in PreViz's private storage. Export a .PVF backup from the editor's \u22EE menu to keep a copy elsewhere.") }
    Accordion(Icons.Filled.Restore, "How do I restore a backup?") { BodyText("Tap New on Home, choose Open, and pick your .PVF backup or PDF file.") }
    Accordion(Icons.Filled.Visibility, "How do I show or hide editor tools?") { BodyText("Open the \u22EE menu in the editor. Workspace has quick toggles and presets for the toolbar, panel strip, layers and more.") }
    Accordion(Icons.Filled.GraphicEq, "Can I build panels from audio?") { BodyText("Yes. Choose Audio when creating a storyboard. Quick animatic imports an .mp3 or .wav and creates timed blank panels you can sketch over.") }
    }
  }
}
