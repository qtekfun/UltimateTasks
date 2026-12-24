// SPDX-FileCopyrightText: 2026 UltimateTasks contributors
// SPDX-License-Identifier: GPL-3.0-or-later

package com.qtekfun.ultimatetasks.ui.home

/** The grid needs about this width, at the default font size, for its labels to fit. */
private const val GRID_MIN_DP = 270f

/** Two tiles side by side, or one per row in a narrow sidebar or with a large font. */
fun smartColumns(widthDp: Float, fontScale: Float): Int =
    if (widthDp >= GRID_MIN_DP * fontScale) 2 else 1
