package it.androcalcio.engine

import it.androcalcio.data.Player
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class MarketPrezziTest {
    private fun p(id: Long = 1, contratto: Int = 3, inf: Int = 0) =
        Player(id = id, teamId = 1, name = "X", role = "C", age = 27, overall = 78, morale = 70, salary = 1_000_000,
            nationality = "Italia", potential = 78, contract = contratto, injuredRounds = inf)

    @After fun pulisci() { Market.formaMedia.clear(); Market.formaVoti.clear() }

    @Test fun formaAlzaEAbbassaIlPrezzo() {
        val base = Market.value(p())
        Market.formaMedia[1] = 7.5
        assertTrue(Market.value(p()) > base * 11 / 10)
        Market.formaMedia[1] = 5.0
        assertTrue(Market.value(p()) < base * 9 / 10)
        assertEquals(1.2, Market.fattoreForma(8.5), 1e-9)
        assertEquals(0.8, Market.fattoreForma(4.0), 1e-9)
    }

    @Test fun contrattoEInfortunioAbbassanoIlPrezzo() {
        val base = Market.value(p()).toDouble()
        assertEquals(0.65, Market.value(p(contratto = 1)) / base, 0.02)
        assertEquals(0.85, Market.value(p(contratto = 2)) / base, 0.02)
        assertEquals(0.75, Market.value(p(inf = 3)) / base, 0.02)
    }

    @Test fun senzaVotiNessunaCorrezione() {
        assertEquals(Market.valoreBase(p()) / 100_000L * 100_000L, Market.value(p()))
    }

    @Test fun registraVotoTieneGliUltimiCinqueEAggiornaLaMedia() {
        repeat(7) { Market.registraVoto(9, 7.0 + it * 0.1) }
        assertEquals(5, Market.formaVoti[9]!!.split(",").size)
        assertEquals(7.4, Market.formaMedia[9]!!, 0.01)
    }
}
