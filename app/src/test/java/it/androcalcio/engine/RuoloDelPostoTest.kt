package it.androcalcio.engine

import it.androcalcio.data.Player
import org.junit.Assert.assertEquals
import org.junit.Test

/** Marco 20/12: un cambio non deve mai dare a chi entra un ruolo di un'altra linea (centrale "ala destra"). */
class RuoloDelPostoTest {
    private var n = 0L
    private fun p(role: String, pos: String, ruolo: String = "") =
        Player(id = ++n, teamId = 1, name = "G$n", role = role, age = 25, overall = 70, morale = 70, salary = 1000,
            nationality = "IT", pos = pos, ruoloPartita = ruolo,
            ve = 70, re = 70, ag = 70, qu = 70, fo = 80, gm = 70, en = 70, pa = 70, dr = 70, fi = 70, ti = 70, ri = 70)

    @Test fun ruoloVecchioDiAltraLineaIgnorato() {
        // posto 3 del 4-4-2 = DC; chi esce aveva un ruolo "AD" rimasto da prima
        val esce = p("D", "DC", ruolo = "AD")
        val entra = p("D", "DC")
        assertEquals("", Lineup.ruoloDelPosto(Formation.F442, 3, esce, entra))   // gioca nel suo ruolo naturale DC
    }

    @Test fun ruoloDelPostoStessaLineaPassaAChiEntra() {
        val esce = p("D", "DC", ruolo = "CD")
        val entra = p("D", "DC")
        assertEquals("CD", Lineup.ruoloDelPosto(Formation.F442, 3, esce, entra))
    }

    @Test fun senzaChiEsceUsaIlRuoloDelPosto() {
        val entra = p("C", "INT")
        assertEquals("FD", Lineup.ruoloDelPosto(Formation.F442, 8, null, entra))   // posto 8 = FD
        assertEquals("", Lineup.ruoloDelPosto(Formation.F442, 6, null, entra))     // posto 6 = INT, il suo
    }

    @Test fun portiereSempreNaturale() {
        assertEquals("", Lineup.ruoloDelPosto(Formation.F442, 0, p("P", "POR"), p("P", "POR")))
    }
}
