package com.previz.app.screens

import androidx.compose.material.icons.filled.PlayCircle
import androidx.compose.material.icons.filled.Logout
import androidx.compose.material.icons.filled.Check
import androidx.compose.foundation.layout.statusBarsPadding
import android.content.Intent
import android.widget.Toast
import androidx.compose.animation.core.tween
import androidx.compose.animation.core.spring
import androidx.compose.animation.togetherWith
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.scaleIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.fadeIn
import androidx.compose.animation.SizeTransform
import androidx.compose.animation.AnimatedContent
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.foundation.clickable
import androidx.compose.foundation.Image
import androidx.compose.ui.res.painterResource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.gestures.detectVerticalDragGestures
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.material3.Icon
import androidx.compose.material.icons.filled.ChevronRight
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.HelpOutline
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.DarkMode
import androidx.compose.material.icons.filled.Folder
import androidx.compose.material.icons.filled.GraphicEq
import androidx.compose.material.icons.filled.History
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.Lightbulb
import androidx.compose.material.icons.filled.LightMode
import androidx.compose.material.icons.filled.Share
import androidx.compose.material.icons.filled.Smartphone
import androidx.compose.material.icons.filled.Contrast
import androidx.compose.material.icons.filled.RestartAlt
import androidx.compose.material.icons.filled.Sync
import androidx.compose.material.icons.filled.Autorenew
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextField
import androidx.compose.material3.TextFieldDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlinx.coroutines.launch
import com.previz.app.datamodel.AspectOptions
import com.previz.app.ui.theme.Blue
import com.previz.app.datasource.DriveAuth
import com.previz.app.datasource.DriveSync
import com.previz.app.screens.components.FaqContent
import com.previz.app.datamodel.FpsOptions
import com.previz.app.ui.theme.LocalPalette
import com.previz.app.screens.components.PalDivider
import com.previz.app.screens.components.PalGroup
import com.previz.app.screens.components.PalNote
import com.previz.app.screens.components.PalRow
import com.previz.app.screens.components.PalSquareButton
import com.previz.app.screens.components.PalSwitchRow
import com.previz.app.screens.components.PalTitle
import com.previz.app.ui.theme.Style
import com.previz.app.datasource.ThemeMode
import com.previz.app.screens.components.TipsContent
import com.previz.app.ui.theme.UiStyle
import com.previz.app.ui.theme.mono
import com.previz.app.R

private val parents = mapOf(
    "tips" to "help", "faq" to "help",
    "theme" to "settings", "cleanup" to "settings", "about" to "settings"
)

private val titles = mapOf(
    "create" to "Create storyboard", "presets" to "Choose a layout",
    "help" to "Help", "tips" to "Basic tips", "faq" to "FAQ",
    "settings" to "Settings", "theme" to "Theme", "cleanup" to "Clean up", "about" to "About PreViz", "sync" to "Cloud sync", "profile" to "Profile"
)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HomeSheets(
    vm: AppViewModel,
    screen: String,
    onNavigate: (String) -> Unit,
    onClose: () -> Unit,
    onBlank: () -> Unit,
    onAnimatic: () -> Unit,
    onPreset: (String, Int, Float) -> Unit,
    onOpenFile: () -> Unit
) {
    val pal = LocalPalette.current
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val mode by vm.themeMode.collectAsState()

    // Bottom sheet that slides up from the screen edge. The page behind is dimmed a little (see HomeScreen): tapping outside, pulling the handle down or Back closes it.
    // The look follows Shapes and more in the editor: a compact card, a 16sp title with a Back arrow on sub pages,
    // and rounded list blocks with icon rows and hairlines.
    androidx.activity.compose.BackHandler(onBack = { val p = parents[screen]; if (p != null) onNavigate(p) else onClose() })
    Box(
        Modifier.fillMaxSize().clickable(interactionSource = remember { MutableInteractionSource() }, indication = null, onClick = onClose)
    ) {
            // Help and Settings float under their header buttons, the rest stay as bottom sheets
            val floating = sheetRoot(screen).let { it == "help" || it == "settings" }
            Surface(
                modifier = Modifier
                    .align(if (floating) Alignment.TopEnd else Alignment.BottomCenter)
                    .then(if (floating) Modifier.statusBarsPadding().padding(start = 16.dp, end = 16.dp, top = 76.dp) else Modifier)
                    .widthIn(max = if (floating) 360.dp else 520.dp)
                    .fillMaxWidth()
                    .heightIn(max = (LocalConfiguration.current.screenHeightDp * 0.7f).dp)
                    .clickable(interactionSource = remember { MutableInteractionSource() }, indication = null, onClick = {}),
                shape = if (floating) RoundedCornerShape(24.dp) else RoundedCornerShape(topStart = 24.dp, topEnd = 24.dp),
                color = pal.card,
                contentColor = pal.text,
                shadowElevation = 16.dp,
                border = androidx.compose.foundation.BorderStroke(1.dp, pal.outline)
            ) {
        Column(Modifier.fillMaxWidth().then(if (floating) Modifier else Modifier.navigationBarsPadding()).verticalScroll(rememberScrollState()).padding(start = 16.dp, end = 16.dp, top = 0.dp, bottom = 16.dp)) {
            if (floating) Spacer(Modifier.height(16.dp)) else {
            // drag handle: pull it down to close the sheet
            Box(
                Modifier.fillMaxWidth().height(28.dp).pointerInput(Unit) {
                    var total = 0f
                    detectVerticalDragGestures(
                        onDragStart = { total = 0f },
                        onDragEnd = { if (total > 80f) onClose() },
                        onVerticalDrag = { _, dy -> total += dy }
                    )
                },
                contentAlignment = Alignment.Center
            ) {
                Box(Modifier.width(36.dp).height(4.dp).clip(CircleShape).background(pal.outline))
            }
            }
            // pages swap with a springy slide; the card grows and shrinks to the new page with a little bounce
            AnimatedContent(
                targetState = screen,
                transitionSpec = {
                    // going back to the parent page slides the other way
                    val dir = if (parents[initialState] == targetState) -1 else 1
                    val bounce = spring<androidx.compose.ui.unit.IntOffset>(dampingRatio = 0.55f, stiffness = 380f)
                    (slideInHorizontally(bounce) { dir * (it / 3) } +
                        scaleIn(spring(dampingRatio = 0.55f, stiffness = 380f), initialScale = 0.92f) +
                        fadeIn(tween(180, delayMillis = 60)))
                        .togetherWith(
                            slideOutHorizontally(tween(160)) { -dir * (it / 4) } + fadeOut(tween(120))
                        )
                        .using(SizeTransform(clip = false) { _, _ -> spring(dampingRatio = 0.6f, stiffness = 300f) })
                },
                label = "sheetPage"
            ) { s ->
            Column(Modifier.fillMaxWidth()) {
            PalTitle(titles[s] ?: "", onBack = parents[s]?.let { p -> { onNavigate(p) } }) {
                if (s == "about") PalSquareButton(Icons.Filled.Share, "Share PreViz") {
                    val send = android.content.Intent(android.content.Intent.ACTION_SEND).apply {
                        type = "text/plain"
                        putExtra(android.content.Intent.EXTRA_TEXT, "Try PreViz, the storyboard to animatic app for Android.")
                    }
                    context.startActivity(android.content.Intent.createChooser(send, "Share PreViz"))
                }
            }
            Spacer(Modifier.height(8.dp))

            when (s) {
                "create" -> Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    PalGroup {
                        PalRow(Icons.Filled.Add, "Blank storyboard", chevron = true) { onNavigate("presets") }
                        PalDivider()
                        PalRow(Icons.Filled.GraphicEq, "From audio", onClick = onAnimatic)
                        PalDivider()
                        PalRow(Icons.Filled.Folder, "Open file", onClick = onOpenFile)
                    }
                }
                "presets" -> PresetsForm(onPreset)
                "help" -> Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    TileGroup {
                        TileRow(Icons.Filled.Lightbulb, "Basic tips", sub = "Drawing, timeline, and export") { onNavigate("tips") }
                        TileDivider()
                        TileRow(Icons.AutoMirrored.Filled.HelpOutline, "FAQ", sub = "Answers to common questions") { onNavigate("faq") }
                        TileDivider()
                        TileRow(Icons.Filled.PlayCircle, "Replay intro", chevron = false) { onClose(); vm.intro.value = true }
                    }
                }
                "tips" -> TipsContent()
                "faq" -> FaqContent()
                "settings" -> Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    GroupLabel("Appearance")
                    TileGroup {
                        TileRow(Icons.Filled.Contrast, "Theme", value = when (mode) { ThemeMode.DARK -> "Dark"; ThemeMode.LIGHT -> "Light"; else -> "System" }) { onNavigate("theme") }
                    }
                    GroupLabel("Data")
                    TileGroup {
                        TileRow(Icons.Filled.Delete, "Clean up", sub = "Free up storage") { onNavigate("cleanup") }
                    }
                    GroupLabel("About")
                    TileGroup {
                        TileRow(Icons.Filled.Info, "About PreViz", value = appVersion(context)) { onNavigate("about") }
                    }
                }
                "theme" -> Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        UiStyle.values().forEach { st ->
                            StyleCard(st, Style.current == st, Modifier.weight(1f)) { vm.setStyle(st) }
                        }
                    }
                    PalNote(Style.current.blurb)
                    TileGroup {
                        TileRow(Icons.Filled.DarkMode, "Dark mode", chevron = false, selected = mode == ThemeMode.DARK) { vm.setTheme(ThemeMode.DARK) }
                        TileDivider()
                        TileRow(Icons.Filled.LightMode, "Light mode", chevron = false, selected = mode == ThemeMode.LIGHT) { vm.setTheme(ThemeMode.LIGHT) }
                        TileDivider()
                        TileRow(Icons.Filled.Smartphone, "Follow system", chevron = false, selected = mode == ThemeMode.SYSTEM) { vm.setTheme(ThemeMode.SYSTEM) }
                    }
                    TileGroup {
                        TileRow(Icons.Filled.RestartAlt, "Restore default", chevron = false) { vm.setTheme(ThemeMode.DARK); vm.setStyle(UiStyle.CLASSIC) }
                    }
                }
                "cleanup" -> Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    TileGroup {
                        TileRow(Icons.Filled.Delete, "Clear cache", value = "Clear", chevron = false) {
                            scope.launch {
                                vm.clearCache()
                                Toast.makeText(context, "Cache cleared", Toast.LENGTH_SHORT).show()
                            }
                        }
                        TileDivider()
                        TileRow(Icons.Filled.History, "Clear replay", value = "Clear", chevron = false) {
                            scope.launch {
                                vm.clearReplay()
                                Toast.makeText(context, "Replay data cleared", Toast.LENGTH_SHORT).show()
                            }
                        }
                    }
                    PalNote("Cache holds thumbnails and temporary renders. Replay holds playback history and previews.")
                }
                "sync" -> DriveSyncPage(vm)
                "about" -> Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Column(Modifier.fillMaxWidth().padding(top = 4.dp, bottom = 4.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                        Image(
                            painterResource(R.drawable.previz_logo), "PreViz logo",
                            modifier = Modifier.size(72.dp).clip(RoundedCornerShape(20.dp)).background(Color.White).padding(6.dp)
                        )
                        Text("PreViz", fontSize = 18.sp, fontWeight = FontWeight.Bold, color = pal.text, modifier = Modifier.padding(top = 10.dp))
                        Text("Version ${appVersion(context)}", fontSize = 13.sp, color = pal.muted, modifier = Modifier.padding(top = 2.dp))
                        Text("Storyboard to animatic", fontSize = 13.sp, color = pal.muted, textAlign = TextAlign.Center, modifier = Modifier.padding(top = 6.dp))
                    }
                    PalNote(
                        "Open source. Made with Jetpack Compose, CameraX, ZXing and Material icons (Apache License 2.0). The MP4 encoder, audio mixer and brush file readers are adapted from WishyClip (Apache License 2.0). Cloud sync uses Google Play services. Full notices are in the NOTICE file."
                    )
                }
            }
            }
            }
        }
            }
    }
}

@Composable
private fun GroupLabel(text: String) {
    val pal = LocalPalette.current
    Text(text, color = pal.muted, fontSize = 12.sp, fontWeight = FontWeight.Medium, modifier = Modifier.padding(start = 6.dp, top = 6.dp))
}

@Composable
internal fun TileGroup(content: @Composable () -> Unit) {
    val pal = LocalPalette.current
    Column(Modifier.fillMaxWidth().clip(RoundedCornerShape(16.dp)).background(pal.cardAlt)) { content() }
}

@Composable
internal fun TileDivider() {
    val pal = LocalPalette.current
    Box(Modifier.fillMaxWidth().padding(start = 60.dp, end = 12.dp).height(1.dp).background(pal.outline.copy(alpha = 0.5f)))
}

/** One sheet row: an icon tile, a label with an optional one-line hint, an optional value chip and an arrow. */
@Composable
internal fun TileRow(icon: ImageVector, title: String, sub: String? = null, value: String? = null, selected: Boolean = false, chevron: Boolean = true, onClick: () -> Unit) {
    val pal = LocalPalette.current
    Row(
        Modifier.fillMaxWidth()
            .background(if (selected) Blue.copy(alpha = 0.22f) else Color.Transparent)
            .clickable(role = androidx.compose.ui.semantics.Role.Button, onClickLabel = title, onClick = onClick)
            .padding(horizontal = 12.dp, vertical = 10.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(Modifier.size(36.dp).clip(RoundedCornerShape(10.dp)).background(pal.iconTile), contentAlignment = Alignment.Center) {
            Icon(icon, null, tint = pal.icon, modifier = Modifier.size(19.dp))
        }
        Column(Modifier.weight(1f).padding(start = 12.dp)) {
            Text(title, color = pal.text, fontSize = 14.sp, fontWeight = FontWeight.Medium, maxLines = 1, overflow = TextOverflow.Ellipsis)
            if (sub != null) Text(sub, color = pal.muted, fontSize = 12.sp, maxLines = 1, overflow = TextOverflow.Ellipsis)
        }
        if (value != null) {
            Text(
                value, color = pal.muted, fontSize = 12.sp, maxLines = 1,
                modifier = Modifier.padding(start = 8.dp).clip(RoundedCornerShape(10.dp)).background(pal.chip).padding(horizontal = 9.dp, vertical = 3.dp)
            )
        }
        if (selected) Icon(Icons.Filled.Check, null, tint = pal.text, modifier = Modifier.padding(start = 8.dp).size(18.dp))
        else if (chevron) Icon(Icons.Filled.ChevronRight, null, tint = pal.muted, modifier = Modifier.padding(start = 4.dp).size(18.dp))
    }
}

@Composable
internal fun TileSwitchRow(icon: ImageVector, title: String, checked: Boolean, onChange: (Boolean) -> Unit) {
    val pal = LocalPalette.current
    Row(
        Modifier.fillMaxWidth().clickable { onChange(!checked) }.padding(horizontal = 12.dp, vertical = 4.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(Modifier.size(36.dp).clip(RoundedCornerShape(10.dp)).background(pal.iconTile), contentAlignment = Alignment.Center) {
            Icon(icon, null, tint = pal.icon, modifier = Modifier.size(19.dp))
        }
        Text(title, color = pal.text, fontSize = 14.sp, fontWeight = FontWeight.Medium, modifier = Modifier.weight(1f).padding(start = 12.dp))
        androidx.compose.material3.Switch(checked = checked, onCheckedChange = onChange, colors = com.previz.app.screens.components.appSwitchColors())
    }
}

/** Which header button a sheet belongs to: "help" or "settings" (nested screens map to their parent). */
fun sheetRoot(key: String?): String? {
    var k = key
    while (k != null && parents[k] != null) k = parents[k]
    return k
}

private fun appVersion(context: android.content.Context): String =
    runCatching { context.packageManager.getPackageInfo(context.packageName, 0).versionName }.getOrNull() ?: "1.5"

@Composable
private fun PresetsForm(onCreate: (String, Int, Float) -> Unit) {
    val pal = LocalPalette.current
    var name by remember { mutableStateOf("") }
    var fps by remember { mutableStateOf(24) }
    var aspect by remember { mutableStateOf(AspectOptions[0]) }
    val fpsHint = when (fps) {
        12 -> "Drawn animation"
        24 -> "Film"
        30 -> "Video"
        else -> ""
    }
    TextField(
        value = name, onValueChange = { name = it }, singleLine = true, placeholder = { Text("Storyboard name") },
        modifier = Modifier.fillMaxWidth(), shape = RoundedCornerShape(14.dp),
        colors = TextFieldDefaults.colors(
            focusedContainerColor = pal.cardAlt, unfocusedContainerColor = pal.cardAlt,
            focusedIndicatorColor = Color.Transparent, unfocusedIndicatorColor = Color.Transparent
        )
    )

    // live preview of the frame, it morphs to the chosen shape
    val cardShape = RoundedCornerShape(18.dp)
    androidx.compose.foundation.layout.BoxWithConstraints(
        Modifier.padding(top = 16.dp).fillMaxWidth().height(148.dp).clip(cardShape).background(pal.cardAlt),
        contentAlignment = Alignment.Center
    ) {
        val r = aspect.second
        val maxW = maxWidth - 40.dp
        val maxH = 148.dp - 40.dp
        val targetW = if (maxW / r < maxH) maxW else maxH * r
        val w by androidx.compose.animation.core.animateDpAsState(targetW, androidx.compose.animation.core.spring(dampingRatio = 0.5f, stiffness = 260f), label = "previewW")
        val h by androidx.compose.animation.core.animateDpAsState(targetW / r, androidx.compose.animation.core.spring(dampingRatio = 0.5f, stiffness = 260f), label = "previewH")
        Box(
            Modifier.size(w, h).clip(RoundedCornerShape(6.dp)).background(Color(0xFFFFFFFF))
                .border(1.dp, pal.outline, RoundedCornerShape(6.dp))
                .androidx_drawSafeFrame(),
            contentAlignment = Alignment.Center
        ) {
            Text(aspect.first, color = Color(0xFF55525C), fontSize = 14.sp, fontWeight = FontWeight.Bold)
        }
    }

    Text("Aspect ratio", fontSize = 13.sp, color = pal.muted, modifier = Modifier.padding(top = 16.dp, bottom = 8.dp))
    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        AspectOptions.forEach { opt ->
            val on = aspect.first == opt.first
            val tile = RoundedCornerShape(16.dp)
            val tileScale by androidx.compose.animation.core.animateFloatAsState(if (on) 1f else 0.94f, spring(dampingRatio = 0.4f, stiffness = 400f), label = "tileScale")
            Column(
                Modifier.weight(1f).graphicsLayer { scaleX = tileScale; scaleY = tileScale }.clip(tile)
                    .background(if (on) Blue.copy(alpha = 0.16f) else pal.cardAlt)
                    .border(if (on) 2.dp else 1.dp, if (on) Blue else Color.Transparent, tile)
                    .clickable { aspect = opt }.padding(vertical = 12.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                // a tiny outline of the shape itself
                Box(Modifier.size(38.dp), contentAlignment = Alignment.Center) {
                    val r = opt.second
                    val mw = if (r >= 1f) 38.dp else 38.dp * r
                    val mh = if (r >= 1f) 38.dp / r else 38.dp
                    Box(Modifier.size(mw, mh).clip(RoundedCornerShape(4.dp)).border(2.dp, if (on) Blue else pal.muted, RoundedCornerShape(4.dp)))
                }
                Text(opt.first, color = if (on) pal.text else pal.muted, fontSize = 12.sp, fontWeight = FontWeight.Bold, modifier = Modifier.padding(top = 8.dp), maxLines = 1)
            }
        }
    }

    Row(Modifier.padding(top = 18.dp, bottom = 8.dp), verticalAlignment = Alignment.CenterVertically) {
        Text("Frame rate", fontSize = 13.sp, color = pal.muted, modifier = Modifier.weight(1f))
        Text(fpsHint, fontSize = 12.sp, color = pal.muted)
    }
    Row(Modifier.fillMaxWidth().clip(RoundedCornerShape(14.dp)).background(pal.cardAlt).padding(3.dp)) {
        FpsOptions.forEach { f ->
            val on = fps == f
            val fpsScale by androidx.compose.animation.core.animateFloatAsState(if (on) 1f else 0.92f, spring(dampingRatio = 0.4f, stiffness = 400f), label = "fpsScale")
            Box(
                Modifier.weight(1f).graphicsLayer { scaleX = fpsScale; scaleY = fpsScale }.clip(RoundedCornerShape(11.dp)).background(if (on) Blue else Color.Transparent)
                    .clickable { fps = f }.padding(vertical = 11.dp),
                contentAlignment = Alignment.Center
            ) { Text("$f fps", color = if (on) Color.White else pal.text, fontSize = 13.sp, fontWeight = if (on) FontWeight.Bold else FontWeight.Medium) }
        }
    }

    Box(
        Modifier.padding(top = 22.dp).fillMaxWidth().height(54.dp).clip(RoundedCornerShape(16.dp)).background(Blue)
            .clickable { onCreate(name.ifBlank { "Untitled storyboard" }, fps, aspect.second) },
        contentAlignment = Alignment.Center
    ) { Text("Start sketching", color = Color.White, fontSize = 16.sp, fontWeight = FontWeight.Bold) }
}

/** The dashed safe area drawn inside the preview frame, the same guide the canvas shows. */
private fun Modifier.androidx_drawSafeFrame(): Modifier = this.then(
    Modifier.drawBehind {
        val inset = size.minDimension * 0.08f
        drawRect(
            color = mono(Color(0xFF8C93F5)), topLeft = androidx.compose.ui.geometry.Offset(inset, inset),
            size = androidx.compose.ui.geometry.Size(size.width - inset * 2, size.height - inset * 2),
            style = androidx.compose.ui.graphics.drawscope.Stroke(
                width = 1.5.dp.toPx(),
                pathEffect = androidx.compose.ui.graphics.PathEffect.dashPathEffect(floatArrayOf(10f, 8f))
            )
        )
    }
)


/** One of the three look choices, with a small drawn preview. The selected card springs up and gets a ring. */
@Composable
private fun StyleCard(style: UiStyle, selected: Boolean, modifier: Modifier, onClick: () -> Unit) {
    val pal = LocalPalette.current
    val shape = RoundedCornerShape(18.dp)
    val scale by androidx.compose.animation.core.animateFloatAsState(
        if (selected) 1f else 0.94f, androidx.compose.animation.core.spring(dampingRatio = 0.6f, stiffness = 400f), label = "styleScale"
    )
    val ring by androidx.compose.animation.animateColorAsState(if (selected) Blue else pal.outline, label = "styleRing")
    Column(
        modifier
            .graphicsLayer { scaleX = scale; scaleY = scale }
            .clip(shape)
            .border(if (selected) 2.dp else 1.dp, ring, shape)
            .clickable(onClick = onClick)
            .padding(8.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        val inner = RoundedCornerShape(12.dp)
        Box(Modifier.fillMaxWidth().height(76.dp).clip(inner)) {
            when (style) {
                UiStyle.CLASSIC -> {
                    Box(Modifier.fillMaxSize().background(Color(0xFF0B0B0E)))
                    Box(
                        Modifier.align(Alignment.Center).size(width = 56.dp, height = 24.dp).clip(RoundedCornerShape(12.dp))
                            .background(Color(0xFF17171B)).border(1.dp, Color(0xFF26262C), RoundedCornerShape(12.dp))
                    )
                    Box(Modifier.align(Alignment.Center).size(14.dp).clip(CircleShape).background(Color(0xFF3D5AFE)))
                }
                UiStyle.BLUE -> {
                    Box(Modifier.fillMaxSize().background(Color(0xFF070A1A)))
                    // a tiny slider: navy track, vivid blue fill, pale knob
                    Box(
                        Modifier.align(Alignment.Center).size(width = 56.dp, height = 24.dp).clip(RoundedCornerShape(12.dp))
                            .background(Color(0xFF16204F)).border(1.dp, Color(0xFF28336B), RoundedCornerShape(12.dp))
                    ) {
                        Box(Modifier.height(24.dp).width(38.dp).clip(RoundedCornerShape(12.dp)).background(Color(0xFF3D5AFE)))
                        Box(Modifier.align(Alignment.CenterStart).offset(x = 20.dp).size(18.dp).clip(CircleShape).background(Color(0xFFDCE2FF)))
                    }
                }
                UiStyle.MONO -> {
                    Box(Modifier.fillMaxSize().background(Color(0xFF000000)))
                    Box(
                        Modifier.align(Alignment.Center).size(width = 56.dp, height = 24.dp).clip(RoundedCornerShape(12.dp))
                            .background(Color(0xFF141414)).border(1.dp, Color(0xFF3A3A3A), RoundedCornerShape(12.dp))
                    )
                    Box(Modifier.align(Alignment.Center).size(14.dp).clip(CircleShape).background(Color(0xFFFFFFFF)))
                }
            }
        }
        Text(style.label, color = pal.text, fontSize = 13.sp, fontWeight = FontWeight.Bold, modifier = Modifier.padding(top = 8.dp, bottom = 2.dp), maxLines = 1)
    }
}


/** Cloud sync page. Signs in to Google, then syncs every project with the hidden Drive folder. */
@Composable
internal fun DriveSyncPage(vm: AppViewModel) {
    val pal = LocalPalette.current
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    var status by remember { mutableStateOf(if (DriveAuth.wasConnected(context)) "Connected to Google Drive" else "Not connected yet") }
    var busy by remember { mutableStateOf(false) }
    var withAudio by remember { mutableStateOf(DriveAuth.includeAudio(context)) }
    var autoOn by remember { mutableStateOf(DriveAuth.autoSync(context)) }

    fun sync(token: String) {
        status = "Syncing..."
        scope.launch {
            val result = runCatching { DriveSync.run(context, vm, token, DriveAuth.includeAudio(context)) }
            busy = false
            val s = result.getOrNull()
            if (s == null) {
                status = "Sync failed. " + (result.exceptionOrNull()?.message ?: "Unknown error")
            } else {
                DriveAuth.setConnected(context, true)
                DriveAuth.setLastSync(context, System.currentTimeMillis())
                status = "Done. Uploaded ${s.uploaded}, downloaded ${s.downloaded}, removed ${s.removed}, already up to date ${s.same}." +
                    (if (s.conflicts > 0) " Kept ${s.conflicts} older edit${if (s.conflicts == 1) "" else "s"} as (conflict) copies." else "")
            }
        }
    }

    val launcher = androidx.activity.compose.rememberLauncherForActivityResult(
        androidx.activity.result.contract.ActivityResultContracts.StartIntentSenderForResult()
    ) { res ->
        when (val r = DriveAuth.resultFrom(context, res.resultCode, res.data)) {
            is DriveAuth.Result.Token -> sync(r.value)
            is DriveAuth.Result.Failed -> { busy = false; status = r.message }
            else -> { busy = false; status = "Sign in did not finish" }
        }
    }

    fun start() {
        busy = true
        status = "Connecting..."
        DriveAuth.authorize(context) { r ->
            when (r) {
                is DriveAuth.Result.Token -> sync(r.value)
                is DriveAuth.Result.NeedsConsent -> launcher.launch(androidx.activity.result.IntentSenderRequest.Builder(r.sender).build())
                is DriveAuth.Result.Failed -> { busy = false; status = r.message }
            }
        }
    }

    val lastSync = DriveAuth.lastSync(context)
    val stamp = if (lastSync > 0L && System.currentTimeMillis() - lastSync < 60_000L) "just now" else if (lastSync > 0L) android.text.format.DateUtils.getRelativeTimeSpanString(lastSync, System.currentTimeMillis(), android.text.format.DateUtils.MINUTE_IN_MILLIS).toString() else null
    var confirmOut by remember { mutableStateOf(false) }
    Column(Modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(8.dp)) {
        TileGroup {
            TileRow(
                Icons.Filled.Sync,
                when {
                    busy -> "Please wait"
                    DriveAuth.wasConnected(context) -> "Sync now"
                    else -> "Connect Google Drive"
                },
                sub = stamp?.let { "Last synced $it" },
                chevron = false
            ) { if (!busy) start() }
            TileDivider()
            TileSwitchRow(Icons.Filled.GraphicEq, "Include audio", withAudio) { withAudio = it; DriveAuth.setIncludeAudio(context, it) }
            TileDivider()
            TileSwitchRow(Icons.Filled.Autorenew, "Auto sync", autoOn) { autoOn = it; DriveAuth.setAutoSync(context, it) }
        }
        PalNote(status)
        var how by remember { mutableStateOf(false) }
        TileGroup {
            TileRow(Icons.Filled.Info, "How sync works", value = if (how) "Hide" else "Show", chevron = false) { how = !how }
        }
        if (how) {
            PalNote("Your storyboards are stored in a private app folder in your own Google Drive. Only you can access it, and it counts toward your Google storage.")
            PalNote("Changes sync automatically and the most recent edit is kept. If two devices edit the same storyboard, the earlier version is saved as a separate copy. Deleting a storyboard removes it from your other devices at their next sync.")
        }
        if (DriveAuth.wasConnected(context)) TileGroup {
            TileRow(
                Icons.Filled.Logout,
                if (confirmOut) "Tap again to sign out" else "Sign out",
                sub = "Your storyboards stay on this device",
                chevron = false
            ) {
                if (busy) return@TileRow
                if (!confirmOut) confirmOut = true else {
                    busy = true
                    status = "Signing out..."
                    DriveAuth.signOut(context) { busy = false; confirmOut = false; status = "Signed out" }
                }
            }
        }
    }
}
