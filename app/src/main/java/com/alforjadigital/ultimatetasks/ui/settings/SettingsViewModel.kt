// SPDX-FileCopyrightText: 2026 UltimateTasks contributors
// SPDX-License-Identifier: GPL-3.0-or-later

package com.alforjadigital.ultimatetasks.ui.settings

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.alforjadigital.ultimatetasks.data.local.entity.TaskListEntity
import com.alforjadigital.ultimatetasks.data.settings.AppSettings
import com.alforjadigital.ultimatetasks.data.settings.SettingFlag
import com.alforjadigital.ultimatetasks.data.settings.SettingsRepository
import com.alforjadigital.ultimatetasks.data.task.ListRepository
import com.alforjadigital.ultimatetasks.data.task.TaskRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

@HiltViewModel
class SettingsViewModel @Inject constructor(
    /** Settings are set straight on the repository: each is one call, nothing to compute. */
    val repository: SettingsRepository,
    tasks: TaskRepository,
    private val lists: ListRepository
) : ViewModel() {
    val settings: StateFlow<AppSettings> =
        repository.settings.stateIn(
            viewModelScope,
            SharingStarted.WhileSubscribed(STOP_MS),
            AppSettings()
        )

    val taskLists: StateFlow<List<TaskListEntity>> =
        tasks.observeLists().stateIn(
            viewModelScope,
            SharingStarted.WhileSubscribed(STOP_MS),
            emptyList()
        )

    fun setVisible(href: String, visible: Boolean) {
        viewModelScope.launch { lists.setVisible(href, visible) }
    }

    fun setAlarmClock(on: Boolean) = repository.setFlag(SettingFlag.ALARM_CLOCK, on)

    fun setRobustMode(on: Boolean) = repository.setFlag(SettingFlag.ROBUST_MODE, on)

    fun setAllDayHour(hour: Int) = repository.setAllDayHour(hour)

    fun setMissedWindowHours(hours: Int) = repository.setMissedWindowHours(hours)

    private companion object {
        const val STOP_MS = 5_000L
    }
}
