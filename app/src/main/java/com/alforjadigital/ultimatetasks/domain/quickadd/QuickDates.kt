// SPDX-FileCopyrightText: 2026 UltimateTasks contributors
// SPDX-License-Identifier: GPL-3.0-or-later

package com.alforjadigital.ultimatetasks.domain.quickadd

import java.time.DayOfWeek
import java.time.LocalDate
import java.time.LocalDateTime
import java.time.temporal.ChronoUnit
import java.time.temporal.TemporalAdjusters

/** The date in a line, in English or Spanish. Both are always read, whatever the app speaks. */
internal object QuickDates {
    val WEEKDAYS: Map<String, DayOfWeek> = listOf(
        listOf("monday", "lunes"),
        listOf("tuesday", "martes"),
        listOf("wednesday", "miércoles", "miercoles"),
        listOf("thursday", "jueves"),
        listOf("friday", "viernes"),
        listOf("saturday", "sábado", "sabado"),
        listOf("sunday", "domingo")
    ).flatMapIndexed { index, names -> names.map { it to DayOfWeek.of(index + 1) } }.toMap()

    private val MONTHS: Map<String, Int> = listOf(
        listOf("january", "enero"),
        listOf("february", "febrero"),
        listOf("march", "marzo"),
        listOf("april", "abril"),
        listOf("may", "mayo"),
        listOf("june", "junio"),
        listOf("july", "julio"),
        listOf("august", "agosto"),
        listOf("september", "septiembre", "setiembre"),
        listOf("october", "octubre"),
        listOf("november", "noviembre"),
        listOf("december", "diciembre")
    ).flatMapIndexed { index, names -> names.map { it to index + 1 } }.toMap()

    private val UNITS: Map<String, ChronoUnit> = mapOf(
        "min" to ChronoUnit.MINUTES,
        "hor" to ChronoUnit.HOURS,
        "hou" to ChronoUnit.HOURS,
        "day" to ChronoUnit.DAYS,
        "día" to ChronoUnit.DAYS,
        "dia" to ChronoUnit.DAYS,
        "wee" to ChronoUnit.WEEKS,
        "sem" to ChronoUnit.WEEKS,
        "mon" to ChronoUnit.MONTHS,
        "mes" to ChronoUnit.MONTHS
    )
    private const val UNIT_KEY = 3
    private const val CENTURY = 2000
    private const val SHORT_YEAR = 2

    private const val BEFORE =
        """(?:(?:para|for|on|by|el|para el|this|next|este|el próximo)\s+)?"""
    private val MONTH_NAMES = MONTHS.keys.sortedByDescending { it.length }.joinToString("|")

    private val AFTER_TOMORROW =
        EntryText.words("""(?:para\s+)?pasado mañana|(?:for\s+)?the day after tomorrow""")

    // "por la mañana" is a part of the day, not tomorrow.
    private val TOMORROW = EntryText.words("""(?:(?:para|for)\s+)?(?:(?<!la\s)mañana|tomorrow)""")
    private val TODAY = EntryText.words("""(?:(?:para|for)\s+)?(?:hoy|today)""")
    private val WEEKDAY = EntryText.words(
        """$BEFORE(?<!cada\s)(?<!every\s)(?<!los\s)(${WEEKDAYS.keys.joinToString("|")})"""
    )
    private val RELATIVE = EntryText.words(
        """(?:en|in|dentro de)\s+(\d{1,3}|una?|an?)\s+""" +
            """(minutos?|minutes?|min|horas?|hours?|d[ií]as?|days?|""" +
            """semanas?|weeks?|mes|meses|months?)"""
    )
    private val DAY_MONTH = EntryText.words(
        """$BEFORE(\d{1,2})\s+(?:de\s+)?($MONTH_NAMES)(?:\s+(?:del?\s+)?(\d{4}))?"""
    )
    private val MONTH_DAY = EntryText.words(
        """$BEFORE($MONTH_NAMES)\s+(\d{1,2})(?:,?\s+(\d{4}))?"""
    )

    // "1/2 kg of flour" is not a date: without a year it needs "el" or "on" before it.
    private val WITH_YEAR = EntryText.words("""$BEFORE(\d{1,2})/(\d{1,2})/(\d{4}|\d{2})""")
    private val SLASHED = EntryText.words("""(?:(?:para )?el|on)\s+(\d{1,2})/(\d{1,2})""")

    /** "in 2 hours", "en 3 días": a moment for minutes and hours, else a day. */
    fun takeRelative(text: EntryText, now: LocalDateTime): Relative? =
        text.take(RELATIVE) { match ->
            val (count, name) = match.destructured
            val unit = UNITS.getValue(name.lowercase().take(UNIT_KEY))
            val moment = now.plus(count.toLongOrNull() ?: 1L, unit)
            Relative(moment, hasTime = unit < ChronoUnit.DAYS)
        }

    fun take(text: EntryText, today: LocalDate, monthFirst: Boolean): LocalDate? =
        text.take(AFTER_TOMORROW) { today.plusDays(2) }
            ?: text.take(TOMORROW) { today.plusDays(1) }
            ?: text.take(TODAY) { today }
            ?: takeCalendar(text, today, monthFirst)
            ?: text.take(WEEKDAY) {
                today.with(TemporalAdjusters.next(WEEKDAYS.getValue(it.groupValues[1].lowercase())))
            }

    private fun takeCalendar(text: EntryText, today: LocalDate, monthFirst: Boolean): LocalDate? =
        text.take(DAY_MONTH) { match ->
            val (day, month, year) = match.destructured
            date(today, day, "${MONTHS[month.lowercase()]}", year)
        } ?: text.take(MONTH_DAY) { match ->
            val (month, day, year) = match.destructured
            date(today, day, "${MONTHS[month.lowercase()]}", year)
        } ?: text.take(WITH_YEAR) { match ->
            val (first, second, year) = match.destructured
            if (monthFirst) date(today, second, first, year) else date(today, first, second, year)
        } ?: text.take(SLASHED) { match ->
            val (first, second) = match.destructured
            if (monthFirst) date(today, second, first, "") else date(today, first, second, "")
        }

    /** Without [year], the next time that day comes; null when there is no such day. */
    private fun date(today: LocalDate, day: String, month: String, year: String): LocalDate? {
        fun on(year: Int) =
            runCatching { LocalDate.of(year, month.toInt(), day.toInt()) }.getOrNull()
        return when (year.length) {
            0 -> on(today.year)?.takeIf { it >= today } ?: on(today.year + 1)
            SHORT_YEAR -> on(CENTURY + year.toInt())
            else -> on(year.toInt())
        }
    }

    data class Relative(val moment: LocalDateTime, val hasTime: Boolean)
}
