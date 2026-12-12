package com.previz.app.screens.components

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Build
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Dashboard
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.IosShare
import androidx.compose.material.icons.filled.Layers
import androidx.compose.material.icons.filled.LineWeight
import androidx.compose.material.icons.filled.RestartAlt
import androidx.compose.material.icons.filled.Tune
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.unit.dp

class AtcMenuItem(val icon: ImageVector, val label: String, val onClick: () -> Unit)

class AtcMenuSwitch(val label: String, val on: Boolean, val onToggle: () -> Unit)

/**
 * The Settings card in the Shapes and more look: a compact card with a 16sp title (and a Back arrow on sub pages),
 * rounded list blocks with 38dp icon rows and hairlines, and small switches. The long Export and Share list lives on
 * its own page so the main page stays short enough to fit without scrolling on most screens.
 */
@Composable
fun AtcMoreCard(
    page: String,
    onPage: (String) -> Unit,
    onClose: () -> Unit,
    viewTiles: List<AtcMenuItem>,
    onionOn: Boolean,
    onOnion: () -> Unit,
    pressureOn: Boolean,
    onPressure: () -> Unit,
    onDrawingSettings: () -> Unit,
    projectItems: List<AtcMenuItem>,
    exportItems: List<AtcMenuItem>,
    shareItems: List<AtcMenuItem>,
    helpItems: List<AtcMenuItem>,
    onHome: () -> Unit,
    workspace: List<AtcMenuSwitch>,
    toolSwitches: List<AtcMenuSwitch>,
    onShowAllTools: () -> Unit,
    modifier: Modifier = Modifier
) {
    val parent = when (page) {
        "workspace", "tools" -> "layout"
        "layout", "share" -> "main"
        else -> null
    }
    val title = when (page) {
        "layout" -> "Layout and help"
        "workspace" -> "Workspace"
        "tools" -> "Toolbar tools"
        "share" -> "Export and share"
        else -> "Settings"
    }
    BackHandler { if (parent != null) onPage(parent) else onClose() }
    val cfg = LocalConfiguration.current
    val cardWidth = minOf(ToolCardWidth.value + 40f, (cfg.screenWidthDp - 24).toFloat()).dp
    Box(modifier.fillMaxSize()) {
        Box(Modifier.align(Alignment.TopEnd).padding(top = 8.dp, end = 12.dp).width(cardWidth)) {
            FloatingCard(
                title, onClose,
                maxHeight = (cfg.screenHeightDp - 24).dp.coerceAtLeast(240.dp),
                onBack = parent?.let { p -> { onPage(p) } },
                actions = { CardSquareButton(Icons.Filled.Close, "Close", onClose) }
            ) {
                when (page) {
                    "layout" -> {
                        ListGroup {
                            ListRow("Workspace", chevron = true, leading = { IconLead(Icons.Filled.Dashboard) }) { onPage("workspace") }
                            ListDivider()
                            ListRow("Toolbar tools", chevron = true, leading = { IconLead(Icons.Filled.Build) }) { onPage("tools") }
                            helpItems.forEach {
                                ListDivider()
                                ListRow(it.label, leading = { IconLead(it.icon) }, onClick = it.onClick)
                            }
                        }
                    }
                    "workspace" -> {
                        ListGroup {
                            workspace.forEachIndexed { i, s ->
                                if (i > 0) ListDivider()
                                MenuSwitchRow(s.label, s.on) { s.onToggle() }
                            }
                        }
                    }
                    "tools" -> {
                        MenuNote("Switch a tool off to hide it from the toolbar.")
                        ListGroup {
                            toolSwitches.forEachIndexed { i, s ->
                                if (i > 0) ListDivider()
                                MenuSwitchRow(s.label, s.on) { s.onToggle() }
                            }
                        }
                        ListGroup {
                            ListRow("Show all tools", leading = { IconLead(Icons.Filled.RestartAlt) }, onClick = onShowAllTools)
                        }
                    }
                    "share" -> {
                        ListGroup {
                            exportItems.forEachIndexed { i, item ->
                                if (i > 0) ListDivider()
                                ListRow(item.label, leading = { IconLead(item.icon) }, onClick = item.onClick)
                            }
                        }
                        ListGroup {
                            shareItems.forEachIndexed { i, item ->
                                if (i > 0) ListDivider()
                                ListRow(item.label, leading = { IconLead(item.icon) }, onClick = item.onClick)
                            }
                        }
                    }
                    else -> {
                        ListGroup { MenuSegmentRow(viewTiles) }
                        ListGroup {
                            MenuSwitchRow("Onion skin", onionOn, Icons.Filled.Layers) { onOnion() }
                            ListDivider()
                            MenuSwitchRow("Global pressure", pressureOn, Icons.Filled.LineWeight) { onPressure() }
                            ListDivider()
                            ListRow("Drawing settings", chevron = true, leading = { IconLead(Icons.Filled.Tune) }, onClick = onDrawingSettings)
                        }
                        ListGroup {
                            ListRow("Export and share", chevron = true, leading = { IconLead(Icons.Filled.IosShare) }) { onPage("share") }
                            projectItems.forEach {
                                ListDivider()
                                ListRow(it.label, leading = { IconLead(it.icon) }, onClick = it.onClick)
                            }
                        }
                        ListGroup {
                            ListRow("Layout and help", chevron = true, leading = { IconLead(Icons.Filled.Dashboard) }) { onPage("layout") }
                            ListDivider()
                            ListRow("Back to home", leading = { IconLead(Icons.Filled.Home) }, onClick = onHome)
                        }
                    }
                }
            }
        }
    }
}
