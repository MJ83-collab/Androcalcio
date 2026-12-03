package it.androcalcio.data

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

/** v0.9: forza dei dieci campionati europei nuovi, "grandi" in testa, stranieri da tutte le 42 nazioni. */
class CampionatiNuoviTest {

    @Test fun forzaSecondoRankingUefa() {
        val attese = mapOf(
            "Rep. Ceca" to (71 to 59), "Polonia" to (70 to 59), "Norvegia" to (70 to 58), "Danimarca" to (70 to 58),
            "Svizzera" to (69 to 58), "Austria" to (69 to 58), "Croazia" to (68 to 56), "Svezia" to (67 to 57),
            "Ucraina" to (67 to 56), "Serbia" to (66 to 55), "Scozia" to (67 to 57), "Grecia" to (71 to 61), "Turchia" to (74 to 62)
        )
        attese.forEach { (n, r) -> assertEquals(n, r, RoseFisse.leagueRange(n, 0)) }
    }

    @Test fun grandiInTesta() {
        // Turchia, 18 squadre: le prime 3 hanno +3 sulla scala lineare
        val lineare = { pos: Int -> 74 - 12 * pos / 17 }
        (0 until 18).forEach { pos ->
            val atteso = lineare(pos) + if (pos < 3) RoseFisse.BONUS_GRANDI else 0
            assertEquals("Turchia pos $pos", atteso, RoseFisse.forzaBase("Turchia", 0, pos, 18))
        }
        assertEquals(68 + 3, RoseFisse.forzaBase("Croazia", 0, 0, 10))
        assertEquals(68 - 12 * 2 / 9, RoseFisse.forzaBase("Croazia", 0, 2, 10))   // la terza non è una "grande"
        // Paesi senza "grandi": scala lineare pura (le rose congelate non cambiano)
        assertEquals(84 + 3, RoseFisse.forzaBase("Inghilterra", 0, 0, 20))   // lavoro 13: grande in testa
        assertEquals(70, RoseFisse.forzaBase("Polonia", 0, 0, 18))
    }

    @Test fun stranieriDaTutteLe42Nazioni() {
        val squadre = (1..40).map { RoseFisse.Squadra("Croazia", "HNL", "Prova $it") }
        val righe = RoseFisse.genera(squadre, RoseFisse.codes.keys).filter { it.squadra.isNotEmpty() }
        val nazionalita = righe.map { it.giocatore.nationality }
        assertTrue(nazionalita.all { it in RoseFisse.codes.keys })
        val nuove = RoseFisse.codes.keys.drop(16).toSet()
        assertTrue("devono comparire stranieri delle nazioni nuove", nazionalita.any { it in nuove && it != "Croazia" })
        val quotaCasa = nazionalita.count { it == "Croazia" }.toDouble() / nazionalita.size
        assertTrue("circa 3 su 4 del paese: $quotaCasa", quotaCasa in 0.70..0.82)
    }

    @Test fun generatoreDiDefaultUsaLe16NazioniDiPrima() {
        val squadre = (1..40).map { RoseFisse.Squadra("Italia", "Serie A", "Prova $it") }
        val vecchie = RoseFisse.codes.keys.take(16).toSet()
        assertTrue(RoseFisse.genera(squadre).all { it.giocatore.nationality in vecchie })
    }
}
