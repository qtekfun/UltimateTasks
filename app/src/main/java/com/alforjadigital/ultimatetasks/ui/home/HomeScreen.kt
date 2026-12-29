// SPDX-FileCopyrightText: 2026 UltimateTasks contributors
// SPDX-License-Identifier: GPL-3.0-or-later

package com.alforjadigital.ultimatetasks.ui.home

import android.Manifest
import android.content.pm.PackageManager
import android.os.Build
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.WindowInsetsSides
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.only
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.List
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.MoreVert
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExtendedFloatingActionButton
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.material3.pulltorefresh.PullToRefreshBox
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.role
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import androidx.core.content.ContextCompat
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.alforjadigital.ultimatetasks.R
import com.alforjadigital.ultimatetasks.data.local.model.SmartCounts
import com.alforjadigital.ultimatetasks.data.settings.HomeLayout
import com.alforjadigital.ultimatetasks.data.task.HomeData
import com.alforjadigital.ultimatetasks.data.task.ListSummary
import com.alforjadigital.ultimatetasks.domain.task.TaskSource
import com.alforjadigital.ultimatetasks.ui.components.BarButton
import com.alforjadigital.ultimatetasks.ui.components.CookieBadge
import com.alforjadigital.ultimatetasks.ui.components.SegmentCard
import com.alforjadigital.ultimatetasks.ui.components.Segments
import com.alforjadigital.ultimatetasks.ui.components.bottomBarInsets
import com.alforjadigital.ultimatetasks.ui.drag.LocalTaskDrag
import com.alforjadigital.ultimatetasks.ui.drag.MovedSnackbar
import com.alforjadigital.ultimatetasks.ui.drag.dropsInto
import com.alforjadigital.ultimatetasks.ui.drag.scrollsWhileDragging
import com.alforjadigital.ultimatetasks.ui.lists.ListEditorDialog
import com.alforjadigital.ultimatetasks.ui.lists.ListMessages
import com.alforjadigital.ultimatetasks.ui.lists.ListsViewModel
import com.alforjadigital.ultimatetasks.ui.theme.ListColors
import com.alforjadigital.ultimatetasks.ui.theme.ListIcons
import com.alforjadigital.ultimatetasks.ui.theme.SegmentTokens
import com.alforjadigital.ultimatetasks.ui.theme.expressiveStyle
import com.alforjadigital.ultimatetasks.ui.theme.listTones
import com.alforjadigital.ultimatetasks.ui.theme.screen
import com.alforjadigital.ultimatetasks.ui.theme.sidebar

/**
 * The home screen (RF-02). By default, as in Apple Reminders: four smart lists in color, then
 * "My lists". With "Today first" chosen in Settings (RF-16), today's tasks and their progress.
 */
@Composable
fun HomeScreen(
    actions: HomeActions,
    viewModel: HomeViewModel = viewModel(),
    lists: ListsViewModel = viewModel()
) {
    val home by viewModel.home.collectAsStateWithLifecycle()
    val syncing by viewModel.syncing.collectAsStateWithLifecycle()
    val settings by lists.settings.collectAsStateWithLifecycle()
    val snackbar = remember { SnackbarHostState() }
    var creating by rememberSaveable { mutableStateOf(false) }
    AskNotificationsOnce()
    ListMessages(lists, snackbar)
    if (LocalTaskDrag.current != null) MovedSnackbar(snackbar)
    val writable = home?.lists.orEmpty().map { it.list }.filter { it.writable }
    val defaultList = (
        writable.firstOrNull { it.href == settings.defaultList }
            ?: writable.firstOrNull()
        )?.href
    Scaffold(
        snackbarHost = { SnackbarHost(snackbar) },
        bottomBar = {
            HomeBottomBar(defaultList?.let { href -> { actions.onNewTask(href) } }) {
                creating =
                    true
            }
        },
        containerColor = with(MaterialTheme.colorScheme) {
            if (LocalSidebar.current == null) screen else sidebar
        },
        topBar = { HomeTopBar(viewModel, actions) }
    ) { padding ->
        val query by viewModel.query.collectAsStateWithLifecycle()
        Column(Modifier.padding(padding).fillMaxSize()) {
            if (query.isBlank()) {
                PullToRefreshBox(
                    isRefreshing = syncing,
                    onRefresh = viewModel::refresh,
                    modifier = Modifier.fillMaxSize()
                ) {
                    // The only place where the two home layouts part.
                    if (settings.homeLayout == HomeLayout.TODAY_FIRST) {
                        TodayFirstRoute(home, actions, snackbar)
                    } else {
                        HomeContent(home, actions.onOpen)
                    }
                }
            } else {
                SearchResults(viewModel, actions.onOpenTask)
            }
        }
    }
    if (creating) {
        ListEditorDialog(
            initial = null,
            onSave = {
                creating = false
                lists.create(it)
            },
            onDismiss = { creating = false }
        )
    }
}

@Composable
private fun HomeContent(data: HomeData?, onOpen: (TaskSource) -> Unit) {
    val scroll = rememberLazyListState()
    LazyColumn(
        modifier = Modifier.fillMaxSize().scrollsWhileDragging(scroll),
        state = scroll,
        verticalArrangement = Arrangement.spacedBy(16.dp),
        contentPadding = PaddingValues(16.dp)
    ) {
        item {
            val counts = data?.counts ?: SmartCounts(0, 0, 0, 0)
            if (expressiveStyle && shapesFit()) {
                ShapeGrid(counts, onOpen)
            } else {
                SmartGrid(counts, onOpen)
            }
        }
        item { MyListsTitle() }
        item { MyLists(data, onOpen) }
    }
}

@Composable
internal fun MyListsTitle() {
    Text(
        stringResource(R.string.my_lists),
        style = MaterialTheme.typography.headlineSmallEmphasized,
        modifier = Modifier.padding(top = 8.dp, start = 4.dp).semantics { heading() }
    )
}

/** The user's lists, as the chosen style shows them. */
@Composable
internal fun MyLists(data: HomeData?, onOpen: (TaskSource) -> Unit) {
    val lists = data?.lists.orEmpty()
    if (expressiveStyle && shapesFit() && lists.isNotEmpty()) {
        ListBlocks(lists, onOpen)
    } else {
        ListRows(data, onOpen)
    }
}

@Composable
private fun ListRows(data: HomeData?, onOpen: (TaskSource) -> Unit) {
    val lists = data?.lists.orEmpty()
    if (lists.isEmpty()) {
        SegmentCard {
            Text(
                stringResource(if (data == null) R.string.loading else R.string.no_lists),
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.padding(20.dp)
            )
        }
        return
    }
    Segments {
        lists.forEachIndexed { index, summary ->
            segment(summary.list.href) {
                ListRow(summary, SegmentTokens.shape(index, lists.size)) {
                    onOpen(TaskSource.List(summary.list.href))
                }
            }
        }
    }
}

@Composable
private fun ListRow(summary: ListSummary, shape: Shape, onClick: () -> Unit) {
    val tones = listTones(ListColors.of(summary.list.color))
    val sidebar = LocalSidebar.current
    val selected = sidebar?.selected == TaskSource.List(summary.list.href)
    val content = if (selected) tones.onContainer else MaterialTheme.colorScheme.onSurface
    val muted = if (selected) tones.onContainer else MaterialTheme.colorScheme.onSurfaceVariant
    Row(
        modifier = Modifier.fillMaxWidth().dropsInto(summary.list, shape).heightIn(min = 64.dp)
            .background(if (selected) tones.container else Color.Transparent)
            .clickable(role = Role.Button, onClick = onClick)
            .then(
                if (sidebar == null) {
                    Modifier
                } else {
                    Modifier.semantics { this.selected = selected }
                }
            )
            .padding(start = 14.dp, end = 20.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        CookieBadge(42.dp, if (selected) tones.accent else tones.container) {
            Icon(
                ListIcons.of(summary.list.icon),
                contentDescription = null,
                tint = if (selected) tones.onAccent else tones.onContainer,
                modifier = Modifier.size(22.dp)
            )
        }
        Text(
            summary.list.name,
            style = MaterialTheme.typography.bodyLargeEmphasized,
            color = content,
            modifier = Modifier.weight(1f)
        )
        if (!summary.list.writable) {
            Icon(
                Icons.Default.Lock,
                contentDescription = stringResource(R.string.read_only_list),
                modifier = Modifier.size(16.dp),
                tint = muted
            )
        }
        Text(
            "${summary.open}",
            style = MaterialTheme.typography.bodyLargeEmphasized,
            color = muted
        )
    }
}

/** The search field and the menu, in place of a title bar. */
@Composable
private fun HomeTopBar(viewModel: HomeViewModel, actions: HomeActions) {
    Row(
        Modifier.fillMaxWidth().windowInsetsPadding(
            WindowInsets.safeDrawing.only(WindowInsetsSides.Top + WindowInsetsSides.Horizontal)
        ).padding(start = 16.dp, top = 8.dp, end = 8.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        SearchBar(viewModel, Modifier.weight(1f))
        Box { HomeMenu(actions) }
    }
}

@Composable
private fun HomeMenu(actions: HomeActions) {
    var open by remember { mutableStateOf(false) }
    BarButton(Icons.Default.MoreVert, stringResource(R.string.more_options)) { open = true }
    DropdownMenu(expanded = open, onDismissRequest = { open = false }) {
        DropdownMenuItem(
            text = { Text(stringResource(R.string.lists_reorder)) },
            onClick = {
                open = false
                actions.onReorder()
            }
        )
        DropdownMenuItem(
            text = { Text(stringResource(R.string.settings)) },
            onClick = {
                open = false
                actions.onSettings()
            }
        )
    }
}

/** Reminders need the notification permission on Android 13+ (RF-10): asked once per start. */
@Composable
private fun AskNotificationsOnce() {
    if (Build.VERSION.SDK_INT < Build.VERSION_CODES.TIRAMISU) return
    val context = LocalContext.current
    var asked by rememberSaveable { mutableStateOf(false) }
    val launcher = rememberLauncherForActivityResult(ActivityResultContracts.RequestPermission()) {}
    LaunchedEffect(Unit) {
        val granted =
            ContextCompat.checkSelfPermission(context, Manifest.permission.POST_NOTIFICATIONS) ==
                PackageManager.PERMISSION_GRANTED
        if (!granted && !asked) {
            asked = true
            launcher.launch(Manifest.permission.POST_NOTIFICATIONS)
        }
    }
}

/** The two buttons at the foot of home: Add list and New task, in the default list (RF-02). */
@Composable
private fun HomeBottomBar(onNewTask: (() -> Unit)?, onAddList: () -> Unit) {
    // With large fonts they do not fit side by side, so they wrap.
    FlowRow(
        Modifier.fillMaxWidth().bottomBarInsets().padding(horizontal = 16.dp, vertical = 8.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalArrangement = Arrangement.spacedBy(8.dp),
        itemVerticalAlignment = Alignment.CenterVertically
    ) {
        FilledTonalButton(onClick = onAddList, modifier = Modifier.heightIn(min = 56.dp)) {
            Text(stringResource(R.string.list_add))
        }
        if (onNewTask != null) {
            ExtendedFloatingActionButton(
                onClick = onNewTask,
                icon = { Icon(Icons.Default.Add, contentDescription = null) },
                text = { Text(stringResource(R.string.new_task)) },
                containerColor = MaterialTheme.colorScheme.primary,
                contentColor = MaterialTheme.colorScheme.onPrimary
            )
        }
    }
}
