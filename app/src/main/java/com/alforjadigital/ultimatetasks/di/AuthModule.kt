// SPDX-FileCopyrightText: 2026 UltimateTasks contributors
// SPDX-License-Identifier: GPL-3.0-or-later

package com.alforjadigital.ultimatetasks.di

import com.alforjadigital.ultimatetasks.data.auth.AccountSession
import com.alforjadigital.ultimatetasks.data.auth.AndroidKeystoreCipher
import com.alforjadigital.ultimatetasks.data.auth.SecretCipher
import com.alforjadigital.ultimatetasks.data.remote.CredentialsProvider
import dagger.Binds
import dagger.Module
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent

@Module
@InstallIn(SingletonComponent::class)
abstract class AuthModule {
    /** Credentials are encrypted with a key that lives in Android Keystore. */
    @Binds
    abstract fun secretCipher(cipher: AndroidKeystoreCipher): SecretCipher

    /** Network clients read the signed-in account's app password from the session. */
    @Binds
    abstract fun credentials(session: AccountSession): CredentialsProvider
}
