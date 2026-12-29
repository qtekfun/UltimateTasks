// SPDX-FileCopyrightText: 2026 UltimateTasks contributors
// SPDX-License-Identifier: GPL-3.0-or-later

package com.alforjadigital.ultimatetasks.ui.detail

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.material3.ButtonGroupDefaults
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.InputChip
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextField
import androidx.compose.material3.TextFieldColors
import androidx.compose.material3.TextFieldDefaults
import androidx.compose.material3.ToggleButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.role
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.alforjadigital.ultimatetasks.R
import com.alforjadigital.ultimatetasks.data.local.entity.TaskEntity
import com.alforjadigital.ultimatetasks.ui.components.LabelValue
import com.alforjadigital.ultimatetasks.ui.components.SegmentCard
import com.alforjadigital.ultimatetasks.ui.components.Segments
import com.alforjadigital.ultimatetasks.ui.theme.ListColors
import com.alforjadigital.ultimatetasks.ui.theme.expressiveStyle
import com.alforjadigital.ultimatetasks.ui.theme.listTones

@Composable
private fun plainColors() = TextFieldDefaults.colors(
    focusedContainerColor = Color.Transparent,
    unfocusedContainerColor = Color.Transparent,
    disabledContainerColor = Color.Transparent,
    focusedIndicatorColor = Color.Transparent,
    unfocusedIndicatorColor = Color.Transparent,
    disabledIndicatorColor = Color.Transparent
)

/** Expressive: the title is a big block in the color of the list. */
@Composable
private fun titleColors(listColor: String?): TextFieldColors {
    if (!expressiveStyle) return plainColors()
    val tones = listTones(ListColors.of(listColor))
    return plainColors().copy(
        focusedContainerColor = tones.container,
        unfocusedContainerColor = tones.container,
        disabledContainerColor = tones.container,
        focusedTextColor = tones.onContainer,
        unfocusedTextColor = tones.onContainer,
        disabledTextColor = tones.onContainer,
        cursorColor = tones.onContainer
    )
}

@Composable
private fun titleStyle(): TextStyle = if (expressiveStyle) {
    MaterialTheme.typography.headlineMediumEmphasized
} else {
    MaterialTheme.typography.titleLargeEmphasized
}

/** Title, notes and URL; the text is kept here while typing so the cursor never jumps. */
@Composable
fun TextSection(
    task: TaskEntity,
    editable: Boolean,
    listColor: String?,
    viewModel: TaskDetailViewModel
) {
    var title by rememberSaveable(task.id) { mutableStateOf(task.summary) }
    var notes by rememberSaveable(task.id) { mutableStateOf(task.notes) }
    var url by rememberSaveable(task.id) { mutableStateOf(task.url.orEmpty()) }
    Segments {
        segment {
            TextField(
                value = title,
                onValueChange = {
                    title = it
                    viewModel.setSummary(it)
                },
                enabled = editable,
                placeholder = { Text(stringResource(R.string.field_title)) },
                textStyle = titleStyle(),
                colors = titleColors(listColor),
                modifier = Modifier.fillMaxWidth()
            )
        }
        segment {
            TextField(
                value = notes,
                onValueChange = {
                    notes = it
                    viewModel.setNotes(it)
                },
                enabled = editable,
                placeholder = { Text(stringResource(R.string.field_notes)) },
                colors = plainColors(),
                modifier = Modifier.fillMaxWidth().heightIn(min = 96.dp)
            )
        }
        segment {
            TextField(
                value = url,
                onValueChange = {
                    url = it
                    viewModel.setUrl(it)
                },
                enabled = editable,
                singleLine = true,
                placeholder = { Text(stringResource(R.string.field_url)) },
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Uri),
                colors = plainColors(),
                modifier = Modifier.fillMaxWidth()
            )
        }
    }
}

/** Priority and tags (RF-05). */
@OptIn(ExperimentalLayoutApi::class)
@Composable
fun DetailsSection(task: TaskEntity, editable: Boolean, viewModel: TaskDetailViewModel) {
    Segments {
        segment {
            Text(
                stringResource(R.string.field_priority),
                Modifier.padding(start = 16.dp, top = 12.dp)
            )
            PriorityChoice(priorityGroup(task.priority), editable) { value ->
                viewModel.edit { it.copy(priority = value) }
            }
        }
        segment {
            Text(stringResource(R.string.field_tags), Modifier.padding(start = 16.dp, top = 12.dp))
            FlowRow(
                Modifier.padding(horizontal = 12.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                task.tags.forEach { tag ->
                    InputChip(
                        selected = false,
                        onClick = {
                            if (editable) viewModel.edit { it.copy(tags = it.tags - tag) }
                        },
                        label = { Text("#$tag") },
                        enabled = editable,
                        trailingIcon = {
                            Icon(Icons.Default.Close, stringResource(R.string.remove_tag, tag))
                        }
                    )
                }
            }
            if (editable) {
                NewTag { tag ->
                    viewModel.edit { it.copy(tags = (it.tags + tag).distinct()) }
                }
            }
        }
    }
}

@Composable
private fun NewTag(onAdd: (String) -> Unit) {
    var text by rememberSaveable { mutableStateOf("") }
    TextField(
        value = text,
        onValueChange = { text = it.replace(",", "") },
        singleLine = true,
        placeholder = { Text(stringResource(R.string.add_tag)) },
        keyboardOptions = KeyboardOptions(imeAction = ImeAction.Done),
        keyboardActions = KeyboardActions(onDone = {
            onAdd(text.trim().removePrefix("#"))
            text = ""
        }),
        colors = plainColors(),
        modifier = Modifier.fillMaxWidth()
    )
}

/** Apple's four levels on PRIORITY: none 0, low 9, medium 5, high 1. */
private val PRIORITIES = listOf(
    0 to R.string.priority_none,
    PRIORITY_LOW to R.string.priority_low,
    PRIORITY_MEDIUM to R.string.priority_medium,
    PRIORITY_HIGH to R.string.priority_high
)

private const val PRIORITY_HIGH = 1
private const val PRIORITY_MEDIUM = 5
private const val PRIORITY_LOW = 9

/** Values written by other clients fall into the nearest of the four levels. */
private fun priorityGroup(priority: Int): Int = when (priority) {
    0 -> 0
    in PRIORITY_HIGH until PRIORITY_MEDIUM -> PRIORITY_HIGH
    PRIORITY_MEDIUM -> PRIORITY_MEDIUM
    else -> PRIORITY_LOW
}

/**
 * None, low, medium or high. A connected group; with large fonts the four words do not fit
 * in a row, so they become chips that wrap.
 */
@Composable
private fun PriorityChoice(selected: Int, editable: Boolean, onPick: (Int) -> Unit) {
    if (LocalDensity.current.fontScale > LARGE_FONT) {
        FlowRow(
            Modifier.fillMaxWidth().padding(horizontal = 12.dp).selectableGroup(),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            PRIORITIES.forEach { (value, label) ->
                FilterChip(
                    selected = selected == value,
                    onClick = { onPick(value) },
                    label = { Text(stringResource(label)) },
                    enabled = editable,
                    modifier = Modifier.semantics { role = Role.RadioButton }
                )
            }
        }
    } else {
        Row(
            Modifier.fillMaxWidth().padding(12.dp).selectableGroup(),
            horizontalArrangement = Arrangement.spacedBy(ButtonGroupDefaults.ConnectedSpaceBetween)
        ) {
            PRIORITIES.forEachIndexed { index, (value, label) ->
                ToggleButton(
                    checked = selected == value,
                    onCheckedChange = { onPick(value) },
                    enabled = editable,
                    shapes = when (index) {
                        0 -> ButtonGroupDefaults.connectedLeadingButtonShapes()

                        PRIORITIES.lastIndex ->
                            ButtonGroupDefaults.connectedTrailingButtonShapes()

                        else -> ButtonGroupDefaults.connectedMiddleButtonShapes()
                    },
                    contentPadding = PaddingValues(horizontal = 4.dp),
                    modifier = Modifier.weight(1f).semantics { role = Role.RadioButton }
                ) { Text(stringResource(label), maxLines = 1) }
            }
        }
    }
}

/** Font scale above which the segmented priority no longer fits a phone's width. */
private const val LARGE_FONT = 1.3f

/** The list the task is in; changing it moves the task (RF-05). */
@Composable
fun ListSection(state: TaskDetailState, viewModel: TaskDetailViewModel) {
    var open by remember { mutableStateOf(false) }
    SegmentCard {
        Row(
            Modifier.fillMaxWidth().heightIn(min = 56.dp)
                .clickable(enabled = state.editable, role = Role.DropdownList) { open = true }
                .padding(horizontal = 16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            LabelValue(stringResource(R.string.field_list), state.list?.name.orEmpty())
            DropdownMenu(expanded = open, onDismissRequest = { open = false }) {
                state.lists.forEach { list ->
                    DropdownMenuItem(
                        text = { Text(list.name) },
                        onClick = {
                            open = false
                            viewModel.actions.move(list.href)
                        }
                    )
                }
            }
        }
        if (!state.editable) {
            Text(
                stringResource(R.string.read_only_note),
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.padding(start = 16.dp, end = 16.dp, bottom = 12.dp)
            )
        }
    }
}
