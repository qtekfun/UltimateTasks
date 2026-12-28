// SPDX-FileCopyrightText: 2026 UltimateTasks contributors
// SPDX-License-Identifier: GPL-3.0-or-later

package com.alforjadigital.ultimatetasks.ui.list

import com.alforjadigital.ultimatetasks.data.local.entity.TaskEntity
import com.alforjadigital.ultimatetasks.data.local.entity.TaskListEntity
import com.alforjadigital.ultimatetasks.domain.recurrence.RepeatingTasks

/** What a row does: [onCheckedChange] is null when the task cannot be checked here. */
class TaskRowActions(
    val onCheckedChange: ((Boolean) -> Unit)?,
    val onClick: () -> Unit,
    /** Folds or unfolds the subtasks; null for rows without them. */
    val onToggleChildren: (() -> Unit)? = null,
    /** In Reorder mode, moves the task up (-1) or down (+1); null otherwise. */
    val onMove: ((Int) -> Unit)? = null,
    /** Whether the task can be dragged to another list, where there is a sidebar (RF-15). */
    val draggable: Boolean = false
)

/**
 * Checking [task], or null when it cannot be done here: a read-only list, or a repeating rule
 * the app cannot follow, which is left to other clients.
 */
fun checkAction(
    task: TaskEntity,
    list: TaskListEntity?,
    setCompleted: (TaskEntity, Boolean) -> Unit
): ((Boolean) -> Unit)? = { done: Boolean -> setCompleted(task, done) }
    .takeIf { list?.writable == true && RepeatingTasks.understood(task.recurrence) }

/** Whether [task] may leave [list]: not a read-only one, nor what the server already deleted. */
fun canLeave(task: TaskEntity, list: TaskListEntity?): Boolean =
    list?.writable == true && !task.deletedOnServer
