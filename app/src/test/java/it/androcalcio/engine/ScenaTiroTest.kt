package it.androcalcio.engine

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class ScenaTiroTest {
    @Test fun golDentroLaReteESpecchiato() {
        val (x, y) = ScenaTiro.bersaglio(ScenaTiro.Esito.GOL, true, 0.3f, false)
        val (x2, y2) = ScenaTiro.bersaglio(ScenaTiro.Esito.GOL, false, 0.3f, false)
        assertTrue(x > 0.965f && y in 0.44f..0.56f)
        assertEquals(1f - x, x2, 0.0001f)
        assertEquals(y, y2, 0.0001f)
    }

    @Test fun reteSoloSulGol() {
        val gol = ScenaTiro.Tiro(true, ScenaTiro.Esito.GOL, 0.8f, 0.5f, 0.98f, 0.53f, 0.6f, 0.4f)
        assertTrue(gol.rete > 0f)
        assertEquals(0f, gol.copy(esito = ScenaTiro.Esito.PARATA).rete, 0f)
        assertEquals(0f, gol.copy(t = 0.1f).rete, 0f)
    }
}
