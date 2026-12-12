package com.previz.app.screens.components

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.ChevronRight
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.Icon
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.previz.app.ui.theme.Blue
import com.previz.app.ui.theme.LocalPalette
import com.previz.app.ui.theme.Muted
import com.previz.app.ui.theme.PillBase
import com.previz.app.ui.theme.Surface3

/*
 * The Shapes and more list look, shared by every menu in the app.
 * Editor side (dark tool cards): ListGroup, ListRow, ListDivider, IconLead (ToolPanels.kt) plus the helpers below.
 * Home side (follows the theme palette): the Pal... helpers at the bottom of this file.
 */

// ---- editor side ----

/** A switch row in the list look, with an optional leading icon. */
@Composable
fun MenuSwitchRow(label: String, checked: Boolean, icon: ImageVector? = null, onChange: (Boolean) -> Unit) {
    Row(
        Modifier.fillMaxWidth().height(38.dp).clickable { onChange(!checked) }.padding(start = 12.dp, end = 6.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        if (icon != null) IconLead(icon)
        Text(label, fontSize = 13.sp, color = Color(0xFFD6D6DE), maxLines = 1, modifier = Modifier.weight(1f))
        Switch(
            checked = checked, onCheckedChange = onChange, colors = appSwitchColors(),
            modifier = Modifier.graphicsLayer { scaleX = 0.8f; scaleY = 0.8f }
        )
    }
}

/** A row of equal icon buttons with a short name under each, split by hairlines. Used for quick view actions. */
@Composable
fun MenuSegmentRow(items: List<AtcMenuItem>) {
    Row(Modifier.fillMaxWidth().height(52.dp)) {
        items.forEachIndexed { i, item ->
            if (i > 0) Box(Modifier.width(1.dp).height(52.dp).background(Color.White.copy(alpha = 0.06f)))
            Column(
                Modifier.weight(1f).height(52.dp)
                    .clickable(role = androidx.compose.ui.semantics.Role.Button, onClickLabel = item.label, onClick = item.onClick),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center
            ) {
                Icon(item.icon, null, tint = Color.White, modifier = Modifier.size(20.dp))
                Text(item.label, fontSize = 11.sp, color = Muted, maxLines = 1, softWrap = false, modifier = Modifier.padding(top = 3.dp))
            }
        }
    }
}

/** A short muted note that sits between list blocks. */
@Composable
fun MenuNote(text: String) {
    Text(text, fontSize = 12.sp, lineHeight = 16.sp, color = Muted, modifier = Modifier.padding(horizontal = 4.dp))
}

/** Back button for the title row of a card (the same 34dp square the tool cards use). */
@Composable
fun CardSquareButton(icon: ImageVector, label: String, onClick: () -> Unit) {
    Box(
        Modifier.size(34.dp).clip(RoundedCornerShape(8.dp)).background(Surface3).clickable(onClick = onClick),
        contentAlignment = Alignment.Center
    ) { Icon(icon, label, tint = Color.White, modifier = Modifier.size(18.dp)) }
}

/**
 * A small dropdown in the Shapes and more look: a rounded dark card with a 16sp title and one list block.
 * Fill [content] with ListRow and ListDivider.
 */
@Composable
fun ListPopup(expanded: Boolean, onDismiss: () -> Unit, title: String? = null, width: Dp = 220.dp, content: @Composable ColumnScope.() -> Unit) {
    DropdownMenu(
        expanded = expanded, onDismissRequest = onDismiss,
        shape = RoundedCornerShape(14.dp), containerColor = PillBase,
        modifier = Modifier.width(width)
    ) {
        Column(Modifier.padding(horizontal = 12.dp, vertical = 6.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            if (title != null) Text(title, fontSize = 16.sp, fontWeight = FontWeight.Bold, color = Color.White, maxLines = 1, overflow = TextOverflow.Ellipsis)
            ListGroup { content() }
        }
    }
}

// ---- home side (theme palette) ----

/** A rounded block whose rows are split by hairlines, in the current theme. */
@Composable
fun PalGroup(content: @Composable ColumnScope.() -> Unit) {
    val pal = LocalPalette.current
    Column(Modifier.fillMaxWidth().clip(RoundedCornerShape(10.dp)).background(pal.cardAlt)) { content() }
}

@Composable
fun PalDivider() {
    val pal = LocalPalette.current
    Box(Modifier.fillMaxWidth().height(1.dp).background(pal.text.copy(alpha = 0.07f)))
}

/** One compact 40dp row: icon, label, an optional hint on the right, then a tick or an arrow. */
@Composable
fun PalRow(
    icon: ImageVector,
    label: String,
    hint: String? = null,
    chevron: Boolean = false,
    on: Boolean = false,
    enabled: Boolean = true,
    onClick: () -> Unit
) {
    val pal = LocalPalette.current
    Row(
        Modifier.fillMaxWidth().height(40.dp)
            .background(if (on) Blue.copy(alpha = 0.22f) else Color.Transparent)
            .clickable(enabled = enabled, role = androidx.compose.ui.semantics.Role.Button, onClickLabel = label, onClick = onClick)
            .padding(horizontal = 12.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Icon(icon, null, tint = if (enabled) pal.text else pal.muted, modifier = Modifier.size(20.dp))
        Text(
            label, fontSize = 13.sp, color = if (enabled) pal.text else pal.muted,
            fontWeight = if (on) FontWeight.Bold else FontWeight.Normal, maxLines = 1, overflow = TextOverflow.Ellipsis,
            modifier = Modifier.weight(1f)
        )
        if (hint != null) Text(hint, fontSize = 12.sp, color = pal.muted, maxLines = 1)
        if (on) Icon(Icons.Filled.Check, null, tint = pal.text, modifier = Modifier.size(16.dp))
        if (chevron) Icon(Icons.Filled.ChevronRight, null, tint = pal.muted, modifier = Modifier.size(18.dp))
    }
}

@Composable
fun PalSwitchRow(icon: ImageVector, label: String, checked: Boolean, onChange: (Boolean) -> Unit) {
    val pal = LocalPalette.current
    Row(
        Modifier.fillMaxWidth().height(40.dp).clickable { onChange(!checked) }.padding(start = 12.dp, end = 6.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Icon(icon, null, tint = pal.text, modifier = Modifier.size(20.dp))
        Text(label, fontSize = 13.sp, color = pal.text, maxLines = 1, modifier = Modifier.weight(1f))
        Switch(
            checked = checked, onCheckedChange = onChange, colors = appSwitchColors(),
            modifier = Modifier.graphicsLayer { scaleX = 0.8f; scaleY = 0.8f }
        )
    }
}

/** The card title: 16sp bold, with the same 34dp back button the tool cards use when [onBack] is given. */
@Composable
fun PalTitle(title: String, onBack: (() -> Unit)? = null, actions: @Composable () -> Unit = {}) {
    val pal = LocalPalette.current
    Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
        if (onBack != null) PalSquareButton(Icons.AutoMirrored.Filled.ArrowBack, "Back", onBack)
        Text(title, fontSize = 16.sp, fontWeight = FontWeight.Bold, color = pal.text, maxLines = 1, modifier = Modifier.weight(1f))
        actions()
    }
}

@Composable
fun PalSquareButton(icon: ImageVector, label: String, onClick: () -> Unit) {
    val pal = LocalPalette.current
    Box(
        Modifier.size(34.dp).clip(RoundedCornerShape(8.dp)).background(pal.cardAlt).clickable(onClick = onClick),
        contentAlignment = Alignment.Center
    ) { Icon(icon, label, tint = pal.text, modifier = Modifier.size(18.dp)) }
}

/** A short muted note under or between list blocks. */
@Composable
fun PalNote(text: String, modifier: Modifier = Modifier) {
    val pal = LocalPalette.current
    Text(text, fontSize = 12.sp, lineHeight = 16.sp, color = pal.muted, modifier = modifier.padding(horizontal = 4.dp))
}

/** A small dropdown in the home look: theme card, 16sp title, one list block. */
@Composable
fun PalPopup(expanded: Boolean, onDismiss: () -> Unit, title: String, width: Dp = 220.dp, content: @Composable ColumnScope.() -> Unit) {
    val pal = LocalPalette.current
    DropdownMenu(
        expanded = expanded, onDismissRequest = onDismiss,
        shape = RoundedCornerShape(14.dp), containerColor = pal.card,
        modifier = Modifier.width(width)
    ) {
        Column(Modifier.padding(horizontal = 12.dp, vertical = 6.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Text(title, fontSize = 16.sp, fontWeight = FontWeight.Bold, color = pal.text, maxLines = 1, overflow = TextOverflow.Ellipsis)
            PalGroup { content() }
        }
    }
}
