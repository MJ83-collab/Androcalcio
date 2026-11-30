package it.androcalcio.engine

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

/** Campo ruoli dell'editor: giro delle affinità e caselle stabili. */
class EditorRuoliTest {
    private val vuoto = EditorRuoli.Ruoli(listOf("" to 0, "" to 0, "" to 0), emptyList())

    @Test fun giro() {
        assertEquals(100, EditorRuoli.prossima(null))
        assertEquals(80, EditorRuoli.prossima(100))
        assertEquals(70, EditorRuoli.prossima(80))
        assertEquals(50, EditorRuoli.prossima(70))
        assertNull(EditorRuoli.prossima(50))
        assertEquals(80, EditorRuoli.prossima(90))
        assertNull(EditorRuoli.prossima(40))
    }

    @Test fun giroCompletoTornaVuoto() {
        var s = vuoto
        repeat(5) { s = EditorRuoli.tocca(s, "TS", "DC") }
        assertEquals(vuoto, s)
    }

    @Test fun principaleNonSiTocca() {
        assertEquals(vuoto, EditorRuoli.tocca(vuoto, "DC", "DC"))
    }

    @Test fun caselleStabiliPoiExtra() {
        var s = EditorRuoli.Ruoli(listOf("CS" to 90, "" to 0, "CD" to 90), listOf("XY" to 60))
        s = EditorRuoli.tocca(s, "TS", "DC")           // prima casella libera
        assertEquals("TS" to 100, s.caselle[1])
        s = EditorRuoli.tocca(s, "TD", "DC")           // caselle piene: negli extra
        assertEquals(listOf("XY" to 60, "TD" to 100), s.extra)
        s = EditorRuoli.tocca(s, "CS", "DC")           // 90 -> 80, resta nella casella 1
        assertEquals("CS" to 80, s.caselle[0])
        s = EditorRuoli.tocca(EditorRuoli.tocca(EditorRuoli.tocca(s, "CS", "DC"), "CS", "DC"), "CS", "DC")
        assertEquals("" to 0, s.caselle[0])            // tolto: casella libera, gli altri non si spostano
        assertEquals("CD" to 90, s.caselle[2])
        assertEquals(listOf("XY" to 60, "TD" to 100), s.extra)
    }
}
