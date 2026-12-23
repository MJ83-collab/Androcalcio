package it.androcalcio.engine

import org.junit.Assert.*
import org.junit.Test

/** Lavoro 114: attese e scadenze in giorni. */
class AtteseGiorniTest {
    @Test fun eventiDelClub() {
        assertEquals(0, Iniziative.attesa(null, 20_000))
        assertEquals(28, Iniziative.attesa(20_000, 20_000))
        assertEquals(7, Iniziative.attesa(20_000, 20_021))
        assertEquals(0, Iniziative.attesa(20_000, 20_100))
        assertEquals(0, Iniziative.attesa(20_000, 19_000))
        // valore vecchio: stagione 2026, giornata 5
        val g = DateGiornate.data(2026, 5).toEpochDay()
        assertEquals(28, Iniziative.attesa(202605, g))
    }

    @Test fun missioni() {
        assertEquals(21, Missioni.giorniRimasti(3))
        assertEquals(3, Missioni.giorniRimasti(Missioni.inGiorni(3)))
    }
}
