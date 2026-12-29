// SPDX-FileCopyrightText: 2026 UltimateTasks contributors
// SPDX-License-Identifier: GPL-3.0-or-later

package com.alforjadigital.ultimatetasks.ui.theme

import androidx.compose.material3.ColorScheme
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.luminance

private const val DARK_LUMINANCE = 0.5f

val ColorScheme.isDark: Boolean get() = surface.luminance() < DARK_LUMINANCE

/** Behind the segments of a screen; pure black with AMOLED. */
val ColorScheme.screen: Color get() = if (isDark) surface else surfaceContainer

/** Behind the sidebar and around the cards of the other panes (RF-15). */
val ColorScheme.sidebar: Color get() = if (isDark) surfaceContainerLow else surfaceContainerHigh

/** The segments, one step brighter than [screen] in light and dark. */
val ColorScheme.segment: Color get() = if (isDark) surfaceContainerHigh else surfaceBright
