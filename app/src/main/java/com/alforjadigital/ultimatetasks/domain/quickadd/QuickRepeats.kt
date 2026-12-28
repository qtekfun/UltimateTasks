// SPDX-FileCopyrightText: 2026 UltimateTasks contributors
// SPDX-License-Identifier: GPL-3.0-or-later

package com.alforjadigital.ultimatetasks.domain.quickadd

import com.alforjadigital.ultimatetasks.domain.recurrence.Frequency
import com.alforjadigital.ultimatetasks.domain.recurrence.RecurrenceRule
import com.alforjadigital.ultimatetasks.domain.recurrence.WeekdayNum
import java.time.DayOfWeek

/** The repetition in a line: "every monday", "cada 2 semanas", "todos los días". */
internal object QuickRepeats {
    private val WORKDAYS = EntryText.words("""every weekday|entre semana|de lunes a viernes""")
    private val ON_DAY = EntryText.words(
        """(?:every|cada|todos los)\s+(${QuickDates.WEEKDAYS.keys.joinToString("|")})s?"""
    )
    private val EVERY = EntryText.words(
        """(?:every|cada|todos los|todas las)\s+(?:(\d{1,2})\s+)?""" +
            """(days?|d[ií]as?|weeks?|semanas?|months?|mes|meses|years?|años?)"""
    )
    private val FREQUENCIES = mapOf(
        "d" to Frequency.DAILY,
        "w" to Frequency.WEEKLY,
        "s" to Frequency.WEEKLY,
        "m" to Frequency.MONTHLY,
        "y" to Frequency.YEARLY,
        "a" to Frequency.YEARLY
    )

    fun take(text: EntryText): RecurrenceRule? = text.take(WORKDAYS) {
        weekly(DayOfWeek.entries.filter { it < DayOfWeek.SATURDAY })
    } ?: text.take(ON_DAY) { match ->
        weekly(listOf(QuickDates.WEEKDAYS.getValue(match.groupValues[1].lowercase())))
    } ?: text.take(EVERY) { match ->
        val (count, unit) = match.destructured
        val interval = count.ifEmpty { "1" }.toInt()
        RecurrenceRule(FREQUENCIES.getValue(unit.lowercase().take(1)), interval)
            .takeIf { interval > 0 }
    }

    private fun weekly(days: List<DayOfWeek>) =
        RecurrenceRule(Frequency.WEEKLY, byDay = days.map { WeekdayNum(it) })
}
