// SPDX-FileCopyrightText: 2026 UltimateTasks contributors
// SPDX-License-Identifier: GPL-3.0-or-later

package com.alforjadigital.ultimatetasks.ui.components

import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.runtime.Composable

/** Collects the rows of [Segments]; rows that do not apply are simply not added. */
class SegmentsScope {
    internal val rows = mutableListOf<Pair<Any, @Composable ColumnScope.() -> Unit>>()

    /** [key] keeps the state of a row when others appear or go; by default its position. */
    fun segment(key: Any = rows.size, content: @Composable ColumnScope.() -> Unit) {
        rows += key to content
    }
}
