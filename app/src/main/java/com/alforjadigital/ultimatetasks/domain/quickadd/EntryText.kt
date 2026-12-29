// SPDX-FileCopyrightText: 2026 UltimateTasks contributors
// SPDX-License-Identifier: GPL-3.0-or-later

package com.alforjadigital.ultimatetasks.domain.quickadd

/** What is left of the line while its parts are read: each part understood is cut out. */
internal class EntryText(private var text: String) {
    /**
     * Cuts out the first match of [pattern] that [read] understands and returns what it read.
     * Matches it does not understand (31 February) stay in the title.
     */
    fun <T : Any> take(pattern: Regex, read: (MatchResult) -> T?): T? {
        for (match in pattern.findAll(text)) {
            val value = read(match) ?: continue
            text = text.replaceRange(match.range, " ")
            return value
        }
        return null
    }

    fun <T : Any> takeAll(pattern: Regex, read: (MatchResult) -> T?): List<T> =
        generateSequence { take(pattern, read) }.toList()

    fun title(): String = text.trim().replace(SPACES, " ")

    companion object {
        private val SPACES = Regex("""\s+""")

        /** [pattern] as whole words, never inside a word, a link or a tag. */
        fun words(pattern: String) =
            Regex("""(?<![\p{L}\p{N}#/:.\-])(?:$pattern)(?![\p{L}\p{N}/\-]|:\d)""", IGNORE_CASE)

        private val IGNORE_CASE = RegexOption.IGNORE_CASE
    }
}
