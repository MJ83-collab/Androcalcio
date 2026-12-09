package it.androcalcio.engine

import it.androcalcio.data.Player
import it.androcalcio.data.Team
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import kotlin.random.Random

class UrliTest {
    private val home = Team(id = 1, name = "Casa", shortName = "CAS", colorPrimary = 0xFF0000FFL,
        colorSecondary = 0xFFFFFFFFL, budget = 0, stadiumCapacity = 1000, ticketPrice = 10, sponsor = "")
    private val away = Team(id = 2, name = "Fuori", shortName = "FUO", colorPrimary = 0xFFFF0000L,
        colorSecondary = 0xFF000000L, budget = 0, stadiumCapacity = 1000, ticketPrice = 10, sponsor = "")

    private fun squad(base: Long, teamId: Long): List<Player> {
        val roles = listOf("P") + List(4) { "D" } + List(4) { "C" } + List(2) { "A" }
        return roles.mapIndexed { i, r ->
            Player(id = base + i, teamId = teamId, name = "$teamId-$i", role = r, age = 25, overall = 60 + i,
                morale = 70, salary = 1000, nationality = "IT")
        }
    }

    private fun partita(seed: Int, urlo: Urli.Urlo?): MatchReport {
        val m = LiveMatch(home, squad(1, 1), away, squad(101, 2), Formation.F442, Formation.F442,
            50, 50, null, null, null, null, Random(seed))
        var giri = 0
        while (!m.finished && giri++ < 500) {
            if (urlo != null) m.urla(true, urlo)
            m.step()
        }
        return m.report()
    }

    @Test fun senzaUrliLaPartitaNonCambia() {
        for (seed in 1..20) {
            val a = partita(seed, null)
            val m = LiveMatch(home, squad(1, 1), away, squad(101, 2), Formation.F442, Formation.F442,
                50, 50, null, null, null, null, Random(seed))
            m.runToEnd()
            val b = m.report()
            assertEquals(b.homeGoals to b.awayGoals, a.homeGoals to a.awayGoals)
            assertEquals(b.homeShots to b.awayShots, a.homeShots to a.awayShots)
        }
    }

    @Test fun attaccateFaTirareDiPiuEDifendeteMeno() {
        val n = 300
        val tiriAtt = (1..n).sumOf { partita(it, Urli.Urlo.ATTACCATE).homeShots }
        val tiriDif = (1..n).sumOf { partita(it, Urli.Urlo.DIFENDETE).homeShots }
        assertTrue("attaccate $tiriAtt, difendete $tiriDif", tiriAtt > tiriDif)
    }

    @Test fun nonSiPuoUrlareDiContinuo() {
        val m = LiveMatch(home, squad(1, 1), away, squad(101, 2), Formation.F442, Formation.F442,
            50, 50, null, null, null, null, Random(3))
        m.step()
        assertTrue(m.urla(true, Urli.Urlo.PRESSATE))
        m.step()
        assertTrue(!m.urla(true, Urli.Urlo.ATTACCATE))
        assertTrue(m.attesaUrlo(true) > 0)
    }

    @Test fun complimentiSoloSeGiocaBene() {
        val p = squad(1, 1)[9]
        assertEquals(3, Urli.esito(Urli.Parola.BRAVO, p, 7.0, 0).morale)
        assertEquals(0, Urli.esito(Urli.Parola.BRAVO, p, 5.5, 0).morale)
        assertTrue(Urli.esito(Urli.Parola.SVEGLIA, p.copy(morale = 30), 5.5, 0).morale < 0)
    }
}
