package com.previz.app.screens.components

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.foundation.LocalIndication
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.awaitEachGesture
import androidx.compose.foundation.gestures.awaitFirstDown
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Lightbulb
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.layout.layout
import androidx.compose.ui.unit.Constraints
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlin.math.roundToInt
import com.previz.app.ui.theme.Blue
import com.previz.app.ui.theme.GripDots
import com.previz.app.ui.theme.Muted
import com.previz.app.ui.theme.ScaleToDevice
import com.previz.app.ui.theme.SliderFill
import com.previz.app.ui.theme.SliderKnob
import com.previz.app.ui.theme.SliderKnobIcon
import com.previz.app.ui.theme.SliderLabel
import com.previz.app.ui.theme.SliderTrack
import com.previz.app.ui.theme.Style
import com.previz.app.ui.theme.Surface2
import com.previz.app.ui.theme.mono
import com.previz.app.ui.theme.panelSurface

private val SelectedFill: Color get() = if (Style.blue) Color(0xFF27379E) else mono(Color(0xFF222A66))
private val SelectedIcon: Color get() = if (Style.blue) Color(0xFFB4C0FF) else mono(Color(0xFF8C95FF))

/** A floating, rounded group of tool buttons laid out in a row. [ring] outlines it for the tour. [float] adds a grip that lights up while it is moved. */
@Composable
fun PillRow(
    modifier: Modifier = Modifier,
    ring: Boolean = false,
    scroll: Boolean = false,
    float: MoveState? = null,
    content: @Composable RowScope.() -> Unit
) {
    val shape = RoundedCornerShape(24.dp)
    ScaleToDevice {
        Row(
            modifier
                .panelSurface(shape, ring)
                .then(if (scroll) Modifier.horizontalScroll(rememberScrollState()) else Modifier)
                .padding(horizontal = 4.dp, vertical = 3.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            if (float != null) GripDots(float)
            content()
        }
    }
}


/** Round icon button used inside the pills. Selected buttons pop in and take the style's highlight. */
@Composable
fun ToolButton(
    icon: ImageVector,
    description: String,
    selected: Boolean = false,
    ring: Boolean = false,
    size: Dp = 38.dp,
    onClick: () -> Unit
) {
    val source = remember { MutableInteractionSource() }
    val pressed by source.collectIsPressedAsState()
    val scale by animateFloatAsState(if (pressed) 0.86f else 1f, spring(dampingRatio = 0.55f, stiffness = 700f), label = "toolPress")
    val fill by animateColorAsState(if (selected) SelectedFill else Color.Transparent, label = "toolFill")
    val tint by animateColorAsState(if (selected) SelectedIcon else Color.White, label = "toolTint")
    val pop = remember { Animatable(1f) }
    LaunchedEffect(selected) {
        if (selected) {
            pop.snapTo(0.78f)
            pop.animateTo(1f, spring(dampingRatio = 0.38f, stiffness = 520f))
        }
    }
    HoldBox(description,
        Modifier
            .size(size)
            .graphicsLayer { scaleX = scale * pop.value; scaleY = scale * pop.value }
            .clip(CircleShape)
            .drawBehind { drawRect(fill) }
            .then(
                when {
                    ring -> Modifier.border(2.dp, Blue, CircleShape)
                    else -> Modifier
                }
            )
            .clickable(interactionSource = source, indication = LocalIndication.current, onClick = onClick),
        contentAlignment = Alignment.Center
    ) {
        Icon(icon, description, tint = tint, modifier = Modifier.size(21.dp))
    }
}

/** Stand-alone round button with its own backdrop, such as Back and the workspace menu. */
@Composable
fun RoundButton(icon: ImageVector, description: String, highlighted: Boolean = false, onClick: () -> Unit) {
    val source = remember { MutableInteractionSource() }
    val pressed by source.collectIsPressedAsState()
    val scale by animateFloatAsState(if (pressed) 0.88f else 1f, spring(dampingRatio = 0.55f, stiffness = 700f), label = "roundPress")
    val turn by animateFloatAsState(if (highlighted) 90f else 0f, spring(dampingRatio = 0.7f, stiffness = 400f), label = "roundTurn")
    HoldBox(description,
        Modifier
            .size(40.dp)
            .graphicsLayer { scaleX = scale; scaleY = scale }
            .then(
                if (highlighted) Modifier.clip(CircleShape).background(Blue).border(1.dp, Blue, CircleShape)
                else Modifier.panelSurface(CircleShape)
            )
            .clickable(interactionSource = source, indication = LocalIndication.current, onClick = onClick),
        contentAlignment = Alignment.Center
    ) {
        Icon(icon, description, tint = Color.White, modifier = Modifier.size(21.dp).graphicsLayer { rotationZ = turn })
    }
}

/** Colour swatch that sits at the end of the right pill. */
@Composable
fun ColorDot(color: Int, ring: Boolean = false, modifier: Modifier = Modifier, onClick: () -> Unit) {
    Box(modifier.size(38.dp), contentAlignment = Alignment.Center) {
        Box(
            Modifier
                .size(if (ring) 30.dp else 26.dp)
                .clip(CircleShape)
                .background(Color(color))
                .border(2.dp, if (ring) Blue else Color.White, CircleShape)
                .clickable(onClick = onClick)
        )
    }
}

/**
 * The one slider look of the app (horizontal): a thick rounded track, a blue fill and a round knob that can carry an icon.
 * The right end of the track is the maximum and the value is written inside the track. Leave [length] unspecified to
 * fill the width it is given (use it with Modifier.weight or fillMaxWidth).
 */
@Composable
fun HPillSlider(
    value: Float, onChange: (Float) -> Unit, icon: ImageVector?, description: String, length: Dp = Dp.Unspecified,
    modifier: Modifier = Modifier, valueLabel: ((Float) -> String)? = null,
    thickness: Dp = 34.dp, knob: Dp = 34.dp, onActive: ((Boolean) -> Unit)? = null
) {
    val cb by rememberUpdatedState(onChange)
    val onActiveCb by rememberUpdatedState(onActive)
    androidx.compose.runtime.DisposableEffect(Unit) { onDispose { onActiveCb?.invoke(false) } }
    val density = LocalDensity.current
    val knobPx = with(density) { knob.toPx() }
    var pressed by remember { mutableStateOf(false) }
    val knobScale by animateFloatAsState(if (pressed) 1.18f else 1f, spring(dampingRatio = 0.6f, stiffness = 600f), label = "hKnobScale")
    BoxWithConstraints(
        modifier
            .then(if (length != Dp.Unspecified) Modifier.width(length) else Modifier.fillMaxWidth())
            .height(thickness)
            .clip(RoundedCornerShape(thickness / 2))
            .background(SliderTrack)
    ) {
        val lengthPx = with(density) { (if (length != Dp.Unspecified) length else maxWidth).toPx() }
        val travel = (lengthPx - knobPx).coerceAtLeast(1f)
        val left = value.coerceIn(0f, 1f) * travel
        Box(
            Modifier
                .fillMaxSize()
                .pointerInput(travel) {
                    awaitEachGesture {
                        val down = awaitFirstDown(requireUnconsumed = false)
                        pressed = true
                        onActiveCb?.invoke(true)
                        cb(((down.position.x - knobPx / 2f) / travel).coerceIn(0f, 1f))
                        down.consume()
                        while (true) {
                            val ev = awaitPointerEvent()
                            val c = ev.changes.firstOrNull { it.id == down.id } ?: break
                            if (!c.pressed) break
                            cb(((c.position.x - knobPx / 2f) / travel).coerceIn(0f, 1f))
                            c.consume()
                        }
                        pressed = false
                        onActiveCb?.invoke(false)
                    }
                }
        )
        Box(
            Modifier
                .align(Alignment.CenterStart)
                .fillMaxHeight()
                .width(with(density) { (left + knobPx).toDp() })
                .clip(RoundedCornerShape(knob / 2))
                .background(SliderFill)
        )
        // the value always shows inside the track, on the side away from the knob, so it is readable without dragging
        if (valueLabel != null) {
            Text(
                valueLabel(value), fontSize = 11.sp, fontWeight = FontWeight.Bold, color = SliderLabel, maxLines = 1,
                modifier = Modifier
                    .align(if (value > 0.5f) Alignment.CenterStart else Alignment.CenterEnd)
                    .padding(horizontal = 10.dp)
            )
        }
        Box(
            Modifier
                .offset { IntOffset(left.roundToInt(), with(density) { ((thickness - knob) / 2).roundToPx() }) }
                .size(knob)
                .graphicsLayer { scaleX = knobScale; scaleY = knobScale }
                .clip(CircleShape)
                .background(SliderKnob),
            contentAlignment = Alignment.Center
        ) {
            if (icon != null) Icon(icon, description, tint = SliderKnobIcon, modifier = Modifier.size(knob * 0.54f))
        }
    }
}

/**
 * The horizontal pill slider turned upright: a thick rounded track, a blue fill that rises from the bottom, a round knob
 * that can carry an icon, and the value written (turned sideways) inside the track on the side away from the knob.
 * The top of the track is the maximum.
 */
@Composable
fun VPillSlider(
    value: Float, onChange: (Float) -> Unit, icon: ImageVector?, description: String, length: Dp,
    modifier: Modifier = Modifier, valueLabel: ((Float) -> String)? = null,
    thickness: Dp = 34.dp, knob: Dp = 34.dp, onActive: ((Boolean) -> Unit)? = null,
    /** True: the track takes the width it is given (a tall capsule) instead of a fixed [thickness]. */
    wide: Boolean = false,
    /** A short name written upright inside the track, before the value ("Tolerance 91"). */
    label: String? = null
) {
    val cb by rememberUpdatedState(onChange)
    val onActiveCb by rememberUpdatedState(onActive)
    androidx.compose.runtime.DisposableEffect(Unit) { onDispose { onActiveCb?.invoke(false) } }
    val density = LocalDensity.current
    val knobPx = with(density) { knob.toPx() }
    val lengthPx = with(density) { length.toPx() }
    val travel = (lengthPx - knobPx).coerceAtLeast(1f)
    val top = (1f - value.coerceIn(0f, 1f)) * travel
    var pressed by remember { mutableStateOf(false) }
    val knobScale by animateFloatAsState(if (pressed) 1.18f else 1f, spring(dampingRatio = 0.6f, stiffness = 600f), label = "vKnobScale")
    Box(
        modifier
            .then(if (wide) Modifier.fillMaxWidth() else Modifier.width(thickness))
            .height(length)
            .clip(RoundedCornerShape(if (wide) 22.dp else thickness / 2))
            .background(SliderTrack)
    ) {
        Box(
            Modifier
                .fillMaxSize()
                .pointerInput(travel) {
                    awaitEachGesture {
                        val down = awaitFirstDown(requireUnconsumed = false)
                        pressed = true
                        onActiveCb?.invoke(true)
                        cb((1f - (down.position.y - knobPx / 2f) / travel).coerceIn(0f, 1f))
                        down.consume()
                        while (true) {
                            val ev = awaitPointerEvent()
                            val c = ev.changes.firstOrNull { it.id == down.id } ?: break
                            if (!c.pressed) break
                            cb((1f - (c.position.y - knobPx / 2f) / travel).coerceIn(0f, 1f))
                            c.consume()
                        }
                        pressed = false
                        onActiveCb?.invoke(false)
                    }
                }
        )
        Box(
            Modifier
                .align(Alignment.BottomCenter)
                .fillMaxWidth()
                .height(with(density) { (lengthPx - top).toDp() })
                .clip(RoundedCornerShape(topStart = knob / 2, topEnd = knob / 2))
                .background(SliderFill)
        )
        // a named slider writes "Name value" upright inside the track, from the far end, on the side away from the knob
        if (label != null) {
            Box(
                Modifier
                    .align(if (value > 0.5f) Alignment.BottomCenter else Alignment.TopCenter)
                    .padding(vertical = 8.dp)
                    .layout { m, c ->
                        // measure the text flat, then report it turned: its width becomes the track height it needs
                        val pl = m.measure(Constraints())
                        layout(pl.height, pl.width) {
                            pl.placeWithLayer(-(pl.width - pl.height) / 2, (pl.width - pl.height) / 2) { rotationZ = -90f }
                        }
                    }
            ) {
                Text(
                    if (valueLabel != null) "$label  ${valueLabel(value)}" else label,
                    fontSize = 10.sp, fontWeight = FontWeight.Bold, color = SliderLabel, maxLines = 1, softWrap = false
                )
            }
        } else if (valueLabel != null) {
            Box(
                Modifier
                    .align(if (value > 0.5f) Alignment.BottomCenter else Alignment.TopCenter)
                    .padding(vertical = 24.dp)
                    .graphicsLayer { rotationZ = -90f }
            ) {
                Text(
                    valueLabel(value), fontSize = 11.sp, fontWeight = FontWeight.Bold, color = SliderLabel,
                    maxLines = 1, softWrap = false
                )
            }
        }
        Box(
            Modifier
                .align(Alignment.TopCenter)
                .offset { IntOffset(0, top.roundToInt()) }
                .size(knob)
                .graphicsLayer { scaleX = knobScale; scaleY = knobScale }
                .clip(CircleShape)
                .background(SliderKnob),
            contentAlignment = Alignment.Center
        ) {
            if (icon != null) Icon(icon, description, tint = SliderKnobIcon, modifier = Modifier.size(knob * 0.54f))
        }
    }
}

/** Where on screen the thing a tour step points at is, so the tip card can sit away from it. */
enum class TourSpot { Top, Bottom, Left, Right, Center }

/**
 * One tour step. [land] and [port] say where the highlighted part is in landscape and in portrait; when either is given the
 * card moves to the opposite side of the screen so it never covers what it talks about. [narrow] is the wording for
 * portrait, where the layout differs from landscape.
 */
class TourStep(
    val id: String, val title: String, val body: String, val fromLeft: Boolean,
    val land: TourSpot? = null, val port: TourSpot? = null, val narrow: String? = null
) {
    val placed: Boolean get() = land != null || port != null
    fun bodyFor(portrait: Boolean): String = if (portrait && narrow != null) narrow else body
    fun spotFor(portrait: Boolean): TourSpot = (if (portrait) port else land) ?: TourSpot.Center
}

/**
 * The first-time tour. Each step has an [TourStep.id]; the editor outlines the matching button or bar while the step
 * is showing (brush, eraser, sliders, layers, color, toolbar, strip). Steps without a matching bar just show the card.
 */
val EditorTour = listOf(
    TourStep("welcome", "Welcome to your canvas", "A quick tour of the tools, under a minute. Skip it any time. You can play it again from the \u22EE menu with Show tour.", false),
    TourStep("brush", "Brush tool", "Draw on the canvas with your finger or stylus. Tap the brush again to open the Brushes panel: your brushes, the library, stickman assets and imports.", false),
    TourStep("eraser", "Eraser", "Switch to the eraser to rub out ink. It uses the same size slider as the brush.", false),
    TourStep("sliders", "Size and opacity", "The top slider sets brush size, the one under it sets opacity. The value shows inside each slider, and a dot in the middle of the canvas shows the size and opacity while you drag. Hold the bar for a moment to move it.", true),
    TourStep("layers", "Layers", "Open the layer drawer to add, hide, lock and blend layers. Keep sketch, ink and color on separate layers so you can fix one without touching the rest.", false),
    TourStep("color", "Color", "Tap the circle to open the color picker: a saturation square and hue ribbon, shades, harmony colors, your swatches and recent colors, a hex field, and Pick from canvas to take a color from the picture. The color is used by the brush, fill and lasso.", false),
    TourStep("toolbar", "Top toolbar", "Save, share, filters, the + menu (shapes, symmetry, guidelines, gradient, text, light table, navigator), import, fill, perspective grid, transform, selection, lasso, smudge and the camera.", true),
    TourStep("strip", "Panel strip", "The first button on top of the timeline hides or shows the panel strip. Undo and redo sit beside it.", true),
    TourStep("gestures", "Touch gestures", "Pinch to zoom and rotate, and the canvas snaps level. A two finger tap undoes and a three finger tap redoes. Press and hold on the canvas for the pie menu: undo, redo, eraser, flip and lasso fill. A three finger double tap hides every tool (Zen mode).", false),
    TourStep("mode", "Modes", "PreViz opens in Animatic: timing, camera moves and audio sit beside your drawing tools. Everything else lives behind the \u22EE menu.", false),
    TourStep("menu", "The \u22EE menu", "Workspace, panel actions, flips, Zen mode, Artwork Playback, Drawing Settings (stylus, curve tool, gestures, stabilizer, with a help button), Project structure, Export and Save.", false),
    TourStep("floating", "Everything floats", "Hold any bar or panel for a moment, then drag to place it where it suits you. They also scale to your device. Reset floating positions in the \u22EE menu puts them all back.", false),
    TourStep("done", "You are ready", "Tour again any time from the \u22EE menu with Show tour. Home, Help, Basic tips has more, and the ? button in Drawing Settings explains every option.", false)
)

/**
 * The tour for Animatic mode: shots, the preview, the tools, size and opacity, layers and menu, the shot panel and the
 * timeline. It reads differently in portrait and landscape, and the card steps aside from whatever is highlighted.
 */
val AtcTour = listOf(
    TourStep("welcome", "Welcome to PreViz", "You build an animatic here: a row of drawings (shots) played in order with timing, camera moves and sound. This takes about a minute. You can skip it, and replay it any time from the \u22EE menu with Show tour.", false, TourSpot.Center, TourSpot.Center),
    TourStep("tshots", "1. Your shots", "Each shot is one picture. The strip along the bottom lists them in order. Tap a shot to work on it, and tap + to add the next one.", false, TourSpot.Bottom, TourSpot.Bottom,
        narrow = "Each shot is one picture. The strip above the tabs lists them in order. Tap a shot to work on it, and tap + Shot to add the next one."),
    TourStep("tprev", "2. Preview and play", "This is what the viewer sees. The big play button plays everything so far, and the loop button repeats it. The clock shows where you are.", false, TourSpot.Bottom, TourSpot.Bottom),
    TourStep("atools", "3. Drawing tools", "The rail on the left holds the brush, eraser, lasso, fill, color, shapes and more. Tap the brush again for the Brushes panel. Press and hold any icon to see its name.", false, TourSpot.Left, TourSpot.Top,
        narrow = "The row at the top holds the brush, eraser, lasso, fill and color, and the more button opens shapes, transform and the rest. Tap the brush again for the Brushes panel. Press and hold any icon to see its name."),
    TourStep("asize", "4. Size and opacity", "The upright pill on the right sets brush size and opacity. The value shows inside each bar. Drag, or tap anywhere along it.", false, TourSpot.Right, TourSpot.Top,
        narrow = "The pill at the top right sets brush size and opacity. The value shows inside each bar. Drag, or tap anywhere along it."),
    TourStep("ttop", "5. Undo, layers and menu", "Undo and redo, Layers (add, hide, lock and blend) and the menu sit in the top right. The menu has Export, Drawing Settings, Project structure, Show tour and Help. Your work saves by itself.", false, TourSpot.Top, TourSpot.Top,
        narrow = "Undo and redo and the menu sit in the top bar. Layers is the round button just under it (add, hide, lock and blend). The menu has Export, Drawing Settings, Project structure, Show tour and Help. Your work saves by itself."),
    TourStep("tinspect", "6. Shot details", "The Shot button beside the timeline button opens a panel to set how long the shot lasts, add a camera move (pan, zoom or tilt), and type dialogue or notes.", false, TourSpot.Top, TourSpot.Bottom,
        narrow = "The Shot tab at the bottom opens the shot details: how long the shot lasts, a camera move (pan, zoom or tilt), and dialogue or notes."),
    TourStep("ttime", "7. Timeline and sound", "Shots sit in time order. Drag the edge of a shot to change its length. Options has Snap, which makes edges stick to markers and sound. Use the mic to record voice over or sound effects.", false, TourSpot.Bottom, TourSpot.Bottom),
    TourStep("tgest", "8. Touch gestures", "Pinch to zoom and rotate, and the canvas snaps level. A two finger tap undoes and a three finger tap redoes. Press and hold on the canvas for the pie menu. A three finger double tap hides every tool (Zen mode).", false, TourSpot.Center, TourSpot.Center),
    TourStep("tmodes", "9. Modes and settings", "The \u22EE menu holds export, layout and help. Drawing Settings has pen mode, pressure, the curve tool, gestures and the stabilizer, and its ? button explains every option.", false, TourSpot.Top, TourSpot.Top),
    TourStep("tdone", "You are ready", "Start with one shot: draw, press play. Help on the Home screen has a quick start and a short glossary.", false, TourSpot.Center, TourSpot.Center)
)

/** The "1 of 13" tip card. Next walks the tour, Skip all and the close button end it. */
@Composable
fun TourCard(steps: List<TourStep>, step: Int, onNext: () -> Unit, onSkip: () -> Unit, modifier: Modifier = Modifier) {
    ScaleToDevice { TourCardBody(steps, step, onNext, onSkip, modifier) }
}

@Composable
private fun TourCardBody(steps: List<TourStep>, step: Int, onNext: () -> Unit, onSkip: () -> Unit, modifier: Modifier) {
    val s = steps[step]
    val shape = RoundedCornerShape(20.dp)
    val enter = remember(step) { Animatable(0f) }
    LaunchedEffect(step) { enter.animateTo(1f, spring(dampingRatio = 0.72f, stiffness = 420f)) }
    Column(
        modifier
            .width(268.dp)
            .graphicsLayer {
                alpha = enter.value.coerceIn(0f, 1f)
                translationY = (1f - enter.value) * 14.dp.toPx()
                scaleX = 0.94f + 0.06f * enter.value
                scaleY = 0.94f + 0.06f * enter.value
            }
            .panelSurface(shape, base = Surface2)
            .padding(16.dp)
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Icon(Icons.Filled.Lightbulb, null, tint = Blue, modifier = Modifier.size(22.dp))
            Spacer(Modifier.width(10.dp))
            Text(s.title, fontSize = 16.sp, fontWeight = FontWeight.Bold, color = Color.White, modifier = Modifier.weight(1f))
            Icon(Icons.Filled.Close, "Close tips", tint = Color(0xFFCFCFD6), modifier = Modifier.size(22.dp).clickable(onClick = onSkip))
        }
        val portrait = androidx.compose.ui.platform.LocalConfiguration.current.screenWidthDp < 600
        Text(s.bodyFor(portrait), fontSize = 13.sp, color = Color(0xFFB8B8C2), lineHeight = 19.sp, modifier = Modifier.padding(top = 10.dp))
        // progress bar and "3 of 13"; dots would not fit with this many steps
        val progress by animateFloatAsState((step + 1f) / steps.size, spring(stiffness = 500f), label = "tourProgress")
        Box(Modifier.padding(top = 14.dp).fillMaxWidth().height(4.dp).clip(CircleShape).background(Color(0x33FFFFFF))) {
            Box(Modifier.fillMaxWidth(progress).height(4.dp).clip(CircleShape).background(Blue))
        }
        Row(Modifier.padding(top = 12.dp), verticalAlignment = Alignment.CenterVertically) {
            Column {
                Text("${step + 1} of ${steps.size}", fontSize = 12.sp, fontWeight = FontWeight.Bold, color = Color(0xFFCFCFD6))
                if (step < steps.lastIndex) {
                    Text("Skip all", fontSize = 12.sp, color = Muted, modifier = Modifier.padding(top = 4.dp).clickable(onClick = onSkip))
                }
            }
            Spacer(Modifier.weight(1f))
            Box(
                Modifier.clip(RoundedCornerShape(20.dp)).background(Blue).clickable(onClick = onNext).padding(horizontal = 26.dp, vertical = 10.dp)
            ) {
                Text(if (step == steps.lastIndex) "Done" else "Next", fontSize = 14.sp, fontWeight = FontWeight.Bold, color = Color.White)
            }
        }
    }
}

