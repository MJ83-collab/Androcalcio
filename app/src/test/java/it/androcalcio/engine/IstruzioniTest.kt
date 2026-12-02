package it.androcalcio.engine

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

/** Istruzioni in più: marcatura a uomo, posizione libera, pulizia e testo salvato. */
class IstruzioniTest {

    @Test fun marcaturaMassimoDueMarcatori() {
        var d = Istruzioni.Dati()
        d = Istruzioni.conMarcatura(d, 1, 101)
        d = Istruzioni.conMarcatura(d, 2, 102)
        d = Istruzioni.conMarcatura(d, 3, 103)
        assertEquals(setOf(1L, 2L), d.marca.keys)
        // chi marca già può cambiare avversario
        d = Istruzioni.conMarcatura(d, 1, 104)
        assertEquals(104L, d.marca[1L])
        // si toglie con null e si libera un posto
        d = Istruzioni.conMarcatura(d, 1, null)
        d = Istruzioni.conMarcatura(d, 3, 103)
        assertEquals(setOf(2L, 3L), d.marca.keys)
    }

    @Test fun liberaRestaNeiLimitiETogliConZero() {
        var d = Istruzioni.conLibera(Istruzioni.Dati(), 5, 9, -9)
        assertEquals(Istruzioni.DY_MAX to -Istruzioni.DX_MAX, d.libera[5L])
        assertTrue(d.haIstruzioni(5))
        d = Istruzioni.conLibera(d, 5, 0, 0)
        assertFalse(d.haIstruzioni(5))
        assertTrue(d.vuoto)
    }

    @Test fun pulisciToglieChiNonEInRosa() {
        var d = Istruzioni.conMarcatura(Istruzioni.Dati(), 1, 101)
        d = Istruzioni.conLibera(d, 2, 1, 0)
        val p = Istruzioni.pulisci(d, setOf(2L))
        assertTrue(p.marca.isEmpty())
        assertEquals(setOf(2L), p.libera.keys)
    }

    @Test fun codificaEDecodificaTornanoUguali() {
        var d = Istruzioni.conMarcatura(Istruzioni.Dati(), 1, 101)
        d = Istruzioni.conMarcatura(d, 2, 102)
        d = Istruzioni.conLibera(d, 7, -2, 1)
        d = Istruzioni.conLibera(d, 8, 1, -1)
        assertEquals(d, Istruzioni.decodifica(Istruzioni.codifica(d)))
        assertEquals(Istruzioni.Dati(), Istruzioni.decodifica(Istruzioni.codifica(Istruzioni.Dati())))
    }

    @Test fun testoVuotoOGuastoDaDatiVuoti() {
        assertTrue(Istruzioni.decodifica(null).vuoto)
        assertTrue(Istruzioni.decodifica("").vuoto)
        assertTrue(Istruzioni.decodifica("M:x>y|L:a=b/c").vuoto)
    }

    @Test fun decodificaTieneIValoriNeiLimiti() {
        val d = Istruzioni.decodifica("M:|L:9=7/5")
        assertEquals(Istruzioni.DY_MAX to Istruzioni.DX_MAX, d.libera[9L])
    }

    @Test fun chiavePerSquadra() = assertEquals("istruzioni_12", Istruzioni.chiave(12))
}
