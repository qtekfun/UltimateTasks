// SPDX-FileCopyrightText: 2026 UltimateTasks contributors
// SPDX-License-Identifier: GPL-3.0-or-later

package com.alforjadigital.ultimatetasks.ui.home

import android.text.format.DateFormat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import androidx.compose.material3.LinearWavyProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import com.alforjadigital.ultimatetasks.R
import java.time.LocalDate
import java.time.format.DateTimeFormatter

/** "Today", the date and how the day goes. While [loading] nothing is said about progress. */
@Composable
internal fun TodayHeader(loading: Boolean, done: Int, total: Int, modifier: Modifier = Modifier) {
    Column(modifier, verticalArrangement = Arrangement.spacedBy(4.dp)) {
        Text(
            stringResource(R.string.smart_today),
            style = MaterialTheme.typography.displaySmallEmphasized,
            modifier = Modifier.padding(start = 4.dp).semantics { heading() }
        )
        Text(
            longDate(LocalDate.now()),
            style = MaterialTheme.typography.titleMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.padding(start = 4.dp, bottom = 8.dp)
        )
        if (!loading) DayProgressCard(done, total)
    }
}

/** "Thursday, 24 December", in the order of the user's language. */
@Composable
private fun longDate(date: LocalDate): String {
    val locale = LocalConfiguration.current.locales[0]
    val pattern = DateFormat.getBestDateTimePattern(locale, "EEEEdMMMM")
    return DateTimeFormatter.ofPattern(pattern, locale).format(date)
        .replaceFirstChar { it.titlecase(locale) }
}

/** The count and a wavy bar, read as one; with nothing to do, only a sentence. */
@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
private fun DayProgressCard(done: Int, total: Int) {
    val colors = MaterialTheme.colorScheme
    Surface(
        shape = MaterialTheme.shapes.large,
        color = colors.primaryContainer,
        contentColor = colors.onPrimaryContainer,
        modifier = Modifier.fillMaxWidth().semantics(mergeDescendants = true) {}
    ) {
        Column(Modifier.padding(20.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
            if (total <= 0) {
                Text(
                    stringResource(R.string.today_nothing),
                    style = MaterialTheme.typography.titleMediumEmphasized
                )
                return@Column
            }
            Text(
                pluralStringResource(R.plurals.today_progress, total, done, total),
                style = MaterialTheme.typography.titleMediumEmphasized
            )
            val progress by animateFloatAsState(
                (done.toFloat() / total).coerceIn(0f, 1f),
                MaterialTheme.motionScheme.defaultEffectsSpec(),
                label = "day"
            )
            LinearWavyProgressIndicator(
                progress = { progress },
                modifier = Modifier.fillMaxWidth(),
                color = colors.primary,
                trackColor = colors.surface
            )
            if (done >= total) {
                Text(
                    stringResource(R.string.today_all_done),
                    style = MaterialTheme.typography.bodyMedium
                )
            }
        }
    }
}
