// SPDX-FileCopyrightText: 2026 UltimateTasks contributors
// SPDX-License-Identifier: GPL-3.0-or-later

package com.alforjadigital.ultimatetasks.ui.list

import com.alforjadigital.ultimatetasks.data.local.entity.TaskEntity
import com.alforjadigital.ultimatetasks.data.local.entity.TaskListEntity
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertFalse
import org.junit.jupiter.api.Assertions.assertNull
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.Test

class TaskRowActionsTest {
    private val task =
        TaskEntity(accountId = 1, listHref = "/l/", href = "/l/t.ics", uid = "t", summary = "T")
    private val list = TaskListEntity(accountId = 1, href = "/l/", name = "L")

    @Test
    fun `checking a task of a writable list reaches the callback`() {
        val calls = mutableListOf<Pair<TaskEntity, Boolean>>()

        checkAction(task, list) { checked, done -> calls += checked to done }!!.invoke(true)

        assertEquals(listOf(task to true), calls)
    }

    @Test
    fun `a task of a read-only or unknown list cannot be checked`() {
        assertNull(checkAction(task, list.copy(writable = false)) { _, _ -> })
        assertNull(checkAction(task, null) { _, _ -> })
    }

    @Test
    fun `a repeating rule the app cannot follow cannot be checked`() {
        val odd = task.copy(recurrence = "FREQ=SECONDLY")

        assertNull(checkAction(odd, list) { _, _ -> })
    }

    @Test
    fun `only tasks of a writable list that the server still has can leave it`() {
        assertTrue(canLeave(task, list))
        assertFalse(canLeave(task, list.copy(writable = false)))
        assertFalse(canLeave(task, null))
        assertFalse(canLeave(task.copy(deletedOnServer = true), list))
    }
}
