// SPDX-FileCopyrightText: 2026 UltimateTasks contributors
// SPDX-License-Identifier: GPL-3.0-or-later

package com.alforjadigital.ultimatetasks.ui.list

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.filled.KeyboardArrowDown
import androidx.compose.material.icons.filled.KeyboardArrowUp
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.CustomAccessibilityAction
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.customActions
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.stateDescription
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.dp
import com.alforjadigital.ultimatetasks.R
import com.alforjadigital.ultimatetasks.data.local.entity.TaskEntity
import com.alforjadigital.ultimatetasks.domain.task.DueDates
import com.alforjadigital.ultimatetasks.domain.task.TaskRowItem
import com.alforjadigital.ultimatetasks.domain.task.priorityMarks
import com.alforjadigital.ultimatetasks.ui.components.RoundCheckbox
import com.alforjadigital.ultimatetasks.ui.drag.dragsTask
import com.alforjadigital.ultimatetasks.ui.theme.SegmentTokens
import com.alforjadigital.ultimatetasks.ui.theme.expressiveStyle
import com.alforjadigital.ultimatetasks.ui.theme.listTones
import com.alforjadigital.ultimatetasks.ui.theme.segment
import java.time.Instant
import java.time.LocalDate
import java.time.ZoneId

/**
 * A task as in Apple Reminders (RF-03): round checkbox, priority marks and title, two lines of
 * notes, then the due date (red when overdue), repetition, tags and, in smart lists, the list.
 * Subtasks are indented under their parent, which can fold them (RF-07).
 */
@Composable
fun TaskRow(
    row: TaskRowItem,
    color: Color,
    listName: String?,
    actions: TaskRowActions,
    modifier: Modifier = Modifier,
    shape: Shape = SegmentTokens.shape(0, 1),
    collapsed: Boolean = false
) {
    val task = row.task
    val zone = ZoneId.systemDefault()
    val now = Instant.now()
    val due = task.due?.let { DueDates.info(it, task.dueZone, now, zone) }
    Row(
        modifier.fillMaxWidth().padding(horizontal = 16.dp).clip(shape)
            .dragsTask(task, actions.draggable)
            .background(rowColor()).heightIn(min = 60.dp).clickable(
                role = Role.Button,
                onClickLabel = stringResource(R.string.task_open_details),
                onClick = actions.onClick
            ).spokenAsOne(task, actions.onCheckedChange)
            .padding(start = (6 + row.depth * INDENT).dp, top = 6.dp, end = 16.dp, bottom = 6.dp),
        verticalAlignment = Alignment.Top
    ) {
        RoundCheckbox(
            checked = task.completed,
            color = color,
            description = stringResource(
                if (task.completed) R.string.task_mark_open else R.string.task_mark_done,
                task.summary
            ),
            onCheckedChange = actions.onCheckedChange,
            // Done or not is the row's state, and marking it one of its actions.
            modifier = Modifier.clearAndSetSemantics {}
        )
        Column(
            Modifier.weight(1f).padding(top = 12.dp, bottom = 12.dp),
            verticalArrangement = Arrangement.spacedBy(2.dp)
        ) {
            Title(task, color)
            if (task.notes.isNotBlank()) {
                Text(
                    text = task.notes,
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )
            }
            Details(
                task,
                due?.let { dueLabel(it, LocalDate.now(zone)) },
                due?.overdue == true && !task.completed,
                listName
            )
        }
        RowEnd(row, actions, collapsed)
    }
}

/**
 * TalkBack reads the task as one element (SPEC §6): its state, and marking it done or not done
 * as an action, instead of a separate checkbox.
 */
@Composable
private fun Modifier.spokenAsOne(
    task: TaskEntity,
    onCheckedChange: ((Boolean) -> Unit)?
): Modifier {
    val state =
        stringResource(if (task.completed) R.string.task_state_done else R.string.task_state_open)
    val mark = stringResource(
        if (task.completed) R.string.task_mark_open else R.string.task_mark_done,
        task.summary
    )
    return semantics {
        stateDescription = state
        if (onCheckedChange != null) {
            customActions = listOf(
                CustomAccessibilityAction(mark) {
                    onCheckedChange(!task.completed)
                    true
                }
            )
        }
    }
}

/** Priority marks in the list colour, then the title; the marks are spoken as words. */
@Composable
private fun Title(task: TaskEntity, color: Color) {
    val level = when (priorityMarks(task.priority).length) {
        HIGH_MARKS -> R.string.priority_high
        MEDIUM_MARKS -> R.string.priority_medium
        LOW_MARKS -> R.string.priority_low
        else -> null
    }
    val spoken = level?.let {
        stringResource(R.string.task_priority_spoken, stringResource(it), task.summary)
    }
    val accent = listTones(color).accent
    Text(
        modifier = if (spoken ==
            null
        ) {
            Modifier
        } else {
            Modifier.semantics { contentDescription = spoken }
        },
        text = buildAnnotatedString {
            val marks = priorityMarks(task.priority)
            if (marks.isNotEmpty()) {
                withStyle(SpanStyle(color = accent, fontWeight = FontWeight.Bold)) {
                    append("$marks ")
                }
            }
            append(task.summary)
        },
        style = MaterialTheme.typography.bodyLarge,
        fontWeight = FontWeight.Medium,
        textDecoration = TextDecoration.LineThrough.takeIf { task.completed },
        color = textColor(task.completed)
    )
}

@Composable
private fun Details(task: TaskEntity, due: String?, overdue: Boolean, listName: String?) {
    val parts = listOfNotNull(listName) + task.tags.map { "#$it" }
    if (due == null && task.recurrence == null && parts.isEmpty()) return
    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(6.dp)
    ) {
        due?.let {
            // The red colour alone says nothing to TalkBack.
            val spoken = if (overdue) stringResource(R.string.task_overdue_on, it) else it
            Text(
                text = it,
                modifier = Modifier.semantics { contentDescription = spoken },
                style = MaterialTheme.typography.bodySmall,
                color = if (overdue) {
                    MaterialTheme.colorScheme.error
                } else {
                    textColor(
                        completed = true
                    )
                }
            )
        }
        if (task.recurrence != null) {
            Icon(
                Icons.Default.Refresh,
                contentDescription = stringResource(R.string.task_repeats),
                modifier = Modifier.size(14.dp),
                tint = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
        if (parts.isNotEmpty()) {
            Text(
                text = parts.joinToString("  "),
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

@Composable
private fun textColor(completed: Boolean): Color {
    val colors = MaterialTheme.colorScheme
    return if (completed) colors.onSurfaceVariant else colors.onSurface
}

/** Folds or unfolds the subtasks of a parent (RF-07). */
@Composable
private fun FoldButton(collapsed: Boolean, count: Int, onClick: () -> Unit) {
    IconButton(onClick = onClick) {
        val icon = when {
            collapsed -> Icons.AutoMirrored.Filled.KeyboardArrowRight
            else -> Icons.Default.KeyboardArrowDown
        }
        val label = if (collapsed) R.plurals.subtasks_show else R.plurals.subtasks_hide
        Icon(icon, pluralStringResource(label, count, count))
    }
}

/** Move buttons in Reorder mode, otherwise the fold button of a parent. */
@Composable
private fun RowEnd(row: TaskRowItem, actions: TaskRowActions, collapsed: Boolean) {
    val move = actions.onMove
    if (move != null) {
        MoveButtons(row.task.summary, move)
    } else {
        actions.onToggleChildren?.let { FoldButton(collapsed, row.children, it) }
    }
}

/** Up and down, to change the manual order (RF-03). */
@Composable
private fun MoveButtons(name: String, onMove: (Int) -> Unit) {
    IconButton(onClick = {
        onMove(-1)
    }) { Icon(Icons.Default.KeyboardArrowUp, stringResource(R.string.move_up, name)) }
    IconButton(onClick = {
        onMove(1)
    }) { Icon(Icons.Default.KeyboardArrowDown, stringResource(R.string.move_down, name)) }
}

private const val HIGH_MARKS = 3
private const val MEDIUM_MARKS = 2
private const val LOW_MARKS = 1

/** Indent of a subtask, in dp (RF-07). */
private const val INDENT = 32

/** Expressive leaves the rows bare on the screen, under the tinted title. */
@Composable
private fun rowColor(): Color =
    if (expressiveStyle) Color.Transparent else MaterialTheme.colorScheme.segment
