package it.androcalcio.engine

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class AssettoTest {
    private val moduli = listOf(Formation.F442, Formation.F451, Formation.F4231A, Formation.values().first { it.lines[0] == 3 }, Formation.values().first { it.lines[0] == 5 })

    /** Come in partita (ui/Manga): posti del modulo, cervello, comportamenti, assetto. Distanze dalla propria porta di chi difende. */
    private fun gioca(casa: Boolean, f: Formation, palla: Float, by: Float, tat: Cervello.Tattica, ciclo: Int, finale: Boolean = true): Pair<FloatArray, FloatArray> {
        val altro = Formation.F442; val hf = if (casa) f else altro; val af = if (casa) altro else f
        val sp = if (casa) -1f else 1f; val bx = if (casa) palla else 1f - palla
        val x = FloatArray(22); val y = FloatArray(22); val rep = IntArray(22)
        for (c in listOf(true, false)) (if (c) hf else af).coords().forEachIndexed { i, (fx, fy) -> if (i < 11) {
            val att = maxOf((if (c) 1f else -1f) * sp, 0f); val dif = maxOf(-(if (c) 1f else -1f) * sp, 0f)
            val rel = if (i == 0) fx else fx + (0.04f + 0.35f * fx) * att - 0.10f * fx * dif
            x[(if (c) 0 else 11) + i] = ((if (c) rel else 1f - rel) + (bx - 0.5f) * 0.30f * (if (i == 0) 0.15f else 1f)).coerceIn(0.04f, 0.96f)
            y[(if (c) 0 else 11) + i] = fy + (by - fy) * (0.12f + 0.2f * dif) } }
        Cervello.reparti(hf.lines).forEachIndexed { i, v -> rep[i] = v }; Cervello.reparti(af.lines).forEachIndexed { i, v -> rep[11 + i] = v }
        val px = x.copyOf(); val py = y.copyOf()
        val tc = if (casa) tat else Cervello.Tattica.NORMALE; val to = if (casa) Cervello.Tattica.NORMALE else tat
        Cervello.applica(x, y, rep, bx, by, sp, tatCasa = tc, tatOspiti = to)
        val chi = (if (casa) 12..21 else 1..10).minByOrNull { kotlin.math.hypot(x[it] - bx, y[it] - by) }!!
        Comportamenti.applica(x, y, px, py, rep, bx, by, sp, Comportamenti.Azione(possessore = chi, ciclo = ciclo), null, tc, to)
        if (finale) Assetto.applica(x, y, rep, hf.coords(), af.coords(), bx, by, sp, tc, to)
        return x to y
    }
    private fun prof(casa: Boolean, v: Float) = if (casa) v else 1f - v

    @Test fun laDifesaNonStaSullaLineaDiFondo() {
        val tattiche = listOf(Cervello.Tattica.NORMALE, Cervello.Tattica(-1f, -1f, -1f, -1f), Cervello.Tattica(1f, 1f, 1f, 1f))
        var primaBassi = 0
        for (casa in listOf(true, false)) for (f in moduli) for (t in tattiche) for (palla in listOf(0.2f, 0.31f, 0.5f, 0.7f)) for (by in listOf(0.2f, 0.5f, 0.8f)) for (c in 0 until 12) {
            val (x, _) = gioca(casa, f, palla, by, t, c); val da = if (casa) 0 else 11
            val dif = (1..f.lines[0]).map { prof(casa, x[da + it]) }
            assertTrue("$casa $f palla $palla: $dif", dif.minOrNull()!! > 0.085f)                       // almeno 9 metri dalla linea di fondo
            if (palla >= 0.5f) assertTrue("$f $palla $dif", dif.sorted().drop(1).average() > 0.22)
            if (gioca(casa, f, palla, by, t, c, false).first.let { q -> (1..f.lines[0]).any { prof(casa, q[da + it]) < 0.085f } }) primaBassi++
        }
        assertTrue("il difetto c'era: $primaBassi", primaBassi > 100)
    }

    @Test fun siRiconosceIlModulo() {
        for (casa in listOf(true, false)) for (f in moduli) for (palla in listOf(0.31f, 0.5f)) for (c in 0 until 8) {
            val (x, y) = gioca(casa, f, palla, 0.35f, Cervello.Tattica.NORMALE, c); val da = if (casa) 0 else 11
            val n = f.lines[0]; val dif = (1..n).map { prof(casa, x[da + it]) }.sorted(); val altri = (n + 1..10).map { prof(casa, x[da + it]) }
            assertTrue("reparti staccati $f $dif $altri", altri.average() - dif.average() > 0.09)
            assertTrue("linea dritta $f $dif", dif[n - 2] - dif[0] < 0.09f)                              // al massimo uno esce sulla palla
            val lar = (1..n).map { y[da + it] }.sorted(); assertTrue("larghi $f $lar", lar.last() - lar.first() > 0.12f * (n - 1))
            for (a in 1..10) for (b in a + 1..10) assertTrue("$f $a $b", kotlin.math.hypot((x[da + a] - x[da + b]) * 105f, (y[da + a] - y[da + b]) * 68f) > 2.5f)
        }
    }

    @Test fun laLineaSeguelaPalla() {
        var prima = 0f
        for (i in 0..20) { val l = Assetto.linea(i / 20f, false); assertTrue(l >= prima); prima = l }
        assertTrue(Assetto.linea(0.3f, false, Cervello.Tattica(linea = 1f)) > Assetto.linea(0.3f, false)); assertTrue(Assetto.linea(0.02f, false) < 0.08f)
    }

    @Test fun soloChiRiceveScattaOltre() {
        val f = Formation.F442.coords(); val x = FloatArray(22) { if (it < 11) f[it].first else 1f - f[it - 11].first }; val y = FloatArray(22) { f[it % 11].second }
        val rep = IntArray(22); Cervello.reparti(Formation.F442.lines).forEachIndexed { i, v -> rep[i] = v; rep[11 + i] = v }
        x[9] = 0.92f; x[10] = 0.92f
        Assetto.applica(x, y, rep, f, f, 0.5f, 0.5f, 1f, ricevente = 10)
        val linea = Arbitri.linea((11..21).map { x[it] }, 0.5f, true)
        assertTrue("${x[9]} $linea", x[9] < linea); assertTrue("${x[10]} $linea", x[10] > linea)
    }

    @Test fun fuorigiocoGiusto() {
        val dif = listOf(0.97f, 0.80f, 0.78f, 0.82f, 0.60f); val linea = Arbitri.linea(dif, 0.6f, true)
        assertEquals(0.82f, linea, 1e-4f)
        assertEquals(listOf(2), Assetto.inFuorigioco(listOf(0.9f, 0.80f, 0.86f, 0.822f), linea, true))
        assertEquals(listOf(1), Assetto.inFuorigioco(listOf(0.1f, 0.10f, 0.30f), Arbitri.linea(listOf(0.02f, 0.18f, 0.25f), 0.5f, false), false))
        assertTrue(Assetto.inFuorigioco(listOf(0f, 0.45f), 0.5f, true).isEmpty())                       // nella propria meta' mai
    }
}
