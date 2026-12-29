// SPDX-FileCopyrightText: 2026 UltimateTasks contributors
// SPDX-License-Identifier: GPL-3.0-or-later

package com.alforjadigital.ultimatetasks.ui.home

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyListScope
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.alforjadigital.ultimatetasks.data.local.model.SmartCounts
import com.alforjadigital.ultimatetasks.data.task.HomeData
import com.alforjadigital.ultimatetasks.domain.task.GroupKey
import com.alforjadigital.ultimatetasks.domain.task.Subtasks
import com.alforjadigital.ultimatetasks.domain.task.TaskSource
import com.alforjadigital.ultimatetasks.ui.drag.scrollsWhileDragging
import com.alforjadigital.ultimatetasks.ui.list.GroupHeader
import com.alforjadigital.ultimatetasks.ui.list.TaskListState
import com.alforjadigital.ultimatetasks.ui.list.TaskRow
import com.alforjadigital.ultimatetasks.ui.list.TaskRowActions
import com.alforjadigital.ultimatetasks.ui.list.canLeave
import com.alforjadigital.ultimatetasks.ui.list.checkAction
import com.alforjadigital.ultimatetasks.ui.theme.ListColors
import com.alforjadigital.ultimatetasks.ui.theme.SegmentTokens

private val SIDE = Modifier.padding(horizontal = 16.dp)

/**
 * The "Today first" home (RF-02, RF-16): the progress of the day ([done] of [total]), the tasks
 * of [today] with the overdue ones apart, then the other smart lists and "My lists".
 */
@Composable
fun TodayFirstContent(
    home: HomeData?,
    today: TaskListState,
    done: Int,
    total: Int,
    actions: TodayFirstActions,
    modifier: Modifier = Modifier
) {
    val scroll = rememberLazyListState()
    LazyColumn(
        modifier = modifier.fillMaxSize().scrollsWhileDragging(scroll),
        state = scroll,
        contentPadding = PaddingValues(vertical = 16.dp)
    ) {
        item(key = "header") { TodayHeader(home == null, done, total, SIDE) }
        todayTasks(today, actions)
        item(key = "smart") {
            SmartShortcuts(
                home?.counts ?: SmartCounts(0, 0, 0, 0),
                actions.onOpen,
                SIDE.padding(top = 16.dp)
            )
        }
        item(key = "title") { Box(SIDE.padding(vertical = 16.dp)) { MyListsTitle() } }
        item(key = "lists") { Box(SIDE) { MyLists(home, actions.onOpen) } }
    }
}

/** The same segmented rows as the Today view; headers only when something is overdue. */
private fun LazyListScope.todayTasks(today: TaskListState, actions: TodayFirstActions) {
    val overdue = today.groups.any { it.key == GroupKey.Overdue }
    today.groups.forEach { group ->
        if (overdue) {
            item(key = "group:${group.key}") { GroupHeader(group.key, today) }
        }
        val rows = Subtasks.arrange(group.tasks, today.collapsed)
        itemsIndexed(rows, key = { _, row -> row.task.id }) { index, row ->
            val task = row.task
            val list = today.lists[task.listHref]
            TaskRow(
                row = row,
                color = ListColors.of(list?.color),
                listName = list?.name,
                actions = TaskRowActions(
                    onCheckedChange = checkAction(task, list, actions.onSetCompleted),
                    onClick = { actions.onOpenTask(task.id) },
                    onToggleChildren = { actions.onToggleChildren(task.uid) }
                        .takeIf { row.children > 0 },
                    draggable = canLeave(task, list)
                ),
                modifier = Modifier.animateItem().padding(
                    // Without headers, the first row still needs air below the progress.
                    top = if (!overdue && index == 0) 12.dp else 0.dp,
                    bottom = SegmentTokens.gap
                ),
                shape = SegmentTokens.shape(index, rows.size),
                collapsed = task.uid in today.collapsed
            )
        }
    }
}
