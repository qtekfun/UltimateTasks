// SPDX-FileCopyrightText: 2026 UltimateTasks contributors
// SPDX-License-Identifier: GPL-3.0-or-later

package com.alforjadigital.ultimatetasks.ui.drag

import androidx.compose.runtime.Stable
import androidx.compose.runtime.compositionLocalOf
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import com.alforjadigital.ultimatetasks.data.local.entity.TaskEntity
import com.alforjadigital.ultimatetasks.data.local.entity.TaskListEntity

/**
 * A task being dragged onto a list of the sidebar (RF-15). The sidebar is the only drop target
 * and finds the list under the finger by itself: Compose ignores targets that were not on screen
 * when the drag began, as the lists it scrolls to.
 */
@Stable
class TaskDrag(private val onMove: (TaskEntity, TaskListEntity) -> Unit) {
    private val places = mutableStateMapOf<String, Place>()

    /** The task in the air, or null. */
    var task by mutableStateOf<TaskEntity?>(null)
        private set

    /** Where the finger is over the sidebar, in root coordinates; null outside it. */
    var position by mutableStateOf<Offset?>(null)
        private set

    private val target by derivedStateOf {
        position?.let { at -> places.values.firstOrNull { at in it.bounds }?.list }
            ?.takeIf(::accepts)
    }

    /** Whether letting go now would move the task to the list at [href]. */
    fun isOver(href: String): Boolean = target?.href == href

    /** Whether the task in the air can go to [list]: another one, and not read-only. */
    fun accepts(list: TaskListEntity): Boolean =
        task.let { it != null && list.writable && it.listHref != list.href }

    fun place(list: TaskListEntity, bounds: Rect) {
        places[list.href] = Place(list, bounds)
    }

    fun forget(href: String) {
        places.remove(href)
    }

    fun start(dragged: TaskEntity) {
        task = dragged
    }

    fun moveTo(at: Offset?) {
        position = at
    }

    /** Moves the task to the list under the finger; false when there is none to take it. */
    fun drop(): Boolean {
        val dragged = task
        val list = target
        if (dragged == null || list == null) return false
        onMove(dragged, list)
        return true
    }

    fun end() {
        task = null
        position = null
    }

    private data class Place(val list: TaskListEntity, val bounds: Rect)
}

/** Null where there is no sidebar to drag tasks to, as on phones. */
val LocalTaskDrag = compositionLocalOf<TaskDrag?> { null }

/**
 * How far to scroll in a frame, from -[max] to [max], with the finger at [y] of a viewport from
 * [top] to [bottom]: faster the closer to an edge, and nothing further than [edge] from both.
 */
fun edgeScroll(y: Float, top: Float, bottom: Float, edge: Float, max: Float): Float = when {
    y < top + edge -> -max * ((top + edge - y) / edge).coerceAtMost(1f)
    y > bottom - edge -> max * ((y - bottom + edge) / edge).coerceAtMost(1f)
    else -> 0f
}
