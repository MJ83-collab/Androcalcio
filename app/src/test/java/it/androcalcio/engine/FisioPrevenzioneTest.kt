package it.androcalcio.engine

import it.androcalcio.data.Player
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class FisioPrevenzioneTest {
    private fun giocatore(id: Long) = Player(id = id, teamId = 1, name = "G$id", role = "C", age = 25, overall = 70, morale = 70, salary = 1000, nationality = "IT")

    @After fun pulisci() = Fisio.riduzioni.clear()

    @Test fun laPrevenzioneAbbassaLaFragilita() {
        val p = giocatore(7)
        val prima = Fisio.fragilita(p)
        Fisio.riduzioni[7] = 12
        assertEquals((prima - 12).coerceAtLeast(0), Fisio.fragilita(p))
        assertTrue(Fisio.peso(p) <= 1.0 + prima / 25.0)
    }

    @Test fun altriGiocatoriNonCambiano() {
        val a = giocatore(8); val b = giocatore(9)
        val fb = Fisio.fragilita(b)
        Fisio.riduzioni[8] = Fisio.PREV_MAX
        assertEquals(fb, Fisio.fragilita(b))
        assertTrue(Fisio.fragilita(a) <= Fisio.fragilita(giocatore(8).copy()) )
    }

    @Test fun costoCresceEPuntiDipendonoDalFisio() {
        assertTrue(Fisio.costoPrevenzione(60, 10) > Fisio.costoPrevenzione(60, 0))
        assertTrue(Fisio.puntiPrevenzione(100) > Fisio.puntiPrevenzione(30))
        assertEquals(1, Fisio.puntiCarico(7)); assertEquals(0, Fisio.puntiCarico(0)); assertEquals(4, Fisio.puntiCarico(28))
    }
}
