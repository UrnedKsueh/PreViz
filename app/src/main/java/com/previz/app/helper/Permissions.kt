package com.previz.app.helper

import android.Manifest
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.net.Uri
import android.provider.Settings
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.ui.platform.LocalContext
import androidx.core.content.ContextCompat

fun hasPermission(context: Context, permission: String): Boolean =
    ContextCompat.checkSelfPermission(context, permission) == PackageManager.PERMISSION_GRANTED

/**
 * Returns a function to call when the user taps a feature that needs [permission].
 * If already granted, [onGranted] runs straight away. Otherwise a short explanation dialog is shown
 * first (Allow / Not now), then the system permission prompt, and if the user refuses a second dialog
 * explains how to turn it on in Settings.
 */
@Composable
fun rememberPermissionAsk(
    permission: String,
    title: String,
    message: String,
    onGranted: () -> Unit
): () -> Unit {
    val context = LocalContext.current
    val latest by rememberUpdatedState(onGranted)
    var explain by remember { mutableStateOf(false) }
    var denied by remember { mutableStateOf(false) }

    val launcher = rememberLauncherForActivityResult(ActivityResultContracts.RequestPermission()) { ok ->
        if (ok) latest() else denied = true
    }

    if (explain) {
        AlertDialog(
            onDismissRequest = { explain = false },
            title = { Text(title) },
            text = { Text(message) },
            confirmButton = { TextButton(onClick = { explain = false; launcher.launch(permission) }) { Text("Allow") } },
            dismissButton = { TextButton(onClick = { explain = false }) { Text("Not now") } }
        )
    }
    if (denied) {
        AlertDialog(
            onDismissRequest = { denied = false },
            title = { Text("Permission needed") },
            text = { Text("Without this permission the feature can't work. You can turn it on in the app's system settings.") },
            confirmButton = {
                TextButton(onClick = {
                    denied = false
                    try {
                        context.startActivity(
                            Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS, Uri.fromParts("package", context.packageName, null))
                                .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                        )
                    } catch (e: Exception) { }
                }) { Text("Open settings") }
            },
            dismissButton = { TextButton(onClick = { denied = false }) { Text("Cancel") } }
        )
    }

    return {
        if (hasPermission(context, permission)) latest() else explain = true
    }
}

const val CAMERA_PERMISSION = Manifest.permission.CAMERA
const val MIC_PERMISSION = Manifest.permission.RECORD_AUDIO
