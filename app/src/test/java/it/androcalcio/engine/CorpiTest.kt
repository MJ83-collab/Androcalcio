package it.androcalcio.engine

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import kotlin.math.abs
import kotlin.math.hypot

class CorpiTest {
    /** Due giocatori si corrono addosso di fronte: non si attraversano, non scattano, poi ognuno torna sulla sua strada. */
    @Test fun nessunoAttraversaNessuno() {
        val m = Corpi.Memoria(); var minima = 9f; var px = 0f; var py = 0f; var salto = 0f; var ultimo = 9f
        for (i in 0..300) {
            val t = i / 60f; val u = listOf(Corpi.Uomo(1, 40f + 5f * t, 30f), Corpi.Uomo(2, 50f - 5f * t, 30.1f))
            val s = Corpi.separa(m, u, 1f / 60f)
            val ax = u[0].x + s[0][0]; val ay = u[0].y + s[0][1]
            minima = minOf(minima, hypot(ax - u[1].x - s[1][0], ay - u[1].y - s[1][1]))
            if (i > 0) salto = maxOf(salto, hypot(ax - px, ay - py)); px = ax; py = ay; ultimo = abs(s[0][0]) + abs(s[0][1])
        }
        assertTrue("si toccano a $minima", minima > 0.30f)
        assertTrue("scatta di $salto", salto < 0.18f)          // 5 m/s di corsa piu' 5 di spinta
        assertTrue("non torna al suo posto: $ultimo", ultimo < 0.02f)
    }

    @Test fun fermiAddossoSiStaccano() {
        val m = Corpi.Memoria(); val u = (0 until 5).map { Corpi.Uomo(it + 1L, 20f + it * 0.05f, 20f, peso = if (it == 0) 4f else 1f) }
        var s = Corpi.separa(m, u, 1f / 60f); repeat(200) { s = Corpi.separa(m, u, 1f / 60f) }
        for (i in 0 until 5) for (j in i + 1 until 5) assertTrue("$i $j", hypot(u[i].x + s[i][0] - u[j].x - s[j][0], u[i].y + s[i][1] - u[j].y - s[j][1]) > 0.45f)
        assertTrue("chi ha la palla cede poco", hypot(s[0][0], s[0][1]) < 0.6f)
    }

    @Test fun chiEFissoNonSiMuove() {
        val s = Corpi.separa(Corpi.Memoria(), listOf(Corpi.Uomo(1, 10f, 10f, fisso = true), Corpi.Uomo(2, 10.2f, 10f)), 1f / 60f)
        assertEquals(0f, s[0][0], 0f); assertTrue(s[1][0] > 0f)
    }

    /** Chi è lontano dalla palla passeggia, non fa avanti e indietro di corsa. */
    @Test fun vivacitaAPasso() {
        for (i in 0 until 22) { var p = Vivacita.scarto(i, 0f)
            for (k in 1..1200) { val q = Vivacita.scarto(i, k / 60f); val v = hypot((q.first - p.first) * Falso3D.LUNGHEZZA, (q.second - p.second) * Falso3D.LARGHEZZA) * 60f; assertTrue("$i: $v m/s", v < 2f); p = q } }
    }
}
