package it.androcalcio.engine

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class SoccorsiTest {
    private val c = Soccorsi.Caso.SEMBRA_GRAVE
    private val g = Soccorsi.Caso.GRAVE

    @Test fun barellaArrivaDallaLineaLateraleEPortaFuori() {
        val b0 = Soccorsi.barella(0.4f, 0.3f, g, 0f)!!
        assertEquals(Soccorsi.BORDO, b0.second, 0.001f)          // parte da bordo campo
        assertTrue(b0.third)                                      // sollevata
        val cure = Soccorsi.barella(0.4f, 0.3f, g, (Soccorsi.ARRIVO + Soccorsi.CURE) / 2f)!!
        assertTrue(!cure.third && kotlin.math.abs(cure.second - 0.3f) < 0.03f)   // a terra accanto al giocatore
        val fuori = Soccorsi.barella(0.4f, 0.3f, g, Soccorsi.USCITA)!!
        assertTrue(fuori.second >= 1f)                            // oltre la linea
        assertNull(Soccorsi.barella(0.4f, 0.3f, g, Soccorsi.FINE_GRAVE + 0.1f))
        assertEquals(2, Soccorsi.medici(0.4f, 0.3f, g, 1f).size)
    }

    @Test fun sembraGraveRientraSoloDopoIlCenno() {
        assertEquals(0.4f to 0.3f, Soccorsi.ferito(0.4f, 0.3f, c, 1f))           // a terra
        val attesa = Soccorsi.ferito(0.4f, 0.3f, c, Soccorsi.RIENTRO - 1f)!!
        assertTrue(attesa.second > 1f)                                              // fuori dal campo
        assertNull(Soccorsi.ferito(0.4f, 0.3f, c, Soccorsi.RIENTRO + 0.1f))       // torna a giocare
        assertEquals("RIENTRA IN CAMPO", Soccorsi.scritta(c, Soccorsi.RIENTRO + 0.5f))
        assertEquals(Arbitri.Gesto.PUNIZIONE, Soccorsi.gesto(c, Soccorsi.RIENTRO + 0.5f))
        assertNull(Soccorsi.scritta(g, Soccorsi.RIENTRO + 0.5f))                   // il grave non rientra
        assertTrue(Soccorsi.RIENTRO > Soccorsi.FERMO)                               // rientra a gioco ripreso
    }

    @Test fun gravePortatoViaInBarella() {
        assertTrue(Soccorsi.inBarella(g, Soccorsi.USCITA + 0.5f))
        assertTrue(!Soccorsi.inBarella(c, Soccorsi.USCITA + 0.5f))
        assertNotNull(Soccorsi.arbitro(0.5f, 0.5f, 1f))
        assertNull(Soccorsi.arbitro(0.5f, 0.5f, Soccorsi.CURE + 1f))
    }

    @Test fun sembraGraveUnoSuTreEFisso() {
        val n = (1..3000).count { Soccorsi.sembraGrave(it % 90, it.toLong()) }
        assertTrue(n in 800..1200)
        assertEquals(Soccorsi.sembraGrave(33, 77L), Soccorsi.sembraGrave(33, 77L))
    }
}
