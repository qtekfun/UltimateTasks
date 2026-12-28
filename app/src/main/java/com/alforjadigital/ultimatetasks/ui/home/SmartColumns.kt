// SPDX-FileCopyrightText: 2026 UltimateTasks contributors
// SPDX-License-Identifier: GPL-3.0-or-later

package com.alforjadigital.ultimatetasks.ui.home

import com.alforjadigital.ultimatetasks.domain.task.SmartList

/** The grid needs about this width, at the default font size, for its labels to fit. */
private const val GRID_MIN_DP = 270f

/** The width for the four in one row, as on a phone on its side, where height is scarce. */
private const val ROW_MIN_DP = 560f

/** Two tiles side by side; one per row in a narrow sidebar or with a large font; four if wide. */
fun smartColumns(widthDp: Float, fontScale: Float): Int = when {
    widthDp >= ROW_MIN_DP * fontScale -> SmartList.entries.size
    widthDp >= GRID_MIN_DP * fontScale -> 2
    else -> 1
}
