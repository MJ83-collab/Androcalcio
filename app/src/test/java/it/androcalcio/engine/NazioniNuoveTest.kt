package it.androcalcio.engine

import it.androcalcio.data.RoseFisse
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class NazioniNuoveTest {
    @Test fun partecipantiPotenzaDiDue() {
        assertEquals(32, Nazionali.partecipanti(42, 32))
        assertEquals(16, Nazionali.partecipanti(25, 32))
        assertEquals(16, Nazionali.partecipanti(20, 16))
        assertEquals(8, Nazionali.partecipanti(12, 16))
        assertEquals(0, Nazionali.partecipanti(1, 16))
    }

    @Test fun quarantaQuattroNazioni() {
        assertEquals(44, RoseFisse.codes.size)
        assertTrue("Cina" in RoseFisse.codes && "Russia" in RoseFisse.codes)
        assertEquals(RoseFisse.codes.size, RoseFisse.codes.values.toSet().size)   // codici tutti diversi
        assertTrue(Nazionali.EUROPA.size >= 20)
    }

    @Test fun maglieDiverseCasaTrasferta() {
        RoseFisse.codes.keys.forEach { n -> assertTrue(n, Nazionali.colori(n, false).first != Nazionali.colori(n, true).first) }
    }
}
