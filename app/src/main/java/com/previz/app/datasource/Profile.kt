package com.previz.app.datasource

import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.util.Base64
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Person
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.sp
import org.json.JSONObject
import java.io.File
import com.previz.app.screens.AppViewModel
import com.previz.app.ui.theme.Blue
import com.previz.app.ui.theme.LocalPalette

data class Profile(val name: String = "", val updatedAt: Long = 0L, val hasPhoto: Boolean = false, val bio: String = "")

object ProfileStore {
    const val SIDE = 256

    private fun prefs(context: Context) = context.getSharedPreferences("profile", Context.MODE_PRIVATE)

    fun photoFile(context: Context) = File(context.filesDir, "profile.jpg")

    fun load(context: Context): Profile = Profile(
        prefs(context).getString("name", "") ?: "",
        prefs(context).getLong("updated_at", 0L),
        photoFile(context).exists(),
        prefs(context).getString("bio", "") ?: ""
    )

    private fun stamp(context: Context, name: String? = null, time: Long = System.currentTimeMillis(), bio: String? = null): Profile {
        val edit = prefs(context).edit().putLong("updated_at", time)
        if (name != null) edit.putString("name", name)
        if (bio != null) edit.putString("bio", bio)
        edit.apply()
        return load(context)
    }

    const val BIO_MAX = 160

    fun saveDetails(context: Context, name: String, bio: String): Profile =
        stamp(context, name.trim().take(40), bio = bio.trim().take(BIO_MAX))

    fun removePhoto(context: Context): Profile {
        photoFile(context).delete()
        return stamp(context)
    }

    /** Stores an already framed square picture from the photo editor. */
    fun saveBitmap(context: Context, bmp: Bitmap): Profile {
        val small = if (bmp.width == SIDE && bmp.height == SIDE) bmp else Bitmap.createScaledBitmap(bmp, SIDE, SIDE, true)
        photoFile(context).outputStream().use { small.compress(Bitmap.CompressFormat.JPEG, 90, it) }
        return stamp(context)
    }

    fun toJson(context: Context): String {
        val p = load(context)
        val photo = if (p.hasPhoto) Base64.encodeToString(photoFile(context).readBytes(), Base64.NO_WRAP) else ""
        return JSONObject().put("name", p.name).put("updatedAt", p.updatedAt).put("bio", p.bio).put("photo", photo).toString()
    }

    fun apply(context: Context, text: String): Profile {
        val o = JSONObject(text)
        val photo = o.optString("photo", "")
        if (photo.isEmpty()) photoFile(context).delete() else photoFile(context).writeBytes(Base64.decode(photo, Base64.NO_WRAP))
        return stamp(context, o.optString("name", ""), o.optLong("updatedAt", System.currentTimeMillis()), o.optString("bio", "").take(BIO_MAX))
    }
}

@Composable
fun ProfileAvatar(vm: AppViewModel, size: Dp, modifier: Modifier = Modifier) {
    val pal = LocalPalette.current
    val context = LocalContext.current
    val profile by vm.profile.collectAsState()
    val bitmap = remember(profile.updatedAt, profile.hasPhoto) {
        if (profile.hasPhoto) BitmapFactory.decodeFile(ProfileStore.photoFile(context).path)?.asImageBitmap() else null
    }
    Box(modifier.size(size).clip(CircleShape), contentAlignment = Alignment.Center) {
        if (bitmap != null) {
            Image(bitmap, "Profile photo", contentScale = ContentScale.Crop, modifier = Modifier.fillMaxSize())
        } else if (profile.name.isNotBlank()) {
            Box(Modifier.fillMaxSize().background(Blue), contentAlignment = Alignment.Center) {
                Text(profile.name.first().uppercase(), color = Color.White, fontSize = (size.value * 0.42f).sp, fontWeight = FontWeight.Bold)
            }
        } else {
            Icon(Icons.Filled.Person, "Profile", tint = pal.text, modifier = Modifier.size(size * 0.55f))
        }
    }
}

object ActivityLog {
    private fun prefs(context: Context) = context.getSharedPreferences("activity", Context.MODE_PRIVATE)

    fun joined(context: Context): Long {
        val p = prefs(context)
        var t = p.getLong("joined", 0L)
        if (t == 0L) {
            t = System.currentTimeMillis()
            p.edit().putLong("joined", t).apply()
        }
        return t
    }

    fun counts(context: Context): Map<Long, Int> {
        val raw = prefs(context).getString("days", "") ?: ""
        val out = HashMap<Long, Int>()
        for (item in raw.split(",")) {
            val a = item.split(":")
            if (a.size != 2) continue
            val day = a[0].toLongOrNull() ?: continue
            val n = a[1].toIntOrNull() ?: continue
            out[day] = n
        }
        return out
    }

    fun mark(context: Context) {
        joined(context)
        val today = java.time.LocalDate.now().toEpochDay()
        val map = counts(context).toMutableMap()
        map[today] = (map[today] ?: 0) + 1
        val text = map.filterKeys { it >= today - 400 }.entries.joinToString(",") { "${it.key}:${it.value}" }
        prefs(context).edit().putString("days", text).apply()
    }
}
