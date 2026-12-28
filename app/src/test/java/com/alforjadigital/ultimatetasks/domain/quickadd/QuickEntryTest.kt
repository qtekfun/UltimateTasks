// SPDX-FileCopyrightText: 2026 UltimateTasks contributors
// SPDX-License-Identifier: GPL-3.0-or-later

package com.alforjadigital.ultimatetasks.domain.quickadd

import java.time.LocalDateTime
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Test
import org.junit.jupiter.params.ParameterizedTest
import org.junit.jupiter.params.provider.CsvSource
import org.junit.jupiter.params.provider.ValueSource

class QuickEntryTest {
    /** A Thursday, at 10:00. */
    private val now = LocalDateTime.parse("2026-10-01T10:00:30")

    private fun parse(line: String, monthFirst: Boolean = false, vararg off: QuickPart) =
        QuickEntry.parse(line, now, monthFirst, off.toSet())

    @Test
    fun `reads everything in one line`() {
        assertEquals(
            QuickTask("llamar al dentista", "2026-10-02T10:00", null, 5, listOf("salud")),
            parse("llamar al dentista mañana 10h #salud !!")
        )
        assertEquals(
            QuickTask("call the dentist", "2026-10-02T10:00", null, 1, listOf("health", "me")),
            parse("call the dentist tomorrow at 10 #health #me #health !!!")
        )
    }

    @ParameterizedTest
    @CsvSource(
        "x hoy, 2026-10-01",
        "x para mañana, 2026-10-02",
        "x pasado mañana, 2026-10-03",
        "x the day after tomorrow, 2026-10-03",
        "x el lunes, 2026-10-05",
        "x el sábado, 2026-10-03",
        "x next friday, 2026-10-02",
        "x el jueves, 2026-10-08",
        "x en 3 días, 2026-10-04",
        "x in a week, 2026-10-08",
        "x dentro de un mes, 2026-11-01",
        "x el 12 de octubre, 2026-10-12",
        "x 3 marzo, 2027-03-03",
        "x 3 de marzo de 2028, 2028-03-03",
        "x on october 12, 2026-10-12",
        "x el 12/11, 2026-11-12",
        "x 12/11/27, 2027-11-12",
        "x 12/11/2027, 2027-11-12"
    )
    fun `reads dates`(line: String, due: String) {
        assertEquals(QuickTask("x", due), parse(line))
    }

    @ParameterizedTest
    @CsvSource(
        // Today when the time is still to come, else tomorrow.
        "x a las 11, 2026-10-01T11:00",
        "x a las 9, 2026-10-02T09:00",
        "x a las 5 de la tarde, 2026-10-01T17:00",
        "x 9:30, 2026-10-02T09:30",
        "x at 5 pm, 2026-10-01T17:00",
        "x 5PM, 2026-10-01T17:00",
        "x 12 am, 2026-10-02T00:00",
        "x 12 pm, 2026-10-01T12:00",
        "x mañana a las 8 de la mañana, 2026-10-02T08:00",
        "x el lunes 18:15, 2026-10-05T18:15",
        "x en 2 horas, 2026-10-01T12:00",
        "x in 30 min, 2026-10-01T10:30"
    )
    fun `reads times`(line: String, due: String) {
        assertEquals(QuickTask("x", due), parse(line))
    }

    @ParameterizedTest
    @CsvSource(
        "x todos los días, 2026-10-01, FREQ=DAILY",
        "x cada día a las 9, 2026-10-02T09:00, FREQ=DAILY",
        "x cada 2 semanas, 2026-10-01, FREQ=WEEKLY;INTERVAL=2",
        "x every month, 2026-10-01, FREQ=MONTHLY",
        "x cada año el 12 de octubre, 2026-10-12, FREQ=YEARLY",
        "x todos los lunes, 2026-10-05, FREQ=WEEKLY;BYDAY=MO",
        "x todos los sábados, 2026-10-03, FREQ=WEEKLY;BYDAY=SA",
        "x every thursday at 9, 2026-10-08T09:00, FREQ=WEEKLY;BYDAY=TH",
        "x every thursday at 11, 2026-10-01T11:00, FREQ=WEEKLY;BYDAY=TH",
        "x entre semana, 2026-10-01, 'FREQ=WEEKLY;BYDAY=MO,TU,WE,TH,FR'"
    )
    fun `reads repetitions and starts on their first day`(line: String, due: String, rule: String) {
        assertEquals(QuickTask("x", due, rule), parse(line))
    }

    @ParameterizedTest
    @ValueSource(
        strings = [
            "comprar 2 libros",
            "1/2 kg de harina",
            "leer https://example.com/2026/10/12#today",
            "correr por la mañana",
            "cena el 31 de febrero",
            "capítulo 25:00",
            "fiesta a las 12 de la noche",
            "cada 0 días",
            "issue #42",
            "¡hola!",
            "comprar hoyas",
            "mañana",
            "#casa !!"
        ]
    )
    fun `leaves anything unclear in the title`(line: String) {
        assertEquals(QuickTask(line), parse(line))
    }

    @Test
    fun `day or month first`() {
        assertEquals("2026-12-10", parse("x 10/12/2026").due)
        assertEquals("2026-10-12", parse("x 10/12/2026", monthFirst = true).due)
        assertEquals("2026-10-12", parse("x on 10/12", monthFirst = true).due)
    }

    @Test
    fun `parts turned off stay in the title`() {
        val line = "x cada lunes #casa !"
        assertEquals(
            QuickTask("x cada lunes", null, null, 9, listOf("casa")),
            parse(line, off = arrayOf(QuickPart.DATE))
        )
        assertEquals(
            QuickTask("x cada lunes", null, null, 9, listOf("casa")),
            parse(line, off = arrayOf(QuickPart.REPEAT))
        )
        assertEquals(
            QuickTask("x #casa !", "2026-10-05", "FREQ=WEEKLY;BYDAY=MO"),
            parse(line, off = arrayOf(QuickPart.TAGS, QuickPart.PRIORITY))
        )
    }
}
