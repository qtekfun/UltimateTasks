// SPDX-FileCopyrightText: 2026 UltimateTasks contributors
// SPDX-License-Identifier: GPL-3.0-or-later

package com.alforjadigital.ultimatetasks.ui.navigation

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.WindowInsetsSides
import androidx.compose.foundation.layout.consumeWindowInsets
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.only
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.List
import androidx.compose.material.icons.filled.Check
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.alforjadigital.ultimatetasks.R
import com.alforjadigital.ultimatetasks.ui.components.CenteredContent
import com.alforjadigital.ultimatetasks.ui.components.CookieBadge
import com.alforjadigital.ultimatetasks.ui.detail.TaskDetailScreen
import com.alforjadigital.ultimatetasks.ui.drag.LocalTaskDrag
import com.alforjadigital.ultimatetasks.ui.drag.TaskDrag
import com.alforjadigital.ultimatetasks.ui.drag.TaskMoveViewModel
import com.alforjadigital.ultimatetasks.ui.drag.takesTasks
import com.alforjadigital.ultimatetasks.ui.home.HomeScreen
import com.alforjadigital.ultimatetasks.ui.home.LocalSidebar
import com.alforjadigital.ultimatetasks.ui.home.Sidebar
import com.alforjadigital.ultimatetasks.ui.list.TaskListScreen
import com.alforjadigital.ultimatetasks.ui.theme.screen
import com.alforjadigital.ultimatetasks.ui.theme.sidebar

/**
 * Home is always the sidebar on the left; the rest are rounded cards. With two panes the task
 * replaces the list; with three it has its own card beside it, empty until one is chosen. Back
 * closes the rightmost thing open. A task dragged onto a list of the sidebar moves there.
 */
@Composable
fun MultiPane(
    nav: NavState,
    panes: Panes,
    widths: PaneWidths,
    moves: TaskMoveViewModel = viewModel()
) {
    val drag = remember(moves) { TaskDrag(moves::move) }
    val task = nav.task
    BackHandler(enabled = task != null || nav.opened != null) {
        if (task != null) nav.task = null else nav.closeList()
    }
    val detailCard = panes == Panes.THREE && (task != null || nav.opened != null)
    val margin = widths.margin.dp
    Surface(
        Modifier.fillMaxSize(),
        color = MaterialTheme.colorScheme.sidebar,
        contentColor = MaterialTheme.colorScheme.onSurface
    ) {
        CompositionLocalProvider(LocalTaskDrag provides drag) {
            Row {
                SidebarPane(nav, widths.sidebar.dp, Modifier.takesTasks(drag))
                Card(margin, atEnd = !detailCard, Modifier.weight(1f)) {
                    CenteredContent { MiddlePane(nav, panes) }
                }
                if (detailCard) {
                    Card(margin, atEnd = true, width = widths.detail.dp + margin) {
                        if (task != null) Detail(nav, task) else ChooseTask()
                    }
                }
            }
        }
    }
}

/** Only the start edge of the screen is the sidebar's: the other side faces the cards. */
@Composable
private fun SidebarPane(nav: NavState, width: Dp, modifier: Modifier) {
    val safe = WindowInsets.safeDrawing
    Box(
        modifier.fillMaxHeight()
            .consumeWindowInsets(safe.only(WindowInsetsSides.End))
            .windowInsetsPadding(safe.only(WindowInsetsSides.Start))
            .width(width)
    ) {
        CompositionLocalProvider(LocalSidebar provides Sidebar(nav.opened)) {
            HomeScreen(homeActions(nav))
        }
    }
}

/**
 * A rounded pane. It keeps clear of the system bars and the keyboard from outside, so what is
 * inside adds no insets again; only the card [atEnd] reaches the end edge of the screen. A
 * [width] does not count those insets.
 */
@Composable
private fun Card(
    margin: Dp,
    atEnd: Boolean,
    modifier: Modifier = Modifier,
    width: Dp = Dp.Unspecified,
    content: @Composable () -> Unit
) {
    val safe = WindowInsets.safeDrawing
    val vertical = WindowInsetsSides.Top + WindowInsetsSides.Bottom
    val applied = if (atEnd) vertical + WindowInsetsSides.End else vertical
    Surface(
        modifier = modifier
            .fillMaxHeight()
            // Padded first: what is consumed beforehand would not be applied.
            .windowInsetsPadding(safe.only(applied))
            .consumeWindowInsets(safe.only(WindowInsetsSides.Horizontal))
            .width(width)
            .padding(top = margin, bottom = margin, end = margin),
        shape = MaterialTheme.shapes.large,
        color = MaterialTheme.colorScheme.screen,
        content = content
    )
}

@Composable
private fun MiddlePane(nav: NavState, panes: Panes) {
    val source = nav.opened
    val task = nav.task
    when {
        task != null && panes == Panes.TWO -> Detail(nav, task)

        source != null -> TaskListScreen(
            source,
            onBack = nav::closeList,
            onOpenTask = { nav.task = it },
            startAdding = nav.adding,
            onAddingStarted = { nav.adding = false },
            // The sidebar is beside it: there is nothing to go back to.
            showBack = false
        )

        else -> EmptyPane(Icons.AutoMirrored.Filled.List, R.string.panes_choose_list)
    }
}

@Composable
private fun Detail(nav: NavState, task: Long) {
    TaskDetailScreen(taskId = task, onBack = { nav.task = null })
}

@Composable
private fun ChooseTask() = EmptyPane(Icons.Default.Check, R.string.panes_choose_task)

/** What a pane shows while there is nothing chosen for it. */
@Composable
private fun EmptyPane(icon: ImageVector, text: Int) {
    Column(
        Modifier.fillMaxSize().padding(24.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp, Alignment.CenterVertically),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        CookieBadge(88.dp, MaterialTheme.colorScheme.secondaryContainer) {
            Icon(
                icon,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.onSecondaryContainer,
                modifier = Modifier.size(40.dp)
            )
        }
        Text(
            stringResource(text),
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            style = MaterialTheme.typography.titleMedium,
            textAlign = TextAlign.Center
        )
    }
}
