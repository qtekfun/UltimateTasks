// SPDX-FileCopyrightText: 2026 UltimateTasks contributors
// SPDX-License-Identifier: GPL-3.0-or-later

package com.qtekfun.ultimatetasks.ui.home

import androidx.compose.runtime.compositionLocalOf
import com.qtekfun.ultimatetasks.domain.task.TaskSource

/** Home beside other panes (RF-15), with what they show: [selected] is marked in it. */
data class Sidebar(val selected: TaskSource?)

/** Null when home is the whole screen: then nothing in it is selected. */
val LocalSidebar = compositionLocalOf<Sidebar?> { null }
