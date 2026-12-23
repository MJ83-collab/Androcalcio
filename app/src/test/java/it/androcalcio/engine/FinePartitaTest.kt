package it.androcalcio.engine

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class FinePartitaTest {
    @Test
    fun esitoDalRisultato() {
        assertEquals(FinePartita.Esito.VITTORIA, FinePartita.esito(2, 1))
        assertEquals(FinePartita.Esito.PAREGGIO, FinePartita.esito(1, 1))
        assertEquals(FinePartita.Esito.SCONFITTA, FinePartita.esito(0, 3))
    }

    @Test
    fun derbyEContestazione() {
        assertTrue(FinePartita.giudizioTifosi(1, 0, true, 50).contains("derby"))
        assertTrue(FinePartita.giudizioTifosi(0, 4, false, 50).startsWith("Contestazione"))
    }

    @Test
    fun repartoPeggiore() {
        assertEquals("la difesa", FinePartita.repartoPeggiore(listOf("D" to 5.0, "D" to 5.5, "A" to 7.0)))
        assertNull(FinePartita.repartoPeggiore(listOf("D" to 6.0, "A" to 7.0)))
    }

    @Test
    fun conferenzaTreRisposteEffettoLimitato() {
        val d = FinePartita.domande("Noi", "Loro", 2, 0, true, "Rossi")
        assertEquals(3, d.size)
        assertTrue(d.all { it.risposte.size == 3 })
        val (m, t) = FinePartita.effetto(d.map { it.risposte[0] })
        assertTrue(m in -5..5 && t in -5..5)
        assertEquals(2, FinePartita.domande("Noi", "Loro", 0, 0, false, null).size)
    }
}
