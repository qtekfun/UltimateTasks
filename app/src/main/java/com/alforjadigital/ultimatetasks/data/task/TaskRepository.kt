// SPDX-FileCopyrightText: 2026 UltimateTasks contributors
// SPDX-License-Identifier: GPL-3.0-or-later

package com.alforjadigital.ultimatetasks.data.task

import com.alforjadigital.ultimatetasks.data.auth.AccountSession
import com.alforjadigital.ultimatetasks.data.local.UltimateTasksDatabase
import com.alforjadigital.ultimatetasks.data.local.dao.SmartListDao
import com.alforjadigital.ultimatetasks.data.local.entity.TaskEntity
import com.alforjadigital.ultimatetasks.data.local.entity.TaskListEntity
import com.alforjadigital.ultimatetasks.data.local.model.SmartCounts
import com.alforjadigital.ultimatetasks.data.time.DayZone
import com.alforjadigital.ultimatetasks.data.time.LocalDay
import com.alforjadigital.ultimatetasks.domain.recurrence.RepeatingTasks
import com.alforjadigital.ultimatetasks.domain.task.DayProgress
import com.alforjadigital.ultimatetasks.domain.task.SmartList
import com.alforjadigital.ultimatetasks.domain.task.TaskSource
import com.alforjadigital.ultimatetasks.sync.conflict.TaskField
import com.alforjadigital.ultimatetasks.sync.engine.SyncScheduler
import com.alforjadigital.ultimatetasks.sync.queue.OperationQueue
import com.alforjadigital.ultimatetasks.sync.queue.QueuedOperation
import java.time.Clock
import java.time.LocalDate
import java.time.ZoneId
import java.util.UUID
import javax.inject.Inject
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.filterNotNull
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.map

/** A list on the home screen with its open tasks. */
data class ListSummary(val list: TaskListEntity, val open: Int)

/** Everything the home screen shows (RF-02). */
data class HomeData(
    val counts: SmartCounts,
    val lists: List<ListSummary>,
    val progress: DayProgress
)

/**
 * Tasks as the screens see them. Every change is saved here at once and queued for the
 * server, then a sync is requested: the app never waits for the network.
 */
@OptIn(ExperimentalCoroutinesApi::class)
class TaskRepository @Inject constructor(
    private val database: UltimateTasksDatabase,
    private val session: AccountSession,
    private val queue: OperationQueue,
    private val scheduler: SyncScheduler,
    private val clock: Clock,
    private val localDay: LocalDay
) {
    private val tasks = database.taskDao()
    private val smart = database.smartListDao()

    private val accountId: Flow<Long> =
        session.activeAccount.filterNotNull().map { it.id }.distinctUntilChanged()

    /** The device's date and zone, re-emitted when either changes. */
    fun localDay(): Flow<DayZone> = localDay.changes

    fun observeHome(): Flow<HomeData> =
        combine(accountId, localDay.changes, ::Pair).flatMapLatest { (id, day) ->
            combine(
                smart.observeCounts(id, tomorrow(day)),
                database.taskListDao().observeAll(id),
                smart.observeOpenCounts(id),
                smart.completedOn(id, day)
            ) { counts, lists, open, done ->
                val byList = open.associate { it.listHref to it.open }
                HomeData(
                    counts,
                    lists.filter {
                        it.visible
                    }.map { ListSummary(it, byList[it.href] ?: 0) },
                    DayProgress(done = done, pending = counts.today)
                )
            }
        }

    fun observeLists(): Flow<List<TaskListEntity>> =
        accountId.flatMapLatest { database.taskListDao().observeAll(it) }

    fun observeTasks(source: TaskSource): Flow<List<TaskEntity>> =
        combine(accountId, localDay.changes, ::Pair).flatMapLatest { (id, day) ->
            when (source) {
                is TaskSource.List -> tasks.observeList(id, source.href)

                is TaskSource.Smart -> when (source.kind) {
                    SmartList.TODAY -> smart.observeToday(id, tomorrow(day))
                    SmartList.SCHEDULED -> smart.observeScheduled(id)
                    SmartList.ALL -> smart.observeAll(id)
                    SmartList.COMPLETED -> smart.observeCompleted(id)
                }
            }
        }

    /**
     * Marks a task done or open (RF-04). A repeating task is not completed but moved to its
     * next occurrence (RF-06), unless its series ended.
     */
    suspend fun setCompleted(task: TaskEntity, completed: Boolean) {
        val now = clock.instant()
        val next = task.recurrence?.takeIf { completed }?.let {
            RepeatingTasks.next(
                task.due,
                task.start,
                it,
                LocalDate.now(clock.withZone(ZoneId.systemDefault()))
            )
        }
        val updated = if (next != null) {
            task.copy(
                due = next.due,
                start = next.start,
                recurrence = next.recurrence,
                dirtyFields = task.dirtyFields or REPEAT_FIELDS,
                modifiedAt = now
            )
        } else {
            task.copy(
                completed = completed,
                completedAt = if (completed) now else null,
                dirtyFields = task.dirtyFields or TaskField.COMPLETION.bit,
                modifiedAt = now
            )
        }
        tasks.update(updated)
        changed(task)
    }

    /** Puts back a task as it was before a change, for Undo; the server gets that state. */
    suspend fun restore(previous: TaskEntity) {
        val current = tasks.get(previous.id) ?: return
        tasks.update(
            previous.copy(
                ics = current.ics,
                etag = current.etag,
                dirtyFields = current.dirtyFields or previous.dirtyFields,
                modifiedAt = clock.instant()
            )
        )
        changed(previous)
    }

    /**
     * Adds a task at the end of [listHref] (RF-03); blank titles are ignored. [details] fills in
     * the other fields before it is saved, so it is never seen half made.
     */
    suspend fun create(
        listHref: String,
        title: String,
        parentUid: String? = null,
        details: (TaskEntity) -> TaskEntity = { it }
    ): Long? {
        val summary = title.trim()
        val accountId = session.activeAccount.first()?.id
        return if (summary.isEmpty() ||
            accountId == null
        ) {
            null
        } else {
            insert(accountId, listHref, summary, parentUid, details)
        }
    }

    private suspend fun insert(
        accountId: Long,
        listHref: String,
        summary: String,
        parentUid: String?,
        details: (TaskEntity) -> TaskEntity
    ): Long {
        val uid = UUID.randomUUID().toString()
        val task = TaskEntity(
            accountId = accountId,
            listHref = listHref,
            href = listHref + uid + ".ics",
            uid = uid,
            summary = summary,
            parentUid = parentUid,
            modifiedAt = clock.instant(),
            dirtyFields = TaskField.toBits(TaskField.entries.toSet())
        )
        val id = tasks.insert(details(task))
        queue.enqueue(accountId, id, QueuedOperation.CreateTask)
        scheduler.requestSync()
        return id
    }

    private suspend fun changed(task: TaskEntity) {
        queue.enqueue(task.accountId, task.id, QueuedOperation.UpdateTask)
        scheduler.requestSync()
    }

    /** Due dates are local text, so "today" is the device's local date. */
    private companion object {
        val REPEAT_FIELDS = TaskField.toBits(
            setOf(TaskField.DUE, TaskField.START, TaskField.RECURRENCE)
        )
    }

    private fun tomorrow(day: DayZone): String = day.date.plusDays(1).toString()
}

/** How many tasks were completed during [day], from midnight to midnight in its zone. */
private fun SmartListDao.completedOn(accountId: Long, day: DayZone): Flow<Int> =
    observeCompletedBetween(
        accountId,
        from = day.date.atStartOfDay(day.zone).toInstant(),
        until = day.date.plusDays(1).atStartOfDay(day.zone).toInstant()
    )
