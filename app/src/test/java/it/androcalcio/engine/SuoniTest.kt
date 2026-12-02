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
}
