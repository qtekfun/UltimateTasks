// SPDX-FileCopyrightText: 2026 UltimateTasks contributors
// SPDX-License-Identifier: GPL-3.0-or-later

package com.alforjadigital.ultimatetasks.data.auth

import com.alforjadigital.ultimatetasks.data.local.entity.AccountEntity
import com.alforjadigital.ultimatetasks.data.local.inMemoryDatabase
import com.alforjadigital.ultimatetasks.data.remote.Credentials
import kotlinx.coroutines.test.runTest
import org.junit.jupiter.api.AfterEach
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertFalse
import org.junit.jupiter.api.Assertions.assertNull
import org.junit.jupiter.api.Test

class CredentialStoreTest {
    private val db = inMemoryDatabase()
    private val store = CredentialStore(db, FakeCipher())

    @AfterEach
    fun close() = db.close()

    private suspend fun account(): Long = db.accountDao().insert(
        AccountEntity(serverUrl = "https://cloud.example.com/", userId = "ana", displayName = "Ana")
    )

    @Test
    fun `saves and loads the credentials of an account`() = runTest {
        val accountId = account()

        store.save(accountId, Credentials("ana", "app-pässwörd-123"))

        val loaded = store.load(accountId)
        assertEquals("ana", loaded?.loginName)
        assertEquals("app-pässwörd-123", loaded?.appPassword)
    }

    @Test
    fun `stores the app password only encrypted`() = runTest {
        val accountId = account()
        val password = "plain-app-password"

        store.save(accountId, Credentials("ana", password))

        val stored = db.credentialsDao().get(accountId)!!
        assertFalse(stored.ciphertext.toString(Charsets.UTF_8).contains(password))
        assertEquals(12, stored.iv.size)
    }

    @Test
    fun `saving again replaces the credentials`() = runTest {
        val accountId = account()
        store.save(accountId, Credentials("ana", "old"))

        store.save(accountId, Credentials("ana", "new"))

        assertEquals("new", store.load(accountId)?.appPassword)
    }

    @Test
    fun `credentials are deleted with their account`() = runTest {
        val accountId = account()
        store.save(accountId, Credentials("ana", "secret"))

        db.accountDao().delete(accountId)

        assertNull(store.load(accountId))
    }
}
