// SPDX-FileCopyrightText: 2026 UltimateTasks contributors
// SPDX-License-Identifier: GPL-3.0-or-later

package com.alforjadigital.ultimatetasks.ui.settings

import android.os.Build
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.compose.LifecycleEventEffect
import com.alforjadigital.ultimatetasks.R
import com.alforjadigital.ultimatetasks.data.settings.AppSettings
import com.alforjadigital.ultimatetasks.domain.reminders.PhoneMaker
import com.alforjadigital.ultimatetasks.ui.components.Segments
import com.alforjadigital.ultimatetasks.ui.detail.Choice
import java.time.LocalTime
import java.time.format.DateTimeFormatter
import java.time.format.FormatStyle

/**
 * Everything that makes reminders arrive (RF-10, T02b): notifications allowed, the battery
 * exemption, the aggressive alarm-clock mode, the hour of all-day tasks and a test.
 */
@Composable
fun RemindersSection(settings: AppSettings, viewModel: SettingsViewModel, onWizard: () -> Unit) {
    val context = LocalContext.current
    // Permissions change outside the app: read them again whenever it comes back.
    var refresh by remember { mutableIntStateOf(0) }
    LifecycleEventEffect(Lifecycle.Event.ON_RESUME) { refresh++ }
    val notifications = remember(refresh) { ReminderPermissions.notificationsAllowed(context) }
    val exempt = remember(refresh) { ReminderPermissions.batteryExempt(context) }
    val unused = remember(refresh) { ReminderPermissions.unusedAppsExempt(context) }
    val askNotifications = rememberNotificationRequest { refresh++ }
    Segments {
        segment {
            StatusRow(
                stringResource(R.string.settings_notifications),
                notifications,
                askNotifications
            )
        }
        segment {
            StatusRow(stringResource(R.string.settings_battery), exempt) {
                ReminderPermissions.askBatteryExemption(context)
            }
        }
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) {
            segment { UnusedAppsRow(unused) }
        }
        segment {
            SwitchSetting(
                stringResource(R.string.settings_alarm_mode),
                stringResource(R.string.settings_alarm_mode_hint),
                settings.alarmClock,
                viewModel::setAlarmClock
            )
        }
        segment {
            RobustModeSetting(settings.robustMode, viewModel::setRobustMode)
        }
        segment { AllDayHour(settings, viewModel) }
        segment { MissedWindow(settings, viewModel) }
        val maker = PhoneMaker.of(Build.MANUFACTURER)
        if (maker != PhoneMaker.OTHER) {
            segment { MakerAdvice(maker) }
        }
        segment {
            TextButton(onClick = onWizard, modifier = Modifier.padding(horizontal = 8.dp)) {
                Text(stringResource(R.string.settings_wizard))
            }
        }
        segment {
            TestReminderButton(Modifier.padding(16.dp))
        }
    }
}

/** When all-day tasks remind. */
@Composable
private fun AllDayHour(settings: AppSettings, viewModel: SettingsViewModel) {
    Row(
        Modifier.fillMaxWidth().heightIn(min = 56.dp).padding(start = 16.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(stringResource(R.string.settings_all_day_hour), Modifier.weight(1f))
        Choice(hourLabel(settings.allDayHour), (0..LAST_HOUR).toList(), {
            hourLabel(it)
        }, viewModel::setAllDayHour)
    }
}

/** How far back missed reminders come back (T32). */
@Composable
private fun MissedWindow(settings: AppSettings, viewModel: SettingsViewModel) {
    Row(
        Modifier.fillMaxWidth().heightIn(min = 56.dp).padding(start = 16.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Column(Modifier.weight(1f)) {
            Text(stringResource(R.string.settings_missed_window))
            Text(
                stringResource(R.string.settings_missed_window_hint),
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
        Choice(
            missedWindowLabel(settings.missedWindowHours),
            AppSettings.MISSED_WINDOW_CHOICES,
            { missedWindowLabel(it) },
            viewModel::setMissedWindowHours
        )
    }
}

@Composable
private fun missedWindowLabel(hours: Int): String = if (hours == 0) {
    stringResource(R.string.settings_missed_window_off)
} else {
    pluralStringResource(R.plurals.settings_missed_window_hours, hours, hours)
}

/** Android 11+ pauses unused apps; the switch is on the app's info page, which explains nothing. */
@Composable
private fun UnusedAppsRow(exempt: Boolean) {
    val context = LocalContext.current
    StatusRow(stringResource(R.string.settings_unused_apps), exempt) {
        PhoneSettings.askUnusedAppsExemption(context)
    }
    if (!exempt) {
        Text(
            stringResource(R.string.wizard_unused_why),
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.padding(start = 16.dp, end = 16.dp, bottom = 12.dp)
        )
    }
}

@Composable
internal fun StatusRow(label: String, ok: Boolean, onFix: () -> Unit) {
    Row(
        Modifier.fillMaxWidth().heightIn(min = 56.dp).padding(horizontal = 16.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(label, Modifier.weight(1f))
        if (ok) {
            Text(stringResource(R.string.settings_ok), color = MaterialTheme.colorScheme.primary)
        } else {
            OutlinedButton(onClick = onFix) { Text(stringResource(R.string.settings_allow)) }
        }
    }
}

@Composable
fun SwitchSetting(label: String, hint: String?, checked: Boolean, onChange: (Boolean) -> Unit) {
    Row(
        Modifier.fillMaxWidth().heightIn(min = 56.dp).padding(horizontal = 16.dp, vertical = 8.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Column(Modifier.weight(1f)) {
            Text(label)
            hint?.let {
                Text(
                    it,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
        Switch(checked = checked, onCheckedChange = onChange)
    }
}

private const val LAST_HOUR = 23

private fun hourLabel(hour: Int): String =
    DateTimeFormatter.ofLocalizedTime(FormatStyle.SHORT).format(LocalTime.of(hour, 0))
