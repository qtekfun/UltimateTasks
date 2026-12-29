// SPDX-FileCopyrightText: 2026 UltimateTasks contributors
// SPDX-License-Identifier: GPL-3.0-or-later

package com.alforjadigital.ultimatetasks.ui.home

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Check
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.role
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.alforjadigital.ultimatetasks.data.local.model.SmartCounts
import com.alforjadigital.ultimatetasks.domain.task.SmartList
import com.alforjadigital.ultimatetasks.domain.task.TaskSource
import com.alforjadigital.ultimatetasks.ui.list.smartName
import com.alforjadigital.ultimatetasks.ui.theme.SegmentTokens
import com.alforjadigital.ultimatetasks.ui.theme.segment

/** Scheduled, All and Completed in one row; they wrap when large fonts leave no room. */
@Composable
internal fun SmartShortcuts(
    counts: SmartCounts,
    onOpen: (TaskSource) -> Unit,
    modifier: Modifier = Modifier
) {
    val items = listOf(
        SmartList.SCHEDULED to counts.scheduled,
        SmartList.ALL to counts.all,
        SmartList.COMPLETED to null
    )
    FlowRow(
        modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(SegmentTokens.gap),
        verticalArrangement = Arrangement.spacedBy(SegmentTokens.gap)
    ) {
        items.forEachIndexed { index, (kind, count) ->
            // The row's outer corners are big, as in the other segmented groups.
            val start = if (index == 0) SegmentTokens.outer else SegmentTokens.inner
            val end = if (index == items.lastIndex) SegmentTokens.outer else SegmentTokens.inner
            Shortcut(
                kind,
                count,
                RoundedCornerShape(start, end, end, start),
                { onOpen(TaskSource.Smart(kind)) },
                Modifier.weight(1f)
            )
        }
    }
}

/** The count, or a tick for Completed, over the name. */
@Composable
private fun Shortcut(
    kind: SmartList,
    count: Int?,
    shape: RoundedCornerShape,
    onClick: () -> Unit,
    modifier: Modifier
) {
    Surface(
        onClick = onClick,
        shape = shape,
        color = MaterialTheme.colorScheme.segment,
        border = sidebarBorder(TaskSource.Smart(kind), MaterialTheme.colorScheme.primary),
        modifier = modifier.heightIn(min = 72.dp).semantics { role = Role.Button }
            .markedInSidebar(TaskSource.Smart(kind))
    ) {
        Column(
            Modifier.padding(horizontal = 8.dp, vertical = 12.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            if (count == null) {
                Icon(Icons.Default.Check, contentDescription = null, Modifier.size(28.dp))
            } else {
                Text("$count", style = MaterialTheme.typography.titleLargeEmphasized)
            }
            Text(
                stringResource(smartName(kind)),
                style = MaterialTheme.typography.labelLarge,
                textAlign = TextAlign.Center
            )
        }
    }
}
