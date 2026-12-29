// SPDX-FileCopyrightText: 2026 UltimateTasks contributors
// SPDX-License-Identifier: GPL-3.0-or-later

package com.alforjadigital.ultimatetasks.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.GenericShape
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.unit.Dp
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

private const val STEPS_PER_LOBE = 8
private const val BADGE_LOBES = 9

/** How deep the waves of a [cookiePath] are, as a fraction of its radius. */
const val COOKIE_DEPTH = 0.065f

/**
 * A circle with [lobes] soft waves around [center]. With [depth] 0 it is a plain circle, so
 * animating the depth turns one into the other. A wave points up unless it is [turned].
 */
fun cookiePath(
    center: Offset,
    radius: Float,
    lobes: Int,
    depth: Float,
    turned: Boolean = false
): Path {
    val steps = lobes * STEPS_PER_LOBE
    val phase = if (turned) PI else 0.0
    val points = List(steps) { step ->
        val angle = 2 * PI * step / steps
        val reach = radius * (1 + depth * cos(lobes * angle + phase).toFloat()) / (1 + depth)
        // The first lobe points up, so the shape is symmetrical.
        Offset(center.x + reach * sin(angle).toFloat(), center.y - reach * cos(angle).toFloat())
    }
    return Path().apply {
        val start = (points.last() + points.first()) / 2f
        moveTo(start.x, start.y)
        points.forEachIndexed { index, point ->
            val end = (point + points[(index + 1) % steps]) / 2f
            quadraticTo(point.x, point.y, end.x, end.y)
        }
        close()
    }
}

fun cookieShape(lobes: Int, depth: Float = COOKIE_DEPTH, turned: Boolean = false): Shape =
    GenericShape { size, _ ->
        val center = Offset(size.width / 2, size.height / 2)
        addPath(cookiePath(center, size.minDimension / 2, lobes, depth, turned))
    }

private val BadgeShape = cookieShape(BADGE_LOBES)

/** The wavy circle behind the icon of a list. */
@Composable
fun CookieBadge(
    size: Dp,
    color: Color,
    modifier: Modifier = Modifier,
    content: @Composable BoxScope.() -> Unit
) {
    Box(
        modifier.size(size).background(color, BadgeShape),
        contentAlignment = Alignment.Center,
        content = content
    )
}
