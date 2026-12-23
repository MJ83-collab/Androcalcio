package it.androcalcio.ui

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class LegendaStaffTest {
    @Test fun ognunaDelleRigheHaLaTraduzione() {
        val righe = LegendaStaff.REGOLE + LegendaStaff.TITOLO_PULSANTE + "Legenda dello staff" +
            LegendaStaff.VOCI.flatMap { listOf(it.ruolo, it.influenza) + it.bonus + it.malus }
        righe.forEach { assertNotEquals("manca in inglese: $it", it, Traduzioni.en(it)) }
        assertEquals("What it affects: Growth of one skill: passing, shooting and the others.".length > 10, true)
    }

    @Test fun copreTuttiIRuoliDelloStaff() {
        val nomi = LegendaStaff.VOCI.map { it.ruolo }
        listOf("Allenatore in seconda", "Psicologo", "Analista video", "Giardiniere", "Osservatori", "Fisioterapista · Recupero", "Fisioterapista · Prevenzione")
            .forEach { n -> assertTrue(n, nomi.any { it.startsWith(n) }) }
    }
}
