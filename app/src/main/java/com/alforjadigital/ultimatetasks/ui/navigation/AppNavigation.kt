// SPDX-FileCopyrightText: 2026 UltimateTasks contributors
// SPDX-License-Identifier: GPL-3.0-or-later

package com.alforjadigital.ultimatetasks.ui.navigation

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.background
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalWindowInfo
import com.alforjadigital.ultimatetasks.data.settings.OnboardingPrefs
import com.alforjadigital.ultimatetasks.domain.task.TaskSource
import com.alforjadigital.ultimatetasks.ui.components.CenteredContent
import com.alforjadigital.ultimatetasks.ui.detail.TaskDetailSheet
import com.alforjadigital.ultimatetasks.ui.home.HomeActions
import com.alforjadigital.ultimatetasks.ui.home.HomeScreen
import com.alforjadigital.ultimatetasks.ui.list.TaskListScreen
import com.alforjadigital.ultimatetasks.ui.lists.ReorderListsScreen
import com.alforjadigital.ultimatetasks.ui.settings.ReliabilityWizardScreen
import com.alforjadigital.ultimatetasks.ui.settings.SettingsScreen
import com.alforjadigital.ultimatetasks.ui.theme.screen

/**
 * Home and what opens from it; back returns home. Wide windows show it in panes (RF-15).
 * The reminders wizard shows once after signing in (RF-01), then from Settings.
 */
@Composable
fun AppNavigation(
    accountName: String,
    onLogOut: () -> Unit,
    link: Long?,
    onLinkOpened: () -> Unit,
    onboarding: OnboardingPrefs
) {
    val nav =
        rememberSaveable(saver = NavState.Saver) { NavState(wizard = !onboarding.wizardShown()) }
    LaunchedEffect(link) {
        if (link != null) {
            nav.task = link
            onLinkOpened()
        }
    }
    val source = nav.opened
    val task = nav.task
    val window = LocalWindowInfo.current.containerSize
    val widthDp = with(LocalDensity.current) { window.width.toDp().value.toInt() }
    val heightDp = with(LocalDensity.current) { window.height.toDp().value.toInt() }
    val panes = Panes.forWindow(widthDp, heightDp)
    val screen = Modifier.background(MaterialTheme.colorScheme.screen)
    when {
        nav.wizard -> CenteredContent(screen) {
            ReliabilityWizardScreen(onDone = {
                onboarding.markWizardShown()
                nav.wizard = false
            })
        }

        nav.settings -> {
            BackHandler { nav.settings = false }
            CenteredContent(screen) {
                SettingsScreen(
                    accountName,
                    onLogOut,
                    onBack = { nav.settings = false },
                    onWizard = { nav.wizard = true }
                )
            }
        }

        nav.reorder -> {
            BackHandler { nav.reorder = false }
            CenteredContent(screen) { ReorderListsScreen(onBack = { nav.reorder = false }) }
        }

        panes != Panes.ONE -> MultiPane(nav, panes, PaneWidths.forWidth(widthDp))

        else -> {
            CenteredContent(screen) { OnePane(nav, source) }
            if (task != null) TaskDetailSheet(taskId = task, onDismiss = { nav.task = null })
        }
    }
}

/** The open list, or home; the task goes over it in a sheet. */
@Composable
private fun OnePane(nav: NavState, source: TaskSource?) {
    if (source == null) {
        HomeScreen(homeActions(nav))
        return
    }
    BackHandler { nav.closeList() }
    TaskListScreen(
        source,
        onBack = nav::closeList,
        onOpenTask = { nav.task = it },
        startAdding = nav.adding,
        onAddingStarted = { nav.adding = false }
    )
}

internal fun homeActions(nav: NavState) = HomeActions(
    onOpen = nav::open,
    onSettings = { nav.settings = true },
    onNewTask = {
        nav.open(TaskSource.List(it))
        nav.adding = true
    },
    onReorder = { nav.reorder = true },
    onOpenTask = { nav.task = it }
)
