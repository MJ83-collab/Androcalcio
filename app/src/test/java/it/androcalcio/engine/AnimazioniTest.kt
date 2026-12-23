package it.androcalcio.engine

import org.junit.Assert.*
import org.junit.Test

class AnimazioniTest {
    private fun g(k: Long, x: Float, y: Float = 0f, casa: Boolean = true, por: Boolean = false) = Animazioni.Giocatore(k, x, y, casa, por)

    @Test fun laCorsaFaAvanzareIlPassoEIlVerso() {
        val m = Animazioni.Memoria()
        Animazioni.aggiorna(m, listOf(g(1, 0f)), 50f, 50f, 0f)
        var x = 0f
        repeat(30) { x -= 0.2f; Animazioni.aggiorna(m, listOf(g(1, x)), 50f, 50f, 1f / 30f) }
        val s = m.st[1]!!
        assertTrue(s.vel > 3f); assertEquals(-1f, s.verso, 0f); assertTrue(s.fase != 0f)
    }

    @Test fun pallaCalciataDaVicinoFaCalciare() {
        val m = Animazioni.Memoria()
        val gi = listOf(g(1, 10f), g(2, 30f, casa = false))
        Animazioni.aggiorna(m, gi, 10.5f, 0f, 0f)
        Animazioni.aggiorna(m, gi, 10.5f, 0f, 1f / 30f)          // ferma
        Animazioni.aggiorna(m, gi, 11.5f, 0f, 1f / 30f)          // 30 m/s
        assertEquals(Animazioni.Gesto.CALCIO, m.st[1]!!.gesto)
        assertEquals(Animazioni.Gesto.NESSUNO, m.st[2]!!.gesto)
    }

    @Test fun ilGestoFinisce() {
        val m = Animazioni.Memoria()
        val gi = listOf(g(1, 10f))
        Animazioni.aggiorna(m, gi, 10.5f, 0f, 0f)
        Animazioni.aggiorna(m, gi, 10.5f, 0f, 0.03f)
        Animazioni.aggiorna(m, gi, 11.5f, 0f, 0.03f)
        repeat(40) { Animazioni.aggiorna(m, gi, 11.5f, 0f, 0.03f) }
        assertEquals(Animazioni.Gesto.NESSUNO, m.st[1]!!.gesto)
    }

    @Test fun portiereBloccaLaPallaCheArriva() {
        // Il tuffo vero lo decide la scena del tiro: qui il portiere fa solo la presa
        val m = Animazioni.Memoria()
        val gi = listOf(g(9, 0f, 0f, por = true), g(1, 20f))
        Animazioni.aggiorna(m, gi, 3f, 1f, 0f)
        Animazioni.aggiorna(m, gi, 1.5f, 0.5f, 0.03f)
        assertEquals(Animazioni.Gesto.PRESA, m.st[9]!!.gesto)
    }

    @Test fun duelloTraPortatoreEDifensore() {
        val m = Animazioni.Memoria()
        val gi = listOf(g(1, 10f), g(2, 11.2f, casa = false), g(3, 30f))
        Animazioni.aggiorna(m, gi, 10.3f, 0f, 0f)
        Animazioni.aggiorna(m, gi, 10.3f, 0f, 0.03f)
        assertTrue(m.st[1]!!.protegge)
        assertTrue(m.st[2]!!.marca)
        assertEquals(-1f, m.st[2]!!.verso, 0f)
        assertFalse(m.st[3]!!.marca)
    }

    @Test fun pallaLentaEUnPassaggioEContaIlTocco() {
        val m = Animazioni.Memoria()
        val gi = listOf(g(1, 10f))
        Animazioni.aggiorna(m, gi, 10.5f, 0f, 0f)
        Animazioni.aggiorna(m, gi, 10.5f, 0f, 0.1f)
        Animazioni.aggiorna(m, gi, 11.7f, 0f, 0.1f)              // 12 m/s
        assertEquals(Animazioni.Gesto.PASSAGGIO, m.st[1]!!.gesto)
        assertEquals(1, m.calci)
        Animazioni.aggiorna(m, gi, 12.9f, 0f, 0.1f)
        assertEquals(0, m.calci)
    }

    @Test fun pallaAltaVicinaFaColpoDiTesta() {
        val m = Animazioni.Memoria()
        val gi = listOf(g(1, 10f))
        Animazioni.aggiorna(m, gi, 5f, 0f, 0f, 2.2f)
        Animazioni.aggiorna(m, gi, 10.6f, 0f, 0.1f, 2.2f)
        assertEquals(Animazioni.Gesto.TESTA, m.st[1]!!.gesto)
    }

    @Test fun chiCorreInProfonditaSiVedeDiSchiena() {
        val m = Animazioni.Memoria()
        Animazioni.aggiorna(m, listOf(g(1, 10f, 0f)), 0f, 0f, 0f)
        Animazioni.aggiorna(m, listOf(g(1, 10f, 0.3f)), 0f, 0f, 0.05f)
        assertEquals(1f, m.st[1]!!.frontale, 0f)
        Animazioni.aggiorna(m, listOf(g(1, 10f, 0f)), 0f, 0f, 0.05f)
        assertEquals(-1f, m.st[1]!!.frontale, 0f)
    }
}
