// SPDX-FileCopyrightText: 2026 UltimateTasks contributors
// SPDX-License-Identifier: GPL-3.0-or-later

package com.alforjadigital.ultimatetasks.ui.theme

import androidx.compose.runtime.Composable
import androidx.compose.runtime.ReadOnlyComposable
import androidx.compose.runtime.staticCompositionLocalOf
import com.alforjadigital.ultimatetasks.data.settings.AppStyle

/** The style chosen in Settings (RF-16); [UltimateTasksTheme] sets it. */
internal val LocalAppStyle = staticCompositionLocalOf { AppStyle.SERENE }

/** Whether to use the big shapes and tinted headers of the Expressive style. */
val expressiveStyle: Boolean
    @Composable @ReadOnlyComposable
    get() = LocalAppStyle.current == AppStyle.EXPRESSIVE
