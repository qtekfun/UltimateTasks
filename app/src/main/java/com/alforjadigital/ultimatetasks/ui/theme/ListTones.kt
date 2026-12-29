// SPDX-FileCopyrightText: 2026 UltimateTasks contributors
// SPDX-License-Identifier: GPL-3.0-or-later

package com.alforjadigital.ultimatetasks.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.colorspace.ColorSpaces
import kotlin.math.hypot

/**
 * A list color made readable (RF-16): the hue the user chose, at lightness steps that contrast.
 * [accent] goes on the app's surfaces (checkbox, marks, titles) with [onAccent] over it, and
 * [onContainer] goes on [container].
 */
data class ListTones(
    val accent: Color,
    val onAccent: Color,
    val container: Color,
    val onContainer: Color
) {
    companion object {
        private const val MAX_CONTAINER_CHROMA = 0.085f
        private const val MAX_TEXT_CHROMA = 0.1f
        private const val MAX_ACCENT_CHROMA = 0.19f

        fun of(color: Color, dark: Boolean): ListTones = if (dark) {
            ListTones(
                accent = color.at(0.82f, MAX_TEXT_CHROMA + 0.03f),
                onAccent = color.at(0.26f, MAX_TEXT_CHROMA),
                container = color.at(0.38f, MAX_TEXT_CHROMA),
                onContainer = color.at(0.93f, 0.05f)
            )
        } else {
            ListTones(
                accent = color.at(0.5f, MAX_ACCENT_CHROMA),
                onAccent = Color.White,
                container = color.at(0.89f, MAX_CONTAINER_CHROMA),
                onContainer = color.at(0.34f, MAX_TEXT_CHROMA)
            )
        }

        /** The same hue at a perceived [lightness] (Oklab), with its chroma capped. */
        private fun Color.at(lightness: Float, maxChroma: Float): Color {
            val lab = convert(ColorSpaces.Oklab)
            val chroma = hypot(lab.green, lab.blue)
            val scale = if (chroma > maxChroma) maxChroma / chroma else 1f
            return Color(
                red = lightness,
                green = lab.green * scale,
                blue = lab.blue * scale,
                colorSpace = ColorSpaces.Oklab
            ).convert(ColorSpaces.Srgb)
        }
    }
}

/** The tones of [color] for the theme on screen. */
@Composable
fun listTones(color: Color): ListTones {
    val dark = MaterialTheme.colorScheme.isDark
    return remember(color, dark) { ListTones.of(color, dark) }
}
