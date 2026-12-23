package it.androcalcio.engine

import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class BonusObiettiviTest {
    @After fun pulisci() = BonusObiettivi.carica(emptySet(), emptySet())

    @Test fun senzaTrofeiNienteCambia() {
        assertEquals(1.0, BonusObiettivi.fattoreCrescita(1), 0.0)
        assertEquals(20, BonusObiettivi.durata(20))
        assertEquals(0.0, BonusObiettivi.extraStaff(), 0.0)
    }

    @Test fun iBonusValgonoSoloPerITuoiEHannoUnTetto() {
        val tutti = Achievement.TUTTI.map { it.id }.toSet()
        BonusObiettivi.carica(tutti, setOf(1L))
        assertTrue(BonusObiettivi.fattoreCrescita(1) > 1.0)
        assertTrue(BonusObiettivi.fattoreRecupero(1) > 1.0)
        assertEquals(1.0, BonusObiettivi.fattoreCrescita(2), 0.0)
        BonusObiettivi.Tipo.values().forEach { assertTrue(BonusObiettivi.totale(tutti, it) in 1..it.massimo) }
        assertTrue(BonusObiettivi.durata(20) < 20)
        assertEquals(1, BonusObiettivi.durata(1))
    }
}
