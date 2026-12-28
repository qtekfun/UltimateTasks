// SPDX-FileCopyrightText: 2026 UltimateTasks contributors
// SPDX-License-Identifier: GPL-3.0-or-later

package com.alforjadigital.ultimatetasks.data.task

import com.alforjadigital.ultimatetasks.data.auth.AccountSession
import com.alforjadigital.ultimatetasks.data.local.entity.AccountEntity
import com.alforjadigital.ultimatetasks.data.local.entity.TaskListEntity
import com.alforjadigital.ultimatetasks.data.local.inMemoryDatabase
import com.alforjadigital.ultimatetasks.data.settings.AppSettings
import com.alforjadigital.ultimatetasks.data.settings.SettingsRepository
import com.alforjadigital.ultimatetasks.data.time.DayZone
import com.alforjadigital.ultimatetasks.data.time.LocalDay
import com.alforjadigital.ultimatetasks.domain.quickadd.QuickPart
import com.alforjadigital.ultimatetasks.domain.quickadd.QuickTask
import com.alforjadigital.ultimatetasks.domain.task.SharedTask
import com.alforjadigital.ultimatetasks.sync.engine.SyncScheduler
import com.alforjadigital.ultimatetasks.sync.queue.FixedRandom
import com.alforjadigital.ultimatetasks.sync.queue.MutableClock
import com.alforjadigital.ultimatetasks.sync.queue.OperationQueue
import io.mockk.coEvery
import io.mockk.every
import io.mockk.mockk
import io.mockk.verify
import java.time.LocalDate
import java.time.ZoneOffset
import java.util.Locale
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.test.runTest
import org.junit.jupiter.api.AfterEach
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertFalse
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.Test

class QuickAddTest {
    private val db = inMemoryDatabase()
    private val clock = MutableClock()
    private val scheduler = mockk<SyncScheduler>(relaxed = true)
    private val account = MutableStateFlow<AccountEntity?>(null)
    private val session = mockk<AccountSession> {
        every { activeAccount } returns account
        coEvery { restore() } answers { account.value }
    }
    private val prefs = MutableStateFlow(AppSettings())
    private val settings = mockk<SettingsRepository> { every { settings } returns prefs }
    private val repository = TaskRepository(
        db,
        session,
        OperationQueue(db, clock, FixedRandom(0.5)),
        scheduler,
        clock,
        object : LocalDay {
            override val changes = flowOf(DayZone(LocalDate.EPOCH, ZoneOffset.UTC))
        }
    )
    private val quickAdd =
        QuickAdd(session, repository, WritableLists(session, repository, settings), clock)

    @AfterEach
    fun close() = db.close()

    private suspend fun signIn(vararg lists: TaskListEntity): Long {
        val id = db.accountDao().insert(
            AccountEntity(serverUrl = "https://c.example/", userId = "ana", displayName = "Ana")
        )
        account.value = db.accountDao().get(id)
        db.taskListDao().upsert(lists.map { it.copy(accountId = id) })
        return id
    }

    private fun list(name: String, writable: Boolean = true) = TaskListEntity(
        accountId = 0,
        href = "/$name/",
        name = name,
        writable = writable
    )

    private suspend fun only(accountId: Long, list: String) =
        db.taskDao().inList(accountId, list).single()

    @Test
    fun `saves everything read from the line and asks for a sync`() = runTest {
        val id = signIn(list("a"))
        assertTrue(quickAdd.add(quickAdd.parse("Call Ana every monday at 9 #work !!")))
        val task = only(id, "/a/")
        assertEquals("Call Ana", task.summary)
        assertEquals("2026-10-05T09:00", task.due)
        assertEquals("FREQ=WEEKLY;BYDAY=MO", task.recurrence)
        assertEquals(5, task.priority)
        assertEquals(listOf("work"), task.tags)
        verify { scheduler.requestSync() }
    }

    @Test
    fun `goes to the chosen list, else the default, else the first that can be written`() =
        runTest {
            val id = signIn(list("a", writable = false), list("b"), list("c"))
            quickAdd.add(QuickTask("first"))
            assertEquals("first", only(id, "/b/").summary)
            prefs.value = AppSettings(defaultList = "/c/")
            quickAdd.add(QuickTask("default"))
            assertEquals("default", only(id, "/c/").summary)
        }

    @Test
    fun `keeps the notes and link of a selected text`() = runTest {
        val id = signIn(list("a"), list("b"))
        quickAdd.add(QuickTask("x"), "/b/", SharedTask("x", "more", "https://example.com"))
        val task = only(id, "/b/")
        assertEquals("more", task.notes)
        assertEquals("https://example.com", task.url)
    }

    @Test
    fun `adds nothing without a title, an account or a list`() = runTest {
        assertFalse(quickAdd.add(QuickTask("x")))
        signIn(list("a", writable = false))
        assertFalse(quickAdd.add(QuickTask("x")))
        assertFalse(quickAdd.add(QuickTask(" "), "/a/"))
    }

    @Test
    fun `reads numeric dates as the country writes them`() {
        val before = Locale.getDefault()
        try {
            Locale.setDefault(Locale.US)
            assertEquals("2026-12-10", quickAdd.parse("x 12/10/2026").due)
            Locale.setDefault(Locale.forLanguageTag("es-ES"))
            assertEquals("2026-10-12", quickAdd.parse("x 12/10/2026").due)
            assertEquals(null, quickAdd.parse("x 12/10/2026", setOf(QuickPart.DATE)).due)
        } finally {
            Locale.setDefault(before)
        }
    }
}
