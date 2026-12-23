package it.androcalcio.engine

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class ProspettivaTest {
    private fun cam() = Prospettiva().also { it.schermo(1000f, 700f); it.salta(0.5f, 0.5f) }

    @Test fun centroAlCentro() {
        val s = cam().proietta(0.5f, 0.5f * 1f + 0f)
        assertEquals(500f, s.x, 1f)
        assertTrue(s.davanti)
    }

    @Test fun lontanoPiuPiccoloEPiuInAlto() {
        val c = cam()
        val vicino = c.proietta(0.5f, 0.1f); val lontano = c.proietta(0.5f, 0.9f)
        assertTrue(lontano.pxMetro < vicino.pxMetro)
        assertTrue(lontano.y < vicino.y)
    }

    @Test fun quotaVaInAlto() {
        val c = cam()
        assertTrue(c.proietta(0.5f, 0.5f, 3f).y < c.proietta(0.5f, 0.5f, 0f).y)
    }

    @Test fun seguePallaSenzaUscireDalCampo() {
        val c = cam()
        repeat(200) { c.segui(1f, 0.5f) }
        assertTrue(c.tx < Falso3D.LUNGHEZZA / 2)
        assertTrue(c.tx > 30f)
        // la porta destra si vede dentro lo schermo
        val porta = c.proietta(1f, 0.5f)
        assertTrue(porta.x in 0f..1000f)
    }

    @Test fun lineeTrasversaliInclinate() {
        // La linea di metà campo scende in diagonale come in ISS: il punto vicino è più a destra di quello lontano
        val c = cam()
        assertTrue(c.proietta(0.5f, 0.3f).x > c.proietta(0.5f, 0.7f).x + 20f)
    }

    @Test fun lunghezzaOrizzontale() {
        val c = cam()
        assertTrue(c.proietta(0.6f, 0.5f).x > c.proietta(0.4f, 0.5f).x)
    }

    @Test fun zoomVicinoAllArea() {
        val c = cam()
        repeat(200) { c.segui(0.95f, 0.5f) }
        assertTrue(c.zoom > 1.1f)
        repeat(300) { c.segui(0.5f, 0.5f) }
        assertTrue(c.zoom < 1.02f)
    }

    /** Lavoro 98, scelta A: schermo largo = giocatori grandi come nel riquadro ISS della stessa altezza, più campo ai lati. */
    @Test fun schermoLargoStessaGrandezza() {
        val h = 448f; val iss = h * Prospettiva.RAPPORTO_ISS
        val a = Prospettiva().also { it.schermo(iss, h); it.salta(0.5f, 0.5f) }
        val b = Prospettiva().also { it.schermo(iss * 2f, h, largo = true); it.salta(0.5f, 0.5f) }
        assertEquals(a.proietta(0.5f, 0.5f).pxMetro, b.proietta(0.5f, 0.5f).pxMetro, 0.01f)
        val vecchio = Prospettiva().also { it.schermo(iss * 2f, h); it.salta(0.5f, 0.5f) }
        assertTrue(vecchio.proietta(0.5f, 0.5f).pxMetro > b.proietta(0.5f, 0.5f).pxMetro)
    }
}
