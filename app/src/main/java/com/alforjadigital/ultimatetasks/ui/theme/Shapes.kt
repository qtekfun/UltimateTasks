// SPDX-FileCopyrightText: 2026 UltimateTasks contributors
// SPDX-License-Identifier: GPL-3.0-or-later

package com.alforjadigital.ultimatetasks.ui.theme

import androidx.compose.foundation.shape.CornerBasedShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Shapes
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp

internal val UltimateTasksShapes = Shapes(
    medium = RoundedCornerShape(16.dp),
    large = RoundedCornerShape(24.dp)
)

/** The Expressive style goes for bigger corners. */
internal val ExpressiveShapes = Shapes(
    medium = RoundedCornerShape(20.dp),
    large = RoundedCornerShape(32.dp)
)

/** Rows in a group: big corners outside, small ones where they meet, a thin gap between. */
object SegmentTokens {
    val outer: Dp = 24.dp
    val inner: Dp = 5.dp
    val gap: Dp = 3.dp

    fun shape(index: Int, count: Int): CornerBasedShape {
        val top = if (index == 0) outer else inner
        val bottom = if (index == count - 1) outer else inner
        return RoundedCornerShape(top, top, bottom, bottom)
    }
}
