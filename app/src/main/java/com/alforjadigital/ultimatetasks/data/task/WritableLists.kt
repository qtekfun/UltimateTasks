// SPDX-FileCopyrightText: 2026 UltimateTasks contributors
// SPDX-License-Identifier: GPL-3.0-or-later

package com.alforjadigital.ultimatetasks.data.task

import com.alforjadigital.ultimatetasks.data.auth.AccountSession
import com.alforjadigital.ultimatetasks.data.local.entity.TaskListEntity
import com.alforjadigital.ultimatetasks.data.settings.SettingsRepository
import javax.inject.Inject
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flowOf

/** The lists a new task can go to; none before signing in. */
data class NewTaskLists(val all: List<TaskListEntity>, private val chosen: String?) {
    /** The one chosen in Settings (RF-14), or the first. */
    val default: TaskListEntity? get() = all.firstOrNull { it.href == chosen } ?: all.firstOrNull()
}

/** Where tasks created from outside a list go: sharing (RF-13) and quick add (RF-17). */
@OptIn(ExperimentalCoroutinesApi::class)
class WritableLists @Inject constructor(
    session: AccountSession,
    repository: TaskRepository,
    settings: SettingsRepository
) {
    // Without account, no lists, instead of waiting for one.
    private val writable: Flow<List<TaskListEntity>> =
        session.activeAccount.flatMapLatest { account ->
            if (account == null) flowOf(emptyList()) else repository.observeLists()
        }

    val lists: Flow<NewTaskLists> = combine(writable, settings.settings) { all, prefs ->
        NewTaskLists(all.filter { it.writable }, prefs.defaultList)
    }
}
