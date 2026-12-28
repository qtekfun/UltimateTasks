// SPDX-FileCopyrightText: 2026 UltimateTasks contributors
// SPDX-License-Identifier: GPL-3.0-or-later

package com.alforjadigital.ultimatetasks.ui.list

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import com.alforjadigital.ultimatetasks.R
import com.alforjadigital.ultimatetasks.ui.components.CookieBadge
import com.alforjadigital.ultimatetasks.ui.theme.expressiveStyle
import com.alforjadigital.ultimatetasks.ui.theme.listTones

/** The big title of a list and how many tasks are [left] in it; null: nothing to count. */
@Composable
fun ListTitle(title: String, left: Int?, color: Color) {
    if (expressiveStyle) TintedTitle(title, left, color) else PlainTitle(title, left, color)
}

/** Serene: the title in a neutral color (requested), the count in the color of the list. */
@Composable
private fun PlainTitle(title: String, left: Int?, color: Color) {
    Column(Modifier.padding(start = 20.dp, top = 12.dp, end = 20.dp, bottom = 20.dp)) {
        Text(
            text = title,
            style = MaterialTheme.typography.displaySmallEmphasized,
            modifier = Modifier.semantics { heading() }
        )
        left?.let {
            Text(
                pluralStringResource(R.plurals.tasks_left, it, it),
                style = MaterialTheme.typography.titleMedium,
                color = listTones(color).accent
            )
        }
    }
}

/** Expressive: a block in the color of the list that continues the top bar. */
@Composable
private fun TintedTitle(title: String, left: Int?, color: Color) {
    val tones = listTones(color)
    Surface(
        color = tones.container,
        contentColor = tones.onContainer,
        shape = RoundedCornerShape(bottomStart = 40.dp, bottomEnd = 40.dp),
        modifier = Modifier.padding(bottom = 16.dp)
    ) {
        Row(
            Modifier.fillMaxWidth().padding(
                start = 20.dp,
                top = 24.dp,
                end = 20.dp,
                bottom = 20.dp
            ),
            verticalAlignment = Alignment.Bottom,
            horizontalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            Text(
                text = title,
                style = MaterialTheme.typography.displaySmallEmphasized,
                modifier = Modifier.weight(1f).semantics { heading() }
            )
            left?.let {
                val spoken = pluralStringResource(R.plurals.tasks_left, it, it)
                CookieBadge(
                    88.dp,
                    tones.accent,
                    Modifier.clearAndSetSemantics { contentDescription = spoken }
                ) {
                    Text(
                        "$it",
                        color = tones.onAccent,
                        style = MaterialTheme.typography.headlineMediumEmphasized
                    )
                }
            }
        }
    }
}
