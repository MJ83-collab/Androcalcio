package it.androcalcio.engine

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import kotlin.math.abs

class AndaturaTest {
    @Test fun leCurveSonoContinueAnchePerIlGiroDelCiclo() {
        val a = FloatArray(3); val b = FloatArray(3)
        for (vel in listOf(0.5f, 1.4f, 2.7f, 5f, 9f)) for (i in 0 until 400) {
            Andatura.gamba(i / 400f, vel, a); Andatura.gamba((i + 1) / 400f, vel, b)
            for (k in 0..2) assertTrue("scatto a $vel m/s, punto $i", abs(a[k] - b[k]) < 0.06f)
        }
    }

    @Test fun inCorsaIlGinocchioSiPiegaMoltoPiuCheCamminando() {
        fun max(vel: Float) = (0 until 100).maxOf { val o = FloatArray(3); Andatura.gamba(it / 100f, vel, o); o[1] }
        assertTrue(max(8f) > max(1.4f) * 1.6f)
    }

    @Test fun ilPassoSiAllungaConLaVelocitaMaLaFrequenzaRestaUmana() {
        assertTrue(Andatura.ciclo(8f) > Andatura.ciclo(2f))
        for (v in listOf(1f, 3f, 6f, 9f, 10f)) assertTrue(v / Andatura.ciclo(v) < 2.4f)   // cicli al secondo
    }

    @Test fun daFermoNienteGambeInMovimentoECamminandoNienteVolo() {
        val o = FloatArray(3); Andatura.gamba(0.8f, 0f, o)
        assertEquals(0f, o[0], 0.001f)
        for (i in 0..50) assertEquals(0f, Andatura.volo(i / 50f, 1.4f), 0f)
    }

    @Test fun stessaCorsaA60EA120Fotogrammi() {
        fun prova(hz: Int): Pair<Float, Float> {
            val m = Animazioni.Memoria(); var x = 0f
            Animazioni.aggiorna(m, listOf(Animazioni.Giocatore(1, 0f, 0f, true, false)), 50f, 50f, 0f)
            repeat(hz) { x += 6f / hz; Animazioni.aggiorna(m, listOf(Animazioni.Giocatore(1, x, 0f, true, false)), 50f, 50f, 1f / hz) }
            val c = Prospettiva(); repeat(hz / 2) { c.segui(0.9f, 0.5f, 1f / hz) }
            return m.st[1]!!.vel to c.tx
        }
        val (v60, t60) = prova(60); val (v120, t120) = prova(120)
        assertEquals(v60, v120, 0.15f); assertEquals(t60, t120, 0.6f)
    }
}
