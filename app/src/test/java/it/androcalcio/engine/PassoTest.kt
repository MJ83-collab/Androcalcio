package it.androcalcio.engine

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import kotlin.math.abs
import kotlin.math.hypot

class PassoTest {
    private val L = Falso3D.LUNGHEZZA; private val W = Falso3D.LARGHEZZA; private val dt = 1f / 60f

    @Test fun partenzaEFrenataUmane() {
        val s = Passo.Stato(); var x = 0.2f; var y = 0.5f; var prima = 0f; var t = 0f; var a5 = -1f
        while (t < 8f) {
            val (nx, ny) = Passo.muovi(s, x, y, 0.5f, 0.5f, 9f, dt); x = nx; y = ny
            val v = hypot(s.vx, s.vy); val a = (v - prima) / dt
            assertTrue("spinta $a", a < Passo.SPINTA + 0.1f); assertTrue("frenata $a", a > -Passo.FRENATA - 1f)
            if (a5 < 0f && v > 5f) a5 = t; prima = v; t += dt
        }
        assertTrue("5 m/s in $a5 s", a5 in 0.7f..1.8f)
        assertTrue("arrivato", abs(x - 0.5f) * L < 0.7f); assertEquals(0f, hypot(s.vx, s.vy), 0.001f)
    }

    @Test fun nienteRitocchiDiPochiCentimetri() {
        val s = Passo.Stato().apply { fermo = true }
        repeat(120) { val (x, _) = Passo.muovi(s, 0.5f, 0.5f, 0.5f + 0.6f / L, 0.5f, 9f, dt); assertEquals(0.5f, x, 0f) }
        repeat(60) { Passo.muovi(s, 0.5f, 0.5f, 0.5f + 2f / L, 0.5f, 9f, dt) }
        assertTrue(hypot(s.vx, s.vy) > Passo.MINIMA * 0.9f)
    }

    @Test fun inCurvaNonSiGiraDiColpo() {
        val s = Passo.Stato().apply { vx = 8f }; var x = 0.5f; var y = 0.2f
        repeat(6) { val q = Passo.muovi(s, x, y, x, 0.9f, 9f, dt); x = q.first; y = q.second }
        assertTrue("dopo un decimo corre ancora avanti", s.vx > 5f)
        repeat(120) { val q = Passo.muovi(s, x, y, x, 0.9f, 9f, dt); x = q.first; y = q.second }
        assertTrue(abs(s.vx) < 1.5f && s.vy > 4f)
    }

    @Test fun chiDeveArrivareSullaPallaCiArriva() {
        val s = Passo.Stato(); var x = 0.4f; var y = 0.4f
        repeat(300) { val q = Passo.muovi(s, x, y, 0.45f, 0.45f, 9f, dt, preciso = true, forza = 1.35f); x = q.first; y = q.second }
        assertTrue(hypot((x - 0.45f) * L, (y - 0.45f) * W) < 0.15f)
    }
}
