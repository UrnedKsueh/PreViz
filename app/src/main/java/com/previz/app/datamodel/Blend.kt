package com.previz.app.datamodel

import androidx.compose.ui.graphics.BlendMode
import com.previz.app.screens.components.compose

/** Layer blend modes. Each maps to a Compose blend mode (canvas) and an Android one (exports). */
enum class LayerBlend(
    val label: String,
    val short: String,
    val compose: BlendMode,
    val android: android.graphics.BlendMode
) {
    Normal("Normal", "N", BlendMode.SrcOver, android.graphics.BlendMode.SRC_OVER),
    Multiply("Multiply", "Mul", BlendMode.Multiply, android.graphics.BlendMode.MULTIPLY),
    Screen("Screen", "Scr", BlendMode.Screen, android.graphics.BlendMode.SCREEN),
    Overlay("Overlay", "Ovl", BlendMode.Overlay, android.graphics.BlendMode.OVERLAY),
    SoftLight("Soft light", "Soft", BlendMode.Softlight, android.graphics.BlendMode.SOFT_LIGHT),
    HardLight("Hard light", "Hard", BlendMode.Hardlight, android.graphics.BlendMode.HARD_LIGHT),
    Darken("Darken", "Drk", BlendMode.Darken, android.graphics.BlendMode.DARKEN),
    Lighten("Lighten", "Lgt", BlendMode.Lighten, android.graphics.BlendMode.LIGHTEN),
    ColorDodge("Color dodge", "Ddg", BlendMode.ColorDodge, android.graphics.BlendMode.COLOR_DODGE),
    ColorBurn("Color burn", "Brn", BlendMode.ColorBurn, android.graphics.BlendMode.COLOR_BURN),
    Difference("Difference", "Dif", BlendMode.Difference, android.graphics.BlendMode.DIFFERENCE),
    Exclusion("Exclusion", "Exc", BlendMode.Exclusion, android.graphics.BlendMode.EXCLUSION),
    Add("Add", "Add", BlendMode.Plus, android.graphics.BlendMode.PLUS),
    Color("Color", "Col", BlendMode.Color, android.graphics.BlendMode.COLOR),
    Luminosity("Luminosity", "Lum", BlendMode.Luminosity, android.graphics.BlendMode.LUMINOSITY);

    companion object {
        fun from(name: String?): LayerBlend = values().firstOrNull { it.name == name } ?: Normal
    }
}
