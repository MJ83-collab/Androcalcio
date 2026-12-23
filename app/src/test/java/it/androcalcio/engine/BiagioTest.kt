package it.androcalcio.engine

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import java.io.File
import kotlin.random.Random

class BiagioTest {
    @Test fun guaiCompletiESenzaDoppioni() {
        val g = Biagio.GUAI
        assertTrue(g.size >= 20)
        assertEquals(g.size, g.map { it.imp.id }.toSet().size)
        for (x in g) {
            assertEquals(x.imp.titolo, x.imp.opz.size, x.amicizia.size)
            assertTrue(x.imp.opz.size in 2..4)
            assertTrue(x.imp.titolo, x.imp.opz.any { !it.subito.vuoto })
            assertTrue(x.imp.opz.all { it.label.isNotBlank() && it.esito.isNotBlank() })
            assertNotNull(Imprevisti.trova(x.imp.id))
        }
        assertTrue(Imprevisti.TUTTI.none { Biagio.trova(it.id) != null })
        assertTrue(g.count { x -> x.imp.opz.any { it.medio != null } } >= g.size * 2 / 3)      // le scelte si fanno sentire anche dopo
    }

    @Test fun nonSiRipetonoFinoAllaFine() {
        var visti = emptyList<Int>(); val usciti = mutableListOf<Int>(); val r = Random(4)
        repeat(Biagio.GUAI.size - 1) { val i = Biagio.scegli(visti, r); usciti += i.id; visti = Biagio.aggiungiVisto(visti, i.id) }
        assertEquals(usciti.size, usciti.toSet().size)
    }

    @Test fun amicizia() {
        assertEquals(56, Biagio.nuovaAmicizia(50, 201, 0)); assertEquals(100, Biagio.nuovaAmicizia(98, 201, 0))
        val e = Imprevisti.Ef(m = -4, t = 3, i = 3)
        assertEquals(-2, Biagio.conAmicizia(e, 70).m); assertEquals(3, Biagio.conAmicizia(e, 70).t); assertEquals(2, Biagio.conAmicizia(e, 70).i)
        assertEquals(-6, Biagio.conAmicizia(e, 10).m); assertEquals(e, Biagio.conAmicizia(e, 50))
    }

    @Test fun consigliTuttiPrimaDiRipetere() {
        val n = Biagio.CONSIGLI.size
        assertEquals(n, (0L until n).map { Biagio.consiglio(it) }.toSet().size)
        assertNull(Biagio.urgente(60, 60, 60, 0, 0, 1000)); assertNotNull(Biagio.urgente(60, 60, 60, 0, 0, -1))
    }

    @Test fun scenePerIntero() {
        for (s in Biagio.Scena.values()) {
            var prima: Biagio.Attimo? = null; var t = 0f
            while (t < s.durata) {
                val a = Biagio.attimo(s, t)!!
                assertTrue(a.k in 0f..1f)
                prima?.let { p -> assertTrue("$s $t: salto di ${a.x - p.x}", kotlin.math.abs(a.x - p.x) < 0.35f && kotlin.math.abs(a.y - p.y) < 0.35f)
                    val q = a.quarto; val v = p.quarto
                    if (q != null && v != null) assertTrue("$s $t: il quarto uomo salta", kotlin.math.abs(q.x - v.x) < 0.35f) }
                prima = a; t += 1 / 60f
            }
            assertNull(Biagio.attimo(s, s.durata))
        }
    }

    @Test fun figure() {
        val f = Biagio.Figure(File("src/main/assets/biagio.bin").readBytes())
        for (m in listOf("galoppa", "trotta", "pipi", "seduto", "gioca", "annusa", "fermo")) for (e in listOf(48f, 28f)) for (k in listOf(0f, 0.5f, 0.99f)) for (d in 0..7) {
            val a = f.apri(f.voce(m, e)!!, k, d * 0.785f)
            assertTrue(a.colori.count { it != 0 } > 60)
        }
    }
}
