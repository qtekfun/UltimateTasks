// SPDX-FileCopyrightText: 2026 UltimateTasks contributors
// SPDX-License-Identifier: GPL-3.0-or-later

package com.alforjadigital.ultimatetasks.ui.home

import androidx.compose.foundation.BorderStroke
import androidx.compose.runtime.Composable
import androidx.compose.runtime.compositionLocalOf
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import com.alforjadigital.ultimatetasks.domain.task.TaskSource

/** Home beside other panes (RF-15), with what they show: [selected] is marked in it. */
data class Sidebar(val selected: TaskSource?)

/** Null when home is the whole screen: then nothing in it is selected. */
val LocalSidebar = compositionLocalOf<Sidebar?> { null }

private val SELECTED_BORDER = 3.dp

/** Tells screen readers whether [source] is what the other panes show; nothing on phones. */
@Composable
internal fun Modifier.markedInSidebar(source: TaskSource): Modifier {
    val sidebar = LocalSidebar.current ?: return this
    return semantics { selected = sidebar.selected == source }
}

/** The outline of a tile when the other panes show [source]. */
@Composable
internal fun sidebarBorder(source: TaskSource, color: Color): BorderStroke? =
    BorderStroke(SELECTED_BORDER, color).takeIf { LocalSidebar.current?.selected == source }
