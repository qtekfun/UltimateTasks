// SPDX-FileCopyrightText: 2026 UltimateTasks contributors
// SPDX-License-Identifier: GPL-3.0-or-later

package com.qtekfun.ultimatetasks.ui.navigation

import com.qtekfun.ultimatetasks.domain.task.TaskSource
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertNull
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
}
