package it.androcalcio.engine

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import kotlin.math.abs

class EffettoTest {

    @Test fun stessoEventoStessoEffetto() {
        for (seme in 1..200) for (c in Effetto.Contesto.values())
            assertEquals(Effetto.scegli(c, 0.2f, seme), Effetto.scegli(c, 0.2f, seme))
    }

    @Test fun puntiniPartenzaEArrivoFermi() {
        for (seme in 1..100) for (c in Effetto.Contesto.values()) {
            val k = Effetto.scegli(c, 0.25f, seme)
            assertEquals(0f, Effetto.scarto(k, 0f, 0.3f), 1e-6f)
            assertEquals(0f, Effetto.scarto(k, 1f, 0.3f), 1e-4f)
            assertEquals(0f, Effetto.quota(k, 0f, 0.7f), 1e-6f)
        }
    }

    @Test fun scartoSempreEntroIlTetto() {
        for (seme in 1..300) for (c in Effetto.Contesto.values()) {
            val k = Effetto.scegli(c, 0.3f, seme)
            for (i in 0..100) assertTrue(abs(Effetto.scarto(k, i / 100f, 0.6f)) <= Effetto.TETTO + 1e-6f)
        }
    }

    @Test fun giroSiApreDaUnaParteSola() {
        val k = Effetto.Colpo(Effetto.Tipo.GIRO, 1f, 1f)
        for (i in 1..99) assertTrue(Effetto.scarto(k, i / 100f, 0.3f) > 0f)
        val m = Effetto.Colpo(Effetto.Tipo.GIRO, -1f, 1f)
        for (i in 1..99) assertTrue(Effetto.scarto(m, i / 100f, 0.3f) < 0f)
        // il picco sta oltre la metà del volo
        val picco = (1..99).maxByOrNull { Effetto.scarto(k, it / 100f, 0.3f) }!!
        assertTrue("picco $picco", picco in 52..62)
    }

    @Test fun fogliaMortaBallaESiAbbassa() {
        val k = Effetto.Colpo(Effetto.Tipo.FOGLIA, 1f, 1f, 0.4f)
        val valori = (1..99).map { Effetto.scarto(k, it / 100f, 0.3f) }
        assertTrue("deve cambiare segno", valori.any { it > 0f } && valori.any { it < 0f })
        assertTrue(Effetto.quota(k, 0.9f, 0.7f) < Effetto.quota(k, 0.3f, 0.7f))
        assertTrue(Effetto.quota(k, 0.95f, 0.7f) < -0.1f)
        assertEquals(0f, Effetto.quota(Effetto.Colpo(Effetto.Tipo.GIRO), 0.8f, 0.7f), 0f)
        assertEquals(0f, Effetto.quota(k, 0.8f, 0f), 0f)
    }

    @Test fun nessunoEffettoDaTroppoVicinoEPunizioniLontaneAnchePiuTipi() {
        assertTrue((1..300).all { Effetto.scegli(Effetto.Contesto.PUNIZIONE, 0.05f, it).tipo == Effetto.Tipo.NESSUNO })
        val lontane = (1..1000).map { Effetto.scegli(Effetto.Contesto.PUNIZIONE, 0.25f, it).tipo }
        assertTrue(lontane.count { it == Effetto.Tipo.FOGLIA } in 200..360)
        assertTrue(lontane.count { it == Effetto.Tipo.GIRO } in 330..470)
        val angoli = (1..1000).count { Effetto.scegli(Effetto.Contesto.ANGOLO, 0.02f, it).tipo == Effetto.Tipo.GIRO }
        assertTrue("angoli $angoli", angoli in 780..920)
    }

    @Test fun scritte() {
        assertEquals("FOGLIA MORTA", Effetto.scritta(Effetto.Colpo(Effetto.Tipo.FOGLIA), false))
        assertEquals(null, Effetto.scritta(Effetto.Colpo(Effetto.Tipo.GIRO), false))
        assertEquals("A GIRO", Effetto.scritta(Effetto.Colpo(Effetto.Tipo.GIRO), true))
        assertEquals(null, Effetto.scritta(Effetto.NESSUNO, true))
    }
}
