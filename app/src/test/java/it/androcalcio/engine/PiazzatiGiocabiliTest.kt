package it.androcalcio.engine

import it.androcalcio.data.Player
import it.androcalcio.data.Team
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import kotlin.random.Random

class PiazzatiGiocabiliTest {
    private val home = Team(id = 1, name = "Casa", shortName = "CAS", colorPrimary = 0xFF0000FFL,
        colorSecondary = 0xFFFFFFFFL, budget = 0, stadiumCapacity = 1000, ticketPrice = 10, sponsor = "")
    private val away = Team(id = 2, name = "Fuori", shortName = "FUO", colorPrimary = 0xFFFF0000L,
        colorSecondary = 0xFF000000L, budget = 0, stadiumCapacity = 1000, ticketPrice = 10, sponsor = "")

    private fun squad(base: Long, teamId: Long, ov: Int): List<Player> {
        val roles = listOf("P") + List(4) { "D" } + List(4) { "C" } + List(2) { "A" }
        return roles.mapIndexed { i, r ->
            Player(id = base + i, teamId = teamId, name = "$teamId-$i", role = r, age = 25, overall = ov,
                morale = 70, salary = 1000, nationality = "IT")
        }
    }

    private var golPiazzato = 0

    /** Partita dal vivo: [scelta] decide la mira (null = piazzati non giocabili). Ritorna gol casa, gol ospiti, fermate. */
    private fun gioca(seed: Int, scelta: ((LiveMatch.PiazzatoInAttesa) -> Int)?): Triple<Int, Int, Int> {
        val m = LiveMatch(home, squad(1, 1, 70), away, squad(101, 2, 70), Formation.F442, Formation.F442,
            50, 50, null, null, null, null, Random(seed), immersivo = true)
        m.rigoriMiei = true
        m.piazzatiGiocabili = scelta != null
        var fermate = 0
        while (!m.finished) {
            val p = m.piazzatoInAttesa
            when {
                p != null -> { fermate++; assertTrue(p.casaTira); m.risolviPiazzato(scelta!!(p)) }
                m.rigoreInAttesa != null -> m.risolviRigore(-1)
                else -> m.step()
            }
        }
        val r = m.report()
        golPiazzato = m.events.count { it.type == EventType.GOAL && it.home && (it.text.contains("Gol su Punizione") || it.text.contains("Gol su Calcio d'angolo")) }
        return Triple(r.homeGoals, r.awayGoals, fermate)
    }

    @Test fun aCasoIlFattoreMedioEUno() {
        for (k in 1..200) {
            val r = k / 211.0
            assertEquals(1.0, (0..2).sumOf { PiazzatiGiocabili.fattore(true, it, r) } / 3, 1e-9)
            assertEquals(1.0, (0..5).sumOf { PiazzatiGiocabili.fattore(false, it, r) } / 6, 1e-9)
        }
    }

    @Test fun indizioGiustoDueVolteSuTre() {
        val n = 30_000
        val giusti = (0 until n).count { val r = Random(it).nextDouble(); PiazzatiGiocabili.zonaIndizio(r) == PiazzatiGiocabili.migliore(r) }
        assertTrue("giusti $giusti su $n", giusti in (n * 0.62).toInt()..(n * 0.71).toInt())
    }

    @Test fun decideIlComputerUgualeAPrima() {
        // Stessi numeri del motore: in media la partita dà gli stessi gol di quella senza piazzati giocabili
        // (non identica: il resto del minuto si gioca prima della scelta, come per il rigore)
        val senza = (1..300).sumOf { gioca(it, null).first }
        val auto = (1..300).sumOf { gioca(it) { -1 }.first }
        assertTrue("senza $senza auto $auto", kotlin.math.abs(senza - auto) <= senza / 20 + 3)
    }

    @Test fun aCasoLaMediaNonCambia() {
        val senza = (1..300).sumOf { gioca(it, null).first }
        val caso = (1..300).sumOf { s -> gioca(s) { p -> ((p.r * 7919).toInt() % (if (p.angolo) 3 else 6)) }.first }
        assertTrue("senza $senza a caso $caso", kotlin.math.abs(senza - caso) <= senza / 8 + 5)
    }

    @Test fun mirareGiustoAiutaNeiNumeri() {
        // Con la stessa probabilità di partenza: mira giusta = più gol, sbagliata = meno
        var giusto = 0; var sbagliato = 0; var computer = 0
        for (k in 0 until 100_000) {
            val r = Random(k).nextDouble(); val p = 0.08
            val m = PiazzatiGiocabili.migliore(r)
            if (r < p * PiazzatiGiocabili.fattore(true, m, r)) giusto++
            if (r < p * PiazzatiGiocabili.fattore(true, (m + 1) % 3, r)) sbagliato++
            if (r < p * PiazzatiGiocabili.fattore(true, -1, r)) computer++
        }
        assertTrue("giusto $giusto computer $computer sbagliato $sbagliato", giusto > computer * 1.35 && sbagliato < computer * 0.85)
    }

    @Test fun mirareGiustoAiuta() {
        var giusto = 0; var sbagliato = 0; var fermate = 0
        for (s in 1..400) {
            gioca(s) { p -> PiazzatiGiocabili.migliore(p.r) + if (p.angolo || PiazzatiGiocabili.giroMigliore(p.r)) 0 else 3 }.also { fermate += it.third }
            giusto += golPiazzato
            gioca(s) { p -> (PiazzatiGiocabili.migliore(p.r) + 1) % 3 + if (!p.angolo && PiazzatiGiocabili.giroMigliore(p.r)) 3 else 0 }
            sbagliato += golPiazzato
        }
        assertTrue("la partita si ferma sui piazzati ($fermate)", fermate > 100)
        assertTrue("gol su piazzato: giusto $giusto sbagliato $sbagliato", giusto > sbagliato)
    }
}
