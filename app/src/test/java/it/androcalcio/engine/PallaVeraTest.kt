package it.androcalcio.engine

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import kotlin.math.abs
import kotlin.math.hypot
import kotlin.random.Random

class PallaVeraTest {
    private val buono = PallaFisica.NORMALE
    private val ottimo = PallaFisica.terreno(Meteo.Tempo.SOLE, Meteo.Campo.OTTIMO)
    private val pesante = PallaFisica.terreno(Meteo.Tempo.SOLE, Meteo.Campo.PESANTE)
    private val bufera = Vento.Stato(2, 0.7f, -0.7f)

    private fun ferma(te: PallaFisica.Terreno, v: Float): Float { val p = PallaVera(10f, 34f); p.vx = v; repeat(3000) { p.avanza(1f / 60f, te) }; return p.x - 10f }

    @Test fun rotolaESiFerma() {
        val b = ferma(buono, 12f)
        assertTrue("strada $b", b in 18f..45f)
        assertTrue(ferma(pesante, 12f) < b && b < ferma(ottimo, 12f))
    }

    @Test fun rimbalzaSempreMeno() {
        val p = PallaVera(10f, 34f, 4f); p.vx = 8f; val cime = ArrayList<Float>(); var su = 0f; var r = 0
        repeat(1200) { p.avanza(1f / 120f, buono); if (p.rimbalzi != r) { if (r > 0) cime += su; r = p.rimbalzi; su = 0f }; su = maxOf(su, p.z) }
        assertTrue("$cime", cime.size >= 3 && cime.zipWithNext().all { (a, b) -> b < a } && cime[0] in 1.0f..2.2f)
        assertTrue(p.aTerra && p.velocita < 5f)
        assertTrue(p.z >= PallaVera.RAGGIO)
    }

    @Test fun fotogrammiDiversiStessaPalla() {   // 60, 120 Hz e partita a x4: stessa strada
        fun va(dt: Float): PallaVera { val p = PallaVera(20f, 20f); p.calcia(50f, 40f, 0.11f, 1.9f, buono); var t = 0f; while (t < 2.999f) { p.avanza(dt, buono); t += dt }; return p }
        val a = va(1f / 120f); for (dt in listOf(1f / 60f, 1f / 15f)) { val b = va(dt); assertTrue("$dt: ${a.x} ${b.x}", hypot(a.x - b.x, a.y - b.y) < 0.6f) }
    }

    @Test fun ilCalcioArrivaDoveDeve() {
        val r = Random(4)
        repeat(300) {
            val p = PallaVera(r.nextFloat() * 105f, r.nextFloat() * 68f); val tx = r.nextFloat() * 105f; val ty = r.nextFloat() * 68f
            val m = hypot(tx - p.x, ty - p.y); if (m > 60f) return@repeat
            val tau = maxOf(m / 28f, 0.5f + r.nextFloat() * 1.6f); val tz = 0.2f + r.nextFloat() * 2f
            val ok = p.calcia(tx, ty, tz, tau, buono, if (it % 2 == 0) bufera else Vento.CALMO, (r.nextFloat() - 0.5f) * 16f)
            // solo i voli che non toccano terra prima dell'arrivo
            val q = PallaVera().also { b -> b.copia(p) }; q.avanza(tau, buono, if (it % 2 == 0) bufera else Vento.CALMO)
            if (q.rimbalzi == 0) assertTrue("ok=$ok $m m in $tau s: ${hypot(q.x - tx, q.y - ty)} ${q.z - tz}", hypot(q.x - tx, q.y - ty) < 0.6f && abs(q.z - tz) < 0.6f)
        }
    }

    @Test fun rasoterraPreciso() {
        for (m in listOf(6f, 15f, 30f)) for (te in listOf(ottimo, buono, pesante)) {
            val p = PallaVera(20f, 30f); val t = Lancio.tempoRasoterra(m); p.rasoterra(20f + m, 30f, t, te); val v0 = p.velocita; p.avanza(t, te)
            assertEquals(20f + m, p.x, 0.25f); assertTrue(p.velocita < v0)
        }
    }

    @Test fun ilGiroCurva() {
        val c = Effetto.Colpo(Effetto.Tipo.GIRO, 1f, 1f); val p = PallaVera(80f, 34f); val a = Lancio.giro(c, 24f, 0.95f)
        p.calcia(104f, 34f, 1.5f, 0.95f, buono, curva = a); var fuori = 0f
        repeat(57) { p.avanza(1f / 60f, buono); if (abs(p.y - 34f) > abs(fuori)) fuori = p.y - 34f }
        assertTrue("scarto $fuori", abs(fuori) in 0.6f..3f); assertEquals(34f, p.y, 0.5f)
    }

    @Test fun laReteTieneLaPalla() {
        for (lato in listOf(1f, -1f)) for (v in listOf(12f, 24f, 38f)) for (h in listOf(0.2f, 1f, 2f)) {
            val p = PallaVera(if (lato > 0) 104f else 1f, 35.5f, h); p.vx = lato * v; p.vy = 3f
            repeat(240) { p.avanza(1f / 60f, buono, campo = true); assertTrue("$v $h x=${p.x}", p.x in -2.6f..107.6f && !p.x.isNaN()) }
            val oltre = if (lato > 0) p.x - 105f else -p.x
            assertTrue("$lato $v $h oltre=$oltre", oltre > 0f && p.velocita < 1.5f)
        }
    }

    /** Il compagno corre incontro alla palla con la stessa inerzia di MangaPitch: la prende quasi sempre, e presto. */
    @Test fun ilCompagnoLaPrende() {
        val r = Random(9); var persi = 0; var tempi = 0f; var n = 0; var peggio = 0f
        repeat(1500) { k ->
            val te = listOf(ottimo, buono, pesante)[k % 3]; val vento = if (k % 4 == 0) bufera else Vento.CALMO
            val p = PallaVera(15f + r.nextFloat() * 75f, 8f + r.nextFloat() * 52f)
            var px = (p.x + (r.nextFloat() - 0.4f) * 50f).coerceIn(5f, 100f); var py = (p.y + (r.nextFloat() - 0.5f) * 40f).coerceIn(3f, 65f); var vx = 0f; var vy = 0f
            val m0 = hypot(px - p.x, py - p.y); if (m0 < 3f) return@repeat
            val alto = m0 > 28f; val tau = if (alto) Lancio.tempoAlto(0.8f) else Lancio.tempoRasoterra(m0)
            val (tx, ty) = Lancio.mira(px, py, (px + (r.nextFloat() - 0.5f) * 16f).coerceIn(4f, 101f), (py + (r.nextFloat() - 0.5f) * 16f).coerceIn(4f, 64f), tau)
            val (e1, e2) = Lancio.errore(m0, 20 + r.nextInt(75), alto, r.nextFloat(), r.nextFloat())
            if (alto) p.calcia(tx + e1, ty + e2, PallaVera.RAGGIO, tau, te, vento) else p.rasoterra(tx + e1, ty + e2, tau, te)
            var t = 0f; var preso = false
            while (t < 6f && !preso) {
                val (gx, gy) = if (t < tau * 0.45f) tx to ty else Lancio.incontro(p, px, py, te, vento)
                var wx = (gx - px) * 2.4f; var wy = (gy - py) * 2.4f; val s = hypot(wx, wy); if (s > 9f) { wx *= 9f / s; wy *= 9f / s }
                vx += (wx - vx) * minOf(1f, 4.5f / 60f); vy += (wy - vy) * minOf(1f, 4.5f / 60f); px += vx / 60f; py += vy / 60f
                repeat(2) { p.avanza(1f / 120f, te, vento, true); if (t > 0.12f && Lancio.prende(p, px, py)) preso = true }
                t += 1f / 60f
            }
            n++; if (!preso) persi++ else { tempi += t; peggio = maxOf(peggio, t) }
        }
        println("PALLA: $n passaggi, non presi $persi, tempo medio ${tempi / (n - persi)} s, peggiore $peggio s")
        assertTrue("non presi $persi su $n", persi <= n / 50); assertTrue(tempi / (n - persi) < 2.2f)
    }
}
