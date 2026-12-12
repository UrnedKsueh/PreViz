package com.previz.app.screens

import com.previz.app.datamodel.timecode
import com.previz.app.datamodel.seconds
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.previz.app.screens.components.BadgeText
import com.previz.app.ui.theme.Blue
import com.previz.app.screens.components.ForceOrientation
import com.previz.app.ui.theme.Muted
import com.previz.app.ui.theme.OutlineLine
import com.previz.app.datamodel.Panel
import com.previz.app.screens.components.PanelImage
import com.previz.app.ui.theme.SceneColors
import com.previz.app.ui.theme.Surface0

@Composable
fun StructureScreen(projectId: String, vm: AppViewModel, onBack: () -> Unit, onOpenPanel: (String) -> Unit) {
    ForceOrientation(false)
    val projects by vm.projects.collectAsState()
    val project = projects.firstOrNull { it.id == projectId }
    if (project == null) {
        LaunchedEffect(Unit) { onBack() }
        return
    }
    var collapsed by remember { mutableStateOf(setOf<String>()) }
    val acts = project.panels.map { it.act }.distinct()
    val starts = project.starts

    Column(Modifier.fillMaxSize().background(Color.Black).statusBarsPadding().navigationBarsPadding()) {
        Row(Modifier.fillMaxWidth().padding(start = 6.dp, end = 16.dp, top = 6.dp), verticalAlignment = Alignment.CenterVertically) {
            IconButton(onClick = onBack) { Icon(Icons.AutoMirrored.Filled.ArrowBack, "Back", tint = Color.White) }
            Column(Modifier.weight(1f)) {
                Text(project.name, fontSize = 21.sp, fontWeight = FontWeight.Bold)
                Text("${project.panels.size} panels, ${timecode(project.totalFrames, project.fps).substring(3)} at ${project.fps}fps", color = Muted, fontSize = 13.sp)
            }
        }
        Column(Modifier.weight(1f).verticalScroll(rememberScrollState()).padding(top = 8.dp)) {
            acts.forEachIndexed { ai, act ->
                val actPanels = project.panels.filter { it.act == act }
                val actKey = "a:$act"
                Column(Modifier.padding(horizontal = 14.dp).padding(bottom = 10.dp).clip(RoundedCornerShape(16.dp)).background(Surface0)) {
                    Row(
                        Modifier.fillMaxWidth().clickable { collapsed = if (actKey in collapsed) collapsed - actKey else collapsed + actKey }.padding(12.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Box(Modifier.size(12.dp).clip(RoundedCornerShape(4.dp)).background(SceneColors[ai % SceneColors.size]))
                        Text(act, fontWeight = FontWeight.Bold, modifier = Modifier.padding(start = 8.dp).weight(1f))
                        Text("${actPanels.size} panels, ${timecode(actPanels.sumOf { it.frames }, project.fps).substring(3)}", fontSize = 12.sp, color = Muted)
                    }
                    if (actKey !in collapsed) {
                        val scenes = actPanels.map { it.scene }.distinct()
                        scenes.forEach { scene ->
                            val scenePanels = actPanels.filter { it.scene == scene }
                            val color = SceneColors[scenePanels.first().colorIndex % SceneColors.size]
                            Column(Modifier.padding(start = 20.dp, end = 12.dp, bottom = 8.dp)) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Box(Modifier.size(10.dp).clip(RoundedCornerShape(3.dp)).background(color))
                                    Text(scene, fontSize = 14.sp, fontWeight = FontWeight.Bold, modifier = Modifier.padding(start = 8.dp))
                                }
                                scenePanels.map { it.shot }.distinct().forEach { shot ->
                                    val shotPanels = scenePanels.filter { it.shot == shot }
                                    Column(Modifier.padding(start = 6.dp, top = 6.dp).border(0.dp, Color.Transparent).padding(start = 8.dp)) {
                                        Row {
                                            Text(shot, fontSize = 12.5.sp, fontWeight = FontWeight.Bold, modifier = Modifier.weight(1f))
                                            Text("${shotPanels.size} panels, ${seconds(shotPanels.sumOf { it.frames }, project.fps)} s", fontSize = 11.sp, color = Muted)
                                        }
                                        LazyRow(Modifier.padding(top = 4.dp), horizontalArrangement = Arrangement.spacedBy(5.dp)) {
                                            itemsIndexed(shotPanels) { _, p ->
                                                val number = project.panels.indexOfFirst { it.id == p.id } + 1
                                                Box(
                                                    Modifier.width(72.dp).aspectRatio(project.aspect).clip(RoundedCornerShape(6.dp))
                                                        .clickable { onOpenPanel(p.id) }
                                                ) {
                                                    PanelImage(p.thumb, Modifier.fillMaxSize(), 240)
                                                    BadgeText("$number", Modifier.align(Alignment.TopStart).padding(2.dp))
                                                }
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }
            Row(Modifier.padding(horizontal = 14.dp), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                val last = project.panels.lastOrNull()
                Box(
                    Modifier.weight(1f).height(44.dp).clip(RoundedCornerShape(14.dp)).border(1.dp, OutlineLine, RoundedCornerShape(14.dp))
                        .clickable {
                            val n = project.panels.map { it.scene }.distinct().size + 1
                            val id = vm.addPanel(project.id, Panel(act = last?.act ?: "Act 1", scene = "Scene $n", shot = "Shot 01", colorIndex = n % SceneColors.size))
                            onOpenPanel(id)
                        },
                    contentAlignment = Alignment.Center
                ) { Text("+ Add scene", fontSize = 14.sp, fontWeight = FontWeight.Bold) }
                Box(
                    Modifier.weight(1f).height(44.dp).clip(RoundedCornerShape(14.dp)).border(1.dp, OutlineLine, RoundedCornerShape(14.dp))
                        .clickable {
                            val n = acts.size + 1
                            val id = vm.addPanel(project.id, Panel(act = "Act $n", scene = "Scene 1", shot = "Shot 01", colorIndex = n % SceneColors.size))
                            onOpenPanel(id)
                        },
                    contentAlignment = Alignment.Center
                ) { Text("+ Add act", fontSize = 14.sp, fontWeight = FontWeight.Bold) }
            }
            Spacer(Modifier.height(16.dp))
        }
        Box(
            Modifier.fillMaxWidth().padding(16.dp).height(50.dp).clip(RoundedCornerShape(16.dp)).background(Blue)
                .clickable { onOpenPanel(project.panels.firstOrNull()?.id ?: "") },
            contentAlignment = Alignment.Center
        ) { Text("Open editor", fontWeight = FontWeight.Bold, fontSize = 17.sp) }
    }
}
