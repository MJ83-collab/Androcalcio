package it.androcalcio.engine

import it.androcalcio.data.Player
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
        val d = Istruzioni.decodifica("M:|L:9=99/99")
        assertEquals(Istruzioni.DY_MAX to Istruzioni.DX_MAX, d.libera[9L])
    }

    @Test fun chiavePerSquadra() = assertEquals("istruzioni_12", Istruzioni.chiave(12))

    private fun g(id: Long, role: String = "D", ov: Int = 70, en: Int = 50, ag: Int = 50) =
        Player(id = id, teamId = 1, name = "G$id", role = role, age = 25, overall = ov, morale = 70,
            salary = 1000, nationality = "IT", en = en, ag = ag)

    @Test fun senzaIstruzioniNessunEffetto() {
        assertEquals(Istruzioni.Effetto(), Istruzioni.effetto(Istruzioni.Dati(), listOf(g(1)), listOf(g(101))))
    }

    @Test fun marcaturaPiuForteConMarcatoreDuroEMarcatoForte() {
        val debole = Istruzioni.effetto(Istruzioni.conMarcatura(Istruzioni.Dati(), 1, 101), listOf(g(1, en = 30, ag = 30)), listOf(g(101, ov = 50)))
        val forte = Istruzioni.effetto(Istruzioni.conMarcatura(Istruzioni.Dati(), 1, 101), listOf(g(1, en = 95, ag = 95)), listOf(g(101, ov = 90)))
        assertTrue(forte.attaccoAvversario < debole.attaccoAvversario)
        assertTrue(forte.attaccoAvversario >= 1 - Istruzioni.MARCA_MAX)
        assertEquals(1 - Istruzioni.MARCA_COSTO, forte.attacco, 1e-9)
    }

    @Test fun marcaturaSenzaMarcatoInCampoNonConta() {
        val e = Istruzioni.effetto(Istruzioni.conMarcatura(Istruzioni.Dati(), 1, 999), listOf(g(1)), listOf(g(101)))
        assertEquals(Istruzioni.Effetto(), e)
    }

    @Test fun posizioneLiberaSpostaAttaccoEDifesa() {
        val e = Istruzioni.effetto(Istruzioni.conLibera(Istruzioni.Dati(), 1, 2, 1), listOf(g(1, role = "C")), emptyList())
        assertEquals(1.02, e.attacco, 1e-9)
        assertEquals(0.98, e.difesa, 1e-9)
        // il portiere non si sposta
        val p = Istruzioni.effetto(Istruzioni.conLibera(Istruzioni.Dati(), 1, 2, 0), listOf(g(1, role = "P")), emptyList())
        assertEquals(Istruzioni.Effetto(), p)
    }

    @Test fun maiOltreIlTetto() {
        var d = Istruzioni.Dati()
        val mio = (1L..11L).map { g(it, role = "C", en = 99, ag = 99) }
        val avv = (101L..111L).map { g(it, ov = 99) }
        d = Istruzioni.conMarcatura(d, 1, 101); d = Istruzioni.conMarcatura(d, 2, 102)
        mio.forEach { d = Istruzioni.conLibera(d, it.id, -2, 0) }
        val e = Istruzioni.effetto(d, mio, avv)
        val max = Istruzioni.MAX_EFFETTO + 1e-9
        listOf(e.attacco, e.difesa, e.attaccoAvversario).forEach { assertTrue(kotlin.math.abs(it - 1) <= max) }
        // attacco finale: effetto proprio per la marcatura dell'altra, anche lui entro il tetto
        assertEquals(1 - Istruzioni.MAX_EFFETTO, Istruzioni.attacco(e, e), 1e-9)
    }

    @Test fun lePosizioniLibereArrivanoOvunqueNelCampo() {
        // Marco 09/12: un giocatore si può portare dietro le punte o davanti alla difesa, non solo di 2 passi
        assertTrue(Istruzioni.DY_MAX * 0.08 >= 0.6 && Istruzioni.DX_MAX * 0.12 >= 0.6)
        val d = Istruzioni.conLibera(Istruzioni.Dati(), 3, 5, -4)
        assertEquals(5 to -4, d.libera[3L])
        assertEquals(d.libera, Istruzioni.decodifica(Istruzioni.codifica(d)).libera)
    }
}
