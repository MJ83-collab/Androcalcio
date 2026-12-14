package it.androcalcio.engine

import org.junit.Assert.assertEquals
import org.junit.Test

/** Lavoro 107: regia delle telecamere del replay. */
class RegiaReplayTest {
    @Test fun primaVisioneLargaPoiDietro() {
        assertEquals(RegiaReplay.Cam.LARGA, RegiaReplay.inquadratura(false, 3f, null))
        assertEquals(RegiaReplay.Cam.LARGA, RegiaReplay.inquadratura(false, 3f, 5f))
        assertEquals(RegiaReplay.Cam.DIETRO, RegiaReplay.inquadratura(false, 5f, 5f))
        assertEquals(RegiaReplay.Cam.DIETRO, RegiaReplay.inquadratura(false, 9f, 5f))
    }

    @Test fun secondaVisioneVicina() {
        assertEquals(RegiaReplay.Cam.VICINA, RegiaReplay.inquadratura(true, 0f, 5f))
        assertEquals(RegiaReplay.Cam.VICINA, RegiaReplay.inquadratura(true, 8f, null))
    }

    @Test fun moviolaPartePrimaDelTiro() {
        assertEquals(2.5f, RegiaReplay.inizioMoviola(5f, 10f), 0.001f)
        assertEquals(0f, RegiaReplay.inizioMoviola(1f, 10f), 0.001f)
        assertEquals(7.5f, RegiaReplay.inizioMoviola(null, 10f), 0.001f)
        assertEquals(0f, RegiaReplay.inizioMoviola(null, 0f), 0.001f)
    }
}
