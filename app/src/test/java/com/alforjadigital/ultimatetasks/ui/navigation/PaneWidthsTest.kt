// SPDX-FileCopyrightText: 2026 UltimateTasks contributors
// SPDX-License-Identifier: GPL-3.0-or-later

package com.alforjadigital.ultimatetasks.ui.navigation

import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Test

class PaneWidthsTest {
    private val windows = 600..2000

    /** What is left for the list once the sidebar, the detail card and the margins are set. */
    private fun list(window: Int) = with(PaneWidths.forWidth(window)) {
        val card = if (detail > 0) detail + margin else 0
        window - sidebar - card - margin
    }

    @Test
    fun `the list is never squeezed by the side panes`() {
        assertEquals(emptyList<Int>(), windows.filter { list(it) < 300 })
    }

    @Test
    fun `only windows with three panes reserve a detail card`() {
        assertEquals(
            emptyList<Int>(),
            windows.filter {
                (PaneWidths.forWidth(it).detail > 0) != (Panes.forWidth(it) == Panes.THREE)
            }
        )
    }

    @Test
    fun `the side panes grow with the window up to a limit`() {
        assertEquals(
            listOf(
                PaneWidths(264, 0, 8),
                PaneWidths(302, 0, 12),
                PaneWidths(360, 0, 12),
                PaneWidths(288, 360, 12),
                PaneWidths(340, 440, 12)
            ),
            listOf(600, 840, 1100, 1200, 1920).map(PaneWidths::forWidth)
        )
    }

    @Test
    fun `a phone has no side panes`() {
        assertEquals(PaneWidths(0, 0, 0), PaneWidths.forWidth(411))
    }
}
