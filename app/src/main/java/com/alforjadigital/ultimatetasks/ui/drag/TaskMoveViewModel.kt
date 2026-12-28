// SPDX-FileCopyrightText: 2026 UltimateTasks contributors
// SPDX-License-Identifier: GPL-3.0-or-later

package com.alforjadigital.ultimatetasks.ui.drag

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.alforjadigital.ultimatetasks.data.local.entity.TaskEntity
import com.alforjadigital.ultimatetasks.data.local.entity.TaskListEntity
import com.alforjadigital.ultimatetasks.data.task.TaskEditor
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

/** Tasks [ids], subtasks included, that just went from the list at [from] to the one named [to]. */
data class MovedTasks(val ids: List<Long>, val from: String, val to: String)

/** Moves tasks dropped on a list, with an undo. */
@HiltViewModel
class TaskMoveViewModel @Inject constructor(private val editor: TaskEditor) : ViewModel() {
    private val mutableMoved = MutableStateFlow<MovedTasks?>(null)

    /** The last move, until it is undone or its message goes away. */
    val moved: StateFlow<MovedTasks?> = mutableMoved.asStateFlow()

    fun move(task: TaskEntity, list: TaskListEntity) {
        viewModelScope.launch {
            val ids = editor.move(task.id, list.href)
            if (ids.isNotEmpty()) mutableMoved.value = MovedTasks(ids, task.listHref, list.name)
        }
    }

    fun undo(move: MovedTasks) {
        dismiss(move)
        viewModelScope.launch { move.ids.forEach { editor.move(it, move.from) } }
    }

    /** Forgets [move], unless another one came after it. */
    fun dismiss(move: MovedTasks) {
        mutableMoved.compareAndSet(move, null)
    }
}
