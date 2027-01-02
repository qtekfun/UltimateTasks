// SPDX-FileCopyrightText: 2026 UltimateTasks contributors
// SPDX-License-Identifier: GPL-3.0-or-later

package com.alforjadigital.ultimatetasks.ui.settings

import androidx.activity.compose.BackHandler
import androidx.annotation.StringRes
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalUriHandler
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.alforjadigital.ultimatetasks.BuildConfig
import com.alforjadigital.ultimatetasks.R
import com.alforjadigital.ultimatetasks.ui.components.ScreenTopBar
import com.alforjadigital.ultimatetasks.ui.components.Segments
import com.alforjadigital.ultimatetasks.ui.theme.screen

/** Settings (RF-14): lists, appearance, reminders and the account; the version at the foot. */
@Composable
fun SettingsScreen(
    accountName: String,
    onLogOut: () -> Unit,
    onBack: () -> Unit,
    onWizard: () -> Unit,
    viewModel: SettingsViewModel = viewModel()
) {
    val settings by viewModel.settings.collectAsStateWithLifecycle()
    val lists by viewModel.taskLists.collectAsStateWithLifecycle()
    var visibleLists by rememberSaveable { mutableStateOf(false) }
    if (visibleLists) {
        BackHandler { visibleLists = false }
        VisibleListsScreen(viewModel) { visibleLists = false }
        return
    }
    Scaffold(
        topBar = { ScreenTopBar(stringResource(R.string.settings), onBack) },
        containerColor = MaterialTheme.colorScheme.screen
    ) { padding ->
        Column(
            Modifier.padding(
                padding
            ).fillMaxSize().verticalScroll(rememberScrollState()).padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            SectionTitle(stringResource(R.string.settings_lists))
            ListsSection(settings, lists, viewModel.repository) { visibleLists = true }
            SectionTitle(stringResource(R.string.settings_appearance))
            AppearanceSection(settings, viewModel.repository)
            SectionTitle(stringResource(R.string.settings_reminders))
            RemindersSection(settings, viewModel, onWizard)
            SectionTitle(stringResource(R.string.settings_backup))
            BackupSection()
            SectionTitle(stringResource(R.string.settings_account))
            AccountSection(accountName, onLogOut)
            val privacy = stringResource(R.string.settings_privacy_url)
            WebLink(R.string.settings_privacy, privacy, Modifier.align(Alignment.CenterHorizontally))
            WebLink(R.string.source_code, SOURCE_URL, Modifier.align(Alignment.CenterHorizontally))
            Text(
                stringResource(R.string.settings_version, BuildConfig.VERSION_NAME),
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.fillMaxWidth(),
                textAlign = TextAlign.Center
            )
        }
    }
}

private const val SOURCE_URL = "https://github.com/alforjadigital/UltimateTasks"

/** A page of the web, in the browser. */
@Composable
private fun WebLink(@StringRes label: Int, url: String, modifier: Modifier = Modifier) {
    val browser = LocalUriHandler.current
    TextButton(
        onClick = {
            try {
                browser.openUri(url)
            } catch (_: IllegalArgumentException) {
                // A phone may have no browser: then there is nothing to open.
            }
        },
        modifier = modifier
    ) { Text(stringResource(label)) }
}

/** Who is signed in, and logging out (with its confirmation). */
@Composable
private fun AccountSection(accountName: String, onLogOut: () -> Unit) {
    var confirm by rememberSaveable { mutableStateOf(false) }
    Segments {
        segment {
            Text(accountName, Modifier.padding(16.dp))
        }
        segment {
            TextButton(onClick = { confirm = true }, modifier = Modifier.padding(8.dp)) {
                Text(stringResource(R.string.logout), color = MaterialTheme.colorScheme.error)
            }
        }
    }
    if (confirm) {
        AlertDialog(
            onDismissRequest = { confirm = false },
            title = { Text(stringResource(R.string.logout_confirm_title)) },
            text = { Text(stringResource(R.string.logout_confirm_text, accountName)) },
            confirmButton = {
                TextButton(onClick = {
                    confirm = false
                    onLogOut()
                }) { Text(stringResource(R.string.logout)) }
            },
            dismissButton = {
                TextButton(onClick = { confirm = false }) { Text(stringResource(R.string.cancel)) }
            }
        )
    }
}

@Composable
fun SectionTitle(text: String) {
    Text(
        text,
        style = MaterialTheme.typography.titleMediumEmphasized,
        color = MaterialTheme.colorScheme.primary,
        modifier = Modifier.padding(start = 16.dp, top = 12.dp).semantics { heading() }
    )
}
