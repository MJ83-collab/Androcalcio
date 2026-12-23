package it.androcalcio.engine

import org.junit.Assert.*
import org.junit.Test

/** Lavoro 112: rientro dalla squalifica. */
class RientroSqualificaTest {
    @Test fun saltaLePrimeNPartite() {
        val turni = listOf(8, 4, 5, 6)   // campionato e coppe, in disordine
        assertEquals(5, Disciplina.turnoRientro(turni, 1))
        assertEquals(8, Disciplina.turnoRientro(turni, 3))
        assertNull(Disciplina.turnoRientro(turni, 4))
        assertNull(Disciplina.turnoRientro(emptyList(), 1))
    }
}
