// SPDX-FileCopyrightText: 2026 UltimateTasks contributors
// SPDX-License-Identifier: GPL-3.0-or-later

package com.alforjadigital.ultimatetasks.ui.theme

import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.luminance
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.Test

class ListTonesTest {
    /** Apple's palette, the smart lists' greys and the extremes a server can send. */
    private val colors = (ListColors.palette + listOf("#5B5B60", "#000000", "#FFFFFF", "#00FF00"))
        .associateWith { ListColors.of(it) }

    @Test
    fun `every list color stays readable on light surfaces`() {
        val surfaces = listOf(Color.White, LightColors.surfaceContainer)
        colors.forEach { (name, color) -> check(name, ListTones.of(color, dark = false), surfaces) }
    }

    @Test
    fun `every list color stays readable on dark surfaces and on pure black`() {
        val surfaces = listOf(Color.Black, DarkColors.surface, DarkColors.surfaceContainerHigh)
        colors.forEach { (name, color) -> check(name, ListTones.of(color, dark = true), surfaces) }
    }

    @Test
    fun `the tones keep the hue of the list`() {
        val green = ListTones.of(ListColors.of("#34C759"), dark = false).accent
        assertTrue(green.green > green.red && green.green > green.blue)
        val red = ListTones.of(ListColors.Red, dark = true).accent
        assertTrue(red.red > red.green && red.red > red.blue)
    }

    @Test
    fun `a grey list gets no tint`() {
        val accent = ListTones.of(Color.Gray, dark = false).accent
        assertEquals(accent.red, accent.blue, 0.01f)
        assertEquals(accent.red, accent.green, 0.01f)
    }

    private fun check(name: String, tones: ListTones, surfaces: List<Color>) {
        surfaces.forEach { surface -> readable("$name on $surface", tones.accent, surface) }
        readable("$name tick", tones.onAccent, tones.accent)
        readable("$name container", tones.onContainer, tones.container)
    }

    /** WCAG AA for text. */
    private fun readable(what: String, text: Color, background: Color) {
        val (dim, bright) = listOf(text.luminance(), background.luminance()).sorted()
        val contrast = (bright + 0.05f) / (dim + 0.05f)
        assertTrue(contrast >= 4.5f, "$what: contrast $contrast")
    }
}
