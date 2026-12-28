// SPDX-FileCopyrightText: 2026 UltimateTasks contributors
// SPDX-License-Identifier: GPL-3.0-or-later

package com.alforjadigital.ultimatetasks.ui.list

import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.MoreVert
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarDuration
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.SnackbarResult
import androidx.compose.material3.Text
import androidx.compose.material3.pulltorefresh.PullToRefreshBox
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.alforjadigital.ultimatetasks.R
import com.alforjadigital.ultimatetasks.domain.task.GroupKey
import com.alforjadigital.ultimatetasks.domain.task.SmartList
import com.alforjadigital.ultimatetasks.domain.task.Subtasks
import com.alforjadigital.ultimatetasks.domain.task.TaskSource
import com.alforjadigital.ultimatetasks.ui.components.BarButton
import com.alforjadigital.ultimatetasks.ui.components.ScreenTopBar
import com.alforjadigital.ultimatetasks.ui.lists.ListMenuItems
import com.alforjadigital.ultimatetasks.ui.lists.ListMessages
import com.alforjadigital.ultimatetasks.ui.lists.ListsViewModel
import com.alforjadigital.ultimatetasks.ui.theme.ListColors
import com.alforjadigital.ultimatetasks.ui.theme.SegmentTokens
import com.alforjadigital.ultimatetasks.ui.theme.expressiveStyle
import com.alforjadigital.ultimatetasks.ui.theme.listTones
import com.alforjadigital.ultimatetasks.ui.theme.screen

/** One list, or a smart list, as in Apple Reminders (RF-03, RF-04). */
@Composable
fun TaskListScreen(
    source: TaskSource,
    onBack: () -> Unit,
    onOpenTask: (Long) -> Unit,
    startAdding: Boolean = false,
    onAddingStarted: () -> Unit = {},
    showBack: Boolean = true,
    viewModel: TaskListViewModel = viewModel(),
    lists: ListsViewModel = viewModel()
) {
    LaunchedEffect(source) { viewModel.show(source) }
    val state by viewModel.state.collectAsStateWithLifecycle()
    val syncing by viewModel.syncing.collectAsStateWithLifecycle()
    val snackbar = remember { SnackbarHostState() }
    val color = colorOf(source, state.list?.color)
    UndoSnackbar(state, snackbar, viewModel)
    ListMessages(lists, snackbar)
    Scaffold(
        topBar = {
            val barColor = if (expressiveStyle) {
                listTones(color).container
            } else {
                MaterialTheme.colorScheme.screen
            }
            ScreenTopBar(title = "", onBack = onBack.takeIf { showBack }, color = barColor) {
                ListMenu(state, source, viewModel::toggleShowCompleted) { menu ->
                    SortMenuItems(
                        viewModel.ordering,
                        writable = state.list?.writable == true,
                        closeMenu = menu
                    )
                    state.list?.let { list ->
                        val open = state.tasks.count { !it.completed }
                        ListMenuItems(list, open, lists, menu, onBack)
                    }
                }
            }
        },
        snackbarHost = { SnackbarHost(snackbar) },
        bottomBar = {
            if (source is TaskSource.List &&
                state.list?.writable == true
            ) {
                // Each list has its own: text left in one is added to it, not to the next.
                key(source) {
                    NewTaskBar(
                        color,
                        startAdding,
                        onFocused = onAddingStarted,
                        onAdd = viewModel::add,
                        onAddAndOpen = { viewModel.add(it, onOpenTask) }
                    )
                }
            }
        },
        containerColor = MaterialTheme.colorScheme.screen
    ) { padding ->
        PullToRefreshBox(
            isRefreshing = syncing,
            onRefresh = viewModel::refresh,
            modifier = Modifier.padding(padding).fillMaxSize()
        ) {
            TaskListContent(state, source, viewModel, onOpenTask)
        }
    }
}

/** "Completed · Undo" after checking a task (RF-04). */
@Composable
fun UndoSnackbar(state: TaskListState, snackbar: SnackbarHostState, viewModel: TaskListViewModel) {
    val completedText = stringResource(R.string.task_completed)
    val undoText = stringResource(R.string.undo)
    LaunchedEffect(state.lastCompleted) {
        if (state.lastCompleted != null) {
            val result = snackbar.showSnackbar(
                completedText,
                undoText,
                duration = SnackbarDuration.Short
            )
            if (result ==
                SnackbarResult.ActionPerformed
            ) {
                viewModel.undo()
            } else {
                viewModel.dismissUndo()
            }
        }
    }
}

@Composable
private fun TaskListContent(
    state: TaskListState,
    source: TaskSource,
    viewModel: TaskListViewModel,
    onOpenTask: (Long) -> Unit
) {
    val color = colorOf(source, state.list?.color)
    val reordering by viewModel.ordering.reordering.collectAsStateWithLifecycle()
    val focusManager = LocalFocusManager.current
    // A tap on an empty spot ends typing; the new row then keeps its text.
    LazyColumn(
        Modifier.fillMaxSize().pointerInput(Unit) {
            detectTapGestures { focusManager.clearFocus() }
        },
        contentPadding = PaddingValues(bottom = 16.dp)
    ) {
        item {
            val counted = source != TaskSource.Smart(SmartList.COMPLETED) && state.source == source
            val left = state.tasks.count { !it.completed }.takeIf { counted }
            ListTitle(titleOf(source, state.list?.name), left, color)
        }
        state.groups.forEach { group ->
            if (group.key != GroupKey.None) {
                item(key = "header:${group.key}") { GroupHeader(group.key, state) }
            }
            val rows = Subtasks.arrange(group.tasks, state.collapsed)
            val topLevel = rows.filter { it.depth == 0 }.map { it.task }
            itemsIndexed(rows, key = { _, row -> row.task.id }) { index, row ->
                val task = row.task
                val list = state.lists[task.listHref]
                TaskRow(
                    row = row,
                    color = if (source is TaskSource.List) color else ListColors.of(list?.color),
                    // Grouped by list, the list name is already the header.
                    listName = list?.name.takeIf {
                        source !is TaskSource.List &&
                            group.key !is GroupKey.InList
                    },
                    actions = TaskRowActions(
                        onCheckedChange = checkAction(task, list, viewModel::setCompleted),
                        onClick = { onOpenTask(task.id) },
                        onToggleChildren = { viewModel.toggleCollapsed(task.uid) }.takeIf {
                            row.children >
                                0
                        },
                        onMove = { step: Int ->
                            viewModel.ordering.move(topLevel, topLevel.indexOf(task), step)
                        }
                            .takeIf { reordering && row.depth == 0 },
                        draggable = canLeave(task, list)
                    ),
                    modifier = Modifier.animateItem().padding(bottom = SegmentTokens.gap),
                    shape = SegmentTokens.shape(index, rows.size),
                    collapsed = task.uid in state.collapsed
                )
            }
        }
        if (state.tasks.isEmpty()) item { EmptyTasks() }
    }
}

@Composable
private fun ListMenu(
    state: TaskListState,
    source: TaskSource,
    onToggle: () -> Unit,
    listItems: @Composable (closeMenu: () -> Unit) -> Unit
) {
    if (source == TaskSource.Smart(SmartList.COMPLETED)) return
    var open by remember { mutableStateOf(false) }
    BarButton(Icons.Default.MoreVert, stringResource(R.string.more_options)) { open = true }
    DropdownMenu(expanded = open, onDismissRequest = { open = false }) {
        DropdownMenuItem(
            text = {
                val label = when {
                    state.showCompleted -> R.string.hide_completed
                    else -> R.string.show_completed
                }
                Text(stringResource(label))
            },
            onClick = {
                open = false
                onToggle()
            }
        )
        if (source is TaskSource.List) {
            listItems { open = false }
        }
    }
}

@Composable
private fun EmptyTasks() {
    Box(Modifier.fillMaxWidth().padding(48.dp), contentAlignment = Alignment.Center) {
        Text(stringResource(R.string.no_tasks), color = MaterialTheme.colorScheme.onSurfaceVariant)
    }
}
