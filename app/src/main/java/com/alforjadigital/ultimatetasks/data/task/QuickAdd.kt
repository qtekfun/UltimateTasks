// SPDX-FileCopyrightText: 2026 UltimateTasks contributors
// SPDX-License-Identifier: GPL-3.0-or-later

package com.alforjadigital.ultimatetasks.data.task

import com.alforjadigital.ultimatetasks.data.auth.AccountSession
import com.alforjadigital.ultimatetasks.domain.quickadd.QuickEntry
import com.alforjadigital.ultimatetasks.domain.quickadd.QuickPart
import com.alforjadigital.ultimatetasks.domain.quickadd.QuickTask
import com.alforjadigital.ultimatetasks.domain.task.SharedTask
import java.time.Clock
import java.time.LocalDateTime
import java.time.ZoneId
import java.util.Locale
import javax.inject.Inject
import kotlinx.coroutines.flow.first

/** Adds a task from one line, without opening the app (RF-17). It works offline. */
class QuickAdd @Inject constructor(
    private val session: AccountSession,
    private val repository: TaskRepository,
    private val writable: WritableLists,
    private val clock: Clock
) {
    fun parse(line: String, off: Set<QuickPart> = emptySet()): QuickTask = QuickEntry.parse(
        line,
        LocalDateTime.now(clock.withZone(ZoneId.systemDefault())),
        monthFirst = Locale.getDefault().country == Locale.US.country,
        off = off
    )

    /**
     * Saves [task] in [listHref], or the default list. [extra] brings the notes and link of a
     * selected text. False when there is no title, account or list to write to.
     */
    suspend fun add(task: QuickTask, listHref: String? = null, extra: SharedTask? = null): Boolean {
        session.restore()
        val list = listHref ?: writable.lists.first().default?.href ?: return false
        return repository.create(list, task.title) {
            it.copy(
                due = task.due,
                recurrence = task.recurrence,
                priority = task.priority,
                tags = task.tags,
                notes = extra?.notes.orEmpty(),
                url = extra?.url
            )
        } != null
    }
}
