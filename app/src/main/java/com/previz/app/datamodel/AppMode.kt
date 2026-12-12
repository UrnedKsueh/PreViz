package com.previz.app.datamodel

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Dashboard
import androidx.compose.material.icons.filled.Gesture
import androidx.compose.material.icons.filled.Animation
import androidx.compose.material.icons.filled.Movie
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.previz.app.ui.theme.Blue
import com.previz.app.datasource.Docker
import com.previz.app.ui.theme.Muted
import com.previz.app.datasource.WorkspaceConfig
import com.previz.app.screens.components.compose

/**
 * The four ways to work in the editor: two drawing modes and two animation modes.
 * A mode is a ready-made workspace: which docks are on, which toolbar tools are hidden, and a few editor defaults.
 * Everything can still be tweaked afterwards in the menu (Workspace and Toolbar tools).
 */
enum class AppMode(val key: String, val label: String, val blurb: String, val icon: ImageVector) {
    SIMPLE("simple", "Simple", "Just draw: brush, eraser, lasso, fill and color", Icons.Filled.Gesture),
    STUDIO("studio", "Studio", "Every tool, the layer drawer and all panels", Icons.Filled.Dashboard),
    ANIMATIC("animatic", "Animatic", "Timing, camera moves, captions and audio, with every Studio drawing tool", Icons.Filled.Movie),
    ANIMATION("animation", "Animation", "Onion skin, looping and short holds for frame by frame work", Icons.Filled.Animation);

    /** Every mode uses the app blue, so the accent never changes between modes. */
    val accent: androidx.compose.ui.graphics.Color? get() = null

    /** Docks that are switched on in this mode. */
    fun workspace(): WorkspaceConfig = when (this) {
        SIMPLE -> WorkspaceConfig(setOf(Docker.TOOLS), setOf(Docker.TOOLS), label)
        STUDIO -> WorkspaceConfig(
            setOf(Docker.TOOLS, Docker.TIMELINE, Docker.LAYERS, Docker.CAMERA, Docker.CAPTIONS, Docker.AUDIO, Docker.PERSPECTIVE, Docker.INSPECTOR),
            setOf(Docker.TOOLS, Docker.TIMELINE), label
        )
        ANIMATIC -> WorkspaceConfig(
            setOf(Docker.TOOLS, Docker.TIMELINE, Docker.LAYERS, Docker.CAMERA, Docker.CAPTIONS, Docker.AUDIO, Docker.PERSPECTIVE, Docker.INSPECTOR),
            setOf(Docker.TOOLS, Docker.TIMELINE, Docker.AUDIO), label
        )
        ANIMATION -> WorkspaceConfig(
            setOf(Docker.TOOLS, Docker.TIMELINE, Docker.LAYERS),
            setOf(Docker.TOOLS, Docker.TIMELINE, Docker.LAYERS), label
        )
    }

    /** Toolbar tool ids (see ToolbarTools) that are hidden in this mode. */
    fun hiddenTools(): Set<String> = when (this) {
        SIMPLE -> setOf("filters", "plus", "guides", "transform", "selection", "move", "lasso", "smudge", "camera")
        STUDIO -> emptySet()
        ANIMATIC -> emptySet()
        ANIMATION -> setOf("filters", "guides", "camera", "import")
    }

    /** Onion skin: on for Animation, off for Simple, left as it is otherwise. */
    val onion: Boolean? get() = when (this) { ANIMATION -> true; SIMPLE -> false; else -> null }

    /** Loop playback: on for Animation, left as it is otherwise. */
    val loop: Boolean? get() = if (this == ANIMATION) true else null

    /** Whether the big multi-track timeline opens by itself: Animatic yes, Simple and Animation no. */
    val expandTimeline: Boolean? get() = when (this) { ANIMATIC -> true; SIMPLE, ANIMATION -> false; else -> null }

    companion object {
        /** This app only has Animatic mode (with the Studio tools merged in), whatever an old setting says. */
        @Suppress("UNUSED_PARAMETER")
        fun from(key: String?): AppMode = ANIMATIC
    }
}

/** The mode switch: a dropdown listing the four modes, each with a one line description. */
@Composable
fun ModeDropdown(current: AppMode, expanded: Boolean, onDismiss: () -> Unit, onPick: (AppMode) -> Unit) {
    DropdownMenu(expanded = expanded, onDismissRequest = onDismiss) {
        AppMode.values().forEach { m ->
            DropdownMenuItem(
                leadingIcon = { Icon(m.icon, null) },
                text = {
                    Column {
                        Text(m.label, fontSize = 14.sp, fontWeight = FontWeight.Bold)
                        Text(m.blurb, fontSize = 11.sp, color = Muted, modifier = Modifier.padding(top = 1.dp))
                    }
                },
                trailingIcon = { if (m == current) Icon(Icons.Filled.Check, null, tint = Blue) },
                onClick = { onPick(m) }
            )
        }
    }
}
