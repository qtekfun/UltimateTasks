// SPDX-FileCopyrightText: 2026 UltimateTasks contributors
// SPDX-License-Identifier: GPL-3.0-or-later

package com.alforjadigital.ultimatetasks.ui.navigation

import com.alforjadigital.ultimatetasks.domain.task.TaskSource
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertFalse
import org.junit.jupiter.api.Assertions.assertNull
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.Test

class NavStateTest {
    @Test
    fun `choosing another list closes the task that was open`() {
        val nav = NavState(wizard = false)
        nav.open(TaskSource.List("/a/"))
        nav.task = 7L

        nav.open(TaskSource.List("/b/"))

        assertEquals(TaskSource.List("/b/"), nav.opened)
        assertNull(nav.task)
    }

    @Test
    fun `new task asks to type once in its list, and not in the next one opened`() {
        val nav = NavState(wizard = false)
        val actions = homeActions(nav)

        actions.onNewTask("/a/")
        assertEquals(TaskSource.List("/a/"), nav.opened)
        assertTrue(nav.adding)

        actions.onOpen(TaskSource.List("/b/"))
        assertFalse(nav.adding)
    }
}
