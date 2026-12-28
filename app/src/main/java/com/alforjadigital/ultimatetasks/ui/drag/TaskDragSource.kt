// SPDX-FileCopyrightText: 2026 UltimateTasks contributors
// SPDX-License-Identifier: GPL-3.0-or-later

package com.alforjadigital.ultimatetasks.ui.drag

import android.content.ClipData
import androidx.compose.foundation.gestures.awaitEachGesture
import androidx.compose.foundation.gestures.awaitFirstDown
import androidx.compose.foundation.gestures.awaitLongPressOrCancellation
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draganddrop.DragAndDropSourceModifierNode
import androidx.compose.ui.draganddrop.DragAndDropTransferData
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.hapticfeedback.HapticFeedback
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.input.pointer.SuspendingPointerInputModifierNode
import androidx.compose.ui.node.DelegatingNode
import androidx.compose.ui.node.ModifierNodeElement
import androidx.compose.ui.node.requireDensity
import androidx.compose.ui.platform.InspectorInfo
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.text.TextMeasurer
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.drawText
import androidx.compose.ui.text.rememberTextMeasurer
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Constraints
import androidx.compose.ui.unit.dp
import com.alforjadigital.ultimatetasks.data.local.entity.TaskEntity

/** Not text, so that text fields do not take it. */
private const val MIME = "application/vnd.ultimatetasks.task"
private val MAX_WIDTH = 240.dp
private val PADDING = 16.dp

/** Lets a long press pick up [task] where there is a sidebar to drop it on (RF-15). */
@Composable
fun Modifier.dragsTask(task: TaskEntity, enabled: Boolean): Modifier {
    if (!enabled || LocalTaskDrag.current == null) return this
    val colors = MaterialTheme.colorScheme
    return this then TaskDragElement(
        task,
        TaskChip(
            rememberTextMeasurer(),
            MaterialTheme.typography.titleMedium.copy(color = colors.onPrimaryContainer),
            colors.primaryContainer
        ),
        LocalHapticFeedback.current
    )
}

/** What follows the finger: the title on a pill, small enough to see the lists around it. */
private data class TaskChip(val measurer: TextMeasurer, val style: TextStyle, val background: Color)

private data class TaskDragElement(
    val task: TaskEntity,
    val chip: TaskChip,
    val haptics: HapticFeedback
) : ModifierNodeElement<TaskDragNode>() {
    override fun create() = TaskDragNode(task, chip, haptics)

    override fun update(node: TaskDragNode) {
        node.task = task
        node.chip = chip
        node.haptics = haptics
    }

    override fun InspectorInfo.inspectableProperties() {
        name = "dragsTask"
    }
}

/**
 * `Modifier.dragAndDropSource` needs the press for itself, and a row that opens on tap has
 * already used it. This only watches until the press is a long one.
 */
private class TaskDragNode(var task: TaskEntity, var chip: TaskChip, var haptics: HapticFeedback) :
    DelegatingNode() {
    private val source = delegate(
        DragAndDropSourceModifierNode {
            val density = requireDensity()
            val padding = with(density) { PADDING.toPx() }
            val maxWidth = with(density) { MAX_WIDTH.toPx() }
            val text = chip.measurer.measure(
                task.summary,
                chip.style,
                overflow = TextOverflow.Ellipsis,
                maxLines = 1,
                constraints = Constraints(maxWidth = (maxWidth - 2 * padding).toInt())
            )
            val background = chip.background
            val draw: DrawScope.() -> Unit = {
                drawRoundRect(background, cornerRadius = CornerRadius(size.height / 2))
                drawText(text, topLeft = Offset(padding, padding))
            }
            startDragAndDropTransfer(
                DragAndDropTransferData(
                    ClipData("", arrayOf(MIME), ClipData.Item("")),
                    localState = task
                ),
                Size(text.size.width + 2 * padding, text.size.height + 2 * padding),
                draw
            )
        }
    )

    init {
        delegate(
            SuspendingPointerInputModifierNode {
                awaitEachGesture {
                    val down = awaitFirstDown(requireUnconsumed = false)
                    awaitLongPressOrCancellation(down.id)?.let {
                        haptics.performHapticFeedback(HapticFeedbackType.LongPress)
                        source.requestDragAndDropTransfer(it.position)
                    }
                }
            }
        )
    }
}
