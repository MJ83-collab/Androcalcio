package it.androcalcio.engine

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class ResocontoTest {
    @Test fun vittoriaNettaSoloPro() {
        val r = Resoconto.di(Resoconto.Numeri(3, 0, 14, 5, 60))
        assertTrue(r.pro.size >= 3)
        assertEquals(emptyList<String>(), r.contro)
    }

    @Test fun sconfittaHaContro() {
        val r = Resoconto.di(Resoconto.Numeri(0, 2, 4, 12, 40, espulsi = 1))
        assertTrue(r.contro.size >= 4)
    }
}
