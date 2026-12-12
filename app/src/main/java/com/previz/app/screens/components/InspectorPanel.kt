package com.previz.app.screens.components

import com.previz.app.datamodel.seconds
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.relocation.BringIntoViewRequester
import androidx.compose.foundation.relocation.bringIntoViewRequester
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.text.TextRange
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.text.input.TextFieldValue
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.previz.app.datamodel.CamBox
import com.previz.app.datamodel.CamMoves
import com.previz.app.datamodel.CameraAngles
import com.previz.app.ui.theme.Danger
import com.previz.app.ui.theme.Muted
import com.previz.app.datamodel.Panel
import com.previz.app.datamodel.Project
import com.previz.app.ui.theme.SceneColors
import com.previz.app.datamodel.ShotTypes
import com.previz.app.ui.theme.Surface2
import com.previz.app.datamodel.Transitions

/**
 * A text field where the whole box is tappable (not just the thin line of text), so it can be focused when empty.
 * The text is kept in local state so the cursor does not jump while the change travels through the project,
 * and the field scrolls itself into view when the keyboard opens.
 */
@OptIn(androidx.compose.foundation.ExperimentalFoundationApi::class)
@Composable
fun SmallField(
    value: String, onChange: (String) -> Unit, hint: String, modifier: Modifier = Modifier,
    singleLine: Boolean = false, fontSize: androidx.compose.ui.unit.TextUnit = 14.sp
) {
    var tf by remember { mutableStateOf(TextFieldValue(value)) }
    // another shot was picked, or the text was changed from somewhere else
    LaunchedEffect(value) { if (tf.text != value) tf = TextFieldValue(value, TextRange(value.length)) }
    val focus = remember { FocusRequester() }
    val bring = remember { BringIntoViewRequester() }
    val scope = rememberCoroutineScope()
    Box(
        modifier
            .heightIn(min = 44.dp)
            .clip(RoundedCornerShape(12.dp))
            .background(Surface2)
            .clickable(interactionSource = remember { MutableInteractionSource() }, indication = null) { focus.requestFocus() }
            .padding(horizontal = 12.dp, vertical = 12.dp)
            .bringIntoViewRequester(bring),
        contentAlignment = Alignment.CenterStart
    ) {
        if (tf.text.isEmpty()) Text(hint, fontSize = fontSize, color = Muted)
        BasicTextField(
            value = tf,
            onValueChange = {
                tf = it
                if (it.text != value) onChange(it.text)
            },
            modifier = Modifier.fillMaxWidth().focusRequester(focus)
                .onFocusChanged { if (it.isFocused) scope.launch { delay(300); bring.bringIntoView() } },
            textStyle = TextStyle(color = Color.White, fontSize = fontSize),
            cursorBrush = SolidColor(Color.White),
            singleLine = singleLine,
            keyboardOptions = KeyboardOptions(
                capitalization = KeyboardCapitalization.Sentences,
                imeAction = if (singleLine) ImeAction.Done else ImeAction.Default
            )
        )
    }
}

@Composable
fun ChipRow(items: List<String>, selected: String, onPick: (String) -> Unit) {
    Row(Modifier.horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(4.dp)) {
        items.forEach { SmallButton(it, on = it == selected) { onPick(it) } }
    }
}

@Composable
fun InspectorPanel(
    project: Project,
    panel: Panel,
    showCamera: Boolean,
    editing: Int,
    recording: Boolean,
    onEditing: (Int) -> Unit,
    onPerform: () -> Unit,
    onChange: (Panel) -> Unit
) {
    @Composable
    fun label(t: String) = Text(t.uppercase(), fontSize = 9.sp, color = Muted, fontWeight = FontWeight.Bold, modifier = Modifier.padding(top = 8.dp, bottom = 3.dp))

    Column(Modifier.verticalScroll(rememberScrollState())) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Text(panel.shot, fontSize = 14.sp, fontWeight = FontWeight.Bold, modifier = Modifier.weight(1f))
            Box(Modifier.size(12.dp).clip(CircleShape).background(SceneColors[panel.colorIndex % SceneColors.size]))
        }
        Text("${panel.act} / ${panel.scene}", fontSize = 12.sp, color = Muted)
        label("Group")
        Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
            SmallField(panel.act, { onChange(panel.copy(act = it)) }, "Act", Modifier.weight(1f))
            SmallField(panel.scene, { onChange(panel.copy(scene = it)) }, "Scene", Modifier.weight(1f))
            SmallField(panel.shot, { onChange(panel.copy(shot = it)) }, "Shot", Modifier.weight(1f))
        }
        Row(Modifier.padding(top = 6.dp), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
            SceneColors.forEachIndexed { i, c ->
                Box(
                    Modifier.size(20.dp).clip(CircleShape).background(c)
                        .clickable { onChange(panel.copy(colorIndex = i)) }
                        .then(if (panel.colorIndex == i) Modifier.background(Color.White.copy(alpha = 0.35f)) else Modifier)
                )
            }
        }
        label("Shot type")
        ChipRow(ShotTypes, panel.shotType) { onChange(panel.copy(shotType = it)) }
        label("Camera angle")
        ChipRow(CameraAngles, panel.angle) { onChange(panel.copy(angle = it)) }
        label("Duration, ${panel.frames} f, ${seconds(panel.frames, project.fps)} s")
        Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
            SmallButton("-12f") { onChange(panel.copy(frames = (panel.frames - 12).coerceAtLeast(1))) }
            SmallButton("-1f") { onChange(panel.copy(frames = (panel.frames - 1).coerceAtLeast(1))) }
            SmallButton("+1f") { onChange(panel.copy(frames = panel.frames + 1)) }
            SmallButton("+12f") { onChange(panel.copy(frames = panel.frames + 12)) }
        }
        label("Transition in")
        ChipRow(Transitions, panel.transition) { onChange(panel.copy(transition = it)) }
        if (showCamera) {
            label("Camera move")
            ChipRow(CamMoves, panel.camMove) { move ->
                val updated = when (move) {
                    "Zoom" -> panel.copy(camMove = move, camStart = CamBox(0.5f, 0.5f, 1f), camEnd = CamBox(0.5f, 0.5f, 0.6f), camKeys = emptyList())
                    "Pan" -> panel.copy(camMove = move, camStart = CamBox(0.35f, 0.5f, 0.7f), camEnd = CamBox(0.65f, 0.5f, 0.7f), camKeys = emptyList())
                    "Tilt" -> panel.copy(camMove = move, camStart = CamBox(0.5f, 0.35f, 0.7f), camEnd = CamBox(0.5f, 0.65f, 0.7f), camKeys = emptyList())
                    else -> panel.copy(camMove = move, camKeys = emptyList())
                }
                onChange(updated)
            }
            Row(Modifier.padding(top = 6.dp), horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                SmallButton("Edit start", Modifier.weight(1f), editing == 0) { onEditing(0) }
                SmallButton("Edit end", Modifier.weight(1f), editing == 1) { onEditing(1) }
            }
            Box(
                Modifier
                    .padding(top = 6.dp)
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(10.dp))
                    .background(if (recording) Color(0xFFB3282D) else Danger)
                    .clickable(onClick = onPerform)
                    .padding(vertical = 8.dp),
                contentAlignment = Alignment.Center
            ) {
                Text(if (recording) "Stop recording" else if (panel.camKeys.isEmpty()) "Perform" else "Perform again", fontSize = 12.sp, fontWeight = FontWeight.Bold)
            }
            if (panel.camKeys.isNotEmpty()) {
                SmallButton("Clear recorded move", Modifier.padding(top = 4.dp)) { onChange(panel.copy(camKeys = emptyList())) }
            }
        }
        label("Dialogue")
        SmallField(panel.character, { onChange(panel.copy(character = it)) }, "Character", Modifier.fillMaxWidth())
        SmallField(panel.dialogue, { onChange(panel.copy(dialogue = it)) }, "Line", Modifier.fillMaxWidth().padding(top = 4.dp))
        ToggleRow("Show caption in playback", panel.showCaption) { onChange(panel.copy(showCaption = it)) }
        label("Notes")
        SmallField(panel.notes, { onChange(panel.copy(notes = it)) }, "Action and notes", Modifier.fillMaxWidth())
    }
}
