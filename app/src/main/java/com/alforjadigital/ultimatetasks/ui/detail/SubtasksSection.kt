// SPDX-FileCopyrightText: 2026 UltimateTasks contributors
// SPDX-License-Identifier: GPL-3.0-or-later

package com.alforjadigital.ultimatetasks.ui.detail

import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.Text
import androidx.compose.material3.TextField
import androidx.compose.material3.TextFieldDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.alforjadigital.ultimatetasks.R
import com.alforjadigital.ultimatetasks.data.local.entity.TaskEntity
import com.alforjadigital.ultimatetasks.ui.components.RoundCheckbox
import com.alforjadigital.ultimatetasks.ui.components.Segments
import com.alforjadigital.ultimatetasks.ui.components.rememberCommitOnLeave
import com.alforjadigital.ultimatetasks.ui.theme.ListColors

/** The subtasks of the task, checkable, and a field to add more (RF-07). */
@Composable
fun SubtasksSection(task: TaskEntity, state: TaskDetailState, viewModel: TaskDetailViewModel) {
    val children by viewModel.children.collectAsStateWithLifecycle()
    val color = ListColors.of(state.list?.color)
    if (children.isEmpty() && !state.editable) return
    Segments {
        segment("title") {
            Text(
                stringResource(R.string.field_subtasks),
                Modifier.padding(horizontal = 20.dp, vertical = 16.dp)
            )
        }
        children.forEach { child ->
            segment(child.id) { SubtaskRow(child, color, state.editable, viewModel) }
        }
        if (state.editable) {
            segment("new") { NewSubtask { viewModel.actions.addSubtask(task, it) } }
        }
    }
}

@Composable
private fun SubtaskRow(
    child: TaskEntity,
    color: Color,
    editable: Boolean,
    viewModel: TaskDetailViewModel
) {
    Row(
        Modifier.heightIn(min = 56.dp).padding(start = 6.dp, end = 16.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        RoundCheckbox(
            checked = child.completed,
            color = color,
            description = stringResource(
                if (child.completed) R.string.task_mark_open else R.string.task_mark_done,
                child.summary
            ),
            onCheckedChange = { done: Boolean ->
                viewModel.actions.setChildCompleted(child, done)
            }.takeIf { editable }
        )
        Text(child.summary, Modifier.weight(1f))
    }
}

@Composable
private fun NewSubtask(onAdd: (String) -> Unit) {
    var text by rememberSaveable { mutableStateOf("") }
    val add = {
        if (text.isNotBlank()) onAdd(text)
        text = ""
    }
    // A tap elsewhere keeps what was typed, as Enter would.
    val onLeave = rememberCommitOnLeave({ text }, add)
    TextField(
        value = text,
        onValueChange = { text = it },
        singleLine = true,
        placeholder = { Text(stringResource(R.string.add_subtask)) },
        keyboardOptions = KeyboardOptions(imeAction = ImeAction.Done),
        keyboardActions = KeyboardActions(onDone = { add() }),
        colors = TextFieldDefaults.colors(
            focusedContainerColor = Color.Transparent,
            unfocusedContainerColor = Color.Transparent,
            focusedIndicatorColor = Color.Transparent,
            unfocusedIndicatorColor = Color.Transparent
        ),
        modifier = Modifier.fillMaxWidth().onFocusChanged(onLeave)
    )
}
