package it.androcalcio.engine

import it.androcalcio.data.Player
import it.androcalcio.data.Team
import org.junit.Assert.assertTrue
import org.junit.Test
import kotlin.random.Random

/**
 * Lavoro 14: 1000 partite fra squadre da Serie A (rose generate come nel gioco), confrontate con le medie reali
 * della Serie A 2024/25 (vedi [Taratura]). Stampa nel log di GitHub Actions le righe "CALIBRAZIONE".
 */
class CalibrazioneSerieATest {
    private val roles = List(2) { "P" } + List(6) { "D" } + List(6) { "C" } + List(4) { "A" }

    private fun squadra(id: Long, rng: Random): Pair<Team, List<Player>> {
        val t = Team(id = id, name = "S$id", shortName = "S$id", colorPrimary = 0, colorSecondary = 0,
            budget = 0, stadiumCapacity = 0, ticketPrice = 0, sponsor = "")
        val base = 80 - (id % 10).toInt() + rng.nextInt(-3, 4)          // da grandi a piccole, come in Serie A
        val ps = roles.mapIndexed { slot, role ->
            val age = rng.nextInt(18, 35)
            val ov = (base + rng.nextInt(-8, 8)).coerceIn(45, 95)
            Attr.fill(Player(id = id * 100 + slot, teamId = id, name = "G$id-$slot", role = role, age = age, overall = ov,
                morale = 70, salary = 0, nationality = "ITA", potential = ov, contract = 2), rng)
        }
        return t to ps
    }

    @Test fun millePartite() {
        val rng = Random(14)
        val sq = (1L..20L).map { squadra(it, rng) }
        var n = 0; var gol = 0; var casa = 0; var x = 0
        val tot = DoubleArray(8)
        val live = DoubleArray(3); var nLive = 0
        while (n < 1000) {
            val h = sq.random(rng); val a = sq.random(rng); if (h === a) continue
            val r = MatchEngine.simulate(h.first, h.second, a.first, a.second,
                Formation.values().random(rng), Formation.values().random(rng), rng = rng)
            n++; gol += r.homeGoals + r.awayGoals
            if (r.homeGoals > r.awayGoals) casa++ else if (r.homeGoals == r.awayGoals) x++
            for (c in listOf(r.contaCasa, r.contaOspiti)) {
                tot[0] += c.tiri.toDouble(); tot[1] += c.inPorta.toDouble(); tot[2] += c.falli.toDouble(); tot[3] += c.angoli.toDouble()
                tot[4] += c.fuorigioco.toDouble(); tot[5] += c.gialli.toDouble(); tot[6] += c.rossi.toDouble(); tot[7] += c.rigori.toDouble()
            }
        }
        // Partite dal vivo (passaggi): 200, con la partita raccontata
        repeat(200) {
            val h = sq[it % 20]; val a = sq[(it + 7) % 20]
            val m = LiveMatch(h.first, h.second, a.first, a.second, Formation.F433, Formation.F442,
                Staffing.NEUTRAL, Staffing.NEUTRAL, null, null, null, null, rng = rng, immersivo = true)
            m.runToEnd(); val r = m.report()
            for (e in listOfNotNull(r.extraCasa, r.extraOspiti)) { live[0] += e.passaggi.toDouble(); live[1] += e.precisione.toDouble() }
            nLive++
        }
        fun m(i: Int) = tot[i] / n
        val f = java.util.Locale.ITALY
        println(String.format(f, "CALIBRAZIONE gol %.2f (2,56) · casa %.1f%% (40) · pareggi %.1f%% (28) · trasferta %.1f%% (32)",
            gol.toDouble() / n, 100.0 * casa / n, 100.0 * x / n, 100.0 * (n - casa - x) / n))
        println(String.format(f, "CALIBRAZIONE tiri %.1f (25) · in porta %.1f (8,5) · falli %.1f (24) · angoli %.1f (9,5) · fuorigioco %.1f (3,5)",
            m(0), m(1), m(2), m(3), m(4)))
        println(String.format(f, "CALIBRAZIONE gialli %.2f (3,8) · rossi %.2f (0,21) · rigori %.2f (0,3) · passaggi a squadra %.0f (470) · precisione %.1f%% (83)",
            m(5), m(6), m(7), live[0] / (2 * nLive), live[1] / (2 * nLive)))
        // Per ora intervalli larghi: servono a vedere i numeri senza rompere la build
        assertTrue(gol.toDouble() / n in 1.5..4.0)
    }
}
