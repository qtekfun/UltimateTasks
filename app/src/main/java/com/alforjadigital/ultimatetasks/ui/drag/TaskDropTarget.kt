// SPDX-FileCopyrightText: 2026 UltimateTasks contributors
// SPDX-License-Identifier: GPL-3.0-or-later

package com.alforjadigital.ultimatetasks.ui.drag

import androidx.compose.foundation.border
import androidx.compose.foundation.draganddrop.dragAndDropTarget
import androidx.compose.foundation.gestures.scrollBy
import androidx.compose.foundation.lazy.LazyListState
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.runtime.withFrameNanos
import androidx.compose.ui.Modifier
import androidx.compose.ui.draganddrop.DragAndDropEvent
import androidx.compose.ui.draganddrop.DragAndDropTarget
import androidx.compose.ui.draganddrop.toAndroidDragEvent
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.layout.boundsInRoot
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.unit.dp
import com.alforjadigital.ultimatetasks.data.local.entity.TaskEntity
import com.alforjadigital.ultimatetasks.data.local.entity.TaskListEntity

private val HOVER_BORDER = 3.dp
private const val REFUSED_ALPHA = 0.38f
private val SCROLL_EDGE = 72.dp
private val SCROLL_STEP = 12.dp

/** The sidebar: follows the task in the air and takes it when it is let go. */
@Composable
fun Modifier.takesTasks(drag: TaskDrag): Modifier {
    val target = remember(drag) {
        object : DragAndDropTarget {
            override fun onStarted(event: DragAndDropEvent) {
                event.task()?.let(drag::start)
            }

            override fun onMoved(event: DragAndDropEvent) = drag.moveTo(event.position())

            override fun onExited(event: DragAndDropEvent) = drag.moveTo(null)

            override fun onDrop(event: DragAndDropEvent): Boolean {
                drag.moveTo(event.position())
                return drag.drop()
            }

            override fun onEnded(event: DragAndDropEvent) = drag.end()
        }
    }
    return dragAndDropTarget({ it.task() != null }, target)
}

private fun DragAndDropEvent.task(): TaskEntity? = toAndroidDragEvent().localState as? TaskEntity

private fun DragAndDropEvent.position(): Offset = toAndroidDragEvent().let { Offset(it.x, it.y) }

/**
 * A list of the sidebar, in its [shape]: outlined with a task over it, and faded while the task
 * in the air cannot go there.
 */
@Composable
fun Modifier.dropsInto(list: TaskListEntity, shape: Shape): Modifier {
    val drag = LocalTaskDrag.current ?: return this
    DisposableEffect(drag, list.href) { onDispose { drag.forget(list.href) } }
    val refused = drag.task != null && !drag.accepts(list)
    return onGloballyPositioned { drag.place(list, it.boundsInRoot()) }
        .alpha(if (refused) REFUSED_ALPHA else 1f)
        .then(
            if (drag.isOver(list.href)) {
                Modifier.border(HOVER_BORDER, MaterialTheme.colorScheme.primary, shape)
            } else {
                Modifier
            }
        )
}

/** Scrolls [state] while a task is held near the top or the bottom, to reach every list. */
@Composable
fun Modifier.scrollsWhileDragging(state: LazyListState): Modifier {
    val drag = LocalTaskDrag.current ?: return this
    var viewport by remember { mutableStateOf(Rect.Zero) }
    val density = LocalDensity.current
    val dragging = drag.task != null
    LaunchedEffect(drag, dragging, state, density) {
        val edge = with(density) { SCROLL_EDGE.toPx() }
        val max = with(density) { SCROLL_STEP.toPx() }
        while (dragging) {
            withFrameNanos {}
            val y = drag.position?.y ?: continue
            val step = edgeScroll(y, viewport.top, viewport.bottom, edge, max)
            if (step != 0f) state.scrollBy(step)
        }
    }
    return onGloballyPositioned { viewport = it.boundsInRoot() }
}
