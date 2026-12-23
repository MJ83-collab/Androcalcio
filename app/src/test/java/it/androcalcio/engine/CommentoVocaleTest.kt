package it.androcalcio.engine

import org.junit.Assert.*
import org.junit.Test

class CommentoVocaleTest {
    private fun ev(t: EventType, s: String, min: Int = 10) = MatchEvent(min, t, true, s, 0.5f, 0.5f)

    @Test fun golConNomeERisultato() {
        val f = CommentoVocale.frase(ev(EventType.GOAL, "Gol! Rossi (INT), assist Bianchi"), "Inter", "Milan", 1, 0)!!
        assertTrue(f.contains("Rossi")); assertTrue(f.contains("Inter 1, Milan 0"))
    }
    @Test fun rigoreEdEspulso() {
        assertTrue(CommentoVocale.frase(ev(EventType.GOAL, "Gol su rigore! Verdi (MIL)"), "A", "B", 0, 1)!!.contains("Verdi"))
        assertTrue(CommentoVocale.frase(ev(EventType.RED, "Espulso Neri (INT): fallo"), "A", "B", 0, 0)!!.contains("Neri"))
    }
    @Test fun eventiMinoriBreviENonImportanti() {
        assertEquals("Ammonito Rossi!", CommentoVocale.frase(ev(EventType.YELLOW, "Ammonito Rossi (INT)"), "A", "B", 0, 0))
        assertNotNull(CommentoVocale.frase(ev(EventType.SAVE, "Parata"), "A", "B", 0, 0))
        assertFalse(CommentoVocale.importante(ev(EventType.SAVE, "Parata")))
        assertTrue(CommentoVocale.importante(ev(EventType.GOAL, "Gol!")))
        assertNull(CommentoVocale.frase(ev(EventType.SUB, "Cambio"), "A", "B", 0, 0))
        assertTrue(CommentoVocale.frase(ev(EventType.FULLTIME, "Fine partita 2-1", 90), "A", "B", 2, 1)!!.contains("A 2, B 1"))
    }
}
