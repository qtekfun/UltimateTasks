// SPDX-FileCopyrightText: 2026 UltimateTasks contributors
// SPDX-License-Identifier: GPL-3.0-or-later

package com.alforjadigital.ultimatetasks.domain.quickadd

import java.time.LocalTime

/** The time in a line, in English or Spanish: "at 9", "a las 9:30", "10h", "5 pm". */
internal object QuickTimes {
    private val TIME = EntryText.words(
        """(?:(a las?|at)\s+)?(\d{1,2})(?::([0-5]\d))?(?:\s*(am|pm|h))?""" +
            """(?:\s+(?:de la|in the)\s+(mañana|tarde|noche|morning|afternoon|evening))?"""
    )
    private val AFTERNOON = setOf("pm", "tarde", "noche", "afternoon", "evening")
    private val MORNING = setOf("am", "mañana", "morning")
    private const val NOON = 12
    private const val LAST_HOUR = 23

    fun take(text: EntryText): LocalTime? = text.take(TIME) { match ->
        val (at, hour, minute) = match.destructured
        val words = match.groupValues.takeLast(2).map { it.lowercase() }
        // A bare number is part of the title ("buy 2 books").
        val isTime = (words + at + minute).any { it.isNotEmpty() }
        hourOf(hour.toInt(), words.toSet())
            ?.takeIf { isTime }
            ?.let { LocalTime.of(it, minute.ifEmpty { "0" }.toInt()) }
    }

    private fun hourOf(hour: Int, words: Set<String>): Int? = when {
        hour > LAST_HOUR -> null

        // Midnight belongs to the next day: better not to guess.
        hour == NOON && ("noche" in words || "evening" in words) -> null

        hour < NOON && words.any { it in AFTERNOON } -> hour + NOON

        hour == NOON && words.any { it in MORNING } -> 0

        else -> hour
    }
}
