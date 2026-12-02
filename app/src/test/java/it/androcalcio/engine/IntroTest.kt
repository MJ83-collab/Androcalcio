package it.androcalcio.engine

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

/** Intro: durata, palla in rete al gol, tappe in ordine, titolo alla fine. */
class IntroTest {
    @Test fun dieciSecondiAlMassimo() { assertTrue(Intro.DURATA <= 10f) }

    @Test fun pallaInReteAlGol() {
        val p = Intro.lungo(Intro.PALLA, Intro.GOL)
        assertTrue(p.x >= 1f)
        assertTrue(p.y in 0.44f..0.56f)   // dentro i pali
    }

    @Test fun tappeInOrdineEDentroIlTempo() {
        (listOf(Intro.PALLA) + Intro.GIOCATORI.map { it.tappe }).forEach { l ->
            l.zipWithNext().forEach { (a, b) -> assertTrue(a.t < b.t) }
            assertTrue(l.last().t <= Intro.DURATA)
        }
    }

    @Test fun interpolazione() {
        val l = listOf(Intro.Tappa(0f, 0f, 0f), Intro.Tappa(2f, 1f, 0.5f, 1f))
        assertEquals(0.5f, Intro.lungo(l, 1f).x, 1e-4f)
        assertEquals(1f, Intro.lungo(l, 5f).x, 1e-4f)
        assertEquals(0f, Intro.lungo(l, -1f).x, 1e-4f)
    }

    @Test fun titoloEntraDopoLAzione() {
        assertEquals(0f, Intro.titolo(5f), 0f)
        assertEquals(1f, Intro.titolo(Intro.INIZIO_TITOLO + 1f), 0f)
        assertTrue(Intro.ANNUNCIO > Intro.INIZIO_TITOLO)
    }
}
