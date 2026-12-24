// SPDX-FileCopyrightText: 2026 UltimateTasks contributors
// SPDX-License-Identifier: GPL-3.0-or-later

package com.qtekfun.ultimatetasks.ui.home

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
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
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.role
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.qtekfun.ultimatetasks.data.local.model.SmartCounts
import com.qtekfun.ultimatetasks.domain.task.SmartList
import com.qtekfun.ultimatetasks.domain.task.TaskSource
import com.qtekfun.ultimatetasks.ui.list.smartColor
import com.qtekfun.ultimatetasks.ui.list.smartName
import com.qtekfun.ultimatetasks.ui.theme.listTones
import java.time.LocalDate

/** The corner of each tile that faces the outside of the grid is the big one. */
private fun tileShape(topStart: Dp, topEnd: Dp, bottomStart: Dp, bottomEnd: Dp) =
    RoundedCornerShape(topStart, topEnd, bottomEnd, bottomStart)

private val BIG = 32.dp
private val SMALL = 10.dp

@Composable
fun SmartGrid(counts: SmartCounts, onOpen: (TaskSource) -> Unit) {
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
    val tones = listTones(smartColor(kind))
    val main = kind == SmartList.TODAY
    Surface(
        onClick = { onOpen(TaskSource.Smart(kind)) },
        shape = shape,
        color = if (main) tones.accent else tones.container,
        contentColor = if (main) tones.onAccent else tones.onContainer,
        modifier = modifier.heightIn(min = 112.dp).semantics { role = Role.Button }
    ) {
        Column(
            Modifier.padding(16.dp),
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            Row(
                Modifier.fillMaxWidth().heightIn(min = 44.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                if (main) {
                    SmartIcon(kind, tones.onAccent, tones.accent)
                } else {
                    SmartIcon(kind, tones.accent, tones.onAccent)
                }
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
