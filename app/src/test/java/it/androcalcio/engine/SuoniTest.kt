package it.androcalcio.engine

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class SuoniTest {
    @Test
    fun golHaSuonoEFolla() {
        assertEquals(listOf(Suoni.Effetto.GOL, Suoni.Effetto.FOLLA), Suoni.perEvento(EventType.GOAL))
    }

    @Test
    fun eventiSenzaSuonoNonDannoEffetti() {
        assertTrue(Suoni.perEvento(EventType.TACTIC).isEmpty())
        assertTrue(Suoni.perEvento(EventType.SUB).isEmpty())
    }

    @Test
    fun fischioIniziale() {
        assertEquals(listOf(Suoni.Effetto.FISCHIO_INIZIO), Suoni.perEvento(EventType.KICKOFF))
    }

    @Test
    fun volumeFollaRestaNelRangeEDerbyPiuForte() {
        assertEquals(0.25f, Suoni.volumeFolla(0, false), 0.001f)
        assertEquals(0.75f, Suoni.volumeFolla(100, false), 0.001f)
        assertEquals(Suoni.volumeFolla(50, false) + 0.15f, Suoni.volumeFolla(50, true), 0.001f)
        assertEquals(0.9f, Suoni.volumeFolla(100, true), 0.001f)
    }

    @Test
    fun silenzioNonFaNulla() {
        Suoni.Silenzio.suona(Suoni.Effetto.GOL)
        Suoni.Silenzio.ferma()
    }

    private fun ev(t: EventType, casa: Boolean, testo: String = "") = MatchEvent(10, t, casa, testo, 0.5f, 0.5f)

    @Test
    fun ilPubblicoReagisceDiversamenteAlleSituazioni() {
        assertEquals(listOf(Suoni.Effetto.FOLLA_BOATO), Suoni.pubblicoPerEvento(ev(EventType.GOAL, true)))
        assertEquals(listOf(Suoni.Effetto.FOLLA_SOSPIRO), Suoni.pubblicoPerEvento(ev(EventType.GOAL, false)))
        assertEquals(listOf(Suoni.Effetto.FOLLA_OOH), Suoni.pubblicoPerEvento(ev(EventType.MISS, true)))
        assertEquals(listOf(Suoni.Effetto.FOLLA_FISCHI), Suoni.pubblicoPerEvento(ev(EventType.YELLOW, true)))
        assertTrue(Suoni.pubblicoPerEvento(ev(EventType.SUB, true)).isEmpty())
    }

    @Test
    fun intensitaDellaFollaSegueLaPartita() {
        val calma = Suoni.intensitaSituazione(20, 0, 0, false, 0, 0)
        val attacco = Suoni.intensitaSituazione(20, 0, 0, true, 2, 0)
        val finale = Suoni.intensitaSituazione(85, 1, 1, true, 1, 0)
        val perdendo = Suoni.intensitaSituazione(70, 0, 2, false, 0, 1)
        assertTrue(attacco > calma && finale > attacco && perdendo < calma)
        assertTrue(finale <= 1f && perdendo >= 0.25f)
    }
}
