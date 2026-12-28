// SPDX-FileCopyrightText: 2026 UltimateTasks contributors
// SPDX-License-Identifier: GPL-3.0-or-later

package com.alforjadigital.ultimatetasks.ui.quickadd

import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Close
import androidx.compose.material3.FilledIconButton
import androidx.compose.material3.Icon
import androidx.compose.material3.InputChip
import androidx.compose.material3.InputChipDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextField
import androidx.compose.material3.TextFieldDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.TextRange
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.text.input.TextFieldValue
import androidx.compose.ui.unit.dp
import com.alforjadigital.ultimatetasks.R
import com.alforjadigital.ultimatetasks.data.local.entity.TaskListEntity
import com.alforjadigital.ultimatetasks.domain.quickadd.QuickPart
import com.alforjadigital.ultimatetasks.domain.quickadd.QuickTask
import com.alforjadigital.ultimatetasks.domain.task.DueDates
import com.alforjadigital.ultimatetasks.domain.task.priorityMarks
import com.alforjadigital.ultimatetasks.ui.detail.Choice
import com.alforjadigital.ultimatetasks.ui.detail.repeatLabel
import com.alforjadigital.ultimatetasks.ui.list.dueLabel
import java.time.Instant
import java.time.LocalDate
import java.time.ZoneId

/** The line, what was understood from it and the list it goes to, right above the keyboard. */
@Composable
fun QuickAddSheet(
    line: String,
    task: QuickTask,
    lists: List<TaskListEntity>,
    default: TaskListEntity,
    actions: QuickAddActions
) {
    var picked by rememberSaveable { mutableStateOf<String?>(null) }
    val list = lists.firstOrNull { it.href == picked } ?: default
    Box(Modifier.fillMaxSize(), contentAlignment = Alignment.BottomCenter) {
        // A tap outside closes it, but never loses something typed.
        Box(
            Modifier.fillMaxSize().clickable(
                remember { MutableInteractionSource() },
                indication = null,
                onClickLabel = stringResource(R.string.cancel)
            ) { if (line.isBlank()) actions.onClose() }
        )
        Surface(
            Modifier.safeDrawingPadding().padding(12.dp).widthIn(max = 600.dp).fillMaxWidth(),
            shape = MaterialTheme.shapes.large,
            color = MaterialTheme.colorScheme.surfaceContainerHigh
        ) {
            Column(Modifier.padding(16.dp)) {
                LineField(line, actions.onLine) { actions.onSave(list.href) }
                Parts(task, actions.onIgnore)
                Choice(list.name, lists, { it.name }) { picked = it.href }
            }
        }
    }
}

@Composable
private fun LineField(line: String, onLine: (String) -> Unit, onSave: () -> Unit) {
    val focus = remember { FocusRequester() }
    // Starts at the end of a text that came selected from another app.
    var field by remember { mutableStateOf(TextFieldValue(line, TextRange(line.length))) }
    LaunchedEffect(Unit) { focus.requestFocus() }
    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        TextField(
            value = field,
            onValueChange = {
                field = it
                onLine(it.text)
            },
            placeholder = { Text(stringResource(R.string.quick_add_hint)) },
            singleLine = true,
            shape = CircleShape,
            keyboardOptions = KeyboardOptions(
                capitalization = KeyboardCapitalization.Sentences,
                imeAction = ImeAction.Done
            ),
            keyboardActions = KeyboardActions(onDone = { onSave() }),
            colors = TextFieldDefaults.colors(
                focusedIndicatorColor = Color.Transparent,
                unfocusedIndicatorColor = Color.Transparent
            ),
            modifier = Modifier.weight(1f).focusRequester(focus)
        )
        FilledIconButton(
            onClick = onSave,
            enabled = line.isNotBlank(),
            shape = MaterialTheme.shapes.large,
            modifier = Modifier.size(56.dp)
        ) { Icon(Icons.Default.Add, stringResource(R.string.add_task)) }
    }
}

/** A chip for each thing understood; tapping it puts the words back in the title. */
@Composable
private fun Parts(task: QuickTask, onIgnore: (QuickPart) -> Unit) {
    val due = task.due?.let { DueDates.info(it, null, Instant.now(), ZoneId.systemDefault()) }
    FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        if (due != null) Part(dueLabel(due, LocalDate.now())) { onIgnore(QuickPart.DATE) }
        if (task.recurrence != null) {
            Part(repeatLabel(task.recurrence)) { onIgnore(QuickPart.REPEAT) }
        }
        if (task.priority != 0) {
            Part(priorityMarks(task.priority)) { onIgnore(QuickPart.PRIORITY) }
        }
        if (task.tags.isNotEmpty()) {
            Part(task.tags.joinToString(" ") { "#$it" }) { onIgnore(QuickPart.TAGS) }
        }
    }
}

@Composable
private fun Part(label: String, onIgnore: () -> Unit) {
    InputChip(
        selected = true,
        onClick = onIgnore,
        label = { Text(label) },
        trailingIcon = {
            Icon(
                Icons.Default.Close,
                stringResource(R.string.quick_add_ignore, label),
                Modifier.size(InputChipDefaults.IconSize)
            )
        }
    )
}
