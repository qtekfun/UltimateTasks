// SPDX-FileCopyrightText: 2026 UltimateTasks contributors
// SPDX-License-Identifier: GPL-3.0-or-later

package com.alforjadigital.ultimatetasks.ui.theme

import androidx.compose.material3.Typography
import androidx.compose.ui.text.font.FontWeight

internal val UltimateTasksTypography = Typography()

/** Heavier titles for the Expressive style, with the system font. */
internal val ExpressiveTypography = UltimateTasksTypography.run {
    copy(
        displaySmallEmphasized = displaySmallEmphasized.copy(fontWeight = FontWeight.Black),
        headlineMediumEmphasized = headlineMediumEmphasized.copy(fontWeight = FontWeight.Black),
        headlineSmallEmphasized = headlineSmallEmphasized.copy(fontWeight = FontWeight.Black),
        titleLargeEmphasized = titleLargeEmphasized.copy(fontWeight = FontWeight.Black),
        titleMediumEmphasized = titleMediumEmphasized.copy(fontWeight = FontWeight.ExtraBold)
    )
}
