// SPDX-FileCopyrightText: 2026 UltimateTasks contributors
// SPDX-License-Identifier: GPL-3.0-or-later

package com.alforjadigital.ultimatetasks.ui.drag

import androidx.compose.material3.SnackbarDuration
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.SnackbarResult
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.platform.LocalResources
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.alforjadigital.ultimatetasks.R

/** "Moved to Someday · Undo" after dropping a task on a list. */
@Composable
fun MovedSnackbar(snackbar: SnackbarHostState, viewModel: TaskMoveViewModel = viewModel()) {
    val moved by viewModel.moved.collectAsStateWithLifecycle()
    val resources = LocalResources.current
    LaunchedEffect(moved) {
        val move = moved ?: return@LaunchedEffect
        val result = snackbar.showSnackbar(
            resources.getString(R.string.task_moved, move.to),
            resources.getString(R.string.undo),
            duration = SnackbarDuration.Short
        )
        if (result == SnackbarResult.ActionPerformed) {
            viewModel.undo(move)
        } else {
            viewModel.dismiss(move)
        }
    }
}
