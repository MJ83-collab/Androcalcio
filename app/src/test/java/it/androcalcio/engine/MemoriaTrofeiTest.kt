package it.androcalcio.engine

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class MemoriaTrofeiTest {
    @Test fun calaIn3Stagioni() {
        val l = listOf(MemoriaTrofei.Trofeo("1998/99", 25, "Campionato Serie A"))
        assertEquals(l, MemoriaTrofei.decode(MemoriaTrofei.encode(l)))
        val b0 = MemoriaTrofei.bonus(l, "1998/99"); val b1 = MemoriaTrofei.bonus(l, "1999/00")
        val b2 = MemoriaTrofei.bonus(l, "2000/01"); val b3 = MemoriaTrofei.bonus(l, "2001/02")
        assertTrue(b0 > b1 && b1 > b2 && b2 > 0.0)
        assertEquals(0.0, b3, 0.0)
        assertTrue(MemoriaTrofei.pulisci(l, "2001/02").isEmpty())
    }
    @Test fun trofeiImportantiValgonoDiPiu() {
        assertTrue(MemoriaTrofei.punti("Coppa dei Campioni d'Europa", true) > MemoriaTrofei.punti("Coppa", true))
        assertTrue(MemoriaTrofei.punti("Campionato Serie A", true) > MemoriaTrofei.punti("Campionato Serie B", false))
        val e = MemoriaTrofei.effetti(1000.0)
        assertTrue(e.tifosi <= 25 && e.fiducia <= 20 && e.morale <= 12 && e.scontoStaffPct <= 15)
    }
}
