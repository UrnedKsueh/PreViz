package com.previz.app.screens.components

import android.graphics.Bitmap
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TextField
import androidx.compose.material3.TextFieldDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.produceState
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import com.previz.app.ui.theme.Blue
import com.previz.app.helper.Images
import com.previz.app.ui.theme.Ink
import com.previz.app.ui.theme.LocalPalette
import com.previz.app.ui.theme.LocalStore
import com.previz.app.ui.theme.Muted
import com.previz.app.ui.theme.OutlineLine
import com.previz.app.ui.theme.Paper
import com.previz.app.ui.theme.Surface2
import com.previz.app.ui.theme.Surface3

/** Bumped after cloud sync replaces projects, so thumbnails that kept the same file name are loaded again. */
object ImageRefresh { val version = androidx.compose.runtime.mutableIntStateOf(0) }

@Composable
fun PanelImage(
    name: String?,
    modifier: Modifier = Modifier,
    targetWidth: Int = 480,
    contentScale: ContentScale = ContentScale.Crop,
    label: String? = null
) {
    val store = LocalStore.current
    val bitmap by produceState<ImageBitmap?>(null, name, ImageRefresh.version.intValue) {
        value = if (name == null) {
            null
        } else {
            withContext(Dispatchers.IO) {
                val loaded: Bitmap? = Images.load(store.imageFile(name), targetWidth)
                loaded?.asImageBitmap()
            }
        }
    }
    Box(modifier.background(Paper)) {
        val b = bitmap
        if (b != null) {
            Image(
                bitmap = b,
                contentDescription = null,
                contentScale = contentScale,
                modifier = Modifier.fillMaxSize()
            )
        } else if (label != null) {
            Text(
                label,
                color = Ink.copy(alpha = 0.45f),
                fontSize = 12.sp,
                modifier = Modifier.align(Alignment.Center)
            )
        }
    }
}

@Composable
fun ChoiceChip(text: String, selected: Boolean, onClick: () -> Unit) {
    val shape = RoundedCornerShape(10.dp)
    val pal = LocalPalette.current
    Box(
        Modifier
            .clip(shape)
            .background(if (selected) Blue else Color.Transparent)
            .border(1.dp, if (selected) Blue else if (pal.dark) OutlineLine else pal.outline, shape)
            .clickable(onClick = onClick)
            .padding(horizontal = 14.dp, vertical = 8.dp)
    ) {
        Text(
            text,
            color = if (selected) Color.White else if (pal.dark) Color(0xFFCFCFD6) else pal.text,
            fontSize = 14.sp,
            fontWeight = if (selected) FontWeight.Bold else FontWeight.Normal
        )
    }
}


@Composable
fun NameDialog(
    title: String,
    initial: String,
    confirm: String,
    onDismiss: () -> Unit,
    onConfirm: (String) -> Unit
) {
    var text by remember { mutableStateOf(initial) }
    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = Surface2,
        title = { Text(title) },
        text = {
            TextField(
                value = text,
                onValueChange = { text = it },
                singleLine = true,
                placeholder = { Text("Storyboard name") },
                shape = RoundedCornerShape(12.dp),
                colors = TextFieldDefaults.colors(
                    focusedContainerColor = Surface3,
                    unfocusedContainerColor = Surface3,
                    focusedIndicatorColor = Color.Transparent,
                    unfocusedIndicatorColor = Color.Transparent
                )
            )
        },
        confirmButton = { TextButton(onClick = { onConfirm(text) }) { Text(confirm, color = Blue) } },
        dismissButton = { TextButton(onClick = onDismiss) { Text("Cancel", color = Muted) } }
    )
}

@Composable
fun ConfirmDialog(
    title: String,
    message: String,
    confirm: String,
    onDismiss: () -> Unit,
    onConfirm: () -> Unit
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = Surface2,
        title = { Text(title) },
        text = { Text(message, color = Muted) },
        confirmButton = { TextButton(onClick = onConfirm) { Text(confirm, color = Color(0xFFFF5A5F)) } },
        dismissButton = { TextButton(onClick = onDismiss) { Text("Cancel", color = Muted) } }
    )
}

@Composable
fun BadgeText(text: String, modifier: Modifier = Modifier) {
    Box(
        modifier
            .clip(RoundedCornerShape(7.dp))
            .background(Color(0xCC000000))
            .padding(horizontal = 6.dp, vertical = 2.dp)
    ) {
        Text(text, color = Color.White, fontSize = 11.sp, fontWeight = FontWeight.Bold)
    }
}

@Composable
fun ForceOrientation(landscape: Boolean) {
    val context = LocalContext.current
    androidx.compose.runtime.DisposableEffect(landscape) {
        val activity = generateSequence(context) { (it as? android.content.ContextWrapper)?.baseContext }
            .firstOrNull { it is android.app.Activity } as? android.app.Activity
        activity?.requestedOrientation = if (landscape) {
            android.content.pm.ActivityInfo.SCREEN_ORIENTATION_USER_LANDSCAPE
        } else {
            android.content.pm.ActivityInfo.SCREEN_ORIENTATION_USER_PORTRAIT
        }
        onDispose { }
    }
}

@Composable
fun FreeOrientation() {
    val context = LocalContext.current
    androidx.compose.runtime.DisposableEffect(Unit) {
        val activity = generateSequence(context) { (it as? android.content.ContextWrapper)?.baseContext }
            .firstOrNull { it is android.app.Activity } as? android.app.Activity
        activity?.requestedOrientation = android.content.pm.ActivityInfo.SCREEN_ORIENTATION_FULL_USER
        onDispose { }
    }
}
