package com.previz.app.screens

import com.previz.app.datamodel.seconds
import android.content.res.Configuration
import androidx.compose.ui.platform.LocalConfiguration
import android.net.Uri
import android.widget.Toast
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.animateColorAsState
import androidx.compose.ui.graphics.TransformOrigin
import androidx.compose.animation.slideOutVertically
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.scaleOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.fadeIn
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.LocalIndication
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.lazy.LazyListScope
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.unit.Dp
import kotlinx.coroutines.delay
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.ui.res.painterResource
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Menu
import androidx.compose.material.icons.filled.MoreVert
import androidx.compose.material.icons.automirrored.filled.ViewList
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.CloudDone
import androidx.compose.material.icons.filled.CloudOff
import androidx.compose.material.icons.filled.GridView
import androidx.compose.material.icons.filled.Lightbulb
import androidx.compose.material.icons.filled.Cloud
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.AddPhotoAlternate
import androidx.compose.material.icons.filled.GraphicEq
import androidx.compose.material.icons.filled.Folder
import androidx.compose.foundation.layout.widthIn
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.view.WindowCompat
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import com.previz.app.ui.theme.Blue
import com.previz.app.datamodel.CamBox
import com.previz.app.screens.components.ConfirmDialog
import com.previz.app.datasource.DriveAuth
import com.previz.app.screens.components.FreeOrientation
import com.previz.app.ui.theme.Ink
import com.previz.app.ui.theme.LocalPalette
import com.previz.app.ui.theme.LocalStore
import com.previz.app.screens.components.NameDialog
import com.previz.app.datasource.PackageIO
import com.previz.app.screens.components.PalDivider
import com.previz.app.screens.components.PalPopup
import com.previz.app.screens.components.PalRow
import com.previz.app.datamodel.Panel
import com.previz.app.screens.components.PanelImage
import com.previz.app.ui.theme.Paper
import com.previz.app.datasource.ProfileAvatar
import com.previz.app.datamodel.Project
import com.previz.app.ui.theme.Style
import com.previz.app.ui.theme.UiStyle
import com.previz.app.datamodel.camBoxAt
import com.previz.app.datamodel.clock
import com.previz.app.ui.theme.figure
import com.previz.app.ui.theme.homeCard
import com.previz.app.ui.theme.mono
import com.previz.app.screens.components.read
import com.previz.app.R

@Composable
fun HomeScreen(
    vm: AppViewModel,
    onOpenProject: (String) -> Unit,
    onOpenPanel: (String, String) -> Unit,
    onProfile: () -> Unit
) {
    FreeOrientation()
    val dual = LocalConfiguration.current.orientation == Configuration.ORIENTATION_LANDSCAPE
    val pal = LocalPalette.current
    val projects by vm.projects.collectAsState()
    val session by vm.lastSession.collectAsState()
    val context = LocalContext.current
    val store = LocalStore.current
    val scope = rememberCoroutineScope()
    var sheet by remember { mutableStateOf<String?>(null) }
    var renaming by remember { mutableStateOf<Project?>(null) }
    var deleting by remember { mutableStateOf<Project?>(null) }
    var listMode by remember { mutableStateOf(false) }
    var fabOpen by remember { mutableStateOf(false) }

    // Match system bar icons to the home theme; the canvas screens are always dark.
    val view = LocalView.current
    DisposableEffect(pal.dark) {
        val window = (view.context as? android.app.Activity)?.window
        if (window != null) {
            val controller = WindowCompat.getInsetsController(window, view)
            controller.isAppearanceLightStatusBars = !pal.dark
            controller.isAppearanceLightNavigationBars = !pal.dark
        }
        onDispose {
            if (window != null) {
                val controller = WindowCompat.getInsetsController(window, view)
                controller.isAppearanceLightStatusBars = false
                controller.isAppearanceLightNavigationBars = false
            }
        }
    }

    val audioPicker = rememberLauncherForActivityResult(ActivityResultContracts.OpenDocument()) { uri: Uri? ->
        if (uri != null) scope.launch {
            val id = vm.createFromAudio(uri)
            if (id != null) onOpenProject(id) else Toast.makeText(context, "Could not read that audio file", Toast.LENGTH_SHORT).show()
        }
    }
    val opener = rememberLauncherForActivityResult(ActivityResultContracts.OpenDocument()) { uri: Uri? ->
        if (uri != null) scope.launch {
            val isPdf = withContext(Dispatchers.IO) {
                runCatching {
                    (context.contentResolver.openInputStream(uri) ?: throw java.io.FileNotFoundException("Can't open the file")).use { input ->
                        val head = ByteArray(4)
                        input.read(head) == 4 && String(head, Charsets.ISO_8859_1) == "%PDF"
                    }
                }.getOrDefault(false)
            }
            if (isPdf) {
                val id = vm.createFromPdf(uri)
                if (id != null) onOpenProject(id) else Toast.makeText(context, "Could not open that PDF", Toast.LENGTH_SHORT).show()
            } else {
                val project = withContext(Dispatchers.IO) { runCatching { PackageIO.import(context, store, uri) }.getOrNull() }
                if (project != null) {
                    vm.importProject(project)
                    Toast.makeText(context, "Imported ${project.name}", Toast.LENGTH_SHORT).show()
                } else {
                    Toast.makeText(context, "Could not open that file", Toast.LENGTH_SHORT).show()
                }
            }
        }
    }

    val imagePicker = rememberLauncherForActivityResult(ActivityResultContracts.OpenMultipleDocuments()) { uris: List<Uri> ->
        if (uris.isNotEmpty()) scope.launch {
            val id = vm.createFromImages(uris)
            onOpenProject(id)
        }
    }

    val resumeProject = projects.firstOrNull { it.id == session?.projectId } ?: projects.maxByOrNull { it.updatedAt }
    val resumePanelId = session?.takeIf { it.projectId == resumeProject?.id }?.panelId ?: ""

    val headerCount = projects.size
    val openHelp: () -> Unit = { fabOpen = false; sheet = if (sheetRoot(sheet) == "help") null else "help" }
    val openSettings: () -> Unit = { fabOpen = false; sheet = if (sheetRoot(sheet) == "settings") null else "settings" }
    val openProject: (String) -> Unit = onOpenProject
    val projectsSection: LazyListScope.() -> Unit = {
        projectSection(
            projects = projects, resumeProject = resumeProject, resumePanelId = resumePanelId,
            listMode = listMode, onListMode = { listMode = it }, cardWidth = if (dual) 190.dp else 168.dp,
            onOpenProject = openProject, onOpenPanel = onOpenPanel,
            onRename = { renaming = it }, onDelete = { deleting = it },
            onNew = { sheet = null; fabOpen = true },
            onSample = { onOpenProject(vm.createProject("Sample: The Chase", panels = samplePanels())) },
            onOpenFile = { opener.launch(arrayOf("*/*")) },
            onAudio = { audioPicker.launch(arrayOf("audio/mpeg", "audio/wav", "audio/x-wav", "audio/*")) },
            sideColumn = dual
        )
    }
    // Landscape only: the right column. Start tiles, the shots of the resume project, Drive status and a tip.
    val modesSection: LazyListScope.() -> Unit = {
        if (dual && projects.isEmpty()) {
            // nothing made yet: the right column shows the live sample and the tips beside the start card
            item {
                Column(Modifier.padding(start = 0.dp, end = 18.dp, top = 24.dp).appear(3), verticalArrangement = Arrangement.spacedBy(18.dp)) {
                    SamplePreview { onOpenProject(vm.createProject("Sample: The Chase", panels = samplePanels())) }
                    TipsCard()
                }
            }
        }
        if (dual && projects.isNotEmpty()) {
            if (resumeProject != null && resumeProject.panels.isNotEmpty()) {
                item { SectionHeader("Shots in ${resumeProject.name}", modifier = Modifier.appear(4)) }
                item { ShotsCard(resumeProject, Modifier.appear(5)) { panelId -> onOpenPanel(resumeProject.id, panelId) } }
            }
            item { DriveCard(DriveAuth.wasConnected(context), Modifier.appear(6)) { sheet = "sync" } }
            item { TipCard(Modifier.appear(7)) { sheet = "help" } }
        }
    }

    Box(
        Modifier
            .fillMaxSize()
            .background(
                if (Style.current != UiStyle.CLASSIC) Brush.verticalGradient(0f to pal.bg, 1f to pal.bg)
                else if (pal.dark) Brush.verticalGradient(0f to mono(Color(0xFF16167A)), 0.18f to mono(Color(0xFF0A0A33)), 0.4f to pal.bg)
                else Brush.verticalGradient(0f to mono(Color(0xFFE3E6FF)), 0.3f to pal.bg)
            )
    ) {
        if (dual) {
            Column(Modifier.fillMaxSize().statusBarsPadding()) {
                HomeHeader(vm, headerCount, active = sheetRoot(sheet), onHelp = openHelp, onSettings = openSettings, onSync = { sheet = "sync" }, onProfile = onProfile)
                Row(Modifier.weight(1f).fillMaxWidth()) {
                    LazyColumn(Modifier.weight(1.3f).fillMaxHeight(), contentPadding = PaddingValues(bottom = 120.dp)) { projectsSection() }
                    LazyColumn(Modifier.weight(1f).fillMaxHeight(), contentPadding = PaddingValues(bottom = 120.dp)) { modesSection() }
                }
            }
        } else {
            LazyColumn(Modifier.fillMaxSize().statusBarsPadding(), contentPadding = PaddingValues(bottom = 120.dp)) {
                item { HomeHeader(vm, headerCount, active = sheetRoot(sheet), onHelp = openHelp, onSettings = openSettings, onSync = { sheet = "sync" }, onProfile = onProfile) }
                projectsSection()
                modesSection()
            }
        }

        // sheets float just above the bar; the page behind them is dimmed a little, the bar stays on top and usable
        val sheetScrim by animateFloatAsState(if (sheet != null) 1f else 0f, tween(200), label = "sheetScrim")
        if (sheetScrim > 0.01f) {
            Box(Modifier.fillMaxSize().background(Color.Black.copy(alpha = (if (pal.dark) 0.4f else 0.22f) * sheetScrim)))
        }
        // the last open page is kept so the card can still bounce away after the sheet is closed
        var lastSheet by remember { mutableStateOf("create") }
        sheet?.let { lastSheet = it }
        AnimatedVisibility(
            visible = sheet != null,
            enter = if (sheetRoot(lastSheet).let { it == "help" || it == "settings" })
                scaleIn(spring(dampingRatio = 0.8f, stiffness = 420f), initialScale = 0.85f, transformOrigin = TransformOrigin(0.85f, 0.1f)) + fadeIn(tween(140))
                else slideInVertically(spring(dampingRatio = 0.8f, stiffness = 380f)) { it } + fadeIn(tween(160)),
            exit = if (sheetRoot(lastSheet).let { it == "help" || it == "settings" })
                scaleOut(tween(140), targetScale = 0.9f, transformOrigin = TransformOrigin(0.85f, 0.1f)) + fadeOut(tween(120))
                else slideOutVertically(tween(200)) { it } + fadeOut(tween(160))
        ) {
            val key = lastSheet
            HomeSheets(
                vm = vm,
                screen = key,
                onNavigate = { sheet = it },
                onClose = { sheet = null },
                onBlank = {
                    sheet = null
                    onOpenProject(vm.createProject("Untitled storyboard"))
                },
                onAnimatic = {
                    sheet = null
                    audioPicker.launch(arrayOf("audio/mpeg", "audio/wav", "audio/x-wav", "audio/*"))
                },
                onPreset = { name, fps, aspect ->
                    sheet = null
                    onOpenProject(vm.createProject(name, fps, aspect))
                },
                onOpenFile = {
                    sheet = null
                    opener.launch(arrayOf("*/*"))
                }
            )
        }
        val fabPlace = Modifier.align(Alignment.BottomEnd).navigationBarsPadding()
        // dims the page; tapping it or pressing Back closes the menu
        val scrim by animateFloatAsState(if (fabOpen) 1f else 0f, tween(200), label = "scrim")
        if (scrim > 0.01f) {
            Box(
                Modifier.fillMaxSize()
                    .background(Color.Black.copy(alpha = (if (pal.dark) 0.62f else 0.4f) * scrim))
                    .clickable(interactionSource = remember { MutableInteractionSource() }, indication = null) { fabOpen = false }
            )
        }
        androidx.activity.compose.BackHandler(enabled = fabOpen) { fabOpen = false }
        // the + button hides while a sheet is open so it never sits on top of it
        AnimatedVisibility(
            visible = sheet == null,
            modifier = fabPlace,
            enter = scaleIn(spring(dampingRatio = 0.6f, stiffness = 400f), initialScale = 0.6f) + fadeIn(tween(140)),
            exit = scaleOut(tween(120), targetScale = 0.6f) + fadeOut(tween(100))
        ) {
            NewMenu(
                Modifier, open = fabOpen,
                onToggle = { sheet = null; fabOpen = !fabOpen },
                actions = listOf(
                    // top to bottom; the last one sits next to the button
                    MenuAction(Icons.Filled.Folder, "Open file", "Open a project or PDF") { fabOpen = false; opener.launch(arrayOf("*/*")) },
                    MenuAction(Icons.Filled.GraphicEq, "From audio", "Start from a sound track") { fabOpen = false; audioPicker.launch(arrayOf("audio/mpeg", "audio/wav", "audio/x-wav", "audio/*")) },
                    MenuAction(Icons.Filled.AddPhotoAlternate, "Import images", "Turn photos into panels") { fabOpen = false; imagePicker.launch(arrayOf("image/*")) },
                    MenuAction(Icons.Filled.Add, "Blank storyboard", "Pick a preset and draw", primary = true) { fabOpen = false; sheet = "presets" }
                )
            )
        }
    }

    val doomed = deleting
    if (doomed != null) {
        val message = if (DriveAuth.wasConnected(context))
            "\"${doomed.name}\" will also be removed from Google Drive and from your other devices at their next sync."
        else
            "\"${doomed.name}\" will be removed from this device."
        ConfirmDialog("Delete storyboard", message, "Delete", { deleting = null }) {
            vm.deleteProject(doomed.id)
            deleting = null
        }
    }

    val target = renaming
    if (target != null) {
        NameDialog("Rename storyboard", target.name, "Save", { renaming = null }) {
            vm.renameProject(target.id, it)
            renaming = null
        }
    }
}

@Composable
private fun HomeHeader(vm: AppViewModel, count: Int, active: String?, onHelp: () -> Unit, onSettings: () -> Unit, onSync: () -> Unit, onProfile: () -> Unit) {
    val pal = LocalPalette.current
    Row(Modifier.fillMaxWidth().padding(start = 18.dp, end = 18.dp, top = 14.dp).appear(0), verticalAlignment = Alignment.CenterVertically) {
        Image(
            painterResource(R.drawable.previz_logo), "PreViz logo",
            modifier = Modifier.size(52.dp).clip(RoundedCornerShape(12.dp)).background(Color(0xFFC7C8D6)).padding(4.dp)
        )
        Column(Modifier.weight(1f).padding(start = 14.dp)) {
            Text("PreViz", fontSize = 28.sp, fontWeight = FontWeight.Bold, color = pal.text)
            Text(
                if (count == 0) "Storyboard animatics" else if (count == 1) "1 storyboard" else "$count storyboards",
                fontSize = 13.sp, color = pal.muted, maxLines = 1, overflow = TextOverflow.Ellipsis
            )
        }
        HeaderButton(Icons.Filled.Lightbulb, "Learn", active == "help", onHelp)
        Spacer(Modifier.width(8.dp))
        HeaderButton(Icons.Filled.Settings, "Settings", active == "settings", onSettings)
        Spacer(Modifier.width(10.dp))
        // one button for profile and cloud sync: a small cloud on the corner shows when Google Drive is connected
        val synced = DriveAuth.wasConnected(LocalContext.current)
        Box(Modifier.size(44.dp)) {
            Box(Modifier.fillMaxSize().pressable(onProfile).homeCard(CircleShape), contentAlignment = Alignment.Center) {
                ProfileAvatar(vm, 38.dp)
            }
            if (synced) Box(
                Modifier.align(Alignment.BottomEnd).size(18.dp).clip(CircleShape).background(Blue),
                contentAlignment = Alignment.Center
            ) { Icon(Icons.Filled.Cloud, "Cloud sync connected", tint = Color.White, modifier = Modifier.size(11.dp)) }
        }
    }
}

// ---- small animation helpers ----

/** Eases the item in with a short fade and rise. [index] staggers neighbours a little. */
@Composable
private fun Modifier.appear(index: Int): Modifier {
    val t = remember { Animatable(0f) }
    LaunchedEffect(Unit) {
        delay(minOf(index, 6) * 55L)
        t.animateTo(1f, spring(dampingRatio = 0.5f, stiffness = 260f))
    }
    return this.graphicsLayer {
        alpha = t.value.coerceIn(0f, 1f)
        translationY = (1f - t.value) * 36.dp.toPx()
        val sc = 0.92f + 0.08f * t.value
        scaleX = sc; scaleY = sc
    }
}

/** Clickable that dips slightly while pressed and springs back. */
@Composable
private fun Modifier.pressable(onClick: () -> Unit): Modifier = pressable(true, onClick)

@Composable
private fun Modifier.pressable(highlight: Boolean, onClick: () -> Unit): Modifier {
    val source = remember { MutableInteractionSource() }
    val pressed by source.collectIsPressedAsState()
    val scale by animateFloatAsState(if (pressed) 0.96f else 1f, spring(dampingRatio = 0.6f, stiffness = 500f), label = "press")
    return this
        .graphicsLayer { scaleX = scale; scaleY = scale }
        .clickable(interactionSource = source, indication = if (highlight) LocalIndication.current else null, onClick = onClick)
}

/** Round header button for Learn and Settings, lit blue while its sheet is open. */
@Composable
private fun HeaderButton(icon: ImageVector, label: String, on: Boolean, onClick: () -> Unit) {
    val pal = LocalPalette.current
    val tint by animateColorAsState(if (on) Blue else pal.icon, label = "headerTint")
    Box(Modifier.size(38.dp).pressable(false, onClick).homeCard(CircleShape), contentAlignment = Alignment.Center) {
        Icon(icon, label, tint = tint, modifier = Modifier.size(20.dp))
    }
}

private val NewButtonSize = 64.dp

private class MenuAction(
    val icon: ImageVector,
    val label: String,
    val hint: String,
    val primary: Boolean = false,
    val onClick: () -> Unit
)

/**
 * The New button and the card that pops out above it. The + turns into an X and the card springs up from the
 * button. Each row is an icon tile, a label and a one-line hint, and the row next to the button is the main action.
 */
@Composable
private fun NewMenu(modifier: Modifier, open: Boolean, onToggle: () -> Unit, actions: List<MenuAction>) {
    val pal = LocalPalette.current
    val rotation by animateFloatAsState(if (open) 135f else 0f, spring(dampingRatio = 0.6f, stiffness = 400f), label = "fabTurn")
    val t = remember { Animatable(0f) }
    LaunchedEffect(open) {
        if (open) t.animateTo(1f, spring(dampingRatio = 0.6f, stiffness = 380f)) else t.animateTo(0f, tween(130))
    }

    Column(
        modifier.padding(horizontal = 20.dp, vertical = 16.dp),
        horizontalAlignment = Alignment.End,
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        if (t.value > 0.01f) {
            Column(
                Modifier
                    .graphicsLayer {
                        alpha = t.value.coerceIn(0f, 1f)
                        translationY = (1f - t.value) * 32.dp.toPx()
                        val sc = 0.85f + 0.15f * t.value
                        scaleX = sc; scaleY = sc
                        transformOrigin = TransformOrigin(1f, 1f)
                    }
                    .width(264.dp)
                    .homeCard(RoundedCornerShape(20.dp))
                    .padding(6.dp)
            ) {
                actions.forEachIndexed { i, action ->
                    if (i > 0) Box(
                        Modifier.fillMaxWidth().padding(start = 60.dp, end = 10.dp).height(1.dp)
                            .background(pal.outline.copy(alpha = 0.5f))
                    )
                    MenuRow(action, enabled = open)
                }
            }
        }
        Box(
            Modifier.size(NewButtonSize).clip(CircleShape).background(Blue).pressable(onToggle),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                Icons.Filled.Add, if (open) "Close menu" else "New storyboard", tint = Color.White,
                modifier = Modifier.size(30.dp).graphicsLayer { rotationZ = rotation }
            )
        }
    }
}

@Composable
private fun MenuRow(action: MenuAction, enabled: Boolean) {
    val pal = LocalPalette.current
    Row(
        Modifier.fillMaxWidth().clip(RoundedCornerShape(14.dp))
            .clickable(enabled = enabled, onClickLabel = action.label, onClick = action.onClick)
            .padding(horizontal = 10.dp, vertical = 8.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(
            Modifier.size(38.dp).clip(RoundedCornerShape(11.dp)).background(if (action.primary) Blue else pal.iconTile),
            contentAlignment = Alignment.Center
        ) {
            Icon(action.icon, null, tint = if (action.primary) Color.White else pal.icon, modifier = Modifier.size(20.dp))
        }
        Column(Modifier.padding(start = 12.dp)) {
            Text(action.label, color = pal.text, fontSize = 15.sp, fontWeight = FontWeight.Medium, maxLines = 1)
            Text(action.hint, color = pal.muted, fontSize = 12.sp, maxLines = 1)
        }
    }
}


@Composable
private fun SectionHeader(title: String, count: String? = null, modifier: Modifier = Modifier, trailing: @Composable () -> Unit = {}) {
    val pal = LocalPalette.current
    Row(modifier.fillMaxWidth().padding(start = 18.dp, end = 12.dp, top = 26.dp, bottom = 10.dp), verticalAlignment = Alignment.CenterVertically) {
        Text(title, fontSize = 20.sp, fontWeight = FontWeight.Bold, color = pal.text)
        if (count != null) {
            Text(
                count, fontSize = 12.sp, color = pal.muted, fontWeight = FontWeight.Bold,
                modifier = Modifier.padding(start = 10.dp).clip(RoundedCornerShape(10.dp)).background(pal.chip).padding(horizontal = 8.dp, vertical = 3.dp)
            )
        }
        Spacer(Modifier.weight(1f))
        trailing()
    }
}

@Composable
private fun ViewToggle(listMode: Boolean, onListMode: (Boolean) -> Unit) {
    val pal = LocalPalette.current
    val gridTint by animateColorAsState(if (!listMode) pal.text else pal.muted, label = "gridTint")
    val listTint by animateColorAsState(if (listMode) pal.text else pal.muted, label = "listTint")
    Row(Modifier.clip(RoundedCornerShape(14.dp)).background(pal.chip)) {
        IconButton(onClick = { onListMode(false) }, modifier = Modifier.clip(RoundedCornerShape(14.dp)).background(if (!listMode) Blue.copy(alpha = 0.3f) else Color.Transparent)) { Icon(Icons.Filled.GridView, "Grid view", tint = gridTint) }
        IconButton(onClick = { onListMode(true) }, modifier = Modifier.clip(RoundedCornerShape(14.dp)).background(if (listMode) Blue.copy(alpha = 0.3f) else Color.Transparent)) { Icon(Icons.AutoMirrored.Filled.ViewList, "List view", tint = listTint) }
    }
}

@Composable
private fun NewStoryboardCard(modifier: Modifier, onNew: () -> Unit) {
    val pal = LocalPalette.current
    Column(
        modifier.clip(RoundedCornerShape(16.dp)).background(pal.chip).clickable(onClick = onNew),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Icon(Icons.Filled.Add, null, tint = pal.text)
        Text("New storyboard", color = pal.text, fontSize = 13.sp)
    }
}

private fun LazyListScope.projectSection(
    projects: List<Project>,
    resumeProject: Project?,
    resumePanelId: String,
    listMode: Boolean,
    onListMode: (Boolean) -> Unit,
    cardWidth: Dp,
    onOpenProject: (String) -> Unit,
    onOpenPanel: (String, String) -> Unit,
    onRename: (Project) -> Unit,
    onDelete: (Project) -> Unit,
    onNew: () -> Unit,
    onSample: () -> Unit = {},
    onOpenFile: () -> Unit,
    onAudio: () -> Unit,
    sideColumn: Boolean = false
) {
    // Open file / From audio live in the floating bar and the New sheet now, so the list starts right under the header.
    if (projects.isEmpty()) {
        item { EmptyState(Modifier.appear(2), onNew, onSample, showExtras = !sideColumn) }
        return
    }
    if (resumeProject != null && projects.size > 1) {
        item {
            val idx = resumeProject.panels.indexOfFirst { it.id == resumePanelId }.let { if (it < 0) 0 else it }
            ResumeCard(resumeProject, idx, Modifier.appear(2)) { onOpenPanel(resumeProject.id, resumePanelId) }
        }
    }
    item {
        SectionHeader("Your storyboards", projects.size.toString(), Modifier.appear(3)) { ViewToggle(listMode, onListMode) }
    }
    if (listMode) {
        itemsIndexed(projects, key = { _, p -> p.id }) { i, project ->
            ProjectRow(project, Modifier.appear(i), { onOpenProject(project.id) }, { onRename(project) }, { onDelete(project) })
        }
        item { NewStoryboardCard(Modifier.fillMaxWidth().padding(horizontal = 18.dp, vertical = 8.dp).height(64.dp), onNew) }
    } else {
        item {
            LazyRow(contentPadding = PaddingValues(horizontal = 18.dp), horizontalArrangement = Arrangement.spacedBy(14.dp)) {
                itemsIndexed(projects, key = { _, p -> p.id }) { i, project ->
                    ProjectCard(project, cardWidth, Modifier.appear(i), { onOpenProject(project.id) }, { onRename(project) }, { onDelete(project) })
                }
                item { NewStoryboardCard(Modifier.width(cardWidth).aspectRatio(4f / 3f), onNew) }
            }
        }
    }
}


/** Three drawing-free shots with captions, shot types and camera moves, so a new user can press play and explore straight away. */
private fun samplePanels(): List<Panel> = listOf(
    Panel(
        shot = "Shot 01", shotType = "Establishing", frames = 72, transition = "Cut",
        notes = "A quiet street at night. Press play to watch the whole sample.",
        dialogue = "Welcome to PreViz. This is shot 1.",
        camMove = "Pan", camStart = CamBox(0.35f, 0.5f, 0.7f), camEnd = CamBox(0.65f, 0.5f, 0.7f)
    ),
    Panel(
        shot = "Shot 02", shotType = "Medium", angle = "Low", frames = 48, transition = "Dissolve",
        notes = "Tap the shot to draw on it.",
        dialogue = "Draw on any shot.",
        camMove = "Zoom", camStart = CamBox(0.5f, 0.5f, 1f), camEnd = CamBox(0.5f, 0.5f, 0.6f)
    ),
    Panel(
        shot = "Shot 03", shotType = "Close-up", frames = 72, transition = "Cut",
        notes = "Add audio on the timeline, then export from the Menu.",
        dialogue = "Add sound, then export when you are done."
    )
)

@Composable
private fun EmptyState(modifier: Modifier, onNew: () -> Unit, onSample: () -> Unit, showExtras: Boolean) {
    // landscape puts the sample preview and tips in the right column (see modesSection); portrait stacks them under the card
    Column(modifier.fillMaxWidth().padding(horizontal = 18.dp, vertical = 24.dp), verticalArrangement = Arrangement.spacedBy(18.dp)) {
        StartCard(Modifier.fillMaxWidth(), onNew, onSample)
        if (showExtras) {
            SamplePreview(onSample)
            TipsCard()
        }
    }
}

@Composable
private fun StartCard(modifier: Modifier, onNew: () -> Unit, onSample: () -> Unit) {
    val pal = LocalPalette.current
    Column(
        modifier.homeCard(RoundedCornerShape(22.dp)).padding(horizontal = 22.dp, vertical = 28.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Canvas(Modifier.width(160.dp).height(110.dp)) { folderArt(pal.icon) }
        Text("Start your first storyboard", fontSize = 21.sp, fontWeight = FontWeight.Bold, color = pal.text, modifier = Modifier.padding(top = 24.dp))
        Text(
            "Make your first animatic in three steps:",
            color = pal.muted, fontSize = 15.sp, textAlign = TextAlign.Center, lineHeight = 21.sp, modifier = Modifier.padding(top = 10.dp)
        )
        // each step is tappable: the first starts a new storyboard, the others open the sample so you can see them in action (no separate buttons: New is in the bottom bar)
        listOf("Create a storyboard" to onNew, "Draw a shot" to onSample, "Press play to watch it, then export" to onSample).forEachIndexed { i, (t, go) ->
            Row(
                Modifier.padding(top = 8.dp).fillMaxWidth().clip(RoundedCornerShape(14.dp)).clickable(onClick = go).padding(vertical = 4.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(Modifier.size(26.dp).clip(CircleShape).background(Blue), contentAlignment = Alignment.Center) {
                    Text("${i + 1}", color = Color.White, fontSize = 13.sp, fontWeight = FontWeight.Bold)
                }
                Text(t, color = pal.text, fontSize = 15.sp, modifier = Modifier.padding(start = 12.dp))
            }
        }
    }
}

/**
 * A live, looping preview of the sample animatic: the three sample shots play one after another with their captions, and the
 * blue frame shows each camera move. Drawn on the spot, so it needs no saved project. Tap it to open the real sample.
 */
@Composable
private fun SamplePreview(onOpen: () -> Unit) {
    val pal = LocalPalette.current
    val panels = remember { samplePanels() }
    val fps = 24
    val total = remember { panels.sumOf { it.frames } }
    var frame by remember { androidx.compose.runtime.mutableFloatStateOf(0f) }
    LaunchedEffect(Unit) {
        var last = androidx.compose.runtime.withFrameNanos { it }
        while (true) {
            val now = androidx.compose.runtime.withFrameNanos { it }
            frame = (frame + ((now - last) / 1_000_000_000f).coerceAtMost(0.1f) * fps) % total
            last = now
        }
    }
    val starts = remember { panels.runningFold(0) { acc, p -> acc + p.frames } }
    val idx = starts.indexOfLast { it <= frame }.coerceIn(0, panels.lastIndex)
    val panel = panels[idx]
    val cam = camBoxAt(panel, fps, frame - starts[idx])

    Column(Modifier.fillMaxWidth().homeCard(RoundedCornerShape(22.dp)).clickable(onClick = onOpen).padding(14.dp)) {
        Box(Modifier.fillMaxWidth().aspectRatio(16f / 9f).clip(RoundedCornerShape(14.dp))) {
            Canvas(Modifier.fillMaxSize()) {
                val w = size.width
                val h = size.height
                val ink = Color(0xFF2B2A28)
                val line = 3.dp.toPx()
                val st = Stroke(width = line, cap = StrokeCap.Round, join = StrokeJoin.Round)
                drawRect(Color(0xFFECE8DC))
                drawLine(ink, Offset(0f, h * 0.78f), Offset(w, h * 0.78f), line, StrokeCap.Round)
                when (idx) {
                    0 -> {
                        // a quiet street at night: a moon, two buildings and a lamp post
                        drawCircle(ink, h * 0.08f, Offset(w * 0.8f, h * 0.2f), style = st)
                        drawRect(ink, Offset(w * 0.1f, h * 0.38f), Size(w * 0.16f, h * 0.4f), style = st)
                        drawRect(ink, Offset(w * 0.3f, h * 0.28f), Size(w * 0.14f, h * 0.5f), style = st)
                        drawLine(ink, Offset(w * 0.62f, h * 0.78f), Offset(w * 0.62f, h * 0.4f), line, StrokeCap.Round)
                        drawLine(ink, Offset(w * 0.62f, h * 0.4f), Offset(w * 0.68f, h * 0.4f), line, StrokeCap.Round)
                    }
                    1 -> {
                        // a stick figure
                        val x = w * 0.5f
                        drawCircle(ink, h * 0.09f, Offset(x, h * 0.35f), style = st)
                        drawLine(ink, Offset(x, h * 0.44f), Offset(x, h * 0.64f), line, StrokeCap.Round)
                        drawLine(ink, Offset(x - w * 0.07f, h * 0.52f), Offset(x + w * 0.07f, h * 0.52f), line, StrokeCap.Round)
                        drawLine(ink, Offset(x, h * 0.64f), Offset(x - w * 0.05f, h * 0.78f), line, StrokeCap.Round)
                        drawLine(ink, Offset(x, h * 0.64f), Offset(x + w * 0.05f, h * 0.78f), line, StrokeCap.Round)
                    }
                    else -> {
                        // a close-up face
                        drawCircle(ink, h * 0.3f, Offset(w * 0.5f, h * 0.48f), style = st)
                        drawCircle(ink, h * 0.025f, Offset(w * 0.43f, h * 0.42f))
                        drawCircle(ink, h * 0.025f, Offset(w * 0.57f, h * 0.42f))
                        drawLine(ink, Offset(w * 0.44f, h * 0.58f), Offset(w * 0.56f, h * 0.58f), line, StrokeCap.Round)
                    }
                }
                // the camera: everything outside the frame is dimmed, the frame itself is outlined
                val cw = w * cam.scale
                val ch = h * cam.scale
                val left = (cam.cx * w - cw / 2f).coerceIn(0f, w - cw)
                val top = (cam.cy * h - ch / 2f).coerceIn(0f, h - ch)
                val dim = Color(0x80000000)
                drawRect(dim, Offset(0f, 0f), Size(w, top))
                drawRect(dim, Offset(0f, top + ch), Size(w, h - top - ch))
                drawRect(dim, Offset(0f, top), Size(left, ch))
                drawRect(dim, Offset(left + cw, top), Size(w - left - cw, ch))
                drawRect(Blue, Offset(left, top), Size(cw, ch), style = Stroke(2.dp.toPx()))
            }
            Text(
                "${panel.shot} \u00B7 ${panel.shotType}", color = Color.White, fontSize = 11.sp, fontWeight = FontWeight.SemiBold,
                modifier = Modifier.align(Alignment.TopStart).padding(8.dp).clip(RoundedCornerShape(8.dp)).background(Color(0xB3000000)).padding(horizontal = 8.dp, vertical = 3.dp)
            )
            Text(
                "\u201C${panel.dialogue}\u201D", color = Color.White, fontSize = 12.sp, textAlign = TextAlign.Center, maxLines = 2,
                modifier = Modifier.align(Alignment.BottomCenter).padding(start = 12.dp, end = 12.dp, bottom = 12.dp)
                    .clip(RoundedCornerShape(8.dp)).background(Color(0xB3000000)).padding(horizontal = 10.dp, vertical = 4.dp)
            )
            Box(Modifier.align(Alignment.BottomStart).fillMaxWidth(frame / total).height(3.dp).background(Blue))
        }
        Row(Modifier.padding(top = 12.dp), verticalAlignment = Alignment.CenterVertically) {
            Column(Modifier.weight(1f)) {
                Text("Sample animatic", fontSize = 16.sp, fontWeight = FontWeight.Bold, color = pal.text)
                Text("${total / fps} seconds \u00B7 ${panels.size} shots \u00B7 tap to open and edit", fontSize = 13.sp, color = pal.muted, modifier = Modifier.padding(top = 2.dp))
            }
            Box(Modifier.size(40.dp).clip(CircleShape).background(Blue), contentAlignment = Alignment.Center) {
                Icon(Icons.Filled.PlayArrow, "Open the sample", tint = Color.White, modifier = Modifier.size(24.dp))
            }
        }
    }
}

private val homeTips = listOf(
    "Draw a shot" to "Tap a shot to draw on it.",
    "Undo covers everything" to "Undo and Redo include adding or removing frames and audio, not just strokes.",
    "Cards open beside the tool" to "Brush, Fill, Filters and the color picker open level with the button you tapped.",
    "Float your references" to "Drag the Navigator or a reference picture anywhere over the canvas by its title.",
    "Brush in one tap" to "Tap Brush again to open the brush library. With the color picker open, one tap does it.",
    "Add sound, then export" to "Add audio on the timeline, then export from the Menu when you are done."
)

/** One tip at a time, changing every few seconds; tap a dot to jump to a tip. */
@Composable
private fun TipsCard() {
    val pal = LocalPalette.current
    var i by remember { mutableStateOf(0) }
    // restarts whenever the tip changes, so choosing a tip by hand gives it a full turn
    LaunchedEffect(i) {
        kotlinx.coroutines.delay(5000)
        i = (i + 1) % homeTips.size
    }
    Column(Modifier.fillMaxWidth().homeCard(RoundedCornerShape(22.dp)).padding(18.dp)) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Icon(Icons.Filled.Lightbulb, null, tint = pal.icon, modifier = Modifier.size(20.dp))
            Text("Tips", fontSize = 16.sp, fontWeight = FontWeight.Bold, color = pal.text, modifier = Modifier.padding(start = 8.dp))
        }
        androidx.compose.animation.Crossfade(i, label = "tip", modifier = Modifier.padding(top = 12.dp).height(76.dp)) { n ->
            Column {
                Text(homeTips[n].first, fontSize = 15.sp, fontWeight = FontWeight.SemiBold, color = pal.text)
                Text(homeTips[n].second, fontSize = 14.sp, lineHeight = 20.sp, color = pal.muted, modifier = Modifier.padding(top = 4.dp))
            }
        }
        Row(Modifier.padding(top = 10.dp), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            homeTips.indices.forEach { n ->
                Box(Modifier.size(8.dp).clip(CircleShape).background(if (n == i) Blue else pal.chip).clickable { i = n })
            }
        }
    }
}

@Composable
private fun ResumeCard(project: Project, panelIndex: Int, modifier: Modifier, onResume: () -> Unit) {
    val pal = LocalPalette.current
    val panel = project.panels.getOrNull(panelIndex)
    val date = remember(project.updatedAt) { SimpleDateFormat("d MMM yyyy", Locale.getDefault()).format(Date(project.updatedAt)) }
    Column(modifier.padding(horizontal = 18.dp)) {
        Text("Resume last session", color = pal.muted, fontSize = 15.sp, modifier = Modifier.padding(top = 24.dp, bottom = 10.dp))
        Row(
            Modifier.fillMaxWidth().homeCard(RoundedCornerShape(22.dp)).padding(14.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(Modifier.weight(1.05f).aspectRatio(1.4f).pressable(onResume).clip(RoundedCornerShape(16.dp))) {
                ProjectCover(project, Modifier.fillMaxSize())
                Box(
                    Modifier.align(Alignment.Center).size(52.dp).clip(CircleShape).background(Color(0x99000000)),
                    contentAlignment = Alignment.Center
                ) { Icon(Icons.Filled.PlayArrow, "Resume", tint = Color.White, modifier = Modifier.size(30.dp)) }
                DurationPill(clock(project.totalFrames, project.fps), Modifier.align(Alignment.TopEnd).padding(8.dp))
            }
            Column(Modifier.weight(1f).padding(start = 14.dp)) {
                Text(project.name, color = pal.text, fontSize = 20.sp, fontWeight = FontWeight.Bold, maxLines = 1, overflow = TextOverflow.Ellipsis)
                Text(
                    (panel?.scene ?: "Scene 1") + " \u2022 Panel ${panelIndex + 1}", color = pal.muted, fontSize = 14.sp,
                    modifier = Modifier.padding(top = 4.dp), maxLines = 1, overflow = TextOverflow.Ellipsis
                )
                Text("${project.panels.size} panels \u2022 Edited $date", color = pal.muted, fontSize = 14.sp, maxLines = 1, overflow = TextOverflow.Ellipsis)
                Box(
                    Modifier.padding(top = 12.dp).fillMaxWidth().height(44.dp).pressable(onResume).clip(RoundedCornerShape(22.dp)).background(Blue),
                    contentAlignment = Alignment.Center
                ) { Text("Resume drawing", color = Color.White, fontSize = 14.sp, fontWeight = FontWeight.Bold, maxLines = 1) }
            }
        }
    }
}

/** The shots of the resume project, two per row. Tapping one opens the editor on that shot. */
@Composable
private fun ShotsCard(project: Project, modifier: Modifier, onOpen: (String) -> Unit) {
    val pal = LocalPalette.current
    val shown = project.panels.take(6)
    Column(modifier.padding(horizontal = 18.dp)) {
        Column(Modifier.fillMaxWidth().homeCard(RoundedCornerShape(22.dp)).padding(12.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
            shown.chunked(2).forEachIndexed { row, pair ->
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    pair.forEachIndexed { col, p ->
                        Box(Modifier.weight(1f).aspectRatio(1.6f).pressable { onOpen(p.id) }.clip(RoundedCornerShape(12.dp))) {
                            PanelImage(p.thumb, Modifier.fillMaxSize(), 320, ContentScale.Crop)
                            DurationPill("${row * 2 + col + 1}", Modifier.align(Alignment.BottomStart).padding(6.dp))
                            DurationPill("${seconds(p.frames, project.fps)}s", Modifier.align(Alignment.BottomEnd).padding(6.dp))
                        }
                    }
                    if (pair.size == 1) Spacer(Modifier.weight(1f))
                }
            }
            if (project.panels.size > shown.size) {
                Text("+${project.panels.size - shown.size} more shots", color = pal.muted, fontSize = 13.sp)
            }
        }
    }
}

/** Google Drive status with a button that opens the sync page. */
@Composable
private fun DriveCard(connected: Boolean, modifier: Modifier, onSync: () -> Unit) {
    val pal = LocalPalette.current
    Row(
        modifier.padding(horizontal = 18.dp, vertical = 14.dp).fillMaxWidth().homeCard(RoundedCornerShape(22.dp)).padding(14.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(if (connected) Icons.Filled.CloudDone else Icons.Filled.CloudOff, null, tint = if (connected) Blue else pal.muted, modifier = Modifier.size(26.dp))
        Column(Modifier.weight(1f).padding(horizontal = 12.dp)) {
            Text(if (connected) "Google Drive connected" else "Drive not connected", color = pal.text, fontSize = 15.sp, fontWeight = FontWeight.Bold, maxLines = 1)
            Text(if (connected) "Your storyboards sync across devices" else "Back up and sync your storyboards", color = pal.muted, fontSize = 13.sp, maxLines = 1, overflow = TextOverflow.Ellipsis)
        }
        Box(
            Modifier.height(38.dp).pressable(onSync).clip(RoundedCornerShape(19.dp)).background(Blue).padding(horizontal = 16.dp),
            contentAlignment = Alignment.Center
        ) { Text(if (connected) "Sync" else "Connect", color = Color.White, fontSize = 13.sp, fontWeight = FontWeight.Bold, maxLines = 1) }
    }
}

private val HomeTips = listOf(
    "Hold the mic on the timeline to record a voice-over against your shots.",
    "Tap Select several, then change the length of many shots at once.",
    "Pick Pan, Zoom or Tilt, then Edit camera to frame the start and end of a move.",
    "Long-press any tool icon to see its name.",
    "Onion skin in the timeline options shows the shot before as a faint ghost."
)

/** One tip, picked each time the home screen opens. Tapping it opens Learn. */
@Composable
private fun TipCard(modifier: Modifier, onLearn: () -> Unit) {
    val pal = LocalPalette.current
    val tip = remember { HomeTips.random() }
    Row(
        modifier.padding(horizontal = 18.dp).fillMaxWidth().pressable(onLearn).homeCard(RoundedCornerShape(22.dp)).padding(14.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(Icons.Filled.Lightbulb, null, tint = pal.muted, modifier = Modifier.size(24.dp))
        Column(Modifier.weight(1f).padding(start = 12.dp)) {
            Text("Tip", color = pal.muted, fontSize = 12.sp, fontWeight = FontWeight.Bold)
            Text(tip, color = pal.text, fontSize = 14.sp)
        }
    }
}

@Composable
private fun DurationPill(text: String, modifier: Modifier = Modifier) {
    Box(modifier.clip(RoundedCornerShape(9.dp)).background(Color(0xCC1E1E22)).padding(horizontal = 8.dp, vertical = 3.dp)) {
        Text(text, color = Color.White, fontSize = 12.sp, fontWeight = FontWeight.Bold)
    }
}

/** Cream sketch cover: the first drawn panel if there is one, otherwise a cream stick-figure sketch. */
@Composable
internal fun ProjectCover(project: Project, modifier: Modifier) {
    val cover = project.panels.firstOrNull { it.thumb != null }?.thumb
    if (cover != null) {
        PanelImage(cover, modifier, 400, ContentScale.Crop)
    } else {
        Canvas(modifier) {
            drawRect(Paper)
            val ground = size.height * 0.86f
            drawLine(Ink, Offset(0f, ground), Offset(size.width, ground), 4f)
            figure(size.width * 0.5f, ground, size.height * 0.6f)
        }
    }
}

@Composable
private fun ProjectCard(project: Project, width: Dp, modifier: Modifier, onClick: () -> Unit, onRename: () -> Unit, onDelete: () -> Unit) {
    val pal = LocalPalette.current
    var menu by remember { mutableStateOf(false) }
    val date = remember(project.updatedAt) { SimpleDateFormat("d MMM yyyy", Locale.getDefault()).format(Date(project.updatedAt)) }
    Column(modifier.width(width)) {
        Box(Modifier.fillMaxWidth().aspectRatio(1.35f).pressable(onClick).clip(RoundedCornerShape(16.dp))) {
            ProjectCover(project, Modifier.fillMaxSize())
            DurationPill(clock(project.totalFrames, project.fps), Modifier.align(Alignment.TopEnd).padding(7.dp))
            Box(Modifier.align(Alignment.BottomEnd).padding(4.dp)) {
                // a small dark chip with three dots, the same tone as the duration pill, so it reads on any cover
                IconButton(onClick = { menu = true }, modifier = Modifier.size(40.dp)) {
                    Box(Modifier.size(28.dp).clip(CircleShape).background(Color(0xCC1E1E22)), contentAlignment = Alignment.Center) {
                        Icon(Icons.Filled.MoreVert, "Options", tint = Color.White, modifier = Modifier.size(18.dp))
                    }
                }
                ProjectMenu(menu, { menu = false }, project.name, onRename, onDelete)
            }
        }
        Text(project.name, color = pal.text, fontSize = 15.sp, fontWeight = FontWeight.Bold, maxLines = 1, overflow = TextOverflow.Ellipsis, modifier = Modifier.padding(top = 8.dp))
        Text("${project.panels.size} panels \u2022 $date", color = pal.muted, fontSize = 13.sp, maxLines = 1, overflow = TextOverflow.Ellipsis)
    }
}

@Composable
private fun ProjectRow(project: Project, modifier: Modifier, onClick: () -> Unit, onRename: () -> Unit, onDelete: () -> Unit) {
    val pal = LocalPalette.current
    var menu by remember { mutableStateOf(false) }
    val date = remember(project.updatedAt) { SimpleDateFormat("d MMM yyyy", Locale.getDefault()).format(Date(project.updatedAt)) }
    Row(
        modifier.fillMaxWidth().padding(horizontal = 18.dp).padding(bottom = 10.dp)
            .pressable(onClick)
            .homeCard(RoundedCornerShape(18.dp))
            .padding(10.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(Modifier.width(96.dp).aspectRatio(1.4f).clip(RoundedCornerShape(12.dp))) {
            ProjectCover(project, Modifier.fillMaxSize())
            DurationPill(clock(project.totalFrames, project.fps), Modifier.align(Alignment.TopEnd).padding(5.dp))
        }
        Column(Modifier.weight(1f).padding(start = 12.dp)) {
            Text(project.name, color = pal.text, fontSize = 16.sp, fontWeight = FontWeight.Bold, maxLines = 1, overflow = TextOverflow.Ellipsis)
            Text(date, color = pal.muted, fontSize = 13.sp)
            Text("${project.panels.size} panels", color = pal.muted, fontSize = 13.sp)
        }
        Box {
            IconButton(onClick = { menu = true }) { Icon(Icons.Filled.MoreVert, "Options", tint = pal.muted) }
            ProjectMenu(menu, { menu = false }, project.name, onRename, onDelete)
        }
    }
}

@Composable
private fun ProjectMenu(open: Boolean, onDismiss: () -> Unit, name: String, onRename: () -> Unit, onDelete: () -> Unit) {
    PalPopup(open, onDismiss, name) {
        PalRow(Icons.Filled.Edit, "Rename") { onDismiss(); onRename() }
        PalDivider()
        PalRow(Icons.Filled.Delete, "Delete") { onDismiss(); onDelete() }
    }
}



private fun DrawScope.folderArt(color: Color) {
    val w = size.width
    val h = size.height
    val sw = 2.dp.toPx()
    val st = Stroke(sw, cap = StrokeCap.Round, join = StrokeJoin.Round)
    val dash = Stroke(sw, cap = StrokeCap.Round, join = StrokeJoin.Round, pathEffect = PathEffect.dashPathEffect(floatArrayOf(10f, 9f)))
    drawRoundRect(color, Offset(0f, h * 0.22f), Size(w * 0.3f, h * 0.55f), CornerRadius(10f), style = dash)
    drawRoundRect(color, Offset(w * 0.7f, h * 0.22f), Size(w * 0.3f, h * 0.55f), CornerRadius(10f), style = dash)
    val left = w * 0.22f
    val right = w * 0.78f
    val path = Path().apply {
        moveTo(left, h * 0.05f); lineTo(left + w * 0.2f, h * 0.05f); lineTo(left + w * 0.27f, h * 0.18f)
        lineTo(right, h * 0.18f); lineTo(right, h * 0.95f); lineTo(left, h * 0.95f); close()
    }
    drawPath(path, color, style = st)
    drawRoundRect(color, Offset(w * 0.4f, h * 0.45f), Size(w * 0.2f, h * 0.22f), CornerRadius(6f), style = dash)
}
