// SPDX-FileCopyrightText: 2026 UltimateTasks contributors
// SPDX-License-Identifier: GPL-3.0-or-later

package com.alforjadigital.ultimatetasks.ui.components

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.selection.toggleable
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import com.alforjadigital.ultimatetasks.ui.theme.CheckboxTokens
import com.alforjadigital.ultimatetasks.ui.theme.ListTones
import com.alforjadigital.ultimatetasks.ui.theme.listTones

/**
 * The round checkbox of Apple Reminders, in the list color: an outline that, when done, fills
 * and turns into a wavy badge with the tick (RF-16).
 */
@Composable
fun RoundCheckbox(
    checked: Boolean,
    color: Color,
    description: String,
    onCheckedChange: ((Boolean) -> Unit)?,
    modifier: Modifier = Modifier
) {
    val tones = listTones(color)
    val done by animateFloatAsState(
        if (checked) 1f else 0f,
        MaterialTheme.motionScheme.fastSpatialSpec(),
        label = "check"
    )
    val toggle = onCheckedChange?.let {
        Modifier.toggleable(value = checked, role = Role.Checkbox, onValueChange = it)
    } ?: Modifier
    Box(
        modifier = modifier.size(48.dp).then(toggle).semantics { contentDescription = description },
        contentAlignment = Alignment.Center
    ) {
        Canvas(Modifier.size(CheckboxTokens.size)) {
            drawCheckbox(done, tones)
            if (onCheckedChange == null) {
                drawCircle(tones.accent.copy(alpha = CheckboxTokens.DISABLED_ALPHA))
            }
        }
    }
}

/** [done] goes from 0 to 1, a little beyond while it springs. */
private fun DrawScope.drawCheckbox(done: Float, tones: ListTones) {
    val stroke = CheckboxTokens.stroke.toPx()
    val radius = size.minDimension / 2
    if (done < 1f) {
        val outline = (radius - stroke) + stroke / 2
        drawCircle(tones.accent, radius = outline, style = Stroke(stroke))
    }
    if (done > 0f) {
        val depth = COOKIE_DEPTH * done.coerceAtMost(1f)
        val reach = radius * CheckboxTokens.GROWTH * done
        drawPath(cookiePath(center, reach, CheckboxTokens.LOBES, depth), tones.accent)
        val tick = Path().apply {
            CheckboxTokens.tick.forEachIndexed { index, (x, y) ->
                if (index == 0) {
                    moveTo(size.width * x, size.height * y)
                } else {
                    lineTo(size.width * x, size.height * y)
                }
            }
        }
        drawPath(
            tick,
            tones.onAccent.copy(alpha = done.coerceIn(0f, 1f)),
            style = Stroke(stroke, cap = StrokeCap.Round, join = StrokeJoin.Round)
        )
    }
}
