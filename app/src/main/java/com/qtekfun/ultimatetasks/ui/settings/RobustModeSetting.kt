// SPDX-FileCopyrightText: 2026 UltimateTasks contributors
// SPDX-License-Identifier: GPL-3.0-or-later

package com.qtekfun.ultimatetasks.ui.settings

import android.os.Build
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.compose.LifecycleEventEffect
import com.qtekfun.ultimatetasks.R
import com.qtekfun.ultimatetasks.domain.reminders.PhoneMaker
import com.qtekfun.ultimatetasks.notify.KeepAliveIcon

/**
 * The robust mode switch (RF-10): a fixed notification keeps the app alive. Recommended on the
 * makers that kill apps in the background.
 */
@Composable
fun RobustModeSetting(on: Boolean, onChange: (Boolean) -> Unit) {
    val hint = stringResource(R.string.robust_mode_hint)
    val recommended = PhoneMaker.of(Build.MANUFACTURER) != PhoneMaker.OTHER
    SwitchSetting(
        stringResource(R.string.robust_mode),
        if (recommended) hint + "\n" + stringResource(R.string.robust_mode_recommended) else hint,
        on,
        onChange
    )
    RobustIconSetting(on)
}

/** Offered while the phone still shows the icon of the fixed notification. */
@Composable
private fun RobustIconSetting(on: Boolean) {
    val context = LocalContext.current
    // It changes in the system settings: read it again when coming back.
    var refresh by remember { mutableIntStateOf(0) }
    LifecycleEventEffect(Lifecycle.Event.ON_RESUME) { refresh++ }
    val hidden = remember(on, refresh) { KeepAliveIcon.isHidden(context) }
    if (!on || hidden) return
    Column(Modifier.padding(horizontal = 16.dp, vertical = 8.dp)) {
        Text(
            stringResource(R.string.robust_icon_hint),
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
        TextButton(onClick = { KeepAliveIcon.openSettings(context) }) {
            Text(stringResource(R.string.robust_icon))
        }
    }
}
