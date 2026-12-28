// SPDX-FileCopyrightText: 2026 UltimateTasks contributors
// SPDX-License-Identifier: GPL-3.0-or-later

package com.alforjadigital.ultimatetasks.ui.quickadd

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.alforjadigital.ultimatetasks.data.settings.AppSettings
import com.alforjadigital.ultimatetasks.data.settings.SettingsRepository
import com.alforjadigital.ultimatetasks.data.task.NewTaskLists
import com.alforjadigital.ultimatetasks.data.task.QuickAdd
import com.alforjadigital.ultimatetasks.data.task.WritableLists
import com.alforjadigital.ultimatetasks.domain.quickadd.QuickPart
import com.alforjadigital.ultimatetasks.domain.quickadd.QuickTask
import com.alforjadigital.ultimatetasks.domain.task.SharedTask
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

/** What was read from the line so far; [lists] is null while loading. */
data class QuickAddState(
    val task: QuickTask = QuickTask(""),
    val lists: NewTaskLists? = null,
    val settings: AppSettings = AppSettings()
)

@HiltViewModel
class QuickAddViewModel @Inject constructor(
    private val quickAdd: QuickAdd,
    writable: WritableLists,
    settings: SettingsRepository
) : ViewModel() {
    private val task = MutableStateFlow(QuickTask(""))
    private val off = mutableSetOf<QuickPart>()
    private var line = ""
    private var saving = false

    val state: StateFlow<QuickAddState> =
        combine(task, writable.lists, settings.settings, ::QuickAddState)
            .stateIn(viewModelScope, SharingStarted.WhileSubscribed(STOP_MS), QuickAddState())

    fun read(text: String) {
        line = text
        if (text.isBlank()) off.clear()
        task.value = quickAdd.parse(text, off)
    }

    /** Leaves [part] in the title: it was not meant as a date, a tag… */
    fun ignore(part: QuickPart) {
        off += part
        read(line)
    }

    /** Adds the task once, even if the button is tapped twice; [onDone] tells if it could. */
    fun save(listHref: String, extra: SharedTask?, onDone: (Boolean) -> Unit) {
        if (saving || task.value.title.isBlank()) return
        saving = true
        viewModelScope.launch {
            val added = quickAdd.add(task.value, listHref, extra)
            saving = false
            onDone(added)
        }
    }

    private companion object {
        const val STOP_MS = 5_000L
    }
}
