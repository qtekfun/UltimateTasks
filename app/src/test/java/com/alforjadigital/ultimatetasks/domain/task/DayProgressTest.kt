// SPDX-FileCopyrightText: 2026 UltimateTasks contributors
// SPDX-License-Identifier: GPL-3.0-or-later

package com.alforjadigital.ultimatetasks.domain.task

import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Test

class DayProgressTest {
    @Test
    fun `the fraction is what is done over everything for today`() {
        val progress = DayProgress(done = 1, pending = 3)
        assertEquals(4, progress.total)
        assertEquals(0.25f, progress.fraction)
        assertEquals(1f, DayProgress(done = 2, pending = 0).fraction)
    }

    @Test
    fun `a day without tasks has no progress`() {
        val progress = DayProgress(done = 0, pending = 0)
        assertEquals(0, progress.total)
        assertEquals(0f, progress.fraction)
    }
}
