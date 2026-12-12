package com.previz.app.screens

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
import com.previz.app.screens.components.compose
import com.previz.app.datamodel.seconds

@OptIn(androidx.compose.foundation.ExperimentalFoundationApi::class)
@Composable
fun ProfilePage(vm: AppViewModel, showSyncCard: Boolean = true, onOpenSync: () -> Unit) {
    val pal = LocalPalette.current
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val profile by vm.profile.collectAsState()
    val projects by vm.projects.collectAsState()
    var name by remember(profile.updatedAt) { mutableStateOf(profile.name) }
    var bio by remember(profile.updatedAt) { mutableStateOf(profile.bio) }
    var editing by remember { mutableStateOf(false) }
    val bring = remember { androidx.compose.foundation.relocation.BringIntoViewRequester() }
    androidx.compose.runtime.LaunchedEffect(editing) {
        // the fields open below the fold, so scroll the card to show them
        if (editing) { kotlinx.coroutines.delay(150); bring.bringIntoView() }
    }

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
    val seconds = projects.sumOf { p -> p.panels.sumOf { it.frames }.toDouble() / p.fps.coerceAtLeast(1) }.toInt()
    val runtime = (seconds / 60).toString() + ":" + (seconds % 60).toString().padStart(2, '0')
    val connected = DriveAuth.wasConnected(context)
    val last = DriveAuth.lastSync(context)
    val counts = remember(projects) { ActivityLog.counts(context) }
    val today = java.time.LocalDate.now().toEpochDay()
    val activeDays = counts.keys.count { it > today - 365 }
    val changed = name.trim() != profile.name || bio.trim() != profile.bio
    val recent = remember(projects) { projects.sortedByDescending { it.updatedAt }.take(5) }

    Column(Modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(10.dp)) {
        Column(Modifier.fillMaxWidth(), horizontalAlignment = Alignment.CenterHorizontally) {
            Box {
                ProfileAvatar(vm, 104.dp, Modifier.border(2.dp, pal.outline, CircleShape).clickable { picker.launch("image/*") })
                Box(
                    Modifier.align(Alignment.BottomEnd).size(28.dp).clip(CircleShape).background(pal.cardAlt)
                        .border(1.dp, pal.outline, CircleShape).clickable { picker.launch("image/*") },
                    contentAlignment = Alignment.Center
                ) { Icon(Icons.Filled.PhotoCamera, "Change photo", tint = pal.text, modifier = Modifier.size(15.dp)) }
            }
            Text(
                if (profile.name.isBlank()) "Add your name" else profile.name,
                color = pal.text, fontSize = 22.sp, fontWeight = FontWeight.Bold, modifier = Modifier.padding(top = 12.dp)
            )
            if (profile.bio.isNotBlank()) Text(
                profile.bio, color = pal.muted, fontSize = 14.sp, lineHeight = 20.sp,
                textAlign = androidx.compose.ui.text.style.TextAlign.Center, modifier = Modifier.padding(top = 4.dp, start = 8.dp, end = 8.dp)
            )
        }

        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            StatCard("Storyboards", projects.size.toString(), Modifier.weight(1f))
            StatCard("Shots", shots.toString(), Modifier.weight(1f))
        }
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            StatCard("Total runtime", runtime, Modifier.weight(1f))
            StatCard("Days active", activeDays.toString(), Modifier.weight(1f))
        }

        if (recent.isNotEmpty()) {
            PalDivider()
            Text("Recent storyboards", color = pal.text, fontSize = 16.sp, fontWeight = FontWeight.Bold)
            Column(Modifier.fillMaxWidth()) {
                recent.forEachIndexed { i, p ->
                    if (i > 0) PalDivider()
                    Row(Modifier.fillMaxWidth().height(44.dp).padding(horizontal = 4.dp), verticalAlignment = Alignment.CenterVertically) {
                        Text(p.name, color = pal.text, fontSize = 14.sp, maxLines = 1, overflow = TextOverflow.Ellipsis, modifier = Modifier.weight(1f))
                        Text(clock(p.totalFrames, p.fps), color = pal.muted, fontSize = 13.sp, modifier = Modifier.padding(start = 12.dp))
                    }
                }
            }
        }

        Box(Modifier.bringIntoViewRequester(bring)) { PalGroup {
            PalRow(Icons.Filled.Edit, "Edit profile", hint = if (editing) "Editing" else null, on = editing) { editing = !editing }
            if (editing) {
                PalDivider()
                PalRow(Icons.Filled.PhotoCamera, if (profile.hasPhoto) "Change photo" else "Add photo") { picker.launch("image/*") }
                if (profile.hasPhoto) {
                    PalDivider()
                    PalRow(Icons.Filled.Delete, "Remove photo") { vm.removeProfilePhoto() }
                }
                Column(Modifier.fillMaxWidth().padding(12.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    EditField("Name", name, "Your name", singleLine = true) { name = it.take(40) }
                    EditField("Bio", bio, "Short bio", counter = "${bio.length}/${ProfileStore.BIO_MAX}") { bio = it.take(ProfileStore.BIO_MAX) }
                    Box(
                        Modifier.fillMaxWidth().height(40.dp).clip(RoundedCornerShape(10.dp))
                            .background(if (changed) Blue else pal.text.copy(alpha = 0.08f))
                            .clickable(enabled = changed) { vm.setProfileDetails(name, bio) },
                        contentAlignment = Alignment.Center
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            Icon(Icons.Filled.Check, null, tint = if (changed) Color.White else pal.muted, modifier = Modifier.size(18.dp))
                            Text("Save changes", color = if (changed) Color.White else pal.muted, fontSize = 13.sp, fontWeight = FontWeight.Bold)
                        }
                    }
                }
            }
        } }

        if (showSyncCard) {
            val body = when {
                !connected -> "Connect Google Drive to use this profile on your other devices."
                last > 0L -> "Your name, photo and bio sync with your account. Last synced " +
                    android.text.format.DateUtils.getRelativeTimeSpanString(last, System.currentTimeMillis(), android.text.format.DateUtils.MINUTE_IN_MILLIS) + "."
                else -> "Your name, photo and bio sync with your account. Sync once to send them."
            }
            PalGroup {
                PalRow(Icons.Filled.Sync, if (connected) "Open cloud sync" else "Connect Google Drive", chevron = true) { onOpenSync() }
            }
            PalNote(body)
        }
    }
}

@Composable
private fun StatCard(label: String, value: String, modifier: Modifier) {
    val pal = LocalPalette.current
    Column(
        modifier.clip(RoundedCornerShape(12.dp)).background(pal.cardAlt).padding(horizontal = 12.dp, vertical = 10.dp)
    ) {
        Text(label, color = pal.muted, fontSize = 11.sp, maxLines = 1)
        Text(value, color = pal.text, fontSize = 22.sp, fontWeight = FontWeight.Medium, modifier = Modifier.padding(top = 2.dp))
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
                    Modifier.fillMaxWidth().heightIn(min = 44.dp).clip(RoundedCornerShape(10.dp))
                        .background(pal.card)
                        .border(if (focused) 2.dp else 1.dp, if (focused) Blue else pal.outline, RoundedCornerShape(10.dp))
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
