// SPDX-FileCopyrightText: 2026 UltimateTasks contributors
// SPDX-License-Identifier: GPL-3.0-or-later

package com.alforjadigital.ultimatetasks.ui.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.runtime.key
import androidx.compose.ui.Modifier
import com.alforjadigital.ultimatetasks.ui.theme.SegmentTokens
import com.alforjadigital.ultimatetasks.ui.theme.segment

/** A group of rows as separate rounded segments, the grouped lists of Material 3 Expressive. */
@Composable
fun Segments(modifier: Modifier = Modifier, content: SegmentsScope.() -> Unit) {
    val rows = SegmentsScope().apply(content).rows
    Column(modifier, verticalArrangement = Arrangement.spacedBy(SegmentTokens.gap)) {
        rows.forEachIndexed { index, (key, row) ->
            key(key) {
                Surface(
                    shape = SegmentTokens.shape(index, rows.size),
                    color = MaterialTheme.colorScheme.segment
                ) {
                    Column(Modifier.fillMaxWidth(), content = row)
                }
            }
        }
    }
}

/** A single segment, for one block of content. */
@Composable
fun SegmentCard(content: @Composable ColumnScope.() -> Unit) = Segments {
    segment(content = content)
}
