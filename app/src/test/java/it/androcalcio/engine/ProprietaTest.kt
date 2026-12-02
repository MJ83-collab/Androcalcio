package it.androcalcio.engine

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import kotlin.random.Random

/** Proprietà della società: valori di partenza, testo salvato, parametri sempre 0..100. */
class ProprietaTest {

    @Test fun inizialeSempreUgualePerLaStessaSquadra() {
        assertEquals(Proprieta.iniziale(42, 1.3), Proprieta.iniziale(42, 1.3))
    }

    @Test fun parametriSempreTra0e100() {
        for (id in 1L..500L) for (r in listOf(0.6, 1.0, 1.4, 2.0)) {
            val d = Proprieta.iniziale(id, r)
            listOf(d.ricchezza, d.pazienza, d.ambizione, d.conti, d.vivaio, d.affidabilita).forEach {
                assertTrue(it in Proprieta.MIN..Proprieta.MAX)
            }
        }
    }

    @Test fun clubRicchiHannnoProprietariPiuRicchiDeiPoveri() {
        val ricchi = (1L..300L).map { Proprieta.iniziale(it, 2.0).ricchezza }.average()
        val poveri = (1L..300L).map { Proprieta.iniziale(it, 0.6).ricchezza }.average()
        assertTrue("ricchi $ricchi, poveri $poveri", ricchi > poveri + 30)
    }

    @Test fun tuttiITipiCompaionoNelleCarriere() {
        val visti = (1L..2000L).flatMap { id -> listOf(0.6, 1.0, 1.6, 2.0).map { Proprieta.iniziale(id, it).tipo } }.toSet()
        assertEquals(Proprieta.Tipo.values().toSet(), visti)
    }

    @Test fun testoSalvatoESimmetrico() {
        val d = Proprieta.iniziale(7, 1.1)
        assertEquals(d, Proprieta.decodifica(Proprieta.codifica(d)))
    }

    @Test fun testoVuotoORovinatoNonSiLegge() {
        assertNull(Proprieta.decodifica(null))
        assertNull(Proprieta.decodifica(""))
        assertNull(Proprieta.decodifica("FONDO;1;2"))
        assertNull(Proprieta.decodifica("INVENTATO;1;2;3;4;5;6"))
        assertNull(Proprieta.decodifica("FONDO;a;2;3;4;5;6"))
    }

    @Test fun valoriFuoriScalaVengonoCorretti() {
        val d = Proprieta.decodifica("FONDO;150;-5;50;50;50;50")
        assertNotNull(d)
        assertEquals(100, d!!.ricchezza)
        assertEquals(0, d.pazienza)
    }

    @Test fun nuovoProprietarioHaDatiValidi() {
        val d = Proprieta.nuovo(Random(3))
        assertTrue(d.ricchezza in 0..100 && d.pazienza in 0..100)
    }

    @Test fun chiaveDiUnaSquadra() = assertEquals("proprieta_9", Proprieta.chiave(9))
}
