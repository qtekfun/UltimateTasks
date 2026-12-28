// SPDX-FileCopyrightText: 2026 UltimateTasks contributors
// SPDX-License-Identifier: GPL-3.0-or-later

package com.alforjadigital.ultimatetasks.ui.home

import com.alforjadigital.ultimatetasks.data.local.entity.TaskEntity
import com.alforjadigital.ultimatetasks.domain.task.TaskSource

/** What can be done from the "Today first" home. */
class TodayFirstActions(
    val onOpen: (TaskSource) -> Unit,
    val onOpenTask: (Long) -> Unit,
    val onSetCompleted: (TaskEntity, Boolean) -> Unit,
    /** Folds or unfolds the subtasks of the task with this UID. */
    val onToggleChildren: (String) -> Unit
)
