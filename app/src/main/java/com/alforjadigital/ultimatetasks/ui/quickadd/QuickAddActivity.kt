// SPDX-FileCopyrightText: 2026 UltimateTasks contributors
// SPDX-License-Identifier: GPL-3.0-or-later

package com.alforjadigital.ultimatetasks.ui.quickadd

import android.content.Context
import android.content.Intent
import android.os.Bundle
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.alforjadigital.ultimatetasks.R
import com.alforjadigital.ultimatetasks.domain.task.SharedTask
import com.alforjadigital.ultimatetasks.domain.task.SharedText
import com.alforjadigital.ultimatetasks.ui.theme.ThemeOptions
import com.alforjadigital.ultimatetasks.ui.theme.UltimateTasksTheme
import dagger.hilt.android.AndroidEntryPoint

/**
 * One line over whatever app is open (RF-17), from the tile, the widget, the app icon, the
 * selected text of another app or the assistant gesture.
 */
@AndroidEntryPoint
class QuickAddActivity : ComponentActivity() {
    private val viewModel: QuickAddViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        val selected = selectedText(intent)
        setContent {
            val state by viewModel.state.collectAsStateWithLifecycle()
            val settings = state.settings
            var line by rememberSaveable { mutableStateOf(selected?.title.orEmpty()) }
            LaunchedEffect(line) { viewModel.read(line) }
            val lists = state.lists ?: return@setContent
            val default = lists.default
            LaunchedEffect(default == null) {
                if (default == null) close(R.string.share_sign_in_first)
            }
            if (default == null) return@setContent
            UltimateTasksTheme(
                ThemeOptions(
                    settings.theme,
                    settings.amoled,
                    settings.dynamicColor,
                    settings.style
                )
            ) {
                QuickAddSheet(
                    line = line,
                    task = state.task,
                    lists = lists.all,
                    default = default,
                    actions = QuickAddActions(
                        onLine = { line = it },
                        onIgnore = viewModel::ignore,
                        onClose = ::finish,
                        onSave = { list ->
                            // The line as it is now: the last key may not have been read yet.
                            viewModel.read(line)
                            viewModel.save(list, selected) { added ->
                                close(
                                    if (added) R.string.share_added else R.string.quick_add_failed
                                )
                            }
                        }
                    )
                )
            }
        }
    }

    private fun selectedText(intent: Intent): SharedTask? =
        intent.getCharSequenceExtra(Intent.EXTRA_PROCESS_TEXT)
            ?.let { SharedText.parse(null, it.toString()) }

    private fun close(message: Int) {
        Toast.makeText(this, message, Toast.LENGTH_SHORT).show()
        finish()
    }

    companion object {
        fun intent(context: Context): Intent = Intent(context, QuickAddActivity::class.java)
            .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
    }
}
