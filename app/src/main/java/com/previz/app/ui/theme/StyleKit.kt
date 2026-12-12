package com.previz.app.ui.theme

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.background
import androidx.compose.foundation.LocalIndication
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.compositionLocalOf
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.Dp
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.previz.app.screens.components.MoveState
import com.previz.app.screens.components.compose

/** The looks of the app. Light or dark still comes from the Theme sheet. */
enum class UiStyle(val key: String, val label: String, val blurb: String) {
    CLASSIC("classic", "Classic", "The original PreViz look"),
    MONO("mono", "Monochrome", "Black, white and gray only, no color"),
    BLUE("blue", "Blue", "Navy surfaces with vivid blue sliders, switches and highlights");

    companion object {
        fun from(key: String?): UiStyle = values().firstOrNull { it.key == key } ?: CLASSIC
    }
}

/** Global, observable style choice. Colour getters in Theme.kt read it, so every screen follows it. */
object Style {
    var current by mutableStateOf(UiStyle.CLASSIC)
    val mono: Boolean get() = current == UiStyle.MONO
    val blue: Boolean get() = current == UiStyle.BLUE
}

// ---- slider and track colours: one place, so the Blue style can recolour every slider ------------------------------

/** The empty part of a slider track, and the hairline colour of the editor bars. */
val SliderTrack: Color get() = if (Style.blue) Color(0xFF16204F) else Color(0xFF26262E)
/** The filled part of a slider track. */
val SliderFill: Color get() = if (Style.blue) Color(0xFF3D5AFE) else mono(Color(0xFF3A3F66))
val SliderKnob: Color get() = if (Style.blue) Color(0xFFDCE2FF) else Color(0xFFECECF2)
val SliderKnobIcon: Color get() = if (Style.blue) Color(0xFF1A237E) else PillBase
/** The number written inside a slider track. */
val SliderLabel: Color get() = if (Style.blue) Color.White else mono(Color(0xFFD6D9F2))

// ---- device scale ----------------------------------------------------------------------------------------------

/**
 * How much the floating bars and cards grow or shrink for the device they are installed on.
 * 1.0 is a normal phone (360dp wide). It follows the smallest side of the screen, so turning the device does not
 * change it. Small phones get slightly smaller panels, tablets get up to 45% bigger ones.
 */
@Composable
fun deviceScale(): Float {
    val sw = LocalConfiguration.current.smallestScreenWidthDp
    return (1f + (sw - 360f) / 360f * 0.3f).coerceIn(0.88f, 1.1f)
}

/** Set inside a scaled panel so a card inside another card is not scaled twice. */
val LocalScaledPanel = compositionLocalOf { false }

/**
 * Lays [content] out with a density scaled by [deviceScale]. Every dp and sp inside, and every dp modifier handed in
 * from outside that is applied to a node inside, grows with it. That scales a whole floating bar or card in one place.
 */
@Composable
fun ScaleToDevice(maxScale: Float = 1.45f, content: @Composable () -> Unit) {
    val s = deviceScale().coerceAtMost(maxScale)
    val d = LocalDensity.current
    if (LocalScaledPanel.current || kotlin.math.abs(s - 1f) < 0.02f) {
        content()
    } else {
        CompositionLocalProvider(
            LocalDensity provides Density(d.density * s, d.fontScale),
            LocalScaledPanel provides true
        ) { content() }
    }
}

/** A size in dp, multiplied by the device scale. For sizes that are worked out outside a scaled panel. */
@Composable
fun fdp(v: Float): Dp = (v * deviceScale()).dp

/** Turns a color into its gray of the same brightness while the Monochrome style is on. Other styles keep the color. */
fun mono(c: Color): Color {
    if (Style.current != UiStyle.MONO) return c
    val l = 0.299f * c.red + 0.587f * c.green + 0.114f * c.blue
    return Color(l, l, l, c.alpha)
}

/**
 * The one surface every floating pill, card and menu uses.
 * Every style uses flat fills and a hairline edge. The colors come from the style.
 */
fun Modifier.panelSurface(shape: Shape, ring: Boolean = false, base: Color = PillBase): Modifier = this
    .clip(shape)
    .background(base)
    .border(if (ring) 2.dp else 1.dp, if (ring) Blue else OutlineLine, shape)

/** Fades and lifts a block in when it first appears. [delayMs] staggers siblings. */
@Composable
fun Modifier.riseIn(delayMs: Int = 0, rise: Float = 18f): Modifier {
    val t = remember { Animatable(0f) }
    LaunchedEffect(Unit) { t.animateTo(1f, tween(380, delayMillis = delayMs)) }
    return this.graphicsLayer {
        alpha = t.value
        translationY = (1f - t.value) * rise * density
    }
}

/** Small dot grip that tells the person a bar can be held and moved. It lights up while floating. */
@Composable
fun GripDots(move: MoveState, vertical: Boolean = false) {
    val tint by androidx.compose.animation.animateColorAsState(
        if (move.dragging) Blue else Color(0x66FFFFFF), label = "grip"
    )
    val dot = @Composable { Box(Modifier.size(3.dp).clip(CircleShape).background(tint)) }
    if (vertical) {
        Row(Modifier.padding(vertical = 2.dp), horizontalArrangement = androidx.compose.foundation.layout.Arrangement.spacedBy(3.dp)) {
            repeat(3) { dot() }
        }
    } else {
        Column(Modifier.padding(horizontal = 5.dp), verticalArrangement = androidx.compose.foundation.layout.Arrangement.spacedBy(3.dp)) {
            repeat(3) { dot() }
        }
    }
}

/** Lifts a bar slightly while it is being moved. */
@Composable
fun Modifier.floatLook(move: MoveState): Modifier {
    val s by animateFloatAsState(if (move.dragging) 1.05f else 1f, spring(dampingRatio = 0.6f, stiffness = 500f), label = "floatScale")
    val a by animateFloatAsState(if (move.dragging) 0.9f else 1f, tween(120), label = "floatAlpha")
    return this.graphicsLayer { scaleX = s; scaleY = s; alpha = a }
}

/** Text indicator shown while any bar or panel is being held and moved. */
@Composable
fun FloatChip(visible: Boolean, modifier: Modifier = Modifier) {
    AnimatedVisibility(
        visible = visible,
        modifier = modifier,
        enter = fadeIn(tween(140)) + slideInVertically(tween(200)) { -it },
        exit = fadeOut(tween(120)) + slideOutVertically(tween(160)) { -it }
    ) {
        ScaleToDevice {
            Row(
                Modifier.panelSurface(RoundedCornerShape(20.dp)).padding(horizontal = 14.dp, vertical = 7.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(Modifier.size(8.dp).clip(CircleShape).background(Blue))
                Spacer(Modifier.width(8.dp))
                Text("Floating", fontSize = 12.sp, fontWeight = FontWeight.Bold, color = Color.White)
                Text("  drag, then release to place", fontSize = 11.sp, color = Color(0xB3FFFFFF))
            }
        }
    }
}



/** One row of the workspace menu. [trailing] holds a switch or other control. */
@Composable
fun MenuRow(label: String, modifier: Modifier = Modifier, trailing: (@Composable () -> Unit)? = null, onClick: () -> Unit) {
    val source = remember { MutableInteractionSource() }
    Row(
        modifier
            .fillMaxWidth()
            .clickable(interactionSource = source, indication = LocalIndication.current, onClick = onClick)
            .padding(horizontal = 18.dp, vertical = 12.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(label, fontSize = 15.sp, color = Color.White, modifier = Modifier.weight(1f))
        trailing?.invoke()
    }
}

/** Card used on Home. A flat fill with a hairline edge. */
@Composable
fun Modifier.homeCard(shape: Shape): Modifier {
    val pal = LocalPalette.current
    return this.clip(shape).background(pal.card).border(1.dp, pal.outline, shape)
}
