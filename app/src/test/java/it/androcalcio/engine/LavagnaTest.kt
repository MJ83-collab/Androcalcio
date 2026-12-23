package it.androcalcio.engine

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class LavagnaTest {
    private fun mediaX(l: List<Pair<Float, Float>>) = l.take(11).drop(1).map { it.first }.average()

    @Test fun inAttaccoLaSquadraSale() {
        for (f in Formation.values()) {
            val d = Lavagna.posizioni(f, Cervello.Tattica.NORMALE, Lavagna.Fase.DIFESA)
            val a = Lavagna.posizioni(f, Cervello.Tattica.NORMALE, Lavagna.Fase.ATTACCO)
            assertEquals(22, d.size)
            assertTrue("$f", mediaX(a) > mediaX(d) + 0.1)
        }
    }

    @Test fun lineaAltaPiuAvanti() {
        val bassa = Lavagna.posizioni(Formation.F442, Cervello.Tattica(linea = -1f), Lavagna.Fase.COSTRUZIONE)
        val alta = Lavagna.posizioni(Formation.F442, Cervello.Tattica(linea = 1f), Lavagna.Fase.COSTRUZIONE)
        assertTrue(alta.subList(1, 5).map { it.first }.average() > bassa.subList(1, 5).map { it.first }.average())
    }

    @Test fun animazioneSenzaSalti() {
        var prima = Lavagna.quadro(Formation.F433, Cervello.Tattica.NORMALE, 0f)
        var t = 0.05f
        while (t < 13f) {
            val q = Lavagna.quadro(Formation.F433, Cervello.Tattica.NORMALE, t)
            for (i in 0 until 22) assertTrue("t=$t i=$i", kotlin.math.abs(q.pos[i].first - prima.pos[i].first) < 0.08f)
            prima = q; t += 0.05f
        }
    }
}
