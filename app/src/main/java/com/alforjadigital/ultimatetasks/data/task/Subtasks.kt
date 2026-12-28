// SPDX-FileCopyrightText: 2026 UltimateTasks contributors
// SPDX-License-Identifier: GPL-3.0-or-later

package com.alforjadigital.ultimatetasks.data.task

import com.alforjadigital.ultimatetasks.data.local.dao.TaskDao
import com.alforjadigital.ultimatetasks.data.local.entity.TaskEntity
import kotlinx.coroutines.flow.first

/** [task] and what hangs from it in the same list, at any depth. */
internal suspend fun TaskDao.withSubtasks(task: TaskEntity): List<TaskEntity> {
    val found = linkedMapOf(task.id to task)
    val pending = ArrayDeque(listOf(task))
    while (pending.isNotEmpty()) {
        observeChildren(task.accountId, pending.removeFirst().uid).first()
            // Parents may point at each other: each task counts once.
            .filter { it.listHref == task.listHref && it.id !in found }
            .forEach {
                found[it.id] = it
                pending += it
            }
    }
    return found.values.toList()
}
