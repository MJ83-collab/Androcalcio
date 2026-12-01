package it.androcalcio.engine

import it.androcalcio.data.Player
import it.androcalcio.data.StoricoGiocatore
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Test

class StoricoValoriTest {
    private fun g(ov: Int, pot: Int) = Player(id = 7, teamId = 1, name = "G", role = "A", age = 20, overall = ov, morale = 70,
        salary = 1000, nationality = "IT", potential = pot)

    @Test
    fun scriveSoloQuandoCambia() {
        val p = g(60, 80)
        val prima = StoricoValori.nuovaRiga(null, p, 100)
        assertNotNull(prima)
        assertNull(StoricoValori.nuovaRiga(prima, p, 101))
        assertEquals(61, StoricoValori.nuovaRiga(prima, p.copy(overall = 61), 102)!!.overall)
    }

    @Test
    fun puntiAggiungonoOggiENonRivelanoIlPotenzialeSenzaStima() {
        val p = g(62, 80)
        val storico = listOf(StoricoGiocatore(7, 100, 60, 80))
        val senza = StoricoValori.punti(storico, p, 120, null)
        assertEquals(2, senza.size)
        assertEquals(120L, senza.last().giorno)
        assertNull(senza.first().potenzialeStimato)
        val con = StoricoValori.punti(storico, p, 120, 90)
        assertNotNull(con.first().potenzialeStimato)
    }
}
