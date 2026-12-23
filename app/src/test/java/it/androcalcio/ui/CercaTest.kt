package it.androcalcio.ui

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class CercaTest {
    @Test fun senzaAccentiEMinuscole() {
        assertEquals("nicolo barella", normalizzaRicerca("  Nicolò BARELLA "))
        assertTrue(normalizzaRicerca("Atlético Madrid").contains(normalizzaRicerca("atletico")))
    }
}
