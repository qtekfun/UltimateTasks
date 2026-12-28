// SPDX-FileCopyrightText: 2026 UltimateTasks contributors
// SPDX-License-Identifier: GPL-3.0-or-later

package com.alforjadigital.ultimatetasks.ui

import android.content.Intent
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.background
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.alforjadigital.ultimatetasks.data.settings.AppSettings
import com.alforjadigital.ultimatetasks.data.settings.OnboardingPrefs
import com.alforjadigital.ultimatetasks.data.settings.SettingsRepository
import com.alforjadigital.ultimatetasks.notify.TaskLink
import com.alforjadigital.ultimatetasks.ui.components.CenteredContent
import com.alforjadigital.ultimatetasks.ui.localnet.LocalNetwork
import com.alforjadigital.ultimatetasks.ui.localnet.LocalNetworkAccess
import com.alforjadigital.ultimatetasks.ui.login.LoginScreen
import com.alforjadigital.ultimatetasks.ui.login.LoginViewModel
import com.alforjadigital.ultimatetasks.ui.navigation.AppNavigation
import com.alforjadigital.ultimatetasks.ui.session.SessionViewModel
import com.alforjadigital.ultimatetasks.ui.theme.ThemeOptions
import com.alforjadigital.ultimatetasks.ui.theme.UltimateTasksTheme
import dagger.hilt.android.AndroidEntryPoint
import javax.inject.Inject

@AndroidEntryPoint
class MainActivity : ComponentActivity() {
    @Inject
    lateinit var settingsRepository: SettingsRepository

    @Inject
    lateinit var onboarding: OnboardingPrefs

    /** A task to open, from a reminder notification (RF-10). */
    private var link by mutableStateOf<Long?>(null)

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        link = TaskLink.from(intent)
        setContent {
            val settings by settingsRepository.settings.collectAsStateWithLifecycle(AppSettings())
            UltimateTasksTheme(
                ThemeOptions(
                    settings.theme,
                    settings.amoled,
                    settings.dynamicColor,
                    settings.style
                )
            ) {
                val sessionViewModel: SessionViewModel = viewModel()
                val session by sessionViewModel.state.collectAsStateWithLifecycle()
                val account = session.account
                val loginViewModel: LoginViewModel = viewModel()
                val login by loginViewModel.state.collectAsStateWithLifecycle()
                when {
                    // Nothing is drawn until stored credentials are loaded (a few milliseconds).
                    !session.ready -> Unit

                    account == null -> CenteredContent(
                        Modifier.background(MaterialTheme.colorScheme.background)
                    ) { LoginScreen(viewModel = loginViewModel) }

                    else -> AppNavigation(
                        accountName = account.displayName,
                        onLogOut = sessionViewModel::logOut,
                        link = link,
                        onLinkOpened = { link = null },
                        onboarding = onboarding
                    )
                }
                // The server the app talks to: the account's, or, while signing in, the polled one.
                val host = when {
                    !session.ready -> null
                    account != null -> LocalNetwork.hostOf(account.serverUrl)
                    login.step != null -> LocalNetwork.hostOf(login.server)
                    else -> null
                }
                LocalNetworkAccess(viewModel(), host)
            }
        }
    }

    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        link = TaskLink.from(intent)
    }
}
