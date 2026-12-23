package it.androcalcio.engine

import it.androcalcio.data.Player
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class ClipScoutTest {
    private fun p(role: String = "A", ti: Int = 50, dr: Int = 50, pa: Int = 50, ve: Int = 50, gm: Int = 20, en: Int = 50) =
        Player(id = 1, teamId = 1, name = "Mario Rossi", role = role, age = 24, overall = 70, morale = 70, salary = 1L, nationality = "Italia",
            ti = ti, dr = dr, pa = pa, ve = ve, gm = gm, en = en, fi = 40, qu = 40)

    @Test fun puntoForte() {
        assertEquals(ClipScout.Abilita.TIRO, ClipScout.abilita(p(ti = 90)).first)
        assertEquals(ClipScout.Abilita.DRIBBLING, ClipScout.abilita(p(dr = 92)).first)
        assertEquals(ClipScout.Abilita.PARATA, ClipScout.abilita(p(role = "P", gm = 80)).first)
        assertEquals(ClipScout.Abilita.CONTRASTO, ClipScout.abilita(p(role = "D", en = 85)).first)
    }

    @Test fun scenaDentroIlCampoESiRipete() {
        for (a in ClipScout.Abilita.values()) {
            var t = 0f
            while (t < ClipScout.DURATA) {
                val f = ClipScout.fotogramma(a, t)
                assertTrue("$a $t", f.bx in -0.02f..1.03f && f.by in 0f..1f && f.bz in 0f..1f)
                assertTrue("$a $t", f.io.x in 0f..1f && f.io.y in 0f..1f)
                t += 0.1f
            }
            val x = ClipScout.fotogramma(a, 1.25f); val y = ClipScout.fotogramma(a, 1.25f + ClipScout.DURATA)
            assertEquals(x.bx, y.bx, 0.001f); assertEquals(x.io.x, y.io.x, 0.001f)
        }
    }
}
