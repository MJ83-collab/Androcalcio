package it.androcalcio

import it.androcalcio.engine.AccordiMercato
import it.androcalcio.engine.Market
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class AccordiMercatoTest {
    private val a = AccordiMercato.Accordo(5, 9, 510_000, 3, 18_600_000, "K. Mikazuki")

    @Test fun andataERitorno() {
        assertEquals(a, AccordiMercato.decode(AccordiMercato.encode(a)))
        assertNull(AccordiMercato.decode(""))
        assertNull(AccordiMercato.decode(null))
    }

    @Test fun validita() {
        assertTrue(AccordiMercato.ancoraValido(a, "K. Mikazuki", 5, 9))
        assertTrue(AccordiMercato.ancoraValido(a, "K. Mikazuki", Market.SVINCOLATO_ID, 9))
        assertFalse(AccordiMercato.ancoraValido(a, "K. Mikazuki", 7, 9))   // ceduto ad altri
        assertFalse(AccordiMercato.ancoraValido(a, "Altro", 5, 9))         // ritirato, ID riusato
        assertFalse(AccordiMercato.ancoraValido(a, "K. Mikazuki", 5, 8))   // hai cambiato club
    }
}
