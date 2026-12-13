package com.previz.app.screens

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.zIndex
import com.previz.app.R
import kotlinx.coroutines.delay

@Composable
fun IntroOverlay(vm: AppViewModel) {
    val show by vm.intro.collectAsState()
    if (!show) return
    val logo = remember { Animatable(0f) }
    val title = remember { Animatable(0f) }
    val fade = remember { Animatable(1f) }
    LaunchedEffect(Unit) {
        logo.animateTo(1f, tween(600, easing = FastOutSlowInEasing))
        title.animateTo(1f, tween(400, easing = FastOutSlowInEasing))
        delay(500)
        fade.animateTo(0f, tween(300))
        vm.intro.value = false
    }
    Column(
        Modifier.zIndex(10f).fillMaxSize().graphicsLayer { alpha = fade.value }.background(Color(0xFF0B0B2A))
            .pointerInput(Unit) { detectTapGestures { } },
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Image(
            painterResource(R.drawable.previz_logo), null,
            modifier = Modifier.size(132.dp).graphicsLayer {
                alpha = logo.value
                scaleX = 0.6f + 0.4f * logo.value
                scaleY = 0.6f + 0.4f * logo.value
            }.clip(RoundedCornerShape(28.dp)).background(Color.White).padding(10.dp)
        )
        Text(
            "PreViz", color = Color.White, fontSize = 34.sp, fontWeight = FontWeight.Bold,
            modifier = Modifier.padding(top = 18.dp).graphicsLayer {
                alpha = title.value
                translationY = (1f - title.value) * 60f
            }
        )
    }
}
