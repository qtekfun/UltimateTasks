// SPDX-FileCopyrightText: 2026 UltimateTasks contributors
// SPDX-License-Identifier: GPL-3.0-or-later

package com.alforjadigital.ultimatetasks.ui.quickadd

import com.alforjadigital.ultimatetasks.domain.quickadd.QuickPart

/** What the quick add window can do. */
data class QuickAddActions(
    val onLine: (String) -> Unit,
    val onIgnore: (QuickPart) -> Unit,
    val onClose: () -> Unit,
    /** Saves in the list with this address. */
    val onSave: (String) -> Unit
)
