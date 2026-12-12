package com.previz.app.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.setValue
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import com.previz.app.datasource.ProjectStore
import com.previz.app.screens.components.compose

val Paper = Color(0xFFECE8DC)
val Ink = Color(0xFF2B2A28)
/** Kept for compatibility. The accent no longer changes with the mode: the whole app stays blue. */
object ModeAccent {
    var current: Color? by androidx.compose.runtime.mutableStateOf<Color?>(null)
}

/** The one accent color used by every button, switch, outline and highlight. */
val Blue: Color get() = if (Style.current == UiStyle.MONO) Color(0xFF7A7A7A) else Color(0xFF3D5AFE)
val DeepBlue: Color get() = if (Style.current == UiStyle.MONO) Color(0xFF3A3A3A) else Color(0xFF28348A)
val Danger = Color(0xFFE5484D)
val Workspace0: Color get() = when (Style.current) { UiStyle.MONO -> Color(0xFF050505); UiStyle.BLUE -> Color(0xFF070A1A); else -> Color(0xFF0B0B0E) }
val SceneColors = listOf(Color(0xFF3F5CFF), Color(0xFF19B5A5), Color(0xFFF2994A), Color(0xFFE5484D), Color(0xFF9B6DFF), Color(0xFF8E8E98))
val Surface0: Color get() = when (Style.current) { UiStyle.MONO -> Color(0xFF0A0A0A); UiStyle.BLUE -> Color(0xFF0B1024); else -> Color(0xFF101014) }
val Surface1: Color get() = when (Style.current) { UiStyle.MONO -> Color(0xFF111111); UiStyle.BLUE -> Color(0xFF0E142C); else -> Color(0xFF131316) }
val Surface2: Color get() = when (Style.current) { UiStyle.MONO -> Color(0xFF1A1A1A); UiStyle.BLUE -> Color(0xFF141B3A); else -> Color(0xFF1B1B20) }
val Surface3: Color get() = when (Style.current) { UiStyle.MONO -> Color(0xFF262626); UiStyle.BLUE -> Color(0xFF1C2550); else -> Color(0xFF26262C) }
val PillBase: Color get() = when (Style.current) { UiStyle.MONO -> Color(0xFF141414); UiStyle.BLUE -> Color(0xFF0F1530); else -> Color(0xFF17171B) }
val OutlineLine: Color get() = when (Style.current) { UiStyle.MONO -> Color(0xFF3A3A3A); UiStyle.BLUE -> Color(0xFF28336B); else -> Color(0xFF34343C) }
val Muted: Color = Color(0xFF8E8E98)
val NoteGreen = Color(0xFF0B6B4A)
val NoteGreenEdge = Color(0xFF14935F)
val PaperArgb = 0xFFECE8DC.toInt()

val LocalStore = staticCompositionLocalOf<ProjectStore> { error("ProjectStore not provided") }

class Palette(
    val dark: Boolean,
    val bg: Color,
    val card: Color,
    val cardAlt: Color,
    val outline: Color,
    val text: Color,
    val muted: Color,
    val icon: Color,
    val iconTile: Color,
    val chip: Color
)

val DarkPalette = Palette(
    // same surfaces as the editor: workspace black, pill-fill cards, one hairline edge
    dark = true, bg = Color(0xFF0B0B0E), card = Color(0xFF15151B), cardAlt = Color(0xFF1B1B20), outline = Color(0xFF34343C),
    text = Color.White, muted = Color(0xFF9A9AA8), icon = Color(0xFF8C95FF), iconTile = Color(0xFF1B2352), chip = Color(0xFF22222A)
)

val LightPalette = Palette(
    dark = false, bg = Color(0xFFF4F5FA), card = Color.White, cardAlt = Color(0xFFEAECFA), outline = Color(0xFFE0E1EB),
    text = Color(0xFF14141A), muted = Color(0xFF6B6B78), icon = Color(0xFF3D5AFE), iconTile = Color(0xFFE6E9FF), chip = Color(0xFFE9E9F1)
)

val BlueDarkPalette = Palette(
    // navy surfaces, blue-tinted grays and a periwinkle icon colour
    dark = true, bg = Color(0xFF070A1A), card = Color(0xFF0F1530), cardAlt = Color(0xFF16204F), outline = Color(0xFF28336B),
    text = Color.White, muted = Color(0xFF9AA4D6), icon = Color(0xFF8FA2FF), iconTile = Color(0xFF1B2764), chip = Color(0xFF1A2354)
)

val MonoDarkPalette = Palette(
    dark = true, bg = Color(0xFF000000), card = Color(0xFF111111), cardAlt = Color(0xFF1A1A1A), outline = Color(0xFF333333),
    text = Color.White, muted = Color(0xFF9A9A9A), icon = Color(0xFFE0E0E0), iconTile = Color(0xFF222222), chip = Color(0xFF1F1F1F)
)

val MonoLightPalette = Palette(
    dark = false, bg = Color(0xFFF2F2F2), card = Color.White, cardAlt = Color(0xFFE8E8E8), outline = Color(0xFFD4D4D4),
    text = Color(0xFF111111), muted = Color(0xFF666666), icon = Color(0xFF222222), iconTile = Color(0xFFE4E4E4), chip = Color(0xFFE8E8E8)
)

fun paletteFor(dark: Boolean, style: UiStyle): Palette = when (style) {
    UiStyle.MONO -> if (dark) MonoDarkPalette else MonoLightPalette
    UiStyle.BLUE -> if (dark) BlueDarkPalette else LightPalette
    else -> if (dark) DarkPalette else LightPalette
}

val LocalPalette = staticCompositionLocalOf { DarkPalette }

@Composable
fun PreVizTheme(dark: Boolean = true, content: @Composable () -> Unit) {
    val style = Style.current
    val palette = paletteFor(dark, style)
    MaterialTheme(
        colorScheme = if (dark) {
            darkColorScheme(
                primary = Blue,
                onPrimary = Color.White,
                background = Color.Black,
                onBackground = Color(0xFFEDEDF2),
                surface = Surface1,
                onSurface = Color(0xFFEDEDF2),
                surfaceVariant = Surface2,
                onSurfaceVariant = Muted
            )
        } else {
            lightColorScheme(
                primary = Blue,
                onPrimary = Color.White,
                background = palette.bg,
                onBackground = palette.text,
                surface = palette.card,
                onSurface = palette.text,
                surfaceVariant = palette.cardAlt,
                onSurfaceVariant = palette.muted
            )
        }
    ) {
        CompositionLocalProvider(LocalPalette provides palette) {
            content()
        }
    }
}

fun DrawScope.figure(cx: Float, base: Float, height: Float) {
    val sw = (height * 0.05f).coerceAtLeast(2f)
    val headR = height * 0.13f
    val neck = base - height + headR * 2
    val hip = base - height * 0.38f
    drawCircle(Ink, headR, Offset(cx, base - height + headR), style = Stroke(sw))
    drawLine(Ink, Offset(cx, neck), Offset(cx, hip), sw, StrokeCap.Round)
    drawLine(Ink, Offset(cx, neck + height * 0.08f), Offset(cx - height * 0.18f, neck + height * 0.3f), sw, StrokeCap.Round)
    drawLine(Ink, Offset(cx, neck + height * 0.08f), Offset(cx + height * 0.18f, neck + height * 0.28f), sw, StrokeCap.Round)
    drawLine(Ink, Offset(cx, hip), Offset(cx - height * 0.15f, base), sw, StrokeCap.Round)
    drawLine(Ink, Offset(cx, hip), Offset(cx + height * 0.15f, base), sw, StrokeCap.Round)
}


