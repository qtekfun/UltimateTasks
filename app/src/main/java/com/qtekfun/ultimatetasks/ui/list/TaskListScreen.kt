// SPDX-FileCopyrightText: 2026 UltimateTasks contributors
// SPDX-License-Identifier: GPL-3.0-or-later

package com.qtekfun.ultimatetasks.ui.list

import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.RowScope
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
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.qtekfun.ultimatetasks.R
import com.qtekfun.ultimatetasks.domain.recurrence.RepeatingTasks
import com.qtekfun.ultimatetasks.domain.task.GroupKey
import com.qtekfun.ultimatetasks.domain.task.SmartList
import com.qtekfun.ultimatetasks.domain.task.Subtasks
import com.qtekfun.ultimatetasks.domain.task.TaskSource
import com.qtekfun.ultimatetasks.ui.components.BarButton
import com.qtekfun.ultimatetasks.ui.components.ScreenTopBar
import com.qtekfun.ultimatetasks.ui.lists.ListMenuItems
import com.qtekfun.ultimatetasks.ui.lists.ListMessages
import com.qtekfun.ultimatetasks.ui.lists.ListsViewModel
import com.qtekfun.ultimatetasks.ui.theme.ListColors
import com.qtekfun.ultimatetasks.ui.theme.SegmentTokens
import com.qtekfun.ultimatetasks.ui.theme.listTones
import com.qtekfun.ultimatetasks.ui.theme.screen

/** One list, or a smart list, as in Apple Reminders (RF-03, RF-04). */
@Composable
fun TaskListScreen(
    source: TaskSource,
    onBack: () -> Unit,
    onOpenTask: (Long) -> Unit,
    startAdding: Boolean = false,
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
            ScreenTopBar(title = "", onBack = onBack.takeIf { showBack }) {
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
                NewTaskBar(
                    color,
                    startAdding,
                    onAdd = viewModel::add,
                    onAddAndOpen = { viewModel.add(it, onOpenTask) }
                )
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
private fun UndoSnackbar(
    state: TaskListState,
    snackbar: SnackbarHostState,
    viewModel: TaskListViewModel
) {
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
        item { ListTitle(titleOf(source, state.list?.name), source, state, color) }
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
                        // Repeating rules the app cannot follow are left to other clients.
                        onCheckedChange = { done: Boolean -> viewModel.setCompleted(task, done) }
                            .takeIf {
                                list?.writable == true &&
                                    RepeatingTasks.understood(task.recurrence)
                            },
                        onClick = { onOpenTask(task.id) },
                        onToggleChildren = { viewModel.toggleCollapsed(task.uid) }.takeIf {
                            row.children >
                                0
                        },
                        onMove = { step: Int ->
                            viewModel.ordering.move(topLevel, topLevel.indexOf(task), step)
                        }
                            .takeIf { reordering && row.depth == 0 }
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

/** The big title of the list, in a neutral color (requested), and how much is left in it. */
@Composable
private fun ListTitle(title: String, source: TaskSource, state: TaskListState, color: Color) {
    Column(Modifier.padding(start = 20.dp, top = 12.dp, end = 20.dp, bottom = 20.dp)) {
        Text(
            text = title,
            style = MaterialTheme.typography.displaySmallEmphasized,
            modifier = Modifier.semantics { heading() }
        )
        if (source != TaskSource.Smart(SmartList.COMPLETED) && state.source == source) {
            val open = state.tasks.count { !it.completed }
            Text(
                pluralStringResource(R.plurals.tasks_left, open, open),
                style = MaterialTheme.typography.titleMedium,
                color = listTones(color).accent
            )
        }
    }
}
