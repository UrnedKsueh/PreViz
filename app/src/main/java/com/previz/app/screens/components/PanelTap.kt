package com.previz.app.screens.components

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.LocalIndication
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.graphicsLayer

/**
 * Tap for a panel (shot thumbnail): it dips while the finger is down and springs back with a bounce,
 * and when it becomes the selected panel it pops. Put it first in the modifier chain so the border scales too.
 */
@Composable
fun Modifier.panelTap(selected: Boolean = false, onClick: () -> Unit): Modifier {
    val source = remember { MutableInteractionSource() }
    val pressed by source.collectIsPressedAsState()
    val press by animateFloatAsState(if (pressed) 0.92f else 1f, spring(dampingRatio = 0.4f, stiffness = 500f), label = "panelPress")
    val pop = remember { Animatable(1f) }
    var first by remember { mutableStateOf(true) }
    LaunchedEffect(selected) {
        if (first) first = false
        else if (selected) {
            pop.snapTo(0.88f)
            pop.animateTo(1f, spring(dampingRatio = 0.3f, stiffness = 350f))
        }
    }
    return this
        .graphicsLayer { val sc = press * pop.value; scaleX = sc; scaleY = sc }
        .clickable(interactionSource = source, indication = LocalIndication.current, onClick = onClick)
}
