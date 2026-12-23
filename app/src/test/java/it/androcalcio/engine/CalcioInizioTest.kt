package it.androcalcio.engine

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class CalcioInizioTest {
    private val f442 = Formation.F442.coords()

    @Test fun ognunoNellaSuaMeta() {
        for (batteCasa in listOf(true, false)) {
            val p = CalcioInizio.schieramento(f442, f442, batteCasa)
            assertEquals(22, p.size)
            (0..10).forEach { assertTrue(p[it].first <= 0.5f) }
            (11..21).forEach { assertTrue(p[it].first >= 0.5f) }
        }
    }

    @Test fun tuttiIModuli() {
        for (f in Formation.values()) for (g in Formation.values()) {
            val p = CalcioInizio.schieramento(f.coords(), g.coords(), true)
            (0..10).forEach { assertTrue(p[it].first <= 0.5f) }; (11..21).forEach { assertTrue(p[it].first >= 0.5f) }
        }
    }

    @Test fun battitoreSulPalloneAvversariFuoriDalCerchio() {
        val p = CalcioInizio.schieramento(f442, f442, batteCasa = false)
        assertTrue((11..21).any { kotlin.math.abs(p[it].first - 0.5f) < 0.02f && kotlin.math.abs(p[it].second - 0.5f) < 0.01f })
        (0..10).forEach { i ->
            val dx = (p[i].first - 0.5f) * 105f; val dy = (p[i].second - 0.5f) * 68f
            assertTrue("giocatore $i nel cerchio", dx * dx + dy * dy >= 9.15f * 9.15f)
        }
    }
}
