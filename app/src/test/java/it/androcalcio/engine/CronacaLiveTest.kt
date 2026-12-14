package it.androcalcio.engine

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import kotlin.random.Random

/** Lavoro 110: telecronaca scritta che segue la palla. */
class CronacaLiveTest {
    @Test fun zone() {
        assertTrue(CronacaLive.zona(0.9f, 0.5f, true).contains("area"))
        assertTrue(CronacaLive.zona(0.1f, 0.5f, false).contains("area"))   // gli ospiti attaccano a sinistra
        assertTrue(CronacaLive.zona(0.45f, 0.5f, true).startsWith("a centrocampo"))
    }

    @Test fun frasiConINomi() {
        val r = Random(1)
        repeat(50) {
            val p = CronacaLive.possesso("Rossi", "Bianchi", true, "a centrocampo", r)
            assertTrue(p, p.contains("Bianchi") && !p.contains("{"))
            val q = CronacaLive.possesso(null, "Verdi", false, "sulla trequarti", r)
            assertTrue(q, q.contains("Verdi") && !q.contains("{"))
        }
        assertTrue(CronacaLive.tiro("Neri", true, r).contains("Neri"))
        assertEquals("Rossi", CronacaLive.corto("Mario Rossi"))
    }
}
