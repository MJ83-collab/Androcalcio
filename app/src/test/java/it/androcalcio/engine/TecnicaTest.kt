package it.androcalcio.engine

import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import kotlin.random.Random

class TecnicaTest {
    @After fun pulisci() { Tecnica.inCampo = emptyMap() }

    @Test fun piediBuoniProvanoDiPiu() {
        fun finte(t: Int): Int { val r = Random(4); return (0 until 60 * 600).count { Tecnica.finta(t, 1 / 60f, r) != null } }   // dieci minuti di duelli
        assertEquals(0, finte(45)); assertTrue(finte(70) in 20..150); assertTrue(finte(95) > finte(70) * 2)
        val r = Random(9); val viste = (0 until 60 * 3000).mapNotNull { Tecnica.finta(75, 1 / 60f, r) }.toSet()
        assertEquals(setOf(Animazioni.Gesto.DOPPIO_PASSO), viste)
    }

    @Test fun rovesciateSoloPerChiSaFarle() {
        fun conta(t: Int?): Int {
            Tecnica.inCampo = if (t == null) emptyMap() else mapOf(7L to t)
            return (0 until 4000).count { i ->
                val e = MatchEvent(minute = i % 90 + 1, type = EventType.GOAL, home = true, text = "GOL", playerId = 7L, x = 0.9f + (i % 40) * 0.001f, y = 0.5f, percorso = listOf(0.6f to 0.5f, 0.85f to 0.1f, 0.92f to 0.5f))
                TipoGol.di(e).let { it == TipoGol.Tipo.ROVESCIATA || it == TipoGol.Tipo.SFORBICIATA || it == TipoGol.Tipo.TACCO }
            }
        }
        val prima = conta(null)
        assertEquals(0, conta(38)); assertTrue(conta(92) > prima); assertEquals(prima, conta(null))
    }

    @Test fun fintaInCampo() {
        val m = Animazioni.Memoria(); m.finte = true; m.caso = Random(2)
        fun g(id: Long, x: Float, casa: Boolean, t: Int) = Animazioni.Giocatore(id, x, 30f, casa, false, true, t)
        fun prova(t: Int): Boolean { var visto = false; for (i in 0 until 1800) { val x = 20f + i * 0.03f; Animazioni.aggiorna(m, listOf(g(1, x, true, t), g(2, x + 1.2f, false, 50)), x + 0.4f, 30f, 1 / 60f); if (m.st[1L]!!.gesto in setOf(Animazioni.Gesto.DOPPIO_PASSO, Animazioni.Gesto.VERONICA)) visto = true }; return visto }
        assertTrue(!prova(45)); assertTrue(prova(95)); assertNull(Tecnica.finta(30, 1f, Random(1)))
    }
}
