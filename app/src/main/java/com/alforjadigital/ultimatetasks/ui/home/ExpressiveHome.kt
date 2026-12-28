// SPDX-FileCopyrightText: 2026 UltimateTasks contributors
// SPDX-License-Identifier: GPL-3.0-or-later

package com.alforjadigital.ultimatetasks.ui.home

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.role
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.alforjadigital.ultimatetasks.R
import com.alforjadigital.ultimatetasks.data.local.model.SmartCounts
import com.alforjadigital.ultimatetasks.data.task.ListSummary
import com.alforjadigital.ultimatetasks.domain.task.SmartList
import com.alforjadigital.ultimatetasks.domain.task.TaskSource
import com.alforjadigital.ultimatetasks.ui.components.cookieShape
import com.alforjadigital.ultimatetasks.ui.drag.dropsInto
import com.alforjadigital.ultimatetasks.ui.list.smartColor
import com.alforjadigital.ultimatetasks.ui.list.smartName
import com.alforjadigital.ultimatetasks.ui.theme.ListColors
import com.alforjadigital.ultimatetasks.ui.theme.listTones

/** Text stops fitting in the shapes past this font scale, so plain rows take over. */
private const val MAX_FONT_SCALE = 1.3f

/** Whether the shapes of the Expressive home fit the user's font size. */
@Composable
fun shapesFit(): Boolean = LocalDensity.current.fontScale <= MAX_FONT_SCALE

private val shapes = mapOf(
    SmartList.TODAY to cookieShape(lobes = 12, depth = 0.05f),
    SmartList.SCHEDULED to cookieShape(lobes = 4, depth = 0.09f, turned = true),
    SmartList.ALL to cookieShape(lobes = 6, depth = 0.07f),
    SmartList.COMPLETED to cookieShape(lobes = 8, depth = 0.06f)
)

/** Narrower than this, as in a slim sidebar, labels would not fit in the shapes. */
private val MIN_GRID_WIDTH = 290.dp

/** Room for the names of two lists side by side. */
private val MIN_BLOCKS_WIDTH = 320.dp

/** The smart lists of the Expressive style: one shape each, with its count (RF-16). */
@Composable
fun ShapeGrid(counts: SmartCounts, onOpen: (TaskSource) -> Unit) {
    BoxWithConstraints {
        val columns = smartColumns(maxWidth.value, LocalDensity.current.fontScale)
        if (maxWidth < MIN_GRID_WIDTH) {
            SmartGrid(counts, onOpen)
        } else {
            Shapes(counts, columns.coerceAtLeast(2), onOpen)
        }
    }
}

@Composable
private fun Shapes(counts: SmartCounts, columns: Int, onOpen: (TaskSource) -> Unit) {
    val tiles = listOf(
        SmartList.TODAY to counts.today,
        SmartList.SCHEDULED to counts.scheduled,
        SmartList.ALL to counts.all,
        SmartList.COMPLETED to null
    )
    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        tiles.chunked(columns).forEach { row ->
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                row.forEach { (kind, count) -> ShapeTile(kind, count, onOpen, Modifier.weight(1f)) }
            }
        }
    }
}

@Composable
private fun ShapeTile(
    kind: SmartList,
    count: Int?,
    onOpen: (TaskSource) -> Unit,
    modifier: Modifier
) {
    val tones = listTones(smartColor(kind))
    val main = kind == SmartList.TODAY
    val source = TaskSource.Smart(kind)
    Surface(
        onClick = { onOpen(source) },
        shape = shapes.getValue(kind),
        color = if (main) tones.accent else tones.container,
        contentColor = if (main) tones.onAccent else tones.onContainer,
        border = sidebarBorder(source, tones.onContainer),
        modifier = modifier.aspectRatio(1f).semantics { role = Role.Button }
            .markedInSidebar(source)
    ) {
        Column(
            verticalArrangement = Arrangement.Center,
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            if (count == null) {
                Icon(Icons.Default.Check, contentDescription = null, Modifier.size(44.dp))
            } else {
                Text("$count", style = MaterialTheme.typography.displaySmallEmphasized)
            }
            Text(
                stringResource(smartName(kind)),
                style = MaterialTheme.typography.titleMediumEmphasized,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier.padding(horizontal = 24.dp)
            )
        }
    }
}

/** The user's lists as blocks of their color, two to a row if they fit, in alternating shapes. */
@Composable
fun ListBlocks(lists: List<ListSummary>, onOpen: (TaskSource) -> Unit) {
    BoxWithConstraints {
        ListBlocks(lists, if (maxWidth < MIN_BLOCKS_WIDTH) 1 else 2, onOpen)
    }
}

@Composable
private fun ListBlocks(lists: List<ListSummary>, columns: Int, onOpen: (TaskSource) -> Unit) {
    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        lists.chunked(columns).forEachIndexed { row, pair ->
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                pair.forEachIndexed { column, summary ->
                    val shape = if ((row + column) % 2 == 0) {
                        CircleShape
                    } else {
                        MaterialTheme.shapes.medium
                    }
                    ListBlock(summary, shape, Modifier.weight(1f)) {
                        onOpen(TaskSource.List(summary.list.href))
                    }
                }
                if (pair.size < columns) Spacer(Modifier.weight(1f))
            }
        }
    }
}

@Composable
private fun ListBlock(summary: ListSummary, shape: Shape, modifier: Modifier, onClick: () -> Unit) {
    val tones = listTones(ListColors.of(summary.list.color))
    val source = TaskSource.List(summary.list.href)
    Surface(
        onClick = onClick,
        shape = shape,
        color = tones.container,
        contentColor = tones.onContainer,
        border = sidebarBorder(source, tones.onContainer),
        modifier = modifier.dropsInto(summary.list, shape).semantics { role = Role.Button }
            .markedInSidebar(source)
    ) {
        Row(
            Modifier.fillMaxWidth().heightIn(min = 64.dp).padding(horizontal = 20.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Text(
                summary.list.name,
                style = MaterialTheme.typography.titleMediumEmphasized,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier.weight(1f)
            )
            if (!summary.list.writable) {
                Icon(
                    Icons.Default.Lock,
                    contentDescription = stringResource(R.string.read_only_list),
                    modifier = Modifier.size(16.dp)
                )
            }
            Text("${summary.open}", style = MaterialTheme.typography.titleLargeEmphasized)
        }
    }
}
