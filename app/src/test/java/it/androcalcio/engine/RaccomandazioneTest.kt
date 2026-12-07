package it.androcalcio.engine

import it.androcalcio.data.Player
import org.junit.Assert.assertEquals
import org.junit.Test

class RaccomandazioneTest {
    private var id = 1L
    private fun g(ruolo: String, ab: Int, eta: Int = 27) = Player(id = id++, teamId = 1, name = "G$id", role = ruolo, age = eta,
        overall = ab, morale = 70, salary = 1, nationality = "Italia")
    private val rosa = listOf(g("A", 80), g("A", 75), g("A", 70), g("A", 60))

    @Test fun votiInOrdine() {
        assertEquals("A+", Raccomandazione.valuta(g("A", 84), null, rosa).voto)
        assertEquals("A", Raccomandazione.valuta(g("A", 76), null, rosa).voto)
        assertEquals("B", Raccomandazione.valuta(g("A", 62), null, rosa).voto)
        assertEquals("D", Raccomandazione.valuta(g("A", 50), null, rosa).voto)
    }
    @Test fun ilGiovaneConPotenzialeSale() {
        assertEquals("B+", Raccomandazione.valuta(g("A", 55, eta = 19), 74..82, rosa).voto)
        assertEquals("C", Raccomandazione.valuta(g("A", 50, eta = 19), 60..66, rosa).voto)
    }
}
