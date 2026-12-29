// SPDX-FileCopyrightText: 2026 UltimateTasks contributors
// SPDX-License-Identifier: GPL-3.0-or-later

package com.alforjadigital.ultimatetasks.ui.home

import androidx.compose.material3.SnackbarHostState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.alforjadigital.ultimatetasks.data.task.HomeData
import com.alforjadigital.ultimatetasks.domain.task.SmartList
import com.alforjadigital.ultimatetasks.domain.task.TaskSource
import com.alforjadigital.ultimatetasks.ui.list.TaskListViewModel
import com.alforjadigital.ultimatetasks.ui.list.UndoSnackbar

/** Apart from the one of the list screen, which shares the store and is beside it in panes. */
private const val TODAY_KEY = "home-today"

/** Feeds [TodayFirstContent] with the Today view, with the same completing and undo. */
@Composable
internal fun TodayFirstRoute(
    home: HomeData?,
    actions: HomeActions,
    snackbar: SnackbarHostState,
    viewModel: TaskListViewModel = viewModel(key = TODAY_KEY)
) {
    LaunchedEffect(viewModel) { viewModel.show(TaskSource.Smart(SmartList.TODAY)) }
    val today by viewModel.state.collectAsStateWithLifecycle()
    UndoSnackbar(today, snackbar, viewModel)
    TodayFirstContent(
        home = home,
        today = today,
        done = home?.progress?.done ?: 0,
        total = home?.progress?.total ?: 0,
        actions = TodayFirstActions(
            onOpen = actions.onOpen,
            onOpenTask = actions.onOpenTask,
            onSetCompleted = viewModel::setCompleted,
            onToggleChildren = viewModel::toggleCollapsed
        )
    )
}
