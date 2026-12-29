// SPDX-FileCopyrightText: 2026 UltimateTasks contributors
// SPDX-License-Identifier: GPL-3.0-or-later

package com.alforjadigital.ultimatetasks.ui.detail

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.DatePicker
import androidx.compose.material3.DatePickerDialog
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TimePicker
import androidx.compose.material3.rememberDatePickerState
import androidx.compose.material3.rememberTimePickerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.unit.dp
import com.alforjadigital.ultimatetasks.R
import com.alforjadigital.ultimatetasks.data.local.entity.TaskEntity
import com.alforjadigital.ultimatetasks.domain.recurrence.CustomRepeat
import com.alforjadigital.ultimatetasks.domain.recurrence.RecurrenceRules
import com.alforjadigital.ultimatetasks.domain.task.DueEdits
import com.alforjadigital.ultimatetasks.domain.task.RepeatEdits
import com.alforjadigital.ultimatetasks.ui.components.LabelValue
import com.alforjadigital.ultimatetasks.ui.components.Segments
import java.time.Instant
import java.time.LocalDate
import java.time.LocalTime
import java.time.ZoneId
import java.time.ZoneOffset
import java.time.format.DateTimeFormatter
import java.time.format.FormatStyle

/** Date and Time switches, early reminder and repetition (RF-05, RF-06, RF-10). */
@Composable
fun DateSection(task: TaskEntity, editable: Boolean, viewModel: TaskDetailViewModel) {
    val zone = ZoneId.systemDefault()
    val today = LocalDate.now(zone)
    val date = DueEdits.date(task)
    val time = DueEdits.time(task)
    var pickDate by remember { mutableStateOf(false) }
    var pickTime by remember { mutableStateOf(false) }
    Segments {
        segment {
            SwitchRow(
                label = stringResource(R.string.field_date),
                value = date?.let(DateTimeFormatter.ofLocalizedDate(FormatStyle.FULL)::format),
                checked = date != null,
                enabled = editable,
                onChecked = { on ->
                    if (on) pickDate = true else viewModel.edit { DueEdits.withDate(it, null) }
                }
            )
        }
        segment {
            SwitchRow(
                label = stringResource(R.string.field_time),
                value = time?.let(DateTimeFormatter.ofLocalizedTime(FormatStyle.SHORT)::format),
                checked = time != null,
                enabled = editable,
                onChecked = { on ->
                    if (on) {
                        pickTime = true
                    } else {
                        viewModel.edit { DueEdits.withTime(it, null, today) }
                    }
                }
            )
        }
        if (time != null) {
            segment("zone") {
                ZoneRow(task, editable, zone) { id -> viewModel.edit { DueEdits.withZone(it, id) } }
            }
        }
        segment("reminder") {
            ReminderRow(task.reminderBefore, enabled = editable && date != null) { seconds ->
                viewModel.edit { it.copy(reminderBefore = seconds) }
            }
        }
        segment("repeat") {
            RepeatRow(task, editable, viewModel)
        }
    }
    val close = {
        pickDate = false
        pickTime = false
    }
    if (pickDate) {
        DueDatePicker(date, { day -> viewModel.edit { DueEdits.withDate(it, day) } }, close)
    }
    if (pickTime) {
        DueTimePicker(time, { at -> viewModel.edit { DueEdits.withTime(it, at, today) } }, close)
    }
}

@Composable
private fun SwitchRow(
    label: String,
    value: String?,
    checked: Boolean,
    enabled: Boolean,
    /** Also called with true when the value is tapped, to change it. */
    onChecked: (Boolean) -> Unit
) {
    Row(
        Modifier.fillMaxWidth().heightIn(min = 56.dp).padding(horizontal = 16.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Row(
            Modifier.weight(
                1f
            ).clickable(
                enabled = enabled && value != null,
                role = Role.Button
            ) { onChecked(true) }
        ) {
            if (value == null) {
                Text(label)
            } else {
                LabelValue(
                    label,
                    value,
                    Modifier.padding(end = 12.dp),
                    MaterialTheme.colorScheme.primary
                )
            }
        }
        Switch(checked = checked, onCheckedChange = onChecked, enabled = enabled)
    }
}

@Composable
fun ValueRow(label: String, value: String) {
    Row(
        Modifier.fillMaxWidth().heightIn(min = 56.dp).padding(horizontal = 16.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        LabelValue(label, value)
    }
}

/** None, or 5 min to 1 week before the due date (RF-10). */
@Composable
private fun ReminderRow(seconds: Long?, enabled: Boolean, onPick: (Long?) -> Unit) {
    var open by remember { mutableStateOf(false) }
    Row(
        Modifier.fillMaxWidth().heightIn(
            min = 56.dp
        ).clickable(enabled = enabled, role = Role.DropdownList) {
            open =
                true
        }
            .padding(horizontal = 16.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        LabelValue(stringResource(R.string.field_early_reminder), reminderLabel(seconds))
        DropdownMenu(expanded = open, onDismissRequest = { open = false }) {
            (listOf<Long?>(null) + EARLY_REMINDERS).forEach { option ->
                DropdownMenuItem(
                    text = { Text(reminderLabel(option)) },
                    onClick = {
                        open = false
                        onPick(option)
                    }
                )
            }
        }
    }
}

private const val MINUTE = 60L
private const val HOUR = 60 * MINUTE
private const val DAY = 24 * HOUR
private const val WEEK = 7 * DAY
private const val FIVE_MINUTES = 5 * MINUTE
private const val QUARTER_HOUR = 15 * MINUTE
private const val HALF_HOUR = 30 * MINUTE
private val EARLY_REMINDERS = listOf(FIVE_MINUTES, QUARTER_HOUR, HALF_HOUR, HOUR, DAY, WEEK)

@Composable
private fun reminderLabel(seconds: Long?): String {
    val (plural, unit) = when {
        seconds == null -> return stringResource(R.string.none)
        seconds % WEEK == 0L -> R.plurals.weeks_before to WEEK
        seconds % DAY == 0L -> R.plurals.days_before to DAY
        seconds % HOUR == 0L -> R.plurals.hours_before to HOUR
        else -> R.plurals.minutes_before to MINUTE
    }
    val count = (seconds / unit).toInt()
    return pluralStringResource(plural, count, count)
}

/** Repeat: the current rule in words; tapping opens the presets and the custom editor (RF-06). */
@Composable
private fun RepeatRow(task: TaskEntity, editable: Boolean, viewModel: TaskDetailViewModel) {
    var menu by remember { mutableStateOf(false) }
    var custom by remember { mutableStateOf(false) }
    val zone = ZoneId.systemDefault()
    val today = LocalDate.now(zone)
    val anchor = DueEdits.date(task) ?: today
    val apply = { rule: String? -> viewModel.edit { RepeatEdits.withRule(it, rule, today) } }
    Row(
        Modifier.fillMaxWidth().heightIn(
            min = 56.dp
        ).clickable(enabled = editable, role = Role.Button) {
            menu =
                true
        }
            .padding(horizontal = 16.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        LabelValue(stringResource(R.string.field_repeat), repeatLabel(task.recurrence))
    }
    if (menu) {
        RepeatDialog(
            current = task.recurrence,
            onPick = {
                menu = false
                apply(it)
            },
            onCustom = {
                menu = false
                custom = true
            },
            onDismiss = { menu = false }
        )
    }
    if (custom) {
        val start = CustomRepeat.from(task.recurrence?.let(RecurrenceRules::parse), anchor)
        CustomRepeatDialog(
            start = start,
            anchor = anchor,
            onSave = {
                custom = false
                apply(RecurrenceRules.format(it.toRule(anchor)))
            },
            onDismiss = { custom = false }
        )
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DueDatePicker(date: LocalDate?, onPick: (LocalDate) -> Unit, onDismiss: () -> Unit) {
    // The picker works in UTC milliseconds at midnight.
    val state = rememberDatePickerState(
        initialSelectedDateMillis = (date ?: LocalDate.now()).atStartOfDay().toInstant(
            ZoneOffset.UTC
        ).toEpochMilli()
    )
    DatePickerDialog(
        onDismissRequest = onDismiss,
        confirmButton = {
            TextButton(onClick = {
                state.selectedDateMillis?.let {
                    onPick(Instant.ofEpochMilli(it).atZone(ZoneOffset.UTC).toLocalDate())
                }
                onDismiss()
            }) { Text(stringResource(R.string.ok)) }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text(stringResource(R.string.cancel)) }
        }
    ) { DatePicker(state) }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun DueTimePicker(time: LocalTime?, onPick: (LocalTime) -> Unit, onDismiss: () -> Unit) {
    val start = time ?: LocalTime.of(DEFAULT_HOUR, 0)
    val state = rememberTimePickerState(start.hour, start.minute)
    AlertDialog(
        onDismissRequest = onDismiss,
        text = { TimePicker(state) },
        confirmButton = {
            TextButton(onClick = {
                onPick(LocalTime.of(state.hour, state.minute))
                onDismiss()
            }) { Text(stringResource(R.string.ok)) }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text(stringResource(R.string.cancel)) }
        }
    )
}

/** A new time starts at 9:00, as in Apple Reminders. */
private const val DEFAULT_HOUR = 9
