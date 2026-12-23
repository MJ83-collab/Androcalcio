package it.androcalcio.engine

import it.androcalcio.data.Player
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class ViceAvversarioTest {
    private var n = 0L
    private fun squadra(team: Long, ov: Int, ve: Int = 60, pa: Int = 60): List<Player> {
        val ruoli = listOf("P") + List(4) { "D" } + List(4) { "C" } + List(2) { "A" } + listOf("P", "D", "C", "A", "D", "C")
        return ruoli.map { r ->
            n++
            Player(id = team * 1000 + n, teamId = team, name = "G$n", role = r, age = 25, overall = ov, morale = 70, salary = 0, nationality = "IT",
                pos = when (r) { "P" -> "POR"; "D" -> "DC"; "C" -> "INT"; else -> "CA" }, ve = ve, pa = pa, en = ov, fi = ov, ti = ov, dr = ov, qu = ov, re = 60, ag = 60, starter = false)
        }
    }

    @Test fun contoUnaSquadraMoltoPiuForteConsigliaDifesa() {
        val c = ViceAvversario.stile(squadra(1, 50), squadra(2, 75), Formation.F442, Formation.F442, 50, 50)
        assertEquals(StileTattico.PARCHEGGIA_AUTOBUS, c?.mossa?.stile)
    }

    @Test fun conUnaSquadraMoltoPiuDebolePressaOControlla() {
        val c = ViceAvversario.stile(squadra(1, 80, pa = 80), squadra(2, 55, pa = 50), Formation.F442, Formation.F442, 50, 50)
        assertEquals(StileTattico.CONTROLLO_POSSESSO, c?.mossa?.stile)
    }

    @Test fun conPocaRosaNonConsiglia() {
        assertNull(ViceAvversario.modulo(squadra(1, 60).take(5), squadra(2, 60), Formation.F442, Formation.F442, 50, 50))
    }

    @Test fun ilModuloConsigliatoHaUndiciUominiEUnaMossa() {
        val c = ViceAvversario.modulo(squadra(1, 70), squadra(2, 70), Formation.F442, Formation.F532, 50, 50)
        if (c != null) {
            assertEquals(11, c.mossa?.undici?.size)
            assertTrue(c.mossa?.modulo != Formation.F532)
        }
    }
}
