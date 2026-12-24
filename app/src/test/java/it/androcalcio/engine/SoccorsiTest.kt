package it.androcalcio.engine

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import kotlin.math.abs
import kotlin.math.hypot

class SoccorsiTest {
    private val c = Soccorsi.Caso.SEMBRA_GRAVE
    private val g = Soccorsi.Caso.GRAVE
    private val q = Soccorsi.tempi(0.3f)

    @Test fun barellaArrivaDallaLineaVicinaEPortaFuori() {
        val b0 = Soccorsi.barella(0.4f, 0.3f, g, 0f)!!
        assertEquals(Soccorsi.bordo(0.3f), b0.second, 0.001f)    // parte dalla linea più vicina
        assertTrue(b0.third && b0.second < 0f && Soccorsi.bordo(0.7f) > 1f)
        val cure = Soccorsi.barella(0.4f, 0.3f, g, (q.arrivo + q.cure) / 2f)!!
        assertTrue(!cure.third && abs(cure.second - 0.3f) < 0.03f)   // a terra accanto al giocatore
        assertTrue(Soccorsi.barella(0.4f, 0.3f, g, q.uscita)!!.second < 0f)
        assertNull(Soccorsi.barella(0.4f, 0.3f, g, q.fine(g) + 0.1f))
        assertEquals(2, Soccorsi.medici(0.4f, 0.3f, g, 1f).size)
    }

    /** 24/12: nessuno vola. Medici e ferito vanno a velocità umana e la barella è sempre sotto il ferito portato via. */
    @Test fun nessunoVola() {
        for (py in listOf(0.05f, 0.3f, 0.5f, 0.8f, 0.97f)) for (caso in Soccorsi.Caso.values()) {
            val k = Soccorsi.tempi(py); var m = Soccorsi.medici(0.4f, py, caso, 0f); var f = Soccorsi.ferito(0.4f, py, caso, 0f); var t = 0f
            while (t < k.uscita) {
                t += 1f / 60f
                val n = Soccorsi.medici(0.4f, py, caso, t); val h = Soccorsi.ferito(0.4f, py, caso, t)
                for (i in 0..1) { val v = hypot((n[i].first - m[i].first) * Falso3D.LUNGHEZZA, (n[i].second - m[i].second) * Falso3D.LARGHEZZA) * 60f; assertTrue("medico $v m/s a $t", v < 9f) }
                if (h != null && f != null && t < k.uscita - 0.05f) { val v = hypot((h.first - f.first) * Falso3D.LUNGHEZZA, (h.second - f.second) * Falso3D.LARGHEZZA) * 60f; assertTrue("ferito $v m/s a $t", v < 8f) }
                if (t > k.alzata && t < k.uscita) assertEquals(Soccorsi.barella(0.4f, py, caso, t)!!.let { it.first to it.second }, h)
                m = n; f = h
            }
        }
    }

    @Test fun sembraGraveRientraSoloDopoIlCenno() {
        assertEquals(0.4f to 0.3f, Soccorsi.ferito(0.4f, 0.3f, c, 1f))           // a terra
        assertTrue(Soccorsi.ferito(0.4f, 0.3f, c, q.rientro - 1f)!!.second < 0f)    // fuori dal campo
        assertNull(Soccorsi.ferito(0.4f, 0.3f, c, q.rientro + 0.1f))               // torna a giocare
        assertEquals("RIENTRA IN CAMPO", Soccorsi.scritta(0.3f, c, q.rientro + 0.5f))
        assertEquals(Arbitri.Gesto.PUNIZIONE, Soccorsi.gesto(0.3f, c, q.rientro + 0.5f))
        assertNull(Soccorsi.scritta(0.3f, g, q.rientro + 0.5f))                    // il grave non rientra
        assertTrue(q.rientro > q.fermo)                                             // rientra a gioco ripreso
    }

    @Test fun gravePortatoViaInBarella() {
        assertTrue(Soccorsi.inBarella(0.3f, g, q.uscita + 0.5f))
        assertTrue(!Soccorsi.inBarella(0.3f, c, q.uscita + 0.5f))
        assertEquals(Soccorsi.PORTATA, Soccorsi.altezza(0.3f, q.alzata), 0.01f)
        assertEquals(Soccorsi.A_TERRA, Soccorsi.altezza(0.3f, q.arrivo + 1f), 0.01f)
        assertNotNull(Soccorsi.arbitro(0.5f, 0.5f, 1f))
        assertNull(Soccorsi.arbitro(0.5f, 0.5f, Soccorsi.tempi(0.5f).cure + 1f))
    }

    @Test fun sembraGraveUnoSuTreEFisso() {
        val n = (1..3000).count { Soccorsi.sembraGrave(it % 90, it.toLong()) }
        assertTrue(n in 800..1200)
        assertEquals(Soccorsi.sembraGrave(33, 77L), Soccorsi.sembraGrave(33, 77L))
    }
}
