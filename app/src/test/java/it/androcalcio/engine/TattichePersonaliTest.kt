package it.androcalcio.engine

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class TattichePersonaliTest {
    private fun t(nome: String, modulo: Int = 0) = TattichePersonali.Tattica(
        nome, modulo, 1, 2, 0, 1, 2, 3, "piano;x|y", "L:9=2/1", listOf(1L, 2L), mapOf(1L to ("MP" to "compito_x"), 2L to ("" to "")))

    @Test fun salvaERilegge() {
        val l = listOf(t("Contro le grandi"), t("Casa", 4))
        val r = TattichePersonali.decode(TattichePersonali.encode(l))
        assertEquals(l, r)
    }

    @Test fun stessoNomeSostituisce() {
        val l = TattichePersonali.salva(listOf(t("Casa")), t("casa", 7))!!
        assertEquals(1, l.size); assertEquals(7, l[0].modulo)
    }

    @Test fun limiteENomeVuoto() {
        var l = emptyList<TattichePersonali.Tattica>()
        repeat(TattichePersonali.MAX) { l = TattichePersonali.salva(l, t("T$it"))!! }
        assertNull(TattichePersonali.salva(l, t("Una di troppo")))
        assertNull(TattichePersonali.salva(emptyList(), t("   ")))
    }

    @Test fun separatoriNelNomeVengonoTolti() {
        val l = TattichePersonali.decode(TattichePersonali.encode(listOf(t("A§B¦C"))))
        assertEquals("A B C", l.single().nome)
    }

    @Test fun eliminaESalvataggioVuoto() {
        assertTrue(TattichePersonali.elimina(listOf(t("Casa")), "CASA").isEmpty())
        assertTrue(TattichePersonali.decode("").isEmpty())
    }

    @Test fun ognunoDeiModuliHaDieciPosti() {
        Formation.values().forEach { assertEquals(it.label, 10, it.posti.size) }
    }
}
