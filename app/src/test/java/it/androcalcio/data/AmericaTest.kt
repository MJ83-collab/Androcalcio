package it.androcalcio.data

import it.androcalcio.engine.Nazionali
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

/** v0.9: Sud America (6 paesi) e MLS: forza, "grandi", livelli delle Conference, nazionalità. */
class AmericaTest {

    @Test fun forzaSecondoOpta() {
        val attese = mapOf(
            "Stati Uniti" to (70 to 58), "Colombia" to (70 to 58), "Ecuador" to (69 to 57), "Paraguay" to (68 to 56),
            "Cile" to (66 to 55), "Perù" to (65 to 54), "Uruguay" to (65 to 54)
        )
        attese.forEach { (n, r) -> assertEquals(n, r, RoseFisse.leagueRange(n, 0)) }
        // Brasile e Argentina invariati
        assertEquals(74 to 63, RoseFisse.leagueRange("Brasile", 0))
    }

    @Test fun grandiInTesta() {
        assertEquals(mapOf("Paraguay" to 2, "Cile" to 2, "Perù" to 3, "Uruguay" to 2),
            RoseFisse.GRANDI.filterKeys { it in setOf("Paraguay", "Cile", "Perù", "Uruguay", "Colombia", "Ecuador", "Stati Uniti") })
        assertEquals(65 - 11 * 2 / 17 + 3, RoseFisse.forzaBase("Perù", 0, 2, 18))   // la terza è una "grande"
        assertEquals(65 - 11 * 3 / 17, RoseFisse.forzaBase("Perù", 0, 3, 18)) // la quarta no
        assertEquals(70, RoseFisse.forzaBase("Colombia", 0, 0, 20))           // nessuna "grande"
    }

    @Test fun conferenceMlsStessoLivello() {
        val squadre = (1..15).map { RoseFisse.Squadra("Stati Uniti", "MLS Est", "Est $it") } +
            (1..15).map { RoseFisse.Squadra("Stati Uniti", "MLS Ovest", "Ovest $it") }
        val livelli = RoseFisse.livelli(squadre)
        assertEquals(0, livelli["Stati Uniti|MLS Est"])
        assertEquals(0, livelli["Stati Uniti|MLS Ovest"])
    }

    @Test fun mlsNazionalitaMiste() {
        val squadre = (1..20).map { RoseFisse.Squadra("Stati Uniti", "MLS Est", "Prova $it") }
        val nazionalita = RoseFisse.genera(squadre, RoseFisse.codes.keys).filter { it.squadra.isNotEmpty() }.map { it.giocatore.nationality }
        val quotaCasa = nazionalita.count { it == "Stati Uniti" }.toDouble() / nazionalita.size
        assertTrue("nessuna quota di casa: $quotaCasa", quotaCasa < 0.10)
        assertTrue(nazionalita.toSet().size > 30)
    }

    @Test fun sudamericaComeBrasile() {
        assertTrue(RoseFisse.SUDAMERICA.containsAll(listOf("Uruguay", "Cile", "Colombia", "Paraguay", "Perù", "Ecuador")))
        assertTrue("Stati Uniti" !in RoseFisse.SUDAMERICA)
        // Regole sudamericane: nessuna stella europea, quota di casa ~3 su 4
        val squadre = (1..30).map { RoseFisse.Squadra("Colombia", "Liga BetPlay", "Prova $it") }
        val righe = RoseFisse.genera(squadre, RoseFisse.codes.keys).filter { it.squadra.isNotEmpty() }
        assertTrue(righe.none { it.giocatore.overall >= 86 })
        val quotaCasa = righe.count { it.giocatore.nationality == "Colombia" }.toDouble() / righe.size
        assertTrue("circa 3 su 4: $quotaCasa", quotaCasa in 0.70..0.82)
    }

    @Test fun russiaAgliEuropei() {
        assertTrue("Russia" in Nazionali.EUROPA)
    }
}
