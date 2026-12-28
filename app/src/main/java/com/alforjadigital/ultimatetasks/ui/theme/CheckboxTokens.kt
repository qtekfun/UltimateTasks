// SPDX-FileCopyrightText: 2026 UltimateTasks contributors
// SPDX-License-Identifier: GPL-3.0-or-later

package com.alforjadigital.ultimatetasks.ui.theme

import androidx.compose.ui.unit.dp

/** Drawing of the round checkbox. */
object CheckboxTokens {
    val size = 26.dp
    val stroke = 2.5.dp

    /** Waves of the badge it becomes when done, and how much bigger than the outline it is. */
    const val LOBES = 9
    const val GROWTH = 1.15f

    /** The tick, as fractions of the checkbox size. */
    val tick = listOf(0.29f to 0.52f, 0.44f to 0.67f, 0.72f to 0.36f)

    /** Read-only tasks show a faint fill: they cannot be checked here. */
    const val DISABLED_ALPHA = 0.2f
}
