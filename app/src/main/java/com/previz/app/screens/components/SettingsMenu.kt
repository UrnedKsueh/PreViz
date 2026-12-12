package com.previz.app.screens.components

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.ChevronRight
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.previz.app.ui.theme.Muted
import com.previz.app.ui.theme.Surface3

/** The thin purple to cyan bar at the top of the settings menu. */
@Composable
fun MenuHandleBar(modifier: Modifier = Modifier) {
    Box(
        modifier
            .width(150.dp)
            .height(3.dp)
            .clip(RoundedCornerShape(2.dp))
            .background(Brush.horizontalGradient(listOf(Color(0xFF8B5CF6), Color(0xFF22D3EE))))
    )
}

/** One line of the settings menu: an outline icon, the label, and an optional switch or arrow on the right. */
@Composable
fun MenuItem(
    icon: ImageVector,
    label: String,
    modifier: Modifier = Modifier,
    arrow: Boolean = false,
    trailing: (@Composable () -> Unit)? = null,
    onClick: () -> Unit
) {
    Row(
        modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
            .padding(horizontal = 18.dp, vertical = 9.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(icon, null, tint = Color.White, modifier = Modifier.size(22.dp))
        Text(label, fontSize = 14.sp, color = Color.White, modifier = Modifier.weight(1f).padding(start = 14.dp))
        if (arrow) Icon(Icons.Filled.ChevronRight, null, tint = Muted, modifier = Modifier.size(22.dp))
        trailing?.invoke()
    }
}

@Composable
fun MenuDivider() {
    Box(Modifier.fillMaxWidth().padding(vertical = 6.dp, horizontal = 16.dp).height(1.dp).background(Surface3))
}

/** Title row of a sub page of the menu, with a back arrow. */
@Composable
fun MenuPageHeader(title: String, onBack: () -> Unit) {
    Row(
        Modifier.fillMaxWidth().clickable(onClick = onBack).padding(horizontal = 20.dp, vertical = 12.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(Icons.AutoMirrored.Filled.ArrowBack, "Back", tint = Color.White, modifier = Modifier.size(24.dp))
        Text(title, fontSize = 17.sp, fontWeight = FontWeight.Bold, color = Color.White, modifier = Modifier.padding(start = 18.dp))
    }
}
