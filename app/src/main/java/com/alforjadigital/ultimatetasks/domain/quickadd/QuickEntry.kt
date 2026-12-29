// SPDX-FileCopyrightText: 2026 UltimateTasks contributors
// SPDX-License-Identifier: GPL-3.0-or-later

package com.alforjadigital.ultimatetasks.domain.quickadd

import com.alforjadigital.ultimatetasks.domain.recurrence.RecurrenceRule
import com.alforjadigital.ultimatetasks.domain.recurrence.RecurrenceRules
import java.time.LocalDate
import java.time.LocalDateTime
import java.time.LocalTime

/** What a line can say besides the title; the user can turn each one off. */
enum class QuickPart { DATE, REPEAT, PRIORITY, TAGS }

/** A task read from one line (RF-17), with [due] and [recurrence] as the app stores them. */
data class QuickTask(
    val title: String,
    val due: String? = null,
    val recurrence: String? = null,
    val priority: Int = 0,
    val tags: List<String> = emptyList()
)

/**
 * Reads "call the dentist tomorrow at 10 #health !!" (RF-17). Only clear forms are understood;
 * anything else stays in the title.
 */
object QuickEntry {
    private const val LOW = 9
    private const val MEDIUM = 5
    private const val HIGH = 1
    private val PRIORITY = Regex("""(?<!\S)!{1,3}(?!\S)""")
    private val TAG = Regex("""(?<!\S)#(\p{L}[\p{L}\p{N}_-]*)""")

    /** `PRIORITY` by number of marks: low, medium, high. */
    private val PRIORITIES = listOf(LOW, MEDIUM, HIGH)

    /**
     * Parts in [off] are left in the title. [monthFirst] reads 10/12/2026 as October 12. A line
     * with nothing but dates or tags is all title: a task needs one.
     */
    fun parse(
        line: String,
        now: LocalDateTime,
        monthFirst: Boolean = false,
        off: Set<QuickPart> = emptySet()
    ): QuickTask {
        val text = EntryText(line)
        val priority = text.takeUnless { QuickPart.PRIORITY in off }
            ?.take(PRIORITY) { PRIORITIES[it.value.length - 1] }
        val tags = text.takeUnless { QuickPart.TAGS in off }?.takeAll(TAG) { it.groupValues[1] }
        val schedule = text.takeUnless { QuickPart.DATE in off }
            ?.let { schedule(it, now, monthFirst, repeats = QuickPart.REPEAT !in off) }
        val title = text.title()
        if (title.isEmpty()) return QuickTask(line.trim())
        return QuickTask(
            title,
            schedule?.due,
            schedule?.rule?.let(RecurrenceRules::format),
            priority ?: 0,
            tags.orEmpty().distinct()
        )
    }

    private data class Schedule(val due: String?, val rule: RecurrenceRule?)

    private fun schedule(
        text: EntryText,
        now: LocalDateTime,
        monthFirst: Boolean,
        repeats: Boolean
    ): Schedule {
        val rule = if (repeats) QuickRepeats.take(text) else null
        val relative = QuickDates.takeRelative(text, now)
        if (relative?.hasTime == true) return Schedule(format(relative.moment), rule)
        val time = QuickTimes.take(text)
        val date = relative?.moment?.toLocalDate()
            ?: QuickDates.take(text, now.toLocalDate(), monthFirst)
            ?: firstDay(rule, time, now)
        val due = date?.let { day -> time?.let { format(day.atTime(it)) } ?: day.toString() }
        return Schedule(due, rule)
    }

    /** No date written: the next day that [time] and [rule] allow, or none without either. */
    private fun firstDay(rule: RecurrenceRule?, time: LocalTime?, now: LocalDateTime): LocalDate? {
        if (rule == null && time == null) return null
        val today = now.toLocalDate()
        val from = if (time != null && time <= now.toLocalTime()) today.plusDays(1) else today
        val days = rule?.byDay.orEmpty().map { it.day }
        return generateSequence(from) { it.plusDays(1) }
            .first { days.isEmpty() || it.dayOfWeek in days }
    }

    private fun format(moment: LocalDateTime) = moment.withSecond(0).withNano(0).toString()
}
