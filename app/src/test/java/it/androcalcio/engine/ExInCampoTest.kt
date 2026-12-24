package it.androcalcio.engine

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class ExInCampoTest {
    private val base = ExInCampo.daStatistiche(7L, listOf(Triple(1L, 30, 5), Triple(1L, 32, 4), Triple(2L, 10, 0), Triple(3L, 2, 0)))

    @Test fun salvataggioAndataERitorno() {
        assertEquals(base, ExInCampo.decode(ExInCampo.encode(base), 7L))
        assertNull("altro club: si riparte", ExInCampo.decode(ExInCampo.encode(base), 8L))
        assertNull(ExInCampo.decode(null, 7L)); assertNull(ExInCampo.decode("", 7L))
    }

    @Test fun laMemoriaCresceConLePartite() {
        val m = ExInCampo.dopoPartita(base, listOf(2L, 9L), listOf(9L, 9L))
        assertEquals(ExInCampo.Ricordo(11, 0), m.giocatori[2L]); assertEquals(ExInCampo.Ricordo(1, 2), m.giocatori[9L])
        assertEquals(ExInCampo.Ricordo(62, 9), m.giocatori[1L])
    }

    @Test fun riconosceGliExEAccoglienza() {
        val loro = listOf(3L to "Ugo Neri", 2L to "Aldo Bianchi", 1L to "Marco Rossi", 50L to "Mai Visto")
        val ex = ExInCampo.trova(base, loro, false)
        assertEquals(listOf("Rossi", "Bianchi"), ex.map { it.nome })
        assertEquals(listOf(ExInCampo.Accoglienza.APPLAUSI, ExInCampo.Accoglienza.TIEPIDA), ex.map { it.accoglienza })
        assertTrue(ExInCampo.trova(base, loro, true).all { it.accoglienza == ExInCampo.Accoglienza.FISCHI })
        assertEquals("chi è solo in prestito resta nostro", listOf("Bianchi"), ExInCampo.trova(base, loro, false, setOf(1L)).map { it.nome })
    }

    @Test fun iTifosiCambianoAlMassimoDiUno() {
        val b = ExInCampo.trova(base, listOf(1L to "Marco Rossi"), false)
        assertEquals(-1, ExInCampo.tifosi(b, true, false, true)); assertEquals(1, ExInCampo.tifosi(b, false, true, true))
        assertEquals(0, ExInCampo.tifosi(b, false, true, false)); assertEquals(0, ExInCampo.tifosi(emptyList(), false, false, true))
    }

    @Test fun ilGiornaleSiRilegge() {
        val e = ExInCampo.trova(base, listOf(1L to "Marco Rossi"), false).first()
        val g = Giornale.crea("Varese", "Lecco", 0, 1, false, listOf("Verdi" to 6.0)).copy(titolo = ExInCampo.titolo(e, "Varese", kotlin.random.Random(1)),
            spalla = ExInCampo.spalla(e, true, false, kotlin.random.Random(1)))
        assertEquals(g.spalla, Giornale.decode(Giornale.encode(g))!!.spalla)
    }
}
