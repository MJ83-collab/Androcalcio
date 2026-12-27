package it.androcalcio.engine

import it.androcalcio.data.Player
import it.androcalcio.data.Team
import org.junit.Assert.assertTrue
import org.junit.Test
import kotlin.random.Random

class ParateGiocabiliTest {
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

    /** Gioca la partita: [scelta] decide il tuffo (null = nessuna parata giocabile). Ritorna i gol subiti dalla casa. */
    private fun subiti(seed: Int, scelta: ((LiveMatch.ParataInAttesa) -> Int)?): Pair<Int, Int> {
        val m = LiveMatch(home, squad(1, 1, 60), away, squad(101, 2, 75), Formation.F442, Formation.F442,
            50, 50, null, null, null, null, Random(seed), immersivo = true)
        m.rigoriMiei = true
        m.parateGiocabili = scelta != null
        var fermate = 0
        while (!m.finished) {
            val pa = m.parataInAttesa
            if (pa != null) { fermate++; m.risolviParata(scelta!!(pa)) }
            else if (m.rigoreInAttesa != null) m.risolviRigore(-1)
            else m.step()
        }
        return m.report().awayGoals to fermate
    }

    @Test fun indovinareAiutaSbagliarePeggiora() {
        var giusto = 0; var sbagliato = 0; var fermate = 0
        for (s in 1..300) {
            val (g, f) = subiti(s) { it.zona }; giusto += g; fermate += f
            sbagliato += subiti(s) { (it.zona + 1) % 3 }.first
        }
        assertTrue("la partita si ferma sui tiri in porta", fermate > 300)
        assertTrue("giusto $giusto sbagliato $sbagliato", giusto < sbagliato)
    }

    @Test fun senzaSceltaComePrima() {
        // "Decide il computer" deve dare in media gli stessi gol della partita senza parate giocabili
        val senza = (1..200).sumOf { subiti(it, null).first }
        val auto = (1..200).sumOf { subiti(it) { -1 }.first }
        assertTrue("senza $senza auto $auto", kotlin.math.abs(senza - auto) <= senza / 10 + 3)
    }

    @Test fun aCasoLaMediaNonCambia() {
        val senza = (1..300).sumOf { subiti(it, null).first }
        val caso = (1..300).sumOf { s -> subiti(s) { (it.r * 7919).toInt() % 3 }.first }
        assertTrue("senza $senza a caso $caso", kotlin.math.abs(senza - caso) <= senza / 6 + 5)
    }

    /** 27/12: "Salta al risultato" bloccava l'app se c'era un rigore tuo. Senza scelte la partita arriva sempre in fondo da sola. */
    @Test fun cronacaATestoNonSiFermaMai() {
        fun passi(seed: Int, sola: Boolean): Int {
            val m = LiveMatch(home, squad(1, 1, 60), away, squad(101, 2, 60), Formation.F442, Formation.F442, 50, 50, null, null, null, null, Random(seed), immersivo = true)
            m.rigoriMiei = true; m.azioniGiocabili = false; m.parateGiocabili = false; m.piazzatiGiocabili = false; m.infortuniAScelta = false
            if (sola) m.senzaScelte()
            var n = 0; while (!m.finished && n < 400) { m.step(); n++ }
            return n
        }
        val prima = (1..300).count { passi(it, false) == 400 }
        println("ferme per sempre senza la correzione: $prima su 300"); assertTrue(prima > 0)
        for (s in 1..300) assertTrue("seme $s", passi(s, true) < 400)
    }
}
