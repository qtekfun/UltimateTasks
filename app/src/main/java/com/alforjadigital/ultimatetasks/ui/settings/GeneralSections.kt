// SPDX-FileCopyrightText: 2026 UltimateTasks contributors
// SPDX-License-Identifier: GPL-3.0-or-later

package com.alforjadigital.ultimatetasks.ui.settings

import android.os.Build
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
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
import com.alforjadigital.ultimatetasks.R
import com.alforjadigital.ultimatetasks.data.local.entity.TaskListEntity
import com.alforjadigital.ultimatetasks.data.settings.AppSettings
import com.alforjadigital.ultimatetasks.data.settings.AppStyle
import com.alforjadigital.ultimatetasks.data.settings.HomeLayout
import com.alforjadigital.ultimatetasks.data.settings.SettingFlag
import com.alforjadigital.ultimatetasks.data.settings.SettingsRepository
import com.alforjadigital.ultimatetasks.data.settings.ThemeMode
import com.alforjadigital.ultimatetasks.ui.components.Segments
import com.alforjadigital.ultimatetasks.ui.detail.Choice

/** Visible lists, the default list and whether lists may be deleted (RF-08, RF-09, RF-14). */
@Composable
fun ListsSection(
    settings: AppSettings,
    lists: List<TaskListEntity>,
    repository: SettingsRepository,
    onVisibleLists: () -> Unit
) {
    val writable = lists.filter { it.writable }
    val default = writable.firstOrNull { it.href == settings.defaultList } ?: writable.firstOrNull()
    Segments {
        segment {
            Row(
                Modifier.fillMaxWidth().heightIn(
                    min = 56.dp
                ).clickable(role = Role.Button, onClick = onVisibleLists)
                    .padding(horizontal = 16.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(stringResource(R.string.settings_visible_lists), Modifier.weight(1f))
                Text(
                    "${lists.count {
                        it.visible
                    }}/${lists.size}",
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Icon(Icons.AutoMirrored.Filled.KeyboardArrowRight, contentDescription = null)
            }
        }
        segment {
            Row(
                Modifier.fillMaxWidth().heightIn(min = 56.dp).padding(start = 16.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(stringResource(R.string.settings_default_list), Modifier.weight(1f))
                Choice(default?.name ?: "—", writable, {
                    it.name
                }) { repository.setDefaultList(it.href) }
            }
        }
        segment {
            SwitchSetting(
                stringResource(R.string.settings_allow_deleting_lists),
                stringResource(R.string.settings_allow_deleting_lists_hint),
                settings.allowDeletingLists,
                { repository.setFlag(SettingFlag.ALLOW_DELETING_LISTS, it) }
            )
        }
    }
}

/** Theme, style, home, pure black, wallpaper colors and language (RF-16). */
@Composable
fun AppearanceSection(settings: AppSettings, repository: SettingsRepository) {
    Segments {
        segment {
            ChoiceRow(
                R.string.settings_theme,
                settings.theme,
                ThemeMode.entries,
                { themeName(it) },
                repository::setTheme
            )
        }
        segment {
            ChoiceRow(
                R.string.settings_style,
                settings.style,
                AppStyle.entries,
                { styleName(it) },
                repository::setStyle
            )
        }
        segment {
            ChoiceRow(
                R.string.settings_home,
                settings.homeLayout,
                HomeLayout.entries,
                { homeName(it) },
                repository::setHomeLayout
            )
        }
        segment {
            SwitchSetting(
                stringResource(R.string.settings_amoled),
                stringResource(R.string.settings_amoled_hint),
                settings.amoled,
                { repository.setFlag(SettingFlag.AMOLED, it) }
            )
        }
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
            segment {
                SwitchSetting(
                    stringResource(R.string.settings_dynamic_color),
                    null,
                    settings.dynamicColor,
                    { repository.setFlag(SettingFlag.DYNAMIC_COLOR, it) }
                )
            }
        }
        if (AppLanguages.supported) {
            segment { LanguageRow() }
        }
    }
}

@Composable
private fun LanguageRow() {
    val context = LocalContext.current
    // Kept by the system (Android 13+): read once, and the activity restarts when it changes.
    var language by remember {
        mutableStateOf(
            if (AppLanguages.supported) AppLanguages.current(context) else AppLanguage.SYSTEM
        )
    }
    Row(
        Modifier.fillMaxWidth().heightIn(min = 56.dp).padding(start = 16.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(stringResource(R.string.settings_language), Modifier.weight(1f))
        Choice(languageName(language), AppLanguage.entries, { languageName(it) }) {
            language = it
            if (AppLanguages.supported) AppLanguages.set(context, it)
        }
    }
}

@Composable
private fun themeName(theme: ThemeMode): String = stringResource(
    when (theme) {
        ThemeMode.SYSTEM -> R.string.theme_system
        ThemeMode.LIGHT -> R.string.theme_light
        ThemeMode.DARK -> R.string.theme_dark
    }
)

@Composable
private fun languageName(language: AppLanguage): String = when (language) {
    AppLanguage.SYSTEM -> stringResource(R.string.language_system)

    // Each language is named in itself, as language pickers do.
    AppLanguage.ENGLISH -> "English"

    AppLanguage.SPANISH -> "Español"
}

@Composable
private fun <T> ChoiceRow(
    label: Int,
    value: T,
    options: List<T>,
    name: @Composable (T) -> String,
    onPick: (T) -> Unit
) {
    Row(
        Modifier.fillMaxWidth().heightIn(min = 56.dp).padding(start = 16.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(stringResource(label), Modifier.weight(1f))
        Choice(name(value), options, name, onPick)
    }
}

@Composable
private fun styleName(style: AppStyle): String = stringResource(
    when (style) {
        AppStyle.SERENE -> R.string.style_serene
        AppStyle.EXPRESSIVE -> R.string.style_expressive
    }
)

@Composable
private fun homeName(layout: HomeLayout): String = stringResource(
    when (layout) {
        HomeLayout.GRID -> R.string.home_grid
        HomeLayout.TODAY_FIRST -> R.string.home_today_first
    }
)
