// SPDX-FileCopyrightText: 2026 UltimateTasks contributors
// SPDX-License-Identifier: GPL-3.0-or-later

package com.alforjadigital.ultimatetasks.ui.settings

import android.widget.Toast
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.selection.toggleable
import androidx.compose.foundation.text.input.TextFieldState
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Checkbox
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedSecureTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.alforjadigital.ultimatetasks.R
import com.alforjadigital.ultimatetasks.ui.components.SegmentCard

/** Shortest password accepted to seal sessions in a backup. */
private const val MIN_PASSWORD = 8

/** Settings → Backup: export to a file and restore from one (T23). */
@Composable
fun BackupSection(viewModel: BackupViewModel = viewModel()) {
    var exporting by remember { mutableStateOf(false) }
    var password by remember { mutableStateOf<CharArray?>(null) }
    val create =
        rememberLauncherForActivityResult(
            ActivityResultContracts.CreateDocument("application/json")
        ) { uri ->
            uri?.let { viewModel.export(it, password) }
            password = null
        }
    val fileName = stringResource(R.string.backup_file_name)
    SegmentCard {
        FlowRow(Modifier.padding(8.dp)) {
            TextButton(onClick = {
                exporting = true
            }) { Text(stringResource(R.string.backup_export)) }
            RestoreBackupButton(viewModel)
        }
    }
    if (exporting) {
        ExportDialog(
            onExport = { secret ->
                password = secret
                exporting = false
                create.launch(fileName)
            },
            onDismiss = { exporting = false }
        )
    }
}

/** "Restore a backup", also offered on the login screen of a new phone. */
@Composable
fun RestoreBackupButton(viewModel: BackupViewModel = viewModel()) {
    val context = LocalContext.current
    val waiting by viewModel.needsPassword.collectAsStateWithLifecycle()
    val open = rememberLauncherForActivityResult(ActivityResultContracts.OpenDocument()) { uri ->
        uri?.let(viewModel::startRestore)
    }
    LaunchedEffect(viewModel) {
        viewModel.messages.collect { Toast.makeText(context, it, Toast.LENGTH_LONG).show() }
    }
    TextButton(onClick = { open.launch(arrayOf("application/json", "*/*")) }) {
        Text(stringResource(R.string.backup_restore))
    }
    if (waiting != null) {
        PasswordDialog(
            onConfirm = viewModel::finishRestore,
            onSkip = { viewModel.finishRestore(null) },
            onDismiss = viewModel::cancelRestore
        )
    }
}

@Composable
private fun ExportDialog(onExport: (password: CharArray?) -> Unit, onDismiss: () -> Unit) {
    var withSessions by remember { mutableStateOf(false) }
    // Not saved with the screen: a password must not end up in the saved state.
    val first = remember { TextFieldState() }
    val second = remember { TextFieldState() }
    val valid = !withSessions ||
        (first.text.length >= MIN_PASSWORD && first.text.contentEquals(second.text))
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(stringResource(R.string.backup_export)) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Row(
                    Modifier.toggleable(withSessions, role = Role.Checkbox) { withSessions = it },
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Checkbox(checked = withSessions, onCheckedChange = null)
                    Text(
                        stringResource(R.string.backup_include_sessions),
                        Modifier.padding(start = 8.dp)
                    )
                }
                if (withSessions) {
                    Text(
                        stringResource(R.string.backup_sessions_warning),
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.error
                    )
                    PasswordField(first, R.string.backup_password)
                    PasswordField(second, R.string.backup_password_repeat)
                }
            }
        },
        confirmButton = {
            TextButton(onClick = {
                onExport(if (withSessions) first.chars() else null)
            }, enabled = valid) {
                Text(stringResource(R.string.backup_export))
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text(stringResource(R.string.cancel)) }
        }
    )
}

@Composable
private fun PasswordDialog(
    onConfirm: (CharArray) -> Unit,
    onSkip: () -> Unit,
    onDismiss: () -> Unit
) {
    val password = remember { TextFieldState() }
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(stringResource(R.string.backup_restore_password_title)) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(stringResource(R.string.backup_restore_password_text))
                PasswordField(password, R.string.backup_password)
            }
        },
        confirmButton = {
            TextButton(onClick = {
                onConfirm(password.chars())
            }, enabled = password.text.isNotEmpty()) {
                Text(stringResource(R.string.backup_restore))
            }
        },
        dismissButton = {
            TextButton(onClick = onSkip) { Text(stringResource(R.string.backup_skip_sessions)) }
        }
    )
}

@Composable
private fun PasswordField(state: TextFieldState, label: Int) {
    OutlinedSecureTextField(state = state, label = { Text(stringResource(label)) })
}

private fun TextFieldState.chars() = CharArray(text.length) { text[it] }
