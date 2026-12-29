// SPDX-FileCopyrightText: 2026 UltimateTasks contributors
// SPDX-License-Identifier: GPL-3.0-or-later

package com.alforjadigital.ultimatetasks.ui.home

import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Test

class SmartColumnsTest {
    @Test
    fun `a phone keeps the grid and a narrow sidebar stacks the views`() {
        assertEquals(2, smartColumns(widthDp = 328f, fontScale = 1f))
        assertEquals(1, smartColumns(widthDp = 232f, fontScale = 1f))
    }

    @Test
    fun `a large font stacks them where the default size fits two`() {
        assertEquals(2, smartColumns(widthDp = 328f, fontScale = 1.15f))
        assertEquals(1, smartColumns(widthDp = 328f, fontScale = 1.5f))
    }

    @Test
    fun `a phone on its side puts the four in one row unless the font is large`() {
        assertEquals(4, smartColumns(widthDp = 608f, fontScale = 1f))
        assertEquals(2, smartColumns(widthDp = 608f, fontScale = 1.5f))
    }
}
