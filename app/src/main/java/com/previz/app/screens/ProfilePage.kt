package com.previz.app.screens

import androidx.compose.material.icons.filled.CalendarToday
import androidx.compose.material.icons.filled.Schedule
import androidx.compose.material.icons.filled.Image
import androidx.compose.material.icons.filled.GridView
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.fillMaxSize
import android.widget.Toast
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.relocation.bringIntoViewRequester
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.PhotoCamera
import androidx.compose.material.icons.filled.Sync
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlinx.coroutines.launch
import com.previz.app.datasource.ActivityLog
import com.previz.app.ui.theme.Blue
import com.previz.app.datasource.DriveAuth
import com.previz.app.helper.Images
import com.previz.app.ui.theme.LocalPalette
import com.previz.app.screens.components.PalDivider
import com.previz.app.screens.components.PalGroup
import com.previz.app.screens.components.PalNote
import com.previz.app.screens.components.PalRow
import com.previz.app.datasource.ProfileAvatar
import com.previz.app.screens.components.ProfilePhotoEditor
import com.previz.app.datasource.ProfileStore
import com.previz.app.datamodel.clock
import com.previz.app.datamodel.seconds

@OptIn(androidx.compose.foundation.ExperimentalFoundationApi::class)
@Composable
fun ProfilePage(vm: AppViewModel, onBack: () -> Unit, onOpenProject: (String) -> Unit) {
    val pal = LocalPalette.current
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val profile by vm.profile.collectAsState()
    val projects by vm.projects.collectAsState()
    var name by remember(profile.updatedAt) { mutableStateOf(profile.name) }
    var bio by remember(profile.updatedAt) { mutableStateOf(profile.bio) }
    var editing by remember { mutableStateOf(false) }
    var photoSrc by remember { mutableStateOf<android.graphics.Bitmap?>(null) }
    val picker = rememberLauncherForActivityResult(ActivityResultContracts.GetContent()) { uri ->
        if (uri != null) scope.launch {
            val picked = kotlinx.coroutines.withContext(kotlinx.coroutines.Dispatchers.IO) { runCatching { Images.fromUri(context, uri, 1600) }.getOrNull() }
            if (picked == null) Toast.makeText(context, "That picture could not be opened", Toast.LENGTH_SHORT).show() else photoSrc = picked
        }
    }
    photoSrc?.let { src ->
        ProfilePhotoEditor(src, onCancel = { photoSrc = null }) { framed ->
            photoSrc = null
            scope.launch { vm.setProfilePhotoBitmap(framed) }
        }
    }

    val shots = projects.sumOf { it.panels.size }
    val seconds = Math.round(projects.sumOf { p -> p.panels.sumOf { it.frames }.toDouble() / p.fps.coerceAtLeast(1) })
    val runtime = (seconds / 60).toString() + ":" + (seconds % 60).toString().padStart(2, '0')
    val connected = DriveAuth.wasConnected(context)
    val last = DriveAuth.lastSync(context)
    val counts = remember(projects) { ActivityLog.counts(context) }
    val today = java.time.LocalDate.now().toEpochDay()
    val activeDays = counts.keys.count { it > today - 365 }
    val changed = name.trim() != profile.name || bio.trim() != profile.bio
    val recent = remember(projects) { projects.sortedByDescending { it.updatedAt }.take(5) }

    Column(
        Modifier.fillMaxSize().background(pal.bg).statusBarsPadding().navigationBarsPadding().imePadding()
            .verticalScroll(rememberScrollState()).padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            RoundButton(Icons.AutoMirrored.Filled.ArrowBack, "Back", false, onBack)
            Text("Profile", color = pal.text, fontSize = 20.sp, fontWeight = FontWeight.Bold, modifier = Modifier.weight(1f).padding(start = 12.dp))
            RoundButton(Icons.Filled.Edit, "Edit profile", editing) { editing = !editing }
        }
        Column(Modifier.fillMaxWidth(), horizontalAlignment = Alignment.CenterHorizontally) {
            Box(Modifier.clickable { picker.launch("image/*") }) {
                ProfileAvatar(vm, 112.dp, Modifier)
                Box(Modifier.align(Alignment.BottomEnd).size(32.dp).clip(CircleShape).background(Blue), contentAlignment = Alignment.Center) {
                    Icon(Icons.Filled.PhotoCamera, "Change photo", tint = Color.White, modifier = Modifier.size(17.dp))
                }
            }
            Text(profile.name.ifBlank { "Your name" }, color = pal.text, fontSize = 22.sp, fontWeight = FontWeight.Bold, modifier = Modifier.padding(top = 12.dp))
            Text(profile.bio.ifBlank { "Add a short bio" }, color = pal.muted, fontSize = 14.sp, textAlign = androidx.compose.ui.text.style.TextAlign.Center)
            val chip = if (connected) Color(0xFF2FBF71) else pal.muted
            Text(
                if (connected) "\u25CF  Connected to Google Drive" else "\u25CF  Not connected", color = chip, fontSize = 12.sp,
                modifier = Modifier.padding(top = 10.dp).clip(CircleShape).background(chip.copy(alpha = 0.15f)).padding(horizontal = 12.dp, vertical = 6.dp)
            )
        }
        if (editing) {
            EditField("Name", name, "Your name", singleLine = true) { name = it.take(40) }
            EditField("Bio", bio, "Short bio", counter = "${bio.length}/${ProfileStore.BIO_MAX}") { bio = it.take(ProfileStore.BIO_MAX) }
            TileGroup {
                TileRow(Icons.Filled.Check, "Save changes", chevron = false) { vm.setProfileDetails(name, bio); editing = false }
                if (profile.hasPhoto) {
                    TileDivider()
                    TileRow(Icons.Filled.Delete, "Remove photo", chevron = false) { vm.removeProfilePhoto() }
                }
            }
        }
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            StatCard(Icons.Filled.GridView, "Storyboards", projects.size.toString(), Modifier.weight(1f))
            StatCard(Icons.Filled.Image, "Shots", shots.toString(), Modifier.weight(1f))
        }
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            StatCard(Icons.Filled.Schedule, "Total runtime", runtime, Modifier.weight(1f))
            StatCard(Icons.Filled.CalendarToday, "Days active", activeDays.toString(), Modifier.weight(1f))
        }
        if (recent.isNotEmpty()) Text("Recent storyboards", color = pal.text, fontSize = 16.sp, fontWeight = FontWeight.Bold)
        recent.forEach { p ->
            Row(
                Modifier.fillMaxWidth().clip(RoundedCornerShape(14.dp)).background(pal.cardAlt).clickable { onOpenProject(p.id) }.padding(10.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                ProjectCover(p, Modifier.size(56.dp, 40.dp).clip(RoundedCornerShape(8.dp)))
                Column(Modifier.weight(1f).padding(horizontal = 12.dp)) {
                    Text(p.name, color = pal.text, fontSize = 14.sp, maxLines = 1, overflow = TextOverflow.Ellipsis)
                    Text(java.text.DateFormat.getDateInstance().format(java.util.Date(p.updatedAt)), color = pal.muted, fontSize = 12.sp)
                }
                Text(clock(p.totalFrames, p.fps), color = pal.muted, fontSize = 12.sp)
            }
        }
        Text("Cloud sync", color = pal.text, fontSize = 16.sp, fontWeight = FontWeight.Bold)
        DriveSyncPage(vm)
    }
}

@Composable
private fun RoundButton(icon: ImageVector, description: String, on: Boolean, onClick: () -> Unit) {
    val pal = LocalPalette.current
    Box(Modifier.size(42.dp).clip(CircleShape).background(if (on) Blue else pal.cardAlt).clickable(onClick = onClick), contentAlignment = Alignment.Center) {
        Icon(icon, description, tint = if (on) Color.White else pal.text, modifier = Modifier.size(20.dp))
    }
}

@Composable
private fun StatCard(icon: ImageVector, label: String, value: String, modifier: Modifier) {
    val pal = LocalPalette.current
    Column(
        modifier.clip(RoundedCornerShape(12.dp)).background(pal.cardAlt).padding(horizontal = 12.dp, vertical = 10.dp)
    ) {
        Icon(icon, null, tint = Blue, modifier = Modifier.padding(bottom = 8.dp).size(22.dp))
        Text(value, color = pal.text, fontSize = 26.sp, fontWeight = FontWeight.Bold, modifier = Modifier.padding(top = 2.dp))
        Text(label, color = pal.muted, fontSize = 11.sp, maxLines = 1)
    }
}

/** A labeled text box with its own fill and an accent border while it has focus, so it reads as something to type in. */
@Composable
private fun EditField(label: String, value: String, placeholder: String, singleLine: Boolean = false, counter: String? = null, onChange: (String) -> Unit) {
    val pal = LocalPalette.current
    var focused by remember { mutableStateOf(false) }
    Column(Modifier.fillMaxWidth()) {
        Row(Modifier.fillMaxWidth().padding(bottom = 4.dp), verticalAlignment = Alignment.CenterVertically) {
            Text(label, color = pal.muted, fontSize = 11.sp, fontWeight = FontWeight.Medium, modifier = Modifier.weight(1f))
            if (counter != null) Text(counter, color = pal.muted, fontSize = 11.sp)
        }
        BasicTextField(
            value = value,
            onValueChange = onChange,
            singleLine = singleLine,
            maxLines = if (singleLine) 1 else 4,
            textStyle = TextStyle(color = pal.text, fontSize = 14.sp, lineHeight = 19.sp),
            cursorBrush = SolidColor(Blue),
            modifier = Modifier.fillMaxWidth().onFocusChanged { focused = it.isFocused },
            decorationBox = { inner ->
                Box(
                    Modifier.fillMaxWidth().heightIn(min = 44.dp).clip(RoundedCornerShape(16.dp))
                        .background(pal.card)
                        .border(if (focused) 2.dp else 1.dp, if (focused) Blue else pal.outline, RoundedCornerShape(16.dp))
                        .padding(horizontal = 12.dp, vertical = 11.dp),
                    contentAlignment = Alignment.CenterStart
                ) {
                    if (value.isEmpty()) Text(placeholder, color = pal.muted, fontSize = 14.sp)
                    inner()
                }
            }
        )
    }
}
