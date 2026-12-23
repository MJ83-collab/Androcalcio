package it.androcalcio.engine

import it.androcalcio.engine.Pubblico.Coreo
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class SpettacoloTest {
    @Test fun dopoIlGolGliSchermiFannoFesta() {
        for (q in 0..1) assertTrue(Spettacolo.scena(37, q, 3, 2f) is Spettacolo.Scena.Gol)
        assertTrue(Spettacolo.scena(37, 0, 3, 20f) !is Spettacolo.Scena.Gol)
    }

    @Test fun iDueSchermiNonMostranoMaiLaStessaCosa() {
        for (s in 0L..400L) assertNotEquals("secondo $s", Spettacolo.scena(s, 0, 3, 99f), Spettacolo.scena(s, 1, 3, 99f))
    }

    @Test fun tuttiGliSponsorPassanoESenzaSponsorNienteSpot() {
        val visti = (0L..400L).mapNotNull { (Spettacolo.scena(it, 0, 4, 99f) as? Spettacolo.Scena.Spot)?.n }.toSet()
        assertEquals(setOf(0, 1, 2, 3), visti)
        for (s in 0L..60L) assertTrue(Spettacolo.scena(s, 1, 0, 99f) !is Spettacolo.Scena.Spot)
    }

    @Test fun fumogeniEBandiere() {
        assertEquals(1f, Spettacolo.fumo(Coreo.FUMOGENI, 40, 999f, true), 0f)
        assertEquals(0f, Spettacolo.fumo(Coreo.ONDA, 40, 999f, true), 0f)
        assertEquals("gol degli ospiti: la curva di casa non accende", 0f, Spettacolo.fumo(Coreo.ONDA, 40, 3f, false), 0f)
        assertTrue(Spettacolo.fumo(Coreo.ONDA, 40, 3f, true) > 0.9f)
        assertEquals(0, Spettacolo.bandiere(Coreo.SILENZIO, 999f, true))
        assertTrue(Spettacolo.fumoInCampo(3f) > 0.5f && Spettacolo.fumoInCampo(9.5f) == 0f)
    }
}
