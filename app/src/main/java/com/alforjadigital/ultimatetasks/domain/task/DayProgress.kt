// SPDX-FileCopyrightText: 2026 UltimateTasks contributors
// SPDX-License-Identifier: GPL-3.0-or-later

package com.alforjadigital.ultimatetasks.domain.task

/**
 * How the day is going (RF-16): tasks completed today over those plus the ones still pending in
 * Today, both of visible lists only.
 */
data class DayProgress(val done: Int, val pending: Int) {
    val total: Int get() = done + pending

    /** From 0 to 1; 0 when there is nothing for today, see [total]. */
    val fraction: Float get() = if (total == 0) 0f else done.toFloat() / total
}
