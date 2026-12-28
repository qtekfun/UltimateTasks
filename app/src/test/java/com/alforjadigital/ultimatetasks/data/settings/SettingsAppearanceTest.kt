// SPDX-FileCopyrightText: 2026 UltimateTasks contributors
// SPDX-License-Identifier: GPL-3.0-or-later

package com.alforjadigital.ultimatetasks.data.settings

import androidx.core.content.edit
import app.cash.turbine.test
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.runTest
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Test

class SettingsAppearanceTest {
    private val preferences = FakePreferences()
    private val repository = SettingsRepository(preferences)

    @Test
    fun `home layout and style start as grid and serene and change on their own`() = runTest {
        repository.settings.test {
            val initial = awaitItem()
            assertEquals(HomeLayout.GRID to AppStyle.SERENE, initial.homeLayout to initial.style)
            repository.setHomeLayout(HomeLayout.TODAY_FIRST)
            val moved = awaitItem()
            assertEquals(
                HomeLayout.TODAY_FIRST to AppStyle.SERENE,
                moved.homeLayout to moved.style
            )
            repository.setStyle(AppStyle.EXPRESSIVE)
            val styled = awaitItem()
            assertEquals(
                HomeLayout.TODAY_FIRST to AppStyle.EXPRESSIVE,
                styled.homeLayout to styled.style
            )
        }
        // A new instance reads what was saved.
        val reopened = SettingsRepository(preferences).settings.first()
        assertEquals(HomeLayout.TODAY_FIRST, reopened.homeLayout)
        assertEquals(AppStyle.EXPRESSIVE, reopened.style)
    }

    @Test
    fun `unknown saved values read as the defaults`() = runTest {
        preferences.edit {
            putString("home_layout", "CALENDAR")
            putString("style", "NEON")
        }
        val settings = repository.settings.first()
        assertEquals(HomeLayout.GRID, settings.homeLayout)
        assertEquals(AppStyle.SERENE, settings.style)
    }
}
