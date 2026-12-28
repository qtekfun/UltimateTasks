// SPDX-FileCopyrightText: 2026 UltimateTasks contributors
// SPDX-License-Identifier: GPL-3.0-or-later

package com.alforjadigital.ultimatetasks.ui.share

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.alforjadigital.ultimatetasks.data.auth.AccountSession
import com.alforjadigital.ultimatetasks.data.local.entity.TaskListEntity
import com.alforjadigital.ultimatetasks.data.task.TaskEditor
import com.alforjadigital.ultimatetasks.data.task.TaskRepository
import com.alforjadigital.ultimatetasks.data.task.WritableLists
import com.alforjadigital.ultimatetasks.domain.task.SharedTask
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

/** Where the task can go; without lists, the user has not signed in. */
data class ShareState(
    val loaded: Boolean = false,
    val lists: List<TaskListEntity> = emptyList(),
    val default: String? = null
)

@HiltViewModel
class ShareViewModel @Inject constructor(
    session: AccountSession,
    private val repository: TaskRepository,
    private val editor: TaskEditor,
    writableLists: WritableLists
) : ViewModel() {
    val state: StateFlow<ShareState> = writableLists.lists
        .map { ShareState(true, it.all, it.default?.href) }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(STOP_MS), ShareState())

    init {
        viewModelScope.launch { session.restore() }
    }

    /** Creates the task, then [onDone] runs. */
    fun save(listHref: String, task: SharedTask, onDone: () -> Unit) {
        viewModelScope.launch {
            repository.create(listHref, task.title)?.let { id ->
                editor.update(id) { it.copy(notes = task.notes, url = task.url) }
            }
            onDone()
        }
    }

    private companion object {
        const val STOP_MS = 5_000L
    }
}
