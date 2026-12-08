package it.androcalcio.engine

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import kotlin.math.hypot

class BarrieraTest {
    private fun metri(a: Pair<Float, Float>, b: Pair<Float, Float>) =
        hypot((a.first - b.first) * Falso3D.LUNGHEZZA, (a.second - b.second) * Falso3D.LARGHEZZA)

    @Test fun barrieraRubaMetriPoiVaA915() {
        assertEquals(Barriera.RUBATI, Barriera.distanza(0f), 0.001f)
        assertEquals(Barriera.RUBATI, Barriera.distanza(Barriera.CONTA - 0.01f), 0.001f)
        assertEquals(9.15f, Barriera.distanza(Barriera.INDIETRO), 0.001f)
        assertEquals(9.15f, Barriera.distanza(Barriera.DURATA + 2f), 0.001f)
        var prima = 0f
        var t = 0f
        while (t < Barriera.DURATA) { val d = Barriera.distanza(t); assertTrue(d >= prima); prima = d; t += 0.05f }   // solo indietro
    }

    @Test fun centroDellaBarrieraA915DalPallone() {
        val spot = 0.78f to 0.35f
        val n = 4
        val c = Barriera.punto(spot.first, spot.second, false, Barriera.DISTANZA, 0f)
        assertEquals(9.15f, metri(spot, c), 0.01f)
        assertTrue(c.first > spot.first)   // verso la porta di destra (difende chi sta a destra)
        // spalla a spalla: i giocatori sono a 0,6 m uno dall'altro
        val p0 = Barriera.posto(spot.first, spot.second, false, 0, n, Barriera.DURATA)
        val p1 = Barriera.posto(spot.first, spot.second, false, 1, n, Barriera.DURATA)
        assertEquals(Barriera.LARGO, metri(p0, p1), 0.01f)
    }

    @Test fun arbitroContaDieciPassiEArrivaA915() {
        assertEquals(0, Barriera.passi(0.1f))
        assertEquals(1, Barriera.passi(Barriera.ARRIVA + 0.01f))
        assertEquals(Barriera.PASSI, Barriera.passi(Barriera.CONTA - 0.001f))
        assertEquals("9,15 m", Barriera.scritta(Barriera.CONTA + 0.1f))
        assertNull(Barriera.scritta(Barriera.DURATA))
        val spot = 0.3f to 0.6f
        val a = Barriera.arbitro(spot.first, spot.second, true, 4, Barriera.CONTA - 0.001f)
        val dPallone = metri(spot, a)
        assertTrue(dPallone > 9f && dPallone < 9.8f)   // a 9,15 m, di fianco alla barriera
    }

    @Test fun schiumaSiDisegnaDopoChelaBarrieraEIndietreggiata() {
        val spot = 0.75f to 0.5f
        assertNull(Barriera.schiuma(spot.first, spot.second, false, 4, 0.2f))
        assertEquals(0f, Barriera.schiuma(spot.first, spot.second, false, 4, Barriera.CONTA)!!.fatta, 0.001f)
        assertEquals(1f, Barriera.schiuma(spot.first, spot.second, false, 4, Barriera.SPRUZZO)!!.fatta, 0.001f)
        assertEquals(1f, Barriera.alfaSchiuma(0f), 0.001f)
        assertEquals(0f, Barriera.alfaSchiuma(Barriera.VITA_SCHIUMA + 1f), 0.001f)
    }

    @Test fun gestiDellArbitro() {
        assertEquals(Arbitri.Gesto.PUNIZIONE, Barriera.gesto(0.2f))
        assertEquals(Arbitri.Gesto.PUNIZIONE, Barriera.gesto(Barriera.CONTA + 0.1f))
        assertEquals(Arbitri.Gesto.FISCHIO, Barriera.gesto(Barriera.DURATA - 0.1f))
    }
}
