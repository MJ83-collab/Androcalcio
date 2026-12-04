package it.androcalcio.engine

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class IniziativeTest {
    @Test fun attesaECodifica() {
        assertEquals(0, Iniziative.attesa(null, 2026, 5))
        assertEquals(4, Iniziative.attesa(202605, 2026, 5))
        assertEquals(0, Iniziative.attesa(202605, 2026, 9))
        assertEquals(0, Iniziative.attesa(202605, 2027, 1))
        val m = mapOf(Iniziative.Categoria.SPOT to 202603)
        assertEquals(m, Iniziative.decode(Iniziative.encode(m)))
        assertTrue(Iniziative.decode("rotto;X=1").isEmpty())
    }

    @Test fun soloGliIncassiCrescono() {
        assertEquals(-40_000L, Iniziative.soldi(Iniziative.trova("cena")!!, 1.4))
        assertEquals(210_000L, Iniziative.soldi(Iniziative.trova("spot_tv")!!, 1.4))
    }
}
