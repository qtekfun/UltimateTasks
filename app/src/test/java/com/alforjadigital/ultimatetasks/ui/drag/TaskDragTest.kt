// SPDX-FileCopyrightText: 2026 UltimateTasks contributors
// SPDX-License-Identifier: GPL-3.0-or-later

package com.alforjadigital.ultimatetasks.ui.drag

import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import com.alforjadigital.ultimatetasks.data.local.entity.TaskEntity
import com.alforjadigital.ultimatetasks.data.local.entity.TaskListEntity
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertFalse
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.Test

class TaskDragTest {
    private val task =
        TaskEntity(
            accountId = 1,
            listHref = "/action/",
            href = "/action/t.ics",
            uid = "t",
            summary = "T"
        )
    private val action = TaskListEntity(accountId = 1, href = "/action/", name = "Action")
    private val someday = TaskListEntity(accountId = 1, href = "/someday/", name = "Someday")
    private val shared = TaskListEntity(1, "/shared/", "Shared").copy(writable = false)
    private val moves = mutableListOf<Pair<TaskEntity, TaskListEntity>>()
    private val drag = TaskDrag { task, list -> moves += task to list }.apply {
        listOf(action, someday, shared).forEachIndexed { index, list ->
            place(list, Rect(0f, index * 100f, 200f, index * 100f + 99f))
        }
    }

    @Test
    fun `a task let go over another list moves there`() {
        drag.start(task)
        drag.moveTo(Offset(50f, 150f))

        assertTrue(drag.isOver("/someday/"))
        assertTrue(drag.drop())
        assertEquals(listOf(task to someday), moves)
    }

    @Test
    fun `its own list, a read-only one and the gaps take nothing`() {
        drag.start(task)
        listOf(50f, 250f, 99.5f, 500f).forEach { y ->
            drag.moveTo(Offset(50f, y))
            assertFalse(drag.drop(), "at $y")
        }
        assertEquals(emptyList<Any>(), moves)
    }

    @Test
    fun `a list that scrolls under a still finger becomes the target`() {
        drag.start(task)
        drag.moveTo(Offset(50f, 50f))
        assertFalse(drag.isOver("/someday/"))

        drag.place(action, Rect(0f, -100f, 200f, -1f))
        drag.place(someday, Rect(0f, 0f, 200f, 99f))

        assertTrue(drag.isOver("/someday/"))
        drag.forget("/someday/")
        assertFalse(drag.drop())
    }

    @Test
    fun `leaving the sidebar or ending the drag drops nothing`() {
        drag.start(task)
        drag.moveTo(Offset(50f, 150f))
        drag.moveTo(null)
        assertFalse(drag.drop())

        drag.moveTo(Offset(50f, 150f))
        drag.end()
        assertFalse(drag.accepts(someday))
        assertFalse(drag.drop())
    }

    @Test
    fun `scrolling is faster nearer the edges and none in between`() {
        fun at(y: Float) = edgeScroll(y, top = 100f, bottom = 500f, edge = 50f, max = 10f)

        assertEquals(listOf(-10f, -5f, 0f, 5f, 10f), listOf(100f, 125f, 300f, 475f, 500f).map(::at))
        assertEquals(-10f to 10f, at(0f) to at(900f))
    }
}
