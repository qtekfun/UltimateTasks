// SPDX-FileCopyrightText: 2026 UltimateTasks contributors
// SPDX-License-Identifier: GPL-3.0-or-later

package com.alforjadigital.ultimatetasks.ui.navigation

private const val TWO_SIDEBAR_MIN = 264
private const val TWO_SIDEBAR_MAX = 360
private const val THREE_SIDEBAR_MIN = 288
private const val THREE_SIDEBAR_MAX = 340
private const val THREE_DETAIL_MIN = 360
private const val THREE_DETAIL_MAX = 440
private val TWO_SIDEBAR = TWO_SIDEBAR_MIN..TWO_SIDEBAR_MAX
private val THREE_SIDEBAR = THREE_SIDEBAR_MIN..THREE_SIDEBAR_MAX
private val THREE_DETAIL = THREE_DETAIL_MIN..THREE_DETAIL_MAX
private const val TWO_SIDEBAR_PERCENT = 36
private const val THREE_SIDEBAR_PERCENT = 24
private const val THREE_DETAIL_PERCENT = 30
private const val PERCENT = 100
private const val ROOMY_DP = 840
private const val SMALL_MARGIN = 8
private const val MARGIN = 12

/**
 * Widths in dp of the panes of a window: the [sidebar] and, with three panes, the [detail]
 * card (0 otherwise). The list takes the rest; [margin] surrounds the cards.
 */
data class PaneWidths(val sidebar: Int, val detail: Int, val margin: Int) {
    companion object {
        /** The sides grow with the window, within what stays readable. */
        fun forWidth(widthDp: Int): PaneWidths {
            fun share(percent: Int, range: IntRange) = (widthDp * percent / PERCENT).coerceIn(range)
            val margin = if (widthDp >= ROOMY_DP) MARGIN else SMALL_MARGIN
            return when (Panes.forWidth(widthDp)) {
                Panes.ONE -> PaneWidths(sidebar = 0, detail = 0, margin = 0)

                Panes.TWO ->
                    PaneWidths(share(TWO_SIDEBAR_PERCENT, TWO_SIDEBAR), detail = 0, margin)

                Panes.THREE -> PaneWidths(
                    share(THREE_SIDEBAR_PERCENT, THREE_SIDEBAR),
                    share(THREE_DETAIL_PERCENT, THREE_DETAIL),
                    margin
                )
            }
        }
    }
}
