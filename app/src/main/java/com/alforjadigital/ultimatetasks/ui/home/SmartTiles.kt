// SPDX-FileCopyrightText: 2026 UltimateTasks contributors
// SPDX-License-Identifier: GPL-3.0-or-later

package com.alforjadigital.ultimatetasks.ui.home

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.List
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.DateRange
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.role
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.alforjadigital.ultimatetasks.data.local.model.SmartCounts
import com.alforjadigital.ultimatetasks.domain.task.SmartList
import com.alforjadigital.ultimatetasks.domain.task.TaskSource
import com.alforjadigital.ultimatetasks.ui.list.smartColor
import com.alforjadigital.ultimatetasks.ui.list.smartName
import com.alforjadigital.ultimatetasks.ui.theme.SegmentTokens
import com.alforjadigital.ultimatetasks.ui.theme.listTones
import java.time.LocalDate

/** The corner of each tile that faces the outside of the grid is the big one. */
private fun tileShape(topStart: Dp, topEnd: Dp, bottomStart: Dp, bottomEnd: Dp) =
    RoundedCornerShape(topStart, topEnd, bottomEnd, bottomStart)

private val BIG = 32.dp
private val SMALL = 10.dp

@Composable
fun SmartGrid(counts: SmartCounts, onOpen: (TaskSource) -> Unit) {
    val fontScale = LocalDensity.current.fontScale
    BoxWithConstraints {
        when (smartColumns(maxWidth.value, fontScale)) {
            1 -> SmartRows(counts, onOpen)
            2 -> SmartSquare(counts, onOpen)
            else -> SmartLine(counts, onOpen)
        }
    }
}

@Composable
private fun SmartSquare(counts: SmartCounts, onOpen: (TaskSource) -> Unit) {
    val half = Modifier.fillMaxHeight()
    Column(verticalArrangement = Arrangement.spacedBy(TILE_GAP)) {
        // Tiles side by side keep the same height when one label wraps.
        Row(
            Modifier.height(IntrinsicSize.Min),
            horizontalArrangement = Arrangement.spacedBy(TILE_GAP)
        ) {
            val start = tileShape(BIG, SMALL, SMALL, SMALL)
            val end = tileShape(SMALL, BIG, SMALL, SMALL)
            SmartTile(SmartList.TODAY, counts.today, start, onOpen, half.weight(1f))
            SmartTile(SmartList.SCHEDULED, counts.scheduled, end, onOpen, half.weight(1f))
        }
        Row(
            Modifier.height(IntrinsicSize.Min),
            horizontalArrangement = Arrangement.spacedBy(TILE_GAP)
        ) {
            val start = tileShape(SMALL, SMALL, BIG, SMALL)
            val end = tileShape(SMALL, SMALL, SMALL, BIG)
            SmartTile(SmartList.ALL, counts.all, start, onOpen, half.weight(1f))
            SmartTile(SmartList.COMPLETED, null, end, onOpen, half.weight(1f))
        }
    }
}

/** The four side by side. */
@Composable
private fun SmartLine(counts: SmartCounts, onOpen: (TaskSource) -> Unit) {
    val tile = Modifier.fillMaxHeight()
    val middle = RoundedCornerShape(SMALL)
    Row(
        Modifier.height(IntrinsicSize.Min),
        horizontalArrangement = Arrangement.spacedBy(TILE_GAP)
    ) {
        val start = tileShape(BIG, SMALL, BIG, SMALL)
        val end = tileShape(SMALL, BIG, SMALL, BIG)
        SmartTile(SmartList.TODAY, counts.today, start, onOpen, tile.weight(1f))
        SmartTile(SmartList.SCHEDULED, counts.scheduled, middle, onOpen, tile.weight(1f))
        SmartTile(SmartList.ALL, counts.all, middle, onOpen, tile.weight(1f))
        SmartTile(SmartList.COMPLETED, null, end, onOpen, tile.weight(1f))
    }
}

/** One view per row, for a narrow sidebar or a large font. */
@Composable
private fun SmartRows(counts: SmartCounts, onOpen: (TaskSource) -> Unit) {
    val rows = listOf(
        SmartList.TODAY to counts.today,
        SmartList.SCHEDULED to counts.scheduled,
        SmartList.ALL to counts.all,
        SmartList.COMPLETED to null
    )
    Column(verticalArrangement = Arrangement.spacedBy(SegmentTokens.gap)) {
        rows.forEachIndexed { index, (kind, count) ->
            SmartRow(kind, count, SegmentTokens.shape(index, rows.size), onOpen)
        }
    }
}

private val TILE_GAP = 6.dp

/** Today stands out in full color; the others are tonal. */
@Composable
private fun SmartTile(
    kind: SmartList,
    count: Int?,
    shape: Shape,
    onOpen: (TaskSource) -> Unit,
    modifier: Modifier
) {
    SmartSurface(kind, shape, onOpen, modifier.heightIn(min = 112.dp)) {
        Column(
            Modifier.padding(16.dp),
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            Row(
                Modifier.fillMaxWidth().heightIn(min = 44.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                SmartTileIcon(kind)
                count?.let {
                    Text("$it", style = MaterialTheme.typography.displaySmallEmphasized)
                }
            }
            Text(
                stringResource(smartName(kind)),
                style = MaterialTheme.typography.titleMediumEmphasized
            )
        }
    }
}

@Composable
private fun SmartRow(kind: SmartList, count: Int?, shape: Shape, onOpen: (TaskSource) -> Unit) {
    SmartSurface(kind, shape, onOpen, Modifier.fillMaxWidth()) {
        Row(
            Modifier.heightIn(min = 64.dp).padding(horizontal = 14.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            SmartTileIcon(kind)
            Text(
                stringResource(smartName(kind)),
                style = MaterialTheme.typography.titleMediumEmphasized,
                modifier = Modifier.weight(1f)
            )
            count?.let { Text("$it", style = MaterialTheme.typography.titleLargeEmphasized) }
        }
    }
}

/** The colored, clickable surface of a view; outlined when the sidebar shows it. */
@Composable
private fun SmartSurface(
    kind: SmartList,
    shape: Shape,
    onOpen: (TaskSource) -> Unit,
    modifier: Modifier,
    content: @Composable () -> Unit
) {
    val tones = listTones(smartColor(kind))
    val main = kind == SmartList.TODAY
    val source = TaskSource.Smart(kind)
    Surface(
        onClick = { onOpen(source) },
        shape = shape,
        color = if (main) tones.accent else tones.container,
        contentColor = if (main) tones.onAccent else tones.onContainer,
        border = sidebarBorder(source, tones.onContainer),
        modifier = modifier.semantics { role = Role.Button }.markedInSidebar(source),
        content = content
    )
}

@Composable
private fun SmartTileIcon(kind: SmartList) {
    val tones = listTones(smartColor(kind))
    if (kind == SmartList.TODAY) {
        SmartIcon(kind, tones.onAccent, tones.accent)
    } else {
        SmartIcon(kind, tones.accent, tones.onAccent)
    }
}

/** Today shows the day of the month, like Apple's calendar icon. */
@Composable
private fun SmartIcon(kind: SmartList, background: Color, content: Color) {
    Box(
        Modifier.size(40.dp).background(background, CircleShape),
        contentAlignment = Alignment.Center
    ) {
        val icon: ImageVector? = when (kind) {
            SmartList.TODAY -> null
            SmartList.SCHEDULED -> Icons.Default.DateRange
            SmartList.ALL -> Icons.AutoMirrored.Filled.List
            SmartList.COMPLETED -> Icons.Default.Check
        }
        if (icon == null) {
            Text(
                "${LocalDate.now().dayOfMonth}",
                color = content,
                style = MaterialTheme.typography.titleMediumEmphasized
            )
        } else {
            Icon(
                icon,
                contentDescription = null,
                tint = content,
                modifier = Modifier.size(22.dp)
            )
        }
    }
}
