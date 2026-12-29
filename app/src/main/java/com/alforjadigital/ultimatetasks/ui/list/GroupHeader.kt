// SPDX-FileCopyrightText: 2026 UltimateTasks contributors
// SPDX-License-Identifier: GPL-3.0-or-later

package com.alforjadigital.ultimatetasks.ui.list

import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import com.alforjadigital.ultimatetasks.R
import com.alforjadigital.ultimatetasks.domain.task.GroupKey
import com.alforjadigital.ultimatetasks.ui.theme.ListColors
import com.alforjadigital.ultimatetasks.ui.theme.listTones
import java.time.LocalDate
import java.time.format.DateTimeFormatter
import java.time.format.FormatStyle

/** "Overdue", "Today", "Tue, 6 Oct" or a list name in its color (T16). */
@Composable
fun GroupHeader(key: GroupKey, state: TaskListState) {
    val (text, color) = when (key) {
        GroupKey.None -> "" to Color.Unspecified

        GroupKey.Overdue -> stringResource(R.string.group_overdue) to
            MaterialTheme.colorScheme.error

        is GroupKey.Day -> dayTitle(key.date) to Color.Unspecified

        is GroupKey.InList -> state.lists[key.href]?.let {
            it.name to listTones(ListColors.of(it.color)).accent
        }
            ?: ("" to Color.Unspecified)
    }
    Text(
        text,
        style = MaterialTheme.typography.titleMediumEmphasized,
        color = color,
        modifier = Modifier.fillMaxWidth().padding(
            start = 32.dp,
            top = 20.dp,
            bottom = 8.dp
        ).semantics {
            heading()
        }
    )
}

@Composable
private fun dayTitle(date: LocalDate): String {
    val today = LocalDate.now()
    return when (date) {
        today -> stringResource(R.string.due_today)
        today.plusDays(1) -> stringResource(R.string.due_tomorrow)
        else -> DateTimeFormatter.ofLocalizedDate(FormatStyle.FULL).format(date)
    }
}
