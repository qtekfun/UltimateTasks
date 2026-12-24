// SPDX-FileCopyrightText: 2026 UltimateTasks contributors
// SPDX-License-Identifier: GPL-3.0-or-later

package com.qtekfun.ultimatetasks.ui.detail

import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilledTonalIconButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SheetValue
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.compose.LifecycleEventEffect
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.qtekfun.ultimatetasks.R
import com.qtekfun.ultimatetasks.ui.components.ScreenTopBar
import com.qtekfun.ultimatetasks.ui.theme.screen

/** Every field of a task, saved as it is edited (RF-05), as a pane beside the list (RF-15). */
@Composable
fun TaskDetailScreen(
    taskId: Long,
    onBack: () -> Unit,
    viewModel: TaskDetailViewModel = viewModel()
) {
    val state = shownTask(taskId, viewModel, onBack)
    Scaffold(
        topBar = {
            ScreenTopBar(
                stringResource(R.string.detail_title),
                onBack = {
                    viewModel.flush()
                    onBack()
                }
            ) { DeleteButton(state, viewModel) }
        },
        containerColor = MaterialTheme.colorScheme.screen
    ) { padding ->
        TaskFields(state, viewModel, Modifier.padding(padding).fillMaxSize())
    }
}

/** The same fields in a sheet over the list, on phones (RF-16). */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TaskDetailSheet(
    taskId: Long,
    onDismiss: () -> Unit,
    viewModel: TaskDetailViewModel = viewModel()
) {
    val state = shownTask(taskId, viewModel, onDismiss)
    ModalBottomSheet(
        onDismissRequest = {
            viewModel.flush()
            onDismiss()
        },
        sheetState = rememberBottomSheetState(
            initialValue = SheetValue.Hidden,
            enabledValues = setOf(SheetValue.Hidden, SheetValue.Expanded)
        ),
        containerColor = MaterialTheme.colorScheme.screen
    ) {
        Row(
            Modifier.fillMaxWidth().padding(start = 24.dp, end = 8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                stringResource(R.string.detail_title),
                style = MaterialTheme.typography.titleLargeEmphasized,
                modifier = Modifier.weight(1f).semantics { heading() }
            )
            DeleteButton(state, viewModel)
        }
        TaskFields(state, viewModel, Modifier.fillMaxWidth())
    }
}

/** Loads [taskId], saves when the app is left and calls [onGone] if the task is deleted. */
@Composable
private fun shownTask(
    taskId: Long,
    viewModel: TaskDetailViewModel,
    onGone: () -> Unit
): TaskDetailState {
    LaunchedEffect(taskId) { viewModel.show(taskId) }
    LifecycleEventEffect(Lifecycle.Event.ON_STOP) { viewModel.flush() }
    val state by viewModel.state.collectAsStateWithLifecycle()
    // Deleted here or elsewhere: nothing left to show.
    LaunchedEffect(state.loaded, state.task) { if (state.loaded && state.task == null) onGone() }
    return state
}

@Composable
private fun TaskFields(state: TaskDetailState, viewModel: TaskDetailViewModel, modifier: Modifier) {
    val task = state.task ?: return
    val focusManager = LocalFocusManager.current
    // A tap on an empty spot ends typing; a half-typed subtask is then kept.
    Column(
        modifier.pointerInput(Unit) { detectTapGestures { focusManager.clearFocus() } }
            .verticalScroll(rememberScrollState()).padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        ConflictCards(task, viewModel)
        TextSection(task, state.editable, viewModel)
        DateSection(task, state.editable, viewModel)
        DetailsSection(task, state.editable, viewModel)
        SubtasksSection(task, state, viewModel)
        ListSection(state, viewModel)
    }
}

/** Deletes the task, after asking; nothing on tasks that cannot be edited. */
@Composable
private fun DeleteButton(state: TaskDetailState, viewModel: TaskDetailViewModel) {
    if (!state.editable) return
    var confirm by rememberSaveable { mutableStateOf(false) }
    FilledTonalIconButton(
        onClick = { confirm = true },
        modifier = Modifier.padding(horizontal = 8.dp),
        colors = IconButtonDefaults.filledTonalIconButtonColors(
            containerColor = MaterialTheme.colorScheme.errorContainer,
            contentColor = MaterialTheme.colorScheme.onErrorContainer
        )
    ) { Icon(Icons.Default.Delete, stringResource(R.string.delete_task)) }
    if (confirm) {
        DeleteDialog(
            onConfirm = {
                confirm = false
                viewModel.actions.delete()
            },
            onDismiss = { confirm = false }
        )
    }
}

@Composable
private fun DeleteDialog(onConfirm: () -> Unit, onDismiss: () -> Unit) {
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(stringResource(R.string.delete_task_confirm)) },
        confirmButton = {
            TextButton(onClick = onConfirm) { Text(stringResource(R.string.delete_task)) }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text(stringResource(R.string.cancel)) }
        }
    )
}
