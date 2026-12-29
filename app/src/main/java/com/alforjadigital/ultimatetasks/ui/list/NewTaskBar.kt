// SPDX-FileCopyrightText: 2026 UltimateTasks contributors
// SPDX-License-Identifier: GPL-3.0-or-later

package com.alforjadigital.ultimatetasks.ui.list

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.WindowInsetsSides
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.only
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material3.FilledIconButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextField
import androidx.compose.material3.TextFieldDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.unit.dp
import com.alforjadigital.ultimatetasks.R
import com.alforjadigital.ultimatetasks.ui.components.rememberCommitOnLeave
import com.alforjadigital.ultimatetasks.ui.theme.listTones

/**
 * The field at the foot of a list, always there to add a task (RF-16). Enter adds it and opens
 * its detail to fill in the rest; the button adds it and stays, to type several in a row;
 * tapping elsewhere keeps what was typed.
 */
@Composable
fun NewTaskBar(
    color: Color,
    /** Asks for the keyboard; [onFocused] tells it was done, so it is not asked again. */
    focused: Boolean,
    onFocused: () -> Unit,
    onAdd: (String) -> Unit,
    onAddAndOpen: (String) -> Unit
) {
    val tones = listTones(color)
    var text by rememberSaveable { mutableStateOf("") }
    val focus = remember { FocusRequester() }
    LaunchedEffect(focused) {
        if (focused) {
            focus.requestFocus()
            onFocused()
        }
    }
    val send = { action: (String) -> Unit ->
        val title = text
        text = ""
        if (title.isNotBlank()) action(title)
    }
    val onLeave = rememberCommitOnLeave({ text }) { send(onAdd) }
    Row(
        Modifier.fillMaxWidth().windowInsetsPadding(barInsets()).padding(16.dp, 8.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        TextField(
            value = text,
            onValueChange = { text = it },
            placeholder = { Text(stringResource(R.string.new_task)) },
            singleLine = true,
            shape = CircleShape,
            keyboardOptions = KeyboardOptions(imeAction = ImeAction.Next),
            keyboardActions = KeyboardActions(onNext = { send(onAddAndOpen) }),
            colors = TextFieldDefaults.colors(
                focusedContainerColor = tones.container,
                unfocusedContainerColor = tones.container,
                focusedTextColor = tones.onContainer,
                unfocusedTextColor = tones.onContainer,
                focusedPlaceholderColor = tones.onContainer,
                unfocusedPlaceholderColor = tones.onContainer,
                cursorColor = tones.onContainer,
                focusedIndicatorColor = Color.Transparent,
                unfocusedIndicatorColor = Color.Transparent
            ),
            modifier = Modifier.weight(1f).focusRequester(focus).onFocusChanged(onLeave)
        )
        FilledIconButton(
            onClick = { if (text.isBlank()) focus.requestFocus() else send(onAdd) },
            shape = MaterialTheme.shapes.large,
            colors = IconButtonDefaults.filledIconButtonColors(
                containerColor = tones.accent,
                contentColor = tones.onAccent
            ),
            modifier = Modifier.size(56.dp)
        ) { Icon(Icons.Default.Add, stringResource(R.string.add_task)) }
    }
}

/** Clear of the navigation bar, the cutout and the keyboard. */
@Composable
private fun barInsets() =
    WindowInsets.safeDrawing.only(WindowInsetsSides.Bottom + WindowInsetsSides.Horizontal)
