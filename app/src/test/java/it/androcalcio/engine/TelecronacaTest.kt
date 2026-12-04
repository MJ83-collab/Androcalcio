package it.androcalcio.engine

import org.junit.Assert.*
import org.junit.Test

class TelecronacaTest {
    private fun ev(t: EventType, s: String, min: Int = 10) = MatchEvent(min, t, true, s, 0.5f, 0.5f)

    @Test fun golConNomeERisultato() {
        val f = Telecronaca.frase(ev(EventType.GOAL, "Gol! Rossi (INT), assist Bianchi"), "Inter", "Milan", 1, 0)!!
        assertTrue(f.contains("Rossi")); assertTrue(f.contains("Inter 1, Milan 0"))
    }
    @Test fun rigoreEdEspulso() {
        assertTrue(Telecronaca.frase(ev(EventType.GOAL, "Gol su rigore! Verdi (MIL)"), "A", "B", 0, 1)!!.contains("Verdi"))
        assertTrue(Telecronaca.frase(ev(EventType.RED, "Espulso Neri (INT): fallo"), "A", "B", 0, 0)!!.contains("Neri"))
    }
    @Test fun eventiMinoriSenzaCommento() {
        assertNull(Telecronaca.frase(ev(EventType.YELLOW, "Giallo"), "A", "B", 0, 0))
        assertNull(Telecronaca.frase(ev(EventType.SAVE, "Parata"), "A", "B", 0, 0))
        assertTrue(Telecronaca.frase(ev(EventType.FULLTIME, "Fine partita 2-1", 90), "A", "B", 2, 1)!!.contains("A 2, B 1"))
    }
}
